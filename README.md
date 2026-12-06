# ZoneRes (Fabric)
Zone-based render resolution: centre 1080p, then 720p, 480p, and 240p outside the large box.

Targets: 1.21.x (1.21.1, 1.21.2...) and 26.x (26.1, 26.2, 26.3...).

## Setup
1. Generate a base project at https://fabricmc.net/develop/template for each version family.
2. Copy `src/` from this repo into it.
3. `./gradlew build`

## Status
- [x] Zone layout maths + config
- [ ] Render hook for 1.21.x
- [ ] Render hook for 26.x
- [ ] Soft-edge composite shader
- [ ] Config screen
