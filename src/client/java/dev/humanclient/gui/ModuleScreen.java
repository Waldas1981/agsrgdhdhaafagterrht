package dev.humanclient.gui;

import java.util.function.Supplier;

import dev.humanclient.HumanClient;
import dev.humanclient.core.ClientConfig;
import dev.humanclient.module.Module;
import dev.humanclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A compact, two-column module page using the 26.3 widget API. */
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
		int panelX = GuiTheme.panelX(width);
		int panelY = GuiTheme.panelY(height);
		int panelWidth = GuiTheme.panelWidth(width);
		int buttonWidth = Math.max(80, (panelWidth - 42) / 2);
		int left = panelX + 14;
		int right = left + buttonWidth + 14;
		int y = panelY + 54;
		int index = 0;
		for (Module module : modules.modules()) {
			int x = index % 2 == 0 ? left : right;
			int row = index / 2;
			addModuleButton(module, x, y + row * 27, buttonWidth);
			index++;
		}

		int bottom = panelY + GuiTheme.panelHeight(height) - 34;
		addButton(() -> Component.literal("Settings"), () -> {
			if (minecraft != null) {
				minecraft.gui.setScreen(new SettingsScreen(modules, config));
			}
		}, left, bottom, buttonWidth);
		addButton(() -> Component.literal("Close"), this::onClose, right, bottom, buttonWidth);

		ScreenEvents.afterBackground(this).register((ignored, graphics, mouseX, mouseY, delta) ->
				GuiTheme.drawPanel(graphics, width, height));
	}

	private void addModuleButton(Module module, int x, int y, int width) {
		addButton(() -> moduleLabel(module), () -> module.toggle(), x, y, width);
	}

	private void addButton(Supplier<Component> label, Runnable action, int x, int y, int width) {
		Button button = Button.builder(label.get(), pressed -> {
			action.run();
			pressed.setMessage(label.get());
			saveConfig();
		}).bounds(x, y, width, 20).build();
		addRenderableWidget(button);
	}

	private Component moduleLabel(Module module) {
		return Component.literal(module.name() + "  " + (module.isEnabled() ? "ON" : "OFF"));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		int x = GuiTheme.panelX(width) + 14;
		int y = GuiTheme.panelY(height);
		graphics.text(font, "HUMAN CLIENT", x, y + 12, GuiTheme.ACCENT, false);
		graphics.text(font, "MODERN PVP  /  AUTHORIZED PRIVATE SERVER", x, y + 27, GuiTheme.MUTED, false);
		graphics.text(font, "COMBAT", x, y + 45, GuiTheme.MUTED, false);
		graphics.text(font, "[  close    |    changes save automatically", x, y + GuiTheme.panelHeight(height) - 48, GuiTheme.MUTED, false);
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
