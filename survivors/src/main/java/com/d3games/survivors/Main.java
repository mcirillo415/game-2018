package com.d3games.survivors;

import java.util.Arrays;

import javax.swing.SwingUtilities;

import com.d3games.survivors.progress.Profile;
import com.d3games.survivors.ui.SurvivorsCanvas;
import com.d3games.toolkit.save.SaveFile;
import com.d3games.toolkit.settings.Settings;
import com.d3games.toolkit.sound.SoundPlayer;
import com.d3games.toolkit.ui.GameWindow;

public class Main {
	private static final int MIN_SOUND_REPEAT_MILLIS = 60;

	/**
	 * With --stress, starts with a full horde and a hero who can't die, and shows the frame rate.
	 * Nothing from such a run is saved.
	 */
	public static void main(String[] args) {
		boolean stress = Arrays.asList(args).contains("--stress");
		SoundPlayer.setMinRepeatMillis(MIN_SOUND_REPEAT_MILLIS);
		SwingUtilities.invokeLater(() -> {
			SaveFile file = stress ? SaveFile.inMemory() : SaveFile.of("survivors");
			Settings settings = new Settings(file);
			SurvivorsCanvas canvas = new SurvivorsCanvas(stress, new Profile(file), settings);
			GameWindow.open(SurvivorsCanvas.GAME_TITLE, canvas, settings);
			canvas.start();
		});
	}
}
