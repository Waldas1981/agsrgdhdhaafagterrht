package dev.humanclient.core;

import java.util.Properties;

/**
 * Validated, persistable settings shared by the client modules.
 *
 * <p>The class deliberately has no Minecraft dependencies so configuration and
 * decision behavior can be tested without launching a game.</p>
 */
public final class CombatSettings {
	public static final String ENABLED = "combat.enabled";
	public static final String REACTION_TICKS = "combat.reaction_ticks";
	public static final String ATTACK_COOLDOWN_TICKS = "combat.attack_cooldown_ticks";
	public static final String RANGE = "combat.range";
	public static final String TARGET_RANGE = "combat.target_range";
	public static final String MIN_CHARGE = "combat.min_charge";
	public static final String MAX_TURN_DEGREES = "combat.max_turn_degrees";
	public static final String AIM_SMOOTHING = "combat.aim_smoothing";
	public static final String REQUIRE_LINE_OF_SIGHT = "combat.require_line_of_sight";
	public static final String RANDOMIZE_AIM = "combat.randomize_aim";
	public static final String APPROACH = "combat.approach";
	public static final String RETREAT = "combat.retreat";
	public static final String STRAFE = "combat.strafe";
	public static final String CRITICAL_HITS = "combat.critical_hits";
	public static final String AUTO_SPRINT = "movement.auto_sprint";
	public static final String AUTO_JUMP = "movement.auto_jump";
	public static final String TOTEM_HEALTH = "utility.totem_health";
	public static final String FOOD_LEVEL = "utility.food_level";
	public static final String GAME_SENSE_RANGE = "game_sense.range";
	public static final String HUD_ENABLED = "hud.enabled";

	private boolean enabled;
	private int reactionTicks = 4;
	private int attackCooldownTicks = 8;
	private double range = 3.0;
	private double targetRange = 8.0;
	private double minCharge = 0.85;
	private double maxTurnDegrees = 12.0;
	private double aimSmoothing = 0.35;
	private boolean requireLineOfSight = true;
	private boolean randomizeAim = true;
	private boolean approach = true;
	private boolean retreat = true;
	private boolean strafe = true;
	private boolean criticalHits;
	private boolean autoSprint = true;
	private boolean autoJump = true;
	private double totemHealth = 8.0;
	private double foodLevel = 18.0;
	private double gameSenseRange = 16.0;
	private boolean hudEnabled = true;

	public boolean enabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public int reactionTicks() {
		return reactionTicks;
	}

	public void setReactionTicks(int value) {
		reactionTicks = requireInt(value, 0, 40, "reactionTicks");
	}

	public int attackCooldownTicks() {
		return attackCooldownTicks;
	}

	public void setAttackCooldownTicks(int value) {
		attackCooldownTicks = requireInt(value, 1, 40, "attackCooldownTicks");
	}

	public double range() {
		return range;
	}

	public void setRange(double value) {
		range = requireDouble(value, 1.0, 6.0, "range");
	}

	public double targetRange() {
		return targetRange;
	}

	public void setTargetRange(double value) {
		targetRange = requireDouble(value, 3.0, 16.0, "targetRange");
	}

	public double minCharge() {
		return minCharge;
	}

	public void setMinCharge(double value) {
		minCharge = requireDouble(value, 0.0, 1.0, "minCharge");
	}

	public double maxTurnDegrees() {
		return maxTurnDegrees;
	}

	public void setMaxTurnDegrees(double value) {
		maxTurnDegrees = requireDouble(value, 1.0, 180.0, "maxTurnDegrees");
	}

	public double aimSmoothing() {
		return aimSmoothing;
	}

	public void setAimSmoothing(double value) {
		aimSmoothing = requireDouble(value, 0.05, 1.0, "aimSmoothing");
	}

	public boolean requireLineOfSight() {
		return requireLineOfSight;
	}

	public void setRequireLineOfSight(boolean value) {
		requireLineOfSight = value;
	}

	public boolean randomizeAim() {
		return randomizeAim;
	}

	public void setRandomizeAim(boolean value) {
		randomizeAim = value;
	}

	public boolean approach() {
		return approach;
	}

	public void setApproach(boolean value) {
		approach = value;
	}

	public boolean retreat() {
		return retreat;
	}

	public void setRetreat(boolean value) {
		retreat = value;
	}

	public boolean strafe() {
		return strafe;
	}

	public void setStrafe(boolean value) {
		strafe = value;
	}

	public boolean criticalHits() {
		return criticalHits;
	}

	public void setCriticalHits(boolean value) {
		criticalHits = value;
	}

	public boolean autoSprint() {
		return autoSprint;
	}

	public void setAutoSprint(boolean value) {
		autoSprint = value;
	}

	public boolean autoJump() {
		return autoJump;
	}

	public void setAutoJump(boolean value) {
		autoJump = value;
	}

	public double totemHealth() {
		return totemHealth;
	}

	public void setTotemHealth(double value) {
		totemHealth = requireDouble(value, 1.0, 20.0, "totemHealth");
	}

	public double foodLevel() {
		return foodLevel;
	}

	public void setFoodLevel(double value) {
		foodLevel = requireDouble(value, 1.0, 20.0, "foodLevel");
	}

	public double gameSenseRange() {
		return gameSenseRange;
	}

	public void setGameSenseRange(double value) {
		gameSenseRange = requireDouble(value, 4.0, 32.0, "gameSenseRange");
	}

	public boolean hudEnabled() {
		return hudEnabled;
	}

	public void setHudEnabled(boolean value) {
		hudEnabled = value;
	}

