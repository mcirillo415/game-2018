package com.d3games.survivors.world;

import java.util.function.BiConsumer;

/** What the player can pick on reaching a new level. Each can be picked up to maxPicks times. */
public enum Upgrade {
	DAMAGE("Sharper bolts", "+5 damage", 6, (hero, weapon) -> weapon.addDamage(5)),
	FIRE_RATE("Quick hands", "Shoot 20% faster", 6, (hero, weapon) -> weapon.speedUp(1.2)),
	EXTRA_BOLT("Split shot", "+1 bolt per shot", 4, (hero, weapon) -> weapon.addBolt()),
	PIERCE("Piercing bolts", "Bolts go through 1 more enemy", 4, (hero, weapon) -> weapon.addPierce()),
	SPEED("Light boots", "Move 8% faster", 4, (hero, weapon) -> hero.addSpeed(0.08)),
	HEALTH("Thick skin", "+25 health, and heal as much", 5, (hero, weapon) -> hero.addMaxHealth(25)),
	PICKUP_RANGE("Magnet", "Pull in gems from 50% farther", 4, (hero, weapon) -> hero.addPickupRange(0.5));

	private final String title;
	private final String description;
	private final int maxPicks;
	private final BiConsumer<Hero, Weapon> effect;

	Upgrade(String title, String description, int maxPicks, BiConsumer<Hero, Weapon> effect) {
		this.title = title;
		this.description = description;
		this.maxPicks = maxPicks;
		this.effect = effect;
	}

	void apply(Hero hero, Weapon weapon) {
		effect.accept(hero, weapon);
	}

	public String getTitle() {
		return title;
	}

	public String getDescription() {
		return description;
	}

	public int getMaxPicks() {
		return maxPicks;
	}
}
