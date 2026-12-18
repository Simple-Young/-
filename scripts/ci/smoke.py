#!/usr/bin/env python3
"""Launch smoke test of the debug_assist app on an Android emulator (adb only).

Installs an APK, launches the main activity and asserts, after each step, that
the process is alive and that nothing hit the crash buffer:

  1. cold launch of the main activity
  2. the built-in HTTP file server answers (through ``adb forward``)
  3. every bottom tab opens
  4. the app is started behind the keyguard (the case that used to crash on
     Android 12+ when the foreground service could not be started)

Screenshots and, on failure, the logcat excerpt are written to ``--out``.

usage:
  python3 scripts/ci/smoke.py --apk app/build/outputs/apk/debug/app-debug.apk [--serial emulator-5554]

Only emulators are driven unless ``--allow-physical`` is given, so a phone that
happens to be plugged in is never touched.
"""
import argparse
import os
import re
import shutil
import subprocess
import sys
import time
import urllib.request
import xml.etree.ElementTree as ET

PACKAGE = 'com.atlantz.debugassist'
ACTIVITY = PACKAGE + '/.MainActivity'
TABS = ['设备扫描', '已连接网关', 'MQTT 日志', '命令下发', '关于']
HTTP_PORT = 8080


class Smoke:
    def __init__(self, args):
        self._adb = args.adb
        self.serial = args.serial
        self.out = args.out
        self.steps = []
        os.makedirs(self.out, exist_ok=True)

    # ---- helpers ----
    def adb(self, *args, check=True, timeout=120, binary_to=None):
        cmd = [self._adb, '-s', self.serial] + list(args)
        if binary_to:
            with open(binary_to, 'wb') as fh:
                r = subprocess.run(cmd, stdout=fh, stderr=subprocess.PIPE, timeout=timeout)
        else:
            r = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
        if check and r.returncode != 0:
            raise RuntimeError('adb %s failed: %s' % (' '.join(args), (r.stderr or '').strip()))
        return r.stdout if not binary_to else ''

    def shell(self, *args, **kw):
        return self.adb('shell', *args, **kw)

    def screenshot(self, name):
        self.adb('exec-out', 'screencap', '-p', binary_to=os.path.join(self.out, name))

    def step(self, title, ok, detail=''):
        self.steps.append((title, ok, detail))
        print('%s %s%s' % ('PASS' if ok else 'FAIL', title, (' — ' + detail) if detail else ''), flush=True)
        if not ok:
            raise AssertionError(title + (': ' + detail if detail else ''))

    def pid(self):
        return self.shell('pidof %s' % PACKAGE, check=False).strip()

    def crash_log(self):
        return self.shell('logcat', '-d', '-b', 'crash', check=False)

    def assert_alive(self, title, shot=None):
        time.sleep(1.5)
        crash = self.crash_log()
        if 'FATAL EXCEPTION' in crash:
            self.dump_logs()
            self.step(title, False, 'crash buffer has a FATAL EXCEPTION')
        pid = self.pid()
        if shot:
            self.screenshot(shot)
        self.step(title, bool(pid), 'pid %s' % (pid or 'gone'))

    def wait_until(self, predicate, timeout, interval=0.5):
        deadline = time.time() + timeout
        while time.time() < deadline:
            value = predicate()
            if value:
                return value
            time.sleep(interval)
        return None

    def dump_logs(self):
        with open(os.path.join(self.out, 'logcat-crash.txt'), 'w', encoding='utf-8') as fh:
            fh.write(self.crash_log())
        with open(os.path.join(self.out, 'logcat.txt'), 'w', encoding='utf-8') as fh:
            fh.write(self.shell('logcat', '-d', '-t', '2000', check=False))

    def resumed(self):
        top = self.shell('dumpsys activity activities', check=False)
        return PACKAGE in (re.search(r'(?:mResumedActivity|topResumedActivity)[^\n]*', top) or [''])[0]

    def tap_text(self, label):
        """Tap the centre of the last on-screen node showing ``label`` (bottom bar is at the bottom)."""
        for _ in range(4):
            self.shell('uiautomator', 'dump', '/sdcard/ui.xml', check=False)
            xml = self.shell('cat /sdcard/ui.xml', check=False)
            try:
                root = ET.fromstring(xml[xml.index('<hierarchy'):])
            except (ValueError, ET.ParseError):
                time.sleep(1)
                continue
            nodes = [n for n in root.iter('node') if n.get('text') == label or n.get('content-desc') == label]
            if not nodes:
                time.sleep(1)
                continue
            boxes = [tuple(int(v) for v in re.findall(r'\d+', n.get('bounds'))) for n in nodes]
            x1, y1, x2, y2 = max(boxes, key=lambda b: b[3])
            self.shell('input tap %d %d' % ((x1 + x2) // 2, (y1 + y2) // 2))
            return True
        return False

    # ---- the test ----
    def run(self, apk):
        self.shell('getprop sys.boot_completed')   # device must answer
        self.shell('input keyevent KEYCODE_WAKEUP')
        self.shell('wm dismiss-keyguard')
        boot = self.wait_until(lambda: self.shell('getprop sys.boot_completed').strip() == '1', 180)
        self.step('emulator booted', bool(boot))

        out = self.adb('install', '-r', '-g', apk, check=False, timeout=300)
        if 'Success' not in out and 'UPDATE_INCOMPATIBLE' in out:
            # a build signed with another key is installed (debug vs release): replace it
            self.adb('uninstall', PACKAGE, check=False)
            out = self.adb('install', '-r', '-g', apk, check=False, timeout=300)
        self.step('install apk', 'Success' in out, out.strip().splitlines()[-1] if out.strip() else '')

        self.shell('logcat', '-c', check=False)
        self.shell('am start -W -n ' + ACTIVITY)
        self.step('main activity resumed', bool(self.wait_until(self.resumed, 30)))
        self.assert_alive('cold launch does not crash', shot='01_launch.png')

        port = self.adb('forward', 'tcp:0', 'tcp:%d' % HTTP_PORT).strip()

        def http_ok():
            try:
                with urllib.request.urlopen('http://127.0.0.1:%s/' % port, timeout=3) as resp:
                    return resp.status == 200 and b'Debug Assist HTTP server' in resp.read()
            except OSError:
                return False

        try:
            self.step('built-in HTTP file server answers', bool(self.wait_until(http_ok, 20, interval=1)))
        finally:
            self.adb('forward', '--remove', 'tcp:%s' % port, check=False)

        for i, tab in enumerate(TABS, 2):
            self.step('tab "%s" found' % tab, self.tap_text(tab))
            self.assert_alive('tab "%s" opens' % tab, shot='%02d_tab.png' % i)

        # launch behind the keyguard: the process starts in the background, where
        # Android 12+ may refuse to start the foreground service
        self.shell('am force-stop %s' % PACKAGE)
        self.shell('input keyevent KEYCODE_SLEEP')
        time.sleep(2)
        self.shell('am start -n ' + ACTIVITY, check=False)
        time.sleep(4)
        self.assert_alive('launch behind the keyguard does not crash')
        self.shell('input keyevent KEYCODE_WAKEUP')
        self.shell('wm dismiss-keyguard')
        self.shell('am start -W -n ' + ACTIVITY)
        self.assert_alive('app is back in the foreground after unlocking', shot='99_after_unlock.png')


def pick_serial(adb, wanted, allow_physical):
    out = subprocess.run([adb, 'devices'], capture_output=True, text=True, check=True).stdout
    devices = [l.split()[0] for l in out.splitlines()[1:] if l.strip().endswith('device')]
    emulators = [d for d in devices if re.match(r'emulator-\d+', d)]
    if wanted:
        if wanted not in devices:
            sys.exit('设备 %s 不在线（在线：%s）' % (wanted, ', '.join(devices) or '无'))
        if wanted not in emulators and not allow_physical:
            sys.exit('%s 不是模拟器；确要操作真机请加 --allow-physical' % wanted)
        return wanted
    if len(emulators) != 1:
        sys.exit('需要且只需要一台在线模拟器（在线：%s）；有多台时用 --serial 指定' % (', '.join(devices) or '无'))
    return emulators[0]


def main(argv=None):
    ap = argparse.ArgumentParser(description='Launch smoke test of debug_assist on an emulator.')
    ap.add_argument('--apk', default='app/build/outputs/apk/debug/app-debug.apk')
    ap.add_argument('--adb', default=os.path.join(os.environ.get('ANDROID_HOME', ''), 'platform-tools', 'adb')
                    if os.environ.get('ANDROID_HOME') and os.path.exists(
                        os.path.join(os.environ['ANDROID_HOME'], 'platform-tools', 'adb')) else shutil.which('adb') or 'adb')
    ap.add_argument('--serial', help='emulator serial; inferred when exactly one emulator is online')
    ap.add_argument('--allow-physical', action='store_true', help='also allow a real device (never needed in CI)')
    ap.add_argument('--out', default=os.path.join('build', 'smoke'))
    ap.add_argument('--summary', help='append a Markdown summary to this file (GITHUB_STEP_SUMMARY in CI)')
    args = ap.parse_args(argv)
    if not os.path.isfile(args.apk):
        sys.exit('找不到安装包：%s' % args.apk)
    args.serial = pick_serial(args.adb, args.serial, args.allow_physical)

    smoke = Smoke(args)
    print('device: %s  apk: %s' % (args.serial, args.apk), flush=True)
    failure = None
    try:
        smoke.run(args.apk)
    except (AssertionError, RuntimeError, subprocess.TimeoutExpired, OSError) as e:
        failure = str(e) or e.__class__.__name__
        smoke.dump_logs()
        print('FAILED: %s' % failure, file=sys.stderr)
    if args.summary:
        with open(args.summary, 'a', encoding='utf-8') as fh:
            fh.write('### Smoke test (%s)\n\n' % args.serial)
            for title, ok, detail in smoke.steps:
                fh.write('- %s %s\n' % ('✅' if ok else '❌', title + (' — ' + detail if detail else '')))
            fh.write('\n')
    print('screenshots and logs: %s' % args.out)
    return 1 if failure else 0


if __name__ == '__main__':
    sys.exit(main())
