# Hello Kotlin

A small Android learning app. Enter a name and tap **Say Hello** to see a greeting.
The app has no account, network permission, database, or paid service.

## Build and test

Use JDK 21.0.13.1+2 and the checked-in Gradle 9.9.4 wrapper. Install Android
SDK Platform 37.0 and Build Tools 36.0.0 through Android Studio's SDK Manager.
Set `ANDROID_HOME` to that SDK. Keep `local.properties`, generated APKs and debug
signing keys out of Git. A normal debug build generates a disposable debug key;
it does not need a release key or store account.

1. Run `./gradlew --no-daemon resolveSecurityDependencies` to fetch the locked dependencies.
2. Run `./gradlew --offline --no-daemon :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`.
3. On a disposable emulator, run `./gradlew --offline --no-daemon :app:connectedDebugAndroidTest`.

The pull-request workflow builds and tests on a disposable hosted runner.
Actual compilation, tests and the dependency scan run with container networking
disabled. Emulator tests use synthetic names. No provider account, private data,
release signing key, physical device, store upload or app deployment is used.

## Compatibility and recovery

The maintained AndroidX libraries require Android 6.0 (API 23) or later. This
changes the old API 19 minimum. It is a source update, not an installed-device
upgrade or store release. The application ID and greeting flow stay the same.
Anko's only used helper is replaced with Android's own `Intent` API. Generated
view binding replaces the removed Kotlin synthetic-view plugin. Unused Anko,
SQLite, coroutine and constraint-layout dependencies are removed.

A missing greeting extra now produces an empty greeting instead of a crash.
To restore a clean build, make a fresh checkout, select the pinned JDK, install
the SDK packages above, and use the wrapper commands. Restore no private state.
Dependency updates must regenerate and review `app/gradle.lockfile` on a disposable
runner, then pass the locked offline build and advisory scan. Do not run with
`--write-locks` during routine validation. CI uses strict dependency locking and
never regenerates the committed lock. Lint-tool minimum-version constraints
patch Guava, Commons Lang, HttpClient and the aligned Bouncy Castle modules;
the actual Android lint task validates their compatibility.

## Maintenance sources

- [Android Gradle plugin 9.5 requirements](https://developer.android.com/build/releases/agp-9-5-0-release-notes)
- [Built-in Kotlin migration](https://developer.android.com/build/migrate-to-built-in-kotlin)
- [Maintained AppCompat releases and minimum SDK](https://developer.android.com/jetpack/androidx/releases/appcompat)
- [Android instrumented-test setup](https://developer.android.com/training/testing/espresso/setup)

The original history remains available. Build and test results do not establish
physical-device coverage, accessibility coverage or a published app release.

Hosted screenshot review found that Android 17's automatic system-bar handling
replaced the XML spacing. The app now uses AndroidX's inset listener while
preserving the original padding. Instrumented checks require the input and
greeting text to keep their screen-edge margin on both tested API levels.

Screenshots use the locked Espresso view-capture action to capture the current
application root through AndroidX Test. Direct device capture produced an
intermittent black artifact, and the full-device redraw helper timed out.
Those results remain in CI history. No privacy protection is disabled.

Hosted Android 17 capture hit a graphics-driver assertion (`hasReadColorBufferDma`) in the emulator system process. The test harness uses the current supported software rendering mode instead of deprecated `swiftshader_indirect`. See [Android graphics configuration](https://developer.android.com/studio/run/emulator-acceleration). This changes only the disposable emulator, not application privacy or window protections.

Hosted validation pins Android command-line tools 22.0 and checks the generated AVD target against the requested API. Older tools can write `target=android-0` for minor-versioned images and cause the emulator graphics assertion. The supported software renderer alone did not repair that failure. See the [SDK tooling issue and resolution](https://github.com/ReactiveCircus/android-emulator-runner/issues/482). No app window or privacy protection is changed.

A hosted input log showed Espresso oversleeping and turning the tap into a long press under the two-CPU limit. The emulator now has a four-CPU quota (with two virtual device cores), and the main-screen capture follows the verified return journey. The test still taps the real button once and requires the greeting activity and text. Synthetic AVD storage is bounded at 2 GiB.
