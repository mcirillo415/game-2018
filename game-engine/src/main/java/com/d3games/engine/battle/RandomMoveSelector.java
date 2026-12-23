package com.d3games.engine.battle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomMoveSelector implements MoveSelector {
	private static final Random RANDOM = new Random();

	@Override
	public Move selectMove(Combatant self, Combatant opponent) {
		List<Move> moves = new ArrayList<Move>();
		for (Move move : self.getMoves())
			if (move.isWorthUsing(self, opponent))
				moves.add(move);
		if (moves.isEmpty())
			moves = self.getMoves();
		return moves.get(RANDOM.nextInt(moves.size()));
	}
}
