#!/usr/bin/env python3
"""Release steps of the debug_assist pipeline (standard library only).

Run from the repository root. Subcommands, in pipeline order:

  detect     decide whether this run should release, and print the decision
  check-keystore   confirm the keystore decoded from the Secrets holds the release key
  verify     check a built release APK: signing certificate, package, version
  notes      write the GitHub Release description (commits since the previous tag)
  manifest   write latest.json, read by the in-app update checker
  publish    fast-forward master, tag, create the GitHub Release with its assets,
             then regenerate the commit-record document and push that commit

Environment used in GitHub Actions: GITHUB_TOKEN, GITHUB_REPOSITORY, GITHUB_API_URL,
GITHUB_OUTPUT. ``publish`` is safe to re-run: the tag, the release, master and the
document are only advanced when they are behind.
"""
import argparse
import datetime
import hashlib
import json
import os
import re
import subprocess
import sys
import urllib.error
import urllib.parse
import urllib.request

PACKAGE = 'com.atlantz.debugassist'
GRADLE = 'app/build.gradle.kts'
DOC = 'docs/git提交记录文档.md'
# GitHub renames non-ASCII asset names to "default.*", so the manuals get ASCII names on the release
MANUAL_ASSET = 'gateway_local_upgrade_manual'
# The one certificate release builds must be signed with (CN=Debug Assist, O=Atlantz, C=CN).
EXPECTED_CERT_SHA256 = '368904b620378c5b3458650c67ccf2bafc0958d18db672be3cf8779c56fe778f'
BOT = ['-c', 'user.name=github-actions[bot]', '-c', 'user.email=41898282+github-actions[bot]@users.noreply.github.com']
KINDS = [('feat', '新功能'), ('fix', '修复'), ('perf', '性能'), ('ui', '界面'), ('refactor', '重构'),
         ('docs', '文档'), ('test', '测试'), ('build', '构建'), ('ci', '持续集成'), ('chore', '构建与杂项'),
         ('revert', '回退'), ('debug', '调试')]


class GitHubError(Exception):
    def __init__(self, status, message):
        super().__init__(message)
        self.status, self.message = status, message


def fail(message):
    sys.exit('错误：%s' % message)


def run(*cmd, cwd=None, check=True):
    r = subprocess.run(cmd, cwd=cwd, capture_output=True, text=True)
    if check and r.returncode != 0:
        fail('%s 失败：\n%s%s' % (' '.join(cmd), r.stdout[-2000:], r.stderr[-2000:]))
    return r


def git(repo, *args, check=True):
    return run('git', *args, cwd=repo, check=check).stdout.strip()


def is_ancestor(repo, older, newer):
    return run('git', 'merge-base', '--is-ancestor', older, newer, cwd=repo, check=False).returncode == 0


def read_version(repo):
    text = open(os.path.join(repo, GRADLE), encoding='utf-8').read()
    name = re.search(r'^\s*versionName\s*=\s*"([^"]+)"', text, re.M)
    code = re.search(r'^\s*versionCode\s*=\s*(\d+)', text, re.M)
    if not name or not code or not re.fullmatch(r'\d+\.\d+\.\d+', name.group(1)):
        fail('%s 里的 versionName / versionCode 无法识别（versionName 须为 X.Y.Z）' % GRADLE)
    return name.group(1), int(code.group(1))


def remote_tag_sha(repo, origin, tag):
    return git(repo, 'ls-remote', '--tags', origin, 'refs/tags/%s' % tag, check=False).split('\t')[0] or None


def emit(**values):
    """Print key=value and append it to $GITHUB_OUTPUT (set by GitHub Actions)."""
    for key, value in values.items():
        print('%s=%s' % (key, value))
    if os.environ.get('GITHUB_OUTPUT'):
        with open(os.environ['GITHUB_OUTPUT'], 'a', encoding='utf-8') as fh:
            for key, value in values.items():
                fh.write('%s=%s\n' % (key, value))


# --------------------------------------------------------------------------
# detect
# --------------------------------------------------------------------------
def cmd_detect(a):
    version, code = read_version(a.repo)
    tag = 'v' + version
    exists = remote_tag_sha(a.repo, a.origin, tag) is not None
    if a.event == 'dispatch':          # manual run: build-only checks signing, release forces a release
        release, signed = a.mode == 'release', True
    else:                              # a push to debug releases once its version has no tag yet
        release = a.ref == 'refs/heads/debug' and not exists
        signed = release
    emit(version=version, version_code=code, tag=tag, tag_exists=str(exists).lower(),
         release=str(release).lower(), signed=str(signed).lower())


