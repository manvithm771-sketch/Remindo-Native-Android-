#!/usr/bin/env python3
"""Enforce Kotlin package layout and dependency-direction contracts."""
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
BASE_PARTS = BASE.split(".")
DOMAIN_FORBIDDEN_PREFIXES = (
    "android.",
    "androidx.",
    "org.json",
    BASE + ".platform.",
    BASE + ".application.",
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
        expected_package = ".".join(relative.parent.parts)
        source_text = source.read_text(encoding="utf-8")
        package_match = PACKAGE.search(source_text)

        if not package_match:
            errors.append(f"{source.relative_to(ROOT)}: missing package declaration")
            continue

        package = package_match.group(1)
        if package != expected_package:
            errors.append(
                f"{source.relative_to(ROOT)}: package {package} != directory {expected_package}"
            )

        if source_root != SOURCE_ROOTS[0]:
            continue

        imports = IMPORT.findall(source_text)
        package_parts = package.split(".")

        if (
            len(package_parts) >= 5
            and package_parts[:3] == BASE_PARTS
            and package_parts[3] == "features"
        ):
            owner = package_parts[4]
            if "domain" in package_parts[5:]:
                for imported in imports:
                    if any(imported.startswith(prefix) for prefix in DOMAIN_FORBIDDEN_PREFIXES):
                        errors.append(
                            f"{source.relative_to(ROOT)}: domain imports forbidden dependency {imported}"
                        )
                    if imported.startswith(BASE + ".features."):
                        imported_parts = imported[len(BASE + ".features."):].split(".")
                        if imported_parts[0] != owner:
                            errors.append(
                                f"{source.relative_to(ROOT)}: domain imports feature {imported_parts[0]}"
                            )
                        if "data" in imported_parts or "presentation" in imported_parts:
                            errors.append(
                                f"{source.relative_to(ROOT)}: domain imports implementation {imported}"
                            )

        if package.startswith(BASE + ".platform."):
            for imported in imports:
                if imported.startswith(BASE + ".features."):
                    imported_parts = imported[len(BASE + ".features."):].split(".")
                    if "data" in imported_parts or "presentation" in imported_parts:
                        errors.append(
                            f"{source.relative_to(ROOT)}: platform imports feature implementation {imported}"
                        )

        is_composition_root = (
            package == BASE + ".application.di"
            or package.startswith(BASE + ".application.di.")
            or package == BASE + ".application.composition"
            or package.startswith(BASE + ".application.composition.")
        )
        if package.startswith(BASE + ".application.") and not is_composition_root:
            forbidden = (
                BASE + ".features.",
            )
            for imported in imports:
                if imported.startswith(forbidden):
                    imported_parts = imported[len(BASE + ".features."):].split(".")
                    if "data" in imported_parts:
                        errors.append(
                            f"{source.relative_to(ROOT)}: application orchestration bypasses a feature repository contract {imported}"
                        )

        if package.startswith(BASE + ".features."):
            feature_parts = package[len(BASE + ".features."):].split(".")
            owner = feature_parts[0]
            if "presentation" in feature_parts:
                forbidden = (
                    BASE + ".application.",
                    BASE + ".platform.",
                    BASE + f".features.{owner}.data.",
                )
                for imported in imports:
                    if any(imported.startswith(prefix) for prefix in forbidden):
                        errors.append(
                            f"{source.relative_to(ROOT)}: feature presentation imports outer/data implementation {imported}"
                        )
            if "data" in feature_parts:
                forbidden = (
                    BASE + ".application.",
                    BASE + ".platform.",
                    BASE + f".features.{owner}.presentation.",
                )
                for imported in imports:
                    if any(imported.startswith(prefix) for prefix in forbidden):
                        errors.append(
                            f"{source.relative_to(ROOT)}: feature data imports outer/presentation implementation {imported}"
                        )

        if package.startswith(BASE + ".core."):
            for imported in imports:
                if imported.startswith((
                    BASE + ".features.",
                    BASE + ".application.",
                    BASE + ".platform.",
                )):
                    errors.append(
                        f"{source.relative_to(ROOT)}: core imports outer-layer dependency {imported}"
                    )

if errors:
    print("ARCHITECTURE CONTRACT CHECK FAILED:", file=sys.stderr)
    print("\n".join(errors), file=sys.stderr)
    raise SystemExit(1)

print(f"Architecture contracts verified across {checked} Kotlin source files.")
print("Package paths and core/domain/platform dependency directions are consistent.")
