package dev.humanclient.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CombatPlannerTest {
	@Test
	void choosesApproachRetreatAndStrafe() {
		CombatSettings settings = new CombatSettings();
		assertEquals(CombatPlanner.Movement.APPROACH, CombatPlanner.movementFor(5.0, 0, settings));
		assertEquals(CombatPlanner.Movement.RETREAT, CombatPlanner.movementFor(1.0, 0, settings));
		assertEquals(CombatPlanner.Movement.STRAFE_LEFT, CombatPlanner.movementFor(3.0, 0, settings));
		assertEquals(CombatPlanner.Movement.STRAFE_RIGHT, CombatPlanner.movementFor(3.0, 12, settings));
	}

	@Test
	void canHoldWhenMovementOptionsAreDisabled() {
		CombatSettings settings = new CombatSettings();
		settings.setApproach(false);
		settings.setRetreat(false);
		settings.setStrafe(false);
		assertEquals(CombatPlanner.Movement.HOLD, CombatPlanner.movementFor(3.0, 0, settings));
	}

	@Test
	void attackRequiresRangeAndCharge() {
		CombatSettings settings = new CombatSettings();
		assertTrue(CombatPlanner.canAttack(3.0, 0.85, settings));
		assertFalse(CombatPlanner.canAttack(3.1, 1.0, settings));
		assertFalse(CombatPlanner.canAttack(3.0, 0.84, settings));
	}

	@Test
	void criticalHitsAreOptIn() {
		CombatSettings settings = new CombatSettings();
		assertFalse(CombatPlanner.canStartCriticalJump(true, false, 1.0, settings));
	}

	@Test
	void criticalJumpRequiresModernConditions() {
		CombatSettings settings = new CombatSettings();
		settings.setCriticalHits(true);
		assertTrue(CombatPlanner.canStartCriticalJump(true, false, 0.9, settings));
		assertFalse(CombatPlanner.canStartCriticalJump(false, false, 0.9, settings));
		assertFalse(CombatPlanner.canStartCriticalJump(true, true, 0.9, settings));
		assertFalse(CombatPlanner.canStartCriticalJump(true, false, 0.8, settings));
		assertTrue(CombatPlanner.isFallingForCritical(-0.1));
		assertFalse(CombatPlanner.isFallingForCritical(0.1));
	}
}
