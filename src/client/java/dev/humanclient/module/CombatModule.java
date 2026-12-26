package dev.humanclient.module;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import dev.humanclient.core.CombatMath;
import dev.humanclient.core.CombatPlanner;
import dev.humanclient.core.CombatSettings;
import dev.humanclient.core.GameSense;
import dev.humanclient.game.GameSenseTracker;
import dev.humanclient.input.ClientInput;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * A client-side modern-PvP assistant using Minecraft's normal attack method.
 * It does not alter damage, reach, packets, or server-side validation.
 */
public final class CombatModule extends Module {
	private static final int CRIT_TIMEOUT_TICKS = 12;

	private final CombatSettings settings;
	private final ClientInput input;
	private final GameSenseTracker tracker;
	private final Random random = new Random();
	private Player target;
	private int reactionTicks;
	private int cooldownTicks;
	private int strafeTick;
	private int criticalTicks;
	private boolean criticalPending;
	private double jitterYaw;
	private double jitterPitch;

	public CombatModule(CombatSettings settings, ClientInput input, GameSenseTracker tracker) {
		super(
				"combat",
				"Auto Combat",
				"Combat",
				"Targeting, smoothed aim, approach/strafe/retreat, and charged attacks",
				settings.enabled()
		);
		this.settings = settings;
		this.input = input;
		this.tracker = tracker;
	}

	@Override
	protected void onEnable() {
		settings.setEnabled(true);
		reset();
	}

	@Override
	protected void onDisable() {
		settings.setEnabled(false);
		reset();
		input.release(this);
	}

	@Override
	protected void onPause() {
		criticalPending = false;
		input.release(this);
	}

	@Override
	public void tick(Minecraft client) {
		LocalPlayer player = client.player;
		if (!canRun(client, player)) {
			reset();
			input.release(this);
			return;
		}

		if (cooldownTicks > 0) {
			cooldownTicks--;
		}
		strafeTick++;

		List<GameSense.ThreatInfo> threats = tracker.readThreats(client, player, settings.targetRange());
		Optional<GameSense.ThreatInfo> selected = GameSense.selectTarget(
				threats,
				settings.targetRange(),
				settings.requireLineOfSight()
		);
		Player nextTarget = selected.map(info -> tracker.resolveTarget(client, player, info)).orElse(null);
		if (nextTarget == null) {
			target = null;
			reactionTicks = 0;
			criticalPending = false;
			input.release(this);
			return;
		}

		if (target != nextTarget) {
			target = nextTarget;
			reactionTicks = randomReaction();
			criticalPending = false;
			criticalTicks = 0;
			rollAimJitter();
		}

		updateMovement(client, player, target);
		aimAt(player, target);

		if (criticalPending) {
			tickCriticalHit(client, player);
			return;
		}
		if (reactionTicks > 0) {
			reactionTicks--;
			return;
		}

		double charge = player.getAttackStrengthScale(0.0F);
		if (!canAttack(player, target, charge)) {
			return;
		}
		if (CombatPlanner.canStartCriticalJump(
				player.onGround(),
				player.isSprinting(),
				charge,
				settings
		)) {
			criticalPending = true;
			criticalTicks = 0;
			input.setKey(client.options.keyJump, true, this);
			return;
		}
		attack(client, player, target, charge);
	}

	private void tickCriticalHit(Minecraft client, LocalPlayer player) {
		criticalTicks++;
		double charge = player.getAttackStrengthScale(0.0F);
		boolean falling = CombatPlanner.isFallingForCritical(player.getDeltaMovement().y);
		if (!player.onGround() && falling && canAttack(player, target, charge)) {
			criticalPending = false;
			input.setKey(client.options.keyJump, false, this);
			attack(client, player, target, charge);
			return;
		}
		if (criticalTicks >= CRIT_TIMEOUT_TICKS) {
			// Do not get stuck jumping forever if a block or server rule prevents a crit.
			criticalPending = false;
			input.setKey(client.options.keyJump, false, this);
			if (canAttack(player, target, charge)) {
				attack(client, player, target, charge);
			}
		}
	}

	private void attack(Minecraft client, LocalPlayer player, Player target, double charge) {
		if (!canAttack(player, target, charge)) {
			return;
		}
		// This sends the ordinary client attack interaction. The server remains
		// responsible for reach, cooldown, line-of-sight, and damage validation.
		client.gameMode.attack(player, target);
		cooldownTicks = randomCooldown();
		criticalPending = false;
		input.setKey(client.options.keyJump, false, this);
	}

	private boolean canRun(Minecraft client, LocalPlayer player) {
		return player != null && client.level != null && client.gameMode != null
				&& client.gui.screen() == null && player.isAlive() && !player.isSpectator();
	}

	private boolean canAttack(LocalPlayer player, Player target, double charge) {
		if (target == null || !target.isAlive() || target.isSpectator() || player.isAlliedTo(target)) {
			return false;
		}
		if (cooldownTicks > 0 || !CombatPlanner.canAttack(player.distanceTo(target), charge, settings)) {
			return false;
		}
		return !settings.requireLineOfSight() || player.hasLineOfSight(target);
	}

	private void updateMovement(Minecraft client, LocalPlayer player, Player target) {
		CombatPlanner.Movement movement = CombatPlanner.movementFor(
				player.distanceTo(target),
				strafeTick,
				settings
		);
		input.setKey(client.options.keyUp, movement == CombatPlanner.Movement.APPROACH, this);
		input.setKey(client.options.keyDown, movement == CombatPlanner.Movement.RETREAT, this);
		input.setKey(client.options.keyLeft, movement == CombatPlanner.Movement.STRAFE_LEFT, this);
		input.setKey(client.options.keyRight, movement == CombatPlanner.Movement.STRAFE_RIGHT, this);
	}

	private void aimAt(LocalPlayer player, Player target) {
		Vec3 eye = player.getEyePosition();
		Vec3 center = target.getBoundingBox().getCenter();
		double dx = center.x - eye.x;
		double dy = center.y - eye.y;
		double dz = center.z - eye.z;
		double horizontal = Math.sqrt(dx * dx + dz * dz);
		double wantedYaw = CombatMath.yawTo(dx, dz) + jitterYaw;
		double wantedPitch = CombatMath.pitchTo(dy, horizontal) + jitterPitch;
		CombatMath.Rotation rotation = CombatMath.smoothRotation(
				player.getYRot(),
				player.getXRot(),
				wantedYaw,
				wantedPitch,
				settings.maxTurnDegrees(),
				settings.aimSmoothing()
		);
		player.setYRot((float) rotation.yaw());
		player.setXRot((float) rotation.pitch());
	}

	private void rollAimJitter() {
		if (settings.randomizeAim()) {
			jitterYaw = (random.nextDouble() - 0.5) * 0.8;
			jitterPitch = (random.nextDouble() - 0.5) * 0.5;
		} else {
			jitterYaw = 0.0;
			jitterPitch = 0.0;
		}
	}

	private int randomReaction() {
		return settings.reactionTicks() + random.nextInt(3);
	}

	private int randomCooldown() {
		return settings.attackCooldownTicks() + random.nextInt(3);
	}

	public String targetName() {
		return target == null ? "none" : target.getGameProfile().name();
	}

	public float targetHealth() {
		return target == null ? 0.0F : target.getHealth();
	}

	private void reset() {
		target = null;
		reactionTicks = 0;
		cooldownTicks = 0;
		strafeTick = 0;
		criticalTicks = 0;
		criticalPending = false;
		jitterYaw = 0.0;
		jitterPitch = 0.0;
	}
}
