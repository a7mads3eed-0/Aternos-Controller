# Aternos Controller

A client-side Fabric mod for Minecraft Java 26.2.

## Version 0.3.1
- Open the in-game panel with **O**.
- Add, save, copy, and remove multiple server addresses.
- Scroll through long server lists instead of hiding servers below the screen.
- Ping saved Java servers using the Minecraft status protocol.
- Show online/offline status, player count, server version, and latency when supplied by the server.
- Check all saved servers without freezing the game.
- Open the official Aternos dashboard from the main panel or beside a saved server.

## Install
1. Use Minecraft Java 26.2 with a compatible Fabric Loader and Fabric API.
2. Put the built mod JAR in the instance's `mods` folder.
3. Launch the game and press **O**.

## Important limitations
This is a client-side server-list and status helper. Aternos start/stop actions remain on the official Aternos website; the mod does not automate account access, store passwords, or use cookies. A server may appear unreachable because it is sleeping, blocked, or not accepting status pings. The **Manage** button opens the official Aternos dashboard; it does not start or stop the server automatically.

## Build
Requires Java 25, Gradle 9.7.1, and Fabric Loom. GitHub Actions uploads the built JAR as an artifact.
