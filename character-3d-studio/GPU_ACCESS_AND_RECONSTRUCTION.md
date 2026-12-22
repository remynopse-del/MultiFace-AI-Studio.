# GPU access and reconstruction runbook

## Important limitation

The ChatGPT workspace cannot reserve a GPU in your Google, Kaggle, or cloud account, and it cannot keep a remote GPU session alive without your account authorization. Do not put API keys, passwords, or access tokens in this repository or chat.

## Recommended route: Google Colab (free, when available)

1. Open https://colab.research.google.com/ on Android or desktop and sign in.
2. Create a new notebook.
3. Choose **Runtime → Change runtime type → T4 GPU** (the available accelerator may differ).
4. Run this diagnostic cell:

```python
import torch, subprocess
print("PyTorch:", torch.__version__)
print("CUDA available:", torch.cuda.is_available())
if torch.cuda.is_available():
    print("GPU:", torch.cuda.get_device_name(0))
    print("VRAM GB:", round(torch.cuda.get_device_properties(0).total_memory / 1024**3, 1))
else:
    print("No GPU assigned. Reconnect or try later.")
```

5. Upload `plain_red_reference_pack.zip` to the notebook session or mount your Google Drive and place the ZIP there.
6. Keep the session interactive and use it for notebook-based ML work. Free Colab resources are variable, not guaranteed, and sessions may terminate; save outputs to Drive frequently.

Official information: https://research.google.com/colaboratory/faq.html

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
