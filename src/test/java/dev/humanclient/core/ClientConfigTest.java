package dev.humanclient.core;

import java.nio.file.Path;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientConfigTest {
	@TempDir
	Path temporaryDirectory;

	@Test
	void moduleStatesAndExtendedSettingsRoundTrip() {
		Path file = temporaryDirectory.resolve("config.properties");
		ClientConfig config = ClientConfig.load(file);
		config.setModuleEnabled("combat", true);
		config.setModuleEnabled("auto_food", true);
		config.setModuleEnabled("auto_totem", false);
		config.combat().setCriticalHits(true);
		config.combat().setAutoSprint(false);
		config.combat().setTotemHealth(6.0);
		config.save();

		ClientConfig loaded = ClientConfig.load(file);
		assertNull(loaded.loadError());
		assertTrue(loaded.moduleEnabled("combat", false));
		assertTrue(loaded.moduleEnabled("auto_food", false));
		assertFalse(loaded.moduleEnabled("auto_totem", true));
		assertTrue(loaded.combat().criticalHits());
		assertFalse(loaded.combat().autoSprint());
		assertEquals(6.0, loaded.combat().totemHealth());
	}

	@Test
	void malformedModuleValuesAreIgnored() {
		Properties properties = new Properties();
		properties.setProperty(ClientConfig.MODULE_PREFIX + "combat", "not-a-boolean");
		ClientConfig config = ClientConfig.load(writeProperties(properties));
		assertTrue(config.moduleEnabled("combat", true));
		assertFalse(config.moduleEnabled("combat", false));
	}

	@Test
	void invalidExtendedValuesUseSafeFallbacks() {
		Properties properties = new Properties();
		properties.setProperty(CombatSettings.TOTEM_HEALTH, "NaN");
		properties.setProperty(CombatSettings.FOOD_LEVEL, "999");
		CombatSettings settings = new CombatSettings();
		settings.load(properties);
		assertEquals(8.0, settings.totemHealth());
		assertEquals(20.0, settings.foodLevel());
	}

	private Path writeProperties(Properties properties) {
		Path file = temporaryDirectory.resolve("malformed.properties");
		try {
			try (var output = java.nio.file.Files.newOutputStream(file)) {
				properties.store(output, "test");
			}
		} catch (java.io.IOException exception) {
			throw new java.io.UncheckedIOException(exception);
		}
		return file;
	}
}
