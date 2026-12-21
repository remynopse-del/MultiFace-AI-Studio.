# Val Spritefy — Android integration plan

## Purpose

Add a dedicated **Val Spritefy** workflow to MultiFace AI Studio. It converts a user-provided photo or video reference into a recognisable 2D pixel-art character and game-ready assets. The feature must preserve the subject's visible identity cues and clothing as closely as the selected art style allows; it must not claim that a generated view or animation is an exact photograph.

## Product requirements

1. **Import** — choose a photo or video from Android's photo picker; keep the original immutable.
2. **Subject isolation** — foreground/person segmentation with a manual erase/restore brush and edge refinement. Preserve hair, glasses, clothing edges and accessories.
3. **Identity reference** — create a private, per-project visual reference from the supplied image; retain face crop, body proportions, outfit colours and distinctive visible details. Never silently substitute a different face or outfit.
4. **Sprite styles** — pixel-art conversion with adjustable pixel size, palette size, dithering, outline, shading and nearest-neighbour preview/export. Include a deterministic mode that does not redraw the subject.
5. **AI redraw mode** — optional reference-guided generation for pose changes and missing views. Show the user that this is generative and may vary; retain the original reference and allow frame rejection/regeneration.
6. **Views** — front, back, left and right; optional 3/4 views. Do not fabricate a view as if it were captured from the original photo.
7. **Animation** — idle, walk, run, jump, crouch, attack, hurt and custom action. Support frame count, frame rate, loop and per-frame review.
8. **Cleanup** — enforce a true pixel grid, shared palette, crisp nearest-neighbour scaling, consistent canvas, common foot/pivot anchor and transparent alpha.
9. **Export** — individual transparent PNG frames, PNG sprite sheet, animated GIF/WebP preview, and a ZIP containing frames plus a JSON manifest (frame size, columns, rows, FPS, animation names, pivot).
10. **Download-first UX** — every completed job exposes clear Save/Share/Download actions. Do not force media previews into chat; app previews remain inside the app.
11. **Android-first** — ARM64, Android 13 baseline, low-memory mode for 4 GB devices. Heavy diffusion/animation inference is optional cloud/remote ComfyUI; local mode handles import, segmentation where supported, pixel conversion, palette and export.
12. **Privacy and rights** — explain when images leave the device; do not upload without user action. Process only media the user owns or is authorised to modify. No bypassing third-party safety or access controls.

## Recommended pipeline

`Photo/Video -> Subject Mask -> Identity Reference + Pose -> Style/Generation -> Pixel Grid Restore -> Shared Palette -> Alpha Cleanup -> Frame Alignment -> Sprite Sheet + Manifest -> ZIP`

### Local, deterministic path

- Use MediaPipe or an equivalent on-device person/pose model for segmentation and pose landmarks where the device supports it.
- Offer a manual mask editor as a fallback; segmentation must be reviewable.
- Use Pillow/OpenCV-style image operations for crop, palette quantisation, ordered/Floyd–Steinberg dithering, nearest-neighbour scaling, alpha cleanup and sheet packing.
- Use the same canvas and pivot for every frame. Never independently crop each animation frame.

### Optional AI path

- Use the existing ComfyUI fork as the workflow host, not as a mandatory dependency of the Android app.
- Reference-guided image editing/generation supplies alternate poses and views; a strict post-processing stage then restores the grid and palette.
- Make generation provider/model configurable. Keep model licences and required VRAM visible. A 24 GB GPU workflow is not suitable as a local Galaxy A32 requirement.
- If remote ComfyUI is unavailable, the deterministic path remains usable.

## Existing repositories to reuse or evaluate

### Already in the user's GitHub account

