# MultiFace AI Studio

Android adaptation of the supplied ff-android proof-of-concept.

## Target device

Samsung Galaxy A32 (SM-A325F), Android 13, 4 GB RAM. The target uses a MediaTek Helio G80 platform; Qualcomm-only QNN acceleration is not assumed. The Android build uses an ARM64 ncnn backend with CPU NEON support and optional Vulkan, with CPU fallback.

## Current milestone

- GitHub integration verified with a successful repository commit.
- Galaxy A32 GitHub Actions build workflow added at `.github/workflows/android-a32.yml`.
- Prepared Android source archive is not yet in this repository. The APK has not yet been built or device-tested.

## Add the prepared source archive

Upload the prepared file `MultiFace_AI_Studio_A32_Free_Cloud_Build_Source.zip` to the repository root. It contains the adapted `ff-android-main/` source tree and the Android project under `work/android/`.

After uploading it:

1. Open the repository's **Actions** tab.
2. Select **MultiFace AI Studio - Galaxy A32 ARM64 APK**.
3. Tap **Run workflow**, keep the `main` branch selected, and run it.
4. Open the resulting workflow run. If it succeeds, download the artifact named `MultiFace-AI-Studio-Galaxy-A32-APK`.

The workflow builds ncnn for ARM64 on a GitHub-hosted runner, stages its libraries, builds a debug APK without Qualcomm QNN, checks the package ID, and uploads the APK as a 14-day artifact. A successful cloud build is not the same as on-device testing; install and test on the SM-A325F before treating device compatibility as confirmed.

## Build prerequisites

The workflow installs JDK 17, Android SDK platform 35, Android NDK 27.2.12479018, and CMake 3.22.1. It builds ncnn from its upstream source for ARM64. It does not require proprietary Qualcomm SDK files.

## Responsible use

Use only media you own or are authorized to modify. Do not use generated media to deceive, impersonate, harass, or violate privacy.
