# ZoneRes (Fabric)
Zone-based render resolution: centre 1080p, then 720p, 480p, and 240p outside the large box.

Targets: 1.21.x (1.21.1, 1.21.2...) and 26.x (26.1, 26.2, 26.3...).

## Setup
1. Generate a base project at https://fabricmc.net/develop/template for each version family.
2. Copy `src/` from this repo into it.
3. `./gradlew build`

## Status
- [x] Zone layout maths + config
- [x] Fixed render-scale maths (default 710p) + mouse conversion
- [x] Fixed-scale hook for 1.21 - 1.21.4 (UNTESTED in game)
- [ ] Hook for 1.21.5 - 1.21.11
- [ ] Hook for 26.x
- [x] HUD/GUI at real resolution when a world is open (UNTESTED)
- [ ] 4-box ZONES mode (needs several world passes per frame; after FIXED mode is confirmed working)
- [ ] Render hook for 1.21.x
- [ ] Render hook for 26.x
- [ ] Soft-edge composite shader
- [ ] Config screen

## Config
`config/zoneres.properties` is created on first launch: `enabled`, `fixedHeight` (default 710), `nativeGui` (true), `filter` (linear/nearest).
