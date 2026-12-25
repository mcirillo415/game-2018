package com.d3games.balance;

/** Something about a matchup that a designer should look at. */
public final class Finding {
	public enum Problem {
		/** Doing one thing over and over is as good as any plan. */
		ONE_BUTTON_WIN,
		/** The best plan wins safely, but takes ages. */
		STALLING,
		/** Without one kind of action the matchup falls apart. */
		CARRIED_BY_ONE_CATEGORY,
		/** Even the best plan found usually loses. */
		NEARLY_UNWINNABLE,
		/** Even the worst single action wins. */
		CANNOT_LOSE
	}

	private final Problem problem;
	private final String details;

	Finding(Problem problem, String details) {
		this.problem = problem;
		this.details = details;
	}

	public Problem getProblem() {
		return problem;
	}

	public String getDetails() {
		return details;
	}

	@Override
	public String toString() {
		return problem.name().replace('_', ' ') + ": " + details;
	}
}
