# Feature and test map

Human Client is an original, client-side Fabric mod. It does not copy Meteor Client's source code or assets. The catalog is intentionally finite and limited to behaviors that can use normal client inputs/interactions.

| Feature | Inputs / activation | Observable output | Success criterion | Automated test layer |
| --- | --- | --- | --- | --- |
| Module state | Module id and enabled flag | Toggle state and lifecycle callback | State changes exactly once per toggle; failing modules are disabled safely | `ModuleState` unit tests and client lifecycle smoke test |
| Rotation math | Current/target yaw and pitch, smoothing, turn limit | Bounded rotation step | Shortest yaw path, bounded turn, pitch clamp | `CombatMath` unit tests |
| Movement planner | Distance, approach/retreat/strafe settings, tick | Approach, retreat, strafe, or hold decision | Range thresholds and alternating strafe are deterministic | `CombatPlanner` unit tests |
| Range and charge | Distance and attack charge | Attack eligibility | Out-of-range and low-charge attacks are rejected | `CombatMath` and `CombatPlanner` unit tests |
| Critical-hit planner | Ground/sprint state, charge, vertical velocity | Optional jump/falling attack timing | Modern prerequisites are enforced and critical hits are opt-in | `CombatPlanner` unit tests; live timing still needs gameplay review |
| Game sense | Nearby player entities | Target choice and HUD snapshot | Closest visible target, health tie-break, nearby count, low-health flag | `GameSense` unit tests and client world smoke test |
| Persistent settings | Properties file | Loaded/saved combat, movement, utility, HUD, and module states | Round trip preserves values; malformed values use safe defaults | `CombatSettingsTest` and `ClientConfigTest` |
| Input arbitration | Automation-owned and player-owned key states | Temporary manual-override pause and key restoration | Automation does not intentionally overwrite player input | Client lifecycle smoke test; manual input feel still needs user review |
| Key bindings | `[` / P / M (configurable in Controls) | Module page / Auto Combat toggle / manual pause | Key press produces the expected screen or state change | `[` and both screens passed in client game test; P/M feel needs manual review |
| Module screen | Buttons in a two-column screen | Module toggles and navigation | Buttons update labels and save settings | Screen opening passed; button-by-button interaction needs manual verification |
| Settings screen | Cycle/toggle buttons | Combat, movement, and HUD settings | Values remain valid and persist | Screen opening passed; individual button behavior needs manual verification |
| HUD overlay | Enabled modules and client world state | Watermark, module list, game-sense/target status | HUD renders without crashing and respects hidden screens | Registered and exercised during client world test; no pixel comparison yet |
| Auto Combat | Nearby, alive, non-spectator, non-allied players | Normal Minecraft attack interaction and movement keys | Only eligible targets are attacked; no custom damage/reach logic | Planner/unit tests and lifecycle smoke test; live combat not verified |
| Auto Movement | Movement/collision state | Sprint and short obstacle-jump key pulses | Uses ordinary key mappings and releases ownership on pause/disable | Client lifecycle smoke test; movement gameplay not verified |
| Totem Guard | Health and off-hand item | Low-health totem-ready/needed warning | Does not claim to activate a totem; vanilla remains authoritative | Client lifecycle smoke test; warning behavior needs manual review |
| Auto Eat | Food level and hotbar contents | Normal hotbar selection and item use | Selects only listed real foods and restores the previous slot | Client lifecycle smoke test; eating gameplay not verified |

## Verification boundary

Compilation, unit tests, mod loading, UI lifecycle, and gameplay behavior are separate acceptance criteria. A successful Java build is not proof that combat, movement feel, or visual quality is correct. See `VERIFICATION.md` for the actual status of each stage and `README.md` for installation and controls.
