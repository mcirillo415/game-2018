package com.d3games.engine.battle;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Picks moves the way a trainer would: mostly the hardest hitting move for the opponent's type,
 * healing when hurt, and setting up with status moves while healthy. A little luck keeps it from
 * being predictable. Make a new one for each battle, since it remembers what it has used.
 */
public class SmartMoveSelector implements MoveSelector {
	private static final double HURT = 0.4;
	private static final int MAX_STAT_MOVE_USES = 2;
	private static final double LUCK = 0.25;

	private final Random random;
	private final Map<Move, Integer> uses = new HashMap<Move, Integer>();

	public SmartMoveSelector() {
		this(new Random());
	}

	SmartMoveSelector(Random random) {
		this.random = random;
	}

	@Override
	public Move selectMove(Combatant self, Combatant opponent) {
		Move best = null;
		double bestScore = -1;
		for (Move move : self.getMoves()) {
			double score = score(move, self, opponent) * (1 - LUCK + 2 * LUCK * random.nextDouble());
			if (score > bestScore) {
				best = move;
				bestScore = score;
			}
		}
		uses.merge(best, 1, Integer::sum);
		return best;
	}

	/** Roughly how much damage the move is worth, as a multiple of a plain attack. */
	private double score(Move move, Combatant self, Combatant opponent) {
		if (!move.isStatusMove())
			return move.getDamageMultiplier()
					* TypeChart.getMultiplier(move.getElementType(), opponent.getElementType());
		if (!move.isWorthUsing(self, opponent))
			return 0;
		boolean hurt = self.getHealth() < self.getMaximumHealth() * HURT;
		if (move.getHealFraction() > 0)
			return hurt ? 3 : 0;
		if (hurt)
			return 0;
		if (move.getStatStages() != 0)
			return uses.getOrDefault(move, 0) < MAX_STAT_MOVE_USES ? 1.5 : 0;
		return 1.6;
	}
}
