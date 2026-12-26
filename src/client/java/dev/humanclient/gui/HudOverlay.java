package dev.humanclient.gui;

import java.util.Locale;

import dev.humanclient.HumanClient;
import dev.humanclient.core.ClientConfig;
import dev.humanclient.core.GameSense;
import dev.humanclient.module.CombatModule;
import dev.humanclient.module.GameSenseModule;
import dev.humanclient.module.Module;
import dev.humanclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** A compact Meteor-inspired watermark, module list, and game-sense panel. */
public final class HudOverlay {
	private final ModuleManager modules;
	private final ClientConfig config;

	public HudOverlay(ModuleManager modules, ClientConfig config) {
		this.modules = modules;
		this.config = config;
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
		if (!config.combat().hudEnabled() || client.player == null
				|| client.gui.screen() != null || client.gui.hud.isHidden()) {
			return;
		}

		GameSenseModule gameSense = (GameSenseModule) modules.get("game_sense");
		CombatModule combat = (CombatModule) modules.get("combat");
		int enabledModules = 0;
		for (Module module : modules.modules()) {
			if (module.isEnabled()) {
				enabledModules++;
			}
		}
		boolean showTarget = combat.isEnabled() && !"none".equals(combat.targetName());
		int lines = enabledModules + (gameSense.isEnabled() ? 1 : 0) + (showTarget ? 1 : 0);
		int height = 42 + lines * 11;
		int left = 8;
		int top = 8;
		int right = 258;
		graphics.fillGradient(left, top, right, top + height, 0xE820293A, 0xE9111827);
		graphics.outline(left, top, right - left, height, GuiTheme.ACCENT);
		graphics.fill(left + 7, top + 22, right - 7, top + 23, GuiTheme.ACCENT);
		graphics.text(client.font, "HUMAN//CLIENT", left + 8, top + 7, GuiTheme.ACCENT, false);

		int y = top + 29;
		for (Module module : modules.modules()) {
			if (module.isEnabled()) {
				graphics.text(client.font, "> " + module.name(), left + 8, y, GuiTheme.TEXT, false);
				y += 11;
			}
		}
		if (gameSense.isEnabled()) {
			GameSense.Snapshot snapshot = gameSense.snapshot();
			int color = snapshot.lowHealth() ? GuiTheme.DANGER : GuiTheme.MUTED;
			graphics.text(client.font, "SENSE  " + snapshot.nearbyPlayers() + " nearby", left + 8, y, color, false);
			y += 11;
		}
		if (showTarget) {
			String target = String.format(Locale.ROOT, "TARGET  %s  %.0f HP",
					combat.targetName(), combat.targetHealth());
			graphics.text(client.font, target, left + 8, y, GuiTheme.SUCCESS, false);
			y += 11;
		}
		graphics.text(client.font, "[ modules   P combat   M override", left + 8, top + height - 12, GuiTheme.MUTED, false);
	}
}
