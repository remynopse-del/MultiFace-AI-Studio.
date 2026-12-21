# Val Spritefy Android core

This is the first deterministic processing layer for Val Spritefy. It is intentionally independent of FaceFusion's face-swap pipeline and does not bundle third-party models.

## Implemented in `SpritefyProcessor.kt`

- Offline pixelation by downsampling and nearest-neighbour enlargement.
- Image-derived limited palette (5-bit RGB histogram, frequency-selected colours).
- Optional Floyd-Steinberg dithering.
- Transparent-pixel preservation with configurable alpha threshold.
- Row-major sprite-sheet packing for equal-sized frames.
- ZIP export containing individual transparent PNG frames, a sprite sheet and a JSON manifest.

## Important limitations

This is a deterministic pixel-art conversion, not an AI identity-preserving redraw. It does not perform person segmentation, background removal, pose estimation, view synthesis, rigging, animation generation or face restoration. Those are separate future providers and must be evaluated independently.

Palette selection is a frequency histogram approximation, not a perceptual median-cut quantiser. The caller must supply already aligned, equal-sized frames when packing. No automatic crop or pivot estimation is performed.

## Android integration

Source: `work/android/app/src/main/java/com/valspritefy/core/SpritefyProcessor.kt`

The class uses Android's `Bitmap` APIs and can be called from an Activity, ViewModel or Compose screen. Keep processing off the main thread (for example, in `Dispatchers.Default`) and request a bounded output size on low-memory devices.

Example:

```kotlin
val sprite = withContext(Dispatchers.Default) {
    SpritefyProcessor.process(
        sourceBitmap,
        SpritefyProcessor.Options(
            pixelSize = 5,
            paletteSize = 24,
            dither = false
        )
    )
}
```

To export multiple aligned frames:

```kotlin
FileOutputStream(destination).use { output ->
    SpritefyProcessor.exportZip(
        frames = alignedFrames,
        output = output,
        columns = 4,
        spacing = 1
    )
}
```

## Next milestones

1. Add a separate Spritefy screen and image picker without changing FaceFusion behaviour.
2. Add crop/subject-mask editing and alpha-edge cleanup.
3. Add video frame extraction with user-selected FPS and frame limits.
4. Add frame alignment metadata (canvas size, pivot, anchor, frame duration).
5. Add a manual pose editor before any AI-generated multi-view work.
6. Add a provider interface for optional MediaPipe/rembg/ComfyUI processing; deterministic export must remain usable offline.
7. Build and test on the Galaxy A32, measuring memory, processing time and output correctness.

## Acceptance tests still required

- Transparent input pixels remain transparent after processing.
- Output dimensions equal source dimensions.
- Pixel size 1 is a no-op apart from palette quantisation.
- Palette output uses no more than the configured number of opaque colours.
- Dithering is deterministic for identical input.
- Sprite sheet frame order and dimensions match the manifest.
- ZIP contains valid PNG files and valid JSON.
- A real Galaxy A32 test confirms the app remains responsive and does not exceed memory limits.

## Reviewed Android and editor references

These are references, not mandatory runtime dependencies:

- [PxerStudio](https://github.com/BennyKok/PxerStudio) is an Android-native Kotlin pixel editor under Apache-2.0. Its canvas, touch zoom/pan, alpha picker, undo/redo and sprite-atlas export are useful UI/interaction references. Prefer studying its architecture before reusing code; retain attribution and licence notices if code is ever copied.
- [PixelCraft](https://github.com/asad-albadi/PixelCraft) is MIT-licensed and has Android, desktop and web targets with a shared Rust engine. It is a strong candidate for studying cross-platform editing, layers, animation, file interchange and Android constraints. It is not yet the chosen Spritefy host.
- The user's [Pixelorama fork](https://github.com/remynopse-del/Pixelorama) is Godot 4.8-oriented and has a rich animation, layer, palette and export feature set, but its documented desktop/web releases are not a native Android-first foundation.
- The user's [Pixelorama-MCP fork](https://github.com/remynopse-del/Pixelorama-MCP) is a local editor automation bridge, not an Android app runtime. It can be useful for generating/editing pixel-art assets on a computer, not as a phone dependency.
- [MediaPipe Image Segmenter Android samples](https://github.com/google-ai-edge/mediapipe-samples/tree/main/examples/image_segmentation/android) demonstrate gallery and video segmentation. Official task docs list person/background, hair and portrait-region models. Treat model downloads, memory and licensing as separate acceptance checks before bundling anything.
- [LibreSprite](https://github.com/LibreSprite/LibreSprite) is GPL-2.0. It is a useful editor/export reference, but do not copy code into a differently licensed app without a deliberate GPL compatibility decision.

## Current implementation status

The first Kotlin processing source and this guide are committed on `feature/val-spritefy`. A GitHub Actions compile-only workflow has been added to validate Kotlin without requiring the native face-processing build. Its latest run is still being evaluated; do not mark the source as compiled until that workflow succeeds.

## First phone UI milestone

A separate Compose activity is now present at `work/android/app/src/main/java/com/valspritefy/ui/SpritefyActivity.kt`. It provides:
- Android system photo picker (no broad storage permission).
- Bounded image decode (longest edge limited to approximately 1536 px).
- Pixel-size, palette-size and dithering controls.
- Local processing with background coroutine dispatch.
- Save processed transparent PNG through Android's document picker.
- Export a single-frame ZIP containing PNG, sprite sheet and manifest.

The launcher activity is added to the unpacked host manifest by `scripts/apply_spritefy_overlay.sh`. This keeps the original archive unchanged and keeps the Spritefy screen separate from the FaceFusion screen. The Kotlin compile workflow applies this overlay before compiling.

Current limitations: only still photos are supported in this first UI; no subject cutout, multi-view generation, video frame extraction, animation timeline, frame alignment or AI generation yet. The ZIP currently contains a one-frame sheet. These are explicit next milestones, not completed features.

## Standalone APK target

A clean standalone Android application module now lives at `work/android/spritefy`. It contains only the Spritefy Compose screen, the deterministic bitmap processor and its own launcher manifest. It does not link FaceFusion JNI, NCNN or Qualcomm QNN. The unpack script registers `:spritefy` in the host Gradle settings after the source archive is unpacked.

The free Actions workflow builds `:spritefy:assembleDebug`, validates that an APK exists, and uploads two artifacts:
- `Val-Spritefy-Android-APK`: installable unsigned-debug APK (debug-signed by Gradle).
- `Val-Spritefy-Android-Overlay`: source files and setup script for applying the module to the source archive.

A successful Actions run is required before either artifact is treated as build-verified. The APK still requires installation and real-device testing on the Galaxy A32.

### Build locally from the source ZIP

1. Extract the source ZIP into a working folder.
2. Copy the Spritefy branch overlay paths into the extracted root (preserve their directory structure).
3. Run `bash scripts/apply_spritefy_overlay.sh` from the repository root.
4. Open a terminal in `work/android` and run `./gradlew :spritefy:assembleDebug`.
5. The APK is written under `work/android/spritefy/build/outputs/apk/debug/`.

The standalone `:spritefy` module is independent of the FaceFusion native libraries. It needs JDK 17 and Android SDK platform/build-tools 35. The compile-only CI switch is only for validating the legacy FaceFusion Kotlin source; it is not needed to build the standalone module.
