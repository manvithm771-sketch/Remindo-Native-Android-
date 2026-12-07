#!/usr/bin/env python3
"""Enforce feature module boundaries for the single-module native Android app."""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
FEATURES = ROOT / "app/src/main/java/com/pixel/callreminderprototype/features"
IMPORT = re.compile(
    r"^\s*import\s+com\.pixel\.callreminderprototype\.features\.([A-Za-z0-9_]+)(?:\.|$)",
    re.MULTILINE,
)

violations = []
for source in sorted(FEATURES.rglob("*.kt")):
    relative = source.relative_to(FEATURES)
    if not relative.parts:
        continue
    owner = relative.parts[0]
    source_text = source.read_text(encoding="utf-8")
    for match in IMPORT.finditer(source_text):
        dependency = match.group(1)
        if dependency != owner:
            line = source_text.count("\n", 0, match.start()) + 1
            violations.append(
                f"{source.relative_to(ROOT)}:{line}: "
                f"{owner} feature imports {dependency} feature"
            )

if violations:
    print("FEATURE BOUNDARY CHECK FAILED:", file=sys.stderr)
    print("\n".join(violations), file=sys.stderr)
    raise SystemExit(1)

print("Feature boundary contracts verified: no feature imports another feature.")
