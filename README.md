# Beacon Freedom 1.0.3 (Minecraft 26.3 / Fabric)

Removes vanilla airborne and underwater block-mining speed penalties while the player is within the range of a working beacon.

## Behaviour

- Removes the airborne mining-speed divisor while inside beacon range.
- Removes the submerged-mining-speed penalty while underwater in beacon range.
- Leaves mining speed unchanged outside beacon range.
- Keeps the other mining-speed calculations, including tool speed and block-breaking-speed modifiers.
- Aqua Affinity needs no special multiplier: its submerged mining-speed value is already 1.0.
- Requires a loaded beacon with a non-empty beam and a complete 1–4 layer pyramid.
- Uses vanilla horizontal radii of 20 / 30 / 40 / 50 blocks.
- Checks only already-loaded chunks and caches the result briefly.

## Build

Requires Java 25 and the Minecraft 26.3 Fabric toolchain.

```bash
gradle build
```

The mod JAR is generated in `build/libs/`.

## Install

Install Fabric Loader and Fabric API for Minecraft 26.3, then place the built mod JAR in the `mods` folder.

For multiplayer, install the mod on both the server and each connecting client.

## Verification

The GitHub Actions build checks compilation and packages the JAR. A successful build does not replace in-game testing. Test airborne mining, underwater mining with and without Aqua Affinity, beacon beam obstruction, and mining outside beacon range before treating the release as fully verified.
