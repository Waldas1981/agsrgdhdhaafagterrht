# Fabric 26.3 research notes

## Official template and versions

The project follows `FabricMC/fabric-example-mod` branch `26.3`:

- Minecraft `26.3`
- Fabric Loader `0.20.1`
- Loom `1.20-SNAPSHOT`
- Fabric API `0.170.0+26.3`
- Java `25`
- Gradle wrapper `9.9.4`

Sources:

- https://github.com/FabricMC/fabric-example-mod/blob/26.3/gradle.properties
- https://github.com/FabricMC/fabric-example-mod/blob/26.3/build.gradle
- https://github.com/FabricMC/fabric-example-mod/blob/26.3/src/main/resources/fabric.mod.json

## Key mappings and client tick

The Fabric API 26.3 source and its key-mapping tests confirm this pattern:

```java
KeyMapping.Category category = KeyMapping.Category.register(identifier);
KeyMapping mapping = KeyMappingHelper.registerKeyMapping(new KeyMapping(
        translationKey, InputConstants.Type.KEYBOARD, keyCode, category));
ClientTickEvents.END_CLIENT_TICK.register(client -> {
    while (mapping.consumeClick()) {
        // Handle the press.
    }
});
```

The default key uses `SDLScancode.SDL_SCANCODE_LEFTBRACKET`, because Minecraft 26.3 uses SDL input rather than the old GLFW `KEYSYM` API. The tick handler opens the screen only when a player is present and no other screen is open.

Sources:

- https://github.com/FabricMC/fabric-api/blob/26.3/fabric-key-mapping-api-v1/src/client/java/net/fabricmc/fabric/api/client/keymapping/v1/KeyMappingHelper.java
- https://github.com/FabricMC/fabric-api/blob/26.3/fabric-key-mapping-api-v1/src/testmodClient/java/net/fabricmc/fabric/test/client/keymapping/KeyMappingsTest.java
- https://github.com/FabricMC/fabric-api/blob/26.3/fabric-lifecycle-events-v1/src/client/java/net/fabricmc/fabric/api/client/event/lifecycle/v1/ClientTickEvents.java
- https://github.com/FabricMC/fabric-docs/blob/main/reference/latest/src/client/java/com/example/docs/keymapping/ExampleModKeyMappingsClient.java
- https://javadoc.lwjgl.org/org/lwjgl/sdl/SDLScancode.html

## Screen and input API

Minecraft 26.3 uses `GuiGraphicsExtractor`, `extractBackground` / `extractRenderState`, and `MouseButtonEvent` screen input methods. The GUI source follows the same 26.3 API research recorded in the NeoForge starter; no old `GuiGraphics` or GLFW screen signatures are used.

Official NeoForge 26.3 API examples used for cross-checking the Minecraft-side API:

- https://github.com/NeoForged/NeoForge/blob/26.3.x/tests/src/main/java/net/neoforged/neoforge/debug/client/GuiTests.java
- https://github.com/NeoForged/NeoForge/blob/26.3.x/testframework/src/main/java/net/neoforged/testframework/client/AbstractTestScreen.java

## Sword PvP practice references

These are educational notes only; the mod does not automate or modify combat:

- https://minecraft.wiki/w/Melee_attack
- https://minecraft.wiki/w/Attack_cooldown
- https://minecraft.wiki/w/Knockback_(mechanic)
- https://minecraft.wiki/w/Tutorial:PvP_(Java_Edition)
- https://minecraft.wiki/w/Shield

## Safety boundary

The attached image resembles a cheat-client settings window. This Fabric port intentionally implements only the benign GUI and practice-category request. It contains no entity interaction, packet sending, mixins, access transformers, ESP, or combat-assist hooks. The distinct mod ID prevents accidentally installing the Fabric and NeoForge variants together.
