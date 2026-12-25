package com.d3games.toolkit.loop;

/**
 * Turns uneven frame times into even game steps, so movement and collisions behave the same however
 * often the screen is redrawn. Each frame, run the game's update as many times as
 * {@link #advance(long)} says:
 *
 * <pre>
 * for (int i = timestep.advance(now); i &gt; 0; i--)
 * 	world.update(timestep.getStepSeconds());
 * </pre>
 */
public class FixedTimestep {
	private static final long MILLIS_PER_SECOND = 1000;

	private final int stepsPerSecond;
	private final int maxStepsPerFrame;
	private boolean started;
	private long lastMillis;
	/** Time not yet stepped through, in milliseconds times stepsPerSecond, which keeps it exact. */
	private long pending;

	/**
	 * @param maxStepsPerFrame the most to catch up on after a slow frame. Time beyond that is
	 *            dropped, so the game slows down instead of falling ever further behind.
	 */
	public FixedTimestep(int stepsPerSecond, int maxStepsPerFrame) {
		if (stepsPerSecond <= 0 || maxStepsPerFrame <= 0)
			throw new IllegalArgumentException("Steps per second and per frame must be positive");
		this.stepsPerSecond = stepsPerSecond;
		this.maxStepsPerFrame = maxStepsPerFrame;
	}

	/** How many steps to run now. The first call only starts the clock. */
	public int advance(long nowMillis) {
		long elapsed = started ? Math.max(0, nowMillis - lastMillis) : 0;
		started = true;
		lastMillis = nowMillis;
		pending += elapsed * stepsPerSecond;
		long steps = pending / MILLIS_PER_SECOND;
		pending %= MILLIS_PER_SECOND;
		return (int) Math.min(steps, maxStepsPerFrame);
	}

	/** Forgets the time since the last call, for coming back from a pause. */
	public void reset() {
		started = false;
		pending = 0;
	}

	public double getStepSeconds() {
		return 1.0 / stepsPerSecond;
	}

	/** How far the clock is into the next step, 0 to 1, for drawing things between two positions. */
	public double getStepProgress() {
		return pending / (double) MILLIS_PER_SECOND;
	}
}
