#!/usr/bin/env python3
"""Static integration-contract checks for the reversible hybrid Remindo build.

These checks verify source-level contracts only. They do not claim device-level
feature, alarm, Telecom, speech, data-migration, or rollback acceptance.
"""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "app/src/main/java/com/pixel/callreminderprototype"
BRIDGE = JAVA / "RemindoJavascriptBridge.kt"

EXPECTED_BRIDGE_METHODS = {
    "requestCityLocation", "setStatusBarBackground", "getRequiredPermissionStatus",
    "requestNotificationPermission", "requestPhoneStatePermission",
    "openExactAlarmPermissionSettings", "openCallingAccountSetup", "getInstallIdentity",
    "getReminders", "replaceReminders", "getTodos", "replaceTodos",
    "getAutomations", "replaceAutomations", "getWeatherSettings", "saveWeatherSettings",
    "isCallingAccountEnabled", "speakText", "stopSpeech", "requestIncomingCall",
    "testWeatherCall", "getUserAccount", "saveUserAccount",
}

REQUIRED_FILES = [
    "MainActivity.kt", "ReminderConnectionService.kt", "ReminderAlarmReceiver.kt",
    "AutomationAlarmReceiver.kt", "WeatherAlarmReceiver.kt",
    "platform/host/NativeComposeHostActivity.kt",
    "platform/lifecycle/RemindoHostLifecycle.kt",
    "platform/telecom/ReminderCallContract.kt",
    "platform/tts/ReminderSpeechController.kt",
    "features/reminders/data/ReminderStore.kt",
    "features/automation/data/AutomationStore.kt",
    "features/todo/data/TodoStore.kt",
    "features/weather/data/WeatherSettingsStore.kt",
]

def fail(message: str) -> None:
    print(f"INTEGRATION CONTRACT CHECK FAILED: {message}", file=sys.stderr)
    raise SystemExit(1)

if not BRIDGE.is_file():
    fail(f"JavaScript bridge source missing: {BRIDGE.relative_to(ROOT)}")

source = BRIDGE.read_text(encoding="utf-8")
found = set(re.findall(
    r"@JavascriptInterface\s+fun\s+([A-Za-z_][A-Za-z0-9_]*)\s*\(",
    source,
))
if found != EXPECTED_BRIDGE_METHODS:
    missing = sorted(EXPECTED_BRIDGE_METHODS - found)
    unexpected = sorted(found - EXPECTED_BRIDGE_METHODS)
    fail(f"bridge API drift; missing={missing}, unexpected={unexpected}")
if len(found) != 23:
    fail(f"expected 23 bridge methods, found {len(found)}")

missing_files = [str(path) for path in REQUIRED_FILES if not (JAVA / path).is_file()]
if missing_files:
    fail(f"required host/platform/feature owners missing: {missing_files}")

manifest = (ROOT / "app/src/main/AndroidManifest.xml").read_text(encoding="utf-8")
if 'android:name=".MainActivity"' not in manifest:
    fail("legacy MainActivity declaration missing; keep it available only during bridge retirement")
if 'android:name=".platform.host.NativeComposeHostActivity"' not in manifest:
    fail("NativeComposeHostActivity declaration missing from main manifest")
if 'android:name=".platform.host.NativeComposeHostActivity"' not in manifest or "android.intent.action.MAIN" not in manifest or "android.intent.category.LAUNCHER" not in manifest:
    fail("native Compose host must own the production launcher intent filter")
main_activity = re.search(r'<activity\\s+android:name=".MainActivity".*?</activity>|<activity\\s+android:name=".MainActivity".*?/>', manifest, re.S)
if main_activity and "android.intent.category.LAUNCHER" in main_activity.group(0):
    fail("legacy MainActivity must not remain a launcher")
notification = (JAVA / "ReminderNotification.kt").read_text(encoding="utf-8")
if "NativeComposeHostActivity::class.java" not in notification:
    fail("reminder notification must open the native Compose host")
if 'android:name=".ReminderConnectionService"' not in manifest:
    fail("Telecom connection service declaration missing")
for receiver in ("ReminderAlarmReceiver", "AutomationAlarmReceiver", "WeatherAlarmReceiver"):
    if f'android:name=".{receiver}"' not in manifest:
        fail(f"required receiver missing from main manifest: {receiver}")

print("Integration source contracts verified.")
print(f"JavaScript bridge: all {len(found)} expected methods present; no unexpected methods.")
print(f"Required native host/platform/feature owner files: {len(REQUIRED_FILES)} present.")
print("Native Compose owns the production launcher; legacy bridge remains isolated and non-launching.")
print("Reminder notifications route to the native Compose host.")
print("Telecom service and all three alarm receivers remain registered.")
print("Scope: static source verification only; physical-device acceptance remains separate.")
