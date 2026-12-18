"""Per-commit, function-level change extraction for Kotlin sources.

For one commit this module answers: which files changed, and which Kotlin
declarations (functions, classes, properties) were added, deleted or modified.
Declarations are found in both file images with a light Kotlin lexer; "modified"
means same kind and name but a different body. Diff lines that fall outside any
function are reported separately (class-level lines, imports, non-Kotlin files).
"""
import difflib
import hashlib
import itertools
import re
import subprocess

HUNK_RE = re.compile(r'^@@ -(\d+)(?:,(\d+))? \+(\d+)(?:,(\d+))? @@')

KW = r'(?:public|private|internal|protected|expect|actual|open|abstract|sealed|override|inline|suspend|operator|infix|tailrec|external|const|lateinit)'
ANN = r'(?:@[\w.]+\s*(?:\([^()]*\))?\s*)*'
MODS = ANN + r'(?:' + KW + r'\s+)*'
# function names may be plain identifiers or backtick-quoted (test names with spaces)
FUN_RE = re.compile(r'^\s*' + MODS + r'fun\s+(?:<[^>]+>\s*)?(?:[A-Za-z_]\w*\.)?(?:`([^`]+)`|([A-Za-z_]\w*))\s*(?=\(|<)')
CLASS_RE = re.compile(r'^\s*' + MODS + r'(?:data\s+|enum\s+|annotation\s+|value\s+|inner\s+|sealed\s+|fun\s+)*(?:class|interface)\s+([A-Za-z_]\w*)')
OBJECT_RE = re.compile(r'^\s*' + MODS + r'object\b\s*(?:([A-Za-z_]\w*)|(?=\{)|$)')
PROP_RE = re.compile(r'^\s*' + MODS + r'(?:val|var)\s+([A-Za-z_]\w*)')
TYPEALIAS_RE = re.compile(r'^\s*' + MODS + r'typealias\s+([A-Za-z_]\w*)')
ABOVE_RE = re.compile(r'^(?:@[\w.]+|//|/\*|\*)$|^(?:' + KW + r')$')
KIND_CN = {'fun': '函数', 'type': '类型', 'prop': '属性'}
ST_CN = {'A': '新增', 'D': '删除', 'M': '修改', 'R': '重命名', 'C': '复制'}
SRC_PREFIX = 'app/src/main/java/com/atlantz/debugassist/'


def short_path(path):
    """Repository path as printed in the document (Kotlin sources lose their common prefix)."""
    return path[len(SRC_PREFIX):] if path.startswith(SRC_PREFIX) else path


def git(repo, *args):
    r = subprocess.run(['git', '-C', repo, '-c', 'core.quotepath=false'] + list(args), capture_output=True)
    if r.returncode != 0:
        raise RuntimeError('git %s: %s' % (' '.join(args), r.stderr.decode('utf-8', 'replace')))
    return r.stdout.decode('utf-8', 'replace')


# --------------------------------------------------------------------------
# Kotlin light lexer: blank string contents, drop comments, keep structure
# --------------------------------------------------------------------------
def code_only(raw_lines):
    """Same number of lines as the input, with string contents blanked and comments dropped.

    Braces / parentheses of the code remain, so structure (blocks, signatures)
    can be parsed without being misled by braces inside literals.
    """
    out = []
    stack = []   # ['str'] | ['raw'] | ['code', brace_depth] for ${...} templates
    in_block = False
    for raw in raw_lines:
        res = []
        i, n = 0, len(raw)
        while i < n:
            if in_block:  # inside a multi-line /* ... */ comment
                j = raw.find('*/', i)
                if j < 0:
                    break
                in_block = False
                i = j + 2
                continue
            mode = stack[-1][0] if stack else 'code'
            if mode == 'code':
                if raw.startswith('//', i):
                    break
                if raw.startswith('/*', i):
                    in_block = True
                    i += 2
                    continue
                if raw.startswith('"""', i):
                    stack.append(['raw']); res.append('""'); i += 3; continue
                if raw[i] == '"':
                    stack.append(['str']); res.append('"'); i += 1; continue
                if raw[i] == "'":
                    # char literal: '\n' closes at i+3, '\u0041' at i+7, 'x' at i+2
                    start = i + 7 if raw[i + 1:i + 3] == '\\u' else (i + 3 if raw[i + 1:i + 2] == '\\' else i + 2)
                    k = raw.find("'", start)
                    i = n if k < 0 else k + 1
                    res.append("''")
                    continue
                if raw[i] == '{':
                    if stack:
                        stack[-1][1] += 1
                    res.append('{'); i += 1; continue
                if raw[i] == '}':
                    if stack:
                        if stack[-1][1] == 0:
                            stack.pop(); res.append(' '); i += 1; continue
                        stack[-1][1] -= 1
                    res.append('}'); i += 1; continue
                res.append(raw[i]); i += 1
            elif mode == 'str':
                if raw.startswith('${', i):
                    stack.append(['code', 0]); res.append('$'); i += 2; continue
                if raw[i] == '\\':
                    res.append('  '); i += 2; continue
                if raw[i] == '"':
                    stack.pop(); res.append('"'); i += 1; continue
                res.append(' '); i += 1
            else:  # raw string
                if raw.startswith('${', i):
                    stack.append(['code', 0]); res.append('$'); i += 2; continue
                if raw.startswith('"""', i):
                    stack.pop(); res.append('""'); i += 3; continue
                res.append(' '); i += 1
        out.append(''.join(res))
    return out


