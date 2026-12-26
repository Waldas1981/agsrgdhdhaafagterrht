package dev.humanclient.core;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Minecraft-independent target and surroundings summaries. */
public final class GameSense {
	private GameSense() {
	}

	/** A player observed by the client; distance is measured in blocks. */
	public record ThreatInfo(UUID id, String name, double distance, float health, boolean lineOfSight) {
		public ThreatInfo {
			Objects.requireNonNull(id, "id");
			Objects.requireNonNull(name, "name");
			if (!Double.isFinite(distance) || distance < 0.0) {
				throw new IllegalArgumentException("distance must be finite and non-negative");
			}
			if (!Float.isFinite(health) || health < 0.0) {
				throw new IllegalArgumentException("health must be finite and non-negative");
			}
		}
	}

	/** A compact snapshot suitable for the HUD. */
	public record Snapshot(int nearbyPlayers, String closestName, double closestDistance, boolean lowHealth) {
		public Snapshot {
			if (nearbyPlayers < 0 || !Double.isFinite(closestDistance) || closestDistance < 0.0) {
				throw new IllegalArgumentException("invalid game-sense snapshot");
			}
		}
	}

	/**
	 * Selects the closest visible target, using lower health as a deterministic
	 * tie-breaker. The caller is responsible for ally/spectator filtering.
	 */
	public static Optional<ThreatInfo> selectTarget(
			List<ThreatInfo> threats,
			double maximumDistance,
			boolean requireLineOfSight
	) {
		Objects.requireNonNull(threats, "threats");
		if (!Double.isFinite(maximumDistance) || maximumDistance < 0.0) {
			throw new IllegalArgumentException("maximumDistance must be finite and non-negative");
		}
		return threats.stream()
				.filter(threat -> threat.distance() <= maximumDistance)
				.filter(threat -> !requireLineOfSight || threat.lineOfSight())
				.min((left, right) -> {
					int byDistance = Double.compare(left.distance(), right.distance());
					if (byDistance != 0) {
						return byDistance;
					}
					int byHealth = Float.compare(left.health(), right.health());
					if (byHealth != 0) {
						return byHealth;
					}
					return left.name().compareTo(right.name());
				});
	}

	public static Snapshot summarize(List<ThreatInfo> threats, float playerHealth, double lowHealthThreshold) {
		Objects.requireNonNull(threats, "threats");
		if (!Float.isFinite(playerHealth) || !Double.isFinite(lowHealthThreshold)) {
			throw new IllegalArgumentException("health values must be finite");
		}
		ThreatInfo closest = threats.stream()
				.min((left, right) -> Double.compare(left.distance(), right.distance()))
				.orElse(null);
		return new Snapshot(
				threats.size(),
				closest == null ? "clear" : closest.name(),
				closest == null ? 0.0 : closest.distance(),
				playerHealth <= lowHealthThreshold
		);
	}
}
