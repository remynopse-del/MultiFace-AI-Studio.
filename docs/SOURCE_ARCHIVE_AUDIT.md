# Source archive audit for Val Spritefy

## Retrieval and integrity

- Original archive: `MultiFace_AI_Studio_A32_Free_Cloud_Build_Source(3).zip`
- Retrieved from the repository through a successful GitHub Actions artifact.
- Original archive size: 3,343,546 bytes (3.19 MiB).
- SHA-256: `70a9597c44e0ff5b0f82bc39e74825c0d24e7a9c4ceab46013abbdbe9277a531`
- ZIP integrity: `unzip -t` passed; no corrupt entries reported.
- Contents: 276 files under `ff-android-main/`.

## What the archive actually contains

This is an Android port of FaceFusion, named ff-android / FaceFusion Mobile in its documentation. It is not a Spritefy implementation and is not a generic image-to-sprite app.

The project includes:
- Kotlin + Jetpack Compose Android UI.
- Android photo/video input, frame seeking, preview and gallery saving.
- Video frame decoding and output pipeline.
- C++ JNI native pipeline with NCNN and Qualcomm QNN backend options.
- Android manifest, Gradle project and a Galaxy A32-oriented GitHub Actions build workflow.
- Optional face editing, animation and lip-sync features from FaceFusion/LivePortrait.

## Reusable engineering ideas

These parts may be useful as patterns or carefully isolated components:
- Android photo/video import and lifecycle handling.
- Frame extraction / seeking (`VideoFrames.kt`, `FrameSeeker.kt`).
- Bitmap conversion and output saving (`Bitmaps.kt`, `GallerySaver.kt`).
- Batch job and progress handling (`Batch.kt`, `BatchService.kt`).
- Existing Compose UI structure and preview components.
- The A32 NCNN-only build strategy and CI toolchain.

They should be adapted rather than copied wholesale into a separate Spritefy feature.

## Do not reuse without a separate license review

The README identifies the project as based on FaceFusion under OpenRAIL-AS and says that models are not uniformly permissive. It specifically lists model licenses/restrictions including GPL-3.0, Non-Commercial and ResearchRAIL. The LivePortrait component is separately identified as MIT.

Therefore:
- Do not bundle FaceFusion face-swap models or code into Val Spritefy by default.
- Do not assume every model in the archive is commercially reusable.
- Keep Val Spritefy's pixel processing, person segmentation, pose, animation and export pipeline independent.
- Review each third-party library/model license before copying code, weights or assets.

## Build notes

The archive's Android build uses:
- compileSdk 35, minSdk 31, targetSdk 35.
- arm64-v8a.
- `A32_NCNN_ONLY=1` to select the non-Qualcomm NCNN path and avoid QNN staging.
- NCNN source build with Android NDK 27.2.12479018 and CMake 3.22.1 in its included A32 GitHub Actions workflow.
- Optional `prebuiltNativeDir` for Kotlin/UI-only builds with matching native libraries.

The README reports its primary test device as a Snapdragon 8 Elite, not a Galaxy A32. The A32 workflow is a build path, not proof of real-device acceptance. A successful archive integrity check is not an APK build or phone test.

## Val Spritefy recommendation

Treat this archive as an Android integration reference, not as the Spritefy base product. Implement a standalone, deterministic image pipeline first:
1. Import one photo or a video.
2. Extract/crop the subject and preserve alpha.
3. Apply pixel-grid resampling, palette quantisation and optional dithering.
4. Preserve original proportions and reference metadata.
5. Add manually checked pose/frame alignment before AI-generated multi-view animation.
6. Export individual transparent PNGs, a sprite sheet, and a manifest in a ZIP.

Optional AI segmentation or generation should be replaceable providers. The core import, pixel processing, validation and export path must work without paid cloud services.

## CI build result

The free GitHub Actions A32 workflow successfully:
- checked out and unpacked the source archive;
- installed Java 17, Android SDK 35, NDK 27.2.12479018 and CMake 3.22.1;
- built NCNN for ARM64 and staged its static libraries.

The APK build then failed at native linking. The NCNN-only link still references unresolved `ffqnn::init`, `ffqnn::deviceInfo`, `ffqnn::pickTier`, `ffqnn::lastError`, `ffqnn::tierChain` and `ffqnn::fp16Canary` symbols from `ffjni.cpp`. APK packaging and upload were therefore skipped. This confirms the known native-linker issue; it is not a Spritefy Kotlin failure.

Do not advertise an installable APK until the QNN/NCNN conditional compilation is corrected and a fresh build succeeds. The separate Spritefy Kotlin compile-only workflow is used to validate the new deterministic processor without requiring this native face-processing linker.
