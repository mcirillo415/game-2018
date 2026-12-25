package com.d3games.gameui;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.ElementType;

/** The wild species. Each one's moves come from its {@link com.d3games.engine.battle.Learnset}. */
public enum EnemyType {
	ANGRY_DOG("Angry Dog", 80, 10, 0, 1, "characters/enemies/angryDog.png", ElementType.FIRE),
	ICE_DOG("Ice Dog", 70, 8, 4, 2, "characters/enemies/iceDog.png", ElementType.ICE),
	WILD_DOG("Wild Dog", 90, 14, 1, 3, "characters/enemies/wildDog.png", ElementType.NORMAL),
	WATER_DOG("Water Dog", 75, 9, 2, 2, "characters/enemies/waterDog.png", ElementType.WATER),
	STATIC_DOG("Static Dog", 85, 12, 3, 4, "characters/enemies/staticDog.png", ElementType.NORMAL),

	// These have placeholder sprites.
	PEBBLE_MOLE("Pebble Mole", 85, 8, 2, 1, "characters/enemies/pebbleMole.png", ElementType.NORMAL),
	FIELD_SPARROW("Field Sparrow", 65, 11, 0, 2, "characters/enemies/fieldSparrow.png", ElementType.NORMAL),
	THORN_BOAR("Thorn Boar", 105, 18, 3, 5, "characters/enemies/thornBoar.png", ElementType.NORMAL),
	CINDER_MOUSE("Cinder Mouse", 65, 12, 0, 2, "characters/enemies/cinderMouse.png", ElementType.FIRE),
	EMBER_BEETLE("Ember Beetle", 85, 10, 5, 3, "characters/enemies/emberBeetle.png", ElementType.FIRE),
	MAGMA_TOAD("Magma Toad", 130, 16, 6, 6, "characters/enemies/magmaToad.png", ElementType.FIRE),
	BLAZE_HAWK("Blaze Hawk", 95, 25, 2, 7, "characters/enemies/blazeHawk.png", ElementType.FIRE),
	PUDDLE_FROG("Puddle Frog", 90, 10, 2, 3, "characters/enemies/puddleFrog.png", ElementType.WATER),
	RIVER_OTTER("River Otter", 80, 15, 2, 4, "characters/enemies/riverOtter.png", ElementType.WATER),
	SHELL_CRAB("Shell Crab", 95, 13, 8, 5, "characters/enemies/shellCrab.png", ElementType.WATER),
	STORM_EEL("Storm Eel", 105, 22, 3, 7, "characters/enemies/stormEel.png", ElementType.WATER),
	SNOW_HARE("Snow Hare", 70, 13, 1, 3, "characters/enemies/snowHare.png", ElementType.ICE),
	FROST_OWL("Frost Owl", 80, 13, 3, 4, "characters/enemies/frostOwl.png", ElementType.ICE),
	ICE_GOLEM("Ice Golem", 140, 17, 9, 8, "characters/enemies/iceGolem.png", ElementType.ICE),
	GLACIER_BEAR("Glacier Bear", 130, 24, 5, 8, "characters/enemies/glacierBear.png", ElementType.ICE),

