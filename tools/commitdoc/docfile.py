"""Append new commit sections to ``docs/git提交记录文档.md``.

Sections already in the document are never rewritten; only the scaffolding
around them (meta table, statistics, table of contents, database index) is
regenerated, and new sections are inserted into the chapter of their date.
"""
import datetime
import os
import re

from . import summarize
from .kotlin_diff import extract_commit, list_commits, short_path

DOC_NAME = 'docs/git提交记录文档.md'
HEADER = '| 函数 | 概括 | 输入 | 输出 | 数据库操作 |'
CN = '一二三四五六七八九十'
APPENDIX_HEADING = '## 附录：涉及数据库操作的函数索引'
SECTION_RE = re.compile(r'^### (\d+)\. `([0-9a-f]+)` ')
CHAPTER_RE = re.compile(r'^## (.+?)、(\d{4}-\d{2}-\d{2})（(\d+) 个提交）$')
TOC_CHAPTER_RE = re.compile(r'^- \*\*(.+?)、(\d{4}-\d{2}-\d{2})（(\d+) 个提交）\*\*$')
TOC_ENTRY_RE = re.compile(r'^  - \[(\d+)\. `([0-9a-f]+)` (.*)\]\(#commit-\d+\)$')
STAT_ROW_RE = re.compile(r'^\| (\d{4}-\d{2}-\d{2}) \| (\d+) \| (\d+) \| (\d+) \| (\d+) \| (\d+) \| (\d+) \| (\d+) \|$')
RANGE_RE = re.compile(r'^\| 提交范围 \| `(\w+)` → `\w+`，共 \*\*(\d+)\*\* 个提交（(\S+) → \S+） \|$')
AUTO_NOTE_PREFIX = '- 自第 '


def chapter_label(n):
    return CN[n] if n < 10 else str(n + 1)


def split_cells(line):
    s = line.strip()[1:-1]
    cells, cur, i = [], '', 0
    while i < len(s):
        if s[i] == '\\' and i + 1 < len(s) and s[i + 1] == '|':
            cur += '|'; i += 2; continue
        if s[i] == '|':
            cells.append(cur); cur = ''; i += 1; continue
        cur += s[i]; i += 1
    cells.append(cur)
    return [c.strip() for c in cells]


def db_index_rows(idx, short, rows):
    out = []
    for r in rows:
        cells = split_cells(r)
        if len(cells) == 5 and cells[4] not in ('—', '-', '无'):
            out.append('| [%d `%s`](#commit-%03d) | %s | %s |' % (
                idx, short, idx, cells[0], cells[4].replace('|', '\\|')))
    return out


# --------------------------------------------------------------------------
# one section
# --------------------------------------------------------------------------
def render_section(c, idx):
    """Markdown lines of one commit section plus its 函数概括 rows."""
    add, del_ = sum(f['add'] for f in c['files']), sum(f['del'] for f in c['files'])
    dt = datetime.datetime.fromisoformat(c['date'])
    out = ['<a id="commit-%03d"></a>' % idx, '', '### %d. `%s` %s' % (idx, c['short'], c['subject']), '']
    out.append('**时间**：%s　**作者**：%s　**变更规模**：%d 个文件，+%d / −%d 行' % (
        dt.strftime('%Y-%m-%d %H:%M:%S %z'), c['author'], len(c['files']), add, del_))
    out += ['', '#### %d.1 提交更改描述' % idx, ''] + summarize.commit_description(c)

    out += ['', '#### %d.2 更改文件' % idx, '', '| 状态 | 文件 | +新增行 | −删除行 |', '|---|---|---|---|']
    for f in c['files']:
        label = f['path'] + ('（原 `%s`）' % short_path(f['old']) if f['old'] and f['old'] != f['path'] else '')
        if f['binary']:
            out.append('| %s | `%s` | 二进制 | 二进制 |' % (f['status'], short_path(label)))
        else:
            out.append('| %s | `%s` | %d | %d |' % (f['status'], short_path(label), f['add'], f['del']))

    lists = (('新增', c['added']), ('删除', c['deleted']), ('修改', c['modified']))
    out += ['', '#### %d.3 更改函数（新增 / 删除 / 修改）' % idx, '']
    if any(lst for _, lst in lists):
        out += ['| 变更类型 | 函数 | 位置 |', '|---|---|---|']
        for status, lst in lists:
            for f in lst:
                out.append('| %s | `%s` | `%s:%d`%s |' % (
                    status, f['name'], short_path(f['path']), f['line'], '（父提交行号）' if status == '删除' else ''))
    else:
        out.append('本次提交未新增 / 删除 / 修改任何 Kotlin 函数（仅涉及类型、属性、非函数行或非 Kotlin 文件）。')

    out += ['', '#### %d.4 其他变更说明（类型 / 属性 / 非函数行 / 非 Kotlin 文件）' % idx, '']
    out += summarize.other_notes(c)

    rows = summarize.function_rows(c)
    if rows:
        out += ['', '#### %d.5 函数概括（输入 / 输出 / 数据库操作）' % idx, '', HEADER, '|---|---|---|---|---|']
        out += rows
    out.append('')
    return out, rows


