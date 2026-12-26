package com.d3games.survivors.world;

/** Lets tests in other packages bring about things that would take minutes of play. */
public final class WorldTestAccess {

	private WorldTestAccess() {
	}

	public static void win(World world) {
		world.bringBoss(Boss.COUNT);
		world.strike(world.getBoss(), Double.MAX_VALUE);
	}

	/** A boss, and one of each pickup, all out of the hero's reach. */
	public static void addBossAndPickups(World world) {
		world.bringBoss(1);
		for (Pickup.Kind kind : Pickup.Kind.values())
			world.add(new Pickup(kind, 100 + 40 * kind.ordinal(), 0));
		world.add(new Pickup(Pickup.Kind.CHEST, -2000, 300));
	}
}
