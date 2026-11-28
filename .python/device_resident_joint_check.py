"""Joint check of roadmap P26.7 with 3-Stone AI (its manual test 9): Stove's resident listener holds 3-Macaw Speech's
background wake session while 3-Stone AI talks through 3-Macaw Speech's session.

Usage: py .python/device_resident_joint_check.py --serial <serial> --stone-root <3-Stone AI checkout or export>
       [--stone-test conversation-local-live] [--min-volume 40] [--hold-seconds 2400] [--skip-install]

Needs a 3-Stone AI checkout or export whose debug and androidTest APKs are built; its own `.python/device_speech_check.py`
installs and runs them (and uninstalls its test APK). Installs Stove's debug and androidTest APKs first (unless
`--skip-install`). The shell cannot switch another app's component on Android 14+, so Stove's instrumentation case
`ResidentListenerDeviceTest#holdsTheListenerForAJointCheck` turns the listener on (from its settings screen, D74), goes
to the home screen and holds it; this script then runs the 3-Stone AI test, ends the hold through the `joint-stop` file
and reads the log lines of Stove and 3-Macaw Speech. Prints PASS / FAIL with counts only: how often Stove paused and
resumed for a dictation, 3-Macaw Speech's yields and resumes, how often 3-Macaw Speech's recognizer sheet started (0
expected) and the notification state transitions; never recognized text. The hold turns the listener off again in any
case. The 3-Stone AI test may play sound through the speaker: run it only when the maintainer agreed.
"""
import argparse
import pathlib
import re
import subprocess
import sys
import tempfile
import time

from device_resident_check import MACAW, PACKAGE, RESIDENT, RUNNER, adb, install

STONE = "io.github.supermonster003.autojs6.plugin.threestoneai"
STATE_KEY = f"{PACKAGE}.RESIDENT_STATE"
LISTENING_ID = 552
STOP = f"/sdcard/Android/data/{PACKAGE}/files/joint-stop"


def version(serial: str, package: str) -> str:
    found = re.search(r"versionCode=(\d+)", adb(serial, "shell", "dumpsys", "package", package))
    return found.group(1) if found else "missing"


def shown_state(serial: str) -> str | None:
    """The state name Stove put into its ongoing notification (D99), or None without one."""
    dump = adb(serial, "shell", "dumpsys", "notification", "--noredact")
    for record in re.split(r"\n\s*NotificationRecord\(", dump):
        if f"pkg={PACKAGE}" in record and re.search(rf"\bid={LISTENING_ID}\b", record):
            found = re.search(re.escape(STATE_KEY) + r"=String \((\w+)\)", record)
            return found.group(1) if found else "UNKNOWN"
    return None


