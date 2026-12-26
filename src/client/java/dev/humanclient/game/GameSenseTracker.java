package dev.humanclient.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import dev.humanclient.core.GameSense;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

/** Converts Minecraft player entities into testable game-sense snapshots. */
public final class GameSenseTracker {
	public List<GameSense.ThreatInfo> readThreats(
			Minecraft client,
			LocalPlayer player,
			double maximumDistance
	) {
		List<GameSense.ThreatInfo> threats = new ArrayList<>();
		if (client == null || client.level == null || player == null) {
			return threats;
		}
		for (Player candidate : client.level.players()) {
			if (candidate == player || !candidate.isAlive() || candidate.isSpectator()
					|| player.isAlliedTo(candidate)) {
				continue;
			}
			double distance = Math.sqrt(player.distanceToSqr(candidate));
			if (distance > maximumDistance) {
				continue;
			}
			threats.add(new GameSense.ThreatInfo(
					candidate.getUUID(),
					candidate.getGameProfile().name(),
					distance,
					candidate.getHealth(),
					player.hasLineOfSight(candidate)
			));
		}
		return threats;
	}

	public Player resolveTarget(Minecraft client, LocalPlayer player, GameSense.ThreatInfo target) {
		if (client == null || client.level == null || player == null || target == null) {
			return null;
		}
		Map<UUID, Player> players = new HashMap<>();
		for (Player candidate : client.level.players()) {
			players.put(candidate.getUUID(), candidate);
		}
		return players.get(target.id());
	}

	public GameSense.Snapshot snapshot(
			Minecraft client,
			LocalPlayer player,
			double range,
			double lowHealthThreshold
	) {
		return GameSense.summarize(readThreats(client, player, range), player.getHealth(), lowHealthThreshold);
	}
}
