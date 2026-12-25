package com.d3games.toolkit.input;

/** Something the player can do with a key press. A game typically lists its actions as an enum. */
public interface BindableAction {

	/** The property that sets this action's key in a bindings file, e.g. "move.up". */
	String getConfigName();

	/**
	 * The key used when the file doesn't set one: a KeyEvent.VK_* name without the prefix, or
	 * several separated by commas.
	 */
	String getDefaultKey();

}
