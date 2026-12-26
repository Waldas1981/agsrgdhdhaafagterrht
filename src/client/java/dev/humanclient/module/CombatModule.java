package dev.humanclient.module;

import java.util.Random;

import dev.humanclient.core.CombatMath;
import dev.humanclient.core.CombatSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * A client-side combat assistant using Minecraft's normal attack method.
 * It does not alter damage, reach, packets, or server-side validation.
 */
public final class CombatModule extends Module {
	private final CombatSettings settings;
	private final Random random = new Random();
	private Player target;
	private int reactionTicks;
	private int cooldownTicks;
	private double jitterYaw;
	private double jitterPitch;

	public CombatModule(CombatSettings settings) {
		super("combat", "Auto Combat", settings.enabled());
		this.settings = settings;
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
	}

	@Override
	public void tick(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || client.level == null || client.gameMode == null
				|| client.gui.screen() != null || !player.isAlive() || player.isSpectator()) {
			reset();
			return;
		}

		if (cooldownTicks > 0) {
			cooldownTicks--;
		}

		Player nextTarget = findTarget(client, player);
		if (nextTarget == null) {
			target = null;
			reactionTicks = 0;
			return;
		}

		if (target != nextTarget) {
			target = nextTarget;
			reactionTicks = randomReaction();
			rollAimJitter();
			aimAt(player, target);
			return;
		}

		if (reactionTicks > 0) {
			reactionTicks--;
			aimAt(player, target);
			return;
		}

		aimAt(player, target);
		if (!canAttack(player, target)) {
			return;
		}

		// This sends the ordinary client attack interaction. The server remains
		// responsible for reach, cooldown, line-of-sight, and damage validation.
		client.gameMode.attack(player, target);
		cooldownTicks = randomCooldown();
	}

	private Player findTarget(Minecraft client, LocalPlayer player) {
		Player closest = null;
		double closestDistance = Double.MAX_VALUE;
		for (Player candidate : client.level.players()) {
			if (candidate == player || !candidate.isAlive() || candidate.isSpectator()
					|| player.isAlliedTo(candidate)) {
				continue;
			}
			double distanceSquared = player.distanceToSqr(candidate);
			if (!CombatMath.withinRange(distanceSquared, settings.range())) {
				continue;
			}
			if (settings.requireLineOfSight() && !player.hasLineOfSight(candidate)) {
				continue;
			}
			if (distanceSquared < closestDistance) {
				closest = candidate;
				closestDistance = distanceSquared;
			}
		}
		return closest;
	}

	private boolean canAttack(LocalPlayer player, Player target) {
		if (!target.isAlive() || target.isSpectator() || player.isAlliedTo(target)) {
			return false;
		}
		if (!CombatMath.withinRange(player.distanceToSqr(target), settings.range())) {
			return false;
		}
		if (settings.requireLineOfSight() && !player.hasLineOfSight(target)) {
			return false;
		}
		return CombatMath.chargeReady(player.getAttackStrengthScale(0.0F), settings.minCharge());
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

	private void reset() {
		target = null;
		reactionTicks = 0;
		cooldownTicks = 0;
		jitterYaw = 0.0;
		jitterPitch = 0.0;
	}
}
