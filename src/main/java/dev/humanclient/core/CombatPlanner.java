package dev.humanclient.core;

/** Pure modern-PvP movement and attack decisions used by the combat adapter. */
public final class CombatPlanner {
	private CombatPlanner() {
	}

	public enum Movement {
		APPROACH,
		RETREAT,
		STRAFE_LEFT,
		STRAFE_RIGHT,
		HOLD
	}

	/** Chooses a readable movement pattern without changing player velocity directly. */
	public static Movement movementFor(double distance, int tick, CombatSettings settings) {
		requireFinite(distance, "distance");
		if (distance > settings.range() + 0.35 && settings.approach()) {
			return Movement.APPROACH;
		}
		if (distance < settings.range() * 0.55 && settings.retreat()) {
			return Movement.RETREAT;
		}
		if (settings.strafe()) {
			return (Math.floorDiv(tick, 12) & 1) == 0 ? Movement.STRAFE_LEFT : Movement.STRAFE_RIGHT;
		}
		return Movement.HOLD;
	}

	public static boolean canAttack(double distance, double charge, CombatSettings settings) {
		requireFinite(distance, "distance");
		requireFinite(charge, "charge");
		return distance <= settings.range() && CombatMath.chargeReady(charge, settings.minCharge());
	}

	/** Modern Java critical hits require a falling player and sufficient charge. */
	public static boolean canStartCriticalJump(
			boolean onGround,
			boolean sprinting,
			double charge,
			CombatSettings settings
	) {
		requireFinite(charge, "charge");
		return settings.criticalHits()
				&& onGround
				&& !sprinting
				&& CombatMath.chargeReady(charge, 0.848);
	}

	public static boolean isFallingForCritical(double verticalVelocity) {
		requireFinite(verticalVelocity, "verticalVelocity");
		return verticalVelocity < 0.0;
	}

	private static void requireFinite(double value, String name) {
		if (!Double.isFinite(value)) {
			throw new IllegalArgumentException(name + " must be finite");
		}
	}
}
