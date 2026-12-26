package dev.humanclient.gametest;

import com.mojang.blaze3d.platform.InputConstants;

import dev.humanclient.gui.ModuleScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;

/** Launches an actual client world and exercises the mod's key binding and screen. */
public final class HumanClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!FabricLoader.getInstance().isModLoaded("humanclient")) {
			throw new AssertionError("Human Client was not loaded by Fabric");
		}

		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getConnection().waitForChunksRender();
			context.takeScreenshot("humanclient-singleplayer-test");

			context.getInput().pressKey(InputConstants.KEY_RSHIFT);
			context.waitForScreen(ModuleScreen.class);
			context.takeScreenshot("humanclient-module-screen");
			context.setScreen(() -> null);
		}
	}
}
