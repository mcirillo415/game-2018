package com.d3games.engine.menu;

import com.d3games.engine.GameManager;
import com.d3games.engine.item.ItemType;
import com.d3games.toolkit.menu.Menu;

public class InventoryMenu extends Menu {
	public InventoryMenu() {
		super("BAG");
		int potions = GameManager.getInstance().getInventory().getCount(ItemType.POTION);
		int pokeballs = GameManager.getInstance().getInventory().getCount(ItemType.POKEBALL);
		int revives = GameManager.getInstance().getInventory().getCount(ItemType.REVIVE);
		add("Potion x" + potions, new PotionItem());
		add("Pokeball x" + pokeballs, new CatchItem());
		add("Revive x" + revives, new ReviveItem());
	}
}
