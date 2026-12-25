package com.d3games.balance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.Test;

/** Checks the lab against a tiny duel whose rules, and so whose best strategies, are known. */
public class BalanceLabTest {
	/** You and an enemy with 100 health each. The enemy hits for a fixed amount after each of your turns. */
	private abstract static class Duel implements Game<String> {
		private final String name;
		private final int enemyDamage;
		private final String[] actions;
		final Random luck = new Random(7);
		int health;
		int enemyHealth;
		int incoming;
		String last;

		Duel(String name, int enemyDamage, String... actions) {
			this.name = name;
			this.enemyDamage = enemyDamage;
			this.actions = actions;
		}

		/** Changes health, enemyHealth or incoming. */
		abstract void act(String action);

		@Override
		public String getName() {
			return name;
		}

		@Override
		public List<String> getActions() {
			return Arrays.asList(actions);
		}

		@Override
		public String getCategory(String action) {
			return action;
		}

		@Override
		public List<String> getSituations() {
			return Arrays.asList("healthy", "hurt");
		}

		@Override
		public int getMaximumTurns() {
			return 100;
		}

		@Override
		public Match<String> start() {
			health = 100;
			enemyHealth = 100;
			last = null;
			return new Match<String>() {
				@Override
				public boolean isOver() {
					return health <= 0 || enemyHealth <= 0;
				}

				@Override
				public String getSituation() {
					return health >= 50 ? "healthy" : "hurt";
				}

				@Override
				public void play(String action) {
					incoming = enemyDamage + luck.nextInt(5) - 2;
					act(action);
					last = action;
					if (enemyHealth > 0)
						health = Math.min(100, health - incoming);
				}

				@Override
				public boolean isWon() {
					return enemyHealth <= 0;
				}

				@Override
				public double getScore() {
					return isWon() ? 0.5 + health / 200.0 : (100 - enemyHealth) / 200.0;
				}
			};
		}
	}

	private static <A> Analysis<A> analyze(Game<A> game) {
		return new BalanceLab(10, new Random(1)).analyze(game);
	}

	@Test
	public void findsAnAttackThatBeatsEverything() {
		Analysis<String> analysis = analyze(new Duel("op", 20, "Poke", "Nuke", "Rest") {
			@Override
			void act(String action) {
				enemyHealth -= action.equals("Nuke") ? 50 : action.equals("Poke") ? 10 : 0;
			}
		});
		assertTrue(analysis.has(Finding.Problem.ONE_BUTTON_WIN));
		assertTrue(analysis.has(Finding.Problem.CARRIED_BY_ONE_CATEGORY));
		assertEquals("always: Nuke", analysis.getBest().getStrategy().toString());
	}

	@Test
	public void findsAPlanThatNeedsTwoActionsInTurn() {
		Analysis<String> analysis = analyze(new Duel("charge", 20, "Poke", "Charge", "Release", "Rest") {
			@Override
			void act(String action) {
				enemyHealth -= action.equals("Poke") ? 10 : action.equals("Release") && "Charge".equals(last) ? 50 : 0;
			}
		});
		assertEquals(1, analysis.getBest().getWinRate(), 0);
		assertEquals(0, analysis.getBestSingleAction().getWinRate(), 0);
		assertFalse(analysis.has(Finding.Problem.ONE_BUTTON_WIN));
	}

	@Test
	public void findsAPlanThatReactsToBeingHurt() {
		Analysis<String> analysis = analyze(new Duel("heal", 20, "Hit", "Heal") {
			@Override
			void act(String action) {
				if (action.equals("Hit"))
					enemyHealth -= 15;
				else
					health += 65;
			}
		});
		assertTrue(analysis.getBest().getWinRate() > 0.95);
		assertTrue(analysis.getWinRateLostWithout().get("Heal") > 0.9);
	}

	@Test
	public void findsStalling() {
		Analysis<String> analysis = analyze(new Duel("stall", 20, "Hit", "Drain") {
			@Override
			void act(String action) {
				enemyHealth -= action.equals("Hit") ? 34 : 3;
				if (action.equals("Drain"))
					incoming = 0;
			}
		});
		assertTrue(analysis.has(Finding.Problem.STALLING));
	}

	@Test
	public void findsMatchupsThatCannotBeWonOrLost() {
		assertTrue(analyze(new Duel("doomed", 60, "Hit", "Kick") {
			@Override
			void act(String action) {
				enemyHealth -= 10;
			}
		}).has(Finding.Problem.NEARLY_UNWINNABLE));
		assertTrue(analyze(new Duel("trivial", 1, "Hit", "Kick") {
			@Override
			void act(String action) {
				enemyHealth -= 20;
			}
		}).has(Finding.Problem.CANNOT_LOSE));
	}

	@Test
	public void leavesABalancedDuelAlone() {
		// Hitting opens a gap that only a block closes, so neither works alone and nothing drags on.
		Analysis<String> analysis = analyze(new Duel("fair", 24, "Hit", "Block", "Sweep") {
			@Override
			void act(String action) {
				boolean fresh = !action.equals(last);
				if (action.equals("Hit"))
					enemyHealth -= fresh ? 26 : 13;
				else if (action.equals("Sweep"))
					enemyHealth -= fresh ? 24 : 12;
				else
					incoming = fresh ? 0 : incoming;
			}
		});
		assertTrue(analysis.getFindings().toString(), analysis.getFindings().isEmpty());
	}

	@Test
	public void skipsActionsTheRulesDoNotAllow() {
		Match<String> match = new Match<String>() {
			private int turns;

			@Override
			public boolean isOver() {
				return turns == 3;
			}

			@Override
			public String getSituation() {
				return "any";
			}

			@Override
			public boolean canPlay(String action) {
				return action.equals("Legal");
			}

			@Override
			public void play(String action) {
				assertEquals("Legal", action);
				turns++;
			}

			@Override
			public boolean isWon() {
				return true;
			}

			@Override
			public double getScore() {
				return 1;
			}
		};
		Strategy<String> strategy = Strategy.always(Collections.singletonList("any"), Collections.singletonList("Illegal"));
		assertEquals(3, strategy.play(match, Arrays.asList("Illegal", "Legal"), 10));
	}

	@Test
	public void sumsUpWhatIsOverpoweredAcrossMatchups() {
		BalanceReport<String> report = new BalanceReport<String>();
		for (int damage = 18; damage < 23; damage++)
			report.add(analyze(new Duel("duel " + damage, damage, "Poke", "Nuke", "Rest") {
				@Override
				void act(String action) {
					enemyHealth -= action.equals("Nuke") ? 50 : action.equals("Poke") ? 10 : 0;
				}
			}));
		assertEquals(Collections.singletonList("Nuke"), report.getOverpowered());
		assertEquals(Arrays.asList("Poke", "Rest"), report.getNeverWorthIt());
		assertTrue(report.summarize().contains("ONE BUTTON WIN (5)"));
	}
}
