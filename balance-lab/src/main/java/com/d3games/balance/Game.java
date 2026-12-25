package com.d3games.balance;

import java.util.List;

/**
 * What the lab needs to know about a game, or one matchup in it, to look for its best strategies.
 * This and {@link Match} are all a new game has to implement.
 *
 * @param <A> an action the player can take; needs a sensible equals, and a toString for reports
 */
public interface Game<A> {
	/** For reports, such as "Shell Crab vs Fang". */
	String getName();

	/** Every action the player could ever take. */
	List<A> getActions();

	/**
	 * What kind of action this is. Problems are looked for and reported by category, so use the level
	 * the game is tuned at: "Heal" rather than each separate healing spell.
	 */
	String getCategory(A action);

	/**
	 * The circumstances a sensible player would change plans over, such as "healthy" and "hurt". Keep it
	 * to a handful: each one multiplies the strategies to try. One is enough if nothing matters.
	 */
	List<String> getSituations();

	/** Starts a fresh match. The previous one is always finished with, so matches may share state. */
	Match<A> start();

	/** Turns after which a match is given up on and counts as not won. */
	int getMaximumTurns();
}
