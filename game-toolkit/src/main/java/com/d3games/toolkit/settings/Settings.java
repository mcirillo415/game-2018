package com.d3games.toolkit.settings;

import com.d3games.toolkit.save.SaveFile;
import com.d3games.toolkit.sound.SoundPlayer;

/** What the player can set in any game. Each change takes effect and is saved at once. */
public class Settings {
	public static final int MAX_VOLUME = 10;
	private static final String VOLUME = "settings.volume";
	private static final String FULL_SCREEN = "settings.fullScreen";

	private final SaveFile file;
	private int volume;
	private boolean fullScreen;
	private Runnable fullScreenListener = () -> { };

	public Settings(SaveFile file) {
		this.file = file;
		volume = clampVolume(file.getInt(VOLUME, MAX_VOLUME));
		fullScreen = file.getBoolean(FULL_SCREEN, false);
		applyVolume();
	}

	private static int clampVolume(int volume) {
		return Math.max(0, Math.min(MAX_VOLUME, volume));
	}

	private void applyVolume() {
		SoundPlayer.setVolume(volume / (double) MAX_VOLUME);
	}

	/** From 0, silent, to {@link #MAX_VOLUME}. */
	public int getVolume() {
		return volume;
	}

	/** Sets the volume, or the nearest one there is. */
	public void setVolume(int volume) {
		this.volume = clampVolume(volume);
		applyVolume();
		file.set(VOLUME, this.volume);
		file.save();
	}

	public boolean isFullScreen() {
		return fullScreen;
	}

	public void setFullScreen(boolean fullScreen) {
		this.fullScreen = fullScreen;
		file.set(FULL_SCREEN, fullScreen);
		file.save();
		fullScreenListener.run();
	}

	/** Called whenever full screen is turned on or off; the window uses this. */
	public void setFullScreenListener(Runnable listener) {
		fullScreenListener = listener;
	}
}
