# Sort Tab By

Sort Tab By is a client-side Fabric mod for Minecraft Java Edition 1.21.11. It sorts the multiplayer player list by username (A–Z) by default, ignoring capitalization.

Open **Sort Tab By** from the pause menu or press **F8** during play. Choose Name (A–Z), Name (Z–A), Lowest Ping, or Original Order, then click **Done**. The setting is saved for future sessions. F8 can be changed in Minecraft's Controls menu.

Press **F9** during play to switch between your two most recently used tab modes. The default pair is **Name (A–Z)** and **Original Order**. Both modes are remembered between sessions. To change the shortcut, go to **Options → Controls → Key Binds → Multiplayer → Toggle Tab Sort Mode**.

## Install

Place the JAR in the instance's mods folder alongside Fabric API for Minecraft 1.21.11. The instance needs Fabric Loader 0.20.1 or later.

## Build and run

Use JDK 25 or newer for Gradle. The mod JAR targets Java 21.

- `./gradlew build` creates the mod JAR in `build/libs/`.
- `./gradlew runClient` launches an isolated development instance in `run/`. Its development account can test singleplayer and offline-mode multiplayer.
