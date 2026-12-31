# Project QUEENS

Spider-Man Remastered Android compatibility, graphics and performance modification project.

This is a personal development workspace for testing compatibility and performance on the target Android device. It is not a game distribution project.

## Project status

**Stage:** Initial compatibility investigation.  
**Target device:** Poco X7 5G — MediaTek Dimensity 7300 Ultra, Mali-G615 MC2, 8 GB RAM, Android 16, ARM64.

Game data must be supplied by the user from their own installation. Do not commit game archives, proprietary assets, executables, copyrighted libraries, APKs, signing keys, or personal data.

## Current investigation baseline

The Android package inspected during the initial investigation appears to use an SDL2-based Android activity and a Windows-game compatibility stack including DXVK and VKD3D-Proton. It is an Android launcher/runtime arrangement, not a native Android port of the game.

Observed or reported so far:

- The PanVK driver package was reported to load successfully on the target Mali GPU.
- On-screen game controls were reported missing.
- The visible interface and on-screen controls were reported to look low-resolution.
- Screenshot pixel dimensions alone do not establish the game's internal render resolution.
- No fix is considered complete until it is built, installed, and verified on the target device.

These are investigation notes, not claims that the issues have been fixed.

## Workstreams

### Track A — Main compatibility work

- Establish a reproducible baseline for launch, rendering, input, and performance.
- Inspect Android activity lifecycle, SDL input forwarding, and native input integration.
- Determine why touch controls are absent and identify the game's actual input path before implementing an overlay.
- Measure render resolution, Android surface size, UI scaling, and presentation scaling separately.
- Capture logs and repeatable test results for each change.

### Track B — Experimental work

Experimental approaches must be isolated on a separate branch. Do not overwrite or destabilize Track A. Merge only after the experiment has been tested and its impact documented.

## Acceptance criteria

A change is not accepted merely because it compiles or the launcher opens. It must:

1. Build reproducibly.
2. Install and launch on the specified Poco X7 5G.
3. Preserve existing working behaviour.
4. Demonstrate the specific claimed improvement in a repeatable test.
5. Include relevant logs, measurements, and limitations.

## Development rules

- Do not claim a fix without device-side evidence.
- Do not add placeholder controls that are not connected to the game's real input path.
- Do not treat a blank performance-overlay GPU field as proof that the GPU is idle.
- Keep experimental work separate from the main line.
- Keep proprietary game files and third-party assets out of this repository.
- Record upstream licences and notices for any code or dependencies that are actually used.

## Initial next steps

1. Establish the source baseline and identify the exact files responsible for touch input and rendering configuration.
2. Reproduce the missing-controls issue with the game's data-collection dialog dismissed.
3. Trace touch events from Android through SDL to the game runtime.
4. Measure the actual rendering and UI scaling path before changing resolution settings.
