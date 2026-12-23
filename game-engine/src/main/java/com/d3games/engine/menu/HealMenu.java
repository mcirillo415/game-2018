package com.d3games.engine.menu;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;
import com.d3games.toolkit.menu.Menu;

public class HealMenu extends Menu {
	public HealMenu() {
		super("USE POTION ON");
		Party party = GameManager.getInstance().getParty();
		for (Combatant member : party.getMembers())
			add(PartyMenu.labelFor(member), new HealTargetItem(member));
	}
}
