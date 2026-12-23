package com.d3games.engine.menu;

import com.d3games.engine.GameManager;
import com.d3games.engine.item.ItemType;
import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;

public class PotionItem implements MenuItem {
	@Override
	public MenuResult trigger() {
		if (GameManager.getInstance().getInventory().getCount(ItemType.POTION) <= 0)
			return MenuResult.message("You're out of Potions!");

		return MenuResult.open(new HealMenu());
	}
}
