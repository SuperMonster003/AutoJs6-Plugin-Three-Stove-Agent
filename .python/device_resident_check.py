"""Voice entries of roadmap P17 on one device: install the debug and androidTest APKs, then run only the P17 tests.

Usage: py .python/device_resident_check.py --serial QV710AF65F [--acoustic] [--min-volume 40] [--grant-overlay] [--tests a,b]
       [--skip-install] [--macaw-takeover [sheet|assistant]] [--unlock-wait 90]

Runs the VOICE_COMMAND draft entries (workbench and floating card, E2), the resident listener checks that need no
3-Macaw Speech and the conflict with another app's resident listener (a disabled service of the test APK, E2), and the
listening time and "only while charging" of P17.7 (D81, D82): the two settings rows, an expired listening time after a
reboot, on a visible screen and at a start, and with a ready 3-Macaw Speech the deadline (moved a few seconds ahead) and
the pause and resume across simulated power changes (`dumpsys battery unplug` / `set ac 1`; the script resets the battery
state afterwards in any case). P28 (D102): the workbench and the settings screen started while the user is away (the
screen off, or on behind the lock screen) must start no listener, keep the switch on and leave 3-Macaw Speech's
microphone alone, and resume the listener once the screen is on and the lock screen dismissed (on a phone with a lock
password only the two rounds with the screen off run, and the maintainer unlocks the phone each time it lights up by
itself, within `--unlock-wait` seconds; without that option the case skips there). P26 (D98): with 3-Macaw Speech 1.6.0 and later, three dictations that another client of
its speech service opens in a row while the listener waits must each be ready (not SESSION_BUSY) and make the
notification and the settings switch say the listener paused until each ends; with an earlier 3-Macaw Speech the
dictation must find the wake session of version 1 busy as before. With `--acoustic` that case then plays the wake word
once more, and the run also covers the E3 cases: on a phone with 3-Macaw Speech, its wake word and recognition models and the
microphone granted, the phone plays the pinned test recordings through its own speaker (the media volume as set, raised
to 40 % only when lower and then restored; `--min-volume` raises that floor for a phone whose microphone needs more, for
example 70 on the XQ-AT72, and only when the maintainer agreed); the sentence after the wake word must become a draft from the background
(workbench or notification) and on the floating card, and a round without speech must give the card its earlier draft
back. The floating card cases need the overlay permission: they skip without it, unless `--grant-overlay` lets them
allow it through appops for their duration (restored afterwards; the dialog is never touched). `--tests` limits the run
to the named test methods. `--macaw-takeover` runs only the joint case with 3-Macaw Speech (its roadmap D57, ours P17
"(other plugins)"): while the listener waits, the phone opens 3-Macaw Speech's RECOGNIZE_SPEECH sheet (`sheet`, the
default; no digital assistant role needed) or presses the assist key (`assistant`, after the maintainer chose 3-Macaw
Speech as the default digital assistant; the back key closes its sheet afterwards) and plays the wake word and a
sentence into it; the listener must not wake meanwhile and must wake again afterwards, and 3-Macaw Speech's own log must
show the wake session yield and resume (the keyword alone is played before and after); with 3-Macaw Speech 1.6.0 and
later the notification must also say the listener paused meanwhile. The acoustic cases need the
media stream on the phone's speaker, which is checked first. Prints one PASS / FAIL / SKIP line per test, the key
numbers the tests log (never draft
text), what 3-Macaw Speech's microphone activity did on API 34+, the state the run leaves behind, and a summary. Every
test restores the switch, the wake word settings, the floating ball settings and the media volume it changes.
Build the APKs first with `gradlew :app:assembleDebug :app:assembleDebugAndroidTest`.
"""
import argparse
import pathlib
import re
import subprocess
import sys
import tempfile
import time

