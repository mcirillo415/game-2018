package com.d3games.survivors.world;

/** Throws {@link Boomerang}s, which cut everything in their way twice. */
class Boomerangs extends ProjectileWeapon {

	Boomerangs() {
		super(ProjectileKind.BOOMERANG);
	}

	@Override
	void shootTowards(World world, double angle) {
		super.shootTowards(world, angle);
		if (isLegendary())
			for (int quarter = 1; quarter <= 3; quarter++)
				shootFan(world, angle + quarter * Math.PI / 2, 1);
	}

	@Override
	Projectile create(Hero hero, double angle, double damage) {
		return new Boomerang(hero, angle, damage);
	}

	@Override
	double getSpread() {
		return Math.toRadians(28);
	}

	@Override
	double getDamage() {
		return getLevel() >= 3 ? 24 : 16;
	}

	@Override
	int getCount() {
		return getLevel() >= 5 ? 3 : getLevel() >= 2 ? 2 : 1;
	}

	@Override
	double getSecondsPerAttack() {
		return getLevel() >= 4 ? 1 : 1.35;
	}
}
