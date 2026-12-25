package com.d3games.pokemon.balance;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import com.d3games.balance.Game;
import com.d3games.balance.Match;
import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.BattleState;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Move;
import com.d3games.engine.battle.Moves;
import com.d3games.engine.battle.Party;
import com.d3games.engine.battle.SmartMoveSelector;
import com.d3games.engine.battle.StatusEffect;
import com.d3games.engine.menu.ComboAttack;

/**
 * One creature fighting a trainer alone, played with the game's own battle code. It uses the shared
 * GameManager, so it can't run while a game is being played in the same program.
 */
final class ComboBattleGame implements Game<ComboChoice> {
	private static final int MAXIMUM_TURNS = 60;
	private static final List<String> SITUATIONS = Collections.unmodifiableList(Arrays.asList(
			situation(false, false), situation(false, true), situation(true, false), situation(true, true)));

	private final String name;
	private final Combatant player;
	private final Supplier<Combatant> enemy;
	private final List<ComboChoice> choices = new ArrayList<ComboChoice>();

	ComboBattleGame(String name, Combatant player, Supplier<Combatant> enemy) {
		this.name = name;
		this.player = player;
		this.enemy = enemy;
		List<Move> moves = new ArrayList<Move>(player.getMoves());
		moves.add(Moves.GUARD);
		// The order of a combo's moves hardly matters, so each mix is only tried in one.
		for (int a = 0; a < moves.size(); a++)
			for (int b = a; b < moves.size(); b++)
				for (int c = b; c < moves.size(); c++)
					choices.add(new ComboChoice(Arrays.asList(moves.get(a), moves.get(b), moves.get(c))));
	}

	private static String situation(boolean hurt, boolean enemyAfflicted) {
		return (hurt ? "hurt" : "healthy") + (enemyAfflicted ? ", enemy afflicted" : ", enemy fine");
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public List<ComboChoice> getActions() {
		return choices;
	}

	@Override
	public String getCategory(ComboChoice choice) {
		return choice.getCategory();
	}

	@Override
	public List<String> getSituations() {
		return SITUATIONS;
	}

	@Override
	public int getMaximumTurns() {
		return MAXIMUM_TURNS;
	}

	@Override
	public Match<ComboChoice> start() {
		return new BattleMatch(new Combatant(player), enemy.get());
	}

	private static final class BattleMatch implements Match<ComboChoice> {
		private final Combatant fighter;
		private final Battle battle;

		private BattleMatch(Combatant fighter, Combatant enemy) {
			this.fighter = fighter;
			GameManager game = GameManager.getInstance();
			game.reset();
			game.setParty(new Party(fighter));
			battle = new Battle(game.getParty(), enemy, false);
			battle.setEnemyMoveSelector(new SmartMoveSelector());
			game.setBattle(battle);
		}

		@Override
		public boolean isOver() {
			return !battle.isActive();
		}

		@Override
		public String getSituation() {
			return situation(healthOf(fighter) < 0.5, battle.getEnemy().getStatus() != StatusEffect.NONE);
		}

		@Override
		public void play(ComboChoice choice) {
			new ComboAttack(choice.getMoves()).trigger();
		}

		@Override
		public boolean isWon() {
			return battle.getState() == BattleState.PLAYER_WON;
		}

		@Override
		public double getScore() {
			return isWon() ? 0.5 + 0.5 * healthOf(fighter) : 0.5 * (1 - healthOf(battle.getEnemy()));
		}

		private static double healthOf(Combatant combatant) {
			return combatant.getHealth() / (double) combatant.getMaximumHealth();
		}
	}
}