ROOT = pathlib.Path(__file__).resolve().parents[1]
PACKAGE = "io.github.supermonster003.autojs6.plugin.three.stove.agent"
MACAW = "io.github.supermonster003.autojs6.plugin.three.macaw.speech"
RUNNER = f"{PACKAGE}.test/{PACKAGE}.ThreeStoveAgentTestRunner"
RESIDENT = f"{PACKAGE}.speech.ResidentListenerDeviceTest"
TESTS = [
    f"{PACKAGE}.ui.WorkbenchActivityTest#voiceCommandOpensADraftOnlyAndBorrowsTheApplicationLabel",
    f"{RESIDENT}#theSwitchIsTheComponentStateThatOtherAppsQuery",
    f"{RESIDENT}#theSettingsAliasOpensTheResidentRows",
    f"{RESIDENT}#rebootAndUpdateOnlyRemindAnEnabledListener",
    f"{RESIDENT}#aDraftWithoutTheBallOpensTheWorkbenchOrANotification",
    f"{RESIDENT}#voiceCommandFillsTheFloatingCardAndReplacesItsDraft",
    f"{RESIDENT}#anotherResidentListenerKeepsThisOneOff",
    f"{RESIDENT}#theListeningTimeAndChargingRowsSaveAtOnce",
    f"{RESIDENT}#anExpiredListeningTimeTurnsOffInsteadOfResumingOrReminding",
    f"{RESIDENT}#aScreenStartedWhileTheUserIsAwayWaitsForTheUser",
    f"{RESIDENT}#theListeningTimeTurnsTheListenerOffAtItsDeadline",
    f"{RESIDENT}#onlyWhileChargingPausesUnpluggedAndContinuesPluggedIn",
    f"{RESIDENT}#anotherDictationPausesTheListenerInsteadOfFindingItBusy",
]
ACOUSTIC = [
    f"{RESIDENT}#theWakeWordAndTheNextSentenceBecomeADraft",
    f"{RESIDENT}#theFloatingCardListensThenRestoresOrTakesTheDraft",
]
JOINT = {
    "sheet": f"{RESIDENT}#macawVoiceInputSilencesTheListenerUntilItCloses",
    "assistant": f"{RESIDENT}#macawAssistantSilencesTheListenerUntilItCloses",
}
# Only "key=value" numbers and enums of the tests' own log lines are shown.
NUMBERS = re.compile(r"\b(\w+)=([\w.:-]+)")


def adb(serial: str, *args: str) -> str:
    result = subprocess.run(["adb", "-s", serial, *args], capture_output=True, text=True, encoding="utf-8", errors="replace")
    return result.stdout + result.stderr


def install(serial: str) -> bool:
    outputs = ROOT / "app/build/outputs/apk"
    for apk in (outputs / "debug").glob("*.apk"), (outputs / "androidTest/debug").glob("*.apk"):
        files = sorted(apk)
        if len(files) != 1:
            print(f"FAIL install: expected one APK, found {len(files)}")
            return False
        output = adb(serial, "install", "-r", "-t", str(files[0]))
        print(("PASS" if "Success" in output else "FAIL") + f" install {files[0].name}")
        if "Success" not in output:
            return False
    return True


