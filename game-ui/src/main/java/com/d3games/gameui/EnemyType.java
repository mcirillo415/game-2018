package com.d3games.gameui;

import java.util.Random;

import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.ElementType;

/** The wild species. Each one's moves come from its {@link com.d3games.engine.battle.Learnset}. */
public enum EnemyType {
	ANGRY_DOG("Angry Dog", 80, 10, 0, 1, "characters/enemies/angryDog.png", ElementType.FIRE),
	ICE_DOG("Ice Dog", 70, 8, 4, 2, "characters/enemies/iceDog.png", ElementType.ICE),
	WILD_DOG("Wild Dog", 90, 14, 1, 3, "characters/enemies/wildDog.png", ElementType.NORMAL),
	WATER_DOG("Water Dog", 75, 9, 2, 2, "characters/enemies/waterDog.png", ElementType.WATER),
	STATIC_DOG("Static Dog", 85, 12, 3, 4, "characters/enemies/staticDog.png", ElementType.NORMAL);

	private static final Random RANDOM = new Random();

	private final String displayName;
	private final int maximumHealth;
	private final int attackPower;
	private final int defense;
	private final int level;
	private final String imagePath;
	private final ElementType elementType;

	EnemyType(String displayName, int maximumHealth, int attackPower, int defense, int level, String imagePath,
			ElementType elementType) {
		this.displayName = displayName;
		this.maximumHealth = maximumHealth;
		this.attackPower = attackPower;
		this.defense = defense;
		this.level = level;
		this.imagePath = imagePath;
		this.elementType = elementType;
	}

	public Combatant newCombatant() {
		Combatant combatant = new Combatant(displayName, maximumHealth, attackPower, defense, level);
		combatant.setElementType(elementType);
		combatant.resetMovesToLearnset();
		return combatant;
	}

	public String getImagePath() {
		return imagePath;
	}

	public static EnemyType random() {
		EnemyType[] types = values();
		return types[RANDOM.nextInt(types.length)];
	}

	public static EnemyType fromDisplayName(String name) {
		for (EnemyType type : values())
			if (type.displayName.equals(name))
				return type;
		return null;
	}
}
