#!/usr/bin/env python3
"""Summarise Gradle's JUnit XML results as Markdown.

usage: python3 scripts/ci/test_summary.py app/build/test-results/testDebugUnitTest

Writes the table to $GITHUB_STEP_SUMMARY when set (GitHub Actions) and to stdout,
and exits 1 when a test failed or no results were found.
"""
import os
import sys
import xml.etree.ElementTree as ET

directory = sys.argv[1] if len(sys.argv) > 1 else 'app/build/test-results/testDebugUnitTest'
rows, totals = [], [0, 0, 0, 0.0]
missing = not os.path.isdir(directory)
if not missing:
    for name in sorted(os.listdir(directory)):
        if not name.endswith('.xml'):
            continue
        suite = ET.parse(os.path.join(directory, name)).getroot()
        tests, failed = int(suite.get('tests', 0)), int(suite.get('failures', 0)) + int(suite.get('errors', 0))
        skipped, seconds = int(suite.get('skipped', 0)), float(suite.get('time', 0))
        rows.append((suite.get('name').split('.')[-1], tests, failed, skipped, seconds))
        totals = [totals[0] + tests, totals[1] + failed, totals[2] + skipped, totals[3] + seconds]

lines = ['| 测试类 | 用例 | 失败 | 跳过 | 用时 |', '|---|---|---|---|---|']
lines += ['| %s | %d | %d | %d | %.2fs |' % row for row in rows]
lines.append('| **合计** | **%d** | **%d** | **%d** | **%.2fs** |' % tuple(totals))
if missing:
    lines.append('\n没有找到测试结果：%s' % directory)
text = '\n'.join(lines) + '\n'
if os.environ.get('GITHUB_STEP_SUMMARY'):
    with open(os.environ['GITHUB_STEP_SUMMARY'], 'a', encoding='utf-8') as fh:
        fh.write('### JVM 单元测试\n\n' + text)
print(text)
sys.exit(1 if missing or totals[1] else 0)
