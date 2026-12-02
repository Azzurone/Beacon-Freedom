# Beacon Freedom 1.0.4 (Minecraft 26.3 / Fabric)

Removes the vanilla airborne and underwater block-mining penalties while the player is inside the effect volume of an active beacon.

## Implementation

- Uses the same `@ModifyConstant` strategy as the supplied No Air Mining Penalty mod for the airborne divisor.
- Targets Minecraft 26.3's `Player#getDestroySpeed` method and changes its airborne divisor from 5 to 1 only inside beacon range.
- Corrects the submerged-mining-speed attribute multiplier at method return, only when the player's eyes are in water and they are inside beacon range.
- Checks the beacon pyramid and unobstructed beam from world blocks.
- Does not use `BeaconBlockEntity#getBeamSections()` as a range flag: in Minecraft 26.3, that method returns an empty list whenever the entity's `levels` field is zero, and that field is not restored by the block entity's `loadAdditional` method from the saved "Levels" value.
- Uses vanilla's own beacon effect AABB and radii (20 / 30 / 40 / 50 blocks).
- Scans already-loaded chunks only.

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

A successful build confirms compilation and packaging only. It does not prove in-game behaviour. Test airborne mining, underwater mining with and without Aqua Affinity, obstructed beacon beams, and mining outside beacon range before treating this version as verified.
