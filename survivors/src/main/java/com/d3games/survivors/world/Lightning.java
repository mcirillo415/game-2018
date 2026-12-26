package com.d3games.survivors.world;

import java.util.ArrayList;
import java.util.List;

/** Strikes any enemy in range, not just the nearest, and jumps on to others close to it. */
class Lightning extends Weapon {
	static final double RANGE = 320;
	static final double JUMP_RANGE = 120;
	private static final double BLAST_RADIUS = 60;

	@Override
	boolean attack(World world) {
		Hero hero = world.getHero();
		List<Enemy> inRange = new ArrayList<>();
		world.forEachEnemyWithin(hero.getX(), hero.getY(), RANGE, inRange::add);
		if (inRange.isEmpty())
			return false;
		for (int i = 0; i < (getLevel() >= 5 ? 2 : 1); i++)
			strike(world, inRange.get(world.getRandom().nextInt(inRange.size())));
		world.report(WorldEvent.LIGHTNING_STRUCK);
		return true;
	}

	private void strike(World world, Enemy first) {
		List<Enemy> struck = new ArrayList<>();
		Body from = world.getHero();
		for (Enemy enemy = first; enemy != null && struck.size() <= getJumps(); enemy = nearestTo(world, from, struck)) {
			world.show(Effect.lightning(from, enemy));
			struck.add(enemy);
			from = enemy;
		}
		double damage = getDamage() * getPower(world.getHero());
		for (Enemy enemy : struck) {
			if (!enemy.isAlive())
				continue; // one of the explosions got it first
			world.strike(enemy, damage);
			if (isLegendary() && !enemy.isAlive())
				world.explode(enemy.getX(), enemy.getY(), BLAST_RADIUS, damage);
		}
	}

	/** The closest enemy to jump to that hasn't been struck yet, or null. */
	private static Enemy nearestTo(World world, Body from, List<Enemy> struck) {
		Enemy[] nearest = { null };
		world.forEachEnemyWithin(from.getX(), from.getY(), JUMP_RANGE, enemy -> {
			if (!struck.contains(enemy) && (nearest[0] == null || enemy.distanceTo(from) < nearest[0].distanceTo(from)))
				nearest[0] = enemy;
		});
		return nearest[0];
	}

	private int getJumps() {
		return getLevel() >= 2 ? 4 : 2;
	}

	private double getDamage() {
		return getLevel() >= 3 ? 24 : 16;
	}

	@Override
	double getSecondsPerAttack() {
		return getLevel() >= 4 ? 0.86 : 1.2;
	}
}
