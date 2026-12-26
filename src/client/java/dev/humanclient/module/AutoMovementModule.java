package dev.humanclient.module;

import dev.humanclient.core.CombatSettings;
import dev.humanclient.input.ClientInput;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Automatic sprinting and obstacle jumps using ordinary key mappings. */
public final class AutoMovementModule extends Module {
	private final CombatSettings settings;
	private final ClientInput input;
	private int jumpCooldown;

	public AutoMovementModule(CombatSettings settings, ClientInput input, boolean enabled) {
		super(
				"movement",
				"Auto Movement",
				"Movement",
				"Sprints while moving and pulses jump against obstacles",
				enabled
		);
		this.settings = settings;
		this.input = input;
	}

	@Override
	protected void onEnable() {
		jumpCooldown = 0;
	}

	@Override
	protected void onDisable() {
		jumpCooldown = 0;
		input.release(this);
	}

	@Override
	protected void onPause() {
		input.release(this);
	}

	@Override
	public void tick(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || client.level == null || client.gui.screen() != null
				|| !player.isAlive() || player.isSpectator()) {
			input.release(this);
			return;
		}

		boolean moving = input.hasMovementInput(client);
		boolean sprint = settings.autoSprint()
				&& moving
				&& !player.isUsingItem()
				&& player.getFoodData().getFoodLevel() > 6;
		input.setKey(client.options.keySprint, sprint, this);

		boolean jump = settings.autoJump()
				&& player.onGround()
				&& player.horizontalCollision
				&& jumpCooldown == 0;
		if (jump) {
			jumpCooldown = 6;
		} else if (jumpCooldown > 0) {
			jumpCooldown--;
		}
		input.setKey(client.options.keyJump, jump, this);
	}
}
