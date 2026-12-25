package com.d3games.engine.menu;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;

public class PlayerStatsItem implements MenuItem {

	@Override
	public MenuResult trigger() {
		Combatant player = GameManager.getInstance().getPlayerCombatant();
		int bones = GameManager.getInstance().getWallet().getBalance();
		return MenuResult.message(String.format(
				"Lv %d | HP %d/%d | ATK %d | DEF %d | EXP %d/%d | Bones %d",
				player.getLevel(), player.getHealth(), player.getMaximumHealth(),
				player.getAttackPower(), player.getDefense(),
				player.getExperience(), player.getExperienceToNextLevel(), bones));
	}
}
