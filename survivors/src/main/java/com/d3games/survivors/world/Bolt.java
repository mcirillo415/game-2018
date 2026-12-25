package com.d3games.survivors.world;

import java.util.ArrayList;
import java.util.List;

/** A shot from the hero's weapon. It flies straight until it has hit all the enemies it can. */
public class Bolt extends Body {
	static final double SPEED = 420;
	private static final double LIFE_SECONDS = 1.2;

	private final double velocityX;
	private final double velocityY;
	private final int damage;
	private final List<Enemy> alreadyHit = new ArrayList<>();
	private int hitsLeft;
	private double secondsLeft = LIFE_SECONDS;

	Bolt(Body from, double angle, int damage, int pierce) {
		super(from.getX(), from.getY(), 5);
		velocityX = Math.cos(angle) * SPEED;
		velocityY = Math.sin(angle) * SPEED;
		this.damage = damage;
		hitsLeft = 1 + pierce;
	}

	void fly(double seconds) {
		moveBy(velocityX * seconds, velocityY * seconds);
		secondsLeft -= seconds;
	}

	/** Damages the enemy if this is touching it and hasn't hit it before. */
	boolean tryHit(Enemy enemy) {
		if (isSpent() || !enemy.isAlive() || !touches(enemy) || alreadyHit.contains(enemy))
			return false;
		alreadyHit.add(enemy);
		hitsLeft--;
		enemy.hit(damage);
		return true;
	}

	boolean isSpent() {
		return secondsLeft <= 0 || hitsLeft <= 0;
	}
}