- `remynopse-del/MultiFace-AI-Studio.` — Android app host and build workflow; Galaxy A32 target.
- `remynopse-del/ComfyUI` — optional AI workflow engine.
- `remynopse-del/rembg` — candidate background-removal reference; evaluate model size and Android feasibility before adopting.
- `remynopse-del/mediapipe` and `remynopse-del/mmpose` — pose/landmark research; prefer a lightweight on-device option.
- `remynopse-del/Pixelorama`, `remynopse-del/LibreSprite` — pixel-art inspection/editing references.
- `remynopse-del/Pixelorama-MCP`, `remynopse-del/LibreSprite-MCP` — optional desktop/editor automation, not required on Android.
- `remynopse-del/AI-Video-Studio-Android`, `remynopse-del/ProPainter`, `remynopse-del/ExMR` — video/frame processing references; assess overlap before adding dependencies.

### External research candidates (not yet installed or vendored)

- [ComfyUI-PixelPipeline](https://github.com/PeaarLi/ComfyUI-PixelPipeline) — grid restoration, palette locking, alpha/background removal and sheet packing.
- [ComfyUI-SpriteSheetPack](https://github.com/UnlimitedEditing/ComfyUI-SpriteSheetPack) — shared palette, grid snapping, common pivots and sheet standardisation.
- [sprite-generator](https://github.com/envy-ai/sprite-generator) — reference image to four-direction character animations with web UI/CLI and ComfyUI.
- [comfyui-2d-character-pipeline](https://github.com/mor-o/comfyui-2d-character-pipeline) — layered animation workflows; documented 24 GB VRAM target makes it remote-only.
- [sprite-tools](https://github.com/trebeljahr/sprite-tools) — browser/CLI pixel processing and sprite-sheet utilities.
- [video2spritesheet](https://github.com/) — evaluate the user's fork already present in the account before choosing an upstream.
- [PixelArtUnpacker / Pixelorama tools](https://github.com/Orama-Interactive/Pixelorama) — editor workflow references.

## Free browser automation

TinyFish is not a required dependency. See [FREE_AUTOMATION_AND_DRIVE.md](FREE_AUTOMATION_AND_DRIVE.md) for free/open-source browser options, the safe Google Drive retrieval sequence, and the free-first Spritefy implementation order. The user's existing `remynopse-del/browser-use` fork is a candidate for optional AI-directed automation; Playwright is the deterministic default. Neither tool is required for core Android sprite conversion.

## Architecture proposal

Keep Android UI and business logic independent of inference providers:

- `SpritefyJob`: source URI, output settings, privacy mode, job status and errors.
- `SpritefyPipeline`: orchestration interface; local deterministic and remote ComfyUI implementations.
- `SubjectMasker`: model-backed mask plus manual correction.
- `IdentityReference`: project-scoped crops/metadata and reference image; no cloud identity database.
- `PixelArtProcessor`: grid, palette, dithering, outline, alpha and scale.
- `PoseAnimationGenerator`: optional AI/pose-guided frame generation.
- `SpriteSheetExporter`: PNG frames, sheet, preview and manifest ZIP.
- `ArtifactStore`: Android scoped storage / share sheet; deterministic filenames and cleanup.

## Acceptance tests

- Same source + same deterministic settings yields byte-identical output.
- Transparent PNG has real alpha, not a checkerboard baked into pixels.
- All frames have identical dimensions, shared palette and stable pivot.
- Background removal does not erase glasses, hair wisps or clothing openings without user review.
- Exported manifest exactly matches sheet geometry.
- App remains responsive and does not exceed the low-memory budget on the Galaxy A32; heavy AI tasks are clearly marked remote.
- A failed/blocked AI provider never destroys the source or prevents local conversion/export.

## Implementation status

This document is the design baseline only. The current repository contains a source ZIP and an Android build workflow, but the README records a native linker failure involving unresolved `ffqnn::` references in the A32 NCNN-only build. Before changing application code, inspect the source archive and fix the build configuration independently. No feature is considered implemented until it is built and tested on the target phone.


## Source archive audit

The retrieved Android source archive has been integrity-checked and reviewed. See [SOURCE_ARCHIVE_AUDIT.md](SOURCE_ARCHIVE_AUDIT.md) for its actual contents, reusable Android patterns, build constraints, and licensing cautions. The archive is FaceFusion-derived Android code, not a Spritefy implementation; use it as an integration reference only.
