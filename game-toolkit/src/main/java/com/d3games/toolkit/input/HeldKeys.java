package com.d3games.toolkit.input;

import java.util.HashSet;
import java.util.Set;

/**
 * Which keys are down right now, so a game can ask about several actions at once (up and right to
 * go diagonally). Tracks keys rather than actions: with two keys for one action, letting go of one
 * still leaves it held by the other.
 */
public class HeldKeys<A extends BindableAction> {
	private final KeyBindings<A> bindings;
	private final Set<Integer> down = new HashSet<>();

	public HeldKeys(KeyBindings<A> bindings) {
		this.bindings = bindings;
	}

	/** Call from keyPressed. False if the key was already down, as when the keyboard repeats it. */
	public boolean press(int keyCode) {
		return down.add(keyCode);
	}

	/** Call from keyReleased. */
	public void release(int keyCode) {
		down.remove(keyCode);
	}

	/** Forgets every key, for when the window loses focus and their releases won't be seen. */
	public void releaseAll() {
		down.clear();
	}

	public boolean isHeld(A action) {
		for (int keyCode : down)
			if (bindings.resolve(keyCode) == action)
				return true;
		return false;
	}
}
