"""Rule-based Chinese summaries of changed Kotlin functions (no LLM, no guesses).

概括        first sentence of the KDoc above the declaration ("无 KDoc" otherwise)
输入        parameter list taken from the signature
输出        declared return type; Unit / Composable functions describe the side effect
数据库操作  SQLite / SQL calls found in the function body, with the tables they touch
"""
import re

from .kotlin_diff import short_path

MODIFIERS = {'suspend', 'operator', 'infix', 'override', 'inline', 'tailrec', 'external', 'open', 'abstract'}
KDOC_MARK = re.compile(r'^\s*/?\*+/?')
FUN_KW = re.compile(r'\bfun\b')
STRING_LITERAL = re.compile(r'"""(?:.|\n)*?"""|"(?:\\.|[^"\\\n])*"')
TABLE = r'[$\w.{}]+'
SQL_PATTERNS = [
    ('SELECT', re.compile(r'\bSELECT\b(.*?)\bFROM\s+(' + TABLE + ')', re.S | re.I)),
    ('INSERT', re.compile(r'\bINSERT\s+(?:OR\s+\w+\s+)?INTO\s+(' + TABLE + ')', re.I)),
    ('DELETE', re.compile(r'\bDELETE\s+FROM\s+(' + TABLE + ')', re.I)),
    ('UPDATE', re.compile(r'\bUPDATE\s+(' + TABLE + r')\s+SET\b', re.I)),
    ('CREATE TABLE', re.compile(r'\bCREATE\s+(?:TEMP\s+|TEMPORARY\s+)?TABLE\s+(?:IF\s+NOT\s+EXISTS\s+)?(' + TABLE + ')', re.I)),
    ('DROP TABLE', re.compile(r'\bDROP\s+TABLE\s+(?:IF\s+EXISTS\s+)?(' + TABLE + ')', re.I)),
    ('PRAGMA', re.compile(r'\bPRAGMA\s+([\w_]+(?:\([^)]*\))?)', re.I)),
]
DB_API = re.compile(r'\b(rawQuery|rawQueryWithFactory|execSQL|compileStatement|openDatabase|openOrCreateDatabase)\s*\(')
# calls on something that looks like a database handle; the first string argument is usually the table
DB_OBJECT = re.compile(
    r'\b(\w+)\s*\??\.(query|insert|insertOrThrow|insertWithOnConflict|delete|update)\s*\(\s*(?:"(\w+)")?')
DB_RECEIVER = re.compile(r'(?i)(^db$|database$|[a-z]db$|^mdb$)')
NO_KDOC = '（源码无 KDoc 说明）'


def md(text):
    """Make arbitrary text safe inside a Markdown table cell."""
    return re.sub(r'\s+', ' ', str(text)).strip().replace('|', '\\|')


# --------------------------------------------------------------------------
# signature
# --------------------------------------------------------------------------
def _is_body_eq(line, i):
    """True for the `=` that starts an expression body (not ==, <=, => ...)."""
    return line[i] == '=' and line[i + 1:i + 2] != '=' and (i == 0 or line[i - 1] not in '=!<>+-*/%&|^')


def _is_open_angle(text, i):
    """`<` that opens a generic argument list (`Map<`, `List<List<`), not a comparison."""
    return i > 0 and (text[i - 1].isalnum() or text[i - 1] in '>]')


def signature_text(src, d):
    """Declaration up to the body start (multi-line signatures are joined).

    Built from the raw lines rather than the blanked ones, so string literals
    (default argument values) stay visible.
    """
    parts, depth, opened, closed = [], 0, False, False
    for k in range(d['decl'] - 1, src.n):
        line, buf, stop = src.lines[k], [], False
        for i, ch in enumerate(line):
            if ch in '([':
                depth += 1
                opened = True
            elif ch in ')]':
                depth -= 1
                if depth == 0 and opened:
                    closed = True
            elif closed and depth == 0 and (ch == '{' or _is_body_eq(line, i)):
                stop = True
                break
            buf.append(ch)
        parts.append(''.join(buf))
        if stop or (closed and depth == 0 and (k + 1 >= src.n or src.ind[k + 1] <= src.ind[d['decl'] - 1])):
            break
    return ' '.join(parts)


def _split_top(text, sep=','):
    """Split on ``sep`` that is outside (), [], {} and <...>."""
    out, cur, depth, angle = [], '', 0, 0
    for i, ch in enumerate(text):
        if ch in '([{':
            depth += 1
        elif ch in ')]}':
            depth -= 1
        elif ch == '<' and _is_open_angle(text, i):
            angle += 1
        elif ch == '>' and angle and text[i - 1] != '-':
            angle -= 1
        if ch == sep and depth == 0 and angle == 0:
            out.append(cur)
            cur = ''
        else:
            cur += ch
    out.append(cur)
    return [p.strip() for p in out if p.strip()]


