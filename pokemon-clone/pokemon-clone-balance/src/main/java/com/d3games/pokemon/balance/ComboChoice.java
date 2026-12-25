package com.d3games.pokemon.balance;

import java.util.ArrayList;
import java.util.List;

import com.d3games.engine.battle.Combo;
import com.d3games.engine.battle.Move;

/** Three moves to combine, as one choice for the balance lab. */
final class ComboChoice {
	private final List<Move> moves;
	private final Combo combo;

	ComboChoice(List<Move> moves) {
		this.moves = new ArrayList<Move>(moves);
		combo = new Combo(moves);
	}

	List<Move> getMoves() {
		return moves;
	}

	/** What the combo turns into, whichever moves were used: "FLURRY", "COUNTER". */
	String getCategory() {
		return combo.getType().name().replace('_', ' ');
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof ComboChoice && moves.equals(((ComboChoice) other).moves);
	}

	@Override
	public int hashCode() {
		return moves.hashCode();
	}

	@Override
	public String toString() {
		if (combo.getType() == Combo.Type.HEAVY || combo.getType() == Combo.Type.IRON_GUARD)
			return combo.getName();
		StringBuilder names = new StringBuilder();
		for (Move move : moves)
			names.append(names.length() == 0 ? "" : " + ").append(move.getName());
		return combo.getName() + " (" + names + ")";
	}
}
