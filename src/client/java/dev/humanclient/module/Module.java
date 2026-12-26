package dev.humanclient.module;

import dev.humanclient.core.ModuleState;
import net.minecraft.client.Minecraft;

/** Base class for client modules with a stable id and an enable/disable lifecycle. */
public abstract class Module {
	private final String id;
	private final String name;
	private final ModuleState state;

	protected Module(String id, String name, boolean enabled) {
		this.id = id;
		this.name = name;
		this.state = new ModuleState(id, enabled);
	}

	public final String id() {
		return id;
	}

	public final String name() {
		return name;
	}

	public final boolean isEnabled() {
		return state.isEnabled();
	}

	public final void toggle() {
		setEnabled(!isEnabled());
	}

	public final void setEnabled(boolean enabled) {
		if (state.isEnabled() == enabled) {
			return;
		}
		state.setEnabled(enabled);
		if (enabled) {
			onEnable();
		} else {
			onDisable();
		}
	}

	protected void onEnable() {
	}

	protected void onDisable() {
	}

	public abstract void tick(Minecraft client);
}
