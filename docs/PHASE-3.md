# Phase 3 — Safe assisted interaction

## Included

- Android AccessibilityService registered with an explicit user-facing Settings activation step.
- User-configured target package allowlist; no action is taken when it is blank or does not match the foreground package.
- A safe-close toggle stored locally.
- Ad evidence must be present in the accessibility tree or in a fresh Phase 2 visual classification with confidence >= 0.65.
- The service searches only visible, enabled, directly clickable controls with explicit close labels (Close, Cerrar, Dismiss) or an X glyph in the upper-right region.
- Exactly one qualifying close control must exist. Zero or multiple candidates cause a wait/no-op.
- A five-second action cooldown, one click per event sequence, and post-action verification after 1.4 seconds.
- Verification checks that the target app remains foreground and that the ad evidence is no longer present.
- Status feedback is shown in the dashboard.

## Safety boundaries

- No gestures, coordinate taps, creative clicks, destination links, reward manipulation, or forced ad skipping.
- The service does not invoke Android global Back. Back can exit the app or change game state when the screen is ambiguous, so it remains manual until a reliable, app-specific safe condition can be verified.
- If the ad has no accessible close label, if the close control is not clickable, if more than one candidate exists, or if evidence is stale/low-confidence, the service waits.
- A failed or uncertain verification never triggers an automatic retry.
- Accessibility content is inspected in memory; it is not persisted or uploaded.

## Setup and device test

1. Install the debug build and open AD GAME4FREE.
2. Enter the exact Android package name of Gaming4Free in **Aplicación objetivo**.
3. Open **Configurar servicio de accesibilidad** and enable **AD GAME4FREE — cierre asistido**.
4. Return to the app and enable **Cierre asistido seguro**.
5. Start screen observation and grant Android's MediaProjection permission.
6. Open Gaming4Free and test with an ordinary ad. Confirm the app waits when no close button is available and only activates a single explicit close control.
7. Confirm the dashboard reports whether the target app stayed foreground after the close action.

Accessibility and MediaProjection are separate Android permissions and must both be granted. Device/OEM differences can affect which ad controls are exposed to accessibility.
