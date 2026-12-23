package com.d3games.engine.menu;

import com.d3games.engine.GameManager;
import com.d3games.toolkit.menu.Menu;

public class MenuCreator {
	private static MenuCreator menuCreator;
	private Menu mainMenu;

	private MenuCreator() {
		
	}

	public static MenuCreator getInstance() {
		if (menuCreator == null)
			menuCreator = new MenuCreator();
		return menuCreator;
	}
	
	public Menu getMainMenu() {
		return mainMenu;
	}

	public void generateMenu() {
		mainMenu = new Menu("MENU");
		mainMenu.add("Player Stats", new PlayerStatsItem());
		mainMenu.add("Party", new PartyItem(true));
		mainMenu.add("Bag", new InventoryItem());
		Menu items = new Menu("MENU");
		items.add("Pokeball", new UselessItem("What the heck is this?"));
		items.add("Pokeflute", new UselessItem("Looks like a regular flute to me..."));
		items.add("Bicycle", new UselessItem("I don't know how to ride a bike..."));
		mainMenu.add("Items", items);
		Save save = new Save();
		mainMenu.add("Save", save);
		mainMenu.add("Load", new Load());
		GameManager.getInstance().setMainMenu(mainMenu);
	}

	public void generateBattleMenu() {
		Menu battleMenu = new Menu("BATTLE");
		battleMenu.add("Attack", new AttackItem());
		battleMenu.add("Bag", new InventoryItem());
		battleMenu.add("Party", new PartyItem());
		battleMenu.add("Run", new EscapeItem());
		GameManager.getInstance().setBattleMenu(battleMenu);
	}

}
