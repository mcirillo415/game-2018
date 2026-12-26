package com.d3games.survivors.world;

/** A slow, heavy throw that goes through everything in its way. */
class Spear extends ProjectileWeapon {

	Spear() {
		super(ProjectileKind.SPEAR);
	}

	@Override
	double getDamage() {
		return getLevel() >= 2 ? 32 : 22;
	}

	@Override
	int getCount() {
		return getLevel() >= 5 ? 3 : getLevel() >= 3 ? 2 : 1;
	}

	@Override
	int getMaxHits() {
		return Projectile.UNLIMITED;
	}

	@Override
	double getSecondsPerAttack() {
		return getLevel() >= 4 ? 0.95 : 1.3;
	}
}
