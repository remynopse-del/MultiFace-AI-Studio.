# MultiFace AI Studio v2

Independent clean Android application in this repository. The legacy project remains untouched.

## Product
- Import a replacement portrait and a target video (maximum duration: 10 minutes).
- Support single-face replacement and multiple people in one video, each mapped to a selected source portrait.
- Preview identities and assignments before processing.
- Preserve source audio, expose progress and cancellation, and export through Android APIs.
- Default to on-device processing and require authorization from depicted people.

## Device target
Samsung Galaxy A32 SM-A325F, Android 13, 4 GB RAM, MediaTek Helio G80, Mali-G52, ARM64. CPU/NEON is the required inference fallback. Qualcomm QNN/Hexagon is not assumed. Vulkan is optional and must pass correctness checks against CPU.

## Current status
Milestone 0: independent Android project scaffold, import/duration-validation UI, and CI build. Face detection, stable identity tracking, model inference, video compositor/encoder, audio muxing and device performance tests are not implemented yet. Do not describe this scaffold as a working face-swap engine or installable release until CI and device validation pass.

## Engineering guardrails
- Stream video frames through bounded queues; never load a full 10-minute video into memory.
- Detect and track stable identities using embeddings and motion/IoU; never assume detector ordering is stable.
- Probe codec limits on-device; report scaling/transcode decisions instead of blank codec errors.
- Keep native code optional behind a narrow JNI interface, with CPU fallback and diagnostics.
- Pin build tool versions; run CI on pushes and pull requests.
- Audit every upstream source and model licence before copying, bundling or redistributing.

See docs/ENGINE_PLAN.md.
