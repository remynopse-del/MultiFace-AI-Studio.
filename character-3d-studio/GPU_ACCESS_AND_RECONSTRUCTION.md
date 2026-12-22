# GPU access and reconstruction runbook

## Important limitation

I cannot independently allocate a GPU in your Google, Kaggle, or cloud account, or keep a remote GPU session alive without your account authorization. No paid compute has been started. Do not put API keys, passwords, or access tokens in this repository or chat.

## Fastest practical route: SAM 2 video segmentation on Colab

Use this existing video-segmentation notebook as the first GPU workload:
- [Roboflow SAM 2 video-segmentation notebook](https://colab.research.google.com/github/roboflow-ai/notebooks/blob/main/notebooks/how-to-segment-videos-with-sam-2.ipynb)
- [Notebook source and other computer-vision notebooks](https://github.com/roboflow/notebooks)

This is a better first step than attempting MultiPly immediately: isolate and track the correct woman before starting the much heavier 3D reconstruction.

### Start the GPU session

1. Open the Colab notebook link above and sign in.
2. Save a copy to your Google Drive.
3. Choose **Runtime → Change runtime type → T4 GPU** (or the GPU option actually offered).
4. Run this diagnostic cell before installing or running the model:

```python
import torch
print("PyTorch:", torch.__version__)
print("CUDA available:", torch.cuda.is_available())
if torch.cuda.is_available():
    p = torch.cuda.get_device_properties(0)
    print("GPU:", p.name)
    print("VRAM GB:", round(p.total_memory / 1024**3, 1))
else:
    print("No GPU assigned. Try again later or use Kaggle.")
```

5. Upload `plain_red_reference_pack.zip` to the notebook session, or place it in Drive and mount Drive.
6. Use the original video or extracted frames as the input. Select the **left-side woman in the solid red one-piece** in an early clear frame. Do not select the striped-swimsuit woman.
7. Propagate the mask through the clip. Review frames around overlap, glare and occlusion; correct the prompt if the mask drifts.
8. Export binary masks and overlay previews. Save them to Drive before the session ends.

Official Colab information: https://research.google.com/colaboratory/faq.html

Free Colab GPU access is variable and not guaranteed. Free sessions are time-limited; treat this as an interactive notebook workload and save results frequently.

## Alternative: Kaggle Notebooks

1. Open https://www.kaggle.com/code and create a notebook.
2. In Notebook settings, set Accelerator to GPU.
3. Verify the assigned device with:

```python
import torch
print(torch.cuda.is_available())
if torch.cuda.is_available():
    print(torch.cuda.get_device_name(0))
```

4. Add the reference ZIP as a private dataset or upload it to the notebook working session.
5. Save masks, crops, logs and model outputs as notebook outputs before the session ends.

Official guide: https://www.kaggle.com/docs/notebooks

## Reconstruction order

1. **GPU check** — record GPU model, VRAM, CUDA and PyTorch versions.
2. **Target segmentation** — use SAM 2 video propagation with the plain-red woman selected in an initial frame. Inspect masks around occlusions and glare; correct prompts when tracking drifts.
3. **Pose and shape estimation** — run a compatible pose/SMPL-X pipeline on selected frames.
4. **Multi-frame reconstruction** — evaluate MultiPly only after dependencies and licensed model assets are available. It is a research pipeline with substantial setup and compute needs, not a one-click notebook.
5. **Clothed surface refinement** — evaluate ECON on selected clean frames; check its license and model-asset terms before any commercial use.
6. **Rig, animation and GLB** — create a consistent rig, test neutral/turn/walk clips, export GLB, then test in the Android viewer.

## Repositories

- SAM 2: https://github.com/facebookresearch/sam2
- MultiPly: https://github.com/eth-ait/MultiPly
- ECON: https://github.com/YuliangXiu/ECON

## Quality and provenance rules

- The target is the woman in the solid red one-piece swimsuit on the left of the source video.
- Do not mix pixels, face details or body geometry from the woman in the striped swimsuit.
- Do not invent obscured anatomy or facial details. Mark uncertain areas and prefer conservative reconstruction.
- Preserve original source frames and keep segmentation masks as separate files.
- The current Android viewer is only a viewer; it does not create a 3D model by itself.
