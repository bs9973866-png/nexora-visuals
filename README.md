# NEXORA VISUALS

A monochrome visual client for Minecraft 1.21.11, built on Fabric and Java 21. NEXORA's visual identity is restrained graphite, soft white typography, rounded compact surfaces and subtle motion — not a rainbow or high-noise interface.

## Controls

- **Right Shift** — open the NEXORA Click GUI.
- **F8** — open the HUD Editor.
- **F9** — open Appearance settings.
- **F10** — cycle weather quality: Performance, Balanced, Cinematic.
- **Left click** a feature — enable or disable it.
- **Right click** Weather / Fog / World Tweaks / Swing Animation — cycle its preset.
- **Mouse wheel** over the module list — scroll modules; elsewhere — change GUI scale.

## Visual direction

- Monochrome graphite surfaces with silver/white accents.
- Compact, aligned HUD widgets: watermark, FPS/ping island, clock, keystrokes, armor, potion status and optional target/coordinate panels.
- Shared typography, spacing, corner treatment and low-contrast borders across Click GUI, HUD and notifications.
- Motion is used as feedback, not decoration; optional motion reduction remains available.

## Implemented

- Category-based Click GUI with rounded graphite surfaces, background dimming, module state indicators, enabled-only filtering and category-wide toggles.
- Custom NEXORA bitmap font used by interface branding and HUD elements.
- HUD watermark, Dynamic Island-style FPS/ping pill, clock, keystrokes, armor and potion status, plus optional coordinates and target info.
- HUD Editor with drag positioning, per-element scale/opacity/color/visibility and keyboard nudging.
- Animated action notifications with a subtle UI click sound.
- Weather quality presets that adjust particle density and optimization budgets.
- 3D Target ESP using world-space entity bounding boxes through the 1.21.11 gizmo collector.
- Client-side Weather presets: Clear, Rain, Snow, Storm and Blizzard.
- Rain surface effects with wet patches, animated highlights, impact splashes and ripple rings.
- Snow drift accumulation with overlapping deposits, softened banks and client-side collision support.
- World Tweaks time presets and View Model first-person transforms.
- Shared animation clock and cosmetic particle features.
- Custom post-effect pipeline: bright-area extraction, horizontal/vertical blur, glow compositing and final blit. Enable **Bloom + Glow** in Render.
- Persistent settings in `config/nexora.json`, including enabled module states.

## Important limitations

Weather and time presets change local client world properties. In multiplayer, the server may override those values; these options do not alter server weather or world time. Snow is a client-side particle effect. The post-effect pipeline should still be tested in-game on the target GPU/driver; shader availability and performance vary by graphics backend.

## Build

Requires Java 21.

```powershell
gradle build
```

Or, after adding the Gradle wrapper:

```powershell
.\gradlew.bat build
```

## License

All rights reserved unless a license is added by the repository owner.
