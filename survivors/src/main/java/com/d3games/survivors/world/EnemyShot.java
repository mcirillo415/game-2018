package com.d3games.survivors.world;

/** Something spat at the hero. It flies straight at where they were, passing over the horde. */
public class EnemyShot extends Body {
	/** A little faster than the hero, so it is dodged by stepping aside, not by running away. */
	static final double SPEED = 165;
	static final int DAMAGE = 10;
	private static final double RADIUS = 6;
	private static final double LIFE_SECONDS = 2.6;

	private final double angle;
	private double secondsLeft = LIFE_SECONDS;

	EnemyShot(Body from, Body target) {
		super(from.getX(), from.getY(), RADIUS);
		angle = from.angleTo(target);
	}

	void update(double seconds) {
		rememberPosition();
		moveBy(Math.cos(angle) * SPEED * seconds, Math.sin(angle) * SPEED * seconds);
		secondsLeft -= seconds;
	}

	boolean isSpent() {
		return secondsLeft <= 0;
	}
}
