#!/bin/bash
set -eu
cd "$(dirname "$0")"
if [ -d "/Applications/Android Studio.app/Contents/jbr/Contents/Home" ]; then export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"; fi
export PATH="$JAVA_HOME/bin:$PATH"
SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
export PATH="$SDK/build-tools/35.0.0:$PATH"
JAR="$SDK/platforms/android-35/android.jar"
D=$(mktemp -d)
trap 'rm -rf "$D"' EXIT
mkdir -p "$D/classes" "$D/dex"
sed -e 's/<manifest /<manifest package="in.shieldai.app.lite" /' -e '/uses-permission/d' app/src/main/AndroidManifest.xml > "$D/AndroidManifest.xml"
aapt2 compile --dir app/src/main/res -o "$D/res.zip"
aapt2 link -I "$JAR" --manifest "$D/AndroidManifest.xml" --min-sdk-version 26 --target-sdk-version 35 --version-code 2 --version-name 0.2 --java "$D" --custom-package in.shieldai.app -o "$D/base.apk" "$D/res.zip"
javac --release 17 -encoding UTF-8 -cp "$JAR" -d "$D/classes" "$D/in/shieldai/app/R.java" app/src/{main,lite}/java/in/shieldai/app/*.java
javac -cp "$D/classes" -d "$D" tests/*.java
java -cp "$D/classes:$D" Checks
java -cp "$D/classes:$D" in.shieldai.app.LinkTests
jar cf "$D/classes.jar" -C "$D/classes" .
d8 --lib "$JAR" --min-api 26 --output "$D/dex" "$D/classes.jar"
(cd "$D/dex" && zip -q ../base.apk classes.dex)
zipalign -f 4 "$D/base.apk" "$D/aligned.apk"
keytool -genkeypair -keystore "$D/debug.jks" -storepass android -keypass android -alias debug -keyalg RSA -validity 3650 -dname "CN=ShieldAI Demo"
apksigner sign --ks "$D/debug.jks" --ks-pass pass:android --out ShieldAI-LinkGuard.apk "$D/aligned.apk"
apksigner verify --verbose ShieldAI-LinkGuard.apk
aapt2 dump badging ShieldAI-LinkGuard.apk | head -14
