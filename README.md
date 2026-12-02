# Beacon Freedom (Minecraft 26.3 / Fabric)

A Fabric mod that removes the vanilla airborne and underwater block-mining speed penalties while a player is within an active beacon's range.

## Behaviour

- Beacon pyramid levels map to radii of 20 / 30 / 40 / 50 blocks.
- Checks horizontal coverage and requires the player to be at or above the beacon.
- Only beacons reporting a complete pyramid are considered.
- Outside beacon range, vanilla mining behaviour is unchanged.
- Aqua Affinity is respected; it does not receive an extra underwater multiplier.
- No Haste, potion effects, economy, or changes to beacon effects are added.

## Build

The project targets Minecraft 26.3 and Java 25.

```bash
gradle build
```

The JAR should be produced in `build/libs/`.

## Install

Install Fabric Loader and Fabric API for Minecraft 26.3, then place the built JAR in the `mods` folder.

**Multiplayer:** Install this mod on both the server and each connecting client.

## Development status

This is an initial source drop. It has **not yet been compiled or tested in a live Minecraft 26.3 instance**. The first CI build will check dependency and compiler compatibility; runtime testing is still required.
