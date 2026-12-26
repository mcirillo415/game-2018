package com.d3games.survivors.world;

/** Flies out, turns, and comes back to the hero wherever they are by then, cutting both ways. */
class Boomerang extends Projectile {
	private static final double TURN_SECONDS = 0.75;

	private double secondsFlown;
	private boolean returning;
	private boolean caught;

	Boomerang(Body from, double angle, double damage) {
		super(ProjectileKind.BOOMERANG, from, angle, damage, UNLIMITED, 0);
	}

	/** Slows down until it turns, then speeds up again. */
	@Override
	void move(World world, double seconds) {
		secondsFlown += seconds;
		double speed = getKind().getSpeed() * Math.min(1, Math.abs(1 - secondsFlown / TURN_SECONDS));
		if (!returning && secondsFlown >= TURN_SECONDS) {
			returning = true;
			forgetHits();
		}
		if (!returning) {
			fly(getAngle(), speed * seconds);
			return;
		}
		Hero hero = world.getHero();
		fly(angleTo(hero), Math.min(speed * seconds, distanceTo(hero)));
		caught = touches(hero);
	}

	@Override
	boolean isSpent() {
		return caught || super.isSpent();
	}
}
