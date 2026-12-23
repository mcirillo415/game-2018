package com.d3games.engine.battle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Which moves a character learns, and at what level. Looked up by character name, so a saved
 * character finds its learnset again when loaded. Entries are listed in level order.
 */
public final class Learnset {
	private static final Learnset EMPTY = new Learnset();
	private static final Map<String, Learnset> BY_NAME = new HashMap<String, Learnset>();
	static {
		BY_NAME.put("Player", new Learnset()
				.at(1, Moves.TACKLE).at(1, Moves.POWER_BITE).at(1, Moves.QUICK_NIP).at(1, Moves.LEECH_BITE)
				.at(2, Moves.HOWL).at(3, Moves.FLAME_SNAP).at(4, Moves.WATER_SNAP).at(5, Moves.SHAKE_OFF)
				.at(6, Moves.FROST_BITE).at(7, Moves.SNARL).at(8, Moves.HYPER_FANG));
		BY_NAME.put("Angry Dog", new Learnset()
				.at(1, Moves.BITE).at(1, Moves.FLAME_SNAP)
				.at(2, Moves.SNARL).at(3, Moves.EMBER_NIP).at(4, Moves.SMOLDER)
				.at(5, Moves.FLAME_BITE).at(6, Moves.KINDLE).at(8, Moves.INFERNO));
		BY_NAME.put("Ice Dog", new Learnset()
				.at(1, Moves.BITE).at(1, Moves.FROST_BITE)
				.at(2, Moves.ICE_ARMOR).at(3, Moves.FROST_NIP).at(5, Moves.ICE_FANG)
				.at(6, Moves.DEEP_CHILL).at(8, Moves.AVALANCHE));
		BY_NAME.put("Wild Dog", new Learnset()
				.at(1, Moves.BITE).at(1, Moves.SAVAGE_BITE)
				.at(3, Moves.HOWL).at(4, Moves.TOXIC_NIP).at(5, Moves.TOXIC_HOWL)
				.at(6, Moves.POWER_BITE).at(7, Moves.SNARL).at(9, Moves.HYPER_FANG));
		BY_NAME.put("Water Dog", new Learnset()
				.at(1, Moves.BITE).at(1, Moves.WATER_SNAP)
				.at(2, Moves.SOOTHE).at(3, Moves.SPLASH_NIP).at(5, Moves.RIPTIDE)
				.at(6, Moves.SOAK).at(8, Moves.TIDAL_CRASH));
		BY_NAME.put("Static Dog", new Learnset()
				.at(1, Moves.BITE).at(1, Moves.SHOCK_BITE)
				.at(4, Moves.STATIC_HOWL).at(5, Moves.QUICK_NIP).at(6, Moves.HOWL)
				.at(7, Moves.SHAKE_OFF).at(9, Moves.THUNDER_CRASH));
		// Evolved forms carry on with the learnset they started with.
		for (Evolution evolution : Evolution.all())
			BY_NAME.put(evolution.getIntoName(), of(evolution.getFromName()));
	}

	public static final class Entry {
		private final int level;
		private final Move move;

		private Entry(int level, Move move) {
			this.level = level;
			this.move = move;
		}

		public int getLevel() {
			return level;
		}

		public Move getMove() {
			return move;
		}
	}

	private final List<Entry> entries = new ArrayList<Entry>();

	private Learnset() {
	}

	private Learnset at(int level, Move move) {
		entries.add(new Entry(level, move));
		return this;
	}

	/** The named character's learnset; empty for one that learns nothing by leveling. */
	public static Learnset of(String name) {
		Learnset learnset = BY_NAME.get(name);
		return learnset != null ? learnset : EMPTY;
	}

	/** Every move learned by the time the given level is reached, earliest first. */
	public List<Move> upTo(int level) {
		List<Move> moves = new ArrayList<Move>();
		for (Entry entry : entries)
			if (entry.level <= level)
				moves.add(entry.move);
		return moves;
	}

	/** The next move still to come after the given level, or null when there are none left. */
	public Entry nextAfter(int level) {
		for (Entry entry : entries)
			if (entry.level > level)
				return entry;
		return null;
	}
}
