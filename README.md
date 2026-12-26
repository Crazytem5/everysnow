# Every Snow (NeoForge 1.20.1)

Note: untested in game.

## Build
With JDK 17 or newer: run `gradlew.bat build` (Windows) or `./gradlew build`.
The jar lands in `build/libs/`. Put it in `mods/` (server AND every client).

No Java setup: upload this folder's contents to a new GitHub repo (keep the
`.github` folder), open the Actions tab, and download `everysnow-jar`.

## Use (needs cheats / op)
    /weather snow              snow everywhere, up to 8 layers
    /weather snow 1d           for one Minecraft day
    /weather snow 1d 3         same, max 3 layers
    /weather clear             stop

- Overworld only. Snow already on the ground stays in warm biomes after you stop.
- Layers build slowly: a few minutes per layer on average.
