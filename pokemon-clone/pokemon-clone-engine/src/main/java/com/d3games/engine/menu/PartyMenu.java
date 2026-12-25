package com.d3games.engine.menu;

import java.util.ArrayList;
import java.util.List;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuItem;

public class PartyMenu extends Menu {
	private final List<Combatant> members;

	public PartyMenu() {
		this(false);
	}

	/**
	 * @param viewStats true to open each member's stats screen when selected (the main menu);
	 *                  false to switch the selected member in straight away (battle)
	 */
	public PartyMenu(boolean viewStats) {
		super("PARTY");
		Party party = GameManager.getInstance().getParty();
		members = new ArrayList<Combatant>(party.getMembers());
		for (Combatant member : members) {
			MenuItem item = viewStats ? new MemberStatsMenu(member) : new SwitchToMemberItem(member);
			add(member.getName(), item);
		}
	}

	/**
	 * Labels are built when drawn, not when the menu is made, so the lead marker and HP stay
	 * current after the lead is changed from a member's stats screen.
	 */
	@Override
	public List<String> getDisplayNames() {
		Combatant active = GameManager.getInstance().getParty().getActive();
		List<String> labels = new ArrayList<String>();
		for (Combatant member : members)
			labels.add((member == active ? "*" : "") + labelFor(member));
		return labels;
	}

	/** "Name Lv3 10/20", or OUT in place of the HP once fainted. */
	static String labelFor(Combatant member) {
		String health = member.isFainted() ? "OUT" : member.getHealth() + "/" + member.getMaximumHealth();
		return member.getName() + " Lv" + member.getLevel() + " " + health;
	}
}
