package com.d3games.engine.battle;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What a creature turns into once it reaches a level, and the stats it gains on top of the normal
 * level-up. Looked up by name. An evolved form may have an entry of its own, listed after the one
 * that leads to it, to evolve again.
 */
public final class Evolution {
	private static final Map<String, Evolution> BY_NAME = new LinkedHashMap<String, Evolution>();
	static {
		add("Angry Dog", 5, "Hellhound", 20, 8, 1);
		add("Ice Dog", 6, "Frost Wolf", 25, 5, 4);
		add("Wild Dog", 6, "Dire Wolf", 35, 6, 1);
		add("Water Dog", 6, "Tide Hound", 35, 4, 3);
		add("Static Dog", 7, "Thunder Hound", 20, 7, 3);
		add("Pebble Mole", 5, "Boulder Mole", 35, 4, 3);
		add("Field Sparrow", 5, "Gale Falcon", 20, 8, 1);
		add("Thorn Boar", 8, "Bramble Tusker", 35, 7, 2);
		add("Cinder Mouse", 5, "Wildfire Rat", 15, 9, 1);
		add("Ember Beetle", 7, "Furnace Beetle", 30, 4, 4);
		add("Magma Toad", 9, "Volcano Toad", 40, 5, 3);
		add("Blaze Hawk", 9, "Solar Hawk", 20, 9, 1);
		add("Puddle Frog", 7, "Lagoon Frog", 35, 4, 3);
		add("River Otter", 7, "Rapids Otter", 25, 7, 2);
		add("Shell Crab", 8, "Fortress Crab", 30, 4, 5);
		add("Storm Eel", 10, "Tempest Eel", 25, 8, 2);
		add("Snow Hare", 6, "Blizzard Hare", 20, 8, 1);
		add("Frost Owl", 7, "Aurora Owl", 30, 5, 3);
		add("Ice Golem", 10, "Glacier Golem", 40, 4, 5);
		add("Glacier Bear", 10, "Polar Titan", 35, 7, 3);
	}

	private final String fromName;
	private final int level;
	private final String intoName;
	private final int healthGain;
	private final int attackGain;
	private final int defenseGain;

	private Evolution(String fromName, int level, String intoName, int healthGain, int attackGain, int defenseGain) {
		this.fromName = fromName;
		this.level = level;
		this.intoName = intoName;
		this.healthGain = healthGain;
		this.attackGain = attackGain;
		this.defenseGain = defenseGain;
	}

	private static void add(String fromName, int level, String intoName, int healthGain, int attackGain,
			int defenseGain) {
		BY_NAME.put(fromName, new Evolution(fromName, level, intoName, healthGain, attackGain, defenseGain));
	}

	/** The named creature's evolution, or null if it doesn't evolve any further. */
	public static Evolution of(String name) {
		return BY_NAME.get(name);
	}

	static Collection<Evolution> all() {
		return Collections.unmodifiableCollection(BY_NAME.values());
	}

	public String getFromName() {
		return fromName;
	}

	public int getLevel() {
		return level;
	}

	public String getIntoName() {
		return intoName;
	}

	public int getHealthGain() {
		return healthGain;
	}

	public int getAttackGain() {
		return attackGain;
	}

	public int getDefenseGain() {
		return defenseGain;
	}
}
