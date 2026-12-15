# ShieldAI | Android prototype

## Try the Lite demo

Install ShieldAI-LinkGuard.apk on a test phone running Android 8 or newer. Tap **Try example** in airplane mode. Switch to Hindi and compare the warning. Clear the field, then share plain text from another app to ShieldAI. Use synthetic data only. Try “Never share your OTP with anyone” and “Share OTP immediately” side by side. No clear signals does not mean a message is safe.

Lite accepts text, including UPI links. It has no image reader. It saves only the language preference. The Android secure window flag restricts screenshots and screen recordings of the app. For a demo, film a test phone with a second device.

## Build

Open this directory in Android Studio with JDK 17 or 21 and Android SDK 35. Use the fullDebug variant for image sharing, screenshot import and QR images. Connect to the internet for the initial Gradle and dependency downloads. From macOS or Linux run the following in the project directory with JAVA_HOME and ANDROID_HOME set.

    ./gradlew :app:assembleFullDebug
    "$ANDROID_HOME/platform-tools/adb" install -r app/build/outputs/apk/full/debug/app-full-debug.apk

Full is source only and hasn't been compiled or tested. Test both Latin and Devanagari screenshots and QR images in airplane mode after installation. A QR payload is displayed as text and never opened. Check the extracted text manually before relying on the analysis. No live camera, URL reputation lookup, deepfake detection, or payment verification is included.

For the dependency-free Lite build on macOS with Android Studio, SDK 35 and Build Tools 35.0.0, run ./build-lite.sh. The script runs tests, builds, signs with a fresh temporary demo key and checks the signature. Uninstall a previous demo before reinstalling a differently signed build. For a stable debug key use ./gradlew :app:assembleLiteDebug.

## Evidence and limitations

The Java engine normalizes input and uses explicit patterns plus a nearest-neighbor character trigram classifier with 26 synthetic reference messages. No LLM. Tests check 19 messages in both interface languages. They are regression checks, not a measure of real-world accuracy. Negation, mixed scripts, obfuscation and OCR errors can produce incorrect results. The app examines at most 12,000 characters. Time shown covers text analysis only. Memory shown is current Java heap use, not model memory. Test on a physical phone before presenting.

## Dependencies

Gradle 8.9 wrapper (Gradle Inc., Apache 2.0, https://github.com/gradle/gradle/blob/v8.9.0/LICENSE), Android Gradle Plugin 8.7.3 and Android SDK. Full uses Google ML Kit Text Recognition for Latin and Devanagari 16.0.1 and Barcode Scanning 17.3.0 under Google's terms at https://developers.google.com/ml-kit/terms. No Google models are distributed with Lite.

## Round 1 idea draft | Open Innovation

A student gets a job offer in Hinglish asking for a processing fee. Before replying, they share the message to ShieldAI. The phone highlights the pressure to pay and explains the warning in Hindi or English. The message stays on the device.

Our prototype combines a compact text classifier with transparent rules. We plan to extend Android sharing to screenshots and QR images using bundled recognition models. A user can review extracted text, check a warning and decide whether to contact the organization independently, even in airplane mode. We will measure missed scams, false alarms on legitimate alerts, latency and memory on a held-out multilingual test set. Campus placement teams could pilot it during recruiting season.

## Automatic link checks in v0.2

Uninstall the older Lite build if installed because the temporary demo signing key changed. Keep a separate browser installed. In ShieldAI, tap **Set up automatic link checks** and choose ShieldAI as the system default browser. Reset this preference under Android Settings → Apps → Default apps → Browser app. Alternatively, share a link as text to ShieldAI without changing any defaults.

For an on-device check, tap https://example.org in a messaging app that uses the external browser. Expect a review before a browser is selected. Tap http://verify-bank.example for a suspicious-link alert and choose Go back. Never use real scam links in a demo. Verify that no browser launches on cancellation. Test in Hindi and English. No physical-device test has been performed yet.

The offline rules inspect URL structure. They cannot verify reputation, redirects or page content. Verified app links, embedded browsers, links inside other browsers and explicitly targeted apps may bypass ShieldAI. Text analysis handles up to ten distinct HTTP(S) links with explicit schemes per message. Share long or punctuation-heavy links separately. A separate browser receives the URL only after confirmation and browser selection. That browser may use the network.