def _split_default(param):
    depth, angle = 0, 0
    for i, ch in enumerate(param):
        if ch in '([{':
            depth += 1
        elif ch in ')]}':
            depth -= 1
        elif ch == '<' and _is_open_angle(param, i):
            angle += 1
        elif ch == '>' and angle and param[i - 1] != '-':
            angle -= 1
        elif depth == 0 and _is_body_eq(param, i):
            return param[:i].strip(), param[i + 1:].strip()
    return param.strip(), None


def _split_name_type(head):
    depth = 0
    for i, ch in enumerate(head):
        if ch in '([{':
            depth += 1
        elif ch in ')]}':
            depth -= 1
        elif ch == ':' and depth == 0 and head[i + 1:i + 2] != ':':
            return head[:i].strip(), head[i + 1:].strip()
    return head.strip(), ''


def _matching_paren(text):
    """``text`` starts right after an opening paren: return (inside, remainder)."""
    depth, i = 1, 0
    while i < len(text) and depth:
        if text[i] == '(':
            depth += 1
        elif text[i] == ')':
            depth -= 1
        i += 1
    return (text[:i - 1], text[i:].strip()) if depth == 0 else (text, '')


def parse_signature(text):
    """Break a ``fun`` declaration into name, parameters, return type, annotations."""
    m = FUN_KW.search(text)
    if not m:
        return None
    head, rest = text[:m.start()], text[m.end():].lstrip()
    annotations = [a.lstrip('@') for a in re.findall(r'@[\w.]+', head)]
    modifiers = sorted(set(re.findall(r'\b\w+\b', re.sub(r'@[\w.]+\s*(?:\([^)]*\))?', ' ', head))) & MODIFIERS)
    if rest.startswith('<'):
        depth, i = 0, 0
        while i < len(rest):
            depth += (rest[i] == '<') - (rest[i] == '>')
            i += 1
            if depth == 0:
                break
        rest = rest[i:].lstrip()
    m = re.match(r'(.*?)(?:`([^`]+)`|([A-Za-z_]\w*))\s*(?:<[^()]*?>)?\s*\(', rest)
    if not m:
        return None
    params_text, tail = _matching_paren(rest[m.end():])
    ret = 'Unit'
    if tail.startswith(':'):
        r, cut = tail[1:], len(tail)
        for i, ch in enumerate(r):
            if ch == '{' or _is_body_eq(r, i):
                cut = i
                break
        ret = r[:cut].strip()
    elif tail.startswith('='):
        ret = ''
    params = []
    for p in _split_top(params_text):
        head, default = _split_default(p)
        name, typ = _split_name_type(head)
        params.append((name, typ, default))
    return {
        'name': m.group(2) or m.group(3),
        'receiver': m.group(1).strip().rstrip('.').strip(),
        'params': params,
        'ret': ret,
        'annotations': annotations,
        'modifiers': modifiers,
    }


# --------------------------------------------------------------------------
# KDoc
# --------------------------------------------------------------------------
def kdoc(src, d):
    """First sentence of the KDoc block attached to a declaration ('' when there is none)."""
    k = d['start'] - 2   # line above the declaration (annotations without arguments are part of `start`)
    while k >= 0 and src.lines[k].strip().startswith('@'):
        k -= 1
    if k < 0 or not src.lines[k].rstrip().endswith('*/'):
        return ''
    j = k   # walk up over the "* ..." continuation lines to the line that opens the comment
    while j >= 0 and src.lines[j].lstrip().startswith('*'):
        j -= 1
    if j < 0 or '/**' not in src.lines[j]:
        return ''
    text = ' '.join(KDOC_MARK.sub('', l).strip() for l in src.lines[j:k + 1]).replace('*/', ' ')
    text = re.split(r'\s@[a-z]', re.sub(r'\s+', ' ', text).strip())[0].strip()
    if not text:
        return ''
    end = re.search(r'[。！？]|(?<=\.)\s', text)
    sentence = text[:end.end()].strip() if end else text
    return sentence if len(sentence) <= 160 else sentence[:159] + '…'


# --------------------------------------------------------------------------
# column texts
# --------------------------------------------------------------------------
def describe_input(sig):
    if not sig['params']:
        return '无参'
    items = []
    for name, typ, default in sig['params']:
        item = '`%s`' % name + (': `%s`' % typ if typ else '') + ('（默认 `%s`）' % default if default else '')
        items.append(item)
    return '，'.join(items)


def describe_output(sig):
    if 'Composable' in sig['annotations']:
        return '无返回；Compose 组件（渲染内容见源码）'
    if sig['ret'] == 'Unit':
        return '无返回值（`Unit`）'
    if not sig['ret']:
        return '返回类型由表达式函数体推断（见源码）'
    return '返回 `%s`' % sig['ret']


