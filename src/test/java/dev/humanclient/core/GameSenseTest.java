package dev.humanclient.core;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSenseTest {
	private static GameSense.ThreatInfo threat(String name, double distance, float health, boolean visible) {
		return new GameSense.ThreatInfo(UUID.nameUUIDFromBytes(name.getBytes()), name, distance, health, visible);
	}

	@Test
	void selectsClosestVisibleTarget() {
		GameSense.ThreatInfo far = threat("far", 5.0, 20.0F, true);
		GameSense.ThreatInfo near = threat("near", 2.0, 20.0F, true);
		GameSense.ThreatInfo hidden = threat("hidden", 1.0, 20.0F, false);
		assertEquals(near, GameSense.selectTarget(List.of(far, near, hidden), 8.0, true).orElseThrow());
	}

	@Test
	void canIgnoreLineOfSightAndUsesHealthAsTieBreaker() {
		GameSense.ThreatInfo healthy = threat("healthy", 2.0, 20.0F, false);
		GameSense.ThreatInfo wounded = threat("wounded", 2.0, 4.0F, false);
		assertEquals(wounded, GameSense.selectTarget(List.of(healthy, wounded), 8.0, false).orElseThrow());
	}

	@Test
	void snapshotReportsNearbyCountAndLowHealth() {
		GameSense.Snapshot snapshot = GameSense.summarize(
				List.of(threat("one", 2.0, 20.0F, true), threat("two", 4.0, 20.0F, true)),
				6.0F,
				8.0
		);
		assertEquals(2, snapshot.nearbyPlayers());
		assertEquals("one", snapshot.closestName());
		assertTrue(snapshot.lowHealth());
	}

	@Test
	void emptySnapshotIsClear() {
		GameSense.Snapshot snapshot = GameSense.summarize(List.of(), 20.0F, 8.0);
		assertEquals(0, snapshot.nearbyPlayers());
		assertEquals("clear", snapshot.closestName());
		assertFalse(snapshot.lowHealth());
	}
}
