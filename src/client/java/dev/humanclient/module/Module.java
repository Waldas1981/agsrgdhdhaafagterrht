package dev.humanclient.module;

import dev.humanclient.core.ModuleState;
import net.minecraft.client.Minecraft;

/** Base class for client modules with a stable id and an enable/disable lifecycle. */
public abstract class Module {
	private final String id;
	private final String name;
	private final String category;
	private final String description;
	private final ModuleState state;
	private Runnable changeListener = () -> {
	};

	protected Module(String id, String name, boolean enabled) {
		this(id, name, "General", "", enabled);
	}

	protected Module(String id, String name, String category, String description, boolean enabled) {
		this.id = id;
		this.name = name;
		this.category = category;
		this.description = description;
		this.state = new ModuleState(id, enabled);
	}

	public final String id() {
		return id;
	}

	public final String name() {
		return name;
	}

	public final String category() {
		return category;
	}

	public final String description() {
		return description;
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
		changeListener.run();
	}

	public final void setChangeListener(Runnable changeListener) {
		this.changeListener = changeListener == null ? () -> {
		} : changeListener;
	}

	/** Releases automated inputs without changing the user's enabled-module choices. */
	public final void pause() {
		onPause();
	}

	protected void onEnable() {
	}

	protected void onDisable() {
	}

	protected void onPause() {
	}

	public abstract void tick(Minecraft client);
}
