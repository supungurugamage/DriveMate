# DriveMate – Android car-player greeting companion

Native Android (Kotlin, Jetpack Compose, Material 3, MVVM, DataStore, TextToSpeech). **Android 8.0+ (minSdk 26).**
No ads, analytics, trackers, login or network code. Permissions: `RECEIVE_BOOT_COMPLETED`, `POST_NOTIFICATIONS` (only used on Android 13+).

## Honest status
| Level | State |
|---|---|
| Code review (manual) | Done: Kotlin, manifest, Gradle, workflows, minSdk 26 API use, signing, icon path. |
| Workflow syntax | `actionlint` + `yamllint` clean. |
| Pure-logic unit tests (greeting schedule, duplicate policy) | Compiled with a standalone Kotlin compiler and run: all passed. |
| Full Gradle / Compose compilation | **Not done by the author** (no Android SDK or Maven access in the authoring sandbox). First GitHub run is the first real build. |
| APK generation, signing | **Not yet done** until your first GitHub Actions run succeeds. |
| Installation on a head unit | **Never tested.** |

## Greetings (only three, never "Good Night")
| Greeting | Default range |
|---|---|
| Good Morning | 05:00 – 11:59 |
| Good Afternoon | 12:00 – 16:59 |
| Good Evening | 17:00 – 23:59 |
| Midnight rule | 00:00 – 04:59 → Good Morning |

Messages, ranges (HH:mm, inclusive, midnight wrap supported) and enable flags are editable. Variables: `{name} {vehicle} {time} {date}`.

