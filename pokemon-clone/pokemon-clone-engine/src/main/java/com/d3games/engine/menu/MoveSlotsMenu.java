package com.d3games.engine.menu;

import java.util.ArrayList;
import java.util.List;

import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Move;
import com.d3games.toolkit.menu.Menu;

/** A party member's usable moves. Choosing a slot lists the known moves that can go in it. */
public class MoveSlotsMenu extends Menu implements MovePreview {
	private final Combatant member;

	public MoveSlotsMenu(Combatant member) {
		super("CHANGE MOVES");
		this.member = member;
		for (int slot = 0; slot < member.getMoves().size(); slot++)
			add("Slot " + (slot + 1), new KnownMovesMenu(member, slot, this));
	}

	/** Built when drawn, so a slot shows its new move as soon as it is changed. */
	@Override
	public List<String> getDisplayNames() {
		List<String> labels = new ArrayList<String>();
		for (Move move : member.getMoves())
			labels.add((labels.size() + 1) + ". " + move.getName());
		return labels;
	}

	@Override
	public Move getSelectedMove() {
		return member.getMoves().get(getSelectedIndex());
	}
}
