package com.d3games.engine.map;

import com.d3games.engine.GameManager;
import com.d3games.engine.menu.ShopMenu;

public class ShopNPC extends NPC {

	public ShopNPC() {
		super(false);
	}

	public ShopNPC(Unit pos) {
		super(pos, false);
	}

	@Override
	public String prompt() {
		GameManager.getInstance().triggerMenu(new ShopMenu());
		return "Welcome to the shop! Take a look around.";
	}
}