	/** Loads values defensively; malformed or out-of-range values fall back safely. */
	public void load(Properties properties) {
		if (properties == null) {
			return;
		}
		enabled = booleanValue(properties, ENABLED, enabled);
		setReactionTicks(clampedInt(properties, REACTION_TICKS, reactionTicks, 0, 40));
		setAttackCooldownTicks(clampedInt(properties, ATTACK_COOLDOWN_TICKS, attackCooldownTicks, 1, 40));
		setRange(clampedDouble(properties, RANGE, range, 1.0, 6.0));
		setTargetRange(clampedDouble(properties, TARGET_RANGE, targetRange, 3.0, 16.0));
		setMinCharge(clampedDouble(properties, MIN_CHARGE, minCharge, 0.0, 1.0));
		setMaxTurnDegrees(clampedDouble(properties, MAX_TURN_DEGREES, maxTurnDegrees, 1.0, 180.0));
		setAimSmoothing(clampedDouble(properties, AIM_SMOOTHING, aimSmoothing, 0.05, 1.0));
		setRequireLineOfSight(booleanValue(properties, REQUIRE_LINE_OF_SIGHT, requireLineOfSight));
		setRandomizeAim(booleanValue(properties, RANDOMIZE_AIM, randomizeAim));
		setApproach(booleanValue(properties, APPROACH, approach));
		setRetreat(booleanValue(properties, RETREAT, retreat));
		setStrafe(booleanValue(properties, STRAFE, strafe));
		setCriticalHits(booleanValue(properties, CRITICAL_HITS, criticalHits));
		setAutoSprint(booleanValue(properties, AUTO_SPRINT, autoSprint));
		setAutoJump(booleanValue(properties, AUTO_JUMP, autoJump));
		setTotemHealth(clampedDouble(properties, TOTEM_HEALTH, totemHealth, 1.0, 20.0));
		setFoodLevel(clampedDouble(properties, FOOD_LEVEL, foodLevel, 1.0, 20.0));
		setGameSenseRange(clampedDouble(properties, GAME_SENSE_RANGE, gameSenseRange, 4.0, 32.0));
		setHudEnabled(booleanValue(properties, HUD_ENABLED, hudEnabled));
	}

	public Properties toProperties() {
		Properties properties = new Properties();
		properties.setProperty(ENABLED, Boolean.toString(enabled));
		properties.setProperty(REACTION_TICKS, Integer.toString(reactionTicks));
		properties.setProperty(ATTACK_COOLDOWN_TICKS, Integer.toString(attackCooldownTicks));
		properties.setProperty(RANGE, Double.toString(range));
		properties.setProperty(TARGET_RANGE, Double.toString(targetRange));
		properties.setProperty(MIN_CHARGE, Double.toString(minCharge));
		properties.setProperty(MAX_TURN_DEGREES, Double.toString(maxTurnDegrees));
		properties.setProperty(AIM_SMOOTHING, Double.toString(aimSmoothing));
		properties.setProperty(REQUIRE_LINE_OF_SIGHT, Boolean.toString(requireLineOfSight));
		properties.setProperty(RANDOMIZE_AIM, Boolean.toString(randomizeAim));
		properties.setProperty(APPROACH, Boolean.toString(approach));
		properties.setProperty(RETREAT, Boolean.toString(retreat));
		properties.setProperty(STRAFE, Boolean.toString(strafe));
		properties.setProperty(CRITICAL_HITS, Boolean.toString(criticalHits));
		properties.setProperty(AUTO_SPRINT, Boolean.toString(autoSprint));
		properties.setProperty(AUTO_JUMP, Boolean.toString(autoJump));
		properties.setProperty(TOTEM_HEALTH, Double.toString(totemHealth));
		properties.setProperty(FOOD_LEVEL, Double.toString(foodLevel));
		properties.setProperty(GAME_SENSE_RANGE, Double.toString(gameSenseRange));
		properties.setProperty(HUD_ENABLED, Boolean.toString(hudEnabled));
		return properties;
	}

	private static int clampedInt(Properties properties, String key, int fallback, int minimum, int maximum) {
		String value = properties.getProperty(key);
		if (value == null) {
			return fallback;
		}
		try {
			return Math.max(minimum, Math.min(maximum, Integer.parseInt(value.trim())));
		} catch (NumberFormatException exception) {
			return fallback;
		}
	}

	private static double clampedDouble(Properties properties, String key, double fallback, double minimum, double maximum) {
		String value = properties.getProperty(key);
		if (value == null) {
			return fallback;
		}
		try {
			double parsed = Double.parseDouble(value.trim());
			if (!Double.isFinite(parsed)) {
				return fallback;
			}
			return Math.max(minimum, Math.min(maximum, parsed));
		} catch (NumberFormatException exception) {
			return fallback;
		}
	}

	private static boolean booleanValue(Properties properties, String key, boolean fallback) {
		String value = properties.getProperty(key);
		if (value == null) {
			return fallback;
		}
		if (value.equalsIgnoreCase("true")) {
			return true;
		}
		if (value.equalsIgnoreCase("false")) {
			return false;
		}
		return fallback;
	}

	private static int requireInt(int value, int minimum, int maximum, String name) {
		if (value < minimum || value > maximum) {
			throw new IllegalArgumentException(name + " must be between " + minimum + " and " + maximum);
		}
		return value;
	}

	private static double requireDouble(double value, double minimum, double maximum, String name) {
		if (!Double.isFinite(value) || value < minimum || value > maximum) {
			throw new IllegalArgumentException(name + " must be between " + minimum + " and " + maximum);
		}
		return value;
	}
}