# --------------------------------------------------------------------------
# verify
# --------------------------------------------------------------------------
def find_build_tools(repo, override=None):
    usable = lambda c: os.path.isfile(os.path.join(c, 'apksigner')) and os.path.isfile(os.path.join(c, 'aapt'))
    if override:                      # explicitly given: use exactly this one
        if not usable(override):
            fail('%s 里没有 apksigner / aapt' % override)
        return override
    candidates = []
    roots = [os.environ.get(v) for v in ('ANDROID_HOME', 'ANDROID_SDK_ROOT')]
    local = os.path.join(repo, 'local.properties')
    if os.path.isfile(local):
        m = re.search(r'^sdk\.dir=(.*)$', open(local, encoding='utf-8').read(), re.M)
        if m:
            roots.append(m.group(1).strip().replace('\\:', ':'))
    for root in roots:
        if root and os.path.isdir(os.path.join(root, 'build-tools')):
            candidates += [os.path.join(root, 'build-tools', d) for d in os.listdir(os.path.join(root, 'build-tools'))]
    usable_dirs = [c for c in candidates if usable(c)]
    if not usable_dirs:
        fail('找不到 Android build-tools（apksigner / aapt）；请设置 ANDROID_HOME')
    return max(usable_dirs, key=lambda c: [int(x) for x in re.findall(r'\d+', os.path.basename(c))] or [0])


def cmd_verify(a):
    bt = find_build_tools(a.repo, a.build_tools)
    version, code = read_version(a.repo)
    apksigner = run(os.path.join(bt, 'apksigner'), 'verify', '--verbose', '--print-certs', a.apk).stdout
    # apksigner's output depends on the build-tools version: 34 prints "Signer #1 certificate SHA-256 digest:",
    # newer ones list every scheme ("V2 Signer: certificate SHA-256 digest:"). Each scheme must be the release cert.
    digests = sorted(set(re.findall(r'certificate SHA-256 digest: ([0-9a-f]+)', apksigner)))
    if not digests or digests != [EXPECTED_CERT_SHA256]:
        # Show what it was actually signed with: unsigned, debug cert or another keystore is visible in the log
        fail('签名证书不是发布证书（期望 %s，实际 %s）\n%s' % (
            EXPECTED_CERT_SHA256, '、'.join(digests) or '没有找到签名者', apksigner.strip()[-600:]))
    if not re.search(r'Verified using v2 scheme \(APK Signature Scheme v2\): true|V2 Signer: certificate SHA-256 digest', apksigner):
        fail('安装包没有 v2 签名')
    badging = run(os.path.join(bt, 'aapt'), 'dump', 'badging', a.apk).stdout
    pkg = re.search(r"package: name='([\w.]+)' versionCode='(\d+)' versionName='([^']+)'", badging)
    if not pkg or pkg.group(1) != PACKAGE:
        fail('包名不对：%s' % (pkg.group(1) if pkg else badging[:200]))
    if pkg.group(3) != version or int(pkg.group(2)) != code:
        fail('安装包版本 %s (%s) 与 %s 不一致' % (pkg.group(3), pkg.group(2), GRADLE))
    if 'application-debuggable' in badging:
        fail('release 包不应是 debuggable')
    digest = hashlib.sha256(open(a.apk, 'rb').read()).hexdigest()
    print('verified %s: %s %s, versionName %s, versionCode %d' % (a.apk, PACKAGE, digest, version, code))
    emit(sha256=digest)


# --------------------------------------------------------------------------
# check-keystore
# --------------------------------------------------------------------------
def cmd_check_keystore(a):
    """The keystore decoded from the Secrets must hold the release key: fail here, before the build."""
    if not os.environ.get('KEYSTORE_PASSWORD'):
        fail('请通过环境变量 KEYSTORE_PASSWORD 提供密钥库口令')
    listing = run('keytool', '-list', '-v', '-keystore', a.keystore, '-alias', a.alias,
                  '-storepass:env', 'KEYSTORE_PASSWORD').stdout
    found = re.search(r'SHA256:\s*([0-9A-F:]+)', listing)
    digest = found.group(1).replace(':', '').lower() if found else ''
    if digest != EXPECTED_CERT_SHA256:
        fail('密钥库 %s（别名 %s）里的不是发布证书：实际 %s，期望 %s' % (a.keystore, a.alias, digest or '没有证书', EXPECTED_CERT_SHA256))
    print('密钥库 %s 的证书是发布证书（%s）' % (a.keystore, digest))


