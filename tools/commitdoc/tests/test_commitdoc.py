"""Tests for the commit-record generator (stdlib unittest, fixture git repositories).

Run from the repository root:  python3 -m unittest discover -s tools/commitdoc/tests -t .
"""
import os
import shutil
import subprocess
import tempfile
import unittest

from tools.commitdoc import docfile, summarize, update
from tools.commitdoc import kotlin_diff as kd


def git(repo, *args):
    subprocess.run(['git', '-C', repo] + list(args), check=True, capture_output=True)


V1 = '''package demo

/** Adds two numbers. Returns the sum. */
fun add(a: Int, b: Int): Int {
    return a + b
}

class Cache {
    val size = 0
}
'''

V2 = '''package demo
import kotlin.math.abs

/** Adds numbers. Handles overflow. */
fun add(a: Int, b: Int, carry: Int = 0): Int {
    // a comment with a brace }
    return a + b + carry
}

/** Says hi. */
fun greet(name: String = "x"): String = "hi $name"

class Cache {
    var size = 0
}
'''

V3 = '''package demo

class Store {
    /** Lists tables. */
    fun tables(db: SQLiteDatabase): List<String> {
        val rows = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null)
        db.delete("mqtt_log", "ts < 0", null)
        return emptyList()
    }

    fun plain() {
        val local = 1
    }

    @Test
    fun `does x when y`() {
        val alsoLocal = 2
    }
}
'''


class RepoCase(unittest.TestCase):
    def setUp(self):
        self.repo = tempfile.mkdtemp(prefix='commitdoc-')
        git(self.repo, 'init', '-q')
        git(self.repo, 'config', 'user.name', 'Tester')
        git(self.repo, 'config', 'user.email', 'tester@example.com')

    def tearDown(self):
        shutil.rmtree(self.repo, ignore_errors=True)

    def write(self, path, text):
        full = os.path.join(self.repo, path)
        os.makedirs(os.path.dirname(full), exist_ok=True)
        with open(full, 'w', encoding='utf-8') as fh:
            fh.write(text)

    def commit(self, subject, body=None):
        git(self.repo, 'add', '-A')
        git(self.repo, *(['commit', '-q', '-m', subject] + (['-m', body] if body else [])))

    def head(self):
        return kd.list_commits(self.repo)[-1]


class LexerTest(unittest.TestCase):
    def test_code_only_blanks_strings_and_drops_comments(self):
        code = kd.code_only([
            'val s = "{ not a brace"',
            '/* { */ val x = 1 // }',
            r"val c = '\u0041'",
            'val t = "${if (a) "{" else "}"}"',
        ])
        self.assertEqual('val s = "' + ' ' * 13 + '"', code[0])   # string contents keep their width
        self.assertEqual(' val x = 1 ', code[1])                   # comments are dropped entirely
        self.assertEqual("val c = ''", code[2])
        self.assertEqual('val t = "$if (a) " " else " " "', code[3])

    def test_declarations_have_kinds_and_ranges(self):
        src = kd.Source(V2)
        self.assertEqual([('fun', 'add'), ('fun', 'greet'), ('type', 'Cache'), ('prop', 'size')],
                         [(d['kind'], d['name']) for d in src.decls])
        self.assertEqual((5, 8), (src.decls[0]['start'], src.decls[0]['end']))   # KDoc is not part of the declaration
        self.assertEqual('Cache', src.owner(src.decls[3]))

    def test_backtick_named_function_is_a_function_and_locals_stay_local(self):
        kinds = {(d['kind'], d['name']) for d in kd.Source(V3).decls}
        self.assertIn(('fun', 'does x when y'), kinds)
        self.assertNotIn(('prop', 'alsoLocal'), kinds)
        self.assertNotIn(('prop', 'local'), kinds)

    def test_pair_decls(self):
        pre, post = kd.Source(V1), kd.Source(V2)
        added, deleted, modified = kd.pair_decls(pre, post)
        self.assertEqual(['greet'], [d['name'] for d in added])
        self.assertEqual([], deleted)
        self.assertEqual(['add', 'Cache', 'size'], [q['name'] for _, q in modified])


