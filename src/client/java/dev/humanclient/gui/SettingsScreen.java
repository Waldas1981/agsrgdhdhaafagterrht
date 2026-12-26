package dev.humanclient.gui;

import java.util.Locale;
import java.util.function.Supplier;

import dev.humanclient.HumanClient;
import dev.humanclient.core.ClientConfig;
import dev.humanclient.core.CombatSettings;
import dev.humanclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Settings page for the combat, movement, and HUD modules. */
public final class SettingsScreen extends Screen {
	private final ModuleManager modules;
	private final ClientConfig config;

	public SettingsScreen(ModuleManager modules, ClientConfig config) {
		super(Component.literal("Human Client Settings"));
		this.modules = modules;
		this.config = config;
	}

	@Override
	protected void init() {
		CombatSettings settings = config.combat();
		int panelX = GuiTheme.panelX(width);
		int panelY = GuiTheme.panelY(height);
		int panelWidth = GuiTheme.panelWidth(width);
		int buttonWidth = Math.max(80, (panelWidth - 42) / 2);
		int left = panelX + 14;
		int right = left + buttonWidth + 14;
		int y = panelY + 46;

		addSetting(() -> Component.literal(String.format(Locale.ROOT, "Reaction: %d ticks", settings.reactionTicks())),
				() -> settings.setReactionTicks((settings.reactionTicks() + 1) % 21), left, y, buttonWidth);
		addSetting(() -> Component.literal(String.format(Locale.ROOT, "Range: %.1f", settings.range())),
				() -> settings.setRange(settings.range() >= 6.0 ? 1.0 : settings.range() + 0.5), right, y, buttonWidth);
		y += 23;
		addSetting(() -> Component.literal(String.format(Locale.ROOT, "Charge: %d%%", Math.round(settings.minCharge() * 100.0))),
				() -> settings.setMinCharge(settings.minCharge() >= 0.99 ? 0.5 : Math.round((settings.minCharge() + 0.05) * 100.0) / 100.0), left, y, buttonWidth);
		addSetting(() -> Component.literal(String.format(Locale.ROOT, "Smoothing: %d%%", Math.round(settings.aimSmoothing() * 100.0))),
				() -> settings.setAimSmoothing(settings.aimSmoothing() >= 0.99 ? 0.05 : Math.round((settings.aimSmoothing() + 0.05) * 100.0) / 100.0), right, y, buttonWidth);
		y += 23;
		addSetting(() -> Component.literal("Approach: " + onOff(settings.approach())),
				() -> settings.setApproach(!settings.approach()), left, y, buttonWidth);
		addSetting(() -> Component.literal("Retreat: " + onOff(settings.retreat())),
				() -> settings.setRetreat(!settings.retreat()), right, y, buttonWidth);
		y += 23;
		addSetting(() -> Component.literal("Strafe: " + onOff(settings.strafe())),
				() -> settings.setStrafe(!settings.strafe()), left, y, buttonWidth);
		addSetting(() -> Component.literal("Auto sprint: " + onOff(settings.autoSprint())),
				() -> settings.setAutoSprint(!settings.autoSprint()), right, y, buttonWidth);
		y += 23;
		addSetting(() -> Component.literal("Auto jump: " + onOff(settings.autoJump())),
				() -> settings.setAutoJump(!settings.autoJump()), left, y, buttonWidth);
		addSetting(() -> Component.literal("HUD: " + onOff(settings.hudEnabled())),
				() -> settings.setHudEnabled(!settings.hudEnabled()), right, y, buttonWidth);

		int bottom = panelY + GuiTheme.panelHeight(height) - 34;
		addButton(() -> Component.literal("Back"), () -> {
			if (minecraft != null) {
				minecraft.gui.setScreen(new ModuleScreen(modules, config));
			}
		}, left, bottom, buttonWidth);
		addButton(() -> Component.literal("Close"), this::onClose, right, bottom, buttonWidth);

		ScreenEvents.afterBackground(this).register((ignored, graphics, mouseX, mouseY, delta) ->
				GuiTheme.drawPanel(graphics, width, height));
	}

	private void addSetting(Supplier<Component> label, Runnable action, int x, int y, int width) {
		addButton(label, action, x, y, width);
	}

	private void addButton(Supplier<Component> label, Runnable action, int x, int y, int width) {
		Button button = Button.builder(label.get(), pressed -> {
			action.run();
			pressed.setMessage(label.get());
			saveConfig();
		}).bounds(x, y, width, 20).build();
		addRenderableWidget(button);
	}

	private static String onOff(boolean value) {
		return value ? "ON" : "OFF";
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int x = GuiTheme.panelX(width) + 14;
		int y = GuiTheme.panelY(height);
		graphics.text(font, "SETTINGS", x, y + 12, GuiTheme.ACCENT, false);
		graphics.text(font, "COMBAT / MOVEMENT / HUD", x, y + 27, GuiTheme.MUTED, false);
		graphics.text(font, "[  close    |    M  manual override", x, y + GuiTheme.panelHeight(height) - 48, GuiTheme.MUTED, false);
	}

	@Override
	public void onClose() {
		if (minecraft != null) {
			minecraft.gui.setScreen(null);
		}
	}

	private void saveConfig() {
		try {
			config.save();
		} catch (RuntimeException exception) {
			HumanClient.LOGGER.warn("Could not save Human Client settings", exception);
		}
	}
}
