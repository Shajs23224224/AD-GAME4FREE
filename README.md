# AD GAME4FREE

**Gaming4Free Ad Assistant** is a native Android companion app designed to help users manage the normal ad experience in Gaming4Free through visual recognition and user-authorized Android accessibility features.

> The project is developed in five phases. Phase 1 establishes the Android application, architecture, state model, persistence, diagnostics, and build pipeline. It does not yet capture the screen or perform taps, close ads, or navigate automatically.

## Target platform

- Android 8.0+ (API 26+) baseline; Android 12 is the primary initial device target.
- Kotlin, Jetpack Compose, Material 3, Coroutines, and Preferences DataStore.
- No root access required.
- Local-first foundation; no account, analytics, or network dependency.

## Development phases

1. **Foundation:** project structure, app shell, engine state model, settings persistence, diagnostics, and CI.
2. **Visual recognition:** user-consented screen capture, OCR, and ad/UI classification.
3. **Assisted interaction:** explicit, safe, user-authorized accessibility interactions and post-action verification.
4. **Adaptive autonomy:** local pattern memory, confidence thresholds, bounded retries, and supervised/automatic modes.
5. **Productization:** polished dashboard, diagnostics, performance work, device testing, and signed release.

## Build

Open the repository in Android Studio with JDK 17 and allow Gradle sync. The project uses Android Gradle Plugin 8.7.3 and Gradle 8.9. If building from a terminal, use an installed Gradle 8.9 distribution:

- `gradle testDebugUnitTest`
- `gradle assembleDebug`

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Safety and privacy principles

- No simulated ad impressions, ad clicks, reward manipulation, or bypassing required ad conditions.
- Never click ad creatives or destination links.
- Screen capture and accessibility capabilities will be introduced only in their respective later phases, with clear user consent and visible controls.
- Unknown screens and low-confidence detections must fail closed and request user attention.
- Logs must not store screenshots, ad content, personal data, or full UI text.

## Phase 1 status

The initial Android foundation is committed. Automated capture and interaction are intentionally unavailable until the later phases have been implemented, reviewed, and tested.
