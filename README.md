# Beacon Freedom 1.0.4 (Minecraft 26.3 / Fabric)

Removes vanilla airborne and underwater block-mining penalties while the player is within the effect volume of a working beacon.

## Behaviour

- Adjusts the final block-breaking progress used by vanilla block breaking.
- Removes the airborne mining-speed divisor while inside an active beacon's range.
- Removes the submerged-mining-speed penalty while underwater in beacon range.
- Leaves mining speed unchanged outside beacon range.
- Preserves tool speed, block hardness, mining efficiency, haste, fatigue, and other modifiers.
- Aqua Affinity needs no special correction: its submerged-mining-speed value is already 1.0.
- Requires a working beacon beam and a complete 1–4 layer pyramid.
- Uses vanilla beacon radii of 20 / 30 / 40 / 50 blocks and the vanilla vertical effect volume.
- Checks already-loaded chunks only and caches the range result briefly.

## Why this version changes the hook

Versions 1.0.2 and 1.0.3 changed the return value of Player#getDestroySpeed. This version instead hooks BlockBehaviour#getDestroyProgress, the final per-tick block-breaking progress calculation. That is the value used by the block-breaking calculation, so it avoids relying on downstream callers consuming the modified intermediate speed.

## Build

Requires Java 25 and the Minecraft 26.3 Fabric toolchain.

```bash
gradle build
```

The mod JAR is generated in `build/libs/`.

## Install

Install Fabric Loader and Fabric API for Minecraft 26.3, then place the built mod JAR in the `mods` folder.

For multiplayer, install the mod on both the server and each connecting client.

## Verification status

A successful GitHub Actions build confirms compilation and packaging only. It does not prove in-game behaviour. Test airborne mining, underwater mining with and without Aqua Affinity, obstructed beacon beams, and mining outside beacon range before treating this version as verified.
