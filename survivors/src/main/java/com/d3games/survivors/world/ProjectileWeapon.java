package com.d3games.survivors.world;

/** A weapon that shoots at the nearest enemy in range, with one projectile or a fan of them. */
abstract class ProjectileWeapon extends Weapon {
	static final double RANGE = 320;
	private static final double SPREAD = Math.toRadians(10);

	private final ProjectileKind kind;

	ProjectileWeapon(ProjectileKind kind) {
		this.kind = kind;
	}

	@Override
	boolean attack(World world) {
		Enemy target = world.nearestEnemy(RANGE);
		if (target == null)
			return false;
		Hero hero = world.getHero();
		double angle = hero.angleTo(target);
		for (int i = 0; i < getCount(); i++)
			world.launch(new Projectile(kind, hero, angle + (i - (getCount() - 1) / 2.0) * SPREAD,
					getDamage() * hero.getAttackPower(), getMaxHits(), getBlastRadius()));
		return true;
	}

	abstract double getDamage();

	/** How many are shot at once. */
	abstract int getCount();

	int getMaxHits() {
		return 1;
	}

	double getBlastRadius() {
		return 0;
	}
}
