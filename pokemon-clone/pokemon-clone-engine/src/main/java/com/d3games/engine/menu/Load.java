package com.d3games.engine.menu;

import java.io.File;
import java.io.IOException;

import com.d3games.engine.GameManager;
import com.d3games.engine.SaveManager;
import com.d3games.engine.battle.Battle;
import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;

public class Load implements MenuItem {

	@Override
	public MenuResult trigger() {
		Battle battle = GameManager.getInstance().getBattle();
		if (battle != null && battle.isActive())
			return MenuResult.message("Can't load during a battle!");

		File file = SaveManager.SAVE_FILE;
		if (!file.exists())
			return MenuResult.message("No save file found!");

		try {
			SaveManager.getInstance().load(file);
			return MenuResult.message("Game loaded!");
		} catch (IOException ex) {
			return MenuResult.message("Failed to load the game.");
		}
	}

}
