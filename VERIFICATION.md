# Verification status

Target: Minecraft Java Edition **26.3**, Fabric Loader **0.20.1**, Fabric API **0.170.0+26.3**, JDK **25**, official Mojang/unobfuscated names.

Verified code workflow: https://github.com/Waldas1981/agsrgdhdhaafagterrht/actions/runs/51980293248

| Stage | Status | Evidence / remaining work |
| --- | --- | --- |
| Project profile and dependencies | **Verified** | Versions pinned in `gradle.properties`; CI resolved the official 26.3 toolchain successfully |
| Source code | **Written** | Core planners, game-sense model, input arbiter, six modules, HUD, module/settings screens, metadata, and tests are present |
| Dependency resolution | **Passed** | GitHub Actions build job completed dependency resolution |
| Compilation | **Passed** | `./gradlew clean build` completed with JDK 25 |
| Build artifact | **Generated** | CI uploaded `humanclient-artifacts` containing files from `build/libs/` |
| Application launched | **Passed** | A real Minecraft client was launched by the headless `client_game_test` job |
| Features loaded | **Passed for startup/UI/lifecycle** | The test asserts mod loading, opens a world, opens both screens with the 26.3 APIs, and enables/disables all six modules |
| Unit tests | **24 passed** | CI parsed test XML and required at least 24 tests with zero failures/errors |
| Integration tests | **Passed for world/UI/lifecycle** | Client game test covered `[` module-screen opening, settings-screen opening, screenshots, and module enable/disable cleanup |
| End-to-end combat gameplay | **Not verified** | No controlled dummy or second-player combat scenario has been run in this environment |
| Regression tests | **Core suite passed** | Tests cover math, planners, game sense, settings/module persistence, validation, and state; no full gameplay regression suite exists |
| Compatibility | **Exact target only** | Built and launched for 26.3/Fabric/JDK 25; no other version combination is claimed |
| Visual acceptance | **Screenshots captured; visual review pending** | No pixel comparison or manual button-by-button aesthetic review has been completed |
| Final acceptance | **Partially satisfied** | Build, artifact, launch, startup/UI/lifecycle, and unit tests pass; live combat, human-like feel, and kill performance remain for the user's manual test |

## Artifacts from the verified code run

- `humanclient-artifacts`: distributable mod JAR and source JAR from `build/libs/`
- `humanclient-reports`: unit-test XML and reports
- `humanclient-client-game-test`: world, module-screen, and settings-screen screenshots

The sandbox did not retain a local binary artifact, so the files are available from the linked workflow's artifact panel rather than as a committed binary. Documentation-only commits may trigger another identical workflow; the linked run is the code evidence for this report.

## Honest gameplay limitation

Auto Combat uses the ordinary client attack path and normal movement keys. It does not bypass server validation or alter damage/reach. It cannot guarantee that it will kill other players: server rules, reach, ping, equipment, armor, and player behavior all affect the result. Totem Guard only warns; vanilla handles off-hand totem activation. A manual dummy/second-player gameplay test is still required before claiming combat verification.