def indent_of(line):
    return len(line) - len(line.lstrip(' '))


class Source:
    """A source file snapshot with an index of declarations (1-based line ranges)."""

    def __init__(self, text, label=''):
        self.lines = [l.rstrip('\r').replace('\t', '    ') for l in text.split('\n')]
        if self.lines and self.lines[-1] == '':
            self.lines.pop()
        self.code = code_only(self.lines)
        n = len(self.lines)
        self.n = n
        self.ind = [indent_of(l) for l in self.lines]
        self.depth_start, self.depth_end, self.pb_start = [0] * n, [0] * n, [0] * n
        d = p = 0
        for k, c in enumerate(self.code):
            self.depth_start[k], self.pb_start[k] = d, p
            d += c.count('{') - c.count('}')
            p += c.count('(') + c.count('[') - c.count(')') - c.count(']')
            self.depth_end[k] = d
        self.decls = []
        for i, c in enumerate(self.code):
            m = FUN_RE.match(c)
            if m:
                self._add('fun', m.group(1) or m.group(2), i, m.end(0)); continue
            m = CLASS_RE.match(c) or OBJECT_RE.match(c) or TYPEALIAS_RE.match(c)
            if m:
                name = m.group(1) or 'companion object'
                self._add('type', name, i, m.end(0) if m.re is OBJECT_RE else m.end(1))
        covered = [(x['start'], x['end']) for x in self.decls if x['kind'] == 'fun']
        for i, c in enumerate(self.code):
            if not c.strip() or self.pb_start[i] != 0:
                continue
            if any(s <= i + 1 <= e for s, e in covered):
                continue
            m = PROP_RE.match(c)
            if m:
                self._add_prop(m.group(1), i)
        self.decls.sort(key=lambda x: (x['start'], -x['end']))
        for x in self.decls:
            x['hash'] = hashlib.md5(' '.join(self.text(x).split()).encode('utf-8')).hexdigest()

    def _extend_up(self, i):
        s = i
        while s > 0:
            prev = self.lines[s - 1]
            if not prev.strip() or self.ind[s - 1] != self.ind[i] or not ABOVE_RE.match(prev.strip()):
                break
            s -= 1
        return s

    def _add(self, kind, name, i, col):
        code, start = self.code, self._extend_up(i)
        pb, seen, k, c = 0, False, i, col
        body, bl = 'none', i
        while True:
            line = code[k]
            while c < len(line):
                ch = line[c]
                if ch in '([':
                    pb += 1; seen = True
                elif ch in ')]':
                    pb -= 1
                elif pb == 0:
                    if ch == '{':
                        body, bl = 'block', k
                        break
                    if ch == '=' and line[c + 1:c + 2] != '=' and (c == 0 or line[c - 1] not in '=!<>+-*/%&|^'):
                        # `= withContext(...) { … }` style: expression body that opens a brace block is
                        # bounded by brace depth (it may contain blank lines), like a normal block body
                        rest = line[c:]
                        body, bl = ('block' if rest.count('{') - rest.count('}') > 0 else 'expr'), k
                        break
                c += 1
            if body != 'none' or k + 1 >= self.n:
                bl = k
                break
            nxt = self.code[k + 1]
            if pb > 0 or (nxt.strip() and self.ind[k + 1] > self.ind[i]):
                k, c = k + 1, 0
                continue
            bl = k
            break
        if body == 'block':
            base = self.depth_start[bl]
            end = bl
            while end < self.n and self.depth_end[end] != base:
                end += 1
            end = min(end, self.n - 1)
        elif body == 'expr':
            # expression body: lines belong to it while any bracket opened after `=` is unclosed
            # (lambda / withContext { … } blocks may contain blank lines) or while they are indented
            # continuation lines of the expression
            end, brace, paren = bl, 0, 0
            seg = code[bl][c:]
            brace += seg.count('{') - seg.count('}')
            paren += seg.count('(') + seg.count('[') - seg.count(')') - seg.count(']')
            while end + 1 < self.n:
                nxt = self.code[end + 1]
                if brace <= 0 and paren <= 0 and not (nxt.strip() and self.ind[end + 1] > self.ind[i]):
                    break
                end += 1
                brace += code[end].count('{') - code[end].count('}')
                paren += code[end].count('(') + code[end].count('[') - code[end].count(')') - code[end].count(']')
        else:
            end = bl
        self.decls.append({'kind': kind, 'name': name, 'start': start + 1, 'end': end + 1, 'decl': i + 1})

    def _add_prop(self, name, i):
        start, end = self._extend_up(i), i
        while end + 1 < self.n and self.lines[end + 1].strip() and self.ind[end + 1] > self.ind[i]:
            end += 1
        self.decls.append({'kind': 'prop', 'name': name, 'start': start + 1, 'end': end + 1, 'decl': i + 1})

    def text(self, d):
        return '\n'.join(self.lines[d['start'] - 1:d['end']])

    def sig(self, d):
        return self.code[d['decl'] - 1].strip()

    def owner(self, d):
        cs = [x['name'] for x in self.decls if x['kind'] == 'type' and x['start'] <= d['start'] and d['end'] <= x['end']]
        return cs[-1] if cs else ''

    def innermost(self, ln):
        best = None
        for d in self.decls:
            if d['start'] <= ln <= d['end'] and (best is None or d['end'] - d['start'] < best['end'] - best['start']):
                best = d
        return best


