package com.d3games.survivors.world;

import java.util.function.Consumer;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;

/**
 * What the player can pick on reaching a new level: a weapon, which gets better each time it is
 * picked again, or something that helps the hero with whatever weapons they have. Each is offered
 * in some {@link Rarity}.
 */
public enum Upgrade {
	BOLTS("Bolts", Bolts::new, "Also shoots behind you", "Quick shots at the nearest enemy", "+1 bolt",
			"Bolts go through 1 enemy", "+1 bolt", "+60% damage, and go through 2 enemies"),
	SPEAR("Spear", Spear::new, "Freezes what it hits for a second", "A slow throw that goes through everything",
			"+45% damage", "+1 spear", "Throw 35% faster", "+1 spear"),
	FIREBALL("Fireball", Fireball::new, "Explosions throw 4 sparks", "Explodes on the first enemy it hits",
			"Bigger explosions", "+50% damage", "Throw 45% faster", "+1 fireball"),
	SWORD("Sword", Sword::new, "Heals 1 for every 40 enemies it cuts", "Sweeps through enemies close by", "Longer reach",
			"+50% damage", "Swing 40% faster", "Sweeps all the way round"),
	BLADES("Blades", Blades::new, "A second ring of blades, farther out", "2 blades circle you", "+1 blade",
			"+50% damage", "+1 blade", "+1 blade, and they circle faster"),
	AURA("Aura", Aura::new, "Slows everything in it by a third", "Hurts everything near you", "Reaches farther",
			"+65% damage", "Reaches farther", "+50% damage"),
	LIGHTNING("Lightning", Lightning::new, "Enemies it beats explode", "Strikes an enemy and jumps to 2 more",
			"Jumps to 2 more enemies", "+50% damage", "Strikes 40% faster", "Strikes twice at once"),
	BOOMERANG("Boomerang", Boomerangs::new, "Also thrown to both sides and behind", "Cuts on the way out and back",
			"+1 boomerang", "+50% damage", "Throw 35% faster", "+1 boomerang"),
	MINES("Mines", Mines::new, "Explosions freeze what they hit", "Left behind you, to blow up under enemies",
			"Bigger explosions", "+50% damage", "Laid 40% faster", "Laid two at a time"),
	FROST("Frost", Frost::new, "Freezes before it slows", "Pulses that hurt and slow what is near", "Reaches farther",
			"+65% damage", "Pulses 45% faster", "Slows more, and for longer"),

	DAMAGE("Strength", 6, "+%d%% damage with every weapon", new int[] { 15, 22, 32 },
			(hero, amount) -> hero.addAttackPower(amount / 100.0),
			"1 in 10 hits does triple damage", hero -> hero.addCriticalChance(0.1)),
	ATTACK_SPEED("Quick hands", 6, "Every weapon is %d%% faster", new int[] { 12, 17, 24 },
			(hero, amount) -> hero.addAttackSpeed(amount / 100.0),
			"1 in 5 attacks is repeated at once", hero -> hero.addRepeatChance(0.2)),
	SPEED("Light boots", 4, "Move %d%% faster", new int[] { 8, 13, 18 },
			(hero, amount) -> hero.addSpeed(amount / 100.0),
			"Dodge 1 in 8 hits", hero -> hero.addDodgeChance(1 / 8.0)),
	HEALTH("Thick skin", 5, "+%d health, and heal as much", new int[] { 25, 40, 60 }, Hero::addMaxHealth,
			"Being hurt sets off a blast around you", Hero::addThorns),
	PICKUP_RANGE("Magnet", 4, "Pull in gems from %d%% farther", new int[] { 50, 80, 120 },
			(hero, amount) -> hero.addPickupRange(amount / 100.0),
			"1 in 4 gems counts double", hero -> hero.addDoubleGemChance(0.25)),
	REGENERATION("Regeneration", 3, "Heal %d health every minute", new int[] { 6, 9, 14 },
			(hero, amount) -> hero.addRegeneration(amount / 60.0),
			"Heal 1 for every 50 enemies beaten", hero -> hero.addHealthPerKill(1 / 50.0)),
	ARMOR("Armor", 3, "Hits hurt %d%% less", new int[] { 6, 9, 14 },
			(hero, amount) -> hero.addArmor(amount / 100.0),
			"A shield stops a hit every 45 seconds", Hero::addShield),
	LUCK("Luck", 3, "Rarer upgrades turn up %d%% more", new int[] { 30, 50, 80 },
			(hero, amount) -> hero.addLuck(amount / 100.0),
			"One more upgrade to choose from", Hero::addExtraChoice);

	private final String title;
	private final String[] descriptions;
	private final String legendaryBonus;
	private final int maxPicks;
	private final Supplier<Weapon> weapon;
	private final int[] amounts;
	private final ObjIntConsumer<Hero> effect;
	private final Consumer<Hero> legendaryEffect;

	/**
	 * @param legendaryBonus what the weapon can do once picked as legendary
	 * @param levels what each level of the weapon brings, starting with getting it
	 */
	Upgrade(String title, Supplier<Weapon> weapon, String legendaryBonus, String... levels) {
		this.title = title;
		this.descriptions = levels;
		this.legendaryBonus = legendaryBonus;
		this.maxPicks = Weapon.MAX_LEVEL;
		this.weapon = weapon;
		this.amounts = null;
		this.effect = null;
		this.legendaryEffect = null;
	}

	/**
	 * @param description with a place for the amount
	 * @param amounts for common, rare and epic ones; legendary ones are as strong as epic
	 * @param legendaryBonus what legendary ones do besides, by the legendary effect
	 */
	Upgrade(String title, int maxPicks, String description, int[] amounts, ObjIntConsumer<Hero> effect,
			String legendaryBonus, Consumer<Hero> legendaryEffect) {
		this.title = title;
		this.descriptions = new String[] { description };
		this.legendaryBonus = legendaryBonus;
		this.maxPicks = maxPicks;
		this.weapon = null;
		this.amounts = amounts;
		this.effect = effect;
		this.legendaryEffect = legendaryEffect;
	}

	public boolean isWeapon() {
		return weapon != null;
	}

	Weapon createWeapon() {
		return weapon.get();
	}

	private int getAmount(Rarity rarity) {
		return amounts[Math.min(rarity.ordinal(), amounts.length - 1)];
	}

	void apply(Hero hero, Rarity rarity) {
		effect.accept(hero, getAmount(rarity));
		if (rarity == Rarity.LEGENDARY)
			legendaryEffect.accept(hero);
	}

	public String getTitle() {
		return title;
	}

	/** What picking this brings, for someone who has already picked it this many times. */
	public String getDescription(int picks, Rarity rarity) {
		return isWeapon() ? descriptions[Math.min(picks, descriptions.length - 1)]
				: String.format(descriptions[0], getAmount(rarity));
	}

	/** What this version does on top of that, or null if nothing. */
	public String getBonus(Rarity rarity) {
		String damage = Math.round(rarity.getWeaponBonus() * 100) + "% more damage with this weapon";
		if (rarity == Rarity.LEGENDARY)
			return isWeapon() ? legendaryBonus + ". " + damage : legendaryBonus;
		return isWeapon() && rarity != Rarity.COMMON ? damage : null;
	}

	public int getMaxPicks() {
		return maxPicks;
	}
}
