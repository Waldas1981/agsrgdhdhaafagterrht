# Research basis

The implementation was checked against version-specific references before using the 26.3 APIs.

## Official Fabric references

- Project creation and manual 26.3 template: https://docs.fabricmc.net/26.3/develop/getting-started/creating-a-project
- 26.3 key mappings, categories, translations, and client ticks: https://docs.fabricmc.net/26.3/develop/key-mappings
- 26.3 unit and client game-test setup: https://docs.fabricmc.net/26.3/develop/automatic-testing
- HUD registration and deferred `GuiGraphicsExtractor` rendering: https://docs.fabricmc.net/develop/rendering/hud
- 26.3 screen example: https://github.com/FabricMC/fabric-docs/blob/main/reference/26.3/src/client/java/com/example/docs/rendering/screens/CustomScreen.java
- 26.3 custom-widget example: https://github.com/FabricMC/fabric-docs/blob/main/reference/26.3/src/client/java/com/example/docs/rendering/screens/CustomWidget.java
- 26.3 drawing example: https://github.com/FabricMC/fabric-docs/blob/main/reference/26.3/src/client/java/com/example/docs/rendering/DrawContextExampleScreen.java
- Fabric API 26.3 source checkout used for event/input/HUD inspection: commit `d70742fc2078992e3848a3a4263267896c09a4a0`
- Fabric example-mod 26.3 source checkout used for build metadata: commit `f2ca7397a43f50917293860a0150367e354efdbc`

The inspected API sources confirmed `ClientPreAttackCallback`, `KeyMappingHelper`, `KeyEvent`-based screen events, `Inventory.getSelectedSlot`/`setSelectedSlot`, `GuiGraphicsExtractor`, and the client game-test context. The implementation does not use the nonexistent older attack-event path or pre-26.3 rendering signatures.

## Combat mechanics references

- Java Edition combat and attack-cooldown overview: https://minecraft.wiki/w/Combat
- Melee attack, critical-hit, reach, and line-of-sight details: https://minecraft.wiki/w/Melee_attack
- Community PvP technique overview used to bound the catalog: https://minecraft.wiki/w/Tutorial:PvP_(Java_Edition)

These references informed modern charge/critical-hit decisions only. Server-specific rules remain authoritative, and no anti-cheat-evasion technique is included.
