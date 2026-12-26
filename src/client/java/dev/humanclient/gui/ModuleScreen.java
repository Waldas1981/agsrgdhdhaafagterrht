package dev.humanclient.gui;

import java.util.Locale;

import dev.humanclient.HumanClient;
import dev.humanclient.core.ClientConfig;
import dev.humanclient.core.CombatSettings;
import dev.humanclient.module.Module;
import dev.humanclient.module.ModuleManager;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A compact module and combat-settings screen using the 26.3 widget API. */
public final class ModuleScreen extends Screen {
	private final ModuleManager modules;
	private final ClientConfig config;

	public ModuleScreen(ModuleManager modules, ClientConfig config) {
		super(Component.literal("Human Client"));
		this.modules = modules;
		this.config = config;
	}

	@Override
	protected void init() {
		int x = this.width / 2 - 110;
		int y = 24;
		for (Module module : modules.modules()) {
			addRenderableWidget(Button.builder(moduleLabel(module), button -> {
				module.toggle();
				button.setMessage(moduleLabel(module));
				saveConfig();
			}).bounds(x, y, 220, 20).build());
			y += 24;
		}

		CombatSettings settings = config.combat();
		addRenderableWidget(Button.builder(reactionLabel(settings), button -> {
			settings.setReactionTicks((settings.reactionTicks() + 1) % 21);
			button.setMessage(reactionLabel(settings));
			saveConfig();
		}).bounds(x, y, 220, 20).build());
		y += 24;

		addRenderableWidget(Button.builder(rangeLabel(settings), button -> {
			settings.setRange(settings.range() >= 6.0 ? 1.0 : settings.range() + 0.5);
			button.setMessage(rangeLabel(settings));
			saveConfig();
		}).bounds(x, y, 220, 20).build());
		y += 24;

		addRenderableWidget(Button.builder(chargeLabel(settings), button -> {
			double next = settings.minCharge() >= 0.99 ? 0.5 : settings.minCharge() + 0.05;
			settings.setMinCharge(Math.round(next * 100.0) / 100.0);
			button.setMessage(chargeLabel(settings));
			saveConfig();
		}).bounds(x, y, 220, 20).build());
		y += 24;

		addRenderableWidget(Button.builder(smoothingLabel(settings), button -> {
			double next = settings.aimSmoothing() >= 0.99 ? 0.05 : settings.aimSmoothing() + 0.05;
			settings.setAimSmoothing(Math.round(next * 100.0) / 100.0);
			button.setMessage(smoothingLabel(settings));
			saveConfig();
		}).bounds(x, y, 220, 20).build());
		y += 24;

		addRenderableWidget(Button.builder(approachLabel(settings), button -> {
			settings.setApproach(!settings.approach());
			button.setMessage(approachLabel(settings));
			saveConfig();
		}).bounds(x, y, 220, 20).build());
		y += 24;

		addRenderableWidget(Button.builder(Component.literal("Save & Close"), button -> {
			saveConfig();
			onClose();
		}).bounds(x, y, 220, 20).build());
	}

	@Override
	public void onClose() {
		if (this.minecraft != null) {
			this.minecraft.gui.setScreen(null);
		}
	}

	private Component moduleLabel(Module module) {
		return Component.literal(module.name() + ": " + (module.isEnabled() ? "ON" : "OFF"));
	}

	private static Component reactionLabel(CombatSettings settings) {
		return Component.literal(String.format(Locale.ROOT, "Reaction: %d ticks", settings.reactionTicks()));
	}

	private static Component rangeLabel(CombatSettings settings) {
		return Component.literal(String.format(Locale.ROOT, "Range: %.1f blocks", settings.range()));
	}

	private static Component chargeLabel(CombatSettings settings) {
		return Component.literal(String.format(Locale.ROOT, "Minimum charge: %d%%", Math.round(settings.minCharge() * 100.0)));
	}

	private static Component smoothingLabel(CombatSettings settings) {
		return Component.literal(String.format(Locale.ROOT, "Aim smoothing: %d%%", Math.round(settings.aimSmoothing() * 100.0)));
	}

	private static Component approachLabel(CombatSettings settings) {
		return Component.literal("Auto-approach: " + (settings.approach() ? "ON" : "OFF"));
	}

	private void saveConfig() {
		try {
			config.save();
		} catch (RuntimeException exception) {
			HumanClient.LOGGER.warn("Could not save Human Client settings", exception);
		}
	}
}
