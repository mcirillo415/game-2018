package com.d3games.engine.menu;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.BattleState;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;
import com.d3games.toolkit.sound.SoundPlayer;

public class SwitchToMemberItem implements MenuItem {
	private final Combatant target;

	public SwitchToMemberItem(Combatant target) {
		this.target = target;
	}

	@Override
	public MenuResult trigger() {
		Party party = GameManager.getInstance().getParty();
		if (target.isFainted())
			return MenuResult.message(target.getName() + " has fainted and can't battle!");
		if (party.getActive() == target)
			return MenuResult.message(target.getName() + " is already in battle!");

		party.setActive(target);

		StringBuilder resultMessage = new StringBuilder("Went with " + target.getName() + "!");

		Battle battle = GameManager.getInstance().getBattle();
		if (battle != null && battle.isActive()) {
			battle.endTurn();
			battle.enemyAttack();
			if (battle.isActive())
				battle.endTurn();

			resultMessage.append(battle.describeLastEnemyAction());
			if (battle.getState() == BattleState.PLAYER_LOST) {
				resultMessage.append(" ").append(target.getName()).append(" was defeated!");
				SoundPlayer.play(SoundEffect.GAME_OVER);
			} else if (battle.isActive() && battle.getPlayer() != target) {
				resultMessage.append(" ").append(target.getName()).append(" fainted! ")
						.append(battle.getPlayer().getName()).append(" was sent out!");
				SoundPlayer.play(SoundEffect.FAINT);
			}
		}

		return MenuResult.message(resultMessage.toString());
	}
}
