package com.d3games.gameui;

import java.io.IOException;
import java.net.URL;

import com.d3games.engine.map.MapCreator;
import com.d3games.engine.menu.MenuCreator;
import com.d3games.toolkit.save.SaveFile;
import com.d3games.toolkit.settings.Settings;
import com.d3games.toolkit.settings.SettingsMenu;
import com.d3games.toolkit.ui.GameWindow;

/** Loads the world and opens the game window. */
public class GameGUI {

	public GameGUI(URL world) {
		this(world, false);
	}

	public GameGUI(URL world, boolean skipTitleScreen) {
		MapCreator.getInstance();
		MenuCreator.getInstance();
		try {
			MapCreator.getInstance().generateWorld(world);
			MenuCreator.getInstance().generateMenu();
			MenuCreator.getInstance().generateBattleMenu();
			Settings settings = new Settings(SaveFile.of("pokeclone"));
			MenuCreator.getInstance().getMainMenu().add("Settings", new SettingsMenu(settings));
			GameWindow.open(GameScreen.GAME_TITLE, new GameScreen(skipTitleScreen, settings), settings);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

}
