package com.d3games.engine.menu;

import java.util.ArrayList;
import java.util.List;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.BattleState;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Combo;
import com.d3games.engine.battle.Growth;
import com.d3games.engine.battle.Move;
import com.d3games.engine.battle.Stat;
import com.d3games.engine.battle.StatusEffect;
import com.d3games.engine.battle.TypeChart;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;
import com.d3games.toolkit.sound.SoundPlayer;

/** Spends the player's turn on a combo, then lets the enemy answer. */
public class ComboAttack implements MenuItem {
	private final List<Move> moves;

	public ComboAttack(List<Move> moves) {
		this.moves = new ArrayList<Move>(moves);
	}

	@Override
	public MenuResult trigger() {
		Battle battle = GameManager.getInstance().getBattle();
		if (battle == null || !battle.isActive())
			return MenuResult.message("There is no active battle.");

		Combatant player = battle.getPlayer();
		player.setLastCombo(moves);
		StringBuilder text = new StringBuilder();
		if (battle.rollParalysisSkip(player)) {
			text.append(player.getName()).append(" is paralyzed and can't move!").append(EnemyTurn.take(battle));
			return MenuResult.message(text.toString());
		}

		Combo combo = battle.combine(moves);
		battle.recordCombo(moves);
		text.append(combo.getName()).append("!");
		boolean counter = combo.getType() == Combo.Type.COUNTER;
		if (!counter)
			strike(battle, player, combo, text);
		if (battle.isActive())
			support(battle, combo, text);
		battle.guard(combo.getBlock());
		battle.finishPlayerActions();

		if (battle.isActive()) {
			if (!player.isFainted() && Math.random() < combo.getEvadeChance()) {
				text.append(" You dodged the counterattack!");
				EnemyTurn.skip(battle);
			} else {
				text.append(EnemyTurn.take(battle));
			}
		}
		if (counter && battle.isActive() && battle.getPlayer() == player)
			counter(battle, player, combo, text);
		if (battle.getState() == BattleState.PLAYER_WON)
			win(battle, player, text);
		return MenuResult.message(text.toString());
	}

	/** Lands every hit of the combo, then settles its recoil and healing. */
	private static void strike(Battle battle, Combatant player, Combo combo, StringBuilder text) {
		if (combo.getHits().isEmpty())
			return;
		Combatant enemy = battle.getEnemy();
		StatusEffect statusBefore = enemy.getStatus();
		double bestEffectiveness = 0;
		double recoil = 0;
		double healing = 0;
		for (Move hit : combo.getHits()) {
			if (!battle.isActive())
				break;
			double effectiveness = TypeChart.getMultiplier(hit.getElementType(), enemy.getElementType());
			bestEffectiveness = Math.max(bestEffectiveness, effectiveness);
			int damage = Math.max(1, (int) Math.round(player.getAttackPower() * hit.getDamageMultiplier()
					* effectiveness * battle.getStatMultiplier(player, Stat.ATTACK)));
			battle.playerHit(damage, hit, combo.ignoresDefense());
			recoil += damage * hit.getRecoilFraction();
			healing += damage * hit.getLifestealFraction();
		}
		if (bestEffectiveness > 1.0) {
			text.append(" It's super effective!");
			SoundPlayer.play(SoundEffect.SUPER_EFFECTIVE);
		} else if (bestEffectiveness < 1.0) {
			text.append(" It's not very effective...");
			SoundPlayer.play(SoundEffect.NOT_VERY_EFFECTIVE);
		} else {
			SoundPlayer.play(SoundEffect.ATTACK_HIT);
		}
		if (enemy.getStatus() != StatusEffect.NONE && enemy.getStatus() != statusBefore)
			text.append(" ").append(enemy.getName()).append(" was afflicted with ").append(enemy.getStatus()).append("!");
		if (!battle.isActive())
			return;
		if (recoil > 0) {
			player.takeDamage(Math.max(1, (int) Math.round(recoil)));
			text.append(" You took recoil damage!");
		}
		int healed = (int) Math.round(healing);
		if (healed > 0 && !player.isFainted()) {
			player.heal(healed);
			text.append(" You recovered ").append(healed).append(" HP!");
		}
	}

	private static void support(Battle battle, Combo combo, StringBuilder text) {
		if (combo.getEffects().isEmpty() || battle.getPlayer().isFainted())
			return;
		if (combo.getHits().isEmpty())
			SoundPlayer.play(SoundEffect.STATUS_MOVE);
		for (Combo.Effect effect : combo.getEffects()) {
			if (Math.random() < effect.getChance())
				text.append(battle.playerEffect(effect.getMove()));
			else
				text.append(" ").append(effect.getMove().getName()).append(" didn't work!");
		}
	}

	/** Answers an attack with the combo's hit, if there was one to answer. */
	private static void counter(Battle battle, Combatant player, Combo combo, StringBuilder text) {
		Move answered = battle.getLastEnemyMove();
		if (answered == null || answered.isStatusMove()) {
			text.append(" There was nothing to counter.");
			return;
		}
		text.append(" ").append(player.getName()).append(" hit back!");
		int healthBefore = player.getHealth();
		strike(battle, player, combo, text);
		// The enemy's turn is over, so nothing would notice a creature felled here by its own recoil.
		if (player.isFainted() && healthBefore > 0)
			player.setHealth(1);
	}

	private static void win(Battle battle, Combatant player, StringBuilder text) {
		Combatant enemy = battle.getEnemy();
		SoundPlayer.play(SoundEffect.FAINT);
		text.append(" ").append(enemy.getName()).append(" fainted! You gained ")
				.append(enemy.getExperienceReward()).append(" EXP.");
		if (battle.getParty().getMembers().stream().anyMatch(member -> member != player && !member.isFainted()))
			text.append(" Your party gained ").append(battle.getSharedExperience()).append(" each.");
		if (!battle.isEscapable()) {
			int currencyReward = enemy.getCurrencyReward();
			GameManager.getInstance().getWallet().add(currencyReward);
			text.append(" You found ").append(currencyReward).append(" Bones!");
			if (battle.getSourceNpc() != null)
				GameManager.getInstance().recordNpcDefeated(battle.getSourceNpc());
		}
		for (Growth growth : battle.getGrowths()) {
			// Anyone else's growth is reported afterwards, one message at a time.
			if (growth.getMember() == player)
				text.append(" ").append(growth.describe());
		}
		if (!battle.getGrowths().isEmpty())
			SoundPlayer.play(SoundEffect.LEVEL_UP);
	}
}
