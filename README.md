# NEXRA VISUALS

An original purple-themed Minecraft 1.21.11 client built on Fabric and Java 21. The target identity is violet and lavender throughout the main menu, Click GUI, HUD, cosmetics, events, utilities, visuals, configuration and markers.

## Brand system

- Product name: **NEXRA VISUALS**
- Primary palette: violet, purple and lavender.
- Theme source: `dev.nexora.client.theme.NexraTheme`
- Original vector mark: `assets/nexra/textures/brand/nexra-mark.svg`
- Fabric/mod icon: `assets/nexra/icon.png`
- Original 64×32 cape texture: `assets/nexra/textures/cape/nexra_cape.png`
- Shared in-game monogram renderer: `dev.nexora.client.theme.NexraBrand`
- Persistent waypoint commands and HUD list: `/nexra marker add <name>`, `/nexra marker remove <name>`, `/nexra marker list`, `/nexra marker clear`
- Module states are saved in `config/nexra.json`; old `nexora.json` settings migrate automatically.
- The theme centralizes ARGB colors and brand labels for UI components.

## Planned rebuild scope

The following systems are part of the Nexra product specification and must be implemented and verified as independent Nexra systems:

- Main Menu and pause screen
- Click GUI and module settings
- HUD and HUD editor
- Nexra custom cape
- Events dashboard and event data providers
- Cosmetics catalogue and model rendering
- Utilities
- Visual modules
- Configuration and profiles
- World markers

## Current implementation

The existing client foundation includes Fabric client initialization, a category-based Click GUI, HUD editor, appearance screen, HUD overlay, weather presets, world ESP, particles and a post-processing pipeline. The NEXRA mark is now used in the Click GUI, HUD watermark, notifications, appearance studio, HUD editor, main menu and pause menu. The `Косметика` category contains `Nexra Name Tags` and `Nexra Cape`. The `Nexra Markers` module adds persistent local waypoints: use `/nexra marker add <name>` at a location, `/nexra marker remove <name>`, `/nexra marker list`, or `/nexra marker clear`. Up to five same-dimension markers are shown with live distances.

The latest GitHub Actions build completed successfully, including Java compilation and JAR packaging. In-game behavior still requires a Minecraft 1.21.11 client smoke test; compilation alone does not prove that every mixin and render path behaves correctly. The full rebuild remains in progress.

## Controls

- **Right Shift** — open Click GUI.
- **F8** — open HUD Editor.
- **F9** — open Appearance settings.
- **F10** — cycle weather quality.
- **Left click** a feature — enable or disable it.
- In the Click GUI under **Косметика**, enable `Nexra Cape` and `Nexra Name Tags`.
- `/nexra marker add <name>` saves a waypoint at your current position.
- `/nexra marker remove <name>`, `/nexra marker list`, and `/nexra marker clear` manage saved waypoints.

## Build

Requires Java 21.

```powershell
gradle build
```

Or use the Gradle wrapper:

```powershell
.\gradlew.bat build
```

## Licensing and provenance

This repository's implementation is maintained as a Nexra project. Third-party source code, textures, fonts, models and cosmetic assets are not imported unless their reuse rights are confirmed. Similar functionality is implemented independently.
