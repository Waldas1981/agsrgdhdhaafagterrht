# Verification status

Target: Minecraft Java Edition **26.3**, Fabric Loader **0.20.1**, Fabric API **0.170.0+26.3**, JDK **25**, official Mojang/unobfuscated names.

Latest verified workflow: https://github.com/Waldas1981/agsrgdhdhaafagterrht/actions/runs/51953814779

| Stage | Status | Evidence / remaining work |
| --- | --- | --- |
| Project profile and dependencies | **Verified** | Versions pinned in `gradle.properties`; CI resolved the official 26.3 toolchain successfully |
| Source code | **Written** | Core, client entrypoint, module manager, combat module, HUD, GUI, metadata, and tests are present |
| Dependency resolution | **Passed** | GitHub Actions build job completed dependency resolution |
| Compilation | **Passed** | `./gradlew clean build` completed with JDK 25 |
| Build artifact | **Generated** | CI uploaded `humanclient-artifacts` containing files from `build/libs/` |
| Application launched | **Passed** | A real Minecraft client was launched by the headless `client_game_test` job |
| Features loaded | **Passed for startup/UI** | The test asserts that `humanclient` is loaded, opens a world, and waits for `ModuleScreen` after Right Shift |
| Unit tests | **12 passed** | CI parsed the test XML and required at least 12 tests with zero failures/errors |
| Integration tests | **Passed for world/UI** | Client game test covered world launch, mod loading, key binding, module screen, and screenshot capture |
| End-to-end combat gameplay | **Not verified** | No second player or controlled combat scenario has been run yet |
| Regression tests | **Core suite passed** | The 12 unit tests cover math, settings persistence, validation, and module state; no separate full regression suite exists |
| Compatibility | **Exact target only** | Built and launched for 26.3/Fabric/JDK 25; no other version combination is claimed |
| Final acceptance | **Partially satisfied** | Build, artifact, launch, startup/UI integration, and unit tests pass; combat gameplay and kill performance remain unverified |

## Artifacts from the verified run

- `humanclient-artifacts`: distributable mod JAR and source JAR from `build/libs/`
- `humanclient-reports`: unit-test XML and reports
- `humanclient-client-game-test`: client screenshots, including the world and module screen

The sandbox could not follow GitHub's artifact-download redirect directly, so the files are available from the linked workflow's artifact panel rather than as a committed binary.

## Honest gameplay limitation

Auto Combat uses the ordinary client attack path and normal movement keys. It does not bypass server validation or alter damage/reach. It cannot guarantee that it will kill other players: server rules, reach, ping, equipment, armor, and player behavior all affect the result. A second-player gameplay test is still required before claiming combat verification.
