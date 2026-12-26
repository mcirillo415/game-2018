package com.d3games.survivors.world;

/** Never pierces: it explodes on the first enemy, hurting everything around. */
class Fireball extends ProjectileWeapon {

	Fireball() {
		super(ProjectileKind.FIREBALL);
	}

	@Override
	double getDamage() {
		return getLevel() >= 3 ? 33 : 22;
	}

	@Override
	int getCount() {
		return getLevel() >= 5 ? 2 : 1;
	}

	@Override
	double getBlastRadius() {
		return getLevel() >= 2 ? 86 : 64;
	}

	@Override
	double getSecondsPerAttack() {
		return getLevel() >= 4 ? 1.1 : 1.6;
	}
}
