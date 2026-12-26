package com.d3games.survivors.world;

/** Sweeps through everything on the side of the nearest enemy, once one comes within reach. */
class Sword extends Weapon {
	private static final double HEALTH_PER_CUT = 1 / 40.0;

	@Override
	boolean attack(World world) {
		Hero hero = world.getHero();
		Enemy target = world.nearestEnemy(getReach());
		if (target == null)
			return false;
		double angle = hero.angleTo(target);
		double damage = getDamage() * getPower(hero);
		world.forEachEnemyWithin(hero.getX(), hero.getY(), getReach(), enemy -> {
			double difference = Math.IEEEremainder(hero.angleTo(enemy) - angle, 2 * Math.PI);
			if (Math.abs(difference) > getArc() / 2)
				return;
			world.strike(enemy, damage);
			if (isLegendary())
				hero.recover(HEALTH_PER_CUT);
		});
		world.show(Effect.swing(hero, angle, getArc(), getReach()));
		world.report(WorldEvent.SWORD_SWUNG);
		return true;
	}

	private double getDamage() {
		return getLevel() >= 3 ? 33 : 22;
	}

	private double getReach() {
		return getLevel() >= 2 ? 95 : 75;
	}

	private double getArc() {
		return getLevel() >= 5 ? 2 * Math.PI : Math.toRadians(150);
	}

	@Override
	double getSecondsPerAttack() {
		return getLevel() >= 4 ? 0.6 : 0.85;
	}
}
