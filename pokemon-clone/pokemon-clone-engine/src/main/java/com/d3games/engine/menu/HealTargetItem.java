package com.d3games.engine.menu;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.item.ItemType;
import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;

public class HealTargetItem implements MenuItem {
	private static final int POTION_HEAL_AMOUNT = 20;

	private final Combatant target;

	public HealTargetItem(Combatant target) {
		this.target = target;
	}

	@Override
	public MenuResult trigger() {
		// This menu stays open after each use, so they can run out while it is showing.
		if (GameManager.getInstance().getInventory().getCount(ItemType.POTION) <= 0)
			return MenuResult.message("You're out of Potions!");
		if (target.isFainted())
			return MenuResult.message(target.getName() + " has fainted and can't be healed with a Potion!");
		if (target.getHealth() >= target.getMaximumHealth())
			return MenuResult.message(target.getName() + " is already at full health!");

		GameManager.getInstance().getInventory().use(ItemType.POTION);
		int healthBefore = target.getHealth();
		target.heal(POTION_HEAL_AMOUNT);
		int healedAmount = target.getHealth() - healthBefore;

		return MenuResult.message("Used a Potion on " + target.getName() + "! Restored " + healedAmount + " HP."
				+ EnemyTurn.take(GameManager.getInstance().getBattle()));
	}
}
