#!/bin/bash
# Verifies the built APK: identity, SDK levels, permissions, languages, services, signature.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/.local/share/android-sdk}}"
BUILD_TOOLS="$SDK/build-tools/${BUILD_TOOLS_VERSION:-35.0.0}"
AAPT2="$BUILD_TOOLS/aapt2"
APKSIGNER="$BUILD_TOOLS/apksigner"

APK="${1:-}"
if [ -z "$APK" ]; then
  APK="$(ls -t "$ROOT"/NSBanner-*.apk 2>/dev/null | head -1 || true)"
fi
if [ ! -f "$APK" ]; then
  echo "APK not found. Build it first with ./build.sh" >&2
  exit 1
fi

EXPECTED_PACKAGE="io.github.shardana23.nsbanner"
EXPECTED_VERSION="1.3.0"
FAIL=0
ok() { echo "  ok   $1"; }
ko() { echo "  FAIL $1"; FAIL=1; }
expect_contains() { # label haystack needle
  if printf '%s' "$2" | grep -qF -- "$3"; then ok "$1"; else ko "$1"; fi
}
expect_not_contains() {
  if printf '%s' "$2" | grep -qF -- "$3"; then ko "$1"; else ok "$1"; fi
}

BADGING="$("$AAPT2" dump badging "$APK")"
PERMISSIONS="$("$AAPT2" dump permissions "$APK")"
MANIFEST="$("$AAPT2" dump xmltree "$APK" --file AndroidManifest.xml)"
# --min-sdk-version 24 makes apksigner report both v2 and v3 blocks (with minSdk 29
# the platform always picks v3, so the default verify only reports v3).
SIGN="$("$APKSIGNER" verify --verbose --print-certs --min-sdk-version 24 "$APK" 2>/dev/null)"

echo "==> Self-test $APK"
expect_contains "package name" "$BADGING" "package: name='$EXPECTED_PACKAGE'"
expect_contains "version name" "$BADGING" "versionName='$EXPECTED_VERSION'"
expect_contains "minSdk 29" "$BADGING" "minSdkVersion:'29'"
expect_contains "targetSdk 35" "$BADGING" "targetSdkVersion:'35'"
expect_contains "application label NSBanner" "$BADGING" "application-label:'NSBanner'"
expect_contains "Italian resources" "$BADGING" "locales: '--_--' 'it'"
expect_contains "launchable activity" "$BADGING" "launchable-activity: name='io.github.shardana23.nsbanner.MainActivity'"
expect_contains "WRITE_SECURE_SETTINGS" "$PERMISSIONS" "android.permission.WRITE_SECURE_SETTINGS"
expect_contains "POST_NOTIFICATIONS" "$PERMISSIONS" "android.permission.POST_NOTIFICATIONS"
expect_not_contains "no INTERNET permission" "$PERMISSIONS" "android.permission.INTERNET"
expect_contains "localeConfig" "$MANIFEST" "localeConfig"
expect_contains "Quick Settings tile service" "$MANIFEST" "BannerTileService"
expect_contains "v2 signature" "$SIGN" "Verified using v2 scheme (APK Signature Scheme v2): true"
expect_contains "v3 signature" "$SIGN" "Verified using v3 scheme (APK Signature Scheme v3): true"

if [ "$FAIL" -ne 0 ]; then
  echo "Self-test failed." >&2
  exit 1
fi
echo "Self-test passed."
