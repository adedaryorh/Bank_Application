# BankClone

BankClone is a Kotlin Android demo that uses Firebase Authentication for email and password sign-in and Room for on-device accounts and transfers.

Each signed-in user gets demo checking and savings accounts on the device. Transfers move simulated NGN balances between those accounts, and completed transfers appear in history. The demo has no connection to real bank accounts or payment networks.

## Build and run

1. Install Android Studio, JDK 17, Android SDK Platform 35, and Android SDK Build Tools 34.0.0.
2. Set `ANDROID_HOME` to your SDK directory or let Android Studio write `local.properties`.
3. Configure a Firebase Android app with the package name `com.example.fintechapp`. Enable the Email/Password sign-in provider under Firebase Authentication and put that project's `google-services.json` in `app/`.
4. Run on a device or emulator with Android 8.0 (API 26) or later.

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. To run the instrumented tests with a connected device or emulator, use `./gradlew connectedDebugAndroidTest`.

To include the sign-up and transfer journey in the instrumented run, start the Firebase Auth emulator on port 9099 with a demo project. Use an Android emulator and run:

```sh
./gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.firebaseAuthEmulator=true
```
