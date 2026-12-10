# NEXORA VISUALS

A monochrome visual client for Minecraft 1.21.11, built on Fabric with a custom rounded UI layer and modular client-side visuals.

## Current foundation

- Java 21 / Fabric Loader 0.18.4 / Fabric API 0.141.x
- Right Shift opens the NEXORA menu
- Category-based monochrome click GUI with rounded surfaces and custom toggle controls
- Persistent settings in `config/nexora.json`
- HUD watermark and Dynamic Island-style FPS pill
- Optional coordinates panel
- Target Info card with live entity name and health
- Minimal crosshair Target ESP brackets for the entity currently under the crosshair
- Client-only ChamParticles and ambient snowfall effects
- GitHub Actions build verification

## Design

The interface follows a restrained black / graphite / white direction. The UI drawing helper builds rounded surfaces from scanline fills; it does not depend on Minecraft's vanilla button widgets.

## Build

Requires Java 21.

```powershell
gradle build
```

Or, after adding the Gradle wrapper:

```powershell
.\gradlew.bat build
```

## Roadmap

The following are planned and are not yet complete: projected world-space ESP for multiple entities, weather mode selection and full world-weather overrides, expanded World Tweaks, View Model controls, a dedicated shader/post-processing pipeline (blur, bloom and glow), a bundled custom font, and synchronized UI animations.

NEXORA avoids presenting unfinished controls as implemented functionality. Each roadmap feature will be added against the exact 1.21.11 APIs and verified by CI.

## License

All rights reserved unless a license is added by the repository owner.
