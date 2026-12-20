#!/usr/bin/env bash
# Generates the static update manifest consumed by TodayCourse.
# Usage: scripts/generate-update-manifest.sh <apk> <versionCode> <versionName> [github_repo] [output]
# Set GITEE_REPO=starrycore/today-course (default) to put the Gitee Release APK first;
# set GITEE_REPO=none to publish GitHub-only URLs.
set -euo pipefail

APK="${1:?usage: $0 <apk> <versionCode> <versionName> [github_repo] [output]}"
VERSION_CODE="${2:?versionCode required}"
VERSION_NAME="${3:?versionName required}"
REPO="${4:-shmilycore/TodayCourse}"
OUT="${5:-update.json}"
GITEE_REPO="${GITEE_REPO:-starrycore/today-course}"

if [ ! -f "$APK" ]; then
  echo "APK not found: $APK" >&2
  exit 1
fi

TAG="v${VERSION_NAME#v}"
APK_NAME="$(basename "$APK")"
APK_URL="https://github.com/${REPO}/releases/download/${TAG}/${APK_NAME}"
GITEE_APK_URL=""
if [ -n "$GITEE_REPO" ] && [ "$GITEE_REPO" != "none" ]; then
  GITEE_APK_URL="https://gitee.com/${GITEE_REPO}/releases/download/${TAG}/${APK_NAME}"
fi
SHA256="$(sha256sum "$APK" | awk '{print $1}')"
SIZE="$(stat -c%s "$APK")"
PUBLISHED_AT="$(date +%Y-%m-%d)"

python3 - "$VERSION_CODE" "$VERSION_NAME" "$GITEE_APK_URL" "$APK_URL" "$SHA256" "$SIZE" "$PUBLISHED_AT" "$OUT" <<'PY'
import json
import re
import sys

version_code = int(sys.argv[1])
version_name = sys.argv[2]
gitee_url = sys.argv[3]
github_url = sys.argv[4]
sha256 = sys.argv[5]
size = int(sys.argv[6])
published_at = sys.argv[7]
out = sys.argv[8]

changelog = []
try:
    text = open("CHANGELOG.md", encoding="utf-8").read()
    pattern = r"(?ms)^## \[" + re.escape(version_name) + r"\][^\n]*\n(.*?)(?=^## \[|\Z)"
    match = re.search(pattern, text)
    if match:
        for raw in match.group(1).splitlines():
            line = raw.strip()
            if line.startswith("- "):
                item = line[2:].strip().replace("**", "").replace("`", "")
                changelog.append(item)
except FileNotFoundError:
    pass

if not changelog:
    changelog = [f"版本 {version_name}"]

manifest = {
    "versionCode": version_code,
    "versionName": version_name,
    "apkUrls": [u for u in (gitee_url, github_url) if u],
    "sha256": sha256,
    "size": size,
    "changelog": changelog[:8],
    "publishedAt": published_at,
}

with open(out, "w", encoding="utf-8") as f:
    json.dump(manifest, f, ensure_ascii=False, indent=2)
    f.write("\n")
print(f"Wrote {out}: {version_name} ({version_code}), {size} bytes, sha256={sha256}")
PY