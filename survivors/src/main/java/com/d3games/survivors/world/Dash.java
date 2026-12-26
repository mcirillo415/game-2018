package com.d3games.survivors.world;

/** An enemy's rush at the hero: it stands still for a moment, then goes straight for where they were. */
class Dash {
	private final double windUpSeconds;
	private final double dashSeconds;
	private final double speed;

	private boolean windingUp;
	private boolean dashing;
	private double secondsLeft;
	private double directionX;
	private double directionY;

	Dash(double windUpSeconds, double dashSeconds, double speed) {
		this.windUpSeconds = windUpSeconds;
		this.dashSeconds = dashSeconds;
		this.speed = speed;
	}

	void start() {
		windingUp = true;
		secondsLeft = windUpSeconds;
	}

	/** Carries on with the dash. False if there is none going on, so the enemy can do something else. */
	boolean update(Enemy enemy, Body hero, double seconds) {
		if (!windingUp && !dashing)
			return false;
		secondsLeft -= seconds;
		if (dashing)
			enemy.moveBy(directionX * speed * seconds, directionY * speed * seconds);
		if (secondsLeft <= 0) {
			dashing = windingUp;
			windingUp = false;
			secondsLeft = dashSeconds;
			directionX = Math.cos(enemy.angleTo(hero));
			directionY = Math.sin(enemy.angleTo(hero));
		}
		return true;
	}

	boolean isWindingUp() {
		return windingUp;
	}
}
