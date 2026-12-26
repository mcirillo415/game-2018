package com.d3games.survivors.world;

/** Walks up to the hero, then dashes at them. Stepping aside makes it miss. */
class Charger extends Enemy {
	static final double CHARGE_DISTANCE = 190;
	static final double WIND_UP_SECONDS = 0.6;
	static final double DASH_SPEED = 340;
	private static final double DASH_SECONDS = 0.7;
	private static final double REST_SECONDS = 1.5;

	private final Dash dash = new Dash(WIND_UP_SECONDS, DASH_SECONDS, DASH_SPEED);
	private double restSecondsLeft;

	Charger(double x, double y, double speed, int health) {
		super(EnemyKind.CHARGER, x, y, speed, health);
	}

	@Override
	void move(Body hero, double seconds) {
		if (dash.update(this, hero, seconds))
			return;
		super.move(hero, seconds);
		restSecondsLeft -= seconds;
		if (restSecondsLeft <= 0 && distanceTo(hero) < CHARGE_DISTANCE) {
			dash.start();
			restSecondsLeft = REST_SECONDS;
		}
	}

	@Override
	public boolean isWindingUp() {
		return dash.isWindingUp();
	}
}
