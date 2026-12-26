package com.d3games.toolkit.sound;

import static org.junit.Assert.assertArrayEquals;

import java.util.Collections;

import org.junit.Test;

public class SoundPlayerTest {

	@Test
	public void playsAnySoundNotJustAnEnum() {
		SoundPlayer.play(() -> Collections.singletonList(new Note(440, 5)));
	}

	@Test
	public void volumeScalesEachSample() {
		byte[] pcm = { (byte) 0xE8, 0x03, 0x18, (byte) 0xFC }; // 1000 and -1000
		assertArrayEquals(new byte[] { (byte) 0xF4, 0x01, 0x0C, (byte) 0xFE }, SoundPlayer.scale(pcm, 0.5));
	}
}