## Get the APK with only a web browser
1. Create a free GitHub account → **New repository** (Private recommended).
2. Unzip `DriveMate-project.zip`. In the repository choose **Add file ▸ Upload files** and drag in **everything inside the `DriveMate` folder** (the hidden `.github` folder must be included; if it is missing, use **Add file ▸ Create new file**, type `.github/workflows/build-apk.yml` and paste the file's contents; repeat for `.github/workflows/create-keystore.yml` and `.github/scripts/verify-apk.sh`). Commit to `main`.
   If you are replacing an older upload, delete the old files first, in particular the old `app/src/main/res/mipmap-anydpi` folder (the icon now lives in `mipmap-anydpi-v26`) and `BUILD_WITHOUT_ANDROID_STUDIO.md`.
3. **Actions** tab → "Build DriveMate APK" runs automatically (5–10 min). Press **Run workflow** to re-run.
   Three jobs: **debug** (always), **release** (only with signing secrets), **publish** (creates a download page).
4. Download from **Releases** (right side of the repo) → latest "DriveMate build N" → the `.apk` files, or from the run page → **Artifacts**
   (`DriveMate-debug-apk`, `DriveMate-release-apk`; artifacts download as a ZIP – unzip it and install the `.apk` inside).
5. A red release job does **not** hide the debug APK: debug is its own job and uploads before verification.
6. If a job is red, open the failed step and send the error text to the developer/assistant.

## Permanent release signing (GitHub Secrets)
The release APK is signed with **your own permanent key**, supplied through four repository secrets. Without them the release job is skipped with a warning and
no release APK is produced (it is never signed with the debug key and never with a random key). Debug and release signing are fully separate.
Keep the same key forever: Android only installs an update if it is signed with the same certificate.

### Option A – create the keystore in GitHub (no software on your PC; use a PRIVATE repo)
1. **Actions ▸ "Create release keystore (run ONCE)" ▸ Run workflow.**
2. Open the finished run → **Artifacts** → download `DriveMate-keystore-DELETE-AFTER-USE`, unzip it.
3. **Back up `drivemate-release.jks` and `github-secrets.txt` somewhere safe and private (e.g. password manager, offline drive). If you lose them you can never update the app in place.**
4. **Settings ▸ Secrets and variables ▸ Actions ▸ New repository secret**, create four secrets with the values from `github-secrets.txt`:
   `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` (paste only the value after the `=`).
5. Delete the artifact and the workflow run (Actions ▸ run ▸ ⋯ ▸ Delete), and delete `github-secrets.txt` from your PC after backing up.
6. Run **Build DriveMate APK** again: the release job now builds `DriveMate-release.apk`.

### Option B – create it yourself (needs a JDK, any PC)
```
keytool -genkeypair -keystore drivemate-release.jks -alias drivemate -keyalg RSA -keysize 2048 -validity 10000
```
Encode for the secret: Windows PowerShell `[Convert]::ToBase64String([IO.File]::ReadAllBytes("drivemate-release.jks"))`, Linux/macOS `base64 -w0 drivemate-release.jks`. Use the same password for keystore and key.

### How it is wired (`app/build.gradle.kts`)
```kotlin
signingConfigs {
    getByName("debug") { enableV1Signing = true; enableV2Signing = true }
    if (ksPath != null) {                       // only when DRIVEMATE_KEYSTORE is supplied (CI: from secrets)
        create("release") {
            storeFile = file(ksPath)
            storePassword = providers.gradleProperty("DRIVEMATE_KEYSTORE_PASSWORD").get()
            keyAlias = providers.gradleProperty("DRIVEMATE_KEY_ALIAS").get()
            keyPassword = providers.gradleProperty("DRIVEMATE_KEY_PASSWORD").get()
            enableV1Signing = true; enableV2Signing = true
        }
    }
}
// release buildType: signingConfig = release config if present, otherwise null (unsigned) – never the debug key
```
`versionCode` comes from the GitHub run number, so every build is newer than the previous one.
Debug APKs use a fresh auto-generated debug key on each CI run, so a new debug build can't be installed over an old one (uninstall first) – use the release APK for normal use.

## Verifying signatures
CI does this automatically (see the run's **Summary** page: package id, minSdk, signature schemes). Manually, with Android build-tools:
```
apksigner verify --verbose --print-certs DriveMate-release.apk
aapt dump badging DriveMate-release.apk | findstr "package sdkVersion"      (use grep on Linux/macOS)
```
Expect: `Verified using v1 scheme (JAR signing): true`, `Verified using v2 scheme (APK Signature Scheme v2): true`, `package: name='com.drivemate'`, `sdkVersion:'26'`.
The certificate SHA-256 must be identical for every release build; compare it between builds to confirm update compatibility.

## Install on the car player
USB/SD: copy the `.apk`, open it with the unit's file manager, allow "install unknown apps".  ADB: `adb install -r DriveMate-release.apk`.
**Open DriveMate once manually** afterwards (Android doesn't deliver boot broadcasts to never-launched apps). Allow notifications; enable auto-start / disable battery optimisation if the firmware offers it.
"There was a problem parsing the package" usually means: Android older than 8.0 on the unit, an unzipped-incorrectly / truncated download (a real APK is ~10–15 MB), or an installer that rejects the signature.

## How startup works
`StartupEventManager` classifies each event: **COLD_BOOT** (`BOOT_COMPLETED`, or the first event of a boot not yet greeted – detected via `Settings.Global.BOOT_COUNT`, falling back to `elapsedRealtime` going backwards), **WAKE_FROM_SLEEP** (`SCREEN_ON`/`USER_PRESENT`, outside the cooldown, default 3 min), **NORMAL_APP_RESUME** (never greets).
Duplicate prevention is an atomic check-and-set in DataStore, surviving process death. Failed speech rolls the claim back so the next event can retry. No foreground/background service.

## Known limitations
* Wake detection needs DriveMate's process to stay alive during sleep; if the unit kills it, greet happens after the next reboot/app open.
* Auto-opening the dashboard after boot is blocked silently on most Android 10+ systems; a tap-to-open notification is posted as fallback.
* "Female voice" is best effort (Android has no gender API); pick a voice manually under Settings ▸ Voice. Sinhala needs Sinhala data in the installed TTS engine, otherwise English is used.
* No manufacturer MCU/ACC broadcasts are used (none verified for your unit).

## Tests
`gradle :app:testDebugUnitTest` (run in CI): `GreetingEngineTest`, `StartupPolicyTest`, `SpeechRetryTest`, `AudioFocusStatusTest`.
Instrumented `SettingsPersistenceTest` needs a device/emulator (`connectedDebugAndroidTest`, not run in CI). Real TTS, audio focus, reboot and sleep/wake behaviour must be tested by hand on the unit.
