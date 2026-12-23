package com.d3games.toolkit.menu;

/** Something that can be chosen in a {@link Menu}. A lambda will do for simple actions. */
@FunctionalInterface
public interface MenuItem {

	MenuResult trigger();

}
