package com.d3games.survivors.world;

/** Something the hero fights with. It attacks by itself, and gets better each time it is picked again. */
abstract class Weapon {
	static final int MAX_LEVEL = 5;

	private int level = 1;
	private double secondsToNextAttack;

	void levelUp() {
		level++;
	}

	int getLevel() {
		return level;
	}

	/** Attacks whenever it is ready. Override for a weapon that is always at work. */
	void update(World world, double seconds) {
		secondsToNextAttack = Math.max(0, secondsToNextAttack - seconds * world.getHero().getAttackSpeed());
		if (secondsToNextAttack == 0 && attack(world))
			secondsToNextAttack = getSecondsPerAttack();
	}

	/** Attacks once. False if there was nothing to attack, to try again the next step. */
	abstract boolean attack(World world);

	abstract double getSecondsPerAttack();
}
