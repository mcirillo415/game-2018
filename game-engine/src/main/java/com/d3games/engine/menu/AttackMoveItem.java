package com.d3games.engine.menu;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.BattleState;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Growth;
import com.d3games.engine.battle.Move;
import com.d3games.engine.battle.Stat;
import com.d3games.engine.battle.StatusEffect;
import com.d3games.engine.battle.TypeChart;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;
import com.d3games.toolkit.sound.SoundPlayer;

public class AttackMoveItem implements MenuItem {
	private final Move move;

	public AttackMoveItem(Move move) {
		this.move = move;
	}

	@Override
	public MenuResult trigger() {
		Battle battle = GameManager.getInstance().getBattle();
		if (battle == null || !battle.isActive())
			return MenuResult.message("There is no active battle.");

		Combatant player = battle.getPlayer();
		Combatant enemy = battle.getEnemy();
		StatusEffect enemyStatusBefore = enemy.getStatus();

		boolean paralyzed = battle.rollParalysisSkip(player);
		double effectiveness = 1.0;
		boolean enemyDefeated = false;
		boolean tookRecoil = false;
		int healedAmount = 0;
		int damage = 0;
		String statusMoveEffect = "";

		if (!paralyzed && move.isStatusMove()) {
			statusMoveEffect = battle.playerStatusMove(move);
			SoundPlayer.play(SoundEffect.STATUS_MOVE);
			// Poison or burn can still finish the enemy off at the end of the turn.
			enemyDefeated = battle.getState() == BattleState.PLAYER_WON;
			if (enemyDefeated)
				SoundPlayer.play(SoundEffect.FAINT);
		} else if (!paralyzed) {
			effectiveness = TypeChart.getMultiplier(move.getElementType(), enemy.getElementType());
			damage = Math.max(1, (int) Math.round(player.getAttackPower() * move.getDamageMultiplier()
					* effectiveness * battle.getStatMultiplier(player, Stat.ATTACK)));
			battle.playerAttack(damage, move);
			if (effectiveness > 1.0)
				SoundPlayer.play(SoundEffect.SUPER_EFFECTIVE);
			else if (effectiveness < 1.0)
				SoundPlayer.play(SoundEffect.NOT_VERY_EFFECTIVE);
			else
				SoundPlayer.play(SoundEffect.ATTACK_HIT);

			enemyDefeated = battle.getState() == BattleState.PLAYER_WON;
			if (enemyDefeated)
				SoundPlayer.play(SoundEffect.FAINT);

			if (battle.isActive()) {
				if (move.getRecoilFraction() > 0) {
					player.takeDamage(Math.max(1, (int) Math.round(damage * move.getRecoilFraction())));
					tookRecoil = true;
				}
				if (move.getLifestealFraction() > 0) {
					healedAmount = (int) Math.round(damage * move.getLifestealFraction());
					if (healedAmount > 0)
						player.heal(healedAmount);
				}
			}
		}

		boolean evaded = battle.isActive() && !paralyzed && Math.random() < move.getEvadeChance();
		String enemyTurn = "";
		if (evaded)
			EnemyTurn.skip(battle);
		else
			enemyTurn = EnemyTurn.take(battle);

		StringBuilder resultMessage = new StringBuilder();
		if (paralyzed) {
			resultMessage.append(player.getName()).append(" is paralyzed and can't move!");
		} else {
			resultMessage.append(move.getName()).append(" selected.").append(statusMoveEffect);
			if (effectiveness > 1.0)
				resultMessage.append(" It's super effective!");
			else if (effectiveness < 1.0)
				resultMessage.append(" It's not very effective...");
			if (!move.isStatusMove() && enemyStatusBefore == StatusEffect.NONE && enemy.getStatus() != StatusEffect.NONE)
				resultMessage.append(" ").append(enemy.getName()).append(" was afflicted with ")
						.append(enemy.getStatus()).append("!");
			if (tookRecoil)
				resultMessage.append(" You took recoil damage!");
			if (healedAmount > 0)
				resultMessage.append(" You recovered ").append(healedAmount).append(" HP!");
		}
		if (evaded)
			resultMessage.append(" You dodged the counterattack!");
		resultMessage.append(enemyTurn);
		if (enemyDefeated) {
			resultMessage.append(" ").append(enemy.getName()).append(" fainted! You gained ")
					.append(enemy.getExperienceReward()).append(" EXP.");
			if (battle.getParty().getMembers().stream().anyMatch(member -> member != player && !member.isFainted()))
				resultMessage.append(" Your party gained ").append(battle.getSharedExperience()).append(" each.");
			if (!battle.isEscapable()) {
				int currencyReward = enemy.getCurrencyReward();
				GameManager.getInstance().getWallet().add(currencyReward);
				resultMessage.append(" You found ").append(currencyReward).append(" Bones!");
				if (battle.getSourceNpc() != null)
					GameManager.getInstance().recordNpcDefeated(battle.getSourceNpc());
			}
			for (Growth growth : battle.getGrowths()) {
				// Anyone else's growth is reported afterwards, one message at a time.
				if (growth.getMember() == player)
					resultMessage.append(" ").append(growth.describe());
			}
			if (!battle.getGrowths().isEmpty())
				SoundPlayer.play(SoundEffect.LEVEL_UP);
		}
		return MenuResult.message(resultMessage.toString());
	}
}