def describe_db(src, d):
    """SQLite / SQL usage directly inside the function body ('—' when there is none)."""
    text = src.text(d)
    apis = {m.group(1) for m in DB_API.finditer(text)}
    for m in DB_OBJECT.finditer(text):
        if DB_RECEIVER.search(m.group(1)):
            apis.add(m.group(2) + (' %s' % m.group(3) if m.group(3) else ''))
    statements = []
    for literal in STRING_LITERAL.finditer(text):
        body = literal.group(0)
        for op, pattern in SQL_PATTERNS:
            for m in pattern.finditer(body):
                if op == 'SELECT':
                    columns = re.sub(r'\s+', ' ', m.group(1)).strip()
                    head = 'SELECT %s FROM %s' % (columns if len(columns) <= 40 else '…', m.group(2))
                else:
                    head = '%s %s' % (op, m.group(1))
                if head not in statements:
                    statements.append(head)
    if not apis and not statements:
        return '—'
    if 'mqtt_log' in text or src.owner(d) == 'MqttLogStore':
        store = '`mqtt_log`（App 本地 SQLite）'
    elif re.search(r'gateway\.db|database_rexsdk|remote_|openDatabase', text):
        store = '网关侧数据库文件（拉取到本地后打开）'
    else:
        store = 'SQLite'
    parts = [store] + ['`%s`' % a for a in sorted(apis)] + ['`%s`' % s for s in statements[:4]]
    return '；'.join(parts)[:240]


def summarize_function(src, d):
    sig = parse_signature(signature_text(src, d))
    if sig is None:
        return NO_KDOC, '（签名无法解析，见源码）', '（签名无法解析，见源码）', describe_db(src, d)
    return kdoc(src, d) or NO_KDOC, describe_input(sig), describe_output(sig), describe_db(src, d)


# --------------------------------------------------------------------------
# commit-level texts
# --------------------------------------------------------------------------
def _names(items, limit=8):
    names = ['`%s`' % i['name'] for i in items]
    return '、'.join(names[:limit]) + ('等 %d 个' % len(names) if len(names) > limit else '')


def commit_description(c):
    """Two paragraphs: what the commit message says, and the objective size of the change."""
    closing = '。！？.;；'
    text = '提交标题：%s' % c['subject']
    body = [re.sub(r'^[-*]\s+', '', l.strip()) for l in c['body'].split('\n') if l.strip()]
    if body:
        text += '。提交正文：' + ' '.join(body)
    lines = [text + ('' if text[-1] in closing else '。')]
    changes = []
    if c['added']:
        changes.append('新增函数 %d 个（%s）' % (len(c['added']), _names(c['added'])))
    if c['deleted']:
        changes.append('删除函数 %d 个（%s）' % (len(c['deleted']), _names(c['deleted'])))
    if c['modified']:
        changes.append('修改函数 %d 个（%s）' % (len(c['modified']), _names(c['modified'])))
    if not changes:
        changes.append('未新增 / 删除 / 修改 Kotlin 函数')
    extra = len(c['types']), len(c['other']), len(c['nontk'])
    tail = '；另有类型 / 属性变更 %d 处、非函数行改动 %d 处、非 Kotlin 文件 %d 个' % extra if any(extra) else ''
    lines.append('本次提交变更 %d 个文件（+%d / −%d 行）：%s%s。' % (
        len(c['files']), sum(f['add'] for f in c['files']), sum(f['del'] for f in c['files']), '，'.join(changes), tail))
    return lines


def other_notes(c):
    notes = []
    groups = {}
    for t in c['types']:
        groups.setdefault((t['status'], t['kind']), []).append(t)
    for (status, kind), items in groups.items():
        notes.append('- %s%s：%s' % (status, kind, '、'.join(
            '`%s`（`%s`）' % (t['name'], short_path(t['path'])) for t in items)))
    if c['other']:
        notes.append('- 非函数行改动：%s' % '；'.join(
            '`%s`（%s，%d 行）' % (short_path(o['path']), o['scope'], o['lines']) for o in c['other']))
    if c['nontk']:
        notes.append('- 非 Kotlin 文件：%s' % '、'.join(
            '%s `%s`（+%d/−%d）' % (f['status'], short_path(f['path']), f['add'], f['del']) for f in c['nontk']))
    return notes or ['无。']


def function_rows(c):
    """Markdown rows of the 函数概括 table: 新增 → 删除 → 修改, in extraction order."""
    rows = []
    for status, items in (('新增', c['added']), ('删除', c['deleted']), ('修改', c['modified'])):
        for it in items:
            summary, inp, out, db = summarize_function(it['_src'], it['_decl'])
            rows.append('| `%s`（%s） | %s | %s | %s | %s |' % (
                it['name'], status, md(summary), md(inp), md(out), md(db)))
    return rows
