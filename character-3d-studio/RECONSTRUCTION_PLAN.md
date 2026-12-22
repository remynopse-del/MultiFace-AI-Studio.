# Reconstruction plan — same woman in red

## Source-of-truth hierarchy
1. Original video frames and the supplied face reference.
2. Reviewed, high-quality crops from the original footage.
3. Existing enhanced front/side/back reference renders as secondary visual guidance only.
4. AI-generated missing surfaces are estimates and must never be described as measured facts.

## Planned pipeline
1. **Recover inputs:** original video, face reference, extracted frame set, and selected reference pack.
2. **Frame selection:** remove blurred/occluded frames; retain front, side, rear, and three-quarter views with minimal pose change.
3. **Person isolation:** use the existing Grounded-SAM-2/SAM2 tracking work to isolate the target consistently across frames.
4. **Body/pose evidence:** use MMPose and the existing video-to-body reconstruction experiments to estimate camera motion, pose, and proportions.
5. **Human mesh:** evaluate human-specific reconstruction (ECON / MultiPly / SMPL-X-compatible video reconstruction). Do not use an object-only image-to-3D model as the final human reconstruction method.
6. **Face and texture:** use the face reference to guide identity details; preserve source evidence and label any generated texture regions.
7. **Retopology and rig:** create a clean deformable mesh, humanoid skeleton, skin weights, and corrective fixes.
8. **Animation:** start with idle, walk, turn, and a simple test motion; validate deformation at shoulders, hips, knees, and elbows.
9. **Export:** GLB with embedded textures, skeleton, and animation clips.
10. **Phone QA:** load the GLB in this viewer on Android Chrome; check file size, load time, touch controls, and animation playback.

## Important limitations
- A single image cannot establish unseen anatomy or a true back view.
- A 2D generated turnaround is not ground truth geometry.
- Video reconstruction quality depends on camera movement, occlusion, lighting, and visible body coverage.
- The final mesh must be visually reviewed before claiming likeness or anatomical accuracy.

## Current input availability
The previous work log records 449 extracted frames at 576×1024 and a face-reference-enhanced image plus full-body review assets. Those artifacts are not currently present as attached files in this working session. Reattach the original source video and face reference (or upload the prior selected-reference ZIP) to begin the actual reconstruction run. Do not substitute unrelated character sheets from other projects.
