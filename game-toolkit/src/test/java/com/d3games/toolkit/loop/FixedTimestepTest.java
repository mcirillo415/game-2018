package com.d3games.toolkit.loop;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class FixedTimestepTest {
	private static final long START = 1_700_000_000_000L;
	private final FixedTimestep timestep = new FixedTimestep(60, 5);

	@Test
	public void unevenFramesStillGiveTheRightNumberOfSteps() {
		int steps = timestep.advance(START);
		int[] frames = { 16, 31, 3, 50 };
		long now = START;
		for (int i = 0; i < 40; i++)
			steps += timestep.advance(now += frames[i % frames.length]);
		assertEquals(1000, now - START);
		assertEquals(60, steps);
	}

	@Test
	public void aLongFreezeIsDroppedRatherThanCaughtUpOn() {
		timestep.advance(START);
		assertEquals(5, timestep.advance(START + 10_000));
		assertEquals(0, timestep.advance(START + 10_000));
	}

	@Test
	public void theClockGoingBackwardsIsIgnored() {
		timestep.advance(START);
		assertEquals(0, timestep.advance(START - 5000));
		assertEquals(3, timestep.advance(START - 4950));
	}

	@Test
	public void timeSpentPausedIsForgottenOnReset() {
		timestep.advance(START);
		timestep.reset();
		assertEquals(0, timestep.advance(START + 50));
		assertEquals(3, timestep.advance(START + 100));
	}

	@Test
	public void progressIsHowFarIntoTheNextStep() {
		FixedTimestep slow = new FixedTimestep(10, 5);
		slow.advance(START);
		assertEquals(1, slow.advance(START + 125));
		assertEquals(0.25, slow.getStepProgress(), 1e-9);
	}
}
