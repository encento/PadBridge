#!/usr/bin/env python3
"""Record PadBridge downstream authorship without changing Chromium behavior."""
from pathlib import Path
import re
import sys

CREDIT = "Encento & an unreasonable amount of artificial imagination."
MARKER = "// PADBRIDGE_TV_AUTHORSHIP: " + CREDIT
if len(sys.argv) != 2:
    sys.exit("Usage: patch_authorship.py CHROMIUM_SRC")
path = Path(sys.argv[1]) / "chrome/android/java/src/org/chromium/chrome/browser/ChromeTabbedActivity.java"
source = path.read_text(encoding="utf-8")
if MARKER in source:
    print("PadBridge authorship already present")
    sys.exit(0)
match = re.search(r"(?m)^package org\.chromium\.chrome\.browser;[ \t]*$", source)
if not match:
    sys.exit("Unsupported Chromium source layout: no files changed")
source = source[:match.end()] + "\n\n" + MARKER + "\n// Credit for downstream PadBridge changes only; upstream authorship is unchanged." + source[match.end():]
path.write_text(source, encoding="utf-8")
print("Applied PadBridge authorship credit")
