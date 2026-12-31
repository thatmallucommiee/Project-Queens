# Touch controls prototype — integration notes

Branch: `experiment/touch-input-overlay`

## Current components

- `prototype/TouchControlsView.java`: custom touch renderer and pointer-to-input prototype.
- `prototype/AdaptiveHudModel.java`: context-to-visible-action model for an adaptive HUD.

The adaptive model supports manual, free-roam, swinging, ground-combat, air-combat, wall-crawling, stealth, falling and menu contexts. It publishes a set of visible semantic actions to a listener. It does not itself draw controls or send game input.

## Adaptive context contract

The launcher/runtime must call `setContext()` only when it has a reliable game-state signal. No timer-based guessing, screen-coordinate heuristics or fabricated state detection should be used. The inspected APK does not currently expose a verified gameplay-state callback, so automatic context detection is not yet connected. Manual mode exposes the complete configured action set and remains the fallback.

The semantic action sets are provisional product design. They are not proof that every action is available in every game state, nor do they establish the game's exact controller mapping.

## HUD design direction

Original dark graphite/forged-metal surfaces, restrained bronze edging and ivory glyphs. No proprietary UI artwork from the reference APK is copied.

Current prototype controls:
- Left movement stick and right camera stick.
- A/B/X/Y face buttons.
- L1/R1 shoulder buttons.
- LT/RT trigger plates.
- View/Menu utility buttons.

## Integration into the Android source tree

The files belong at:

`android/app/src/main/java/com/tj/spidermandroid/TouchControlsView.java`
`android/app/src/main/java/com/tj/spidermandroid/AdaptiveHudModel.java`

They remain under `prototype/` because the complete Android application source tree and Gradle project have not been imported into Project QUEENS. This repository is not yet a buildable APK project.

Before integration, inspect the exact `GameActivity`, SDL surface, `Native.java`, JNI bridge and native XInput implementation. Then connect the model listener to actual control visibility and connect only verified game-state signals to `setContext()`.

## Known limitations

- AdaptiveHudModel is a semantic state model, not a complete adaptive overlay.
- No verified gameplay-context signal has been found or connected.
- No user-facing layout editor, profile persistence, per-control opacity or resizing implementation is present.
- The current TouchControlsView is not yet integrated with the APK.
- The overlay consumes touch events while visible and may block SDL touch/mouse interactions.
- A/B/X/Y, shoulder buttons, triggers and joystick behavior still require end-to-end verification against the native bridge.
- No APK build or device test has been performed.

## Validation gates

1. Integrate into the actual Android source tree and build.
2. Verify all digital and analog mappings through the JNI/XInput path.
3. Verify simultaneous sticks and buttons, pointer cancellation and lifecycle release.
4. Establish a real gameplay-state signal before enabling automatic context switching.
5. Verify every context transition in gameplay and ensure active inputs are released safely.
6. Implement and test editor/profile persistence.
7. Keep this branch experimental until the rebuilt APK passes device validation.

Do not describe the prototype as a production-ready fix before those checks pass.
