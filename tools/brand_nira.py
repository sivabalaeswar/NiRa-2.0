#!/usr/bin/env python3
"""Apply NiRa product branding to the pinned Your Friend Android source at build time.

The upstream source is kept as an immutable submodule. Legal attribution and licence
text are intentionally preserved; app package namespace stays unchanged to avoid
breaking generated R references. The installed application ID becomes com.nira.agent.
"""
from pathlib import Path
import re

ROOT = Path("app/your-friend")
APP = ROOT / "app"
TEXT_SUFFIXES = {
    ".xml", ".java", ".kt", ".gradle", ".properties", ".html", ".js",
    ".css", ".json", ".txt", ".md", ".pro", ".sh", ".yml", ".yaml"
}
SKIP_PARTS = {".git", ".gradle", "build", ".idea"}
LEGAL_NAMES = {"LICENSE", "LICENSE.txt", "NOTICE", "NOTICE.txt", "COPYING"}

def replace_brand(text: str, path: Path) -> str:
    lines = text.splitlines(keepends=True)
    result = []
    for line in lines:
        # Keep the original project's mandatory credit and licence wording intact.
        if path.name == "strings.xml" and re.search(
            r'name="(?:about_credit|about_license_text)"', line
        ):
            result.append(line)
            continue
        line = re.sub(r"Your Friend", "NiRa", line, flags=re.IGNORECASE)
        line = re.sub(r"yourfriend", "nira", line, flags=re.IGNORECASE)
        line = re.sub(r"Theme\.YourFriend", "Theme.NiRa", line)
        result.append(line)
    return "".join(result)

def main() -> None:
    if not APP.is_dir():
        raise SystemExit(f"Android app source not found: {APP}")
    gradle = APP / "build.gradle"
    source = gradle.read_text(encoding="utf-8")
    updated, count = re.subn(
        r"applicationId\s+['\"]com\.suvo\.agent['\"]",
        "applicationId 'com.nira.agent'",
        source,
        count=1,
    )
    if count != 1:
        raise SystemExit("Could not safely locate the expected upstream applicationId")
    updated = re.sub(r"versionName\s+['\"][^'\"]+['\"]", "versionName '2.0.0'", updated, count=1)
    gradle.write_text(updated, encoding="utf-8")

    changed = []
    for path in APP.rglob("*"):
        if not path.is_file() or path.suffix.lower() not in TEXT_SUFFIXES:
            continue
        if any(part in SKIP_PARTS for part in path.parts) or path.name in LEGAL_NAMES:
            continue
        try:
            original = path.read_text(encoding="utf-8")
        except UnicodeDecodeError:
            continue
        branded = replace_brand(original, path)
        if branded != original:
            path.write_text(branded, encoding="utf-8")
            changed.append(str(path))
    print(f"NiRa branding applied: {len(changed)} source/resource files updated")
    print("Application ID: com.nira.agent | Version name: 2.0.0")
    print("Original Your Friend licence and attribution text preserved")

if __name__ == "__main__":
    main()
