package com.d3games.engine.menu;

import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;

public class PartyItem implements MenuItem {
	private final boolean viewStats;

	public PartyItem() {
		this(false);
	}

	/** @param viewStats true for the main menu, where picking a member shows their stats screen */
	public PartyItem(boolean viewStats) {
		this.viewStats = viewStats;
	}

	@Override
	public MenuResult trigger() {
		return MenuResult.open(new PartyMenu(viewStats));
	}
}
