package com.d3games.engine.menu;

public class HealMenu extends MemberListMenu {
	public HealMenu() {
		super("USE POTION ON", HealTargetItem::new);
	}
}
