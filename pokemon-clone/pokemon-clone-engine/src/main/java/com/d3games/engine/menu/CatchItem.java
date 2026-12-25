package com.d3games.engine.menu;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;
import com.d3games.engine.item.ItemType;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;
import com.d3games.toolkit.sound.SoundPlayer;

public class CatchItem implements MenuItem {
	private static final double MINIMUM_CATCH_CHANCE = 0.1;
	private static final double MAXIMUM_CATCH_CHANCE = 0.9;

	@Override
	public MenuResult trigger() {
		Battle battle = GameManager.getInstance().getBattle();
		if (battle == null || !battle.isActive())
			return MenuResult.message("There is no active battle.");
		if (!battle.isEscapable())
			return MenuResult.message("You can't catch another trainer's creature!");
		if (GameManager.getInstance().getInventory().getCount(ItemType.POKEBALL) <= 0)
			return MenuResult.message("You're out of Pokeballs!");

		Party party = GameManager.getInstance().getParty();
		GameManager.getInstance().getInventory().use(ItemType.POKEBALL);
		Combatant enemy = battle.getEnemy();
		double hpFraction = enemy.getHealth() / (double) enemy.getMaximumHealth();
		double catchChance = Math.min(MAXIMUM_CATCH_CHANCE, Math.max(MINIMUM_CATCH_CHANCE, 1.0 - hpFraction));

		if (Math.random() < catchChance) {
			battle.catchEnemy();
			boolean toStorage = party.isFull();
			if (toStorage)
				GameManager.getInstance().getStorage().add(new Combatant(enemy));
			else
				party.add(new Combatant(enemy));
			SoundPlayer.play(SoundEffect.CATCH_SUCCESS);
			return MenuResult.message("Gotcha! " + enemy.getName() + " was caught!"
					+ (toStorage ? " Your party is full, so it was sent to the storage box." : ""));
		}
		SoundPlayer.play(SoundEffect.CATCH_FAIL);

		return MenuResult.message("The Pokeball missed! " + enemy.getName() + " broke free!" + EnemyTurn.take(battle));
	}
}
