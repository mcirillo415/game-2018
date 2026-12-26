package com.d3games.survivors.world;

/** Quick shots that stop at the first enemy, until they learn to pierce. */
class Bolts extends ProjectileWeapon {

	Bolts() {
		super(ProjectileKind.BOLT);
	}

	@Override
	void shootTowards(World world, double angle) {
		super.shootTowards(world, angle);
		if (isLegendary())
			super.shootTowards(world, angle + Math.PI);
	}

	@Override
	double getDamage() {
		return getLevel() >= 5 ? 16 : 10;
	}

	@Override
	int getCount() {
		return getLevel() >= 4 ? 3 : getLevel() >= 2 ? 2 : 1;
	}

	@Override
	int getMaxHits() {
		return getLevel() >= 5 ? 3 : getLevel() >= 3 ? 2 : 1;
	}

	@Override
	double getSecondsPerAttack() {
		return 0.35;
	}
}
