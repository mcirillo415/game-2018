package com.d3games.engine.menu;

import com.d3games.engine.GameManager;
import com.d3games.engine.item.ItemType;
import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;

public class ReviveItem implements MenuItem {
	@Override
	public MenuResult trigger() {
		if (GameManager.getInstance().getInventory().getCount(ItemType.REVIVE) <= 0)
			return MenuResult.message("You're out of Revives!");

		return MenuResult.open(new ReviveMenu());
	}
}
