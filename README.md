# Human Client

An original Meteor-inspired, client-side Fabric mod for **Minecraft Java 26.3**. It provides:

- a module framework with enable/disable lifecycle and persistent settings;
- a Meteor-style HUD watermark and enabled-module list;
- an in-game module/settings screen;
- configurable key bindings;
- an optional Auto Combat assistant with reaction delay, aim smoothing, range/line-of-sight/charge checks, attack cooldowns, and normal-key auto-approach.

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

A verified CI build is available at https://github.com/Waldas1981/agsrgdhdhaafagterrht/actions/runs/51953814779 . Its `humanclient-artifacts` artifact contains the JARs from `build/libs/`.

## Install and launch

1. Install Fabric for Minecraft 26.3 using the official Fabric installer.
2. Put the built JAR and the matching Fabric API JAR in `.minecraft/mods/`.
3. Start the `fabric-loader-26.3` profile.
4. Press **Right Shift** to open Human Client, or **P** to toggle Auto Combat. Both keys can be changed in **Options → Controls → Key Binds**.

Settings are stored in `config/humanclient.properties` in the Minecraft game directory.

## Tests and verification

```bash
./gradlew test                 # plain-Java unit tests
./gradlew clean build          # compile, test, and package
./gradlew runClientGameTest    # actual client world/UI integration test
```

For a headless Linux client game test, install `xvfb` and `mesa-vulkan-drivers`; the CI workflow performs that setup automatically.

See `docs/FEATURES.md` for the feature-to-test map and `VERIFICATION.md` for the exact verified status. The latest run passed compilation, 12 unit tests, mod loading, world launch, HUD registration, and the Right Shift module-screen test. A second-player combat test is still required; do not interpret the successful build as proof that Auto Combat can kill other players.
