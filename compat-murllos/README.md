# Beacon Freedom: Murllo's Beacons Compat

Optional integration addon for **Beacon Freedom 1.0.5+** and **Murllo's Beacons 1.2.7+**.

## Runtime behaviour

- The addon declares both mods as required dependencies. Fabric Loader will not load this addon unless both are installed.
- The original Beacon Freedom mod remains independent and does not gain a Murllo's Beacons dependency.
- Murllo beacon checks use Murllo's own active radius and beam-active state.
- Paused or inactive Murllo beacons do not grant Beacon Freedom coverage.
- Vanilla Beacon Freedom behaviour remains unchanged.

## Build

Use Java 25 and Gradle with Fabric Loom.

Place these two compile-time JARs in this project's `libs/` directory before building:

- `beacon-freedom-1.0.5.jar`
- `murllos-beacon-1.2.7.jar`

They are compile-only references and are **not bundled** in the compatibility JAR. Users still install the original mods separately.

Run:

```bash
gradle build
```

The output JAR is in `build/libs/`.

## Compatibility target

Minecraft 26.3 · Fabric Loader 0.20.1+ · Java 25 · Murllo's Beacons 1.2.7+
