package com.d3games.engine.item;

import com.d3games.engine.GameManager;

/** Something the player can be given: an amount of an item, Bones ("CURRENCY"), or a key ("KEY:name"). */
public class Reward {
	private static final String CURRENCY_KIND = "CURRENCY";
	private static final String KEY_PREFIX = "KEY:";

	private final String kind;
	private final int amount;

	public Reward(String kind, int amount) {
		this.kind = kind;
		this.amount = amount;
	}

	public void give() {
		GameManager game = GameManager.getInstance();
		if (CURRENCY_KIND.equals(kind))
			game.getWallet().add(amount);
		else if (getKeyName() != null)
			game.getKeyRing().add(getKeyName());
		else
			game.getInventory().add(ItemType.valueOf(kind), amount);
	}

	/** The name of the key this is, or null if it is something else. */
	public String getKeyName() {
		return kind.startsWith(KEY_PREFIX) ? kind.substring(KEY_PREFIX.length()) : null;
	}

	/** For use mid-sentence: "a Potion", "2 Potions", "15 Bones", "the BronzeKey". */
	public String describe() {
		if (CURRENCY_KIND.equals(kind))
			return amount + " Bones";
		if (getKeyName() != null)
			return "the " + getKeyName();
		String name = ItemType.valueOf(kind).getDisplayName();
		return amount == 1 ? "a " + name : amount + " " + name + "s";
	}
}
