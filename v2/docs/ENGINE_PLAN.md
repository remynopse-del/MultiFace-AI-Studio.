# Face-swap engine plan

## Product and licence scope
This application is for the owner's private, non-commercial use. This does not automatically make every pretrained model or upstream code licence permissible. Treat source-code licences and each model's licence separately. Do not redistribute third-party model weights in the APK or repository unless redistribution is expressly permitted. Record each model's source, version, checksum, licence text and user-facing restrictions before enabling it.

InsightFace's code is MIT, but its published pretrained model packs are described as non-commercial research only; its current notices also request direct licensing contact for the inswapper series. Personal entertainment use must not be assumed to qualify as research. Do not select those weights without confirming the terms cover the intended private use.

ff-android is the primary technical reference for the Android processing pipeline, multi-source assignment and per-person selection. Its upstream README identifies an OpenRAIL-AS code licence and mixed model terms, including Non-Commercial and ResearchRAIL restrictions. Review the exact licence for each component before porting it. Its repository is a reference, not permission to copy every model or binary.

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
- Keep model memory low: ff-android documents a low-memory path for devices below 5 GB RAM; evaluate and benchmark its approach rather than assuming normal mode fits.
- Avoid full-video buffering; bound decoded frames and inference queues.
- Handle thermal throttling, low-memory pressure, codec size/rate limits and process interruption.
- Long videos may take substantially longer than playback duration on this hardware; benchmark before promising speed.

## Candidate engine evaluation
The prior work evaluated ff-android 0.9.41 and encountered unresolved ffqnn symbols when building its ncnn-only configuration. Do not repeat that build by merely toggling an environment variable: remove Qualcomm-only translation units/references at the source/build-system level, or use a backend that has no QNN dependency. Validate with an ARM64 link test.

The upstream ff-android release notes also document GPU-vs-CPU detector agreement checks because some mobile GPU drivers can return incorrect detections. Preserve this validation or default to CPU if GPU correctness cannot be demonstrated.

## Milestones
- M0: app scaffold, media import, 10-minute validation, CI debug build.
- M1: frame sampler and face detection; tests on real A32 footage.
- M2: persistent person tracking and per-person source assignment.
- M3: legally compatible ARM64 CPU inference backend, low-memory configuration.
- M4: incremental video processing, audio preservation and robust encoder fallback.
- M5: 10-minute memory/thermal/cancellation testing on SM-A325F.
- M6: signed release APK, checksum and install verification.
