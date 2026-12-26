package dev.humanclient.input;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Coordinates automated key presses with the player's own input.
 *
 * <p>Each module owns a requested state for a key. If the player changes a
 * controlled key, or presses an uncontrolled gameplay key, automation pauses
 * for a short manual-override window and restores the original key states.</p>
 */
public final class ClientInput {
	private static final int MANUAL_OVERRIDE_TICKS = 20;

	private final Map<KeyMapping, KeyState> controlled = new IdentityHashMap<>();
	private int manualTicks;

	/** Returns true when modules should remain paused for this tick. */
	public boolean beginTick(Minecraft client) {
		boolean manual = manualTicks > 0;
		Iterator<Map.Entry<KeyMapping, KeyState>> iterator = controlled.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<KeyMapping, KeyState> entry = iterator.next();
			if (entry.getKey().isDown() != entry.getValue().expectedDown()) {
				// The player changed a key that automation had been controlling.
				// Leave the key in the player's state and stop owning it.
				iterator.remove();
				manual = true;
			}
		}
		if (hasUncontrolledInput(client)) {
			manual = true;
		}
		if (!manual) {
			return false;
		}

		manualTicks = Math.max(manualTicks, MANUAL_OVERRIDE_TICKS);
		releaseAll();
		manualTicks--;
		return true;
	}

	public void override(int ticks) {
		manualTicks = Math.max(manualTicks, Math.max(0, ticks));
		releaseAll();
	}

	public int manualTicks() {
		return manualTicks;
	}

	public void setKey(KeyMapping key, boolean down, Object owner) {
		Objects.requireNonNull(key, "key");
		Objects.requireNonNull(owner, "owner");
		KeyState state = controlled.computeIfAbsent(key, ignored -> new KeyState(key.isDown()));
		state.owners.put(owner, down);
		key.setDown(state.expectedDown());
	}

	public void release(Object owner) {
		Objects.requireNonNull(owner, "owner");
		Iterator<Map.Entry<KeyMapping, KeyState>> iterator = controlled.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<KeyMapping, KeyState> entry = iterator.next();
			KeyState state = entry.getValue();
			state.owners.remove(owner);
			if (state.owners.isEmpty()) {
				entry.getKey().setDown(state.originalDown);
				iterator.remove();
			} else {
				entry.getKey().setDown(state.expectedDown());
			}
		}
	}

	public void releaseAll() {
		for (Map.Entry<KeyMapping, KeyState> entry : controlled.entrySet()) {
			entry.getKey().setDown(entry.getValue().originalDown);
		}
		controlled.clear();
	}

	public boolean hasMovementInput(Minecraft client) {
		return client.options.keyUp.isDown()
				|| client.options.keyDown.isDown()
				|| client.options.keyLeft.isDown()
				|| client.options.keyRight.isDown();
	}

	private boolean hasUncontrolledInput(Minecraft client) {
		return isUncontrolledDown(client.options.keyUp)
				|| isUncontrolledDown(client.options.keyDown)
				|| isUncontrolledDown(client.options.keyLeft)
				|| isUncontrolledDown(client.options.keyRight)
				|| isUncontrolledDown(client.options.keyJump)
				|| isUncontrolledDown(client.options.keyShift)
				|| isUncontrolledDown(client.options.keySprint)
				|| isUncontrolledDown(client.options.keyAttack)
				|| isUncontrolledDown(client.options.keyUse);
	}

	private boolean isUncontrolledDown(KeyMapping key) {
		return key.isDown() && !controlled.containsKey(key);
	}

	private static final class KeyState {
		private final boolean originalDown;
		private final Map<Object, Boolean> owners = new IdentityHashMap<>();

		private KeyState(boolean originalDown) {
			this.originalDown = originalDown;
		}

		private boolean expectedDown() {
			for (boolean down : owners.values()) {
				if (down) {
					return true;
				}
			}
			return false;
		}
	}
}
