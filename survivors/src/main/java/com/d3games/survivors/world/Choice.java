package com.d3games.survivors.world;

/** An upgrade on offer, and how rare a version of it. */
public final class Choice {
	private final Upgrade upgrade;
	private final Rarity rarity;

	Choice(Upgrade upgrade, Rarity rarity) {
		this.upgrade = upgrade;
		this.rarity = rarity;
	}

	public Upgrade getUpgrade() {
		return upgrade;
	}

	public Rarity getRarity() {
		return rarity;
	}
}
