#!/bin/bash
# Build InstantEcho（同傳翻譯）APK without Gradle: CMake(NDK)+aapt2+javac+d8+zipalign+apksigner.
# Requires: JDK 17, Android SDK platform 34 + build-tools 34.0.0 + NDK r26 + CMake 3.22.1,
# and official ggml-org/llama.cpp source (default ~/workspace/llama.cpp, override LLAMA_DIR).
set -e
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-$HOME/workspace/jdk}"
export PATH="$JAVA_HOME/bin:$PATH"
[ -d "$JAVA_HOME" ] || unset JAVA_HOME  # fall back to system java if set path missing
SDK="${ANDROID_SDK:-$HOME/workspace/android-sdk}"
NDK="$SDK/ndk/26.3.11579264"
BT="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
OUT="${OUT:-$(pwd)/out}"  # override with OUT=/path/to/output
mkdir -p build/classes build/apk/lib/arm64-v8a "$OUT"

# 1) Native llama.cpp bridge (arm64-v8a)
"$SDK/cmake/3.22.1/bin/cmake" -S cpp -B build-native -G Ninja \
  -DCMAKE_MAKE_PROGRAM="$SDK/cmake/3.22.1/bin/ninja" \
  -DCMAKE_TOOLCHAIN_FILE="$NDK/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-26 \
  -DCMAKE_BUILD_TYPE=Release ${LLAMA_DIR:+-DLLAMA_DIR=$LLAMA_DIR}
"$SDK/cmake/3.22.1/bin/cmake" --build build-native -j4
cp build-native/libtongchuan_llama.so build/apk/lib/arm64-v8a/
"$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-strip" build/apk/lib/arm64-v8a/libtongchuan_llama.so

# 2) Java -> dex
find java -name "*.java" > build/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -cp "$ANDROID_JAR" -d build/classes @build/sources.txt
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output build/apk \
  $(find build/classes -name "*.class")

# 3) Package + sign
#    Release signing: set KEYSTORE (+ KEYSTORE_PASS / KEY_ALIAS / KEY_PASS),
#    or drop release-keystore.jks into build/ (both gitignored). Falls back to debug key.
mkdir -p build/assets
cp LICENSE.md build/assets/LICENSE.md
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -o build/unsigned.apk -I "$ANDROID_JAR" -A build/assets \
  --manifest AndroidManifest.xml --min-sdk-version 26 --target-sdk-version 34 build/res.zip
cd build/apk && zip -q -r ../unsigned.apk classes.dex lib && cd ../..
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
KS="${KEYSTORE:-}"
[ -z "$KS" ] && [ -f build/release-keystore.jks ] && KS=build/release-keystore.jks
if [ -n "$KS" ]; then
  "$BT/apksigner" sign --ks "$KS" --ks-pass "pass:${KEYSTORE_PASS:-android}" \
    --key-pass "pass:${KEY_PASS:-${KEYSTORE_PASS:-android}}" \
    --ks-key-alias "${KEY_ALIAS:-androiddebugkey}" \
    --out "$OUT/InstantEcho.apk" build/aligned.apk
else
  if [ ! -f build/debug.keystore ]; then
    keytool -genkeypair -keystore build/debug.keystore -storepass android -keypass android \
      -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
      -dname "CN=Android Debug,O=QingFeng,C=TW"
  fi
  "$BT/apksigner" sign --ks build/debug.keystore --ks-pass pass:android \
    --out "$OUT/InstantEcho.apk" build/aligned.apk
fi
"$BT/apksigner" verify --verbose "$OUT/InstantEcho.apk" | head -5
ls -lh "$OUT/InstantEcho.apk"
