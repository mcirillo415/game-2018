package com.d3games.survivors.world;

/** Wears down everything near the hero, a little at a time. */
class Aura extends Weapon {
	/** Lasts from one time it hurts to the next. */
	private static final double SLOW_SECONDS = 0.55;

	@Override
	boolean attack(World world) {
		Hero hero = world.getHero();
		world.forEachEnemyWithin(hero.getX(), hero.getY(), getRadius(), enemy -> {
			world.strike(enemy, getDamage() * getPower(hero));
			if (isLegendary())
				enemy.slow(0.67, SLOW_SECONDS);
		});
		return true;
	}

	double getRadius() {
		return getLevel() >= 4 ? 105 : getLevel() >= 2 ? 84 : 66;
	}

	private double getDamage() {
		return getLevel() >= 5 ? 15 : getLevel() >= 3 ? 10 : 6;
	}

	@Override
	double getSecondsPerAttack() {
		return 0.5;
	}
}
