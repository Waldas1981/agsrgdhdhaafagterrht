package dev.humanclient.module;

import dev.humanclient.core.CombatSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

/**
 * Uses a totem already held in the off-hand at a configurable health threshold.
 * It deliberately does not teleport inventory items or fabricate inventory packets.
 */
public final class AutoTotemModule extends Module {
	private final CombatSettings settings;
	private int useCooldown;

	public AutoTotemModule(CombatSettings settings, boolean enabled) {
		super(
				"auto_totem",
				"Totem Guard",
				"Utility",
				"Uses an off-hand totem at low health; keep the totem in the off-hand",
				enabled
		);
		this.settings = settings;
	}

	@Override
	protected void onDisable() {
		useCooldown = 0;
	}

	@Override
	public void tick(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || client.level == null || client.gameMode == null
				|| client.gui.screen() != null || !player.isAlive() || player.isSpectator()) {
			return;
		}
		if (useCooldown > 0) {
			useCooldown--;
		}
		if (useCooldown > 0 || player.isUsingItem()
				|| player.getHealth() > settings.totemHealth()
				|| !player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
			return;
		}
		client.gameMode.useItem(player, InteractionHand.OFF_HAND);
		useCooldown = 20;
	}
}
