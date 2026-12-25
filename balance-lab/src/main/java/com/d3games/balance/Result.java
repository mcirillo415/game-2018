package com.d3games.balance;

/** How a strategy did over a number of matches. */
public final class Result<A> {
	private final Strategy<A> strategy;
	private final int matches;
	private final double winRate;
	private final double score;
	private final double turns;

	Result(Strategy<A> strategy, int matches, double winRate, double score, double turns) {
		this.strategy = strategy;
		this.matches = matches;
		this.winRate = winRate;
		this.score = score;
		this.turns = turns;
	}

	public Strategy<A> getStrategy() {
		return strategy;
	}

	public int getMatches() {
		return matches;
	}

	public double getWinRate() {
		return winRate;
	}

	public double getScore() {
		return score;
	}

	/** The average length of a match, in turns. */
	public double getTurns() {
		return turns;
	}
}
