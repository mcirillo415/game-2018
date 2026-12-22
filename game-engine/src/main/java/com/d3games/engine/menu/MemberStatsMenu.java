package com.d3games.engine.menu;

import com.d3games.engine.battle.Combatant;

/**
 * A stats screen for one party member, opened from the main menu's party list. The UI draws the
 * member's picture and stats; the only selectable option is making the member the party lead.
 */
public class MemberStatsMenu extends Menu {
	private static final long serialVersionUID = 1L;

	private final Combatant member;

	public MemberStatsMenu(Combatant member) {
		this.member = member;
		add("Make Lead", new SwitchToMemberItem(member));
	}

	public Combatant getMember() {
		return member;
	}
}
