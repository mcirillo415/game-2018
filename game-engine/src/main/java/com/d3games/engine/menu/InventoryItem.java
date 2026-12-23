package com.d3games.engine.menu;

import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;

public class InventoryItem implements MenuItem {
	@Override
	public MenuResult trigger() {
		return MenuResult.open(new InventoryMenu());
	}
}
