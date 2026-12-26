package com.d3games.survivors.world;

/** Something the hero fights with. It attacks by itself, and gets better each time it is picked again. */
abstract class Weapon {
	static final int MAX_LEVEL = 5;
	/** Between an attack and its repeat, just enough to see both. */
	private static final double REPEAT_SECONDS = 0.1;

	private int level = 1;
	private double secondsToNextAttack;
	private double power = 1;
	private boolean legendary;

	void levelUp() {
		level++;
	}

	/** Adds what a rarer pick of this weapon brings, besides the level. */
	void strengthen(Rarity rarity) {
		power += rarity.getWeaponBonus();
		legendary |= rarity == Rarity.LEGENDARY;
	}

	/** Whether this can do its special trick. */
	boolean isLegendary() {
		return legendary;
	}

	/** What to multiply the damage by: the hero's strength and this weapon's own. */
	double getPower(Hero hero) {
		return hero.getAttackPower() * power;
	}

	int getLevel() {
		return level;
	}

	/** Attacks whenever it is ready. Override for a weapon that is always at work. */
	void update(World world, double seconds) {
		secondsToNextAttack = Math.max(0, secondsToNextAttack - seconds * world.getHero().getAttackSpeed());
		if (secondsToNextAttack == 0 && attack(world))
			secondsToNextAttack = world.happens(world.getHero().getRepeatChance()) ? REPEAT_SECONDS : getSecondsPerAttack();
	}

	/** Attacks once. False if there was nothing to attack, to try again the next step. */
	abstract boolean attack(World world);

	abstract double getSecondsPerAttack();
}
