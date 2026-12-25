package com.d3games.balance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Finds a matchup's strongest strategies and what is wrong with them. To tell how much a kind of action
 * matters, it is banned and the search run again: an overpowered one can't be replaced.
 */
public final class BalanceLab {
	public static final int DEFAULT_EFFORT = 20;

	/** A win rate from here on counts as reliably winning. */
	private static final double RELIABLE = 0.9;
	private static final double SAFE = 0.8;
	private static final double UNWINNABLE = 0.4;
	/** How close in score a single action must come to the best plan to make planning pointless. */
	private static final double AS_GOOD_AS = 0.05;
	private static final double CARRIED = 0.3;
	private static final int LONG_MATCH_TURNS = 15;
	private static final double LONG_MATCH_RATIO = 3;

	private final int effort;
	private final Random random;

	public BalanceLab() {
		this(DEFAULT_EFFORT, new Random());
	}

	/**
	 * @param effort how many matches to judge each strategy by at first; more is slower but surer
	 * @param random what the search uses. The same seed repeats a run only if the game's own luck is
	 *               seeded too.
	 */
	public BalanceLab(int effort, Random random) {
		if (effort < 1)
			throw new IllegalArgumentException("Effort must be at least 1");
		this.effort = effort;
		this.random = random;
	}

	public <A> Analysis<A> analyze(Game<A> game) {
		StrategySearch<A> search = new StrategySearch<A>(game, game.getActions(), effort, random);
		List<Result<A>> singles = search.trySingleActions();
		Result<A> best = search.improve(singles).get(0);
		Result<A> single = search.evaluate(singles.get(0).getStrategy(), effort * 10);
		if (single.getScore() > best.getScore())
			best = single;

		Map<String, Double> lost = winRateLostWithout(game, best);
		return new Analysis<A>(game, best, single, lost, findProblems(game, best, single, singles, lost));
	}

	private <A> Map<String, Double> winRateLostWithout(Game<A> game, Result<A> best) {
		Set<String> used = new LinkedHashSet<String>();
		for (A action : best.getStrategy().getActions())
			used.add(game.getCategory(action));
		Map<String, Double> lost = new LinkedHashMap<String, Double>();
		for (String category : used) {
			List<A> rest = new ArrayList<A>();
			for (A action : game.getActions())
				if (!game.getCategory(action).equals(category))
					rest.add(action);
			double winRate = 0;
			if (!rest.isEmpty()) {
				// Only a big difference matters here, so a rougher search will do.
				StrategySearch<A> search = new StrategySearch<A>(game, rest, Math.max(1, effort / 2), random);
				winRate = search.improve(search.trySingleActions()).get(0).getWinRate();
			}
			lost.put(category, Math.max(0, best.getWinRate() - winRate));
		}
		return lost;
	}

	private <A> List<Finding> findProblems(Game<A> game, Result<A> best, Result<A> single, List<Result<A>> singles,
			Map<String, Double> lost) {
		List<Finding> findings = new ArrayList<Finding>();
		if (best.getWinRate() < UNWINNABLE)
			findings.add(new Finding(Finding.Problem.NEARLY_UNWINNABLE,
					"the best plan found wins " + percent(best.getWinRate())
							+ (best.getTurns() > game.getMaximumTurns() * 0.8 ? ", and mostly runs out of turns" : "")));
		Result<A> worst = singles.get(singles.size() - 1);
		if (singles.size() > 1 && worst.getWinRate() >= RELIABLE)
			findings.add(new Finding(Finding.Problem.CANNOT_LOSE,
					"even repeating " + worst.getStrategy().getActions() + " wins " + percent(worst.getWinRate())));
		else if (game.getActions().size() > 1 && single.getWinRate() >= RELIABLE
				&& single.getScore() >= best.getScore() - AS_GOOD_AS)
			findings.add(new Finding(Finding.Problem.ONE_BUTTON_WIN, "repeating " + single.getStrategy().getActions()
					+ " wins " + percent(single.getWinRate()) + ", and no plan does much better"));

		double quickest = quickestReliableWin(singles, best);
		if (best.getWinRate() >= SAFE && best.getTurns() >= LONG_MATCH_TURNS
				&& (best.getTurns() >= quickest * LONG_MATCH_RATIO || quickest == best.getTurns()))
			findings.add(new Finding(Finding.Problem.STALLING, "the best plan wins " + percent(best.getWinRate())
					+ " but takes " + Math.round(best.getTurns()) + " turns"));
		for (Map.Entry<String, Double> entry : lost.entrySet())
			if (entry.getValue() >= CARRIED)
				findings.add(new Finding(Finding.Problem.CARRIED_BY_ONE_CATEGORY, "without " + entry.getKey()
						+ " the best win rate falls from " + percent(best.getWinRate()) + " to "
						+ percent(best.getWinRate() - entry.getValue())));
		return findings;
	}

	private static <A> double quickestReliableWin(List<Result<A>> singles, Result<A> best) {
		double quickest = best.getTurns();
		for (Result<A> result : singles)
			if (result.getWinRate() >= SAFE)
				quickest = Math.min(quickest, result.getTurns());
		return quickest;
	}

	static String percent(double fraction) {
		return Math.round(fraction * 100) + "%";
	}
}
