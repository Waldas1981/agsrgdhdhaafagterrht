package dev.humanclient.gametest;

import java.util.HashMap;
import java.util.Map;

import dev.humanclient.HumanClient;
import dev.humanclient.gui.ModuleScreen;
import dev.humanclient.gui.SettingsScreen;
import dev.humanclient.module.Module;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.sdl.SDLScancode;

/** Launches an actual client world and exercises the mod's screens and module lifecycle. */
public final class HumanClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!FabricLoader.getInstance().isModLoaded("humanclient")) {
			throw new AssertionError("Human Client was not loaded by Fabric");
		}

		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getConnection().waitForChunksRender();
			context.takeScreenshot("humanclient-singleplayer-test");

			context.getInput().pressKey(SDLScancode.SDL_SCANCODE_LEFTBRACKET);
			context.waitForScreen(ModuleScreen.class);
			context.takeScreenshot("humanclient-module-screen");

			context.runOnClient(client -> client.gui.setScreen(
					new SettingsScreen(HumanClient.getModules(), HumanClient.getConfig())));
			context.waitForScreen(SettingsScreen.class);
			context.takeScreenshot("humanclient-settings-screen");
			context.setScreen(() -> null);

			Map<String, Boolean> originalStates = new HashMap<>();
			context.runOnClient(client -> {
				if (HumanClient.getModules().modules().size() != 6) {
					throw new AssertionError("Expected six modules");
				}
				for (Module module : HumanClient.getModules().modules()) {
					originalStates.put(module.id(), module.isEnabled());
					module.setEnabled(true);
				}
			});
			context.waitTicks(5);
			context.runOnClient(client -> {
				for (Module module : HumanClient.getModules().modules()) {
					module.setEnabled(originalStates.get(module.id()));
				}
			});
			context.waitTicks(2);
		}
	}
}
