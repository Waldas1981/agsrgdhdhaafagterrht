package dev.humanclient.gui;

import dev.humanclient.HumanClient;
import dev.humanclient.module.Module;
import dev.humanclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** A small Meteor-style watermark and enabled-module list. */
public final class HudOverlay {
	private final ModuleManager modules;

	public HudOverlay(ModuleManager modules) {
		this.modules = modules;
	}

	public void register() {
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.CROSSHAIR,
				Identifier.fromNamespaceAndPath(HumanClient.MOD_ID, "module_list"),
				this::extract
		);
	}

	private void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || client.gui.screen() != null || client.gui.hud.isHidden()) {
			return;
		}

		graphics.text(client.font, "Human Client", 8, 8, 0xFFFFFFFF, true);
		int y = 22;
		for (Module module : modules.modules()) {
			if (!module.isEnabled()) {
				continue;
			}
			graphics.text(client.font, module.name(), 8, y, 0xFF55FF55, true);
			y += 12;
		}
	}
}
