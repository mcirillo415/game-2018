package com.d3games.survivors.world;

import java.util.function.ObjDoubleConsumer;

/** What coins can buy. Unlike an {@link Upgrade}, each stays with the hero in every later run. */
public enum PermanentUpgrade {
	STRENGTH("Strength", "5% more damage", 0.05, Hero::addAttackPower),
	ATTACK_SPEED("Attack speed", "Attack 4% faster", 0.04, Hero::addAttackSpeed),
	HEALTH("Health", "10 more health", 10, (hero, amount) -> hero.addMaxHealth((int) amount)),
	SPEED("Speed", "Walk 3% faster", 0.03, Hero::addSpeed),
	REACH("Reach", "Pull in gems from 20% farther", 0.2, Hero::addPickupRange),
	GREED("Greed", "Earn 10% more coins", 0.1, Hero::addCoinShare);

	public static final int MAX_LEVEL = 5;
	private static final int PRICE_PER_LEVEL = 40;

	private final String title;
	private final String description;
	private final double amountPerLevel;
	private final ObjDoubleConsumer<Hero> effect;

	PermanentUpgrade(String title, String description, double amountPerLevel, ObjDoubleConsumer<Hero> effect) {
		this.title = title;
		this.description = description;
		this.amountPerLevel = amountPerLevel;
		this.effect = effect;
	}

	void apply(Hero hero, int level) {
		effect.accept(hero, amountPerLevel * level);
	}

	public String getTitle() {
		return title;
	}

	/** What each level adds. */
	public String getDescription() {
		return description;
	}

	/** The coins it takes to go up from a level; each costs more than the last. */
	public int getPrice(int level) {
		return PRICE_PER_LEVEL * (level + 1);
	}
}
