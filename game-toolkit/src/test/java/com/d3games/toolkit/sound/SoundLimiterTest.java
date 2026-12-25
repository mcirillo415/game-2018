package com.d3games.toolkit.sound;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;

import org.junit.Test;

public class SoundLimiterTest {
	private final Sound hit = () -> Collections.singletonList(new Note(150, 70));
	private final Sound pickup = () -> Collections.singletonList(new Note(880, 70));
	private final SoundLimiter limiter = new SoundLimiter(2);

	@Test
	public void onlySoManySoundsPlayAtOnce() {
		assertTrue(limiter.tryStart(hit, 0));
		assertTrue(limiter.tryStart(hit, 0));
		assertFalse(limiter.tryStart(pickup, 0));
		limiter.finished();
		assertTrue(limiter.tryStart(pickup, 0));
	}

	@Test
	public void repeatsOfOneSoundCanBeSpacedOut() {
		limiter.setMinRepeatMillis(50);
		assertTrue(limiter.tryStart(hit, 1000));
		assertFalse(limiter.tryStart(hit, 1049));
		assertTrue(limiter.tryStart(pickup, 1049));
		limiter.finished();
		assertTrue(limiter.tryStart(hit, 1050));
	}
}
