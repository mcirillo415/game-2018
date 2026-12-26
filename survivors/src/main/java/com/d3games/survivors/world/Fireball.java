package com.d3games.survivors.world;

/** Never pierces: it explodes on the first enemy, hurting everything around. */
class Fireball extends ProjectileWeapon {
	private static final int SPARKS = 4;
	private static final double SPARK_SHARE_OF_DAMAGE = 0.4;

	Fireball() {
		super(ProjectileKind.FIREBALL);
	}

	@Override
	Projectile create(Hero hero, double angle, double damage) {
		Projectile fireball = super.create(hero, angle, damage);
		if (isLegendary())
			fireball.setHitEffect((world, enemy) -> {
				for (int i = 0; i < SPARKS; i++)
					world.launch(new Projectile(ProjectileKind.BOLT, fireball, angle + (i + 0.5) * 2 * Math.PI / SPARKS,
							damage * SPARK_SHARE_OF_DAMAGE, 1, 0));
			});
		return fireball;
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
