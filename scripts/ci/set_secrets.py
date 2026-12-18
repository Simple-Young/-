#!/usr/bin/env python3
"""Upload the release signing material as GitHub Actions repository secrets.

usage:
  GH_TOKEN=<a token with "Secrets: read and write" on this repository> \
  python3 scripts/ci/set_secrets.py [--dry-run]

Reads the local keystore and signing properties (``DEBUG_ASSIST_SIGNING``, default
``~/.config/debug-assist/signing/release-signing.properties``) and sets the four
secrets the pipeline needs:

  RELEASE_KEYSTORE_BASE64  RELEASE_KEYSTORE_PASSWORD  RELEASE_KEY_ALIAS  RELEASE_KEY_PASSWORD

Needs PyNaCl (``pip install pynacl``) for the sealed-box encryption GitHub requires.
The values are never printed.
"""
import argparse
import base64
import json
import os
import sys
import time
import urllib.error
import urllib.request

SECRETS = ['RELEASE_KEYSTORE_BASE64', 'RELEASE_KEYSTORE_PASSWORD', 'RELEASE_KEY_ALIAS', 'RELEASE_KEY_PASSWORD']


def read_properties(path):
    props = {}
    for line in open(path, encoding='utf-8'):
        if '=' in line and not line.startswith('#'):
            key, value = line.rstrip('\n').split('=', 1)
            props[key.strip()] = value.strip()
    missing = [k for k in ('storeFile', 'storePassword', 'keyAlias', 'keyPassword') if not props.get(k)]
    if missing:
        sys.exit('签名属性文件 %s 缺少：%s' % (path, '、'.join(missing)))
    if any('\\' in v for v in props.values()):
        sys.exit('签名属性文件里有转义字符，请先把它改成不需要转义的写法')
    store = props['storeFile']
    return props, (store if os.path.isabs(store) else os.path.join(os.path.dirname(os.path.abspath(path)), store))


def main(argv=None):
    ap = argparse.ArgumentParser(description='Upload the release signing material as repository secrets.')
    ap.add_argument('--properties', default=os.environ.get('DEBUG_ASSIST_SIGNING') or os.path.join(
        os.path.expanduser('~'), '.config', 'debug-assist', 'signing', 'release-signing.properties'))
    ap.add_argument('--repo', default=os.environ.get('GITHUB_REPOSITORY') or 'Simple-Young/-')
    ap.add_argument('--dry-run', action='store_true', help='check the local files only')
    args = ap.parse_args(argv)

    if not os.path.isfile(args.properties):
        sys.exit('找不到签名属性文件：%s' % args.properties)
    props, store = read_properties(args.properties)
    if not os.path.isfile(store):
        sys.exit('找不到密钥库：%s' % store)
    values = [base64.b64encode(open(store, 'rb').read()).decode(), props['storePassword'], props['keyAlias'], props['keyPassword']]
    print('密钥库 %s（%d 字节），将设置：%s' % (store, os.path.getsize(store), '、'.join(SECRETS)))
    if args.dry_run:
        return 0

    token = os.environ.get('GH_TOKEN') or sys.exit('请通过环境变量 GH_TOKEN 提供有 Secrets 读写权限的 token')
    try:
        from nacl.public import PublicKey, SealedBox
    except ImportError:
        sys.exit('缺少 PyNaCl：pip install pynacl')

    def call(method, path, data=None, fatal=True):
        req = urllib.request.Request('https://api.github.com/repos/' + args.repo + path, data=data, method=method, headers={
            'Authorization': 'Bearer ' + token, 'Accept': 'application/vnd.github+json',
            'X-GitHub-Api-Version': '2022-11-28', 'User-Agent': 'debug-assist-release',
            'Content-Type': 'application/json'})
        try:
            with urllib.request.urlopen(req, timeout=60) as resp:
                return json.loads(resp.read() or b'{}')
        except urllib.error.HTTPError as e:
            if fatal:
                sys.exit('GitHub %s %s 返回 %d：%s' % (method, path, e.code, e.read().decode('utf-8', 'replace')[:300]))
            raise

    for name, value in zip(SECRETS, values):
        for attempt in range(1, 7):
            # Fetch the public key right before each write: the endpoint is cached and sometimes returns a stale
            # key, which GitHub rejects with 422
            key = call('GET', '/actions/secrets/public-key')
            box = SealedBox(PublicKey(base64.b64decode(key['key'])))
            try:
                call('PUT', '/actions/secrets/' + name, json.dumps({
                    'encrypted_value': base64.b64encode(box.encrypt(value.encode('utf-8'))).decode(),
                    'key_id': key['key_id']}).encode('utf-8'), fatal=False)
                break
            except urllib.error.HTTPError as e:
                body = e.read().decode('utf-8', 'replace')[:300]
                if e.code != 422 or attempt == 6:
                    sys.exit('GitHub PUT /actions/secrets/%s 返回 %d：%s' % (name, e.code, body))
                print('  %s：GitHub 返回 422（公钥版本不是最新），%.0f 秒后重取公钥再试（第 %d 次）' % (name, 5 * attempt, attempt))
                time.sleep(5 * attempt)
        print('已设置 %s' % name)
    print('完成。流水线「发版」作业现在可以使用签名材料。')
    return 0


if __name__ == '__main__':
    sys.exit(main())
