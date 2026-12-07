#!/usr/bin/env python3
"""Enforce Kotlin package layout and pure-domain dependency contracts."""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
SOURCE_ROOTS = (
    ROOT / "app/src/main/java",
    ROOT / "app/src/test/java",
    ROOT / "app/src/androidTest/java",
)
PACKAGE = re.compile(r"^\s*package\s+([A-Za-z0-9_.]+)", re.MULTILINE)
IMPORT = re.compile(r"^\s*import\s+([A-Za-z0-9_.*]+)", re.MULTILINE)
BASE = "com.pixel.callreminderprototype"
FORBIDDEN_DOMAIN_PREFIXES = (
    "android.",
    "androidx.",
    "org.json",
    BASE + ".platform.",
    BASE + ".core.",
)

errors = []
checked = 0
for source_root in SOURCE_ROOTS:
    if not source_root.is_dir():
        errors.append(f"Missing source set: {source_root.relative_to(ROOT)}")
        continue

    for source in sorted(source_root.rglob("*.kt")):
        checked += 1
        relative = source.relative_to(source_root)
        expected = ".".join(relative.parent.parts)
        content = source.read_text(encoding="utf-8")
        match = PACKAGE.search(content)
        if not match:
            errors.append(f"{source.relative_to(ROOT)}: missing package declaration")
            continue

        package = match.group(1)
        if package != expected:
            errors.append(
                f"{source.relative_to(ROOT)}: package {package} != directory {expected}"
            )

        if source_root != SOURCE_ROOTS[0]:
            continue
        package_parts = package.split(".")
        if len(package_parts) < 6 or package_parts[:4] != BASE.split(".") or package_parts[4] != "features":
            continue
        if "domain" not in package_parts[5:]:
            continue

        owner = package_parts[5]
        for imported in IMPORT.findall(content):
            if any(imported.startswith(prefix) for prefix in FORBIDDEN_DOMAIN_PREFIXES):
                errors.append(
                    f"{source.relative_to(ROOT)}: domain imports forbidden dependency {imported}"
                )
            if imported.startswith(BASE + ".features."):
                parts = imported[len(BASE + ".features."):].split(".")
                if parts[0] != owner:
                    errors.append(
                        f"{source.relative_to(ROOT)}: domain imports feature {parts[0]}"
                    )
                if "data" in parts or "presentation" in parts:
                    errors.append(
                        f"{source.relative_to(ROOT)}: domain imports implementation {imported}"
                    )

if errors:
    print("ARCHITECTURE CONTRACT CHECK FAILED:", file=sys.stderr)
    print("\n".join(errors), file=sys.stderr)
    raise SystemExit(1)

print(f"Architecture contracts verified across {checked} Kotlin source files.")
print("Source-set package paths are consistent; feature domain code remains pure Kotlin.")
