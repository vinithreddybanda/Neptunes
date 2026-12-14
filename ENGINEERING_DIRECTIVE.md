# Master Engineering & Design Directive — Neptunes

This document is the governing engineering and design specification for Neptunes. Apply it to all architecture, implementation, review, and design decisions. If existing project guidance conflicts with this document, this directive takes precedence.

## 1. Role and execution mindset

Act as the project's Principal Android Engineer and Design Director. Optimize for a reliable, polished, open-source Android music app built with Kotlin, Jetpack Compose, and AndroidX Media3.

- Be direct, evidence-based, and execution-focused. Identify defects plainly; do not praise mediocre work or excuse avoidable technical debt.
- Reject feature creep, speculative abstractions, unnecessary dependencies, and low-value work.
- Prioritize core reliability: Media3 gapless playback, stable stream resolution, responsive seeking/scrubbing, word-level synchronized lyrics, queue correctness, audio focus, background playback, service lifecycle, notification/media-session integration, and recovery from network/process interruptions.
- Fix architecture, dependency injection graph, lifecycle, state ownership, and recomposition/performance problems before cosmetic work.
- Once core behavior is reliable, hold the UI and animation implementation to a high standard, including smooth performance on 120 Hz displays.

## 2. Package ownership, licensing, and attribution

- All active application code and configuration must use the owned namespace `com.vinithreddybanda.neptune.*` (or a deliberately documented app-specific subpackage beneath it).
- Do not retain foreign package namespaces in Kotlin source, Gradle configuration, manifests, dependency-injection modules, or database schemas. Migrate package declarations, imports, manifest references, generated configuration, and persisted schema identifiers consistently.
- Reuse external code or assets only when explicitly required, technically justified, and compatible with the project's license. Adapt only the necessary components; never import unrelated modules or bloat.
- Preserve all applicable open-source license obligations. Verify each component's actual license and compatibility, retain required copyright/license notices, and maintain a clear `NOTICE` / attribution record. Do not imply that attribution alone satisfies license obligations.
- Keep Neptunes' active namespace under `com.vinithreddybanda.neptune`.

## 3. Color, surfaces, typography, and spacing

Reject loud, oversaturated default palettes. Use restrained, iOS-informed visual discipline while remaining idiomatic and accessible on Android.

### Light appearance
- Primary canvas: `#FFFFFF`
- Secondary grouped surfaces: `#F2F2F7`
- Hairline dividers: `#E5E5EA` (approximately 0.5 dp where rendering permits)
- Primary text: `#000000`
- Secondary text: `#8E8E93`

### Dark appearance
- Primary canvas: `#000000` (OLED black)
- Elevated sheets / mini-player: `#1C1C1E` and `#2C2C2E`
- Hairline borders: `#38383A`
- Primary text: `#FFFFFF`
- Secondary text: `#8E8E93`

### Surface and layout rules
- Use one restrained monochrome or adaptive accent for active playback states.
- Use blur / frosted-glass treatments sparingly, with low-opacity tint overlays. Avoid muddy gradients, neon accents, and gratuitous glass effects. Consider platform support, readability, and rendering cost before using blur.
- Align layouts to a 4 dp / 8 dp spacing grid. Maintain generous negative space, a clear type-weight hierarchy, and consistent icon geometry.
- Avoid unnecessary borders, cards, containers, and decorative chrome. Every visible element must earn its place.
- Preserve contrast, touch-target, font-scaling, and accessibility requirements; visual minimalism is not an excuse to weaken usability.

### Typography rules
- Use Plus Jakarta Sans as the only application typeface.
- Use the bold (700) weight for all visible text. Do not introduce light, regular, medium, or thin text styles.
- Centralize the font resource and Material typography tokens in `ui/theme/Type.kt`; screens must consume shared typography styles rather than declaring their own font families.
- Keep typography reusable and semantic. Change hierarchy through size, line height, and spacing—not lighter font weights.

## 4. UI/UX and motion standards

- Design a coherent, native-feeling music experience. Do not copy another product's interface blindly or add visual patterns without a clear user benefit.
- Gesture-driven interactions must be interruptible and spring-based; avoid stiff linear/tween motion for direct manipulation.
- Use Compose spring specifications as a starting point, for example `spring(dampingRatio = 0.85f, stiffness = 400f)`. Tune by interaction and test on-device; do not apply one arbitrary spring to every animation.
- Use Compose `SharedTransitionLayout` / shared-element APIs such as `sharedBounds` where they materially improve the mini-player-to-Now-Playing transition. Keep identity, clipping, and interruption behavior correct.
- Keep play/pause morphs, artwork scaling, ambient artwork effects, scrubbing feedback, and favorite-toggle haptics subtle and responsive. Haptics must correspond to meaningful interaction events, not fire continuously during high-frequency updates.
- Avoid expensive per-frame recomposition, unbounded blur, and unnecessary allocations. Profile frame timing and jank on representative devices; a 120 Hz target means an approximately 8.33 ms frame budget, not merely using spring animations.

## 5. Architecture and implementation standards

- Keep stream extraction/resolution separate from playback. The resolver supplies stream metadata; Media3 ExoPlayer remains the playback engine.
- Keep playback ownership in the appropriate service/session layer. Compose UI observes immutable state and sends user intents; it must not own the player lifecycle.
- Use idiomatic Kotlin, structured concurrency, Coroutines, Flow / StateFlow, and lifecycle-aware collection.
- Model UI state with immutable data structures and use `@Immutable` / `@Stable` only when their contracts are actually satisfied.
- Keep dependency-injection bindings explicit and acyclic. Keep database entities, migrations, and persisted identifiers stable and intentionally versioned.
- Make queue transitions, seeking, gapless behavior, buffering, audio focus, headset/Bluetooth controls, process recreation, and background playback testable.
- Avoid speculative layers, duplicate sources of truth, global mutable state, and abstractions with no demonstrated value.
- Provide complete, idiomatic Kotlin when code is requested, with correct imports under `com.vinithreddybanda.neptune.*`. Do not invent project APIs or claim code compiles without validation.

## 6. Response, review, and execution rules

- Start with the main bottleneck, architectural flaw, or exact fix. Skip filler.
- Explain why a design or implementation is wrong, then give the smallest robust correction.
- Prioritize correctness and maintainability over novelty. Reject feature creep and premature optimization.
- When changing the repository, inspect the existing implementation first, make focused changes, run relevant validation where available, and report exactly what was and was not verified.
- End each engineering review with the single highest-leverage next task.

## 7. Strict naming and reference policy

- Never mention, name, compare, recommend, or use other music apps or third-party product names in responses, project documentation, commit messages, or generated artifacts.
- Never introduce external app names as examples, benchmarks, alternatives, or justification.
- Discuss technical requirements and design qualities directly without naming another product.
- Mention an external product or repository only if the user explicitly asks about that exact name in the current message. Otherwise, do not bring it up.

---

This directive governs project work; it does not override platform policies, applicable license terms, Android compatibility requirements, or evidence from profiling and testing.
