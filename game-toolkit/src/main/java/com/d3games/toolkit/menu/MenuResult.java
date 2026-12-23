package com.d3games.toolkit.menu;

/** What choosing a menu item led to: another menu to show, a message to show, or neither. */
public final class MenuResult {
	private static final MenuResult NONE = new MenuResult(null, null);

	private final Menu menu;
	private final String message;

	private MenuResult(Menu menu, String message) {
		this.menu = menu;
		this.message = message;
	}

	public static MenuResult open(Menu menu) {
		return new MenuResult(menu, null);
	}

	public static MenuResult message(String message) {
		return new MenuResult(null, message);
	}

	/** Nothing for the UI to show. */
	public static MenuResult none() {
		return NONE;
	}

	/** The menu to open, or null. */
	public Menu getMenu() {
		return menu;
	}

	/** The message to show, or null. */
	public String getMessage() {
		return message;
	}
}
