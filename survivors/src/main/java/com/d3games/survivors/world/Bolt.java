package com.d3games.survivors.world;

/** A shot from the hero's weapon. It flies straight and is used up by the first enemy it hits. */
public class Bolt extends Body {
	static final double SPEED = 420;
	static final int DAMAGE = 10;
	private static final double LIFE_SECONDS = 1.2;

	private final double velocityX;
	private final double velocityY;
	private double secondsLeft = LIFE_SECONDS;

	Bolt(Body from, Body target) {
		super(from.getX(), from.getY(), 5);
		double distance = from.distanceTo(target);
		velocityX = distance == 0 ? SPEED : (target.getX() - from.getX()) / distance * SPEED;
		velocityY = distance == 0 ? 0 : (target.getY() - from.getY()) / distance * SPEED;
	}

	void fly(double seconds) {
		moveBy(velocityX * seconds, velocityY * seconds);
		secondsLeft -= seconds;
	}

	void useUp() {
		secondsLeft = 0;
	}

	boolean isSpent() {
		return secondsLeft <= 0;
	}
}
