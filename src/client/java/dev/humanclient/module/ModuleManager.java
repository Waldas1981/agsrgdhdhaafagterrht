package dev.humanclient.module;

import java.util.List;
import java.util.Objects;

import dev.humanclient.HumanClient;
import net.minecraft.client.Minecraft;

/** Owns the module list and dispatches ticks only to enabled modules. */
public final class ModuleManager {
	private final List<Module> modules;
	private Runnable changeListener = () -> {
	};

	public ModuleManager(Module... modules) {
		this.modules = List.of(modules);
		for (Module module : this.modules) {
			module.setChangeListener(this::moduleChanged);
		}
	}

	public List<Module> modules() {
		return modules;
	}

	public Module get(String id) {
		Objects.requireNonNull(id, "id");
		return modules.stream()
				.filter(module -> module.id().equals(id))
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("Unknown module: " + id));
	}

	public void setChangeListener(Runnable changeListener) {
		this.changeListener = changeListener == null ? () -> {
		} : changeListener;
	}

	public void tick(Minecraft client) {
		for (Module module : modules) {
			if (!module.isEnabled()) {
				continue;
			}
			try {
				module.tick(client);
			} catch (RuntimeException exception) {
				HumanClient.LOGGER.warn("Disabling failing module {}", module.id(), exception);
				try {
					module.setEnabled(false);
				} catch (RuntimeException disableException) {
					HumanClient.LOGGER.warn("Could not cleanly disable module {}", module.id(), disableException);
				}
			}
		}
	}

	public void pause() {
		for (Module module : modules) {
			module.pause();
		}
	}

	public void disableAll() {
		for (Module module : modules) {
			if (module.isEnabled()) {
				module.setEnabled(false);
			}
		}
	}

	private void moduleChanged() {
		changeListener.run();
	}
}
