package dev.humanclient.core;

import java.util.Objects;

/** A small, Minecraft-independent module state container. */
public final class ModuleState {
	private final String id;
	private boolean enabled;

	public ModuleState(String id, boolean enabled) {
		this.id = Objects.requireNonNull(id, "id");
		if (id.isBlank()) {
			throw new IllegalArgumentException("Module id cannot be blank");
		}
		this.enabled = enabled;
	}

	public String id() {
		return id;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public void toggle() {
		enabled = !enabled;
	}
}
