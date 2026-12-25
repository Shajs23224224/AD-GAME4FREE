# AD GAME4FREE

**Gaming4Free Ad Assistant** is a native Android companion app designed to help users manage the normal ad experience in Gaming4Free through visual recognition and user-authorized Android accessibility features.

> The project is developed in five phases. Phase 1 establishes the Android application, architecture, state model, persistence, diagnostics, and build pipeline. It does not yet capture the screen or perform taps, close ads, or navigate automatically.

## Target platform

- Android 8.0+ (API 26+) baseline; tested development target Android 12 (API 31).
- Kotlin, Jetpack Compose, Material 3, Coroutines, and Preferences DataStore.
- No root access required.
- Local-first design; no account, analytics, or network dependency in the foundation.

## Development phases

1. **Foundation:** project structure, app shell, engine state model, settings persistence, diagnostics, and CI.
2. **Visual recognition:** user-consented screen capture, OCR, and ad/UI classification.
3. **Assisted interaction:** explicit, safe, user-authorized accessibility interactions and post-action verification.
4. **Adaptive autonomy:** local pattern memory, confidence thresholds, bounded retries, and supervised/automatic modes.
5. **Productization:** polished dashboard, diagnostics, performance work, device testing, and signed release.

## Build

Open the repository in Android Studio (recent stable version) and allow Gradle sync. Build with:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

## Safety and privacy principles

- No simulated ad impressions, ad clicks, reward manipulation, or bypassing required ad conditions.
- Never click ad creatives or destination links.
- Screen capture and accessibility capabilities will be introduced only in their respective later phases, with clear user consent and visible controls.
- Unknown screens and low-confidence detections must fail closed and request user attention.
- Logs must not store screenshots, ad content, personal data, or full UI text.

## Phase 1 status

The initial foundation is being established. Automation is intentionally unavailable until the later phases have been implemented, reviewed, and tested.
