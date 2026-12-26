package com.d3games.toolkit.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

import com.d3games.toolkit.save.SaveFile;
import com.d3games.toolkit.sound.SoundPlayer;

public class SettingsMenuTest {
	private final SaveFile file = SaveFile.inMemory();
	private final Settings settings = new Settings(file);
	private final SettingsMenu menu = new SettingsMenu(settings);

	@After
	public void restoreVolume() {
		SoundPlayer.setVolume(1);
	}

	@Test
	public void theVolumeStopsAtBothEndsAndIsKept() {
		menu.adjust(1);
		assertEquals(Settings.MAX_VOLUME, settings.getVolume());
		menu.adjust(-1);
		assertEquals("Sound\t< 90% >", menu.getDisplayNames().get(0));
		assertEquals(9, new Settings(file).getVolume());
		for (int i = 0; i < 20; i++)
			menu.adjust(-1);
		assertEquals("Sound\t< Off >", menu.getDisplayNames().get(0));
	}

	@Test
	public void choosingTheVolumeGoesRound() {
		menu.triggerSelected();
		assertEquals(0, settings.getVolume());
		menu.triggerSelected();
		assertEquals(1, settings.getVolume());
	}

	@Test
	public void turningOnFullScreenTellsTheWindowAndIsKept() {
		int[] told = new int[1];
		settings.setFullScreenListener(() -> told[0]++);
		menu.down();
		assertTrue(menu.adjust(1));
		assertTrue(settings.isFullScreen());
		assertTrue(new Settings(file).isFullScreen());
		menu.triggerSelected();
		assertFalse(settings.isFullScreen());
		assertEquals(2, told[0]);
	}

	@Test
	public void backHasNothingToAdjust() {
		menu.up();
		assertFalse(menu.adjust(1));
		assertTrue(menu.triggerSelected().isBack());
	}

	@Test
	public void aSenselessSavedVolumeIsBroughtIntoRange() {
		file.set("settings.volume", 5000);
		assertEquals(Settings.MAX_VOLUME, new Settings(file).getVolume());
	}
}
