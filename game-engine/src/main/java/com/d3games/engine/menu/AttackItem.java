package com.d3games.engine.menu;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Battle;
import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;

public class AttackItem implements MenuItem {
	@Override
	public MenuResult trigger() {
		Battle battle = GameManager.getInstance().getBattle();
		if (battle == null || !battle.isActive())
			return MenuResult.message("There is no active battle.");

		return MenuResult.open(new AttackMenu(battle.getPlayer().getMoves()));
	}
}
