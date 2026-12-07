#!/usr/bin/env python3
"""Static contracts for the Kotlin/Compose-only Remindo Android application."""
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "app/src/main/java/com/pixel/callreminderprototype"
EXPECTED_LAUNCHER = ".platform.host.NativeComposeHostActivity"
ANDROID = "{http://schemas.android.com/apk/res/android}"

REQUIRED_FILES = [
    "platform/telecom/ReminderConnectionService.kt",
    "platform/alarm/ReminderAlarmReceiver.kt",
    "platform/alarm/AutomationAlarmReceiver.kt",
    "platform/alarm/WeatherAlarmReceiver.kt",
    "platform/host/NativeComposeHostActivity.kt",
    "application/di/RemindoAppContainer.kt",
    "application/navigation/AutomationNavigation.kt",
    "application/navigation/ReminderNavigation.kt",
    "application/navigation/TodoNavigation.kt",
    "platform/lifecycle/RemindoHostLifecycle.kt",
    "platform/telecom/ReminderCallContract.kt",
    "platform/telecom/ReminderTelecomGateway.kt",
    "platform/tts/NativeSpeechCoordinator.kt",
    "features/reminders/data/local/ReminderLocalDataSource.kt",
    "features/automation/data/local/AutomationLocalDataSource.kt",
    "features/todo/data/local/TodoLocalDataSource.kt",
    "features/weather/data/local/WeatherSettingsLocalDataSource.kt",
    "application/navigation/RemindoNavHost.kt",
    "application/navigation/RemindoAppShell.kt",
]

FORBIDDEN_FILES = [
    "MainActivity.kt",
    "RemindoJavascriptBridge.kt",
    "platform/webview/RemindoWebViewFactory.kt",
    "platform/tts/WebSpeechCoordinator.kt",
    "platform/permission/PermissionCoordinator.kt",
]

def fail(message: str) -> None:
    print(f"NATIVE APP CONTRACT CHECK FAILED: {message}", file=sys.stderr)
    raise SystemExit(1)

missing = [path for path in REQUIRED_FILES if not (JAVA / path).is_file()]
if missing:
    fail(f"required Kotlin application owners are missing: {missing}")

remaining = [path for path in FORBIDDEN_FILES if (JAVA / path).exists()]
if remaining:
    fail(f"legacy WebView/bridge implementation remains: {remaining}")

legacy_suffixes = {".ts", ".tsx", ".js", ".jsx", ".mjs", ".cjs"}
legacy_sources = [
    path.relative_to(ROOT)
    for path in ROOT.rglob("*")
    if path.is_file()
    and path.suffix.lower() in legacy_suffixes
    and ".git" not in path.parts
    and "build" not in path.parts
    and "node_modules" not in path.parts
]
if legacy_sources:
    fail(f"legacy TypeScript/JavaScript source files remain: {legacy_sources[:30]}")

if (ROOT / "package.json").exists() or (ROOT / "package-lock.json").exists():
    fail("Node package manifests must not remain in the native-only repository")

manifest_path = ROOT / "app/src/main/AndroidManifest.xml"
manifest = ET.parse(manifest_path).getroot()
application = manifest.find("application")
if application is None:
    fail("main manifest has no application element")

launchers = []
for activity in application.findall("activity"):
    name = activity.attrib.get(ANDROID + "name")
    exported = activity.attrib.get(ANDROID + "exported")
    has_main = any(
        "android.intent.action.MAIN" in {
            node.attrib.get(ANDROID + "name") for node in intent.findall("action")
        }
        and "android.intent.category.LAUNCHER" in {
            node.attrib.get(ANDROID + "name") for node in intent.findall("category")
        }
        for intent in activity.findall("intent-filter")
    )
    if has_main:
        launchers.append((name, exported))

if launchers != [(EXPECTED_LAUNCHER, "true")]:
    fail(f"expected only exported native Compose launcher, found {launchers!r}")

if any(activity.attrib.get(ANDROID + "name") == ".MainActivity"
       for activity in application.findall("activity")):
    fail("legacy MainActivity must not remain in the application manifest")

services = {
    node.attrib.get(ANDROID + "name") for node in application.findall("service")
}
if ".platform.telecom.ReminderConnectionService" not in services:
    fail("Telecom connection service declaration missing")

receivers = {
    node.attrib.get(ANDROID + "name") for node in application.findall("receiver")
}
for receiver in (".platform.alarm.ReminderAlarmReceiver", ".platform.alarm.AutomationAlarmReceiver", ".platform.alarm.WeatherAlarmReceiver"):
    if receiver not in receivers:
        fail(f"required alarm receiver missing: {receiver}")

notification = (JAVA / "platform/notification/ReminderNotification.kt").read_text(encoding="utf-8")
if "NativeComposeHostActivity::class.java" not in notification:
    fail("reminder notifications must open the native Compose host")

gradle = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
for forbidden in ("androidx.webkit", "copyReactWebApp", "dist/"):
    if forbidden in gradle:
        fail(f"legacy web runtime/build dependency remains in app Gradle file: {forbidden}")

print("Native application source contracts verified.")
print("Production launcher: NativeComposeHostActivity only.")
print("Required Kotlin feature, persistence, alarm, Telecom and speech owners are present.")
print("Legacy WebView host and JavaScript bridge source files are absent.")
print("Reminder notifications and all alarm receivers target the native application.")
