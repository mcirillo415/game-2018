package com.d3games.balance;

/** One match being played. Opponents and chance are the match's own business. */
public interface Match<A> {
	boolean isOver();

	/** One of the game's situations, describing how things stand now. */
	String getSituation();

	/** Whether the rules allow this action now. At least one always must be, until the match is over. */
	default boolean canPlay(A action) {
		return true;
	}

	/** Takes the player's turn and whatever follows from it, up to the player's next turn. */
	void play(A action);

	boolean isWon();

	/**
	 * How well it went, from 0 to 1. Any win should score above any loss, but give partial credit too
	 * (health left after a win, damage done in a loss): it tells the search which way to go.
	 */
	double getScore();
}