class ExtractTest(RepoCase):
    def test_added_modified_and_non_kotlin_files(self):
        self.write('app/src/main/java/com/atlantz/debugassist/demo.kt', V1)
        self.write('README.md', 'hello\n')
        self.commit('feat: first')
        self.write('app/src/main/java/com/atlantz/debugassist/demo.kt', V2)
        self.write('README.md', 'hello world\n')
        self.commit('feat: second', '- adds greet\n- tunes add')
        info = kd.extract_commit(self.repo, self.head())
        self.assertEqual(['修改', '修改'], [f['status'] for f in info['files']])
        self.assertEqual(['README.md', 'demo.kt'], sorted(kd.short_path(f['path']) for f in info['files']))
        self.assertEqual(['greet'], [f['name'] for f in info['added']])
        self.assertEqual(['add'], [f['name'] for f in info['modified']])
        self.assertEqual([], info['deleted'])
        self.assertEqual(['README.md'], [f['path'] for f in info['nontk']])
        self.assertEqual('tunes add', info['body'].split('\n')[-1].replace('- ', ''))

    def test_merge_and_document_only_commits_are_skipped(self):
        self.write('a.kt', V1)
        self.commit('feat: base')
        git(self.repo, 'checkout', '-qb', 'side')
        self.write('b.kt', V3)
        self.commit('feat: side')
        git(self.repo, 'checkout', '-q', 'master')
        self.write('a.kt', V2)
        self.commit('feat: main')
        git(self.repo, 'merge', '-q', '--no-ff', '-m', 'merge side', 'side')
        self.write(docfile.DOC_NAME, '# record\n')
        self.commit('docs: 更新 Git 提交记录文档')
        self.assertEqual(['feat: base', 'feat: side', 'feat: main'],
                         [c['subject'] for c in kd.list_commits(self.repo, skip_only_paths=(docfile.DOC_NAME,))])


class SummarizeTest(unittest.TestCase):
    def sig(self, text):
        return summarize.parse_signature(text)

    def test_signatures(self):
        s = self.sig('suspend fun <T> List<T>.firstOrNull(pred: (T) -> Boolean): T? {')
        self.assertEqual(('firstOrNull', 'List<T>', 'T?'), (s['name'], s['receiver'], s['ret']))
        self.assertEqual([('pred', '(T) -> Boolean', None)], s['params'])
        self.assertIn('suspend', s['modifiers'])

        s = self.sig('fun f(a: Int = 1, b: Map<String, List<Int>>, cb: (Int) -> Unit = {}) = b')
        self.assertEqual([('a', 'Int', '1'), ('b', 'Map<String, List<Int>>', None), ('cb', '(Int) -> Unit', '{}')], s['params'])
        self.assertEqual('', s['ret'])

        s = self.sig('@Composable fun Screen(modifier: Modifier = Modifier) {')
        self.assertEqual(['Composable'], s['annotations'])
        self.assertEqual('Unit', s['ret'])

        self.assertIsNone(self.sig('val notFun = 1'))

    def test_multi_line_signature_uses_raw_lines(self):
        src = kd.Source('fun wrap(\n    a: Int,\n    mode: String = "octet",\n): String {\n    return mode\n}\n')
        s = summarize.parse_signature(summarize.signature_text(src, src.decls[0]))
        self.assertEqual([('a', 'Int', None), ('mode', 'String', '"octet"')], s['params'])
        self.assertEqual('String', s['ret'])

    def test_kdoc_first_sentence(self):
        src = kd.Source('/** 解析心跳包。后面的句子不取。 */\nfun a() {}\n\n/*\n * not a KDoc\n */\nfun b() {}\n')
        self.assertEqual('解析心跳包。', summarize.kdoc(src, src.decls[0]))
        self.assertEqual('', summarize.kdoc(src, src.decls[1]))

    def test_columns(self):
        src = kd.Source(V3)
        by = {d['name']: d for d in src.decls}
        tables, plain, backtick = by['tables'], by['plain'], by['does x when y']
        self.assertEqual(('Lists tables.', '`db`: `SQLiteDatabase`', '返回 `List<String>`'),
                         summarize.summarize_function(src, tables)[:3])
        db = summarize.summarize_function(src, tables)[3]
        self.assertIn('`mqtt_log`（App 本地 SQLite）', db)
        self.assertIn('`delete mqtt_log`', db)
        self.assertIn('`SELECT name FROM sqlite_master`', db)
        self.assertEqual(('（源码无 KDoc 说明）', '无参', '无返回值（`Unit`）', '—'),
                         summarize.summarize_function(src, plain))
        self.assertEqual('无参', summarize.summarize_function(src, backtick)[1])

    def test_commit_description_ends_with_one_full_stop(self):
        base = {'added': [], 'deleted': [], 'modified': [], 'types': [], 'other': [], 'nontk': [],
                'files': [{'add': 1, 'del': 0}]}
        one = summarize.commit_description({**base, 'subject': 'feat: something', 'body': ''})
        self.assertEqual('提交标题：feat: something。', one[0])
        two = summarize.commit_description({**base, 'subject': 'feat: something', 'body': '- 第一条；\n- 第二条。'})
        self.assertEqual('提交标题：feat: something。提交正文：第一条； 第二条。', two[0])

    def test_markdown_cell_escapes_pipes(self):
        self.assertEqual('a \\| b', summarize.md('a |  b\n'))


