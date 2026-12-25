package com.d3games.engine.menu;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.item.ItemType;
import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;

public class ReviveTargetItem implements MenuItem {
	private final Combatant target;

	public ReviveTargetItem(Combatant target) {
		this.target = target;
	}

	@Override
	public MenuResult trigger() {
		// This menu stays open after each use, so they can run out while it is showing.
		if (GameManager.getInstance().getInventory().getCount(ItemType.REVIVE) <= 0)
			return MenuResult.message("You're out of Revives!");
		if (!target.isFainted())
			return MenuResult.message(target.getName() + " hasn't fainted!");

		GameManager.getInstance().getInventory().use(ItemType.REVIVE);
		int reviveAmount = (target.getMaximumHealth() + 1) / 2;
		target.heal(reviveAmount);

		return MenuResult.message(target.getName() + " was revived with " + reviveAmount + " HP!"
				+ EnemyTurn.take(GameManager.getInstance().getBattle()));
	}
}
