package dev.humanclient;

import java.nio.file.Path;

import com.mojang.blaze3d.platform.InputConstants;

import dev.humanclient.core.ClientConfig;
import dev.humanclient.game.GameSenseTracker;
import dev.humanclient.gui.HudOverlay;
import dev.humanclient.gui.ModuleScreen;
import dev.humanclient.gui.SettingsScreen;
import dev.humanclient.input.ClientInput;
import dev.humanclient.module.AutoCritModule;
import dev.humanclient.module.AutoFoodModule;
import dev.humanclient.module.AutoMovementModule;
import dev.humanclient.module.AutoTotemModule;
import dev.humanclient.module.CombatModule;
import dev.humanclient.module.GameSenseModule;
import dev.humanclient.module.Module;
import dev.humanclient.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.sdl.SDLScancode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Fabric client entrypoint for the original Human Client module framework. */
public final class HumanClient implements ClientModInitializer {
	public static final String MOD_ID = "humanclient";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath(MOD_ID, "main")
	);

	private final KeyMapping openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.humanclient.open_menu",
			InputConstants.Type.KEYBOARD,
			SDLScancode.SDL_SCANCODE_LEFTBRACKET,
			CATEGORY
	));
	private final KeyMapping toggleCombat = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.humanclient.toggle_combat",
			InputConstants.Type.KEYBOARD,
			InputConstants.KEY_P,
			CATEGORY
	));
	private final KeyMapping manualOverride = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.humanclient.manual_override",
			InputConstants.Type.KEYBOARD,
			SDLScancode.SDL_SCANCODE_M,
			CATEGORY
	));

	private static HumanClient instance;

	private ClientConfig config;
	private ModuleManager modules;
	private CombatModule combat;
	private ClientInput input;

	@Override
	public void onInitializeClient() {
		Path configPath = FabricLoader.getInstance().getConfigDir().resolve("humanclient.properties");
		config = ClientConfig.load(configPath);
		if (config.loadError() != null) {
			LOGGER.warn("Could not read {}; using safe defaults: {}", configPath, config.loadError());
		}

		input = new ClientInput();
		GameSenseTracker tracker = new GameSenseTracker();
		combat = new CombatModule(config.combat(), input, tracker);
		AutoMovementModule movement = new AutoMovementModule(
				config.combat(), input, config.moduleEnabled("movement", false));
		AutoCritModule critical = new AutoCritModule(
				config.combat(), config.moduleEnabled("auto_crit", config.combat().criticalHits()));
		AutoTotemModule totem = new AutoTotemModule(
				config.combat(), config.moduleEnabled("auto_totem", false));
		AutoFoodModule food = new AutoFoodModule(
				config.combat(), config.moduleEnabled("auto_food", false));
		GameSenseModule gameSense = new GameSenseModule(
				config.combat(), tracker, config.moduleEnabled("game_sense", true));

		// Reconcile the old combat.enabled property with the module-state map.
		combat.setEnabled(config.moduleEnabled("combat", config.combat().enabled()));
		config.combat().setCriticalHits(critical.isEnabled());
		modules = new ModuleManager(combat, movement, critical, totem, food, gameSense);
		modules.setChangeListener(() -> {
			for (Module module : modules.modules()) {
				config.setModuleEnabled(module.id(), module.isEnabled());
			}
			saveConfig();
		});
		new HudOverlay(modules, config).register();
		registerScreenKeys();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openMenu.consumeClick()) {
				if (client.gui.screen() == null) {
					client.gui.setScreen(new ModuleScreen(modules, config));
				} else if (client.gui.screen() instanceof ModuleScreen
						|| client.gui.screen() instanceof SettingsScreen) {
					client.gui.setScreen(null);
				}
			}
			while (toggleCombat.consumeClick()) {
				combat.toggle();
				saveConfig();
				sendMessage(client, "Auto Combat " + (combat.isEnabled() ? "enabled" : "disabled"));
			}
			while (manualOverride.consumeClick()) {
				input.override(40);
				modules.pause();
				sendMessage(client, "Manual override active");
			}

			if (client.gui.screen() != null || client.player == null) {
				input.releaseAll();
				modules.pause();
				return;
			}
			if (input.beginTick(client)) {
				modules.pause();
				input.releaseAll();
				return;
			}
			modules.tick(client);
		});

		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			if (input != null) {
				input.releaseAll();
			}
			saveConfig();
		}, "humanclient-config-save"));
		instance = this;
		LOGGER.info("Human Client initialized for Minecraft 26.3 with {} modules", modules.modules().size());
	}

	/** Exposed for the client game-test harness and module integrations. */
	public static ModuleManager getModules() {
		if (instance == null) {
			throw new IllegalStateException("Human Client is not initialized");
		}
		return instance.modules;
	}

	/** Exposed for the client game-test harness and module integrations. */
	public static ClientConfig getConfig() {
		if (instance == null) {
			throw new IllegalStateException("Human Client is not initialized");
		}
		return instance.config;
	}

	private void registerScreenKeys() {
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (!(screen instanceof ModuleScreen) && !(screen instanceof SettingsScreen)) {
				return;
			}
			ScreenKeyboardEvents.beforeKeyPress(screen).register((ignored, event) -> {
				if (openMenu.matches(event)) {
					openMenu.consumeClick();
					client.gui.setScreen(null);
				}
			});
		});
	}

	private void sendMessage(net.minecraft.client.Minecraft client, String message) {
		if (client.player != null) {
			client.player.sendSystemMessage(Component.literal("Human Client: " + message));
		}
	}

	private void saveConfig() {
		if (config == null) {
			return;
		}
		try {
			config.save();
		} catch (RuntimeException exception) {
			LOGGER.warn("Could not save Human Client settings", exception);
		}
	}
}
