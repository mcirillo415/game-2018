package com.d3games.balance;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Looks for the best strategies by playing. Every action is first tried on its own; the best of those
 * are then varied over several rounds, keeping whatever does well. Contenders are always replayed in
 * fresh matches before being believed, since the best of many tries is partly just the luckiest.
 */
final class StrategySearch<A> {
	private static final int ROUNDS = 7;
	private static final int SURVIVORS = 8;
	private static final int LONGEST_CYCLE = 3;
	/** How much score a simpler strategy may give up and still be preferred. */
	private static final double SIMPLICITY = 0.01;

	private final Game<A> game;
	private final List<A> actions;
	private final int effort;
	private final Random random;

	/** @param effort matches behind a first impression of a strategy; everything else scales with it */
	StrategySearch(Game<A> game, Collection<A> actions, int effort, Random random) {
		this.game = game;
		this.actions = new ArrayList<A>(actions);
		this.effort = effort;
		this.random = random;
	}

	/** Every action used over and over, best first. */
	List<Result<A>> trySingleActions() {
		List<Result<A>> results = new ArrayList<Result<A>>();
		for (A action : actions)
			results.add(evaluate(Strategy.always(game.getSituations(), Collections.singletonList(action)), effort));
		return replayBest(results, SURVIVORS);
	}

	/** Builds on the single actions; returns the best strategies found, best first. */
	List<Result<A>> improve(List<Result<A>> singles) {
		List<Result<A>> pool = new ArrayList<Result<A>>(singles.subList(0, Math.min(SURVIVORS, singles.size())));
		Set<Strategy<A>> tried = new HashSet<Strategy<A>>();
		for (Result<A> single : singles)
			tried.add(single.getStrategy());
		for (int round = 0; round < ROUNDS; round++) {
			List<Result<A>> fresh = new ArrayList<Result<A>>();
			for (Result<A> parent : new ArrayList<Result<A>>(pool))
				for (int i = 0; i < 6; i++) {
					Strategy<A> child = vary(parent.getStrategy(), pool);
					if (tried.add(child))
						fresh.add(evaluate(child, effort));
				}
			fresh.sort(bestFirst());
			pool.addAll(replayBest(fresh.subList(0, Math.min(SURVIVORS, fresh.size())), SURVIVORS));
			pool.sort(bestFirst());
			if (pool.size() > SURVIVORS)
				pool = new ArrayList<Result<A>>(pool.subList(0, SURVIVORS));
		}
		List<Result<A>> finalists = new ArrayList<Result<A>>();
		for (Result<A> finalist : pool)
			finalists.add(evaluate(finalist.getStrategy(), effort * 10));
		finalists.sort(bestFirst());
		finalists.set(0, simplify(finalists.get(0)));
		return finalists;
	}

	Result<A> evaluate(Strategy<A> strategy, int matches) {
		int wins = 0;
		double score = 0;
		double turns = 0;
		for (int i = 0; i < matches; i++) {
			Match<A> match = game.start();
			turns += strategy.play(match, actions, game.getMaximumTurns());
			if (match.isOver() && match.isWon())
				wins++;
			score += match.getScore();
		}
		return new Result<A>(strategy, matches, wins / (double) matches, score / matches, turns / matches);
	}

	private List<Result<A>> replayBest(List<Result<A>> results, int count) {
		List<Result<A>> sorted = new ArrayList<Result<A>>(results);
		sorted.sort(bestFirst());
		for (int i = 0; i < count && i < sorted.size(); i++)
			sorted.set(i, evaluate(sorted.get(i).getStrategy(), effort * 5));
		sorted.sort(bestFirst());
		return sorted;
	}

	private Strategy<A> vary(Strategy<A> parent, List<Result<A>> pool) {
		List<String> situations = game.getSituations();
		String situation = situations.get(random.nextInt(situations.size()));
		List<A> cycle = new ArrayList<A>(parent.getCycle(situation));
		switch (random.nextInt(5)) {
		case 0: // borrow another good strategy's plan
			cycle = pool.get(random.nextInt(pool.size())).getStrategy().getCycle(situation);
			break;
		case 1:
			if (cycle.size() < LONGEST_CYCLE) {
				cycle.add(random.nextInt(cycle.size() + 1), anyAction());
				break;
			}
			cycle.remove(random.nextInt(cycle.size()));
			break;
		case 2:
			if (cycle.size() > 1) {
				cycle.remove(random.nextInt(cycle.size()));
				break;
			}
			cycle.add(anyAction());
			break;
		default:
			cycle.set(random.nextInt(cycle.size()), anyAction());
		}
		// Half the time the change is made everywhere, or plain cycles would be slow to come by.
		return random.nextBoolean() ? Strategy.always(situations, cycle) : parent.with(situation, cycle);
	}

	private A anyAction() {
		return actions.get(random.nextInt(actions.size()));
	}

	/** Drops whatever makes no real difference, so reports only show what matters. */
	private Result<A> simplify(Result<A> best) {
		Result<A> current = best;
		double floor = best.getScore() - SIMPLICITY;
		boolean simpler = true;
		while (simpler) {
			simpler = false;
			for (Strategy<A> candidate : simplerThan(current.getStrategy())) {
				Result<A> result = evaluate(candidate, effort * 10);
				if (result.getScore() >= floor) {
					current = result;
					simpler = true;
					break;
				}
			}
		}
		return current;
	}

	private List<Strategy<A>> simplerThan(Strategy<A> strategy) {
		List<Strategy<A>> simpler = new ArrayList<Strategy<A>>();
		for (String from : game.getSituations())
			for (String to : game.getSituations())
				if (!strategy.getCycle(from).equals(strategy.getCycle(to))
						&& distinctCycles(strategy.with(to, strategy.getCycle(from))) < distinctCycles(strategy))
					simpler.add(strategy.with(to, strategy.getCycle(from)));
		for (String situation : game.getSituations()) {
			List<A> cycle = strategy.getCycle(situation);
			for (int i = 0; i < cycle.size() && cycle.size() > 1; i++) {
				List<A> shorter = new ArrayList<A>(cycle);
				shorter.remove(i);
				Strategy<A> candidate = strategy;
				// Situations sharing this plan are shortened together, to keep sharing it.
				for (String other : game.getSituations())
					if (strategy.getCycle(other).equals(cycle))
						candidate = candidate.with(other, shorter);
				simpler.add(candidate);
			}
		}
		return simpler;
	}

	private int distinctCycles(Strategy<A> strategy) {
		Set<List<A>> cycles = new HashSet<List<A>>();
		for (String situation : game.getSituations())
			cycles.add(strategy.getCycle(situation));
		return cycles.size();
	}

	static <A> Comparator<Result<A>> bestFirst() {
		return Comparator.comparingDouble((Result<A> result) -> -result.getScore());
	}
}
