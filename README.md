# Human Client

An original Meteor-inspired, client-side Fabric mod for **Minecraft Java 26.3**. It provides a small module framework, persistent settings, key bindings, an in-game module/settings screen, and an optional Auto Combat assistant with reaction delay, aim smoothing, range checks, line-of-sight checks, and attack cooldowns.

> Auto Combat is disabled by default. Use automation only in single-player, a private test world, or a server where it is explicitly allowed. The mod uses Minecraft's normal attack path and does not bypass server validation or guarantee kills.

## Requirements

- Minecraft Java Edition **26.3**
- Fabric Loader **0.20.1** or newer compatible with 26.3
- Fabric API **0.170.0+26.3**
- Java **25** to build; the Minecraft launcher supplies Java for playing

## Build

```bash
# JDK 25 must be installed and selected
./gradlew clean build
```

The mod JAR is written to `build/libs/`. Unit tests run as part of `build`.

## Install and launch

1. Install Fabric for Minecraft 26.3 using the official Fabric installer.
2. Put the built JAR and the matching Fabric API JAR in `.minecraft/mods/`.
3. Start the `fabric-loader-26.3` profile.
4. Press **Right Shift** to open Human Client, or **P** to toggle Auto Combat. Both keys can be changed in **Options → Controls → Key Binds**.

Settings are stored in `config/humanclient.properties` in the Minecraft game directory.

## Tests and verification

- `./gradlew test` runs the plain-Java unit tests.
- `./gradlew build` compiles the mod, runs tests, and packages the JAR.
- See `docs/FEATURES.md` for the feature-to-test map and `VERIFICATION.md` for actual verification status.

A compiled JAR is not a gameplay test. Client launch, mod loading, GUI interaction, and combat behavior must be checked separately in an isolated environment.
