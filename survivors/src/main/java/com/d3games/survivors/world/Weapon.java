package com.d3games.survivors.world;

import java.util.List;

/** What the hero shoots with, and how good it has become. */
class Weapon {
	static final double RANGE = 320;
	private static final double SPREAD = Math.toRadians(9);

	private int damage = 10;
	private double secondsPerShot = 0.35;
	private int boltsPerShot = 1;
	/** How many enemies each bolt goes through before one stops it. */
	private int pierce;
	private double secondsToNextShot;

	/** Counts down to the next shot; true once it is ready. */
	boolean reload(double seconds) {
		secondsToNextShot = Math.max(0, secondsToNextShot - seconds);
		return secondsToNextShot == 0;
	}

	/** Fires a fan of bolts centered on the target. */
	void fire(Hero hero, Enemy target, List<Bolt> bolts) {
		double angle = Math.atan2(target.getY() - hero.getY(), target.getX() - hero.getX());
		for (int i = 0; i < boltsPerShot; i++)
			bolts.add(new Bolt(hero, angle + (i - (boltsPerShot - 1) / 2.0) * SPREAD, damage, pierce));
		secondsToNextShot = secondsPerShot;
	}

	void addDamage(int extra) {
		damage += extra;
	}

	void speedUp(double factor) {
		secondsPerShot /= factor;
	}

	void addBolt() {
		boltsPerShot++;
	}

	void addPierce() {
		pierce++;
	}
}
