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

	// Evolved forms, reached by leveling (see Evolution). Their sprites are placeholders.
	HELLHOUND("Hellhound", ANGRY_DOG, "characters/enemies/hellhound.png"),
	FROST_WOLF("Frost Wolf", ICE_DOG, "characters/enemies/frostWolf.png"),
	DIRE_WOLF("Dire Wolf", WILD_DOG, "characters/enemies/direWolf.png"),
	TIDE_HOUND("Tide Hound", WATER_DOG, "characters/enemies/tideHound.png"),
	THUNDER_HOUND("Thunder Hound", STATIC_DOG, "characters/enemies/thunderHound.png");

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
