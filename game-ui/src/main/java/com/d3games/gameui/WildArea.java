package com.d3games.gameui;

import java.util.Arrays;
import java.util.Random;

import com.d3games.engine.battle.Combatant;

/**
 * Which wild creatures live in each room with tall grass, and at what levels, listed in the order
 * the player reaches them. Constants are named after their rooms. Listing a species more than once
 * makes it more common.
 */
public enum WildArea {
	CROSSROADS(1, 2, EnemyType.WILD_DOG, EnemyType.FIELD_SPARROW, EnemyType.FIELD_SPARROW, EnemyType.WATER_DOG),
	PEBBLE_PATH(1, 3, EnemyType.PEBBLE_MOLE, EnemyType.PEBBLE_MOLE, EnemyType.WILD_DOG, EnemyType.STATIC_DOG),
	EMBER_RIDGE(2, 3, EnemyType.ANGRY_DOG, EnemyType.ANGRY_DOG, EnemyType.CINDER_MOUSE,
			EnemyType.CINDER_MOUSE, EnemyType.EMBER_BEETLE, EnemyType.WILD_DOG),
	FROSTBITE_PASS(3, 4, EnemyType.ICE_DOG, EnemyType.ICE_DOG, EnemyType.SNOW_HARE,
			EnemyType.SNOW_HARE, EnemyType.FROST_OWL, EnemyType.WATER_DOG),
	TORRENT_FALLS(4, 5, EnemyType.WATER_DOG, EnemyType.PUDDLE_FROG, EnemyType.PUDDLE_FROG,
			EnemyType.RIVER_OTTER, EnemyType.SHELL_CRAB, EnemyType.STATIC_DOG),
	FANG_FOREST(5, 6, EnemyType.WILD_DOG, EnemyType.WILD_DOG, EnemyType.THORN_BOAR,
			EnemyType.THORN_BOAR, EnemyType.STATIC_DOG),
	BLAZE_CANYON(6, 7, EnemyType.ANGRY_DOG, EnemyType.ANGRY_DOG, EnemyType.MAGMA_TOAD,
			EnemyType.MAGMA_TOAD, EnemyType.BLAZE_HAWK, EnemyType.STATIC_DOG),
	GLACIER_CAVE(7, 8, EnemyType.ICE_DOG, EnemyType.ICE_DOG, EnemyType.STORM_EEL,
			EnemyType.ICE_GOLEM, EnemyType.GLACIER_BEAR, EnemyType.WATER_DOG),

	// The coast
	DESERT_JUNCTION(9, 10, EnemyType.CINDER_MOUSE, EnemyType.CINDER_MOUSE, EnemyType.EMBER_BEETLE,
			EnemyType.PEBBLE_MOLE, EnemyType.FIELD_SPARROW),
	SOLMAR_BEACH(10, 11, EnemyType.SHELL_CRAB, EnemyType.SHELL_CRAB, EnemyType.WATER_DOG, EnemyType.RIVER_OTTER,
			EnemyType.FIELD_SPARROW),
	COAST_ROAD(11, 12, EnemyType.FIELD_SPARROW, EnemyType.FIELD_SPARROW, EnemyType.SHELL_CRAB,
			EnemyType.STATIC_DOG, EnemyType.WATER_DOG),
	STAR_HILLS(12, 13, EnemyType.BLAZE_HAWK, EnemyType.CINDER_MOUSE, EnemyType.ANGRY_DOG, EnemyType.ANGRY_DOG,
			EnemyType.STATIC_DOG),
	GRAPEVINE_PASS(13, 14, EnemyType.BLAZE_HAWK, EnemyType.BLAZE_HAWK, EnemyType.PEBBLE_MOLE,
			EnemyType.THORN_BOAR, EnemyType.MAGMA_TOAD),
	GOLDEN_FARMS(14, 16, EnemyType.WILD_DOG, EnemyType.PEBBLE_MOLE, EnemyType.FIELD_SPARROW,
			EnemyType.EMBER_BEETLE, EnemyType.THORN_BOAR),
	REDWOOD_FOREST(17, 19, EnemyType.THORN_BOAR, EnemyType.THORN_BOAR, EnemyType.FROST_OWL,
			EnemyType.PUDDLE_FROG, EnemyType.EMBER_BEETLE),
	BORDER_PASS(19, 21, EnemyType.SNOW_HARE, EnemyType.SNOW_HARE, EnemyType.ICE_DOG, EnemyType.ICE_GOLEM,
			EnemyType.GLACIER_BEAR),
	WILLOW_FARMS(21, 23, EnemyType.WILD_DOG, EnemyType.FIELD_SPARROW, EnemyType.PUDDLE_FROG,
			EnemyType.STATIC_DOG, EnemyType.CINDER_MOUSE),
	RIVER_GORGE(22, 24, EnemyType.RIVER_OTTER, EnemyType.RIVER_OTTER, EnemyType.STORM_EEL, EnemyType.PUDDLE_FROG,
			EnemyType.FROST_OWL),
	EVERGREEN_ROAD(24, 26, EnemyType.FROST_OWL, EnemyType.THORN_BOAR, EnemyType.WILD_DOG, EnemyType.PUDDLE_FROG,
			EnemyType.GLACIER_BEAR),
	ASHEN_PEAK(25, 27, EnemyType.MAGMA_TOAD, EnemyType.MAGMA_TOAD, EnemyType.BLAZE_HAWK, EnemyType.EMBER_BEETLE,
			EnemyType.ICE_GOLEM),
	SOUND_SHORE(27, 29, EnemyType.STORM_EEL, EnemyType.STORM_EEL, EnemyType.SHELL_CRAB, EnemyType.RIVER_OTTER,
			EnemyType.ICE_GOLEM);

	private static final Random RANDOM = new Random();

	private final int minimumLevel;
	private final int maximumLevel;
	private final EnemyType[] species;

	WildArea(int minimumLevel, int maximumLevel, EnemyType... species) {
		this.minimumLevel = minimumLevel;
		this.maximumLevel = maximumLevel;
		this.species = species;
	}

	/** The area for a room, or null if nothing wild lives there. */
	public static WildArea forRoom(String roomName) {
		for (WildArea area : values())
			if (area.name().equalsIgnoreCase(roomName))
				return area;
		return null;
	}

	public int getMaximumLevel() {
		return maximumLevel;
	}

	public boolean isHomeOf(EnemyType type) {
		return Arrays.asList(species).contains(type);
	}

	public EnemyType randomSpecies() {
		return species[RANDOM.nextInt(species.length)];
	}

	/** One of the given species, at a random level for this area. */
	public Combatant newCombatant(EnemyType type) {
		return type.newCombatant(minimumLevel + RANDOM.nextInt(maximumLevel - minimumLevel + 1));
	}
}
