package com.d3games.toolkit.sound;

import java.util.Collections;

import org.junit.Test;

public class SoundPlayerTest {

	@Test
	public void playsAnySoundNotJustAnEnum() {
		SoundPlayer.play(() -> Collections.singletonList(new Note(440, 5)));
	}
}
