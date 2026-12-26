package dev.humanclient.module;

import dev.humanclient.core.CombatSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Selects a real hotbar food and uses it through the normal client interaction. */
public final class AutoFoodModule extends Module {
	private static final int USE_GRACE_TICKS = 5;

	private final CombatSettings settings;
	private int originalSlot = -1;
	private int useGrace;
	private boolean eating;

	public AutoFoodModule(CombatSettings settings, boolean enabled) {
		super(
				"auto_food",
				"Auto Eat",
				"Utility",
				"Selects apple, bread, cooked beef, or golden apple at low food level",
				enabled
		);
		this.settings = settings;
	}

	@Override
	protected void onDisable() {
		restoreSelection(Minecraft.getInstance());
		eating = false;
	}

	@Override
	public void tick(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null || client.level == null || client.gameMode == null
				|| client.gui.screen() != null || !player.isAlive() || player.isSpectator()) {
			restoreSelection(client);
			eating = false;
			return;
		}

		if (player.isUsingItem()) {
			eating = true;
			useGrace = 0;
			return;
		}
		if (eating) {
			restoreSelection(client);
			eating = false;
			return;
		}
		if (originalSlot >= 0) {
			useGrace++;
			if (useGrace < USE_GRACE_TICKS) {
				return;
			}
			restoreSelection(client);
		}
		if (player.getFoodData().getFoodLevel() >= settings.foodLevel()) {
			return;
		}

		Inventory inventory = player.getInventory();
		int foodSlot = findFood(inventory);
		if (foodSlot < 0) {
			return;
		}
		originalSlot = inventory.getSelectedSlot();
		inventory.setSelectedSlot(foodSlot);
		useGrace = 0;
		client.gameMode.useItem(player, InteractionHand.MAIN_HAND);
	}

	private int findFood(Inventory inventory) {
		for (int slot = 0; slot < 9; slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack.is(Items.APPLE) || stack.is(Items.BREAD)
					|| stack.is(Items.COOKED_BEEF) || stack.is(Items.GOLDEN_APPLE)) {
				return slot;
			}
		}
		return -1;
	}

	private void restoreSelection(Minecraft client) {
		if (client != null && client.player != null && originalSlot >= 0) {
			client.player.getInventory().setSelectedSlot(originalSlot);
		}
		originalSlot = -1;
		useGrace = 0;
	}
}