# --------------------------------------------------------------------------
# notes + manifest
# --------------------------------------------------------------------------
def commits_since(repo, ref):
    """(short hash, subject) of the non-merge commits after ``ref``, newest first."""
    out = git(repo, 'log', '--no-merges', '--format=%h%x1f%s', (ref + '..HEAD') if ref else 'HEAD')
    return [tuple(line.split('\x1f', 1)) for line in out.split('\n') if line]


def release_notes(repo, version, code, prev_tag, digest, commit):
    groups, other = {}, []
    for short, subject in commits_since(repo, prev_tag):
        # Conventional-commit subject: "fix: …", "feat(ui): …" or "refactor!: …" — the scope is ignored
        m = re.match(r'\s*([A-Za-z]+)\s*(?:\([^)]*\))?\s*!?\s*:\s*(.*)', subject)
        kind = m.group(1).lower() if m else ''
        if kind in dict(KINDS):
            groups.setdefault(kind, []).append('- `%s` %s' % (short, m.group(2).strip()))
        else:
            other.append('- `%s` %s' % (short, subject))
    today = datetime.date.today().isoformat()
    lines = ['现场设备调试助手 v%s（%s 发布），对应提交 `%s`（标签 `v%s`）。' % (version, today, commit, version), '',
             '## 下载', '', '| 文件 | 说明 |', '|---|---|',
             '| `debug_assist_v%s.apk` | 安装包（versionName %s / versionCode %d，release 签名），SHA-256 `%s` |' % (
                 version, version, code, digest),
             '| `%s.docx` / `.md` | 网关本地升级操作手册 |' % MANUAL_ASSET,
             '| `latest.json` | App 内「检查更新」读取的版本清单 |', '']
    lines += ['## 自 %s 以来的变更' % prev_tag if prev_tag else '## 包含的变更', '']
    for kind, title in KINDS:
        if kind in groups:
            lines += ['**%s**' % title, ''] + groups[kind] + ['']
    if other:
        lines += ['**其他**', ''] + other + ['']
    lines += ['逐条变更（含函数级清单）见仓库 `%s`。' % DOC, '']
    return '\n'.join(lines)


def cmd_notes(a):
    version, code = read_version(a.repo)
    notes = release_notes(a.repo, version, code, a.prev_tag, a.sha256, git(a.repo, 'rev-parse', '--short', 'HEAD'))
    with open(a.out, 'w', encoding='utf-8') as fh:
        fh.write(notes)
    print(notes)


def cmd_manifest(a):
    version, code = read_version(a.repo)
    notes = open(a.notes, encoding='utf-8').read().split('\n')
    manifest = {'versionName': version, 'versionCode': code, 'commit': a.commit, 'apkUrl': a.apk_url,
                'sha256': a.sha256, 'notes': notes[0] if notes else '', 'publishedAt': datetime.date.today().isoformat()}
    with open(a.out, 'w', encoding='utf-8') as fh:
        json.dump(manifest, fh, ensure_ascii=False, indent=2)
        fh.write('\n')
    print(json.dumps(manifest, ensure_ascii=False))


# --------------------------------------------------------------------------
# GitHub Release
# --------------------------------------------------------------------------
def github(method, path, token, data=None, content_type='application/json', base=None):
    repo = os.environ.get('GITHUB_REPOSITORY') or 'Simple-Young/-'
    api = base or os.environ.get('GITHUB_API_URL', 'https://api.github.com')
    req = urllib.request.Request(api.rstrip('/') + '/repos/' + repo + path, data=data, method=method, headers={
        'Authorization': 'Bearer ' + token, 'Accept': 'application/vnd.github+json',
        'X-GitHub-Api-Version': '2022-11-28', 'User-Agent': 'debug-assist-release', 'Content-Type': content_type})
    try:
        with urllib.request.urlopen(req, timeout=300) as resp:
            return json.loads(resp.read() or b'{}')
    except urllib.error.HTTPError as e:
        raise GitHubError(e.code, e.read().decode('utf-8', 'replace')[:500]) from None
    except urllib.error.URLError as e:
        raise GitHubError(0, '连不上 GitHub（%s）' % e.reason) from None