def state(serial: str) -> dict:
    """Device facts as numbers and enums only: API level, 3-Macaw Speech version, media volume and its output, and Stove's
    overlay mode."""
    # `cmd media_session` answers from API 29; older phones have the `media` command.
    volume = re.search(r"volume is (\d+) in range \[0\.\.(\d+)\]", adb(serial, "shell", "cmd", "media_session", "volume", "--stream", "3", "--get")) \
        or re.search(r"volume is (\d+) in range \[0\.\.(\d+)\]", adb(serial, "shell", "media", "volume", "--stream", "3", "--get"))
    music = re.search(r"- STREAM_MUSIC:.*?Devices: (\w+)", adb(serial, "shell", "dumpsys", "audio"), re.S)
    overlay = re.search(r"SYSTEM_ALERT_WINDOW: (\w+)", adb(serial, "shell", "appops", "get", PACKAGE, "SYSTEM_ALERT_WINDOW"))
    macaw = re.search(r"versionCode=(\d+)", adb(serial, "shell", "dumpsys", "package", MACAW))
    return {
        "api": adb(serial, "shell", "getprop", "ro.build.version.sdk").strip(),
        "macawVersion": macaw.group(1) if macaw else "missing",
        "volume": f"{volume.group(1)}/{volume.group(2)}" if volume else "unknown",
        "output": music.group(1) if music else "unknown",
        "overlay": overlay.group(1) if overlay else "default",
    }


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--serial", required=True)
    parser.add_argument("--acoustic", action="store_true")
    parser.add_argument("--min-volume", type=int, default=40, help="lowest media volume in percent for the acoustic cases")
    parser.add_argument("--grant-overlay", action="store_true")
    parser.add_argument("--tests", default="", help="comma separated test method names")
    parser.add_argument("--skip-install", action="store_true")
    parser.add_argument("--unlock-wait", type=int, default=0,
                        help="seconds the away case waits for the maintainer to unlock a phone with a lock password")
    parser.add_argument("--macaw-takeover", nargs="?", const="sheet", choices=sorted(JOINT),
                        help="only the joint case with the 3-Macaw Speech voice input sheet or digital assistant")
    options = parser.parse_args()
    if not options.skip_install and not install(options.serial):
        return 1
    acoustic = options.acoustic or bool(options.macaw_takeover)
    tests = [JOINT[options.macaw_takeover]] if options.macaw_takeover else TESTS + (ACOUSTIC if options.acoustic else [])
    if options.tests:
        wanted = {name.strip() for name in options.tests.split(",") if name.strip()}
        tests = [test for test in tests if test.rsplit("#", 1)[1] in wanted]
        if len(tests) != len(wanted):
            print("FAIL unknown or excluded test names (acoustic cases need --acoustic)")
            return 1
    before = state(options.serial)
    print("DEVICE " + " ".join(f"{key}={value}" for key, value in before.items()))
    if acoustic and before["output"] != "speaker":
        print(f"FAIL the media stream plays on {before['output']}, not the phone's speaker")
        return 1
    adb(options.serial, "logcat", "-c")
    # Streamed while the tests run: a run of several minutes overflows the device's log buffer.
    with tempfile.TemporaryFile() as captured:
        stream = subprocess.Popen(["adb", "-s", options.serial, "logcat", "-v", "brief", "-s", "StoveResidentTest:I",
                                   "StoveResidentListener:I", "ActivityTaskManager:V", "MacawSessions:I", "MacawVoiceInput:I",
                                   "MacawAssistant:I"],
                                  stdout=captured, stderr=subprocess.DEVNULL)
        try:
            output = adb(options.serial, "shell", "am", "instrument", "-w", "-r", "-e", "class", ",".join(tests),
                         "-e", "agent.resident.acoustic", "true" if acoustic else "false",
                         "-e", "agent.resident.macawTakeover", options.macaw_takeover or "off",
                         "-e", "agent.resident.overlay", "appops" if options.grant_overlay else "as-set",
                         "-e", "agent.resident.minVolume", str(options.min_volume),
                         "-e", "agent.resident.unlockWait", str(options.unlock_wait), RUNNER)
            time.sleep(2)
        finally:
            stream.terminate()
            stream.wait(timeout=10)
            # The charging case simulates the power; an interrupted run must not leave the phone "unplugged".
            adb(options.serial, "shell", "dumpsys", "battery", "reset")
        captured.seek(0)
        log = captured.read().decode("utf-8", errors="replace")
    # Instrumentation status blocks: test name, then INSTRUMENTATION_STATUS_CODE (0 ok, -1 error, -2 failure, -3 ignored, -4 assumption).
    results = {}
    current = None
    for line in output.splitlines():
        if line.startswith("INSTRUMENTATION_STATUS: test="):
            current = line.split("=", 1)[1].strip()
        elif line.startswith("INSTRUMENTATION_STATUS_CODE:") and current:
            code = int(line.split(":", 1)[1])
            if code != 1:
                results[current] = {0: "PASS", -3: "SKIP", -4: "SKIP"}.get(code, "FAIL")
        elif line.startswith("INSTRUMENTATION_STATUS: stack=") and current:
            results.setdefault(current + ":reason", line.split("=", 1)[1].strip()[:200])
    failed = 0
    for test in tests:
        name = test.rsplit("#", 1)[1]
        status = results.get(name, "MISSING")
        failed += status not in ("PASS", "SKIP")
        reason = results.get(name + ":reason", "") if status in ("FAIL", "SKIP") else ""
        print(f"{status} {name}" + (f" ({reason})" if reason else ""))
    for line in log.splitlines():
        if "StoveResidentTest" in line or "StoveResidentListener" in line:
            pairs = NUMBERS.findall(line)
            if pairs:
                print("  " + " ".join(f"{key}={value}" for key, value in pairs))
    # API 34+: 3-Macaw Speech starts its microphone service through a transparent activity while Stove is visible (D74).
    starts = sum(1 for line in log.splitlines() if "START" in line and "MicrophoneStartActivity" in line)
    blocked = sum(1 for line in log.splitlines() if MACAW in line and re.search(r"[Bb]ackground activity (launch|start)|Abort background activity", line))
    print(f"  macawMicrophoneActivityStarts={starts} macawBackgroundStartsBlocked={blocked}")
    # 3-Macaw Speech's own lines of its D57 / D230 (before 1.6.0 "resumes after the takeover", since "resumes after <reason>").
    yields = sum(1 for line in log.splitlines() if "MacawSessions" in line and "yields the microphone" in line)
    resumes = sum(1 for line in log.splitlines() if "MacawSessions" in line and "resumes after" in line)
    print(f"  macawYields={yields} macawResumes={resumes}")
    if options.macaw_takeover:
        # Its voice input results: counts and result codes only.
        results = re.findall(r"Voice input result (-?\d+) \((\d+) chars\)", log)
        dictations = re.findall(r"Dictation done \((\d+) chars", log)
        print(f"  macawVoiceInputResults={','.join(f'{code}:{chars}' for code, chars in results) or 'none'} "
              f"macawAssistantDictations={','.join(dictations) or 'none'}")
    after = state(options.serial)
    services = adb(options.serial, "shell", "dumpsys", "activity", "services", f"{PACKAGE}/.speech.ResidentListenerService")
    # Only enabled components answer: Stove's switch and the test APK's rival must both be off again.
    listeners = adb(options.serial, "shell", "cmd", "package", "query-services", "--brief", "-a", "org.autojs.plugin.speech.action.RESIDENT_LISTENER")
    left = len(re.findall(rf"pkg={re.escape(PACKAGE)} id=55[2-5]\b", adb(options.serial, "shell", "dumpsys", "notification")))
    unchanged = after["volume"] == before["volume"] and after["overlay"] == before["overlay"]
    print(f"AFTER volume={after['volume']} overlay={after['overlay']} unchanged={str(unchanged).lower()} "
          f"listenerRunning={str('app=ProcessRecord' in services).lower()} enabledListeners={listeners.count(PACKAGE)} "
          f"residentNotifications={left}")
    failed += not unchanged
    summary = re.search(r"OK \((\d+) tests?\)|Tests run: (\d+),\s+Failures: (\d+)", output)
    print(f"SUMMARY serial={options.serial} acoustic={acoustic} macawTakeover={options.macaw_takeover} minVolume={options.min_volume} grantOverlay={options.grant_overlay} failed={failed} "
          + (summary.group(0) if summary else "no summary"))
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