class DocFileTest(RepoCase):
    SRC = 'app/src/main/java/com/atlantz/debugassist/demo.kt'

    def build(self):
        """A document in the real layout that already records the first commit."""
        self.write(self.SRC, V1)
        self.commit('feat: first')
        first = kd.extract_commit(self.repo, self.head())
        date, short = first['date'][:10], first['short']
        section, _ = docfile.render_section(first, 1)
        stat = '| %s | %d | %d | %d | %d | %d | %d | %d |'
        total = '| **合计** | **%d** | **%d** | **%d** | **%d** | **%d** | **%d** | **%d** |'
        doc = ['# 调试助手（debug_assist）Git 提交记录文档', '', '| 项目 | 内容 |', '|---|---|',
               '| 仓库 | debug_assist（现场设备调试助手 Android App，Kotlin） |',
               '| 提交范围 | `%s` → `%s`，共 **1** 个提交（%s → %s） |' % (short, short, date, date),
               '| 生成时间 | 2026-01-01 00:00 |', '| 作者 | Tester |', '',
               '## 文档说明', '', '每个提交按以下结构记录：', '', '约定：', '', '- 提交按时间顺序编号，按日期分章；', '',
               '## 统计', '',
               '| 日期 | 提交数 | 变更文件数 | +新增行 | −删除行 | 新增函数 | 删除函数 | 修改函数 |', '|---|---|---|---|---|---|---|---|',
               stat % tuple([date] + docfile.stats_of(first)), total % tuple(docfile.stats_of(first)), '',
               '## 目录', '', '- **一、%s（1 个提交）**' % date, '',
               '  - [1. `%s` feat: first](#commit-001)' % short, '',
               '## 一、%s（1 个提交）' % date, ''] + section + [
               docfile.APPENDIX_HEADING, '', '从各提交的「函数概括」表中筛出…', '',
               '| 提交 | 函数 | 数据库操作 |', '|---|---|---|', '']
        self.doc = os.path.join(self.repo, docfile.DOC_NAME)
        self.write(docfile.DOC_NAME, '\n'.join(doc))
        self.old_section, self.first_date = section, date

    def test_update_appends_and_keeps_old_sections(self):
        self.build()
        self.write(self.SRC, V3)
        self.commit('feat: store tables')
        metas, text = docfile.update(self.repo, self.doc)
        self.assertEqual(['feat: store tables'], [m['subject'] for m in metas])
        lines = text.split('\n')

        # the old section is still there, verbatim, and the new one follows it before the appendix
        start = lines.index('<a id="commit-001"></a>')
        self.assertEqual(self.old_section, lines[start:start + len(self.old_section)])
        self.assertLess(lines.index('<a id="commit-002"></a>'), lines.index(docfile.APPENDIX_HEADING))
        self.assertEqual('## 一、%s（2 个提交）' % self.first_date, lines[start - 2])

        self.assertIn('共 **2** 个提交', text)
        self.assertIn('- **一、%s（2 个提交）**' % self.first_date, text)
        self.assertIn('  - [2. `%s` feat: store tables](#commit-002)' % metas[0]['short'], text)
        self.assertTrue(next(l for l in lines if l.startswith('| **合计** |')).startswith('| **合计** | **2** |'))
        self.assertIn('- 自第 2 个提交起', text)
        toc = lines.index('## 目录')
        self.assertEqual(['', '- **一、%s（2 个提交）**' % self.first_date, ''], lines[toc + 1:toc + 4])
        self.assertTrue(any(l.startswith('| [2 `%s`](#commit-002) | `tables`（新增） |' % metas[0]['short'])
                            for l in lines))

        # a second run finds nothing to add
        self.write(docfile.DOC_NAME, text)
        self.assertEqual([], docfile.pending(self.repo, self.doc))
        self.assertEqual(([], None), docfile.update(self.repo, self.doc))

    def test_new_date_gets_a_new_chapter(self):
        self.build()
        self.write(self.SRC, V2)
        self.commit('fix: greet')
        git(self.repo, 'commit', '-q', '--amend', '--date', '2031-01-02T11:00:00+0800')
        metas, text = docfile.update(self.repo, self.doc)
        lines = text.split('\n')
        chapter = lines.index('## 二、2031-01-02（1 个提交）')
        self.assertLess(chapter, lines.index('<a id="commit-002"></a>'))
        self.assertLess(lines.index('<a id="commit-002"></a>'), lines.index(docfile.APPENDIX_HEADING))
        self.assertIn('- **二、2031-01-02（1 个提交）**', lines)
        self.assertIn('| 2031-01-02 | 1 |', text)

    def test_cli_check(self):
        self.build()
        self.assertEqual(0, update.main(['--repo', self.repo, '--doc', self.doc, '--check']))
        self.write(self.SRC, V2)
        self.commit('fix: greet')
        self.assertEqual(1, update.main(['--repo', self.repo, '--doc', self.doc, '--check']))
        self.assertEqual(0, update.main(['--repo', self.repo, '--doc', self.doc, '--dry-run']))


if __name__ == '__main__':
    unittest.main()
