package com.d3games.toolkit.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A titled list of choices with a cursor. Menus nest: a Menu is itself a {@link MenuItem} that
 * opens when chosen. This class knows nothing about drawing or input; the UI calls up/down/back and
 * triggerSelected, then acts on the {@link MenuResult}.
 */
public class Menu implements MenuItem {
	private final String title;
	private final List<String> itemNames = new ArrayList<String>();
	private final List<MenuItem> items = new ArrayList<MenuItem>();
	private int selected = 0;
	private Menu parentMenu;

	public Menu(String title) {
		this.title = title;
	}

	public String getTitle() {
		return title;
	}

	public void add(String displayName, MenuItem menuItem) {
		if (menuItem instanceof Menu)
			((Menu) menuItem).setParentMenu(this);
		itemNames.add(displayName);
		items.add(menuItem);
	}

	public void setParentMenu(Menu parent) {
		parentMenu = parent;
	}

	/** The labels to draw, in order. Override to build labels that change while the menu is open. */
	public List<String> getDisplayNames() {
		return Collections.unmodifiableList(itemNames);
	}

	public int getSelectedIndex() {
		return selected;
	}

	/** Puts the cursor on an item; an index that doesn't exist is ignored. */
	public void select(int index) {
		if (index >= 0 && index < items.size())
			selected = index;
	}

	/** Moves the cursor up, from the top round to the bottom; false if there is nowhere else to go. */
	public boolean up() {
		return moveCursor(-1);
	}

	/** Moves the cursor down, from the bottom round to the top; false if there is nowhere else to go. */
	public boolean down() {
		return moveCursor(1);
	}

	private boolean moveCursor(int step) {
		if (items.size() < 2)
			return false;
		selected = Math.floorMod(selected + step, items.size());
		return true;
	}

	/** Resets the cursor and returns the menu this one was opened from, or null at the top level. */
	public Menu back() {
		if (parentMenu == null)
			return null;
		selected = 0;
		return parentMenu;
	}

	/** Opens the selected item if it is a submenu; does nothing for any other kind of item. */
	public MenuResult accessSelected() {
		return !items.isEmpty() && items.get(selected) instanceof Menu ? triggerSelected() : MenuResult.none();
	}

	/**
	 * Chooses the selected item. A menu it opens that has no parent yet gets this one, so items that
	 * build a menu on the fly need not know where they were opened from.
	 */
	public MenuResult triggerSelected() {
		if (items.isEmpty())
			return MenuResult.none();
		MenuResult result = items.get(selected).trigger();
		Menu opened = result.getMenu();
		if (opened != null && opened.parentMenu == null && opened != this)
			opened.setParentMenu(this);
		return result;
	}

	@Override
	public MenuResult trigger() {
		return MenuResult.open(this);
	}
}
