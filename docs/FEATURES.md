# Feature and test map

Human Client is an original, client-side Fabric mod. It does not copy Meteor Client's source code or assets.

| Feature | Inputs / activation | Observable output | Success criterion | Automated test layer |
| --- | --- | --- | --- | --- |
| Module state | Module id and enabled flag | Toggle state and lifecycle callback | State changes exactly once per toggle | `ModuleState` unit tests |
| Rotation math | Current/target yaw and pitch, smoothing, turn limit | A bounded rotation step | Shortest yaw path, bounded turn, pitch clamp | `CombatMath` unit tests |
| Range and charge | Distance squared, range, attack charge | Attack eligibility | Out-of-range and low-charge targets are rejected | `CombatMath` unit tests |
| Persistent settings | Properties file | Loaded/saved combat settings | Round trip preserves values; malformed values use safe defaults | `CombatSettingsTest` and `ClientConfig` disk test |
| Key bindings | Right Shift / P (configurable in Controls) | Opens module screen / toggles Auto Combat | Key press produces the expected screen or state change | Right Shift and screen opening passed in the client game test; P gameplay behavior still needs a combat scenario |
| Module screen | Buttons in the screen | Module toggles and setting changes | Buttons update labels and save settings | Screen opening passed in the client game test; button-by-button interaction still needs manual verification |
| HUD overlay | Enabled modules and client world state | Watermark and enabled-module list | HUD renders without crashing and respects hidden screens | Registered and exercised during the client world test; no pixel comparison yet |
| Auto-approach | Nearby player outside attack range | Vanilla forward key is held only while needed | Approaches without changing reach; previous key state is restored on stop | Compilation and client startup passed; movement gameplay still needs a second-player test |
| Auto Combat | Nearby, alive, non-spectator, non-allied players | Normal Minecraft attack interaction | Only eligible targets are attacked; no custom damage/reach logic | Requires an isolated gameplay test; not yet verified |

## Verification boundary

Compilation, unit tests, mod loading, and gameplay behavior are separate acceptance criteria. A successful Java build is not proof that gameplay works. See `VERIFICATION.md` for the actual status of each stage.
