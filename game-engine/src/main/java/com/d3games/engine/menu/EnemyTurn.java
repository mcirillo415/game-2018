package com.d3games.engine.menu;

import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.BattleState;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.sound.SoundPlayer;

/** The enemy's answer to whatever the player just spent their turn on: an attack, an item, a switch. */
final class EnemyTurn {

	private EnemyTurn() {
	}

	/**
	 * Plays the enemy's turn and hands the next one back to the player. Returns what happened, ready
	 * to add to a message; "" when there is no battle going on, as when using a potion on the map.
	 */
	static String take(Battle battle) {
		if (battle == null || !battle.isActive())
			return "";
		Combatant defender = battle.getPlayer();
		battle.endTurn();
		battle.enemyAttack();
		if (battle.isActive())
			battle.endTurn();

		String result = battle.describeLastEnemyAction();
		if (battle.getState() == BattleState.PLAYER_LOST) {
			SoundPlayer.play(SoundEffect.GAME_OVER);
			return result + " " + defender.getName() + " was defeated!";
		}
		if (battle.getPlayer() != defender) {
			SoundPlayer.play(SoundEffect.FAINT);
			return result + " " + defender.getName() + " fainted! " + battle.getPlayer().getName() + " was sent out!";
		}
		return result;
	}

	/** Passes over the enemy's turn, for when the player dodged it. */
	static void skip(Battle battle) {
		battle.guard(0);
		battle.endTurn();
		battle.endTurn();
	}
}
