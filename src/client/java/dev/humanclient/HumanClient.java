package dev.humanclient;

import java.nio.file.Path;

import com.mojang.blaze3d.platform.InputConstants;

import dev.humanclient.core.ClientConfig;
import dev.humanclient.gui.HudOverlay;
import dev.humanclient.gui.ModuleScreen;
import dev.humanclient.module.CombatModule;
import dev.humanclient.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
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
			InputConstants.KEY_RSHIFT,
			CATEGORY
	));
	private final KeyMapping toggleCombat = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.humanclient.toggle_combat",
			InputConstants.Type.KEYBOARD,
			InputConstants.KEY_P,
			CATEGORY
	));

	private ClientConfig config;
	private ModuleManager modules;
	private CombatModule combat;

	@Override
	public void onInitializeClient() {
		Path configPath = FabricLoader.getInstance().getConfigDir().resolve("humanclient.properties");
		config = ClientConfig.load(configPath);
		if (config.loadError() != null) {
			LOGGER.warn("Could not read {}; using safe defaults: {}", configPath, config.loadError());
		}

		combat = new CombatModule(config.combat());
		modules = new ModuleManager(combat);
		new HudOverlay(modules).register();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openMenu.consumeClick()) {
				client.gui.setScreen(new ModuleScreen(modules, config));
			}
			while (toggleCombat.consumeClick()) {
				combat.toggle();
				saveConfig();
				if (client.player != null) {
					client.player.sendSystemMessage(Component.literal(
							"Human Client: Auto Combat " + (combat.isEnabled() ? "enabled" : "disabled")
					));
				}
			}
			modules.tick(client);
		});

		Runtime.getRuntime().addShutdownHook(new Thread(this::saveConfig, "humanclient-config-save"));
		LOGGER.info("Human Client initialized for Minecraft 26.3; Auto Combat is {}",
				combat.isEnabled() ? "enabled" : "disabled");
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
