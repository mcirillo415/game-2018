package com.d3games.balance;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** A plan simple enough for a person to follow: in each situation, repeat a short cycle of actions. */
public final class Strategy<A> {
	private final Map<String, List<A>> cycles;

	Strategy(Map<String, List<A>> cycles) {
		this.cycles = new LinkedHashMap<String, List<A>>(cycles);
	}

	/** The same cycle whatever happens. */
	static <A> Strategy<A> always(List<String> situations, List<A> cycle) {
		Map<String, List<A>> cycles = new LinkedHashMap<String, List<A>>();
		for (String situation : situations)
			cycles.put(situation, cycle);
		return new Strategy<A>(cycles);
	}

	Strategy<A> with(String situation, List<A> cycle) {
		Map<String, List<A>> changed = new LinkedHashMap<String, List<A>>(cycles);
		changed.put(situation, Collections.unmodifiableList(new ArrayList<A>(cycle)));
		return new Strategy<A>(changed);
	}

	public List<A> getCycle(String situation) {
		return cycles.get(situation);
	}

	public Set<A> getActions() {
		Set<A> actions = new LinkedHashSet<A>();
		for (List<A> cycle : cycles.values())
			actions.addAll(cycle);
		return actions;
	}

	/** True for doing one and the same thing over and over. */
	public boolean isSingleAction() {
		return getActions().size() == 1;
	}

	/** Plays a match to its end, or until it runs out of turns; returns the number of turns taken. */
	int play(Match<A> match, List<A> allActions, int maximumTurns) {
		Map<String, Integer> positions = new HashMap<String, Integer>();
		int turns = 0;
		while (!match.isOver() && turns < maximumTurns) {
			String situation = match.getSituation();
			List<A> cycle = cycles.get(situation);
			if (cycle == null)
				throw new IllegalStateException("Match reported a situation the game doesn't list: " + situation);
			match.play(choose(match, cycle, positions.merge(situation, 1, Integer::sum) - 1, allActions));
			turns++;
		}
		return turns;
	}

	/** The next action in the cycle the rules allow, or failing that any they allow. */
	private A choose(Match<A> match, List<A> cycle, int position, List<A> allActions) {
		for (int i = 0; i < cycle.size(); i++) {
			A action = cycle.get((position + i) % cycle.size());
			if (match.canPlay(action))
				return action;
		}
		for (A action : allActions)
			if (match.canPlay(action))
				return action;
		throw new IllegalStateException("No action is allowed, but the match isn't over");
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof Strategy && cycles.equals(((Strategy<?>) other).cycles);
	}

	@Override
	public int hashCode() {
		return cycles.hashCode();
	}

	/** "Always: A, then B", or one part per situation; situations with the same plan are joined. */
	@Override
	public String toString() {
		Map<List<A>, List<String>> situationsByCycle = new LinkedHashMap<List<A>, List<String>>();
		for (Map.Entry<String, List<A>> entry : cycles.entrySet())
			situationsByCycle.computeIfAbsent(entry.getValue(), cycle -> new ArrayList<String>()).add(entry.getKey());
		StringBuilder text = new StringBuilder();
		for (Map.Entry<List<A>, List<String>> entry : situationsByCycle.entrySet()) {
			if (text.length() > 0)
				text.append("; ");
			text.append(situationsByCycle.size() == 1 ? "always" : String.join(" / ", entry.getValue())).append(": ");
			for (int i = 0; i < entry.getKey().size(); i++)
				text.append(i == 0 ? "" : ", then ").append(entry.getKey().get(i));
		}
		return text.toString();
	}
}
