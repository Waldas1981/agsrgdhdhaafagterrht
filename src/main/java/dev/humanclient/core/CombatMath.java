package dev.humanclient.core;

/** Pure mathematical helpers used by the combat assistant. */
public final class CombatMath {
	private CombatMath() {
	}

	/** A yaw/pitch pair in degrees. */
	public record Rotation(double yaw, double pitch) {
		public Rotation {
			requireFinite(yaw, "yaw");
			requireFinite(pitch, "pitch");
		}
	}

	/** Wraps an angle to [-180, 180). */
	public static double wrapDegrees(double angle) {
		requireFinite(angle, "angle");
		double wrapped = angle % 360.0;
		if (wrapped >= 180.0) {
			wrapped -= 360.0;
		}
		if (wrapped < -180.0) {
			wrapped += 360.0;
		}
		return wrapped;
	}

	public static double clamp(double value, double minimum, double maximum) {
		requireFinite(value, "value");
		if (minimum > maximum) {
			throw new IllegalArgumentException("minimum must not exceed maximum");
		}
		return Math.max(minimum, Math.min(maximum, value));
	}

	/** Converts a horizontal offset to Minecraft's yaw convention. */
	public static double yawTo(double dx, double dz) {
		requireFinite(dx, "dx");
		requireFinite(dz, "dz");
		return Math.toDegrees(Math.atan2(dz, dx)) - 90.0;
	}

	/** Converts vertical and horizontal offsets to Minecraft's pitch convention. */
	public static double pitchTo(double dy, double horizontalDistance) {
		requireFinite(dy, "dy");
		requireFinite(horizontalDistance, "horizontalDistance");
		if (horizontalDistance < 0.0) {
			throw new IllegalArgumentException("horizontalDistance cannot be negative");
		}
		return -Math.toDegrees(Math.atan2(dy, horizontalDistance));
	}

	/**
	 * Moves a rotation towards a target without exceeding the per-tick turn limit.
	 * The smoothing value is in the range 0..1.
	 */
	public static Rotation smoothRotation(
			double currentYaw,
			double currentPitch,
			double targetYaw,
			double targetPitch,
			double maxTurnDegrees,
			double smoothing) {
		requireFinite(currentYaw, "currentYaw");
		requireFinite(currentPitch, "currentPitch");
		requireFinite(targetYaw, "targetYaw");
		requireFinite(targetPitch, "targetPitch");
		requireFinite(maxTurnDegrees, "maxTurnDegrees");
		requireFinite(smoothing, "smoothing");
		if (maxTurnDegrees < 0.0) {
			throw new IllegalArgumentException("maxTurnDegrees cannot be negative");
		}
		if (smoothing < 0.0 || smoothing > 1.0) {
			throw new IllegalArgumentException("smoothing must be between 0 and 1");
		}

		double yawDelta = wrapDegrees(targetYaw - currentYaw);
		double pitchDelta = clamp(targetPitch - currentPitch, -180.0, 180.0);
		double yawStep = clamp(yawDelta * smoothing, -maxTurnDegrees, maxTurnDegrees);
		double pitchStep = clamp(pitchDelta * smoothing, -maxTurnDegrees, maxTurnDegrees);
		return new Rotation(
				currentYaw + yawStep,
				clamp(currentPitch + pitchStep, -90.0, 90.0)
		);
	}

	public static boolean withinRange(double distanceSquared, double range) {
		requireFinite(distanceSquared, "distanceSquared");
		requireFinite(range, "range");
		if (distanceSquared < 0.0 || range < 0.0) {
			return false;
		}
		return distanceSquared <= range * range;
	}

	public static boolean chargeReady(double charge, double minimum) {
		requireFinite(charge, "charge");
		requireFinite(minimum, "minimum");
		return charge >= clamp(minimum, 0.0, 1.0);
	}

	private static void requireFinite(double value, String name) {
		if (!Double.isFinite(value)) {
			throw new IllegalArgumentException(name + " must be finite");
		}
	}
}