# --------------------------------------------------------------------------
# diff parsing
# --------------------------------------------------------------------------
def parse_patch(text):
    files, lines, i = [], text.split('\n'), 0
    while i < len(lines):
        if not lines[i].startswith('diff --git '):
            i += 1
            continue
        f = {'old': None, 'new': None, 'status': 'M', 'hunks': [], 'binary': False}
        files.append(f)
        s = lines[i][len('diff --git '):]
        if not s.startswith('"') and ' b/' in s:  # default paths; binary files have no ---/+++ lines
            cut = s.rfind(' b/')
            f['old'], f['new'] = s[2:cut] if s.startswith('a/') else s[:cut], s[cut + 3:]
        i += 1
        # header lines run until the first hunk OR the next file's header (binary files have no hunks)
        while i < len(lines) and not lines[i].startswith('@@') and not lines[i].startswith('diff --git '):
            h = lines[i]
            if h.startswith('rename from '):
                f['old'], f['status'] = h[12:], 'R'
            elif h.startswith('rename to '):
                f['new'] = h[10:]
            elif h.startswith('copy from '):
                f['old'], f['status'] = h[10:], 'C'
            elif h.startswith('copy to '):
                f['new'] = h[8:]
            elif h.startswith('new file mode'):
                f['status'] = 'A'
            elif h.startswith('deleted file mode'):
                f['status'] = 'D'
            elif h.startswith('Binary files') or h.startswith('GIT binary patch'):
                f['binary'] = True
            elif h.startswith('--- '):
                p = h[4:]
                f['old'] = None if p == '/dev/null' else (p[2:] if p.startswith('a/') else p)
            elif h.startswith('+++ '):
                p = h[4:]
                f['new'] = None if p == '/dev/null' else (p[2:] if p.startswith('b/') else p)
            i += 1
        while i < len(lines) and lines[i].startswith('@@'):
            m = HUNK_RE.match(lines[i])
            h = {'a': int(m.group(1)), 'b': int(m.group(2) or 1),
                 'c': int(m.group(3)), 'd': int(m.group(4) or 1), 'lines': []}
            f['hunks'].append(h)
            i += 1
            while i < len(lines) and not lines[i].startswith('@@') and not lines[i].startswith('diff --git '):
                if not lines[i].startswith('\\ No newline at end of file'):
                    h['lines'].append(lines[i])
                i += 1
    for f in files:
        f['add'] = sum(1 for h in f['hunks'] for l in h['lines'] if l.startswith('+'))
        f['del'] = sum(1 for h in f['hunks'] for l in h['lines'] if l.startswith('-'))
    return files


