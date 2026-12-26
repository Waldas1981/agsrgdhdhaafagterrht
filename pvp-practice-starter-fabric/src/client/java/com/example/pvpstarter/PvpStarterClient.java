package com.example.pvpstarter;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.sdl.SDLScancode;

/** Client-only key registration and GUI opening. */
public final class PvpStarterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(PvpStarterMod.id("main"));
        KeyMapping openGui = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.pvp_starter_fabric.open_gui",
                InputConstants.Type.KEYBOARD,
                SDLScancode.SDL_SCANCODE_LEFTBRACKET,
                category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                return;
            }

            while (openGui.consumeClick()) {
                if (client.gui.screen() != null) {
                    continue;
                }

                // Do not leave movement keys held when the screen takes focus.
                KeyMapping.releaseAll();
                client.gui.setScreen(new PvpGuiScreen());
            }
        });
    }
}
