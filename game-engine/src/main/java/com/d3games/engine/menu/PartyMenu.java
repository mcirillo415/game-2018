package com.d3games.engine.menu;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;

public class PartyMenu extends Menu {
	private static final long serialVersionUID = 1L;

	private final List<Combatant> members;

	public PartyMenu() {
		this(false);
	}

	/**
	 * @param viewStats true to open each member's stats screen when selected (the main menu);
	 *                  false to switch the selected member in straight away (battle)
	 */
	public PartyMenu(boolean viewStats) {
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
	public Collection<String> getDisplayNames() {
		Combatant active = GameManager.getInstance().getParty().getActive();
		List<String> labels = new ArrayList<String>();
		for (Combatant member : members) {
			StringBuilder label = new StringBuilder();
			if (member == active)
				label.append("*");
			label.append(member.getName()).append(" Lv").append(member.getLevel()).append(" ");
			if (member.isFainted())
				label.append("OUT");
			else
				label.append(member.getHealth()).append("/").append(member.getMaximumHealth());
			labels.add(label.toString());
		}
		return labels;
	}
}
