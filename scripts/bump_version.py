#!/usr/bin/env python3
"""Raise the app version and push it to the debug branch — that starts a release.

usage:
  python3 scripts/bump_version.py patch|minor|major [--no-push]
  python3 scripts/bump_version.py 0.3.0 [--code 7] [--no-push]

The pipeline releases a push to ``debug`` whose versionName has no ``v<version>``
tag yet, so releasing is just this script:

  1. versionName / versionCode in app/build.gradle.kts are raised (versionCode + 1)
  2. one commit "chore: 发布 vX.Y.Z——…" is made on ``debug``
  3. ``debug`` is pushed; GitHub Actions then tests, fast-forwards master, tags and
     publishes the release, and regenerates the commit-record document
"""
import argparse
import os
import re
import subprocess
import sys

GRADLE = 'app/build.gradle.kts'
BRANCH = 'debug'
ACTIONS_URL = 'https://github.com/Simple-Young/-/actions?query=branch%3Adebug'


def fail(message):
    sys.exit('错误：%s' % message)


def git(*args, check=True):
    r = subprocess.run(['git'] + list(args), capture_output=True, text=True)
    if check and r.returncode != 0:
        fail('git %s 失败：\n%s%s' % (' '.join(args), r.stdout[-1000:], r.stderr[-1000:]))
    return r.stdout.strip()


def next_version(current, part):
    major, minor, patch = (int(x) for x in current.split('.'))
    if part == 'major':
        return '%d.0.0' % (major + 1)
    if part == 'minor':
        return '%d.%d.0' % (major, minor + 1)
    return '%d.%d.%d' % (major, minor, patch + 1)


def bump(text, version, code):
    """Rewrite the versionName / versionCode lines of app/build.gradle.kts."""
    text, n = re.subn(r'^(\s*)versionName\s*=\s*"[^"]+"', lambda m: '%sversionName = "%s"' % (m.group(1), version), text, flags=re.M)
    text, m = re.subn(r'^(\s*)versionCode\s*=\s*\d+', lambda g: '%sversionCode = %d' % (g.group(1), code), text, flags=re.M)
    if n != 1 or m != 1:
        fail('%s 里应各有一行 versionName / versionCode' % GRADLE)
    return text


def main(argv=None):
    ap = argparse.ArgumentParser(description='Raise the version and push debug to start a release.')
    ap.add_argument('part', help='patch | minor | major, or an explicit X.Y.Z')
    ap.add_argument('--code', type=int, help='new versionCode (default: current + 1)')
    ap.add_argument('--no-push', action='store_true', help='commit only')
    ap.add_argument('--dry-run', action='store_true', help='show the change, touch nothing')
    args = ap.parse_args(argv)

    if git('branch', '--show-current') != BRANCH:
        fail('请在 %s 分支上执行（当前：%s）' % (BRANCH, git('branch', '--show-current') or 'detached HEAD'))
    if git('status', '--porcelain', '--untracked-files=no'):
        fail('工作区有未提交的修改')

    text = open(GRADLE, encoding='utf-8').read()
    current = re.search(r'^\s*versionName\s*=\s*"(\d+\.\d+\.\d+)"', text, re.M)
    old_code = re.search(r'^\s*versionCode\s*=\s*(\d+)', text, re.M)
    if not current or not old_code:
        fail('%s 里找不到 versionName / versionCode' % GRADLE)
    current, old_code = current.group(1), int(old_code.group(1))

    explicit = re.fullmatch(r'\d+\.\d+\.\d+', args.part)
    if not explicit and args.part not in ('patch', 'minor', 'major'):
        fail('参数应为 patch / minor / major 或明确的 X.Y.Z 版本号')
    version = args.part if explicit else next_version(current, args.part)
    if tuple(int(x) for x in version.split('.')) <= tuple(int(x) for x in current.split('.')):
        fail('新版本 %s 不高于当前版本 %s' % (version, current))
    code = args.code if args.code is not None else old_code + 1
    if code <= old_code:
        fail('versionCode %d 必须大于当前的 %d' % (code, old_code))

    print('%s (%d)  →  %s (%d)' % (current, old_code, version, code))
    if args.dry_run:
        return 0
    with open(GRADLE, 'w', encoding='utf-8') as fh:
        fh.write(bump(text, version, code))
    git('add', GRADLE)
    git('commit', '-q', '-m', 'chore: 发布 v%s——版本升至 %s（versionCode %d）' % (version, version, code))
    print('已提交 %s：%s' % (git('rev-parse', '--short', 'HEAD')[:7], git('log', '-1', '--format=%s')))
    if args.no_push:
        print('未推送（--no-push）；推送 %s 分支后会触发发版流程。' % BRANCH)
        return 0
    git('push', 'origin', BRANCH)
    print('已推送 %s。流程：单元测试 → 模拟器冒烟 → 快进 master → 标签 v%s → GitHub Release → 更新提交记录文档。' % (BRANCH, version))
    print('进度：%s' % ACTIONS_URL)
    return 0


if __name__ == '__main__':
    os.chdir(git('rev-parse', '--show-toplevel'))
    sys.exit(main())
