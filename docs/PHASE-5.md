# Phase 5 — Productization

## Dashboard
- Dark Material 3 dashboard with a compact system status header.
- Target package entry with format validation; the user must still verify the exact package belongs to Gaming4Free.
- Explicit controls to request MediaProjection consent, stop capture, open Android accessibility settings, and enable/disable assisted close.

## Diagnostics and history
- Local counters: analyzed observations, possible-ad signals, close attempts, verified closes, and unverified closes.
- Short rolling event history (eight entries).
- Accessibility-service enablement is checked through Android's enabled accessibility services setting.
- Counters are diagnostic signals, not ad impressions, rewards, or proof that an advertising condition was met.

## Privacy
- Diagnostics are stored in private SharedPreferences on the device.
- History contains only generic event labels and confidence percentages; no OCR text, screenshots, ad content, URLs, coordinates, or personal UI text.
- No analytics or remote upload is introduced.

## CI distribution
- Successful CI builds upload `app-debug.apk` as the `ad-game4free-debug-apk` artifact for 14 days.
- The artifact is a debug build, not a production-signed release.
- Install and validate on physical Android devices before release.

## Remaining release checks
- Confirm Gaming4Free's exact Android package name.
- Validate MediaProjection lifecycle and accessibility-tree behavior on the target app.
- Exercise safe-close with no candidate, one candidate, multiple candidates, app switch, and failed verification.
- Review Android 12 and newer notification/foreground-service behavior and battery use.
- Generate and protect a release signing key before any production distribution.
