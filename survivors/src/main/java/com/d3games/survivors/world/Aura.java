package com.d3games.survivors.world;

/** Wears down everything near the hero, a little at a time. */
class Aura extends Weapon {

	@Override
	boolean attack(World world) {
		Hero hero = world.getHero();
		world.forEachEnemyWithin(hero.getX(), hero.getY(), getRadius(),
				enemy -> world.strike(enemy, getDamage() * hero.getAttackPower()));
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
