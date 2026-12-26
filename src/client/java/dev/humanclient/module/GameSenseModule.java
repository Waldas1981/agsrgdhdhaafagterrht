package dev.humanclient.module;

import dev.humanclient.core.CombatSettings;
import dev.humanclient.core.GameSense;
import dev.humanclient.game.GameSenseTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Maintains a compact, HUD-friendly model of nearby players and threats. */
public final class GameSenseModule extends Module {
	private final GameSenseTracker tracker;
	private final CombatSettings settings;
	private GameSense.Snapshot snapshot = new GameSense.Snapshot(0, "clear", 0.0, false);

	public GameSenseModule(CombatSettings settings, GameSenseTracker tracker, boolean enabled) {
		super(
				"game_sense",
				"Game Sense",
				"Awareness",
				"Tracks nearby players, distance, line of sight, and low-health warnings",
				enabled
		);
		this.settings = settings;
		this.tracker = tracker;
	}

	@Override
	protected void onDisable() {
		snapshot = new GameSense.Snapshot(0, "clear", 0.0, false);
	}

	@Override
	public void tick(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || client.level == null || !player.isAlive() || player.isSpectator()) {
			snapshot = new GameSense.Snapshot(0, "clear", 0.0, false);
			return;
		}
		snapshot = tracker.snapshot(
				client,
				player,
				settings.gameSenseRange(),
				settings.totemHealth()
		);
	}

	public GameSense.Snapshot snapshot() {
		return snapshot;
	}
}
