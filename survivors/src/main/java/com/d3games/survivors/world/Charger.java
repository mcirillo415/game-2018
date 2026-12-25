package com.d3games.survivors.world;

/**
 * Walks up to the hero, stands still for a moment, then dashes at where they were when it set off.
 * Stepping aside makes it miss.
 */
class Charger extends Enemy {
	static final double CHARGE_DISTANCE = 190;
	static final double WIND_UP_SECONDS = 0.6;
	static final double DASH_SECONDS = 0.7;
	static final double DASH_SPEED = 340;
	private static final double REST_SECONDS = 1.5;

	private enum State {
		WALKING, WINDING_UP, DASHING, RESTING
	}

	private State state = State.WALKING;
	private double secondsLeft;
	private double dashX;
	private double dashY;

	Charger(double x, double y, double speed, int health) {
		super(EnemyKind.CHARGER, x, y, speed, health);
	}

	@Override
	void move(Body hero, double seconds) {
		secondsLeft -= seconds;
		switch (state) {
		case WALKING:
			super.move(hero, seconds);
			if (distanceTo(hero) < CHARGE_DISTANCE)
				enter(State.WINDING_UP, WIND_UP_SECONDS);
			break;
		case WINDING_UP:
			if (secondsLeft <= 0) {
				aimAt(hero);
				enter(State.DASHING, DASH_SECONDS);
			}
			break;
		case DASHING:
			moveBy(dashX * DASH_SPEED * seconds, dashY * DASH_SPEED * seconds);
			if (secondsLeft <= 0)
				enter(State.RESTING, REST_SECONDS);
			break;
		case RESTING:
			super.move(hero, seconds);
			if (secondsLeft <= 0)
				enter(State.WALKING, 0);
			break;
		}
	}

	private void aimAt(Body hero) {
		double distance = distanceTo(hero);
		dashX = distance == 0 ? 1 : (hero.getX() - getX()) / distance;
		dashY = distance == 0 ? 0 : (hero.getY() - getY()) / distance;
	}

	private void enter(State next, double seconds) {
		state = next;
		secondsLeft = seconds;
	}

	@Override
	public boolean isWindingUp() {
		return state == State.WINDING_UP;
	}
}
