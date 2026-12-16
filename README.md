# MultiFace AI Studio

**Canonical GitHub repository:** https://github.com/remynopse-del/MultiFace-AI-Studio.

The repository's exact GitHub slug is `MultiFace-AI-Studio.` (including its final period). The two dots before `.git` in the clone URL are therefore correct. The product, workflow, APK, and artifact display names use **MultiFace AI Studio**.

## Target device

Samsung Galaxy A32 (SM-A325F), Android 13, 4 GB RAM, MediaTek Helio G80. The Android build targets ARM64 with ncnn CPU NEON support and optional Vulkan; it does not assume Qualcomm QNN is available.

## Current build status

- The repository is public and the connected GitHub integration can read and update it.
- The Android source ZIP is present in the repository root under two numbered filenames, `MultiFace_AI_Studio_A32_Free_Cloud_Build_Source(2).zip` and `MultiFace_AI_Studio_A32_Free_Cloud_Build_Source(3).zip`. Both entries currently point to the same Git blob (same contents).
- The workflow successfully found and unpacked the source archive, installed the Android toolchain, built ncnn for ARM64, and staged the native libraries.
- The latest recorded build failed while linking `libffnative.so`: JNI code references several `ffqnn::` functions that are not being linked in the `A32_NCNN_ONLY=1` build. This is a native C++/build-configuration issue, not a missing repository name or missing source ZIP.
- No APK artifact was produced by that run, and no APK has been confirmed installed or tested on the phone.

## Build workflow

Workflow file: `.github/workflows/android-a32.yml`

1. Open the repository's **Actions** tab.
2. Select **MultiFace AI Studio - Galaxy A32 ARM64 APK**.
3. Select **Run workflow** on the `main` branch.
4. If the run succeeds, download the `MultiFace-AI-Studio-Galaxy-A32-APK` artifact.

The workflow uses JDK 17, Android SDK platform 35, NDK 27.2.12479018, CMake 3.22.1, and an ARM64 ncnn build. A successful cloud build still needs installation and testing on the SM-A325F before device compatibility can be confirmed.

## Responsible use

Use only media you own or are authorized to modify. Do not use generated media to deceive, impersonate, harass, or violate privacy.
