# Sort Tab By

Sort Tab By is a client-side Fabric mod for Minecraft Java Edition 1.21.11. It sorts the multiplayer player list by username (A–Z) by default, ignoring capitalization.

Press **F8** during play to switch immediately between your two most recently used tab modes. **F9** also toggles the sort mode. The default pair is **A–Z** and **Original**. Both modes are remembered between sessions. You can rebind either shortcut under **Options → Controls → Key Binds → Multiplayer**.

With Mod Menu installed, open **Mods → Sort Tab By → Configure** to access its WalksyLib settings. **Sort Order** offers A–Z, Z–A, Ping (lowest first), Original (vanilla order), Combined, and Closest. Turn on **Show Indicator** to display the active mode in the top-left corner of the in-game HUD.

- **Combined** keeps the first player in the vanilla list at the top, then shows your name, then sorts the remaining players A–Z. If you're already first in the vanilla list, you stay at the top.
- **Closest** sorts other players whose positions your client knows by distance, nearest first. Ties are alphabetical. Your entry and players with unknown positions follow in A–Z order.

## Install

Place the JAR in the instance's mods folder alongside Fabric API and [WalksyLib 2.0.10](https://modrinth.com/mod/walksylib/version/EsSAFTwv) for Minecraft 1.21.11. The instance needs Fabric Loader 0.20.1 or later.

## Build and run

Use JDK 25 or newer for Gradle. The mod JAR targets Java 21.

- `./gradlew build` creates the mod JAR in `build/libs/`.
- `./gradlew runClient` launches an isolated development instance in `run/`. Its development account can test singleplayer and offline-mode multiplayer.
