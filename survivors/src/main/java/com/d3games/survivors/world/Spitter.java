package com.d3games.survivors.world;

import java.util.function.Consumer;

/**
 * Comes into range, then stands there and spits at the hero, turning red before each shot. It only
 * walks again once the hero has gone well out of range.
 */
class Spitter extends Enemy {
	/** Within half the height of the view, so the hero is never shot at from out of sight. */
	static final double SETTLE_DISTANCE = 250;
	static final double LEAVE_DISTANCE = 290;
	static final double AIM_SECONDS = 0.7;
	static final double REST_SECONDS = 2.8;
	private static final double FIRST_REST_SECONDS = 1;

	private final Consumer<Spitter> shoot;
	private boolean settled;
	private double secondsToShot;

	Spitter(double speed, int health, Consumer<Spitter> shoot) {
		super(EnemyKind.SPITTER, 0, 0, speed, health);
		this.shoot = shoot;
	}

	@Override
	void move(Body hero, double seconds) {
		double distance = distanceTo(hero);
		if (!settled && distance <= SETTLE_DISTANCE) {
			settled = true;
			secondsToShot = FIRST_REST_SECONDS + AIM_SECONDS;
		} else if (distance > LEAVE_DISTANCE) {
			settled = false;
		}
		if (!settled) {
			super.move(hero, seconds);
			return;
		}
		secondsToShot -= seconds;
		if (secondsToShot <= 0) {
			shoot.accept(this);
			secondsToShot = REST_SECONDS + AIM_SECONDS;
		}
	}

	@Override
	public boolean isWindingUp() {
		return settled && secondsToShot <= AIM_SECONDS;
	}
}