def hunk_lines(hunks):
    """Yield (img, line_no, text) in diff order; img is 'post' for + lines, 'pre' for - lines."""
    for h in hunks:
        pl, ql = h['a'], h['c']
        for l in h['lines']:
            if l.startswith('+'):
                yield 'post', ql, l
                ql += 1
            elif l.startswith('-'):
                yield 'pre', pl, l
                pl += 1


def pair_decls(pre, post):
    """Return (added, deleted, modified) with modified as (pre_decl, post_decl).

    Identical (kind, name, body hash) pairs are unchanged. Remaining declarations
    are grouped by (kind, name): a group on both sides is "modified" (overloads
    paired by text similarity), the leftovers on one side are added / deleted.
    """
    used_pre, used_post, pre_by_hash = set(), set(), {}
    for j, d in enumerate(pre.decls):
        pre_by_hash.setdefault((d['kind'], d['name'], d['hash']), []).append(j)
    for k, d in enumerate(post.decls):
        lst = pre_by_hash.get((d['kind'], d['name'], d['hash']))
        if lst:
            used_pre.add(lst.pop(0))
            used_post.add(k)
    groups = {}
    for j, d in enumerate(pre.decls):
        if j not in used_pre:
            groups.setdefault((d['kind'], d['name']), ([], []))[0].append(j)
    for k, d in enumerate(post.decls):
        if k not in used_post:
            groups.setdefault((d['kind'], d['name']), ([], []))[1].append(k)
    added, deleted, modified = [], [], []
    for (ps, qs) in groups.values():
        if ps and qs:
            order = list(zip(ps, qs))
            if len(ps) > 1 and len(ps) <= 6:
                best = None
                for perm in itertools.permutations(ps):
                    score = sum(difflib.SequenceMatcher(None, pre.text(pre.decls[j]), post.text(post.decls[k])).quick_ratio()
                                for j, k in zip(perm, qs))
                    if best is None or score > best[0]:
                        best = (score, perm)
                order = list(zip(best[1], qs))
            for j, k in order:
                modified.append((pre.decls[j], post.decls[k]))
            for j in ps:
                if all(j != x for x, _ in order):
                    deleted.append(pre.decls[j])
            for k in qs[len(order):]:
                added.append(post.decls[k])
        else:
            deleted.extend(pre.decls[j] for j in ps)
            added.extend(post.decls[k] for k in qs)
    return added, deleted, modified


def changed_lines(a_text, b_text):
    a, b, dl = a_text.split('\n'), b_text.split('\n'), []
    for tag, i1, i2, j1, j2 in difflib.SequenceMatcher(None, a, b, autojunk=False).get_opcodes():
        if tag in ('replace', 'delete'):
            dl.extend('- ' + x for x in a[i1:i2])
        if tag in ('replace', 'insert'):
            dl.extend('+ ' + x for x in b[j1:j2])
    return dl


# --------------------------------------------------------------------------
# commit walking
# --------------------------------------------------------------------------
LOG_FORMAT = '%H%x1f%h%x1f%an%x1f%ae%x1f%aI%x1f%s%x1f%b%x1e'


def _parse_log(raw):
    out = []
    for rec in raw.split('\x1e'):
        if not rec.strip():
            continue
        full, short, an, ae, aI, subject, body = rec.lstrip('\n').split('\x1f')
        body = '\n'.join(l for l in body.split('\n') if l.strip() and not l.startswith('Co-Authored-By')).strip()
        out.append({'hash': full, 'short': short, 'author': an, 'email': ae, 'date': aI,
                    'subject': subject, 'body': body, 'parent': None})
    return out


def list_commits(repo, rev_range=None, skip_only_paths=()):
    """Commits in oldest-first order, merges left out.

    A commit whose changed paths are all in ``skip_only_paths`` is left out too
    (used for the record document itself, so it does not document its own updates).
    """
    args = ['log', '--reverse', '--no-merges', '--format=' + LOG_FORMAT]
    if rev_range in (None, '', 'HEAD'):
        args.append('--root')
    if rev_range:
        args.append(rev_range)
    commits = _parse_log(git(repo, *args))
    for c in commits:
        parents = git(repo, 'rev-list', '--parents', '-n', '1', c['hash']).split()[1:]
        c['parent'] = parents[0] if parents else None
    if skip_only_paths:
        skip = set(skip_only_paths)
        kept = []
        for c in commits:
            # --root: a root commit has no parent, diff-tree would print nothing without it
            paths = {p for p in git(repo, 'diff-tree', '--root', '--no-commit-id', '--name-only', '-r', c['hash']).split('\n') if p}
            if paths - skip:
                kept.append(c)
        commits = kept
    return commits


