package dev.humanclient.module;

import dev.humanclient.core.CombatSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

/**
 * Warns at low health whether a totem is ready in the off-hand.
 * Vanilla, not this module, activates an off-hand totem on fatal damage.
 */
public final class AutoTotemModule extends Module {
	private final CombatSettings settings;
	private int warningCooldown;

	public AutoTotemModule(CombatSettings settings, boolean enabled) {
		super(
				"auto_totem",
				"Totem Guard",
				"Utility",
				"Warns at low health; keep a totem in the off-hand for vanilla activation",
				enabled
		);
		this.settings = settings;
	}

	@Override
	protected void onDisable() {
		warningCooldown = 0;
	}

	@Override
	public void tick(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || client.level == null || client.gui.screen() != null
				|| !player.isAlive() || player.isSpectator()) {
			return;
		}
		if (warningCooldown > 0) {
			warningCooldown--;
		}
		if (warningCooldown > 0 || player.getHealth() > settings.totemHealth()) {
			return;
		}

		boolean ready = player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
		player.sendSystemMessage(Component.literal("Human Client: Totem "
				+ (ready ? "ready in off-hand; vanilla will activate it on fatal damage"
				: "needed in off-hand")));
		warningCooldown = 100;
	}
}
