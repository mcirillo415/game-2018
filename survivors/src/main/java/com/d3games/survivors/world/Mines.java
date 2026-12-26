package com.d3games.survivors.world;

import java.util.ArrayList;
import java.util.List;

/** Laid where the hero walks. The first enemy to step on one sets it off. */
class Mines extends Weapon {
	private static final double FREEZE_SECONDS = 1;
	private static final double GAP = 36;

	private final List<Mine> mines = new ArrayList<>();

	@Override
	void update(World world, double seconds) {
		super.update(world, seconds);
		mines.removeIf(mine -> !mine.update(seconds) || goesOff(world, mine));
	}

	private boolean goesOff(World world, Mine mine) {
		boolean[] steppedOn = { false };
		world.forEachEnemyWithin(mine.getX(), mine.getY(), mine.getRadius(), enemy -> steppedOn[0] = true);
		if (!steppedOn[0])
			return false;
		world.explode(mine.getX(), mine.getY(), getBlastRadius(), getDamage() * getPower(world.getHero()));
		if (isLegendary())
			world.forEachEnemyWithin(mine.getX(), mine.getY(), getBlastRadius(), enemy -> enemy.freeze(FREEZE_SECONDS));
		return true;
	}

	@Override
	boolean attack(World world) {
		Hero hero = world.getHero();
		if (getLevel() >= 5) {
			mines.add(new Mine(hero.getX() - GAP, hero.getY()));
			mines.add(new Mine(hero.getX() + GAP, hero.getY()));
		} else {
			mines.add(new Mine(hero.getX(), hero.getY()));
		}
		return true;
	}

	List<Mine> getMines() {
		return mines;
	}

	private double getDamage() {
		return getLevel() >= 3 ? 39 : 26;
	}

	private double getBlastRadius() {
		return getLevel() >= 2 ? 90 : 70;
	}

	@Override
	double getSecondsPerAttack() {
		return getLevel() >= 4 ? 1.2 : 1.7;
	}
}
