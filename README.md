# AD GAME4FREE

**Gaming4Free Ad Assistant** is a native Android companion app designed to help users manage the normal ad experience in Gaming4Free through visual recognition and user-authorized Android accessibility features.

> The project is developed in five phases. Phase 1 established the Android foundation. Phase 2 adds user-consented screen capture and on-device OCR/classification. It does not tap, close ads, open links, or navigate automatically.

## Target platform

- Android 8.0+ (API 26+) baseline; Android 12 is the primary initial device target.
- Kotlin, Jetpack Compose, Material 3, Coroutines, and Preferences DataStore.
- No root access required.
- Local-first foundation; no account, analytics, or network dependency.

## Development phases

1. **Foundation:** project structure, app shell, engine state model, settings persistence, diagnostics, and CI.
2. **Visual recognition:** user-consented screen capture, OCR, and ad/UI classification.
3. **Assisted interaction:** user-authorized AccessibilityService, strict target-package allowlist, unique explicit close control, cooldown, and post-action verification.
4. **Adaptive autonomy:** local pattern memory, confidence thresholds, bounded retries, and supervised/automatic modes.
5. **Productization:** dashboard, local diagnostics, event history, CI APK artifact, performance work, device testing, and signed release.

## Build

Open the repository in Android Studio with JDK 17 and allow Gradle sync. The project uses Android Gradle Plugin 8.7.3 and Gradle 8.9. If building from a terminal, use an installed Gradle 8.9 distribution:

- `gradle testDebugUnitTest`
- `gradle assembleDebug`

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Safety and privacy principles

- No simulated ad impressions, ad clicks, reward manipulation, or bypassing required ad conditions.
- Never click ad creatives or destination links.
- Screen capture requires Android's explicit MediaProjection consent and runs as a visible foreground service.
- OCR and classification run locally; frames and recognized ad text are not persisted or uploaded.
- The visual classifier reports possible signals only; uncertain screens remain unknown.
- Unknown screens and low-confidence detections must fail closed and request user attention.
- Accessibility actions require an explicitly configured target package and a unique, visible, clickable close control. Android global Back remains manual when its effect cannot be proven safe.
- Logs must not store screenshots, ad content, personal data, or full UI text.

## Phase status

- **Phase 1:** Android foundation, persistence, diagnostics baseline, and CI committed.
- **Phase 2:** MediaProjection capture, local ML Kit OCR, heuristic screen classification, and observation dashboard committed. Physical-device validation is still required.
- **Phase 3:** Conservative assisted close via AccessibilityService is implemented. It does not use global Back, gestures, creative clicks, or automatic retries. Physical-device validation is required.

## Phase 4 — adaptive intelligence

Adds bounded on-device learning from coarse visual signatures and verified close outcomes. Learning cannot authorize clicks or bypass Phase 3 safety checks. No screenshots, OCR text, ad content, coordinates, or network uploads are stored. See [docs/PHASE-4.md](docs/PHASE-4.md).

## Phase 5 — productization baseline

The dashboard now includes package-format validation, capture controls, accessibility status, local counters, a short privacy-safe event history, and a diagnostics section. CI publishes the debug APK as a 14-day artifact after successful tests and assembly. This is not a signed production release. See [docs/PHASE-5.md](docs/PHASE-5.md).



## App identity

The launcher icon uses an Android adaptive-icon resource with a dark violet base, cyan robot/shield mark, and red ad-block symbol. Android applies the device launcher mask automatically.