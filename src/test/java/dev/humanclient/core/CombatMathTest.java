package dev.humanclient.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CombatMathTest {
	@Test
	void wrapsAnglesAcrossTheYawBoundary() {
		assertEquals(-170.0, CombatMath.wrapDegrees(190.0), 1.0e-9);
		assertEquals(170.0, CombatMath.wrapDegrees(-190.0), 1.0e-9);
		assertEquals(0.0, CombatMath.wrapDegrees(720.0), 1.0e-9);
	}

	@Test
	void calculatesMinecraftYawAndPitch() {
		assertEquals(-90.0, CombatMath.yawTo(1.0, 0.0), 1.0e-9);
		assertEquals(0.0, CombatMath.yawTo(0.0, 1.0), 1.0e-9);
		assertEquals(-45.0, CombatMath.pitchTo(1.0, 1.0), 1.0e-9);
	}

	@Test
	void smoothingNeverExceedsTheTurnLimit() {
		CombatMath.Rotation rotation = CombatMath.smoothRotation(0.0, 0.0, 170.0, 80.0, 10.0, 1.0);
		assertEquals(10.0, rotation.yaw(), 1.0e-9);
		assertEquals(10.0, rotation.pitch(), 1.0e-9);
	}

	@Test
	void smoothingTakesTheShortestYawPath() {
		CombatMath.Rotation rotation = CombatMath.smoothRotation(170.0, 0.0, -170.0, 0.0, 180.0, 1.0);
		assertEquals(190.0, rotation.yaw(), 1.0e-9);
	}

	@Test
	void pitchIsClampedToThePlayerLimit() {
		CombatMath.Rotation rotation = CombatMath.smoothRotation(0.0, 89.0, 0.0, 90.0, 10.0, 1.0);
		assertEquals(90.0, rotation.pitch(), 1.0e-9);
	}

	@Test
	void checksRangeAndCharge() {
		assertTrue(CombatMath.withinRange(9.0, 3.0));
		assertFalse(CombatMath.withinRange(9.01, 3.0));
		assertTrue(CombatMath.chargeReady(0.85, 0.85));
		assertFalse(CombatMath.chargeReady(0.84, 0.85));
	}

	@Test
	void rejectsNonFiniteInput() {
		assertThrows(IllegalArgumentException.class, () -> CombatMath.wrapDegrees(Double.NaN));
		assertThrows(IllegalArgumentException.class, () -> CombatMath.smoothRotation(0.0, 0.0, 0.0, 0.0, 1.0, Double.POSITIVE_INFINITY));
	}
}
