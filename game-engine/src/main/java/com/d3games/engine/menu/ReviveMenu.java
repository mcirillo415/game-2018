package com.d3games.engine.menu;

public class ReviveMenu extends MemberListMenu {
	public ReviveMenu() {
		super("USE REVIVE ON", ReviveTargetItem::new);
	}
}
