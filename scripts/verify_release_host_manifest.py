#!/usr/bin/env python3
"""Verify the merged release manifest preserves Remindo's current rollback host."""

from pathlib import Path
import sys
import xml.etree.ElementTree as ET

ANDROID_NS = "{http://schemas.android.com/apk/res/android}"
EXPECTED_PACKAGE = "com.pixel.callreminderprototype"
NATIVE_HOST_ACTIVITY = "com.pixel.callreminderprototype.platform.host.NativeComposeHostActivity"
LEGACY_ACTIVITY = "com.pixel.callreminderprototype.MainActivity"
DEBUG_PREVIEW_ACTIVITY = "com.pixel.callreminderprototype.NativePreviewActivity"


def fail(message: str) -> None:
    print(f"RELEASE MANIFEST CHECK FAILED: {message}", file=sys.stderr)
    raise SystemExit(1)


def component_name(raw: str | None) -> str | None:
    if not raw:
        return raw
    if raw.startswith("."):
        return EXPECTED_PACKAGE + raw
    if "." not in raw:
        return EXPECTED_PACKAGE + "." + raw
    return raw


manifest_root = Path("app/build/intermediates/merged_manifest/release")
candidates = sorted(manifest_root.rglob("AndroidManifest.xml")) if manifest_root.exists() else []
if not candidates:
    fail(f"No merged release manifest found under {manifest_root}")

# Prefer the final merged manifest path when AGP emits more than one candidate.
manifest_path = candidates[-1]
try:
    root = ET.parse(manifest_path).getroot()
except ET.ParseError as error:
    fail(f"Could not parse {manifest_path}: {error}")

package_name = root.attrib.get("package")
if package_name != EXPECTED_PACKAGE:
    fail(f"application package changed: expected {EXPECTED_PACKAGE}, found {package_name!r}")

application = root.find("application")
if application is None:
    fail("release manifest has no application element")

activities = application.findall("activity") + application.findall("activity-alias")
launchers = []
declared_activities = set()
for activity in activities:
    name = component_name(activity.attrib.get(ANDROID_NS + "name"))
    if name:
        declared_activities.add(name)
    has_main = False
    has_launcher = False
    for intent_filter in activity.findall("intent-filter"):
        actions = {node.attrib.get(ANDROID_NS + "name") for node in intent_filter.findall("action")}
        categories = {node.attrib.get(ANDROID_NS + "name") for node in intent_filter.findall("category")}
        has_main = has_main or "android.intent.action.MAIN" in actions
        has_launcher = has_launcher or "android.intent.category.LAUNCHER" in categories
    if has_main and has_launcher:
        launchers.append((name, activity.attrib.get(ANDROID_NS + "exported")))

if len(launchers) != 1:
    fail(f"expected exactly one release launcher, found {launchers!r}")
if launchers[0][0] != NATIVE_HOST_ACTIVITY:
    fail(f"release launcher must be {NATIVE_HOST_ACTIVITY}, found {launchers[0][0]!r}")
if launchers[0][1] != "true":
    fail("NativeComposeHostActivity launcher must be android:exported=true")

if LEGACY_ACTIVITY in declared_activities:
    fail("legacy MainActivity must not appear in the native-only release manifest")
if NATIVE_HOST_ACTIVITY not in declared_activities:
    fail("NativeComposeHostActivity is missing from the release manifest")
if DEBUG_PREVIEW_ACTIVITY in declared_activities:
    fail("debug-only NativePreviewActivity leaked into the release manifest")

required_services = {
    "com.pixel.callreminderprototype.platform.telecom.ReminderConnectionService",
}
required_receivers = {
    "com.pixel.callreminderprototype.platform.alarm.ReminderAlarmReceiver",
    "com.pixel.callreminderprototype.platform.alarm.AutomationAlarmReceiver",
    "com.pixel.callreminderprototype.platform.alarm.WeatherAlarmReceiver",
}
actual_services = {
    component_name(node.attrib.get(ANDROID_NS + "name"))
    for node in application.findall("service")
}
actual_receivers = {
    component_name(node.attrib.get(ANDROID_NS + "name"))
    for node in application.findall("receiver")
}
missing_services = required_services - actual_services
missing_receivers = required_receivers - actual_receivers
if missing_services:
    fail(f"required Telecom service missing: {sorted(missing_services)}")
if missing_receivers:
    fail(f"required alarm receivers missing: {sorted(missing_receivers)}")

print(f"Release manifest verified: {manifest_path}")
print(f"Package: {package_name}")
print(f"Only release launcher: {launchers[0][0]}")
print("Legacy MainActivity is absent from the native-only release manifest.")
print("Debug NativePreviewActivity is not registered in the release manifest.")
print("Existing Telecom service and reminder/automation/weather alarm receivers are retained.")
