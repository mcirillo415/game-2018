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
		shootTowards(world, world.getHero().angleTo(target));
		return true;
	}

	/** Shoots once. Override to shoot in other directions as well. */
	void shootTowards(World world, double angle) {
		shootFan(world, angle, getCount());
	}

	final void shootFan(World world, double angle, int count) {
		Hero hero = world.getHero();
		for (int i = 0; i < count; i++)
			world.launch(create(hero, angle + (i - (count - 1) / 2.0) * getSpread(), getDamage() * getPower(hero)));
	}

	Projectile create(Hero hero, double angle, double damage) {
		return new Projectile(kind, hero, angle, damage, getMaxHits(), getBlastRadius());
	}

	/** The angle between those shot at once. */
	double getSpread() {
		return SPREAD;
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
