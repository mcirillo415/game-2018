package com.d3games.balance;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Everything learned about one matchup. */
public final class Analysis<A> {
	private final Game<A> game;
	private final Result<A> best;
	private final Result<A> bestSingleAction;
	private final Map<String, Double> winRateLostWithout;
	private final List<Finding> findings;

	Analysis(Game<A> game, Result<A> best, Result<A> bestSingleAction, Map<String, Double> winRateLostWithout,
			List<Finding> findings) {
		this.game = game;
		this.best = best;
		this.bestSingleAction = bestSingleAction;
		this.winRateLostWithout = winRateLostWithout;
		this.findings = findings;
	}

	public Game<A> getGame() {
		return game;
	}

	public Result<A> getBest() {
		return best;
	}

	public Result<A> getBestSingleAction() {
		return bestSingleAction;
	}

	/** For each category the best strategy uses, how much of the win rate goes when it is banned. */
	public Map<String, Double> getWinRateLostWithout() {
		return Collections.unmodifiableMap(winRateLostWithout);
	}

	public List<Finding> getFindings() {
		return Collections.unmodifiableList(findings);
	}

	public boolean has(Finding.Problem problem) {
		for (Finding finding : findings)
			if (finding.getProblem() == problem)
				return true;
		return false;
	}
}
