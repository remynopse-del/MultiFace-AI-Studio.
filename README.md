# MultiFace AI Studio

**Canonical GitHub repository:** https://github.com/remynopse-del/MultiFace-AI-Studio.

The GitHub repository's actual slug currently includes a trailing period: `MultiFace-AI-Studio.`. Keep that exact slug in clone URLs and repository selectors until the repository itself is renamed in GitHub settings. The product, workflow, APK, and artifact names use the clean project name **MultiFace AI Studio**.

## Target device

Samsung Galaxy A32 (SM-A325F), Android 13, 4 GB RAM. The target uses a MediaTek Helio G80 platform; Qualcomm-only QNN acceleration is not assumed. The Android build uses an ARM64 ncnn backend with CPU NEON support and optional Vulkan, with CPU fallback.

## Current build status

- GitHub repository connection is visible to the connected GitHub integration.
- Galaxy A32 GitHub Actions workflow: `.github/workflows/android-a32.yml`.
- The workflow expects the prepared Android source archive in the repository root.
- The prepared source archive is not currently present in this repository, so an APK build cannot complete until the archive or equivalent Android source tree is committed.
- No APK has yet been confirmed as built or tested on the Galaxy A32.

## Required source archive

Upload `MultiFace_AI_Studio_A32_Free_Cloud_Build_Source.zip` to the repository root. It must contain:

```
ff-android-main/
  work/
    android/
      gradlew
      app/build.gradle.kts
      stage_ncnn.sh
```

After the archive is uploaded:

1. Open the repository's **Actions** tab.
2. Select **MultiFace AI Studio - Galaxy A32 ARM64 APK**.
3. Select **Run workflow** on the `main` branch.
4. Open the workflow run and download the artifact named `MultiFace-AI-Studio-Galaxy-A32-APK` if the run succeeds.

The workflow builds ncnn for ARM64 on a GitHub-hosted runner, stages its libraries, builds a debug APK without Qualcomm QNN, checks the package ID, and uploads the APK as a 14-day artifact. A successful cloud build is not the same as on-device testing; install and test on the SM-A325F before treating device compatibility as confirmed.

## Build prerequisites

The workflow installs JDK 17, Android SDK platform 35, Android NDK 27.2.12479018, and CMake 3.22.1. It builds ncnn from its upstream source for ARM64. It does not require proprietary Qualcomm SDK files.

## Responsible use

Use only media you own or are authorized to modify. Do not use generated media to deceive, impersonate, harass, or violate privacy.
