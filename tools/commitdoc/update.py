"""Incrementally update the commit-record document.

usage (from the repository root):
  python3 -m tools.commitdoc.update            # add the commits that are missing to docs/git提交记录文档.md
  python3 -m tools.commitdoc.update --check    # exit 1 when the document is behind the history
  python3 -m tools.commitdoc.update --dry-run  # print the sections that would be added
"""
import argparse
import os
import subprocess
import sys

from . import docfile


def main(argv=None):
    ap = argparse.ArgumentParser(description='Append undocumented commits to the commit-record document.')
    ap.add_argument('--repo', help='repository path (default: the git toplevel of the current directory)')
    ap.add_argument('--doc', help='document path (default: <repo>/%s)' % docfile.DOC_NAME)
    ap.add_argument('--to', default='HEAD', help='commit up to which the document is brought (default: HEAD)')
    ap.add_argument('--check', action='store_true', help='only report; exit 1 if commits are missing')
    ap.add_argument('--dry-run', action='store_true', help='print the new sections, do not write')
    args = ap.parse_args(argv)

    repo = args.repo or subprocess.run(['git', 'rev-parse', '--show-toplevel'], capture_output=True,
                                       text=True, check=True).stdout.strip()
    doc = args.doc or os.path.join(repo, docfile.DOC_NAME)
    if not os.path.isfile(doc):
        sys.exit('找不到文档：%s' % doc)

    metas = docfile.pending(repo, doc, args.to)
    lines = open(doc, encoding='utf-8').read().split('\n')
    done = docfile.documented(lines)[0]
    if not metas:
        print('提交记录文档已是最新：%d 条，至 `%s`。' % (done, docfile.documented(lines)[2]))
        return 0
    for i, m in enumerate(metas, done + 1):
        print('%d. `%s` %s' % (i, m['short'], m['subject']))
    if args.check:
        print('文档落后 %d 个提交。' % len(metas))
        return 1
    if args.dry_run:
        print()
        print(docfile.render_plain(repo, doc, args.to))
        return 0
    metas, text = docfile.update(repo, doc, args.to)
    with open(doc, 'w', encoding='utf-8') as fh:
        fh.write(text)
    print('已写入 %s：新增 %d 条，现共 %d 条。' % (os.path.relpath(doc, repo), len(metas), docfile.documented(text.split('\n'))[0]))
    return 0


if __name__ == '__main__':
    sys.exit(main())
