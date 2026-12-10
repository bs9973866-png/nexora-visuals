# NEXORA VISUALS

A monochrome, glass-inspired visual client for Minecraft, built with Fabric and a custom rendering/UI layer.

## Design direction

- Minimal black, white and graphite interface
- Rounded glass panels and restrained visual effects
- Custom HUD and Dynamic Island-style status pill
- Independent feature/module architecture
- Custom shader pipeline, with graceful fallbacks when an effect is unavailable

## Development

This repository targets Minecraft 1.21.11, Java 21, Fabric Loader 0.18.4 and Fabric API 0.141.1.

### Build

```powershell
.gradlew.bat build
```

If the Gradle wrapper has not yet been generated, use an installed Gradle 9.9.3:

```powershell
gradle build
```

## Current implementation

The initial foundation establishes the Fabric client entrypoint, module registry, persistent client configuration, keybind-driven click GUI, and a restrained HUD. Rendering effects and game integrations are implemented incrementally against the target Minecraft/Fabric API rather than represented by nonfunctional menu toggles.

## License

All rights reserved unless a license is added by the repository owner.