def ensure_release(version, assets, notes):
    """Create the release of ``v<version>`` if missing; upload the assets it does not have yet."""
    token = os.environ.get('GITHUB_TOKEN') or fail('缺少 GITHUB_TOKEN')
    tag = 'v' + version
    try:
        release = github('GET', '/releases/tags/' + tag, token)
        print('Release 已存在：%s' % release['html_url'])
        if not (release.get('body') or '').strip():
            release = github('PATCH', '/releases/%d' % release['id'], token,
                             json.dumps({'body': notes}, ensure_ascii=False).encode('utf-8'))
    except GitHubError as e:
        if e.status != 404:
            fail('GitHub 返回 %s：%s' % (e.status or '连接错误', e.message))
        release = github('POST', '/releases', token, json.dumps({
            'tag_name': tag, 'name': '调试助手 ' + tag, 'body': notes,
            'draft': False, 'prerelease': False}, ensure_ascii=False).encode('utf-8'))
        print('已创建 Release：%s' % release['html_url'])
    have = {x['name'] for x in release.get('assets', [])}
    for path in assets:
        name = os.path.basename(path)
        name.isascii() or fail('素材文件名须为英文（GitHub 会把中文名改成 default.*）：%s' % name)
        if name in have:
            print('已存在，跳过：%s' % name)
            continue
        with open(path, 'rb') as fh:
            github('POST', '/releases/%d/assets?name=%s' % (release['id'], urllib.parse.quote(name)),
                   token, fh.read(), 'application/octet-stream', base=os.environ.get('UPLOADS_API_URL', 'https://uploads.github.com'))
        print('已上传：%s' % name)


# --------------------------------------------------------------------------
# publish
# --------------------------------------------------------------------------
def cmd_publish(a):
    repo = os.path.abspath(a.repo)
    # annotated tags and commits need an identity; GitHub runners have none configured
    identity = BOT if os.environ.get('GITHUB_ACTIONS') == 'true' else []
    version, _ = read_version(repo)
    tag, today = 'v' + version, datetime.date.today().isoformat()
    head, short = git(repo, 'rev-parse', 'HEAD'), git(repo, 'rev-parse', '--short', 'HEAD')
    if git(repo, 'status', '--porcelain', '--untracked-files=no') and not a.allow_dirty:
        fail('工作区有未提交的修改')

    git(repo, 'fetch', a.origin, '--tags',
        '+refs/heads/master:refs/remotes/origin/master', '+refs/heads/debug:refs/remotes/origin/debug')
    master = git(repo, 'rev-parse', '-q', '--verify', 'origin/master', check=False) or None

    if remote_tag_sha(repo, a.origin, tag):
        print('标签 %s 已存在：跳过 master 快进与打标签' % tag)
    else:
        if master and not is_ancestor(repo, master, head):
            fail('master 有 debug 没有的提交（%s…），无法快进；请先把 master 合回 debug' % master[:7])
        if master != head:
            git(repo, 'push', a.origin, 'HEAD:refs/heads/master')
            print('master 已快进到 %s' % short)
        git(repo, *identity, 'tag', '-a', tag, '-m',
            '%s：现场设备调试助手 %s（%s；release 签名包 debug_assist_v%s.apk 见 GitHub Release）' % (tag, tag, today, version), head)
        git(repo, 'push', a.origin, 'refs/tags/' + tag)
        print('已推送标签 %s' % tag)

    if not a.no_github:
        ensure_release(version, a.assets, open(a.notes, encoding='utf-8').read())
    update_commit_record(a, repo, short, tag, identity)


