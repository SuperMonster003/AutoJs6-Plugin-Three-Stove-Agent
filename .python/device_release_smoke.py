"""Checks that a release APK can answer on a phone without a test APK (roadmap P27.7).

Usage: py .python/device_release_smoke.py --serial QV770340J7 --state FILE.json [--menu] [--shots DIR]
       py .python/device_release_smoke.py --serial QV770340J7 --compare BEFORE.json AFTER.json

A release APK goes through R8, so the androidTest APK cannot drive it. This script only uses adb:
`--state` writes what must survive an update over the same signature (firstInstallTime, the inode of the data
directory, the component states, which hold the resident listening switch, the runtime permissions, the app ops and
whether the listening service runs) plus the installed version and APK digest; `--compare` prints one same / DIFF line
per entry of two such files.
`--menu` starts the home screen, opens its More menu by tapping the last image button of the top bar (located from the
view hierarchy of `dumpsys activity`, so no accessibility service is suspended), leaves it open for `--seconds` and
prints the frames drawn (`dumpsys gfxinfo`) and the "requestLayout() improperly called" warnings meanwhile, next to the
frames of the home screen without the menu. Before 1.5.1 the menu laid itself out in every frame (D101): about 2400 -
2800 frames in 20 s instead of 10. It chooses nothing in the menu, closes it and goes back to the launcher.
`--shots` saves screenshots of the home screen (model, preset, access) and of the open menu (floating ball) to look at
before and after the update. The phone must be unlocked. Nothing here plays a sound or changes a setting.
"""
import argparse
import json
import pathlib
import re
import subprocess
import sys
import time

PACKAGE = "io.github.supermonster003.autojs6.plugin.three.stove.agent"
HOME = f"{PACKAGE}/{PACKAGE}.ui.LauncherActivity"
VOLATILE = {"versionName", "versionCode", "lastUpdateTime", "apkMd5"}


class Device:
    def __init__(self, serial: str):
        self.serial = serial

    def run(self, *args: str, binary: bool = False, timeout: int = 60):
        result = subprocess.run(["adb", "-s", self.serial, *args], capture_output=True, timeout=timeout)
        return result.stdout if binary else result.stdout.decode("utf-8", "replace")

    def shell(self, command: str, timeout: int = 60) -> str:
        return self.run("shell", command, timeout=timeout)

    def pid(self) -> str:
        return self.shell(f"pidof {PACKAGE}").strip()

    def focus(self) -> str:
        match = re.search(r"mCurrentFocus=Window\{\S+ u\d+ ([^}]+)\}", self.shell("dumpsys window"))
        return match.group(1) if match else ""


def components(dump: str, label: str) -> list:
    match = re.search(rf"^\s+{label}:\n((?:\s+{re.escape(PACKAGE)}\S*\n)+)", dump, re.M)
    return sorted(line.strip() for line in match.group(1).splitlines()) if match else []


def state(device: Device) -> dict:
    dump = device.shell(f"dumpsys package {PACKAGE}")
    entry = dump[dump.index(f"Package [{PACKAGE}]"):] if f"Package [{PACKAGE}]" in dump else dump

    def first(pattern: str):
        match = re.search(pattern, entry)
        return match.group(1).strip() if match else None

    path = device.shell(f"pm path {PACKAGE}").strip().removeprefix("package:")
    services = device.shell(f"dumpsys activity services {PACKAGE}")
    return {
        "versionName": first(r"versionName=(\S+)"),
        "versionCode": first(r"versionCode=(\d+)"),
        "lastUpdateTime": first(r"lastUpdateTime=([^\n]+)"),
        "apkMd5": device.shell(f"md5sum '{path}'").split(" ")[0],
        "firstInstallTime": first(r"firstInstallTime=([^\n]+)"),
        "ceDataInode": first(r"ceDataInode=(\d+)"),
        "enabledComponents": components(entry, "enabledComponents"),
        "disabledComponents": components(entry, "disabledComponents"),
        "permissions": sorted(set(re.findall(r"(android\.permission\.\w+): granted=true", entry))),
        "appOps": sorted(line.strip().split(";")[0] for line in device.shell(f"cmd appops get {PACKAGE}").splitlines()
                         if re.match(r"\s*(RECORD_AUDIO|SYSTEM_ALERT_WINDOW|RUN_ANY_IN_BACKGROUND|RUN_IN_BACKGROUND)",
                                     line)),
        "listeningServiceRuns": "ResidentListener" in services,
    }


def view_positions(device: Device) -> list:
    """(class, left, top, right, bottom) of every visible view of the home screen, in screen pixels."""
    dump = device.shell(f"dumpsys activity {HOME}")
    start = dump.find("View Hierarchy:")
    stack, views = [], []
    for line in dump[start:].splitlines()[1:]:
        match = re.match(r"^(\s+)([\w.$]+)\{\S+ (\S+) \S+ (-?\d+),(-?\d+)-(-?\d+),(-?\d+)", line)
        if not match:
            if line.strip().startswith("DecorView@"):
                stack = []
            continue
        depth, name, flags = len(match.group(1)), match.group(2), match.group(3)
        left, top, right, bottom = map(int, match.groups()[3:])
        while stack and stack[-1][0] >= depth:
            stack.pop()
        x, y, shown = (stack[-1][1], stack[-1][2], stack[-1][3]) if stack else (0, 0, True)
        shown = shown and flags.startswith("V")
        stack.append((depth, x + left, y + top, shown))
        if shown:
            views.append((name, x + left, y + top, x + right, y + bottom))
    return views


