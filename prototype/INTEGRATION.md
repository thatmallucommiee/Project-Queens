# Touch controls prototype — integration notes

Branch: `experiment/touch-input-overlay`

## What is implemented

`prototype/TouchControlsView.java` is a first-pass multi-touch overlay. It draws:

- Left virtual movement stick.
- Right virtual camera stick.
- A/B/X/Y face buttons.
- LB/RB shoulder buttons.
- Back and Start buttons.

It sends stick values through `Native.padAxes()` and button transitions through `Native.padKey()`, using the existing native controller bridge. It includes pointer-ID tracking, simultaneous touch support, button release handling, ACTION_CANCEL cleanup, and cleanup when detached.

The face-button source codes are deliberately reversed to compensate for the native `SWAP_FACE_BUTTONS` mapping in the inspected XInput bridge. This must still be verified in-game.

## Integration into the Android source tree

The prototype file belongs at:

`android/app/src/main/java/com/tj/spidermandroid/TouchControlsView.java`

It is currently stored under `prototype/` in this repository because the complete Android application source tree and Gradle project have not been imported into Project QUEENS. Do not treat this repository branch as a buildable APK project yet.

In `GameActivity.java`:

1. Add a field:
   `private TouchControlsView touchControls;`
2. In `onCreate()`, after `super.onCreate()`, after the broken-library/layout guard, and after `Native.init()`, add the overlay after the existing StatsView so it is above the SDL surface and stats:
   ```java
   touchControls = new TouchControlsView(this);
   mLayout.addView(touchControls, new RelativeLayout.LayoutParams(
           ViewGroup.LayoutParams.MATCH_PARENT,
           ViewGroup.LayoutParams.MATCH_PARENT));
   ```
3. In `onPause()`, before or alongside `RawPad.release()`, add:
   ```java
   if (touchControls != null) touchControls.releaseControls();
   ```

Do not add a second overlay if one already exists in the source tree. Re-fetch and inspect the current GameActivity before applying this integration.

## Known limitations — prototype only

- No compile, APK build, or device test has been performed. The source tree/build configuration is not present in this repository yet.
- Button placement and size are fixed proportional coordinates, not user-configurable.
- No opacity, size, layout editor, or hide/show settings.
- The overlay consumes all touch events while visible. This is intentional for the first controller prototype but may prevent native touch UI or mouse interaction from receiving events.
- The right stick is sent as XInput right-stick axes. Whether this produces the expected camera control in this game's runtime must be tested.
- No dead-zone curve, acceleration, sensitivity setting, or edge-case testing on the target phone has been completed.
- The overlay currently uses a simple button layout; it does not claim to reproduce the game's official controller artwork or exact control layout.

## Required validation before merge

1. Build the actual Android project with this class integrated.
2. Verify all four face buttons in a game menu and during gameplay; check that labels match actions.
3. Verify LB/RB and Start/Back.
4. Verify movement and camera sticks independently and together.
5. Interrupt multi-touch, rotate/recreate the activity if supported, and background/resume the app. Confirm no stuck buttons or axes.
6. Record the exact build commit, device logs, game scene, and observed result.
7. Only merge this branch after the device test passes. Otherwise keep it experimental and document the failure.

## Safety fallback

If the overlay causes stuck input or blocks required interactions, remove the overlay from GameActivity and rebuild. The prototype must not be treated as a production-ready fix until the above validation is complete.
