package com.d3games.toolkit.sound;

import java.io.ByteArrayOutputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;

/** Synthesizes and plays simple square-wave sounds, so a game needs no audio files. */
public class SoundPlayer {
	private static final float SAMPLE_RATE = 44100f;
	private static final double AMPLITUDE = Short.MAX_VALUE * 0.3;
	private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);

	private static final Map<Sound, byte[]> CACHE = new ConcurrentHashMap<Sound, byte[]>();

	private static final int MAX_PLAYING = 16;
	private static final SoundLimiter LIMITER = new SoundLimiter(MAX_PLAYING);

	/** Opening an audio line can take tens of milliseconds, too long to hold up a frame. */
	private static final ExecutorService STARTER = Executors.newSingleThreadExecutor(task -> {
		Thread thread = new Thread(task, "sound-starter");
		thread.setDaemon(true);
		return thread;
	});

	private static volatile boolean muted;

	private SoundPlayer() {
	}

	/** Turns sound off, for tools that play the game without anyone listening. */
	public static void setMuted(boolean muted) {
		SoundPlayer.muted = muted;
	}

	/**
	 * Skips a sound that was last started less than this long ago, for games where the same thing
	 * can happen many times at once. 0, the default, never skips.
	 */
	public static void setMinRepeatMillis(int minRepeatMillis) {
		LIMITER.setMinRepeatMillis(minRepeatMillis);
	}

	/** Starts a sound and returns at once. Does nothing if too many are already playing. */
	public static void play(Sound sound) {
		if (!muted && LIMITER.tryStart(sound, System.currentTimeMillis()))
			STARTER.execute(() -> start(sound));
	}

	private static void start(Sound sound) {
		AtomicBoolean finished = new AtomicBoolean();
		Runnable finish = () -> {
			if (finished.compareAndSet(false, true))
				LIMITER.finished();
		};
		Clip clip = null;
		boolean started = false;
		try {
			byte[] pcm = CACHE.computeIfAbsent(sound, SoundPlayer::synthesize);
			clip = AudioSystem.getClip();
			closeWhenDone(clip, finish);
			clip.open(FORMAT, pcm, 0, pcm.length);
			clip.start();
			started = true;
		} catch (LineUnavailableException | IllegalArgumentException ex) {
			// No audio device available (or unsupported format on this system); sound is
			// non-essential to gameplay, so fail silently rather than interrupting the game.
		} finally {
			if (!started) {
				if (clip != null)
					clip.close();
				finish.run();
			}
		}
	}

	/** An open clip holds on to its audio line and thread until it is closed. */
	private static void closeWhenDone(Clip clip, Runnable finish) {
		clip.addLineListener(event -> {
			if (event.getType() == LineEvent.Type.STOP) {
				clip.close();
				finish.run();
			}
		});
	}

	private static byte[] synthesize(Sound sound) {
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		for (Note note : sound.getNotes()) {
			int sampleCount = (int) (SAMPLE_RATE * note.getDurationMs() / 1000.0);
			for (int i = 0; i < sampleCount; i++) {
				double time = i / SAMPLE_RATE;
				double wave = Math.signum(Math.sin(2 * Math.PI * note.getFrequencyHz() * time));
				double envelope = 1.0 - (double) i / sampleCount;
				short sample = (short) (wave * AMPLITUDE * envelope);
				buffer.write(sample & 0xFF);
				buffer.write((sample >> 8) & 0xFF);
			}
		}
		return buffer.toByteArray();
	}
}
