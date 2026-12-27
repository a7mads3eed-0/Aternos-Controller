# Aternos Controller

A client-side Fabric mod for Minecraft Java 26.2.

## Version 0.3.0
- Open the in-game panel with **O**.
- Add, save, copy, and remove multiple server addresses.
- Ping saved Java servers using the Minecraft status protocol.
- Show online/offline status, player count, server version, and latency when supplied by the server.
- Check all saved servers without freezing the game.
- Open the official Aternos server dashboard.

## Install
1. Use Minecraft Java 26.2 with a compatible Fabric Loader and Fabric API.
2. Put the built mod JAR in the instance's `mods` folder.
3. Launch the game and press **O**.

## Important limitations
This is a client-side server-list and status helper. Aternos start/stop actions remain on the official Aternos website; the mod does not automate account access, store passwords, or use cookies. A server may appear unreachable because it is sleeping, blocked, or not accepting status pings.

## Build
Requires Java 25, Gradle 9.7.1, and Fabric Loom. GitHub Actions uploads the built JAR as an artifact.


## Build troubleshooting
GitHub Actions saves the Gradle console output as the `Aternos-Controller-Build-Logs` artifact, including when compilation fails.

Build workflow revision: diagnostic logging enabled for the v0.3.0 pipeline.
