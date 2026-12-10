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
- Translucent tapered rain ribbons, ballistic impact droplets, expanding ripple rings and connected organic wet-ground pools with moving specular highlights. Puddles dry gradually after showers.
- Broad Gaussian snow-drift deposits with near-white smoothed mounds, no internal tile-wall faces, terrain-edge-aware smoothing and matching singleplayer collision height; pressure compresses the snow underfoot. Snow collision is limited to singleplayer; multiplayer remains visual-only to avoid client/server movement disagreement.
- World Tweaks time presets and View Model first-person transforms.
- Shared animation clock and cosmetic particle features.
- Custom post-effect pipeline: bright-area extraction, horizontal/vertical blur, glow compositing and final blit. Enable **Bloom + Glow** in Render.
- Persistent settings in `config/nexora.json`, including enabled module states.

## Multiplayer compatibility and limitations

NEXORA's weather, wet-ground sheen, snowfall and other visual effects are rendered locally and do not send gameplay changes, packets or world edits to a server. Snow collision is deliberately disabled in multiplayer so it cannot desynchronize movement or affect server-authoritative gameplay. Cosmetic client mods are still subject to each server's own rules; no client can guarantee that every server permits every mod.

Snow cover remains visible while it naturally melts, even after snowfall stops. The wet-ground effect is a stylized reflective sheen with animated highlights, not a physically accurate screen-space reflection shader. A true reflection pass requires a dedicated render pipeline and GPU/backend testing.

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


## Interface refresh
- Rebuilt ClickGUI as a compact graphite / silver liquid-glass control deck with category counts, active-state badges, compact module cards, quick toggles and scrollable module browsing.
- Left-click toggles a module; right-click opens its settings surface. Existing weather, fog and visual-module behavior remains unchanged.
- Added focused settings surfaces for non-weather / non-visual modules: HUD scale/opacity and editor access, configurable combat ESP range/line weight, and independent crosshair size.
- Recomposed the main HUD with matching glass panels, silver status badges, a compact dynamic island, target health bar and coordinate chip.
- Unified Keystrokes and utility HUD panels with the same glass treatment.
- Updated HUD Studio and Appearance Studio to share the same visual language.
- HUD module presentation exposes global size / opacity and the existing per-element position, scale, visibility and color controls in HUD Studio. ESP range, ESP line weight and crosshair size are persisted in the client config.
