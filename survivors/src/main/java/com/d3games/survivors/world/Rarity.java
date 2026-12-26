package com.d3games.survivors.world;

/** How special an upgrade on offer is. Rarer ones do more, and legendary ones do something new. */
public enum Rarity {
	COMMON("Common", 100, 0),
	RARE("Rare", 40, 0.1),
	EPIC("Epic", 14, 0.25),
	LEGENDARY("Legendary", 4, 0.25);

	private final String title;
	private final double weight;
	private final double weaponBonus;

	Rarity(String title, double weight, double weaponBonus) {
		this.title = title;
		this.weight = weight;
		this.weaponBonus = weaponBonus;
	}

	public String getTitle() {
		return title;
	}

	/**
	 * How often this turns up, compared to the others.
	 *
	 * @param luck 1 for an ordinary hero; 2 makes everything but common ones twice as likely
	 */
	double getWeight(double luck) {
		return this == COMMON ? weight : weight * luck;
	}

	/** The share of its damage a weapon gains, on top of what the level brings. */
	double getWeaponBonus() {
		return weaponBonus;
	}
}
