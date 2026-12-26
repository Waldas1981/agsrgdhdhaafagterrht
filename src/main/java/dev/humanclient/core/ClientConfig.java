package dev.humanclient.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;

/** Loads and saves the client configuration without requiring Minecraft. */
public final class ClientConfig {
	private final Path path;
	private final CombatSettings combatSettings;
	private final String loadError;

	private ClientConfig(Path path, CombatSettings combatSettings, String loadError) {
		this.path = path.toAbsolutePath().normalize();
		this.combatSettings = combatSettings;
		this.loadError = loadError;
	}

	public static ClientConfig load(Path path) {
		Objects.requireNonNull(path, "path");
		CombatSettings settings = new CombatSettings();
		String error = null;
		if (Files.exists(path)) {
			Properties properties = new Properties();
			try (InputStream input = Files.newInputStream(path)) {
				properties.load(input);
				settings.load(properties);
			} catch (IOException | RuntimeException exception) {
				error = exception.getMessage() == null
						? exception.getClass().getSimpleName()
						: exception.getMessage();
			}
		}
		return new ClientConfig(path, settings, error);
	}

	public CombatSettings combat() {
		return combatSettings;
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
			try (OutputStream output = Files.newOutputStream(path)) {
				properties.store(output, "Human Client settings");
			}
		} catch (IOException exception) {
			throw new UncheckedIOException("Could not save Human Client settings to " + path, exception);
		}
	}
}
