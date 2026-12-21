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
