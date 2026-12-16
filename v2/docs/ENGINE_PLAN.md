# Face-swap engine plan

## Video pipeline
1. Validate container, duration (<= 600,000 ms), dimensions, frame rate, rotation, audio and codec metadata.
2. Sample frames for face discovery; show detected people as selectable thumbnails.
3. Let the user assign a source portrait to each target identity, or explicitly keep a target face unchanged.
4. Build persistent identities using face embeddings plus motion/IoU tracking. Detector output order is not identity.
5. Decode sequentially through a bounded queue, run inference and blending, and encode incrementally.
6. Preserve timestamps and original audio; verify output before publishing.
7. Write to a temporary file, clean partial output on cancellation/failure, then publish with MediaStore/SAF.

## Galaxy A32
- Device: Samsung SM-A325F, Android 13, MediaTek Helio G80, Mali-G52, ARM64, 4 GB RAM.
- No Qualcomm Hexagon/QNN assumptions. CPU/NEON is mandatory.
- Vulkan may be enabled only after runtime capability checks and numerical parity tests with CPU.
- Avoid full-video buffering; bound decoded frames and inference queues.
- Handle thermal throttling, low-memory pressure, codec size/rate limits and process interruption.
- Long videos may take substantially longer than playback duration on this hardware; benchmark before promising speed.

## Candidate engine evaluation
The prior work evaluated ff-android 0.9.41 and encountered unresolved ffqnn symbols when building its ncnn-only configuration. Do not repeat that build by merely toggling an environment variable: remove Qualcomm-only translation units/references at the source/build-system level, or use a backend that has no QNN dependency. Validate with an ARM64 link test.

The upstream ff-android repository documents multi-source assignment and video processing, but its model inventory contains mixed terms (including non-commercial and research-restricted models). Audit source-code and each model's licence independently before reuse or redistribution.

## Milestones
- M0: app scaffold, media import, 10-minute validation, CI debug build.
- M1: frame sampler and face detection; tests on real A32 footage.
- M2: persistent person tracking and per-person source assignment.
- M3: legally compatible ARM64 CPU inference backend.
- M4: incremental video processing, audio preservation and robust encoder fallback.
- M5: 10-minute memory/thermal/cancellation testing on SM-A325F.
- M6: signed release APK, checksum and install verification.
