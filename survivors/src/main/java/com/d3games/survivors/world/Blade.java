package com.d3games.survivors.world;

/** One of the {@link Blades} circling the hero. */
public class Blade extends Body {
	static final double RADIUS = 9;

	Blade(double x, double y) {
		super(x, y, RADIUS);
	}
}
