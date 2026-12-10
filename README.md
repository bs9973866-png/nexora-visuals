# NEXORA VISUALS

A monochrome visual client for Minecraft 1.21.11, built on Fabric and Java 21. NEXORA uses a rounded black/graphite interface, its own bitmap typeface, world-space ESP and a multi-pass post-processing pipeline.

## Controls

- **Right Shift** — open the NEXORA Click GUI.
- **Left click** a feature — enable or disable it.
- **Right click** Weather / World Tweaks / View Model — cycle the available preset.

## Implemented

- Category-based monochrome Click GUI with rounded surfaces and background blur.
- Custom NEXORA bitmap font used by the interface branding and HUD watermark.
- HUD watermark, Dynamic Island-style FPS pill, coordinates option and Target Info card.
- **3D Target ESP** using world-space entity bounding boxes through the 1.21.11 gizmo collector. The standard path is depth-tested, so terrain can occlude boxes. The renderer scans living entities within 48 blocks.
- Client-side Weather presets: Clear, Rain and Snow.
- World Tweaks time presets: Day, Sunset, Night and Moonlit.
- View Model first-person item transforms with Default, Compact, Low and Wide presets.
- Shared animation clock, used by the pulsing Dynamic Island status indicator.
- ChamParticles cosmetic particle feature.
- Custom post-effect pipeline: bright-area extraction, horizontal and vertical blur passes, glow compositing and a final blit to the main framebuffer. Enable **Bloom + Glow** in Render.
- Persistent base settings in config/nexora.json.

## Important limitations

Weather and time presets change local client world properties. In multiplayer, the server may override those values; these options do not alter server weather or world time. Snow is a client-side particle effect. The current World Tweaks implementation controls time presets and is not a full environment editor.

The post-effect pipeline is compiled and registered as a Minecraft post effect, but should still be tested in-game on the target GPU/driver. Shader availability and performance can vary by graphics backend.

## Build

Requires Java 21.

```powershell
gradle build
```

Or, after adding the Gradle wrapper:

```powershell
.\gradlew.bat build
```

GitHub Actions runs the same Gradle build on pushes to main.

## License

All rights reserved unless a license is added by the repository owner.
