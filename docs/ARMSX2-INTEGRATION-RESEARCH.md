# ARMSX2 engine integration research

Status: research branch only. This commit does **not** claim that a PS2 engine is integrated or that the APK can boot a game.

## Confirmed engine host

The most concrete Android host found is [Ametrine](https://github.com/kiraponz/Ametrine), an Android PS2 emulator built on the ARMSX2 core. Its source contains:

- `:emucore` Android library module, which builds the native ARMSX2 C++ core with CMake/NDK.
- `EmulatorCore` Kotlin wrapper used by the app.
- `EmulationActivity`, which owns the emulator VM, creates the rendering surface, handles pause/resume and input.
- Separate `:emu` process for the emulation activity.
- Runtime resources and license collection tasks.

Ametrine build requirements documented in its repository:
- Android min SDK 29
- ARM64 only (`arm64-v8a`)
- NDK 29.0.14206865
- CMake 3.31.6
- Android Gradle Plugin 9.4.1 / Gradle version catalog
- PS2 BIOS dumped from a console owned by the user
- Recursive submodules and `scripts/setup-armsx2.sh`

## Why this is not a drop-in library

Our current PES shell is a small Java Android app (min SDK 23, compile SDK 35). It only imports an ISO; it has no emulator API, native core, Vulkan renderer, BIOS manager, or emulation lifecycle.

Ametrine's `:emucore` is not a standalone ready-made AAR: its Gradle script expects the full ARMSX2 source tree at `external/armsx2`, syncs Java JNI bridge classes and runtime resources, and builds native code from ARMSX2's Android CMake project. The app also supplies Kotlin repositories, settings, BIOS setup, and the emulation activity. Copying only a `.so` file or changing the app manifest would not work.

## Integration path

1. Vendor/track Ametrine's `:emucore` module, the ARMSX2 submodule and required build scripts/resources, preserving upstream license notices.
2. Port the emulator host services used by `EmulatorCore` (BIOS paths, settings, storage, game records and resource installation).
3. Add an internal game-launch bridge from the PES menu to the emulator activity, passing the selected ISO through a content URI with read permission.
4. Keep the PES menu as the launcher UI; use the emulator's rendering activity only while the game is running.
5. Build ARM64 APK in CI, then test on a real Android device with a user-supplied BIOS and legally obtained PS2 game image.

## Device compatibility note

Ametrine's current README says Android 10+ and ARM64, but its requirements also specify 4 KB memory pages and explicitly say 16 KB page devices are not supported. The user's iQOO Z10 page size has not been verified. Do not promise compatibility until the device's page size and Vulkan support are checked.

## Legal / licensing

Ametrine and ARMSX2 are GPL-3.0-or-later projects. A combined distributed app must comply with the applicable GPL source and notice requirements and preserve third-party licenses. No BIOS or game image is bundled.
