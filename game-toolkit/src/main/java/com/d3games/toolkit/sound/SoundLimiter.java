package com.d3games.toolkit.sound;

import java.util.HashMap;
import java.util.Map;

/** Decides whether there is room for another sound, so a busy game doesn't drown in them. */
class SoundLimiter {
	private final int maxPlaying;
	private final Map<Sound, Long> lastStarted = new HashMap<>();
	private int playing;
	private int minRepeatMillis;

	SoundLimiter(int maxPlaying) {
		this.maxPlaying = maxPlaying;
	}

	synchronized void setMinRepeatMillis(int minRepeatMillis) {
		this.minRepeatMillis = minRepeatMillis;
	}

	/** True if the sound may play, in which case {@link #finished()} must follow when it ends. */
	synchronized boolean tryStart(Sound sound, long nowMillis) {
		if (playing >= maxPlaying)
			return false;
		if (minRepeatMillis > 0) {
			Long last = lastStarted.get(sound);
			if (last != null && nowMillis - last < minRepeatMillis)
				return false;
			lastStarted.put(sound, nowMillis);
		}
		playing++;
		return true;
	}

	synchronized void finished() {
		playing--;
	}
}