def update_commit_record(a, repo, short, tag, identity):
    """Bring docs/git提交记录文档.md up to the release commit on both branches.

    The document commit is recognised by its subject, so a re-run of the job
    (which starts from the release commit again) does not create a second one.
    """
    subject = 'docs: 更新 Git 提交记录文档（至 %s，%s）' % (short, tag)

    def on_remote(branch):
        for line in git(repo, 'log', '--format=%H%x1f%s', 'HEAD..origin/%s' % branch, check=False).split('\n'):
            sha, _, found = line.partition('\x1f')
            if found == subject:
                return sha
        return None

    doc_master, doc_debug = on_remote('master'), on_remote('debug')
    if doc_master and doc_debug:
        print('提交记录文档已在远端更新（%s），跳过' % doc_master[:7])
        return
    if doc_master or doc_debug:   # an earlier run pushed the document to one branch only
        missing = 'debug' if doc_master else 'master'
        git(repo, 'push', a.origin, '%s:refs/heads/%s' % (doc_master or doc_debug, missing))
        print('文档提交已补推到 %s' % missing)
        return

    r = subprocess.run([sys.executable, '-m', 'tools.commitdoc.update'], cwd=repo, capture_output=True, text=True)
    print(r.stdout.strip())
    if r.returncode != 0:
        fail('提交记录文档生成失败：\n%s' % r.stderr[-1500:])
    if not git(repo, 'status', '--porcelain', '--untracked-files=no'):
        print('提交记录文档已是最新')
        return
    git(repo, *identity, 'add', DOC)
    git(repo, *identity, 'commit', '-q', '-m', subject)
    new_head = git(repo, 'rev-parse', '--short', 'HEAD')

    # debug first: if it moved on meanwhile the document simply stays behind until the next
    # release, and master (already at the release commit) is still a fast-forward target then
    pushed = run('git', 'push', a.origin, 'HEAD:refs/heads/debug', cwd=repo, check=False)
    if pushed.returncode != 0:
        if 'rejected' in pushed.stderr:
            print('debug 分支在发版期间有了新提交，文档提交 %s 留待下次发版写入：\n%s' % (new_head, pushed.stderr.strip()))
            return
        fail('推送 debug 失败：\n%s%s' % (pushed.stdout[-1000:], pushed.stderr[-1000:]))
    git(repo, 'push', a.origin, 'HEAD:refs/heads/master')
    print('文档提交 %s 已推送到 master 和 debug' % new_head)


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    common = argparse.ArgumentParser(add_help=False)
    common.add_argument('--repo', default='.', help='repository path (default: current directory)')
    common.add_argument('--origin', default='origin')
    sub = ap.add_subparsers(dest='cmd', required=True)

    d = sub.add_parser('detect', parents=[common], help='是否需要发版')
    d.add_argument('--event', default='push', choices=['push', 'dispatch'])
    d.add_argument('--ref', default='', help='pushed ref, e.g. refs/heads/debug')
    d.add_argument('--mode', default='build-only', choices=['build-only', 'release'], help='manual run mode')

    k = sub.add_parser('check-keystore', parents=[common], help='校验 Secrets 解出的密钥库是发布密钥库')
    k.add_argument('--keystore', required=True)
    k.add_argument('--alias', required=True)

    v = sub.add_parser('verify', parents=[common], help='校验 release 签名包')
    v.add_argument('--apk', required=True)
    v.add_argument('--build-tools', help='build-tools directory (default: newest under the SDK)')

    n = sub.add_parser('notes', parents=[common], help='生成发布说明')
    n.add_argument('--prev-tag', help='previous release tag; omit for the first release')
    n.add_argument('--sha256', required=True)
    n.add_argument('--out', required=True)

    m = sub.add_parser('manifest', parents=[common], help='生成 App 内检查更新用的 latest.json')
    m.add_argument('--commit', required=True)
    m.add_argument('--apk-url', required=True)
    m.add_argument('--sha256', required=True)
    m.add_argument('--notes', required=True)
    m.add_argument('--out', required=True)

    p = sub.add_parser('publish', parents=[common], help='快进 master、打标签、建 Release、更新提交记录文档')
    p.add_argument('--notes', required=True)
    p.add_argument('--assets', nargs='+', required=True)
    p.add_argument('--no-github', action='store_true', help='skip the GitHub Release (git steps only)')
    p.add_argument('--allow-dirty', action='store_true')

    a = ap.parse_args(argv)
    {'detect': cmd_detect, 'check-keystore': cmd_check_keystore, 'verify': cmd_verify, 'notes': cmd_notes,
     'manifest': cmd_manifest, 'publish': cmd_publish}[a.cmd](a)


if __name__ == '__main__':
    main()
