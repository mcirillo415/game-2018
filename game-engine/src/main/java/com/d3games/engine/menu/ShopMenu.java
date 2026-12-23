package com.d3games.engine.menu;

import com.d3games.engine.item.ItemType;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;

public class ShopMenu extends Menu {
	private static final int POTION_PRICE = 10;
	private static final int POKEBALL_PRICE = 15;
	private static final int REVIVE_PRICE = 25;

	public ShopMenu() {
		super("SHOP");
		add("Potion - " + POTION_PRICE + " Bones", new BuyItemItem(ItemType.POTION, POTION_PRICE));
		add("Pokeball - " + POKEBALL_PRICE + " Bones", new BuyItemItem(ItemType.POKEBALL, POKEBALL_PRICE));
		add("Revive - " + REVIVE_PRICE + " Bones", new BuyItemItem(ItemType.REVIVE, REVIVE_PRICE));
		add("Exit", MenuResult::close);
	}
}
