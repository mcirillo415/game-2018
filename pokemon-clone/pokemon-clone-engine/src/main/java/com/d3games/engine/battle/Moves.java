package com.d3games.engine.battle;

/**
 * Every move a party character can learn. Weak moves (below 100% power) make up for it with a strong
 * side effect, medium moves are dependable, and strong moves (150% and up) cost the user recoil.
 */
public final class Moves {
	/** Offered to everyone in battle to build combos with, so it is never learned or put in a slot. */
	public static final Move GUARD = new Move("Guard", ElementType.NORMAL, 0, 0, 0, 0);

	// Normal
	public static final Move QUICK_NIP = new Move("Quick Nip", ElementType.NORMAL, 0.6, 0, 0, 0.4, StatusEffect.PARALYSIS, 0.3);
	public static final Move LEECH_BITE = new Move("Leech Bite", ElementType.NORMAL, 0.7, 0, 0.5, 0);
	public static final Move TOXIC_NIP = new Move("Toxic Nip", ElementType.NORMAL, 0.7, 0, 0, 0, StatusEffect.POISON, 0.6);
	public static final Move TACKLE = new Move("Tackle", ElementType.NORMAL, 1.0, 0, 0, 0);
	public static final Move BITE = new Move("Bite", ElementType.NORMAL, 1.0, 0, 0, 0);
	public static final Move SHOCK_BITE = new Move("Shock Bite", ElementType.NORMAL, 1.3, 0, 0, 0, StatusEffect.PARALYSIS, 0.3);
	public static final Move SAVAGE_BITE = new Move("Savage Bite", ElementType.NORMAL, 1.4, 0.1, 0, 0, StatusEffect.POISON, 0.3);
	public static final Move POWER_BITE = new Move("Power Bite", ElementType.NORMAL, 1.5, 0.15, 0, 0);
	public static final Move THUNDER_CRASH = new Move("Thunder Crash", ElementType.NORMAL, 1.7, 0.2, 0, 0, StatusEffect.PARALYSIS, 0.3);
	public static final Move HYPER_FANG = new Move("Hyper Fang", ElementType.NORMAL, 1.9, 0.25, 0, 0);
	public static final Move HOWL = Move.changingStat("Howl", ElementType.NORMAL, Stat.ATTACK, 1);
	public static final Move SNARL = Move.changingStat("Snarl", ElementType.NORMAL, Stat.ATTACK, -1);
	public static final Move SHAKE_OFF = Move.healing("Shake Off", ElementType.NORMAL, 0.25, true);
	public static final Move TOXIC_HOWL = Move.inflicting("Toxic Howl", ElementType.NORMAL, StatusEffect.POISON, 0.9);
	public static final Move STATIC_HOWL = Move.inflicting("Static Howl", ElementType.NORMAL, StatusEffect.PARALYSIS, 0.9);

	// Fire
	public static final Move EMBER_NIP = new Move("Ember Nip", ElementType.FIRE, 0.7, 0, 0, 0, StatusEffect.BURN, 0.6);
	public static final Move FLAME_SNAP = new Move("Flame Snap", ElementType.FIRE, 1.3, 0, 0, 0, StatusEffect.BURN, 0.3);
	public static final Move FLAME_BITE = new Move("Flame Bite", ElementType.FIRE, 1.4, 0, 0, 0, StatusEffect.BURN, 0.35);
	public static final Move INFERNO = new Move("Inferno", ElementType.FIRE, 1.8, 0.15, 0, 0);
	public static final Move SMOLDER = Move.inflicting("Smolder", ElementType.FIRE, StatusEffect.BURN, 0.9);
	public static final Move KINDLE = Move.changingStat("Kindle", ElementType.FIRE, Stat.ATTACK, 2);

	// Water
	public static final Move SPLASH_NIP = new Move("Splash Nip", ElementType.WATER, 0.7, 0, 0, 0.4);
	public static final Move WATER_SNAP = new Move("Water Snap", ElementType.WATER, 1.3, 0, 0, 0);
	public static final Move RIPTIDE = new Move("Riptide", ElementType.WATER, 1.4, 0, 0.1, 0);
	public static final Move TIDAL_CRASH = new Move("Tidal Crash", ElementType.WATER, 1.8, 0.15, 0, 0);
	public static final Move SOOTHE = Move.healing("Soothe", ElementType.WATER, 0.35, false);
	public static final Move SOAK = Move.changingStat("Soak", ElementType.WATER, Stat.DEFENSE, -1);

	// Ice
	public static final Move FROST_NIP = new Move("Frost Nip", ElementType.ICE, 0.7, 0, 0, 0, StatusEffect.PARALYSIS, 0.5);
	public static final Move FROST_BITE = new Move("Frost Bite", ElementType.ICE, 1.3, 0, 0, 0);
	public static final Move ICE_FANG = new Move("Ice Fang", ElementType.ICE, 1.4, 0, 0, 0);
	public static final Move AVALANCHE = new Move("Avalanche", ElementType.ICE, 1.8, 0.15, 0, 0);
	public static final Move DEEP_CHILL = Move.inflicting("Deep Chill", ElementType.ICE, StatusEffect.PARALYSIS, 0.9);
	public static final Move ICE_ARMOR = Move.changingStat("Ice Armor", ElementType.ICE, Stat.DEFENSE, 2);

	private Moves() {
	}
}
