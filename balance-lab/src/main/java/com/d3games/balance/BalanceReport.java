package com.d3games.balance;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Puts any number of analyzed matchups into words, then sums up what holds across all of them. */
public final class BalanceReport<A> {
	/** Used by the best plans in this share of matchups, and missed when banned: overpowered. */
	private static final double EVERYWHERE = 0.6;
	private static final double MISSED = 0.1;
	/** With fewer matchups than this, what they have in common may be chance. */
	private static final int ENOUGH_MATCHUPS = 5;

	private final List<Analysis<A>> analyses = new ArrayList<Analysis<A>>();

	public void add(Analysis<A> analysis) {
		analyses.add(analysis);
	}

	public String describe(Analysis<A> analysis) {
		StringBuilder text = new StringBuilder("== " + analysis.getGame().getName() + "\n");
		text.append(line("Best plan", analysis.getBest()));
		if (!analysis.getBest().getStrategy().isSingleAction())
			text.append(line("Best repeated", analysis.getBestSingleAction()));
		for (Finding finding : analysis.getFindings())
			text.append("   !! ").append(finding).append("\n");
		return text.toString();
	}

	private String line(String label, Result<A> result) {
		return String.format("   %-14s wins %4s, score %.2f, %4.1f turns   %s%n", label,
				BalanceLab.percent(result.getWinRate()), result.getScore(), result.getTurns(), result.getStrategy())
				.replace("\r\n", "\n");
	}

	/** Categories the best plans keep turning to and can't do without. */
	public List<String> getOverpowered() {
		List<String> overpowered = new ArrayList<String>();
		if (analyses.size() >= ENOUGH_MATCHUPS)
			for (String category : getCategories())
				if (getUse(category) >= EVERYWHERE && getAverageLoss(category) >= MISSED)
					overpowered.add(category);
		return overpowered;
	}

	/** Categories no best plan ever used. */
	public List<String> getNeverWorthIt() {
		List<String> unused = new ArrayList<String>();
		if (analyses.size() >= ENOUGH_MATCHUPS)
			for (String category : getCategories())
				if (getUse(category) == 0)
					unused.add(category);
		return unused;
	}

	/** The share of matchups whose best plan uses this category. */
	public double getUse(String category) {
		int uses = 0;
		for (Analysis<A> analysis : analyses)
			if (analysis.getWinRateLostWithout().containsKey(category))
				uses++;
		return analyses.isEmpty() ? 0 : uses / (double) analyses.size();
	}

	/** The win rate lost by banning this category, averaged over every matchup. */
	public double getAverageLoss(String category) {
		double total = 0;
		for (Analysis<A> analysis : analyses)
			total += analysis.getWinRateLostWithout().getOrDefault(category, 0.0);
		return analyses.isEmpty() ? 0 : total / analyses.size();
	}

	private Collection<String> getCategories() {
		Set<String> categories = new LinkedHashSet<String>();
		for (Analysis<A> analysis : analyses)
			for (A action : analysis.getGame().getActions())
				categories.add(analysis.getGame().getCategory(action));
		return categories;
	}

	public String summarize() {
		StringBuilder text = new StringBuilder("== SUMMARY of " + analyses.size() + " matchups\n");
		Map<Finding.Problem, List<String>> matchups = new EnumMap<Finding.Problem, List<String>>(Finding.Problem.class);
		for (Analysis<A> analysis : analyses)
			for (Finding.Problem problem : Finding.Problem.values())
				if (analysis.has(problem))
					matchups.computeIfAbsent(problem, p -> new ArrayList<String>()).add(analysis.getGame().getName());
		for (Map.Entry<Finding.Problem, List<String>> entry : matchups.entrySet())
			text.append("   ").append(entry.getKey().name().replace('_', ' ')).append(" (")
					.append(entry.getValue().size()).append("): ").append(String.join(", ", entry.getValue())).append("\n");

		List<String> categories = new ArrayList<String>(getCategories());
		categories.sort((a, b) -> Double.compare(getAverageLoss(b) + getUse(b) / 100, getAverageLoss(a) + getUse(a) / 100));
		text.append("\n   Category               in best plans   win rate lost if banned\n");
		for (String category : categories)
			text.append(String.format("   %-22s %13s   %23s", category, BalanceLab.percent(getUse(category)),
					BalanceLab.percent(getAverageLoss(category)))).append("\n");
		text.append("\n   Overpowered:    ").append(orNone(getOverpowered())).append("\n");
		text.append("   Never worth it: ").append(orNone(getNeverWorthIt())).append("\n");
		return text.toString();
	}

	private String orNone(List<String> names) {
		if (analyses.size() < ENOUGH_MATCHUPS)
			return "needs at least " + ENOUGH_MATCHUPS + " matchups to tell";
		return names.isEmpty() ? "none found" : String.join(", ", names);
	}
}
