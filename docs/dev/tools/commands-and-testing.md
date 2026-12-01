# Commands & Testing

```bash
./gradlew :app:assembleDebug        # Debug APK (installs as org.phalanx.android.debug)
./gradlew :app:assembleFastDebug    # Release-speed build on the debug identity, for judging animations
./gradlew :app:testDebugUnitTest    # JVM unit tests
./gradlew :app:koverVerifyDebug     # Coverage floor (a ratchet: only ever raised)
./gradlew :app:lintDebug            # Android Lint
./gradlew :app:detekt               # Static analysis
```

The native code comes from submodules. After cloning, fetch them, then the few nested ones Bergamot needs (its others, such as CUDA and FBGEMM, are never built):

```bash
git submodule update --init
.github/scripts/init-bergamot.sh
```

ktlint runs as a standalone binary in CI; run it locally with `ktlint "app/src/**/*.kt"`.

The Android SDK lives on the Windows side, so build from Android Studio or a Windows shell. The WSL Gradle cannot run the Windows build tools.

## Startup profile

Phalanx is never installed by Play, which is what normally applies an app's ART profile. `profileinstaller` does it at first launch instead, from the profiles shipped in the APK: Compose's and the other libraries' today, and the app's own once `app/src/main/baseline-prof.txt` is recorded. Those methods are then compiled ahead of time instead of interpreted, which is most of a cold start's jank.

`:baselineprofile` is a self-instrumenting macrobenchmark module. It needs a device or emulator on API 28+, signed in, so the start reaches the chat list. Record against the `nonMinified` build, never `fastDebug` or `release`: a minified build records R8's renamed classes (`La0;`), which match nothing.

```bash
# Record (an emulator is fine; allow ~5 minutes):
./gradlew :baselineprofile:connectedNonMinifiedAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=org.phalanx.android.baselineprofile.BaselineProfileGenerator \
  -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.suppressErrors=EMULATOR
# Then copy baselineprofile/build/outputs/connected_android_test_additional_output/nonMinified/connected/<device>/BaselineProfileGenerator_generate-startup-prof.txt
# to app/src/main/baseline-prof.txt

# Timing (physical phone only; an emulator's numbers are meaningless):
./gradlew :baselineprofile:connectedFastDebugAndroidTest
```

The Baseline Profile Gradle plugin is not used, as in Wanda: its generated variants fail under this project's KSP setup (`android.builtInKotlin=false`). CI only compiles the module.

## Test layers

- Domain and ViewModel tests with fakes of the `core/matrix` interfaces (no Rust SDK needed).
- Compose UI tests for each screen in light, dark and reduced-motion.
- End-to-end checks against a test homeserver by hand: E2EE with another client, verification, UnifiedPush delivery after the app is killed.
