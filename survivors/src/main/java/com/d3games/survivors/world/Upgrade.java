package com.d3games.survivors.world;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * What the player can pick on reaching a new level: a weapon, which gets better each time it is
 * picked again, or something that helps the hero with whatever weapons they have.
 */
public enum Upgrade {
	BOLTS("Bolts", Bolts::new, "Quick shots at the nearest enemy", "+1 bolt", "Bolts go through 1 enemy", "+1 bolt",
			"+60% damage, and go through 2 enemies"),
	SPEAR("Spear", Spear::new, "A slow throw that goes through everything", "+45% damage", "+1 spear",
			"Throw 35% faster", "+1 spear"),
	FIREBALL("Fireball", Fireball::new, "Explodes on the first enemy it hits", "Bigger explosions", "+50% damage",
			"Throw 45% faster", "+1 fireball"),
	SWORD("Sword", Sword::new, "Sweeps through enemies close by", "Longer reach", "+50% damage", "Swing 40% faster",
			"Sweeps all the way round"),
	BLADES("Blades", Blades::new, "2 blades circle you", "+1 blade", "+50% damage", "+1 blade",
			"+1 blade, and they circle faster"),
	AURA("Aura", Aura::new, "Hurts everything near you", "Reaches farther", "+65% damage", "Reaches farther",
			"+50% damage"),

	DAMAGE("Strength", "+15% damage with every weapon", 6, hero -> hero.addAttackPower(0.15)),
	ATTACK_SPEED("Quick hands", "Every weapon is 12% faster", 6, hero -> hero.addAttackSpeed(0.12)),
	SPEED("Light boots", "Move 8% faster", 4, hero -> hero.addSpeed(0.08)),
	HEALTH("Thick skin", "+25 health, and heal as much", 5, hero -> hero.addMaxHealth(25)),
	PICKUP_RANGE("Magnet", "Pull in gems from 50% farther", 4, hero -> hero.addPickupRange(0.5));

	private final String title;
	private final String[] descriptions;
	private final int maxPicks;
	private final Supplier<Weapon> weapon;
	private final Consumer<Hero> effect;

	/** @param levels what each level of the weapon brings, starting with getting it */
	Upgrade(String title, Supplier<Weapon> weapon, String... levels) {
		this.title = title;
		this.descriptions = levels;
		this.maxPicks = Weapon.MAX_LEVEL;
		this.weapon = weapon;
		this.effect = null;
	}

	Upgrade(String title, String description, int maxPicks, Consumer<Hero> effect) {
		this.title = title;
		this.descriptions = new String[] { description };
		this.maxPicks = maxPicks;
		this.weapon = null;
		this.effect = effect;
	}

	public boolean isWeapon() {
		return weapon != null;
	}

	Weapon createWeapon() {
		return weapon.get();
	}

	void apply(Hero hero) {
		effect.accept(hero);
	}

	public String getTitle() {
		return title;
	}

	/** What picking this brings, for someone who has already picked it this many times. */
	public String getDescription(int picks) {
		return descriptions[Math.min(picks, descriptions.length - 1)];
	}

	public int getMaxPicks() {
		return maxPicks;
	}
}
