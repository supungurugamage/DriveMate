# DriveMate – Android car-player greeting companion

Native Android (Kotlin, Jetpack Compose, Material 3, MVVM, DataStore, TextToSpeech). Android 13+ (minSdk 33).
No ads, analytics, trackers, login or network code. Permissions: `RECEIVE_BOOT_COMPLETED`, `POST_NOTIFICATIONS` only.

## Status – read this first
* The source was written and reviewed but **has not been compiled into an APK** and **has not been run on a head unit**.
  The authoring sandbox had no Android SDK / Gradle / Maven access, so no `.apk` is included. Build it with the steps below.
* Pure logic (greeting schedule + duplicate-prevention policy) was compiled and its unit tests executed outside Android
  (see "Tests"). Compose UI, DataStore, TTS, audio focus and receivers are unverified until you build and run them.
* Expect to fix a few small compile errors on first build; nothing was type-checked against the Android SDK.

## Greetings (only three, never "Good Night")
| Greeting | Default range |
|---|---|
| Good Morning | 05:00 – 11:59 |
| Good Afternoon | 12:00 – 16:59 |
| Good Evening | 17:00 – 23:59 |
| *Midnight rule* | 00:00 – 04:59 → Good Morning (any minute not covered by a range uses Morning) |

Messages, ranges (HH:mm, inclusive, wrap-around supported) and enabled flags are editable; variables `{name} {vehicle} {time} {date}`.

## Build
1. Install Android Studio (Koala+ / JDK 17) with Android SDK 34.
2. File ▸ Open ▸ this folder; let Gradle sync (the wrapper jar is not included – Studio or `gradle wrapper --gradle-version 8.7` creates it).
3. Debug APK: `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`
4. Release APK: `./gradlew assembleRelease` (signed with the debug key unless you pass your own:
   `-PDRIVEMATE_KEYSTORE=/path/my.jks -PDRIVEMATE_KEYSTORE_PASSWORD=… -PDRIVEMATE_KEY_ALIAS=… -PDRIVEMATE_KEY_PASSWORD=…`)
   → `app/build/outputs/apk/release/app-release.apk`

## Install on the car player
* USB/SD: copy the APK, open with the unit's file manager, allow "install unknown apps".
* ADB (unit with ADB over network/USB): `adb install -r app-debug.apk`
* **Open DriveMate once manually** after install – Android keeps apps in a "stopped" state until first launch and will not deliver `BOOT_COMPLETED` to them.
* Allow notifications when asked; disable battery optimisation / enable auto-start if the unit's firmware has such options.

## How startup works
`StartupEventManager` is the single entry point and classifies each event:
* **COLD_BOOT** – `BOOT_COMPLETED`, or any first event in a boot that has not been greeted yet (detected with `Settings.Global.BOOT_COUNT`, falling back to `elapsedRealtime` going backwards – both independent of the head unit's often-wrong clock).
* **WAKE_FROM_SLEEP** – `SCREEN_ON` / `USER_PRESENT` in an already-greeted boot, outside the cooldown (default 3 min).
* **NORMAL_APP_RESUME** – `Activity.onResume`; never greets.

Duplicate prevention is a check-and-set inside one DataStore transaction, so it survives process death and double broadcasts (e.g. SCREEN_ON + USER_PRESENT). If speech fails after all retries the claim is rolled back so the next event can retry.
There is no foreground/background service. `SCREEN_ON`/`USER_PRESENT` can't be declared in a manifest, so a receiver is registered in `Application.onCreate` and only works while DriveMate's process is alive.

## Known limitations (honest list)
* **Wake detection needs the process alive.** If the head unit kills background apps during sleep, nothing can deliver `SCREEN_ON`; the greeting then happens the next time the app is opened or after a real reboot. Manufacturer MCU/ACC broadcasts are not used because none are verified for your unit; if you discover yours (e.g. via `adb shell dumpsys activity broadcasts`), add it to `DriveMateApp`'s `IntentFilter`.
* **Boot-time speech runs after the receiver returns.** Android may kill a background process quickly on very constrained units; check Diagnostics ▸ log after a reboot.
* **Auto-opening the dashboard** from a boot receiver is blocked silently on most Android 10+ builds. DriveMate attempts it and always posts a tap-to-open notification (if notification permission was granted). It does not bypass Android force-stop or manufacturer restrictions.
* **Female voice** is best-effort: Android exposes no gender API. DriveMate picks offline voices whose name says "female" first; otherwise choose a voice manually in Settings ▸ Voice. Sinhala works only if the installed TTS engine has Sinhala data; otherwise it falls back to English and logs that.
* Audio focus: transient "may duck" request; if denied/delayed the greeting is still spoken.

## Tests
* JVM unit tests (`./gradlew test`): `GreetingEngineTest` (05:00, 11:59, 12:00, 16:59, 17:00, 23:59, 00:00, 04:59 boundaries, wrap-around, variables, custom text, no-night check), `StartupPolicyTest` (first install, reboot, duplicates, wake, resume, 30-day inactivity, switches), `SpeechRetryTest` (TTS failure / late init), `AudioFocusStatusTest`.
* Instrumented (`./gradlew connectedDebugAndroidTest`, needs a device/emulator): `SettingsPersistenceTest` (defaults, persistence across repository instances, persistent atomic duplicate claim).
* Not automated: real TTS output, real audio focus behaviour, real reboot / sleep-wake on a head unit. Test those manually: reboot the unit, then check Diagnostics.

## Troubleshooting
| Symptom | Check |
|---|---|
| No greeting after reboot | Open the app once manually after install; Diagnostics ▸ "Last boot event" empty ⇒ the unit does not deliver `BOOT_COMPLETED` (enable auto-start for DriveMate in firmware). |
| Boot event logged but silent | Diagnostics ▸ TTS status. Install/choose a TTS engine (Settings ▸ Voice ▸ Open text-to-speech settings). Raise car media/navigation volume. |
| Sinhala sounds English | No Sinhala voice data in the installed engine → Voice ▸ Install / check voice data. |
| Greets twice | Increase wake cooldown in Automation; send the exported log. |
| No greeting after wake | Process was probably killed in sleep (see limitations); log shows no SCREEN_ON entry. |
| Dashboard doesn't open by itself | Expected on many units; tap the "DriveMate is ready" notification. |
