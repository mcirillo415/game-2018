package com.d3games.survivors.world;

/** Sends out a cold pulse that hurts everything around a little, and slows it for a while. */
class Frost extends Weapon {
	private static final double FREEZE_SECONDS = 0.7;

	@Override
	boolean attack(World world) {
		Hero hero = world.getHero();
		if (world.nearestEnemy(getReach()) == null)
			return false;
		double damage = getDamage() * getPower(hero);
		world.forEachEnemyWithin(hero.getX(), hero.getY(), getReach(), enemy -> {
			world.strike(enemy, damage);
			enemy.slow(getLevel() >= 5 ? 0.45 : 0.65, getLevel() >= 5 ? 2 : 1.4);
			if (isLegendary())
				enemy.freeze(FREEZE_SECONDS);
		});
		world.show(Effect.pulse(hero, getReach()));
		world.report(WorldEvent.FROST_PULSED);
		return true;
	}

	private double getDamage() {
		return getLevel() >= 3 ? 15 : 9;
	}

	private double getReach() {
		return getLevel() >= 2 ? 150 : 120;
	}

	@Override
	double getSecondsPerAttack() {
		return getLevel() >= 4 ? 1.8 : 2.6;
	}
}
