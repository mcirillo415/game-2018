package com.d3games.toolkit.ui;

import java.awt.Graphics2D;
import java.util.List;

import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;
import com.d3games.toolkit.sound.Sound;
import com.d3games.toolkit.sound.SoundPlayer;

/**
 * Runs a menu and the menus opened from it, as on a start screen or while paused: which one is
 * open, what each key does, and how it is drawn. The game turns its own keys into calls to
 * {@link #up()}, {@link #confirm()} and so on, and paints whatever is behind.
 */
public class MenuScreen {
	private static final int ROW_HEIGHT = 28;
	private static final int MARGIN = 12;
	private static final int HEADER_HEIGHT = 46;

	private final Sound moveSound;
	private Menu menu;
	private String message;

	/** @param moveSound played when the cursor moves or something is chosen */
	public MenuScreen(Menu firstMenu, Sound moveSound) {
		menu = firstMenu;
		this.moveSound = moveSound;
	}

	/** The menu that is open now. */
	public Menu getMenu() {
		return menu;
	}

	/** What the last choice had to say, until the next key; null if nothing. */
	public String getMessage() {
		return message;
	}

	public void up() {
		message = null;
		playIf(menu.up());
	}

	public void down() {
		message = null;
		playIf(menu.down());
	}

	/** Lowers the selected value, or goes back if it isn't one. */
	public void left() {
		message = null;
		if (menu.adjust(-1))
			playIf(true);
		else
			back();
	}

	/** Raises the selected value, or opens the selected menu. */
	public void right() {
		message = null;
		if (menu.adjust(1))
			playIf(true);
		else
			show(menu.accessSelected());
	}

	public void confirm() {
		message = null;
		playIf(true);
		show(menu.triggerSelected());
	}

	/** Goes back to the menu this one was opened from; false if this is the first. */
	public boolean back() {
		message = null;
		Menu previous = menu.back();
		if (previous == null)
			return false;
		menu = previous;
		playIf(true);
		return true;
	}

	private void show(MenuResult result) {
		if (result.isBack())
			back();
		else if (result.getMenu() != null)
			menu = result.getMenu();
		message = result.getMessage();
	}

	private void playIf(boolean changed) {
		if (changed)
			SoundPlayer.play(moveSound);
	}

	/** Draws the open menu with the middle of its top edge at the given place. */
	public void paint(Graphics2D g, int centerX, int y, int width) {
		List<String> items = menu.getDisplayNames();
		String note = message != null ? message : menu.getDescription();
		int x = centerX - width / 2;
		int listHeight = items.size() * ROW_HEIGHT;
		int noteHeight = note == null ? 0 : Ui.LINE_HEIGHT + 8;
		boolean titled = !menu.getTitle().isEmpty();
		int height = (titled ? HEADER_HEIGHT : MARGIN) + listHeight + noteHeight + MARGIN;
		if (titled)
			Ui.titledPanel(g, menu.getTitle(), null, x, y, width, height);
		else
			Ui.panel(g, x, y, width, height);
		int listY = y + (titled ? HEADER_HEIGHT : MARGIN);
		g.setFont(Ui.HEADING);
		Ui.menuList(g, items, menu.getSelectedIndex(), x + MARGIN, listY, width - 2 * MARGIN, listHeight, ROW_HEIGHT);
		g.setFont(Ui.BODY);
		if (note != null)
			Ui.centeredText(g, note, centerX, listY + listHeight + Ui.LINE_HEIGHT + 2, message != null ? Ui.ACCENT : Ui.TEXT_DIM);
	}
}
