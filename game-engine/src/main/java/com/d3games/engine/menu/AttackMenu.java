package com.d3games.engine.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.d3games.engine.battle.Move;
import com.d3games.toolkit.menu.Menu;

public class AttackMenu extends Menu implements MovePreview {
	private final List<Move> moves;

	public AttackMenu(List<Move> moves) {
		super("MOVES");
		this.moves = new ArrayList<Move>(moves);
		for (Move move : moves)
			add(move.getName(), new AttackMoveItem(move));
	}

	/** The move under the cursor, so the UI can show its details before it is chosen. */
	@Override
	public Move getSelectedMove() {
		return moves.get(getSelectedIndex());
	}

	public List<Move> getMoves() {
		return Collections.unmodifiableList(moves);
	}
}
