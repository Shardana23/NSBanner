#!/bin/bash
# Build NSBanner without Gradle, using only the Android SDK build-tools + platform jar.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/.local/share/android-sdk}}"
BUILD_TOOLS_VERSION="${BUILD_TOOLS_VERSION:-35.0.0}"
PLATFORM_VERSION="${PLATFORM_VERSION:-android-35}"
BUILD_TOOLS="$SDK/build-tools/$BUILD_TOOLS_VERSION"
ANDROID_JAR="$SDK/platforms/$PLATFORM_VERSION/android.jar"

VERSION_CODE=4
VERSION_NAME="1.3.0"
OUT="$ROOT/NSBanner-$VERSION_NAME.apk"
BUILD="$ROOT/build"

# Release signing key. It lives outside the repository; the password is read
# from NSBANNER_KEYSTORE_PASS or from a local "<keystore>.pass" file (0600).
KEYSTORE="${NSBANNER_KEYSTORE:-$HOME/.config/nsbanner/release.keystore}"
KEY_ALIAS="${NSBANNER_KEY_ALIAS:-nsbanner}"
KEYSTORE_PASS="${NSBANNER_KEYSTORE_PASS:-}"

for f in "$BUILD_TOOLS/aapt2" "$BUILD_TOOLS/d8" "$BUILD_TOOLS/zipalign" "$BUILD_TOOLS/apksigner" "$ANDROID_JAR"; do
  [ -e "$f" ] || { echo "Missing required SDK file: $f" >&2; exit 1; }
done

if [ ! -f "$KEYSTORE" ]; then
  mkdir -p "$(dirname "$KEYSTORE")"
  if [ -z "$KEYSTORE_PASS" ]; then
    KEYSTORE_PASS="$(openssl rand -hex 16 2>/dev/null || date +%s%N)"
    (umask 077; printf '%s' "$KEYSTORE_PASS" > "$KEYSTORE.pass")
    echo "==> Generated local signing key $KEYSTORE"
    echo "    Password saved in $KEYSTORE.pass (keep both private, never commit them)."
  else
    echo "==> Generating signing key $KEYSTORE"
  fi
  keytool -genkeypair -v \
    -keystore "$KEYSTORE" -storetype PKCS12 \
    -alias "$KEY_ALIAS" -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KEYSTORE_PASS" -keypass "$KEYSTORE_PASS" \
    -dname "CN=NSBanner, O=Shardana23, C=IT" >/dev/null
else
  if [ -z "$KEYSTORE_PASS" ] && [ -f "$KEYSTORE.pass" ]; then
    KEYSTORE_PASS="$(cat "$KEYSTORE.pass")"
  fi
  if [ -z "$KEYSTORE_PASS" ]; then
    echo "Missing keystore password for $KEYSTORE (set NSBANNER_KEYSTORE_PASS)." >&2
    exit 1
  fi
fi
KEY_PASS="${NSBANNER_KEY_PASS:-$KEYSTORE_PASS}"

rm -rf "$BUILD"
mkdir -p "$BUILD/gen" "$BUILD/classes" "$BUILD/dex"

echo "==> Compiling resources (aapt2 compile)"
"$BUILD_TOOLS/aapt2" compile --dir "$ROOT/res" -o "$BUILD/res.zip"

echo "==> Linking resources (aapt2 link)"
"$BUILD_TOOLS/aapt2" link \
  -o "$BUILD/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest "$ROOT/AndroidManifest.xml" \
  -R "$BUILD/res.zip" \
  --java "$BUILD/gen" \
  --min-sdk-version 29 \
  --target-sdk-version 35 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME" \
  --auto-add-overlay

echo "==> Compiling Java sources"
find "$BUILD/gen" "$ROOT/src" -name '*.java' > "$BUILD/sources.txt"
javac --release 11 -encoding UTF-8 -Xlint:-options \
  -classpath "$ANDROID_JAR" \
  -d "$BUILD/classes" \
  @"$BUILD/sources.txt"

echo "==> Dexing (d8)"
find "$BUILD/classes" -name '*.class' > "$BUILD/classes.txt"
"$BUILD_TOOLS/d8" --release --lib "$ANDROID_JAR" --min-api 29 \
  --output "$BUILD/dex" @"$BUILD/classes.txt"

echo "==> Packaging APK"
(cd "$BUILD/dex" && zip -q -j "$BUILD/unsigned.apk" classes.dex)
"$BUILD_TOOLS/zipalign" -f -p 4 "$BUILD/unsigned.apk" "$BUILD/aligned.apk"

echo "==> Signing APK (v2 + v3)"
"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" --ks-type PKCS12 \
  --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$KEYSTORE_PASS" --key-pass "pass:$KEY_PASS" \
  --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled true \
  --out "$OUT" "$BUILD/aligned.apk"

echo "==> Verifying APK"
"$ROOT/scripts/selftest.sh" "$OUT"

echo "==> Built $OUT"
