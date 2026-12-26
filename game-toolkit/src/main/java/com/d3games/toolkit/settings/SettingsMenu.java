package com.d3games.toolkit.settings;

import java.util.Arrays;
import java.util.List;

import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;

/** Lets the player change the {@link Settings}. Add it to any menu. */
public class SettingsMenu extends Menu {
	private static final int VOLUME = 0;
	private static final int FULL_SCREEN = 1;

	private final Settings settings;

	public SettingsMenu(Settings settings) {
		super("Settings");
		this.settings = settings;
		add("Sound", () -> {
			settings.setVolume((settings.getVolume() + 1) % (Settings.MAX_VOLUME + 1));
			return MenuResult.none();
		});
		add("Full screen", () -> {
			settings.setFullScreen(!settings.isFullScreen());
			return MenuResult.none();
		});
		add("Back", MenuResult::back);
	}

	@Override
	public List<String> getDisplayNames() {
		String volume = settings.getVolume() == 0 ? "Off" : settings.getVolume() * 100 / Settings.MAX_VOLUME + "%";
		return Arrays.asList("Sound\t< " + volume + " >", "Full screen\t< " + (settings.isFullScreen() ? "On" : "Off") + " >",
				"Back");
	}

	@Override
	public boolean adjust(int direction) {
		if (getSelectedIndex() == VOLUME)
			settings.setVolume(settings.getVolume() + direction);
		else if (getSelectedIndex() == FULL_SCREEN)
			settings.setFullScreen(!settings.isFullScreen());
		else
			return false;
		return true;
	}
}
