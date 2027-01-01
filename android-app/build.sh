#!/usr/bin/env bash
# בניית APK נייטיב בלי Gradle: aapt2 + javac + d8 + zipalign + apksigner.
# דורש את כלי הבנייה ב-~/workspace/android-build/tools (JDK 17, SDK 34).
set -euo pipefail
cd "$(dirname "$0")"

TOOLS="${ANDROID_TOOLS:-$HOME/workspace/android-build/tools}"
JAVA="$TOOLS/jdk/bin/java"
JAVAC="$TOOLS/jdk/bin/javac"
BT="$TOOLS/sdk/build-tools/34.0.0"
ANDROID_JAR="$TOOLS/sdk/platforms/android-34/android.jar"
KEYSTORE="${KEYSTORE:-$HOME/workspace/android-build/app/out/release.keystore}"
OUT_APK="${OUT_APK:-$HOME/workspace/goals/shirarabic/files/shirarabic-native.apk}"
# סיסמת החתימה לא נמצאת בקוד: ממשתנה סביבה KS_PASS או מקובץ מקומי מחוץ לריפו.
KS_PASS_FILE="${KS_PASS_FILE:-$HOME/workspace/android-build/ks-pass.txt}"
if [ -z "${KS_PASS:-}" ] && [ -f "$KS_PASS_FILE" ]; then KS_PASS="$(cat "$KS_PASS_FILE")"; fi
if [ -z "${KS_PASS:-}" ]; then echo "KS_PASS not set (env KS_PASS or file $KS_PASS_FILE)" >&2; exit 1; fi

BUILD=build
rm -rf "$BUILD"
mkdir -p "$BUILD/classes" "$BUILD/dex" "$BUILD/gen" "$(dirname "$OUT_APK")"

echo "== tests =="
./test.sh
echo "== aapt2 compile/link =="
"$BT/aapt2" compile --no-crunch --dir res -o "$BUILD/res.zip"
"$BT/aapt2" link -o "$BUILD/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  --java "$BUILD/gen" \
  "$BUILD/res.zip"

echo "== javac =="
find src "$BUILD/gen" -name '*.java' > "$BUILD/sources.txt"
"$JAVAC" -encoding UTF-8 -source 8 -target 8 \
  -classpath "$ANDROID_JAR" \
  -d "$BUILD/classes" @"$BUILD/sources.txt"

echo "== d8 =="
"$JAVA" -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 \
  --lib "$ANDROID_JAR" --min-api 24 --release \
  --output "$BUILD/dex" $(find "$BUILD/classes" -name '*.class')

cd "$BUILD/dex" && zip -q ../unsigned.apk classes.dex && cd ../..

echo "== zipalign + sign =="
"$BT/zipalign" -f 4 "$BUILD/unsigned.apk" "$BUILD/aligned.apk"
"$JAVA" -jar "$BT/lib/apksigner.jar" sign \
  --ks "$KEYSTORE" --ks-pass "pass:$KS_PASS" \
  --key-pass "pass:$KS_PASS" \
  --out "$OUT_APK" "$BUILD/aligned.apk"

echo "== verify: zipalign + apksigner =="
"$BT/zipalign" -c 4 "$OUT_APK" && echo "zipalign: aligned OK"
"$JAVA" -jar "$BT/lib/apksigner.jar" verify --verbose "$OUT_APK"
"$BT/aapt" dump badging "$OUT_APK" | head -5
CT="$TOOLS/sdk/cmdline-tools/latest/bin"
if [ -x "$CT/apkanalyzer" ]; then
  echo "== apkanalyzer =="
  JAVA_HOME="$TOOLS/jdk" ANDROID_HOME="$TOOLS/sdk" \
    "$CT/apkanalyzer" apk summary "$OUT_APK"
  echo "file-size: $(JAVA_HOME="$TOOLS/jdk" ANDROID_HOME="$TOOLS/sdk" \
    "$CT/apkanalyzer" apk file-size "$OUT_APK")"
  echo "download-size: $(JAVA_HOME="$TOOLS/jdk" ANDROID_HOME="$TOOLS/sdk" \
    "$CT/apkanalyzer" apk download-size "$OUT_APK")"
else
  echo "apkanalyzer: not installed, skipped"
fi
if [ -x "$CT/lint" ]; then
  echo "== lint (report only, warnings do not fail build) =="
  JAVA_HOME="$TOOLS/jdk" ANDROID_HOME="$TOOLS/sdk" \
    "$CT/lint" --sources src --resources res \
    --classpath "$ANDROID_JAR" --sdk-home "$TOOLS/sdk" \
    --text "$BUILD/lint.txt" . > "$BUILD/lint.log" 2>&1 || true
  echo "lint errors: $(grep -c 'Error:' "$BUILD/lint.txt" || true)"\
" warnings: $(grep -c 'Warning:' "$BUILD/lint.txt" || true)"\
" (full report: $BUILD/lint.txt)"
else
  echo "lint: not installed, skipped"
fi
ADB="$TOOLS/sdk/platform-tools/adb"
if [ -x "$ADB" ]; then
  echo "== adb devices =="
  "$ADB" devices || true
else
  echo "adb/logcat: platform-tools not installed, skipped (no device here)"
fi
ls -lh "$OUT_APK"
echo "OK: $OUT_APK"
