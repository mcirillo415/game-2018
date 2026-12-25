package com.d3games.engine.menu;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;
import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;

public class SwitchToMemberItem implements MenuItem {
	private final Combatant target;

	public SwitchToMemberItem(Combatant target) {
		this.target = target;
	}

	@Override
	public MenuResult trigger() {
		Party party = GameManager.getInstance().getParty();
		if (target.isFainted())
			return MenuResult.message(target.getName() + " has fainted and can't battle!");
		if (party.getActive() == target)
			return MenuResult.message(target.getName() + " is already in battle!");

		party.setActive(target);

		return MenuResult.message("Went with " + target.getName() + "!"
				+ EnemyTurn.take(GameManager.getInstance().getBattle()));
	}
}
