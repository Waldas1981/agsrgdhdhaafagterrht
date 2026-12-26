package dev.humanclient.module;

import dev.humanclient.core.CombatSettings;
import net.minecraft.client.Minecraft;

/** Enables the combat module's optional jump-critical state machine. */
public final class AutoCritModule extends Module {
	private final CombatSettings settings;

	public AutoCritModule(CombatSettings settings, boolean enabled) {
		super(
				"auto_crit",
				"Jump Crits",
				"Combat",
				"Jumps before attacking and attacks while falling when charged",
				enabled
		);
		this.settings = settings;
	}

	@Override
	protected void onEnable() {
		settings.setCriticalHits(true);
	}

	@Override
	protected void onDisable() {
		settings.setCriticalHits(false);
	}

	@Override
	public void tick(Minecraft client) {
		// The combat module owns the actual jump/attack timing.
	}
}
