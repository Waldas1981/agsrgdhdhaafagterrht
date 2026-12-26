package dev.humanclient.core;

import java.nio.file.Path;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CombatSettingsTest {
	@TempDir
	Path temporaryDirectory;

	@Test
	void defaultsToDisabledAndSafeCombatSettings() {
		CombatSettings settings = new CombatSettings();
		assertFalse(settings.enabled());
		assertEquals(4, settings.reactionTicks());
		assertEquals(3.0, settings.range());
		assertTrue(settings.requireLineOfSight());
		assertTrue(settings.approach());
	}

	@Test
	void validatesProgrammaticValues() {
		CombatSettings settings = new CombatSettings();
		assertThrows(IllegalArgumentException.class, () -> settings.setRange(0.0));
		assertThrows(IllegalArgumentException.class, () -> settings.setMinCharge(Double.NaN));
		assertThrows(IllegalArgumentException.class, () -> settings.setReactionTicks(-1));
	}

	@Test
	void configurationRoundTripsThroughDisk() {
		Path file = temporaryDirectory.resolve("nested/settings.properties");
		ClientConfig config = ClientConfig.load(file);
		config.combat().setEnabled(true);
		config.combat().setReactionTicks(7);
		config.combat().setRange(2.5);
		config.combat().setMinCharge(0.75);
		config.combat().setRandomizeAim(false);
		config.combat().setApproach(false);
		config.save();

		ClientConfig loaded = ClientConfig.load(file);
		assertNull(loaded.loadError());
		assertTrue(loaded.combat().enabled());
		assertEquals(7, loaded.combat().reactionTicks());
		assertEquals(2.5, loaded.combat().range());
		assertEquals(0.75, loaded.combat().minCharge());
		assertFalse(loaded.combat().randomizeAim());
		assertFalse(loaded.combat().approach());
	}

	@Test
	void malformedPropertiesUseSafeFallbacks() {
		Properties properties = new Properties();
		properties.setProperty(CombatSettings.RANGE, "not-a-number");
		properties.setProperty(CombatSettings.MIN_CHARGE, "NaN");
		properties.setProperty(CombatSettings.REACTION_TICKS, "999");
		CombatSettings settings = new CombatSettings();
		settings.load(properties);
		assertEquals(3.0, settings.range());
		assertEquals(0.85, settings.minCharge());
		assertEquals(40, settings.reactionTicks());
	}

	@Test
	void moduleStateTogglesAndValidatesIds() {
		ModuleState state = new ModuleState("combat", false);
		state.toggle();
		assertTrue(state.isEnabled());
		state.setEnabled(false);
		assertFalse(state.isEnabled());
		assertThrows(IllegalArgumentException.class, () -> new ModuleState(" ", false));
	}
}
