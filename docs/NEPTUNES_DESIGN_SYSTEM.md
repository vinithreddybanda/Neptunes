# Neptunes UI and Motion System

This document governs the visual and motion language of Neptunes. The implementation must remain recognizably Neptunes; upstream backend code does not grant permission to copy upstream screens, icon compositions, motion curves, or layouts.

## Visual principles

- Monochrome first: OLED black in dark appearance, white in light appearance, restrained grouped surfaces, quiet separators, and one adaptive playback accent.
- Use Plus Jakarta Sans Bold through shared typography tokens. Do not create screen-specific font families or arbitrary weights.
- Align to a 4 dp / 8 dp spacing grid. Keep geometry consistent across list rows, controls, artwork, menus, and navigation.
- Use the central `NeptuneIcon` semantic wrapper for all symbols. Do not add feature-local icon packs or hand-drawn substitutes.
- Remove decoration that does not improve hierarchy, feedback, or discoverability. Avoid gratuitous blur and gradients.
- Preserve accessible contrast, touch targets, font scaling, TalkBack descriptions, and reduced-motion behavior.

## Motion principles

Motion explains state changes. It must not compete with music content or make routine actions feel theatrical.

| Interaction | Treatment | Guardrail |
|---|---|---|
| Destination change | 170 ms fade-in with a 220 ms low-distance vertical settle; 120–150 ms exit | No large zoom, rotation, or overshoot |
| Anchored menu | Native Compose `DropdownMenu` popup animation | Keep the anchor relationship clear; no radial explosion |
| Mini-player to full player | Shared artwork/title bounds with a spring-driven size/position morph | One stable identity key per track and element |
| Play/pause | SF Symbol state transition | No spin or bounce unless the symbol itself communicates it |
| Scrubbing | Direct manipulation; position follows pointer continuously | Never debounce the seek gesture itself |
| Queue reordering | Animate only changed item placement | Stable item keys; no full-list crossfade |
| Back gesture | Predictive-back progress drives the outgoing surface | Never intercept root back unnecessarily |

## Spring and timing tokens

- Direct manipulation: damping ratio 0.88, stiffness 420 as a starting point.
- Selected controls: damping ratio 0.92 with medium stiffness.
- Menu enter/exit: use the Compose/Material popup treatment; do not layer a second custom animation on top.
- Player expansion: use shared bounds for container geometry and shared elements for artwork/metadata. Tune damping between 0.82 and 0.9; avoid visible oscillation.
- Haptics occur once at semantic state changes (selection, favorite toggle, queue drop), never on every animation frame or seek tick.

These are starting values, not universal constants. Profile and tune on physical devices.

## Performance contract

- 120 Hz means an 8.33 ms frame budget. Animation APIs do not guarantee frame performance.
- Keep playback position updates out of broad screen state. Collect at an appropriate cadence and isolate high-frequency UI.
- Use stable keys in lazy collections. Do not rebuild large lists or allocate graphics objects on every frame.
- Prefer `graphicsLayer` for transient transforms. Avoid large real-time blur surfaces and animated layout measurement where a transform is sufficient.
- Keep artwork loading/caching off the main thread. Do not decode artwork inside composition.
- Validate with Macrobenchmark / JankStats on low-, mid-, and high-refresh devices. Test 60, 90, and 120 Hz, process recreation, and reduced animation scale.

## Compose implementation references

- Shared elements: https://developer.android.com/develop/ui/compose/animation/shared-elements
- Navigation with shared elements: https://developer.android.com/develop/ui/compose/animation/shared-elements/navigation
- Predictive back: https://developer.android.com/develop/ui/compose/system/predictive-back-setup
- Compose animation quick guide: https://developer.android.com/develop/ui/compose/animation/quick-guide

## Review rejection criteria

Reject any change that adds ornamental bounce, long delays to routine controls, unnecessary animated gradients, repeated blur, unstable shared-element keys, or animations that block input. A transition is acceptable only when it clarifies continuity, hierarchy, or feedback.
