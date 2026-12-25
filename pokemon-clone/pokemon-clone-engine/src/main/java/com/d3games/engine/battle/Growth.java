package com.d3games.engine.battle;

import java.util.ArrayList;
import java.util.List;

/** What leveling up after a battle did for one party member. */
public final class Growth {
	private final Combatant member;
	private final String nameBefore;
	private final List<Move> learnedMoves;

	private Growth(Combatant member, String nameBefore, List<Move> learnedMoves) {
		this.member = member;
		this.nameBefore = nameBefore;
		this.learnedMoves = learnedMoves;
	}

	/** Gives the member experience, returning what came of it, or null if it didn't level up. */
	static Growth award(Combatant member, int experience) {
		String nameBefore = member.getName();
		int knownBefore = member.getKnownMoves().size();
		if (member.gainExperience(experience) == 0)
			return null;
		List<Move> known = member.getKnownMoves();
		return new Growth(member, nameBefore, new ArrayList<Move>(known.subList(knownBefore, known.size())));
	}

	public Combatant getMember() {
		return member;
	}

	/** The member's name before it leveled up, which differs from its name now if it evolved. */
	public String getNameBefore() {
		return nameBefore;
	}

	public boolean isEvolved() {
		return !member.getName().equals(nameBefore);
	}

	/** "Leveled up to level 3! Learned Howl!" The evolution is left for the UI to show. */
	public String describe() {
		StringBuilder text = new StringBuilder("Leveled up to level " + member.getLevel() + "!");
		for (Move learned : learnedMoves) {
			text.append(" Learned ").append(learned.getName()).append("!");
			if (!member.getMoves().contains(learned))
				text.append(" Assign it from the Party menu.");
		}
		return text.toString();
	}
}
