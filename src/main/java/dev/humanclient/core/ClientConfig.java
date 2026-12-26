package dev.humanclient.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

/** Loads and saves client settings without requiring Minecraft. */
public final class ClientConfig {
	public static final String MODULE_PREFIX = "module.";

	private final Path path;
	private final CombatSettings combatSettings;
	private final Map<String, Boolean> moduleStates;
	private final String loadError;

	private ClientConfig(
			Path path,
			CombatSettings combatSettings,
			Map<String, Boolean> moduleStates,
			String loadError
	) {
		this.path = path.toAbsolutePath().normalize();
		this.combatSettings = combatSettings;
		this.moduleStates = moduleStates;
		this.loadError = loadError;
	}

	public static ClientConfig load(Path path) {
		Objects.requireNonNull(path, "path");
		CombatSettings settings = new CombatSettings();
		Map<String, Boolean> moduleStates = new LinkedHashMap<>();
		String error = null;
		if (Files.exists(path)) {
			Properties properties = new Properties();
			try (InputStream input = Files.newInputStream(path)) {
				properties.load(input);
				settings.load(properties);
				for (String key : properties.stringPropertyNames()) {
					if (!key.startsWith(MODULE_PREFIX)) {
						continue;
					}
					String id = key.substring(MODULE_PREFIX.length()).trim();
					String value = properties.getProperty(key);
					if (!id.isEmpty() && value != null
							&& (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false"))) {
						moduleStates.put(id, Boolean.parseBoolean(value));
					}
				}
			} catch (IOException | RuntimeException exception) {
				error = exception.getMessage() == null
						? exception.getClass().getSimpleName()
						: exception.getMessage();
			}
		}
		return new ClientConfig(path, settings, moduleStates, error);
	}

	public CombatSettings combat() {
		return combatSettings;
	}

	public boolean moduleEnabled(String id, boolean fallback) {
		return moduleStates.getOrDefault(Objects.requireNonNull(id, "id"), fallback);
	}

	public void setModuleEnabled(String id, boolean enabled) {
		moduleStates.put(Objects.requireNonNull(id, "id"), enabled);
	}

	public Map<String, Boolean> moduleStates() {
		return Collections.unmodifiableMap(moduleStates);
	}

	public String loadError() {
		return loadError;
	}

	public Path path() {
		return path;
	}

	public void save() {
		try {
			Files.createDirectories(path.getParent());
			Properties properties = combatSettings.toProperties();
			for (Map.Entry<String, Boolean> entry : moduleStates.entrySet()) {
				properties.setProperty(MODULE_PREFIX + entry.getKey(), Boolean.toString(entry.getValue()));
			}
			try (OutputStream output = Files.newOutputStream(path)) {
				properties.store(output, "Human Client settings");
			}
		} catch (IOException exception) {
			throw new UncheckedIOException("Could not save Human Client settings to " + path, exception);
		}
	}
}