def stats_of(c):
    add, del_ = sum(f['add'] for f in c['files']), sum(f['del'] for f in c['files'])
    return [1, len(c['files']), add, del_, len(c['added']), len(c['deleted']), len(c['modified'])]


# --------------------------------------------------------------------------
# reading the existing document
# --------------------------------------------------------------------------
def documented(lines):
    """(highest section number, documented short hashes, hash of that highest section)."""
    count, seen, last = 0, set(), None
    for l in lines:
        m = SECTION_RE.match(l)
        if m:
            seen.add(m.group(2))
            if int(m.group(1)) > count:
                count, last = int(m.group(1)), m.group(2)
    return count, seen, last


def pending(repo, doc_path, to='HEAD'):
    """Commits that are not in the document yet (oldest first)."""
    lines = open(doc_path, encoding='utf-8').read().split('\n')
    count, seen, last = documented(lines)
    doc_rel = os.path.relpath(os.path.abspath(doc_path), os.path.abspath(repo))
    commits = list_commits(repo, (last + '..' + to) if last else None, skip_only_paths=(doc_rel,))
    return [c for c in commits if c['short'][:7] not in seen]


# --------------------------------------------------------------------------
# rewriting the scaffolding
# --------------------------------------------------------------------------
def _apply(lines, new, first_auto_idx):
    """Return the document with ``new`` (list of (idx, meta, section lines, db rows)) added."""
    L = list(lines)
    last = new[-1]
    authors = set()

    # 1. meta table
    first_short, first_date = None, None
    for k, l in enumerate(L):
        m = RANGE_RE.match(l)
        if m:
            first_short, first_date = m.group(1), m.group(3)
            L[k] = '| 提交范围 | `%s` → `%s`，共 **%d** 个提交（%s → %s） |' % (
                first_short, last[1]['short'], last[0], first_date, last[1]['date'][:10])
        elif l.startswith('| 生成时间 |'):
            L[k] = '| 生成时间 | %s |' % datetime.datetime.now().strftime('%Y-%m-%d %H:%M')
        elif l.startswith('| 作者 |'):
            authors = {a.strip() for a in l.strip()[1:-1].split('|')[1].split('、')} - {''}
            L[k] = '| 作者 | %s |' % '、'.join(sorted(authors | {c[1]['author'] for c in new}))
    if first_short is None:
        raise ValueError('文档缺少「提交范围」元信息行，无法增量更新')

    # 2. a note in 文档说明 about rule-generated sections
    if first_auto_idx is not None and not any(l.startswith(AUTO_NOTE_PREFIX) for l in L):
        k = L.index('## 统计')
        while not L[k - 1].strip():
            k -= 1
        L.insert(k, AUTO_NOTE_PREFIX + '%d 个提交起，「提交更改描述」与「函数概括」由脚本 `tools/commitdoc/` 按规则自动生成'
                 '（概括取 KDoc 首句，输入 / 输出取自函数签名，数据库操作按函数体内的 SQLite / SQL 调用识别），未经人工或大模型润色。' % first_auto_idx)

    # 3. statistics table
    i = L.index('## 统计')
    while not L[i].startswith('|'):
        i += 1
    start = i + 2
    days, k = {}, start
    while k < len(L) and STAT_ROW_RE.match(L[k]):
        m = STAT_ROW_RE.match(L[k])
        days[m.group(1)] = [int(x) for x in m.groups()[1:]]
        k += 1
    for idx, meta, section, _ in new:
        s = days.setdefault(meta['date'][:10], [0] * 7)
        days[meta['date'][:10]] = [a + b for a, b in zip(s, stats_of(meta['_info']))]
    end = k + 1 if k < len(L) and L[k].startswith('| **合计** |') else k
    rows = ['| %s | %d | %d | %d | %d | %d | %d | %d |' % tuple([d] + days[d]) for d in sorted(days)]
    rows.append('| **合计** | **%d** | **%d** | **%d** | **%d** | **%d** | **%d** | **%d** |' % tuple(
        sum(days[d][n] for d in days) for n in range(7)))
    L[start:end] = rows

    # 4. body chapters: append sections to the chapter of their date (new chapters are created in date order)
    for date in sorted({meta['date'][:10] for _, meta, _, _ in new}):
        section_lines = [line for idx, meta, section, _ in new if meta['date'][:10] == date for line in section]
        heading = next((k for k, l in enumerate(L) if (m := CHAPTER_RE.match(l)) and m.group(2) == date), None)
        if heading is not None:
            at = heading + 1
            while not L[at].startswith('## '):
                at += 1
            L[at:at] = section_lines
        else:
            at = next((k for k, l in enumerate(L) if (m := CHAPTER_RE.match(l)) and m.group(2) > date), L.index(APPENDIX_HEADING))
            L[at:at] = ['## 〇、%s（0 个提交）' % date, ''] + section_lines + ['']   # label/count are fixed in step 6

    # 5. database index appendix
    db = [r for _, meta, _, rows in new for r in rows]
    if db:
        at = len(L)
        while not L[at - 1].strip():
            at -= 1
        L[at:at] = db

    # 6. chapter headings and the table of contents are rebuilt from the sections now present
    chapters = {}
    for k, l in enumerate(L):
        m = CHAPTER_RE.match(l)
        if m:
            chapters[m.group(2)] = k
    order = sorted(chapters)
    for n, date in enumerate(order):
        k = chapters[date]
        count, at = 0, k + 1
        while at < len(L) and not L[at].startswith('## '):
            count += SECTION_RE.match(L[at]) is not None
            at += 1
        L[k] = '## %s、%s（%d 个提交）' % (chapter_label(n), date, count)
    toc = L.index('## 目录')
    entries = {}
    for k, l in enumerate(L):
        m = SECTION_RE.match(l)
        if m:
            entries.setdefault(_date_of(L, k), []).append('  - [%s. `%s` %s](#commit-%03d)' % (
                m.group(1), m.group(2), l[m.end():], int(m.group(1))))
    at = toc + 1
    while not CHAPTER_RE.match(L[at]):
        at += 1
    toc_lines = []
    for n, date in enumerate(order):
        toc_lines.append('- **%s、%s（%d 个提交）**' % (chapter_label(n), date, len(entries.get(date, []))))
        toc_lines.append('')
        toc_lines += entries.get(date, [])
        toc_lines.append('')
    L[toc + 1:at] = [''] + toc_lines   # keep the blank line between "## 目录" and the first chapter
    return L