def more_button(device: Device):
    buttons = [view for view in view_positions(device) if view[0].endswith("ImageButton") and view[3] > view[1]]
    if not buttons:
        return None
    top = min(view[2] for view in buttons)
    row = [view for view in buttons if abs(view[2] - top) < (view[4] - view[2]) // 2]
    last = max(row, key=lambda view: view[3])
    return (last[1] + last[3]) // 2, (last[2] + last[4]) // 2, len(row)


def crashes(device: Device, since: str) -> int:
    log = device.shell(f"logcat -d -b crash,main,system -v threadtime -T '{since}'", timeout=90)
    return len(re.findall(rf"(?:Process: {re.escape(PACKAGE)}|ANR in {re.escape(PACKAGE)})", log))


def popup_open(device: Device) -> bool:
    return device.focus().startswith("PopupWindow:")


def open_home(device: Device) -> bool:
    print("am start:", " ".join(device.shell(f"am start -W -n {HOME}").split())[:200])
    end = time.time() + 20
    while time.time() < end and PACKAGE not in device.focus():
        time.sleep(0.5)
    time.sleep(6)
    ok = "LauncherActivity" in device.focus()
    print("PASS" if ok else "FAIL", "home screen in front:", device.focus())
    return ok


def open_menu(device: Device) -> bool:
    found = more_button(device)
    if not found:
        print("FAIL no image button in the top bar")
        return False
    x, y, count = found
    device.shell("input keyevent KEYCODE_WAKEUP")  # HyperOS swallows the first tap on a dimmed screen
    time.sleep(1)
    device.shell(f"input tap {x} {y}")
    end = time.time() + 6
    while time.time() < end and not popup_open(device):
        time.sleep(0.5)
    ok = popup_open(device)
    print("PASS" if ok else "FAIL", f"More menu open (tap {x},{y}, {count} image buttons in the row)")
    return ok


def frames(device: Device) -> int:
    match = re.search(r"Total frames rendered: (\d+)", device.shell(f"dumpsys gfxinfo {PACKAGE}"))
    return int(match.group(1)) if match else -1


def watch(device: Device, seconds: int):
    """Frames drawn and layout warnings logged by the application during the next seconds."""
    since = device.shell("date '+%m-%d %H:%M:%S.000'").strip()
    device.shell(f"dumpsys gfxinfo {PACKAGE} reset")
    before = frames(device)
    time.sleep(seconds)
    drawn = frames(device) - before
    log = device.shell(f"logcat -d -v threadtime -T '{since}' --pid={device.pid().split()[0]}", timeout=90)
    return drawn, len(re.findall(r"requestLayout\(\) improperly called", log))


def menu(device: Device, seconds: int, shots, label: str) -> bool:
    shot(device, shots, f"{label}-home")
    idle, _ = watch(device, seconds)
    if not open_menu(device):
        return False
    time.sleep(2)  # the opening animation
    drawn, warnings = watch(device, seconds)
    still = popup_open(device)
    shot(device, shots, f"{label}-menu")
    settled = drawn <= idle + 2 * seconds and warnings == 0 and still
    print("PASS" if settled else "FAIL", f"menu settled: {drawn} frames and {warnings} layout warnings in {seconds} s "
          f"(menu closed: {idle} frames), menu still open {still}")
    return settled


def shot(device: Device, directory, name: str) -> None:
    if directory:
        directory.mkdir(parents=True, exist_ok=True)
        (directory / f"{device.serial}-{name}.png").write_bytes(device.run("exec-out", "screencap", "-p", binary=True))


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--serial", required=True)
    parser.add_argument("--state", type=pathlib.Path)
    parser.add_argument("--compare", nargs=2, type=pathlib.Path)
    parser.add_argument("--menu", action="store_true")
    parser.add_argument("--seconds", type=int, default=20)
    parser.add_argument("--shots", type=pathlib.Path)
    parser.add_argument("--label", default="now")
    args = parser.parse_args()
    device = Device(args.serial)
    ok = True
    if args.compare:
        before, after = (json.loads(path.read_text(encoding="utf-8")) for path in args.compare)
        for key in sorted(before.keys() | after.keys()):
            same = before.get(key) == after.get(key)
            if key in VOLATILE:
                print("info", key, before.get(key), "->", after.get(key))
            else:
                print("same" if same else "DIFF", key, "" if same else f"{before.get(key)} -> {after.get(key)}")
                ok = ok and same
        return 0 if ok else 1
    if args.state:
        result = state(device)
        args.state.write_text(json.dumps(result, indent=2), encoding="utf-8", newline="\n")
        print(json.dumps(result))
    if args.menu:
        since = device.shell("date '+%m-%d %H:%M:%S.000'").strip()
        try:
            ok = open_home(device) and ok
            ok = ok and menu(device, args.seconds, args.shots, args.label)
        finally:
            if popup_open(device):
                device.shell("input keyevent KEYCODE_BACK")
            device.shell("input keyevent KEYCODE_HOME")
        found = crashes(device, since)
        print("PASS" if not found else "FAIL", "crash or ANR records:", found)
        ok = ok and not found
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
