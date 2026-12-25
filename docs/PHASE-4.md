# Phase 4 — Adaptive intelligence

- Learns from coarse signatures: visual class, close-candidate bucket (none/one/many), and skip-text presence.
- Records only verified close outcomes and adjusts confidence by at most ±0.08 after at least three labeled samples, using smoothing.
- Feedback is stored in private on-device preferences. No screenshots, OCR strings, ad creatives, URLs, coordinates, accessibility trees, or network uploads are stored.
- Learned confidence is advisory only: it cannot create a close candidate or bypass the explicit target-package allowlist, ad evidence, and unique visible/enabled/clickable close-control checks.
- Ambiguous, failed, or unverifiable actions never trigger retries. Counts are capped. Clear app data to reset the learned model.
- This is intentionally a small local feedback model, not a remote or general-purpose machine-learning model. Physical validation is required on the target app and Android 12.