def has_direct(src, d, lns):
    return any(d['start'] <= ln <= d['end'] and src.innermost(ln) is d for ln in lns)


def extract_commit(repo, meta):
    """Function-level change record of one commit (see module docstring)."""
    full, short, parent = meta['hash'], meta['short'], meta['parent']
    files = parse_patch(git(repo, 'diff-tree', '-r', '--root', '-M', '-p', '-U0', '--no-color', full))
    added_f, deleted_f, modified_f, type_changes, other, nontk = [], [], [], [], [], []
    for f in files:
        path = f['new'] or f['old']
        if not path.endswith('.kt') or f['binary']:
            nontk.append(f)
            continue
        pre = Source(git(repo, 'show', '%s:%s' % (parent, f['old'])), '%s:%s' % (parent[:7], f['old'])) \
            if (parent and f['old'] is not None) else Source('')
        post = Source(git(repo, 'show', '%s:%s' % (full, f['new'])), '%s:%s' % (short, f['new'])) \
            if f['new'] is not None else Source('')
        added, deleted, modified = pair_decls(pre, post)
        hl = list(hunk_lines(f['hunks']))
        plus = [ln for img, ln, _ in hl if img == 'post']
        minus = [ln for img, ln, _ in hl if img == 'pre']
        for d in added:
            if d['kind'] == 'fun':
                added_f.append((path, post, d))
            else:
                type_changes.append(('新增', path, d, post))
        for d in deleted:
            if d['kind'] == 'fun':
                deleted_f.append((path, pre, d))
            else:
                type_changes.append(('删除', path, d, pre))
        for p, q in modified:
            if p['kind'] == 'fun':
                modified_f.append((path, pre, post, p, q))
            elif p['kind'] == 'prop' and (has_direct(post, q, plus) or has_direct(pre, p, minus)):
                type_changes.append(('修改', path, q, post, pre, p))
        for img, ln, text in hl:  # diff order keeps - / + lines interleaved as in the patch
            src = post if img == 'post' else pre
            inner = src.innermost(ln)
            if inner is not None and inner['kind'] != 'type':
                continue
            scope = ('类 `%s`（非函数行）' % inner['name']) if inner is not None else '文件级（import/顶层声明等）'
            key = (path, scope)
            for o in other:
                if o[0] == key:
                    o[1].append(text)
                    break
            else:
                other.append([key, [text]])
    return {
        **meta,
        'files': [{'status': ST_CN.get(f['status'], f['status']), 'path': f['new'] or f['old'], 'old': f['old'],
                   'add': f['add'], 'del': f['del'], 'binary': f['binary']} for f in files],
        # *_src / _decl keep the source snapshot and declaration range the summary is derived from
        'added': [{'name': d['name'], 'path': path, 'line': d['start'], 'end': d['end'], 'owner': s.owner(d),
                   'sig': s.sig(d), '_src': s, '_decl': d} for path, s, d in added_f],
        'deleted': [{'name': d['name'], 'path': path, 'line': d['start'], 'end': d['end'],
                     'sig': s.sig(d), '_src': s, '_decl': d} for path, s, d in deleted_f],
        'modified': [{'name': q['name'], 'path': path, 'line': q['start'], 'end': q['end'], 'owner': post.owner(q),
                      'sig': post.sig(q), '_src': post, '_decl': q, '_pre': pre, '_old': old}
                     for path, pre, post, old, q in modified_f],
        'types': [{'status': it[0], 'kind': KIND_CN[it[2]['kind']], 'name': it[2]['name'], 'path': it[1]} for it in type_changes],
        'other': [{'path': k[0], 'scope': k[1], 'lines': len(ls)} for k, ls in other],
        'nontk': [{'status': ST_CN.get(f['status'], f['status']), 'path': f['new'] or f['old'],
                   'add': f['add'], 'del': f['del'], 'binary': f['binary']} for f in nontk],
    }
