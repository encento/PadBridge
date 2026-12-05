#!/usr/bin/env bash
set -euo pipefail
# Run on Ubuntu x86_64, not on TV. No root required except upstream dependency install.
KIT=$(cd -- "$(dirname -- "$0")" && pwd)
ROOT=${CHROMIUM_WORKDIR:-$HOME/padbridge-chromium}
CPU=${1:-arm64}
case "$CPU" in arm64|arm|x64|x86) ;; *) echo 'Usage: build-full-chromium.sh [arm64|arm|x64|x86]' >&2; exit 2;; esac
[[ $(uname -s) == Linux && $(uname -m) == x86_64 ]] || { echo 'Requires x86-64 Linux'; exit 2; }
[[ "$ROOT" != *' '* ]] || { echo 'Work path must not contain spaces'; exit 2; }
mkdir -p "$ROOT"
if [[ ! -d "$ROOT/src/.git" ]]; then
 free=$(df -Pk "$ROOT" | awk 'NR==2{print $4}')
 (( free >= 104857600 )) || { echo 'Need at least 100 GiB free on build volume'; exit 2; }
fi
if [[ ! -d "$ROOT/depot_tools/.git" ]]; then git clone https://chromium.googlesource.com/chromium/tools/depot_tools.git "$ROOT/depot_tools"; fi
export PATH="$PATH:$ROOT/depot_tools"
cd "$ROOT"
if [[ ! -d src/.git ]]; then fetch --nohooks --no-history android; fi
cd src
if [[ -n ${CHROMIUM_REVISION:-} ]]; then
 git fetch --depth=1 origin "$CHROMIUM_REVISION"
 git checkout --detach FETCH_HEAD
fi
# Record exact checkout. No silent updates or modifications to existing user browser.
git rev-parse HEAD > "$KIT/chromium-revision.txt"
build/install-build-deps.sh
gclient sync --nohooks
gclient runhooks
# Downstream credit, independent of fullscreen; control builds may explicitly opt out.
if [[ ${PADBRIDGE_AUTHORSHIP_PATCH:-1} == 1 ]]; then python3 "$KIT/patch_authorship.py" "$PWD"; fi
# Optional experimental keyboard/remote fullscreen overlay; fail closed if upstream differs.
if [[ ${PADBRIDGE_FULLSCREEN_PATCH:-1} == 1 ]]; then python3 "$KIT/patch_fullscreen.py" "$PWD"; fi
OUT=out/PadBridge-${CPU}
gn gen "$OUT" --args="target_os=\"android\" target_cpu=\"$CPU\" is_debug=false symbol_level=0 use_remoteexec=false"
autoninja -C "$OUT" chrome_public_apk
mkdir -p "$KIT/dist"
cp "$OUT/apks/ChromePublic.apk" "$KIT/dist/PadBridge-Chromium-${CPU}.apk"
cp "$KIT/chromium-revision.txt" "$KIT/dist/"
cp "$KIT/../AUTHORSHIP.txt" "$KIT/dist/AUTHORSHIP.txt"
sha256sum "$KIT/dist/PadBridge-Chromium-${CPU}.apk" > "$KIT/dist/SHA256-${CPU}.txt"
echo "Full Chromium APK: $KIT/dist/PadBridge-Chromium-${CPU}.apk"
