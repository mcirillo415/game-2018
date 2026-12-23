package com.d3games.engine.menu;

import com.d3games.engine.battle.Combatant;
import com.d3games.toolkit.menu.Menu;

/**
 * A stats screen for one party member, opened from the main menu's party list. The UI draws the
 * member's picture and stats; the options are making the member the party lead and choosing which of
 * its known moves are usable.
 */
public class MemberStatsMenu extends Menu {
	private final Combatant member;

	public MemberStatsMenu(Combatant member) {
		super("STATS");
		this.member = member;
		add("Make Lead", new SwitchToMemberItem(member));
		add("Change Moves", new MoveSlotsMenu(member));
	}

	public Combatant getMember() {
		return member;
	}
}
