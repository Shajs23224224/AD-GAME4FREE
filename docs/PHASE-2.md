# Phase 2 — Visual recognition

## Included

- Android MediaProjection consent flow, started as a foreground service.
- Local frame processing with Google ML Kit Text Recognition.
- Conservative heuristic classification: possible full-screen ad, possible embedded ad, no ad signal, or unknown.
- Candidate close-control and skip-text hints based on OCR text and approximate screen region.
- Throttled frame analysis and in-memory bitmap disposal.
- Broadcasts only compact observation metadata to the app UI.

## Explicit limits

- This phase does not tap, click, press Back, open links, or close ads.
- OCR results are heuristic signals, not proof that a screen is an advertisement.
- A detected X/close label is only a candidate; no coordinates are exposed to an interaction layer.
- No screenshots or recognized ad copy are persisted or uploaded.
- Capture stops when Android revokes the projection or the user stops the service.

## Device validation

Build and run on a physical Android device. Tap **Iniciar observación**, accept Android's screen-capture prompt, and verify that the dashboard receives observations. Stop observation from the dashboard or Android's screen-capture controls. Test both full-screen and embedded ad layouts; record false positives before tuning thresholds.
