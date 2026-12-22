package com.d3games.engine.menu;

public class PartyItem implements MenuItem {
	private final Menu containingMenu;
	private final boolean viewStats;

	public PartyItem(Menu containingMenu) {
		this(containingMenu, false);
	}

	/** @param viewStats true for the main menu, where picking a member shows their stats screen */
	public PartyItem(Menu containingMenu, boolean viewStats) {
		this.containingMenu = containingMenu;
		this.viewStats = viewStats;
	}

	@Override
	public void trigger() throws Menu {
		PartyMenu partyMenu = new PartyMenu(viewStats);
		partyMenu.setParentMenu(containingMenu);
		throw partyMenu;
	}
}
