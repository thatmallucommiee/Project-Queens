# Input and rendering audit — initial source inspection

Date: 2026-12-31

## Scope and provenance

This is a source-level inspection of the public Android launcher source at `ttom795/Spiderman_Android`, default branch `main`. It is recorded as an investigation reference for Project QUEENS. No upstream source files have been copied into this repository by this audit.

Files inspected:

| File | Blob SHA |
|---|---|
| `android/app/src/main/java/com/tj/spidermandroid/GameActivity.java` | `c956d276c5c39285eabddf5fe028417097421cd1` |
| `android/app/src/main/java/com/tj/spidermandroid/Native.java` | `dc12ffaf814fc58458987c76ca7ec6ee24cf8973` |
| `android/app/src/main/java/com/tj/spidermandroid/RawPad.java` | `66e65a9d08e599c94dacf178f97afb95ae89caa4` |
| `android/app/src/main/java/org/libsdl/app/SDLActivity.java` | `88af2c5cadd2094ee239b4e5d6fbe40d9e3577a5` |
| `android/app/src/main/java/org/libsdl/app/SDLSurface.java` | `c4def0b52c6694e6af92ab4e697cc2fcd95dd9d7` |

Re-fetch these files before implementing against them; upstream may have changed.

## Finding 1 — touchscreen input is not visibly wired in the inspected surface

**Evidence:**

- `SDLActivity` creates an `SDLSurface` and adds it to the activity layout.
- `SDLActivity` declares the native SDL callback `onNativeTouch(touchDevId, pointerFingerId, action, x, y, pressure)`.
- The inspected `SDLSurface` implements surface lifecycle, key, sensor and captured-pointer handling. It does not override `onTouchEvent` or install a touch listener that calls `SDLActivity.onNativeTouch`.
- `GameActivity` forwards physical gamepad key events to `Native.padKey` and joystick axes to `RawPad.axes`.
- `Native` exposes native pad key and axis JNI methods. No virtual touch-control view or touch-to-pad mapping was found in the inspected files.

**Interpretation:** the inspected Java path has physical controller forwarding but no visible touchscreen-to-game-input path. This is a strong explanation for the reported lack of on-screen controls, but it is not yet proof that no other native or runtime component handles touch.

**Required next inspection:**

1. Search the complete source tree for all calls to `onNativeTouch`, `SDLActivity.onNativeTouch`, and `SDL_SendTouch`.
2. Inspect the native XInput implementation and confirm how `nPadKey` / `nPadAxes` map Android events to the game's controller state.
3. Determine whether the runtime accepts SDL touch, mouse, keyboard, or XInput events for gameplay.
4. Only then design an overlay that routes gestures to the confirmed input interface.

## Finding 2 — existing controller bridge can be a basis for virtual controls, but must be validated

`Native.padKey` and `Native.padAxes` call JNI methods declared in `Native.java`. `RawPad` uses these for physical controller input.

A virtual controller could potentially reuse the same bridge, but only after verifying the native key-code mapping, button state lifetime, axis normalization, dead zones, and release behaviour. Android key codes must not be assumed to match XInput button identifiers without inspecting the JNI/native implementation.

## Finding 3 — current evidence is insufficient to diagnose blur

The inspected Java files establish that `SDLSurface.surfaceChanged` passes the surface dimensions and device dimensions to SDL's native screen-resolution function. `GameActivity.checkSurfaceCoversScreen` logs the physical display, window, and game surface dimensions.

These measurements are useful, but they do not reveal the game's internal 3D render resolution, dynamic resolution state, upscaler mode, UI render target size, or final presentation scaling.

**Required measurements from a device run:**

- Physical display mode and actual surface dimensions from the launch log.
- Game internal render resolution, if exposed by the runtime or game settings.
- DXVK/VKD3D device and swap-chain logs, including extent and format.
- Any resolution scale, dynamic-resolution, FSR/upscaling, or sharpening settings actually enabled.
- A screenshot from the same scene with the selected settings recorded.

Do not infer internal render resolution from a screenshot's output pixel dimensions.

## Current status

- Root cause of absent touch controls: **strong lead, not yet fully proven**.
- Virtual controls implementation: **not started**.
- Blur/render scaling root cause: **unknown**.
- Device-side fix verification: **not performed**.

No APK or runtime binary was modified in this audit.


## Finding 4 — native XInput bridge and concrete button mapping

Further inspection of the upstream native bridge found:

- `jni64.c` implements `Native.nPadKey` by calling `u32_pad_raw_key`, and `Native.nPadAxes` by calling `u32_pad_raw_axes`.
- `xinput.c` stores raw Android key codes and six normalized axes, then exposes them through an XInput-compatible state.
- The current native button table uses Android key codes for face buttons, shoulders, triggers, stick clicks, and D-pad directions. It also swaps the face-button pairs through `SWAP_FACE_BUTTONS`.
- The raw input bridge is merged with the runtime's existing pad state. The implementation treats raw input as controller 0.

This means a virtual overlay could use the existing JNI bridge without inventing a second XInput implementation. It still needs careful implementation: map each virtual control to the exact Android key code expected by the native table, send down/up transitions, release all held controls when a pointer is cancelled or the activity pauses, and normalize stick axes to the expected -1..1 range.

**Important:** do not map the visible on-screen buttons until the target game’s actual control layout and the native button table are both confirmed. The current source swaps face buttons, so labels and button codes must be tested rather than assumed.

## Revised diagnosis and implementation order

1. The Java surface has no visible touch-to-SDL forwarding path in the inspected implementation.
2. The native bridge already has a usable raw-controller state path, including key and axis forwarding.
3. The lowest-risk first prototype is therefore a separate Android overlay view that emits verified raw pad events through the existing JNI bridge, rather than modifying SDL's touch internals first.
4. Before building that prototype, inspect the complete game/runtime source for any existing virtual DS4 or touch overlay and confirm how the game selects between its DS4 and XInput input paths.
5. Add diagnostic logging for pointer down/up/cancel and raw pad state transitions. Test that no buttons remain stuck after interruptions, multi-touch cancellation, pause, or activity recreation.

This is a proposed implementation direction, not an implemented or device-tested fix.
