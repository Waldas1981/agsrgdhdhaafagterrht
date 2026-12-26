# Verification status

Target: Minecraft Java Edition **26.3**, Fabric Loader **0.20.1**, Fabric API **0.170.0+26.3**, JDK **25**, official Mojang/unobfuscated names.

| Stage | Status | Evidence / remaining work |
| --- | --- | --- |
| Project profile and dependencies | Source written | Versions pinned in `gradle.properties`; official 26.3 example used as the compatibility reference |
| Source code | Written | Core, client entrypoint, module manager, combat module, GUI, metadata, and tests are present |
| Dependency resolution | Not yet run locally | The sandbox has no JDK and cannot reach the Fabric/Minecraft Maven hosts directly; CI is configured to resolve them |
| Compilation | Not yet verified | Run `./gradlew clean build` with JDK 25 |
| Build artifact | Not yet generated | CI uploads `build/libs/*.jar` after a successful build |
| Application launched | Not yet verified | Needs a Minecraft 26.3 client or isolated client game test |
| Unit tests | Written, not yet run | `CombatMathTest`, `CombatSettingsTest` |
| Integration / gameplay tests | Not yet implemented | Need an isolated world and a second player or controlled test entity |
| Compatibility | Target selected, not verified | Only the exact 26.3/Fabric/JDK 25 combination is intended |

## Honest limitation

The combat module uses the ordinary client attack path and does not bypass server validation. It cannot guarantee that it will kill other players: server rules, reach, ping, equipment, armor, and player behavior all affect the result. Gameplay testing must be performed in a world where automation is allowed.
