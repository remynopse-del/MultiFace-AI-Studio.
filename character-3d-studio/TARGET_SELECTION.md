# Target selection and frame evidence

## User-confirmed subject
The target is the woman wearing the **plain bright-red one-piece swimsuit**, positioned on the left in the original clip. The striped-swimsuit woman is a separate person and must not be merged into this reconstruction.

## Source clip
- File: `stateofzenith - 6946256294156291330.mp4`
- Duration: 15.046 seconds
- Resolution: 576 × 1024
- Frame rate: 30 fps
- Prepared reference extraction: 150 frames at 10 fps, retaining original frame dimensions.

## Useful frame observations
- Early frames (around 0–2 seconds): clearest frontal face evidence for the plain-red subject, but strong lens flare obscures parts of the torso.
- Middle frames: the subject remains left of the striped-swimsuit person; overlap and glare make some body boundaries unreliable.
- Later frames (around 14–15 seconds): closer view of the red swimsuit and body, but the head/face is partly outside the frame.
- A selected keyframe contact sheet and left-subject region-of-interest crops are included in the local reference pack, not committed to this repository.

## Evidence and uncertainty rules
- Treat the original video pixels as primary evidence.
- Never use the striped-swimsuit person's face, hair, body, or clothing to fill gaps in the target.
- Do not claim exact unseen back anatomy or hidden proportions from this single camera angle.
- Mark occluded or glare-damaged regions as uncertain; any generated completion is an estimate.
- A separate verified face reference is still desirable before final face-texture work.

## Reconstruction route
1. Track and segment the plain-red subject consistently through the clip.
2. Estimate camera motion and per-frame body pose.
3. Fit a human body model using only reliable target observations.
4. Reconstruct clothing/appearance and preserve uncertainty for hidden surfaces.
5. Retopologize, rig, and export a GLB with animation clips.
6. Validate the GLB in the Android browser viewer.

## Compute constraint
The current local execution environment reports CPU-only PyTorch and no CUDA GPU. MultiPly's official instructions require a substantial research stack (including SAM, SMPL assets, PyTorch3D, Kaolin, TRACE and ViTPose preprocessing); its README reports training time of roughly 24 hours per person. This is not realistically executable in the current CPU-only session. A CUDA GPU environment is required for the intended reconstruction workflow.