def _date_of(L, k):
    """Date of the chapter a section heading (index k) belongs to."""
    while k >= 0 and not CHAPTER_RE.match(L[k]):
        k -= 1
    return CHAPTER_RE.match(L[k]).group(2) if k >= 0 else ''


def update(repo, doc_path, to='HEAD', dry_run=False):
    """Add every undocumented commit up to ``to``. Returns (added commits, new text or None)."""
    metas = pending(repo, doc_path, to)
    lines = open(doc_path, encoding='utf-8').read().split('\n')
    count, _, _ = documented(lines)
    first_auto_idx = count + 1 if metas else None
    new = []
    for i, meta in enumerate(metas):
        info = extract_commit(repo, meta)
        meta['_info'] = info
        section, rows = render_section(info, count + i + 1)
        new.append((count + i + 1, meta, section, db_index_rows(count + i + 1, meta['short'], rows)))
    if not new:
        return [], None
    return metas, '\n'.join(_apply(lines, new, first_auto_idx))


def render_plain(repo, doc_path, to='HEAD'):
    """The new sections only (for --dry-run), without touching the document."""
    lines = open(doc_path, encoding='utf-8').read().split('\n')
    count, _, _ = documented(lines)
    out = []
    for i, meta in enumerate(pending(repo, doc_path, to)):
        out += render_section(extract_commit(repo, meta), count + i + 1)[0]
    return '\n'.join(out)
