package com.d3games.gameui;

import java.io.IOException;
import java.net.URL;

import javax.swing.JFrame;

import com.d3games.engine.map.MapCreator;
import com.d3games.engine.menu.MenuCreator;

public class GameGUI extends JFrame {
	private static final long serialVersionUID = 1L;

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
			add(new GameScreen(skipTitleScreen));
			setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			setTitle(GameScreen.GAME_TITLE);
			setResizable(true);
			pack();
			setLocationRelativeTo(null);
			setVisible(true);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

}
