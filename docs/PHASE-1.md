# Phase 1 — Foundation

## Delivered scope
- Kotlin and Jetpack Compose Android application.
- MVVM presentation boundary.
- Assistant status and operation-mode models.
- Engine interface and safe foundation implementation.
- Preferences DataStore repository.
- Dashboard with explicit capability status.
- Unit tests for initial, pause, and reset states.
- GitHub Actions workflow for unit tests and debug assembly.

## Intentionally excluded
- MediaProjection and screen capture.
- OCR, image classification, and ad detection.
- AccessibilityService and gesture execution.
- Back navigation automation.
- Ad timers, close-button logic, and adaptive learning.

These capabilities require separate permission, UX, safety, and device testing in their designated phases.

## Architecture decisions
- Keep core, data, and presentation packages separated.
- Expose engine state as read-only StateFlow.
- Persist only user preferences in Phase 1.
- Default to supervised mode.
- Unknown or unavailable capabilities must never be represented as successful automation.

## Acceptance criteria
1. Gradle sync succeeds with JDK 17.
2. Unit tests pass.
3. Debug APK assembles.
4. App launches without requesting capture or accessibility permissions.
5. Dashboard clearly communicates that automation is not implemented.
6. Engine starts in IDLE, supports PAUSED, and resets deterministically.
