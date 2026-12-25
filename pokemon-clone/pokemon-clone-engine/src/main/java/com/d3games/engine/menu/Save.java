package com.d3games.engine.menu;

import java.io.File;
import java.io.IOException;

import com.d3games.engine.GameManager;
import com.d3games.engine.SaveManager;
import com.d3games.engine.battle.Battle;
import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;

public class Save implements MenuItem {

	@Override
	public MenuResult trigger() {
		Battle battle = GameManager.getInstance().getBattle();
		if (battle != null && battle.isActive())
			return MenuResult.message("Can't save during a battle!");

		try {
			SaveManager.getInstance().save(new File("save.txt"));
			return MenuResult.message("Game saved!");
		} catch (IOException ex) {
			return MenuResult.message("Failed to save the game.");
		}
	}

}
