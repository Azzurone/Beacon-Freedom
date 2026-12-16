# Beacon Freedom

Beacon Freedom is a Fabric mod that expands the usefulness of beacons for Survival building.

## Features

### Beacon-assisted mining
- Removes vanilla airborne and underwater mining speed penalties while inside an active beacon's effect area.
- Recognizes complete beacon pyramid levels and the beacon's beam obstruction rules.
- Keeps normal vanilla mining behaviour outside beacon range.
- Respects Aqua Affinity through the vanilla submerged-mining attribute path.

### Beacon Flight
- Adds a configurable **Toggle Beacon Flight** key mapping (default: **G**).
- Grants Creative-style flight while the player remains in Survival mode and within the effect area of an active, fully completed four-layer beacon.
- Requires the full 4-layer pyramid; partial pyramids do not qualify.
- Multiple beacon ranges naturally overlap: any qualifying maxed beacon can sustain flight.
- When the player leaves all qualifying ranges, a warning starts a 3-second grace period.
- Returning to range during the grace period cancels the countdown.
- If the player does not return, flight permission is revoked and vanilla falling/fall damage apply.
- Flight state is server-authoritative and cleared on disconnect, death, or leaving Survival mode.

## Requirements

- Minecraft 26.3
- Fabric Loader 0.19.5+
- Fabric API
- Java 25+

## Multiplayer

Install Beacon Freedom on both the server and the client. Flight eligibility and revocation are validated by the server.

## Build

Run:

```bash
./gradlew build
```

The output JAR is in `build/libs/`.

## Notes

The uploaded 1.0.5 source archive did not include the Gradle wrapper or Gradle project files. The repository's existing Gradle project configuration is retained for this feature branch. Runtime testing is still required before publishing.
