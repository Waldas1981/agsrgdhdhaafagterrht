package dev.humanclient.module;

import java.util.List;
import java.util.Objects;

import net.minecraft.client.Minecraft;

/** Owns the module list and dispatches ticks only to enabled modules. */
public final class ModuleManager {
	private final List<Module> modules;

	public ModuleManager(Module... modules) {
		this.modules = List.of(modules);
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

	public void tick(Minecraft client) {
		for (Module module : modules) {
			if (module.isEnabled()) {
				module.tick(client);
			}
		}
	}
}
