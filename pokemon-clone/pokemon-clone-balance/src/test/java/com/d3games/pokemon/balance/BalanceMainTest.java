package com.d3games.pokemon.balance;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.After;
import org.junit.Test;

import com.d3games.balance.Match;
import com.d3games.engine.GameManager;
import com.d3games.gameui.EnemyType;
import com.d3games.gameui.TrainerType;

public class BalanceMainTest {
	@After
	public void cleanup() {
		GameManager.getInstance().reset();
	}

	private static String run(String... args) {
		ByteArrayOutputStream text = new ByteArrayOutputStream();
		BalanceMain.run(args, new PrintStream(text));
		return text.toString();
	}

	@Test
	public void reportsOnOneMatchup() {
		PrintStream console = System.out;
		String report = run("--monster", "shell crab", "--trainer", "Pebble", "--level", "3", "--effort", "1");
		assertTrue(report, report.contains("Shell Crab Lv3 vs Pebble Lv2"));
		assertTrue(report, report.contains("Best plan"));
		assertEquals("The console is given back", console, System.out);
	}

	@Test
	public void everyMixOfMovesIsTriedOnceAndMatchesStartFresh() {
		ComboBattleGame game = BalanceMain.matchup(EnemyType.WILD_DOG, TrainerType.FANG, 0);
		assertEquals(35, game.getActions().size()); // three picks out of four moves and Guard
		for (int i = 0; i < 2; i++) {
			Match<ComboChoice> match = game.start();
			assertEquals("healthy, enemy fine", match.getSituation());
			assertEquals(0, match.getScore(), 0);
			match.play(game.getActions().get(0));
		}
	}

	@Test(expected = IllegalArgumentException.class)
	public void unknownNamesAreRejected() {
		run("--monster", "Nobody");
	}
}
