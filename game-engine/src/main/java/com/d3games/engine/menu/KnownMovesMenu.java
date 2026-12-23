package com.d3games.engine.menu;

import java.util.ArrayList;
import java.util.List;

import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Move;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;

/**
 * Everything a party member has learned, for filling one of its move slots. Moves already in a slot
 * are starred; choosing one of those swaps the two slots.
 */
public class KnownMovesMenu extends Menu implements MovePreview {
	private final Combatant member;

	KnownMovesMenu(Combatant member, int slot, MoveSlotsMenu slots) {
		super("SLOT " + (slot + 1));
		this.member = member;
		for (Move move : member.getKnownMoves())
			add(move.getName(), () -> {
				member.assignMove(slot, move);
				back(); // resets the cursor for the next visit
				return MenuResult.open(slots);
			});
	}

	@Override
	public List<String> getDisplayNames() {
		List<String> labels = new ArrayList<String>();
		for (Move move : member.getKnownMoves())
			labels.add((member.getMoves().contains(move) ? "*" : "") + move.getName());
		return labels;
	}

	@Override
	public Move getSelectedMove() {
		return member.getKnownMoves().get(getSelectedIndex());
	}
}
