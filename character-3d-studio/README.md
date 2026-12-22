# Character 3D Studio

A lightweight, phone-friendly browser viewer for rigged GLB character models.

## Open on Android
1. Open the deployed GitHub Pages URL in Chrome.
2. Tap **Choose GLB model** and select a `.glb` file from Downloads.
3. Drag/rotate with one finger and pinch to zoom.
4. Choose an embedded animation and press Play.

The viewer runs the selected GLB locally in the browser. It does not upload the model.

## Model requirements
- Preferred format: binary glTF `.glb`.
- Embed textures in the GLB.
- For animation controls, include one or more glTF animation clips.
- A rigged humanoid model is required for skeletal character animation.

## Current status
This is the viewing and playback shell, not the reconstructed person. The model is intentionally not fabricated: the original video and face reference must be available to create and validate the identity-preserving mesh. The reconstruction output will be added here when generated.

## Technology
Google `<model-viewer>` web component, using its mobile camera controls and glTF animation playback.
