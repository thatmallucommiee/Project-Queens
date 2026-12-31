# Touch controls prototype — integration notes

Branch: `experiment/touch-input-overlay`

## HUD design

`prototype/TouchControlsView.java` now draws a custom dark forged-metal HUD with restrained amber/gold edging and ivory glyphs. It is an original visual implementation informed by the supplied Sekiro Native APK's custom UI direction; it does not extract, copy, or redistribute that APK's proprietary UI assets.

Controls drawn:
- Left movement stick and right camera stick.
- A: jump glyph; B: dodge glyph; X: strike glyph; Y: interaction glyph.
- L1/R1 shoulder buttons with shield/web-style glyphs.
- LT/RT trigger plates, sent as analog trigger values through `Native.padAxes()`.
- View/Menu utility buttons.

The button plates have pressed states, pointer-ID tracking, simultaneous touch support, and release handling for ACTION_UP, ACTION_POINTER_UP, ACTION_CANCEL and view detach. The four face-button source codes remain reversed to compensate for `SWAP_FACE_BUTTONS=1` in the inspected native XInput bridge.

## Integration into the Android source tree

The prototype file belongs at:

`android/app/src/main/java/com/tj/spidermandroid/TouchControlsView.java`

It is stored under `prototype/` in this repository because the complete Android application source tree and Gradle project have not been imported into Project QUEENS. This repository branch is not yet a buildable APK project.

In `GameActivity.java`:

1. Add a field: `private TouchControlsView touchControls;`
2. In `onCreate()`, after `Native.init()` and after the existing StatsView is added, attach the overlay above the SDL surface:
   ```java
   touchControls = new TouchControlsView(this);
   mLayout.addView(touchControls, new RelativeLayout.LayoutParams(
           ViewGroup.LayoutParams.MATCH_PARENT,
           ViewGroup.LayoutParams.MATCH_PARENT));
   ```
3. In `onPause()`, add:
   ```java
   if (touchControls != null) touchControls.releaseControls();
   ```

Do not add a second overlay if one already exists. Inspect the actual current GameActivity before integration.

## Known limitations

- No compile, APK build, or device test has been performed.
- Layout is proportional and landscape-oriented; there is no user-facing layout editor, opacity slider, resize control, or hide/show toggle yet.
- The overlay consumes touch events while visible and may block native touch/mouse interactions.
- A/B/X/Y actions, the camera stick, and trigger behavior must be verified in the actual game.
- LT/RT use the trigger parameters of `Native.padAxes()`; confirm the JNI bridge maps those values to XInput trigger state as expected.
- The visual treatment is a custom approximation of the supplied APK's dark/metallic UI direction, not a pixel-exact reproduction.

## Required validation before merge

1. Integrate into the real Android source tree and build.
2. Verify A/B/X/Y and L1/R1 in a game menu and during gameplay.
3. Verify LT/RT produce the intended trigger actions.
4. Verify movement and camera sticks independently and simultaneously.
5. Test multi-touch interruption, activity pause/resume and rotation if supported; confirm no stuck inputs.
6. Capture a device screenshot and logs, and record the exact tested build commit.
7. Keep this branch experimental until device validation passes.

If input sticks or the overlay blocks required interactions, remove it from GameActivity and rebuild. Do not treat the prototype as a production fix before validation.
