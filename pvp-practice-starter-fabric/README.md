# PvP Practice Starter — Fabric 26.3

A client-only Fabric port of the safe PvP-practice GUI starter for **Minecraft Java Edition 26.3**.

## Included

- Press **[** in game to open the GUI.
- Drag the title bar to move it; use **X** or **Escape** to close it.
- Navigate **PvP → All PvP → Sword PvP**.
- Read short Java Edition notes about attack timing, critical hits, knockback/spacing, and shielding.
- Rebind the key under **PvP Practice** in Minecraft's Controls screen.

This is a GUI and education starter, not a cheat client. It does not provide wall ESP, through-wall overlays, automatic attacks, crit/knockback modifiers, reach changes, world edits, mixins, or network packets. Use a private world or a server that explicitly permits practice.

## Requirements

- 64-bit **JDK/Java 25**.
- Minecraft **26.3** with **Fabric Loader 0.20.1**.
- **Fabric API 0.170.0+26.3** in the same client instance.
- Internet access for the first Gradle dependency download.

The project uses the official Fabric 26.3 example-mod versions: Loom `1.20-SNAPSHOT` and Gradle wrapper `9.9.4`.

## Build and run

From this directory on Linux/macOS:

```bash
./gradlew clean build
./gradlew runClient
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

The built jar is `build/libs/pvp_starter_fabric-0.1.0.jar`. Install it together with Fabric API in a separate Fabric 26.3 client instance. The mod ID is `pvp_starter_fabric`; do not install the NeoForge version of this starter in the same instance. The mod is marked `environment: "client"` and should not be installed on a dedicated server.

## Verification status

The Fabric source project, metadata, wrapper, and documentation are included. The sandbox has no Java runtime, so local compilation is unavailable. The project is configured to compile with Java 25 in GitHub Actions; an in-game launch and manual GUI interaction test have not been performed. Run `./gradlew clean build` on a Java 25 machine for an additional local build check.

## Research and attribution

The build template is based on the official **CC0** `FabricMC/fabric-example-mod` 26.3 branch; its `LICENSE` is included. The GUI code is the original safe starter code ported from the NeoForge project. See [RESEARCH.md](RESEARCH.md) for exact Fabric API references and PvP mechanics sources.
