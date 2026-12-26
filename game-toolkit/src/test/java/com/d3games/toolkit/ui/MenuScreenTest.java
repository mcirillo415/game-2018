package com.d3games.toolkit.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Collections;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;
import com.d3games.toolkit.save.SaveFile;
import com.d3games.toolkit.settings.Settings;
import com.d3games.toolkit.settings.SettingsMenu;
import com.d3games.toolkit.sound.SoundPlayer;

public class MenuScreenTest {
	private final Settings settings = new Settings(SaveFile.inMemory());
	private final Menu first = new Menu("");
	private final Menu settingsMenu = new SettingsMenu(settings);
	private MenuScreen screen;

	@Before
	public void setup() {
		SoundPlayer.setMuted(true);
		first.add("Settings", settingsMenu);
		first.add("Load", () -> MenuResult.message("Nothing to load"));
		screen = new MenuScreen(first, Collections::emptyList);
	}

	@After
	public void cleanup() {
		SoundPlayer.setMuted(false);
		SoundPlayer.setVolume(1);
	}

	@Test
	public void leftAndRightChangeAValueOrElseMoveBetweenMenus() {
		screen.right();
		assertSame(settingsMenu, screen.getMenu());
		screen.left();
		assertSame(settingsMenu, screen.getMenu());
		assertEquals(Settings.MAX_VOLUME - 1, settings.getVolume());
		screen.right();
		assertEquals(Settings.MAX_VOLUME, settings.getVolume());
		screen.up(); // round to Back
		screen.left();
		assertSame(first, screen.getMenu());
	}

	@Test
	public void theBackItemAndTheBackKeyReturnToTheFirstMenuAndNoFurther() {
		screen.confirm();
		screen.up();
		screen.confirm();
		assertSame(first, screen.getMenu());
		screen.confirm();
		assertTrue(screen.back());
		assertFalse(screen.back());
		assertSame(first, screen.getMenu());
	}

	@Test
	public void aMessageStaysUntilTheNextKey() {
		screen.down();
		screen.confirm();
		assertEquals("Nothing to load", screen.getMessage());
		draw();
		screen.up();
		assertNull(screen.getMessage());
		screen.confirm();
		draw();
	}

	private void draw() {
		Graphics2D g = new BufferedImage(400, 300, BufferedImage.TYPE_INT_RGB).createGraphics();
		screen.paint(g, 200, 20, 260);
		g.dispose();
	}
}
