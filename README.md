# CyberGuard AI – Link Shield

**iQOO Builders Cup India Edition · Open Innovation · Android prototype**

[Watch the 77-second pitch and WhatsApp demo](https://docs.google.com/videos/d/1Fytk4oQJlXDIaRxlyXOwt7C140Q5rNLRWjwu0LFF34U/play?usp=sharing)

Would you trust a link because its first word is “Amazon”? CyberGuard helps people inspect a link before opening it. It shows which part of the address triggered a warning and gives the user a chance to go back.

## What the demo shows

The phone recording starts about 20 seconds into the pitch. Both links come from WhatsApp.

| Address | Recorded risk score | What to notice |
| --- | --- | --- |
| `iqoobuilderscup.reskilll.com` | 0/100 | The completed checks found no obvious warning signs. Some network lookups were unavailable, so confidence was low. |
| `amazon.blogspot.com` | 45/100 | The word `amazon` is a subdomain of `blogspot.com`. Its presence does not establish that Amazon operates the page. |

The score summarizes warning signs. It is neither a probability of fraud nor a guarantee of safety. A brand mismatch is a reason to verify the sender independently.

## Why the phone matters

1. **Catch the tap.** When selected as the default browser, the app receives ordinary Android web links before handing them to another browser. Users can also share or paste a link.
2. **Explain the warning.** Local checks examine the hostname, brand names, unusual address formats and other clues, even offline. The newer demo can supplement these checks with network lookups.
3. **Leave the decision with the user.** The user can back out or deliberately continue. Embedded browsers, verified app links and links sent directly to another app may bypass the gate.

## Which version can I build?

This branch contains **ShieldAI v0.2**, the original offline Android prototype. The installed app still uses the ShieldAI name. The video shows a later CyberGuard build with a numerical gauge and optional network checks. Building this branch reproduces the offline link gate and message analysis. The later APK inspection and reputation features are outside this checkout.

## Run the offline prototype

Use Android Studio with JDK 17 or 21, Android SDK 35 and an Android 8+ test phone with USB debugging enabled. Keep a separate browser installed. The first Gradle sync needs internet access.

```sh
chmod +x gradlew
./gradlew :app:assembleLiteDebug
"$ANDROID_HOME/platform-tools/adb" install -r app/build/outputs/apk/lite/debug/app-lite-debug.apk
```

### Try a harmless link check

1. Open ShieldAI. Tap **Set up automatic link checks** and choose ShieldAI as the default browser, or share a link as plain text without changing defaults.
2. Try `https://example.org` from an app that uses the external browser. Confirm that a review appears before browser selection.
3. Try `http://verify-bank.example` and choose **Go back**. Verify that no browser launches. Use reserved test addresses instead of real scam links.
4. Restore your browser through **Android Settings → Apps → Default apps → Browser app**.

### Compare two messages offline

Use **Try example** in airplane mode. Compare “Never share your OTP with anyone” and “Share OTP immediately” in English and Hindi. Lite accepts plain text, including UPI links, and saves only the language preference. It does not verify payments. Android's secure window flag restricts screen recording in this build.

### Optional image support

Open this directory in Android Studio with JDK 17 or 21 and Android SDK 35. Use the fullDebug variant for image sharing, screenshot import and QR images. Connect to the internet for the initial Gradle and dependency downloads. From macOS or Linux run the following in the project directory with JAVA_HOME and ANDROID_HOME set.

    ./gradlew :app:assembleFullDebug
    "$ANDROID_HOME/platform-tools/adb" install -r app/build/outputs/apk/full/debug/app-full-debug.apk

Full is source only and hasn't been compiled or tested. Test both Latin and Devanagari screenshots and QR images in airplane mode after installation. A QR payload is displayed as text and never opened. Check the extracted text manually before relying on the analysis. No live camera, URL reputation lookup, deepfake detection, or payment verification is included.

For the dependency-free Lite build on macOS with Android Studio, SDK 35 and Build Tools 35.0.0, run ./build-lite.sh. The script runs tests, builds, signs with a fresh temporary demo key and checks the signature. Uninstall a previous demo before reinstalling a differently signed build. For a stable debug key use ./gradlew :app:assembleLiteDebug.

## Evidence and limitations

The Java engine normalizes input and uses explicit patterns plus a nearest-neighbor character trigram classifier with 26 synthetic reference messages. No LLM. Tests check 19 messages in both interface languages. They are regression checks, not a measure of real-world accuracy. Negation, mixed scripts, obfuscation and OCR errors can produce incorrect results. The app examines at most 12,000 characters. Time shown covers text analysis only. Memory shown is current Java heap use, not model memory. Test on a physical phone before presenting.

## Dependencies

Gradle 8.9 wrapper (Gradle Inc., Apache 2.0, https://github.com/gradle/gradle/blob/v8.9.0/LICENSE), Android Gradle Plugin 8.7.3 and Android SDK. Full uses Google ML Kit Text Recognition for Latin and Devanagari 16.0.1 and Barcode Scanning 17.3.0 under Google's terms at https://developers.google.com/ml-kit/terms. No Google models are distributed with Lite.

## Privacy and scope

The offline build has no internet permission. It cannot inspect redirects, page content or live reputation. It checks up to ten distinct HTTP(S) links with explicit schemes per message. Share long links separately. After confirmation, the selected external browser receives the URL and may access the network.
