package com.d3games.toolkit.ui;

import java.awt.DisplayMode;
import java.awt.EventQueue;
import java.awt.GraphicsEnvironment;
import java.util.concurrent.Semaphore;

/**
 * Runs a task on Swing's event thread once per refresh of the screen. A Swing Timer is too coarse
 * for this on Windows, where it can only wait in steps of about 15.6 ms and so keeps missing frames.
 */
class FrameLoop {
	private static final int DEFAULT_FRAMES_PER_SECOND = 60;
	private static final int MAX_FRAMES_PER_SECOND = 144;
	private static final long NANOS_PER_SECOND = 1_000_000_000L;
	private static final long NANOS_PER_MILLI = 1_000_000L;

	private final Runnable frame;
	private Thread thread;

	FrameLoop(Runnable frame) {
		this.frame = frame;
	}

	synchronized void start() {
		if (thread != null)
			return;
		thread = new Thread(this::run, "frames");
		thread.setDaemon(true);
		thread.start();
	}

	synchronized void stop() {
		if (thread != null)
			thread.interrupt();
		thread = null;
	}

	private void run() {
		long frameNanos = NANOS_PER_SECOND / framesPerSecond();
		Semaphore finished = new Semaphore(0);
		long next = System.nanoTime();
		try {
			while (!Thread.currentThread().isInterrupted()) {
				EventQueue.invokeLater(() -> {
					try {
						frame.run();
					} finally {
						finished.release();
					}
				});
				finished.acquire(); // so that slow frames can't pile up and hold back key presses
				next += frameNanos;
				if (next < System.nanoTime() - frameNanos)
					next = System.nanoTime(); // too far behind to catch up
				sleepUntil(next);
			}
		} catch (InterruptedException e) {
			// Stopped.
		}
	}

	/** Sleeps a millisecond at a time, which is more exact on Windows than one longer sleep. */
	private static void sleepUntil(long nanoTime) throws InterruptedException {
		while (nanoTime - System.nanoTime() > NANOS_PER_MILLI / 2)
			Thread.sleep(1);
	}

	private static int framesPerSecond() {
		if (GraphicsEnvironment.isHeadless())
			return DEFAULT_FRAMES_PER_SECOND;
		int refreshRate = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDisplayMode()
				.getRefreshRate();
		return refreshRate == DisplayMode.REFRESH_RATE_UNKNOWN ? DEFAULT_FRAMES_PER_SECOND
				: Math.min(refreshRate, MAX_FRAMES_PER_SECOND);
	}
}
