#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_SDK_ROOT:?Set ANDROID_SDK_ROOT to an Android SDK with platform 35 and build-tools 35.0.0}"
: "${JAVA_HOME:?Set JAVA_HOME to a JDK 17 or newer}"
BT="$ANDROID_SDK_ROOT/build-tools/35.0.0"
PLATFORM="$ANDROID_SDK_ROOT/platforms/android-35/android.jar"
mkdir -p build/classes build/dex build/test-classes
"$JAVA_HOME/bin/javac" -encoding UTF-8 --release 8 -d build/test-classes src/com/berkay/sokakbasket/Engine.java src/com/berkay/sokakbasket/Catalog.java src/com/berkay/sokakbasket/Wallet.java tests/com/berkay/sokakbasket/EngineTest.java tests/com/berkay/sokakbasket/CatalogTest.java
"$JAVA_HOME/bin/java" -cp build/test-classes com.berkay.sokakbasket.EngineTest
"$JAVA_HOME/bin/java" -cp build/test-classes com.berkay.sokakbasket.CatalogTest
bash tests/run-lifecycle.sh
bash tests/run-audio.sh
"$JAVA_HOME/bin/javac" -encoding UTF-8 -source 8 -target 8 -Xlint:-options -classpath "$PLATFORM" -d build/classes src/com/berkay/sokakbasket/*.java
"$BT/d8" --lib "$PLATFORM" --min-api 26 --output build/dex build/classes/com/berkay/sokakbasket/*.class
"$BT/aapt" package -f -M AndroidManifest.xml -S res -A assets -I "$PLATFORM" -F build/unsigned.apk
cp build/unsigned.apk build/unaligned.apk
(cd build/dex && zip -q -j ../unaligned.apk classes.dex)
"$BT/zipalign" -f -p 4 build/unaligned.apk build/aligned.apk
# Retain the preview-only key so later builds can update this APK without losing saves.
mkdir -p signing
if [[ ! -f signing/preview.jks ]]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore signing/preview.jks -storepass android -keypass android -alias preview -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Sokak Basket Preview" -noprompt
fi
"$BT/apksigner" sign --ks signing/preview.jks --ks-key-alias preview --ks-pass pass:android --key-pass pass:android --out build/dunk2d-0.4.0.apk build/aligned.apk
"$BT/apksigner" verify --verbose build/dunk2d-0.4.0.apk
"$BT/aapt" dump badging build/dunk2d-0.4.0.apk | head -8
