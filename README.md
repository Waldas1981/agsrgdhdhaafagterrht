# Human Client

An original Meteor-inspired, client-side Fabric mod for **Minecraft Java Edition 26.3**. It is a bounded modern-PvP practice client, not a claim to include every possible technique or to guarantee kills.

## Included catalog

| Module | Behavior |
| --- | --- |
| **Auto Combat** | Nearby-player targeting, smoothed aim with optional jitter, approach/strafe/retreat movement, line-of-sight and charge checks, and normal Minecraft attack interactions. Disabled by default. |
| **Auto Movement** | Automatic sprint while moving and short jump pulses against obstacles. Disabled by default. |
| **Jump Crits** | Optional jump-then-falling attack timing for modern critical hits. Disabled by default. |
| **Totem Guard** | Low-health warning showing whether a totem is ready in the off-hand. Vanilla activates an off-hand totem on fatal damage; this module does not fake that activation. Disabled by default. |
| **Auto Eat** | Selects a real hotbar apple, bread, cooked beef, or golden apple at low food level and uses the normal item interaction. Disabled by default. |
| **Game Sense** | Passive nearby-player count, distance/line-of-sight data, target information, and low-health HUD warnings. Enabled by default. |
| **HUD and UI** | Dark Meteor-inspired HUD, two-column module page, settings page, persistent configuration, and automatic saves. |

The implementation uses ordinary key mappings, entity state, inventory hotbar selection, and vanilla interactions. It does **not** fabricate packets, alter damage/reach, teleport inventory items, bypass server validation, or attempt anti-cheat evasion.

## Controls

- **`[`** — open or close the Human Client module page.
- **`P`** — toggle Auto Combat.
- **`M`** — request a 40-tick manual-override pause.
- Movement, attack, or use input also pauses automation briefly so you can take control.
- Opening a screen pauses automated actions. Key bindings can be changed in **Options → Controls → Key Binds**.

> Use automation only in single-player, a private test world, or a server where it is explicitly allowed and other players have consented. “Human-like” describes configurable pacing and movement, not guaranteed indistinguishability or detection evasion.

## Requirements

- Minecraft Java Edition **26.3**
- Fabric Loader **0.20.1** or a compatible 26.3 release
- Fabric API **0.170.0+26.3**
- Java **25** to build; use the Java version required by your Minecraft launcher to play

## Build

```bash
# JDK 25 must be installed and selected
./gradlew clean build
```

The mod JAR is written to `build/libs/`. The build compiles the client sources, runs the plain-Java unit tests, and packages the mod.

Verified code workflow: https://github.com/Waldas1981/agsrgdhdhaafagterrht/actions/runs/51980293248

Its `humanclient-artifacts` artifact contains the JARs from `build/libs/`.

## Install and launch

1. Install Fabric for Minecraft 26.3 using the official Fabric installer.
2. Put the built mod JAR and matching Fabric API JAR in `.minecraft/mods/`.
3. Start the `fabric-loader-26.3` profile.
4. Press **`[`** to open the module page. Enable modules individually; you can still take manual control.

Settings are stored in `config/humanclient.properties` in the Minecraft game directory.

## Tests and verification

```bash
./gradlew test                 # 24 plain-Java unit tests
./gradlew clean build          # compile, test, and package
./gradlew runClientGameTest    # actual client world and UI/module lifecycle test
```

For a headless Linux client game test, install `xvfb` and `mesa-vulkan-drivers`; CI performs that setup automatically.

The client game test launches a real world, opens the module page with **`[`**, opens the settings page, captures screenshots, and enables/disables all six modules in a disposable world.

See `docs/FEATURES.md` for the feature-to-test map, `docs/RESEARCH.md` for the 26.3 research basis, and `VERIFICATION.md` for stage-by-stage evidence and limitations.

**Still required for full acceptance:** your manual combat test against the existing server dummy, button-by-button visual inspection, and any desired second-player gameplay test. Compilation and startup tests do not prove combat effectiveness or guaranteed player kills.
