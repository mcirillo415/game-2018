package com.d3games.survivors.world;

/** Lets tests in other packages bring about things that would take minutes of play. */
public final class WorldTestAccess {

	private WorldTestAccess() {
	}

	public static void win(World world) {
		world.bringBoss(Boss.COUNT);
		world.strike(world.getBoss(), Double.MAX_VALUE);
	}

	/** One of each kind that does something special, near enough to do it. */
	public static void addSpecialEnemies(World world) {
		EnemyKind[] kinds = { EnemyKind.SPLITTER, EnemyKind.SPLITLING, EnemyKind.EXPLODER, EnemyKind.SPITTER };
		for (int i = 0; i < kinds.length; i++) {
			Enemy enemy = Enemy.create(kinds[i], 60, 10_000, world);
			enemy.placeAt(kinds[i] == EnemyKind.EXPLODER ? -45 : 120, 40 * i - 80);
			world.add(enemy);
		}
	}

	public static void takeEverythingLegendary(World world) {
		for (Upgrade upgrade : Upgrade.values())
			world.take(upgrade, Rarity.LEGENDARY);
	}

	/** A boss, and one of each pickup, all out of the hero's reach. */
	public static void addBossAndPickups(World world) {
		world.bringBoss(1);
		for (Pickup.Kind kind : Pickup.Kind.values())
			world.add(new Pickup(kind, 100 + 40 * kind.ordinal(), 0));
		world.add(new Pickup(Pickup.Kind.CHEST, -2000, 300));
	}
}
