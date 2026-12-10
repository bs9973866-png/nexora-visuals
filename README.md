# NEXRA VISUALS

An original purple-themed Minecraft 1.21.11 client built on Fabric and Java 21. The target identity is violet and lavender throughout the main menu, Click GUI, HUD, cosmetics, events, utilities, visuals, configuration and markers.

## Brand system

- Product name: **NEXRA VISUALS**
- Primary palette: violet, purple and lavender.
- Theme source: `dev.nexora.client.theme.NexraTheme`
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

The existing client foundation includes Fabric client initialization, a category-based Click GUI, HUD editor, appearance screen, HUD overlay, weather presets, world ESP, particles and a post-processing pipeline.

The violet brand foundation has been added in `NexraTheme`. Existing legacy implementation is not yet a completed Nexra redesign; each screen and feature still requires integration with the shared theme and functional QA.

## Controls

- **Right Shift** — open Click GUI.
- **F8** — open HUD Editor.
- **F9** — open Appearance settings.
- **F10** — cycle weather quality.
- **Left click** a feature — enable or disable it.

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
