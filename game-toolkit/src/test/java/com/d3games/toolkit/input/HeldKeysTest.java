package com.d3games.toolkit.input;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.event.KeyEvent;

import org.junit.Test;

public class HeldKeysTest {
	private enum Action implements BindableAction {
		UP("UP, W"), RIGHT("RIGHT, D");

		private final String defaultKey;

		Action(String defaultKey) {
			this.defaultKey = defaultKey;
		}

		@Override
		public String getConfigName() {
			return name();
		}

		@Override
		public String getDefaultKey() {
			return defaultKey;
		}
	}

	private final HeldKeys<Action> held = new HeldKeys<>(KeyBindings.load(Action.values(), null));

	@Test
	public void severalActionsCanBeHeldAtOnce() {
		held.press(KeyEvent.VK_UP);
		held.press(KeyEvent.VK_D);
		assertTrue(held.isHeld(Action.UP));
		assertTrue(held.isHeld(Action.RIGHT));
		held.release(KeyEvent.VK_UP);
		assertFalse(held.isHeld(Action.UP));
		assertTrue(held.isHeld(Action.RIGHT));
	}

	@Test
	public void anActionStaysHeldUntilBothItsKeysAreReleased() {
		held.press(KeyEvent.VK_UP);
		held.press(KeyEvent.VK_W);
		held.release(KeyEvent.VK_UP);
		assertTrue(held.isHeld(Action.UP));
		held.release(KeyEvent.VK_W);
		assertFalse(held.isHeld(Action.UP));
	}

	@Test
	public void onlyTheFirstPressOfAHeldKeyIsNew() {
		assertTrue(held.press(KeyEvent.VK_UP));
		assertFalse(held.press(KeyEvent.VK_UP));
		held.release(KeyEvent.VK_UP);
		assertTrue(held.press(KeyEvent.VK_UP));
	}

	@Test
	public void releaseAllForgetsEverything() {
		held.press(KeyEvent.VK_UP);
		held.press(KeyEvent.VK_D);
		held.releaseAll();
		assertFalse(held.isHeld(Action.UP));
		assertFalse(held.isHeld(Action.RIGHT));
	}
}
