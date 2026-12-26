package com.d3games.survivors.world;

/** One of the {@link Mines} lying on the ground. */
public class Mine extends Body {
	static final double RADIUS = 9;
	static final double LIFE_SECONDS = 9;

	private double secondsLeft = LIFE_SECONDS;

	Mine(double x, double y) {
		super(x, y, RADIUS);
	}

	/** False once it has lain there too long. */
	boolean update(double seconds) {
		secondsLeft -= seconds;
		return secondsLeft > 0;
	}
}