	// Evolved forms, reached by leveling (see Evolution). Their sprites are placeholders.
	HELLHOUND("Hellhound", ANGRY_DOG, "characters/enemies/hellhound.png"),
	FROST_WOLF("Frost Wolf", ICE_DOG, "characters/enemies/frostWolf.png"),
	DIRE_WOLF("Dire Wolf", WILD_DOG, "characters/enemies/direWolf.png"),
	TIDE_HOUND("Tide Hound", WATER_DOG, "characters/enemies/tideHound.png"),
	THUNDER_HOUND("Thunder Hound", STATIC_DOG, "characters/enemies/thunderHound.png"),
	BOULDER_MOLE("Boulder Mole", PEBBLE_MOLE, "characters/enemies/boulderMole.png"),
	GALE_FALCON("Gale Falcon", FIELD_SPARROW, "characters/enemies/galeFalcon.png"),
	BRAMBLE_TUSKER("Bramble Tusker", THORN_BOAR, "characters/enemies/brambleTusker.png"),
	WILDFIRE_RAT("Wildfire Rat", CINDER_MOUSE, "characters/enemies/wildfireRat.png"),
	FURNACE_BEETLE("Furnace Beetle", EMBER_BEETLE, "characters/enemies/furnaceBeetle.png"),
	VOLCANO_TOAD("Volcano Toad", MAGMA_TOAD, "characters/enemies/volcanoToad.png"),
	SOLAR_HAWK("Solar Hawk", BLAZE_HAWK, "characters/enemies/solarHawk.png"),
	LAGOON_FROG("Lagoon Frog", PUDDLE_FROG, "characters/enemies/lagoonFrog.png"),
	RAPIDS_OTTER("Rapids Otter", RIVER_OTTER, "characters/enemies/rapidsOtter.png"),
	FORTRESS_CRAB("Fortress Crab", SHELL_CRAB, "characters/enemies/fortressCrab.png"),
	TEMPEST_EEL("Tempest Eel", STORM_EEL, "characters/enemies/tempestEel.png"),
	BLIZZARD_HARE("Blizzard Hare", SNOW_HARE, "characters/enemies/blizzardHare.png"),
	AURORA_OWL("Aurora Owl", FROST_OWL, "characters/enemies/auroraOwl.png"),
	GLACIER_GOLEM("Glacier Golem", ICE_GOLEM, "characters/enemies/glacierGolem.png"),
	POLAR_TITAN("Polar Titan", GLACIER_BEAR, "characters/enemies/polarTitan.png");

	private static final Random RANDOM = new Random();

	private final String displayName;
	private final int maximumHealth;
	private final int attackPower;
	private final int defense;
	private final int level;
	private final String imagePath;
	private final ElementType elementType;
	private final EnemyType evolvesFrom;

	EnemyType(String displayName, int maximumHealth, int attackPower, int defense, int level, String imagePath,
			ElementType elementType) {
		this(displayName, maximumHealth, attackPower, defense, level, imagePath, elementType, null);
	}

	/** An evolved form: its stats are its earlier form's, leveled up until it evolves. */
	EnemyType(String displayName, EnemyType evolvesFrom, String imagePath) {
		this(displayName, evolvesFrom.maximumHealth, evolvesFrom.attackPower, evolvesFrom.defense, evolvesFrom.level,
				imagePath, evolvesFrom.elementType, evolvesFrom);
	}

	EnemyType(String displayName, int maximumHealth, int attackPower, int defense, int level, String imagePath,
			ElementType elementType, EnemyType evolvesFrom) {
		this.displayName = displayName;
		this.maximumHealth = maximumHealth;
		this.attackPower = attackPower;
		this.defense = defense;
		this.level = level;
		this.imagePath = imagePath;
		this.elementType = elementType;
		this.evolvesFrom = evolvesFrom;
	}

	public Combatant newCombatant() {
		if (evolvesFrom != null) {
			Combatant evolved = evolvesFrom.newCombatant();
			while (evolved.getName().equals(evolvesFrom.displayName))
				evolved.gainExperience(evolved.getExperienceToNextLevel());
			evolved.resetMovesToLearnset();
			return evolved;
		}
		Combatant combatant = new Combatant(displayName, maximumHealth, attackPower, defense, level);
		combatant.setElementType(elementType);
		combatant.resetMovesToLearnset();
		return combatant;
	}

	/** This species met at another level than its usual one, with stats to match. */
	public Combatant newCombatant(int atLevel) {
		Combatant combatant = Combatant.atLevel(displayName, maximumHealth, attackPower, defense, level, atLevel);
		combatant.setElementType(elementType);
		combatant.resetMovesToLearnset();
		return combatant;
	}

	public String getImagePath() {
		return imagePath;
	}

	/** A random wild creature. Evolved forms are never met in the wild, only raised. */
	public static EnemyType random() {
		List<EnemyType> wild = new ArrayList<EnemyType>();
		for (EnemyType type : values())
			if (type.evolvesFrom == null)
				wild.add(type);
		return wild.get(RANDOM.nextInt(wild.size()));
	}

	public static EnemyType fromDisplayName(String name) {
		for (EnemyType type : values())
			if (type.displayName.equals(name))
				return type;
		return null;
	}
}
