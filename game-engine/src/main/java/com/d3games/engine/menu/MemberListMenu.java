package com.d3games.engine.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuItem;

/** A list of the party's members, each doing something when chosen. Shows their HP as it changes. */
public abstract class MemberListMenu extends Menu {
	private final List<Combatant> members;

	protected MemberListMenu(String title, Function<Combatant, MenuItem> itemFor) {
		super(title);
		members = new ArrayList<Combatant>(GameManager.getInstance().getParty().getMembers());
		for (Combatant member : members)
			add(member.getName(), itemFor.apply(member));
	}

	/** Built when drawn, not when the menu is made, so HP stays current while the menu is open. */
	@Override
	public List<String> getDisplayNames() {
		List<String> labels = new ArrayList<String>();
		for (Combatant member : members)
			labels.add(PartyMenu.labelFor(member));
		return labels;
	}
}