def front(serial: str) -> str:
    found = re.search(r"topResumedActivity=ActivityRecord\{\S+ u\d+ ([^/ ]+)/", adb(serial, "shell", "dumpsys", "activity", "activities"))
    return found.group(1) if found else ""


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--serial", required=True)
    parser.add_argument("--stone-root", required=True, type=pathlib.Path)
    parser.add_argument("--stone-test", default="conversation-local-live")
    parser.add_argument("--min-volume", type=int, default=40)
    parser.add_argument("--hold-seconds", type=int, default=2400)
    parser.add_argument("--skip-install", action="store_true")
    options = parser.parse_args()
    serial = options.serial
    script = options.stone_root / ".python/device_speech_check.py"
    if not script.is_file():
        print(f"FAIL no 3-Stone AI device script under {options.stone_root}")
        return 1
    if not options.skip_install and not install(serial):
        return 1
    print(f"DEVICE api={adb(serial, 'shell', 'getprop', 'ro.build.version.sdk').strip()} stove={version(serial, PACKAGE)} "
          f"macaw={version(serial, MACAW)} stoneBefore={version(serial, STONE)}")
    adb(serial, "shell", "rm", "-f", STOP)
    adb(serial, "logcat", "-c")
    stone_passed = False
    with tempfile.TemporaryFile() as captured, tempfile.TemporaryFile() as held_output:
        stream = subprocess.Popen(["adb", "-s", serial, "logcat", "-v", "brief", "-s", "StoveResidentTest:I", "StoveResidentListener:I",
                                   "MacawSessions:I", "MacawVoiceInput:I", "ActivityTaskManager:I"], stdout=captured, stderr=subprocess.DEVNULL)
        held = subprocess.Popen(["adb", "-s", serial, "shell", "am", "instrument", "-w", "-r", "-e", "class",
                                 f"{RESIDENT}#holdsTheListenerForAJointCheck", "-e", "agent.resident.holdSeconds",
                                 str(options.hold_seconds), RUNNER], stdout=held_output, stderr=subprocess.STDOUT)
        try:
            deadline = time.monotonic() + 90
            while time.monotonic() < deadline and not (shown_state(serial) == "WAITING" and PACKAGE not in front(serial)):
                if held.poll() is not None:
                    break
                time.sleep(1)
            before = shown_state(serial)
            print(f"  listenerBefore={before} front={front(serial) or 'unknown'}")
            if before == "WAITING" and held.poll() is None:
                command = [sys.executable, "-u", str(script), "--serial", serial, "--only", options.stone_test,
                           "--min-volume", str(options.min_volume)]
                run = subprocess.run(command, cwd=options.stone_root, capture_output=True, text=True, encoding="utf-8",
                                     errors="replace", timeout=3600)
                # 3-Stone AI's script prints only results and key values, never recognized text.
                for line in run.stdout.splitlines():
                    if line.startswith(("PASS", "FAIL", "device", "  3-Macaw", "  " + options.stone_test)) or "fallback" in line.lower():
                        print("  stone: " + line.strip()[:300])
                stone_passed = run.returncode == 0 and f"PASS {options.stone_test}" in run.stdout
        finally:
            adb(serial, "shell", "mkdir", "-p", STOP.rsplit("/", 1)[0])
            adb(serial, "shell", "touch", STOP)
            try:
                held.wait(timeout=120)
            except subprocess.TimeoutExpired:
                held.kill()
            time.sleep(2)
            stream.terminate()
            stream.wait(timeout=10)
        held_output.seek(0)
        instrumentation = held_output.read().decode("utf-8", errors="replace")
        captured.seek(0)
        log = captured.read().decode("utf-8", errors="replace").splitlines()
    held_passed = "OK (1 test)" in instrumentation
    paused = sum(1 for line in log if "StoveResidentListener" in line and "Wake session paused for listen" in line)
    resumed = sum(1 for line in log if "StoveResidentListener" in line and "Wake session resumed after listen" in line)
    yields = sum(1 for line in log if "MacawSessions" in line and "yields the microphone (background, listen)" in line)
    resumes = sum(1 for line in log if "MacawSessions" in line and "resumes after listen" in line)
    sheets = sum(1 for line in log if "ActivityTaskManager" in line and "START" in line and
                 ("RECOGNIZE_SPEECH" in line or (MACAW in line and "VoiceInput" in line)))
    refused = sum(1 for line in log if "StoveResidentListener" in line and "Wake session refused" in line)
    for line in log:
        if "StoveResidentTest" in line and "case=joint" in line:
            print("  " + " ".join(f"{key}={value}" for key, value in re.findall(r"\b(\w+)=([\w.,:>-]+)", line)))
    print(f"  stovePaused={paused} stoveResumed={resumed} macawYields={yields} macawResumes={resumes} sheets={sheets} stoveRefused={refused}")
    print(f"AFTER stone={version(serial, STONE)} hold={'PASS' if held_passed else 'FAIL'} notification={shown_state(serial) or 'none'}")
    passed = stone_passed and held_passed and paused >= 1 and resumed == paused and yields == paused and resumes == yields \
        and sheets == 0 and refused == 0 and shown_state(serial) is None
    print(("PASS" if passed else "FAIL") + f" joint serial={serial} stoneTest={options.stone_test}")
    return 0 if passed else 1


if __name__ == "__main__":
    sys.exit(main())
