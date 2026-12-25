package com.d3games.gameui;

import java.util.Arrays;
import java.util.List;

import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.ElementType;
import com.d3games.engine.battle.Move;
import com.d3games.engine.battle.Moves;
import com.d3games.engine.battle.StatusEffect;

/**
 * Every trainer battle, one per room id, in escalating difficulty order: the eight of the valley, from
 * pebble_path (room 3) through champion_hall (room 10), then those of the coast. Unlike wild EnemyType encounters, these are fixed rather than
 * random, so the journey always plays out the same way from start to finish.
 */
public enum TrainerType {
	PEBBLE(3, "Pebble", 60, 9, 1, 2, ElementType.NORMAL, EnemyType.WILD_DOG, Arrays.asList(
			new Move("Nip", ElementType.NORMAL, 1.0, 0, 0, 0),
			new Move("Pounce", ElementType.NORMAL, 1.3, 0, 0, 0.15), Moves.HOWL)),
	EMBER(4, "Ember", 75, 12, 2, 4, ElementType.FIRE, EnemyType.ANGRY_DOG, Arrays.asList(
			new Move("Bite", ElementType.NORMAL, 1.0, 0, 0, 0),
			new Move("Cinder Snap", ElementType.FIRE, 1.3, 0, 0, 0, StatusEffect.BURN, 0.25), Moves.SMOLDER)),
	FROST(5, "Frost", 90, 14, 3, 6, ElementType.ICE, EnemyType.ICE_DOG, Arrays.asList(
			new Move("Bite", ElementType.NORMAL, 1.0, 0, 0, 0),
			new Move("Glacial Bite", ElementType.ICE, 1.4, 0, 0, 0), Moves.ICE_ARMOR)),
	TORRENT(6, "Torrent", 105, 16, 4, 8, ElementType.WATER, EnemyType.WATER_DOG, Arrays.asList(
			new Move("Bite", ElementType.NORMAL, 1.0, 0, 0, 0),
			Moves.RIPTIDE, Moves.SOOTHE)),
	FANG(7, "Fang", 120, 19, 5, 10, ElementType.NORMAL, EnemyType.WILD_DOG, Arrays.asList(
			new Move("Savage Bite", ElementType.NORMAL, 1.3, 0, 0, 0, StatusEffect.POISON, 0.3),
			new Move("Rampage", ElementType.NORMAL, 1.6, 0.1, 0, 0), Moves.TOXIC_HOWL)),
	BLAZE(8, "Blaze", 135, 22, 6, 12, ElementType.FIRE, EnemyType.ANGRY_DOG, Arrays.asList(
			Moves.FLAME_BITE,
			Moves.INFERNO, Moves.KINDLE)),
	GLACIER(9, "Glacier", 150, 25, 7, 14, ElementType.ICE, EnemyType.ICE_DOG, Arrays.asList(
			Moves.ICE_FANG,
			new Move("Blizzard Bite", ElementType.ICE, 1.8, 0, 0, 0.2), Moves.DEEP_CHILL)),
	CHAMPION(10, "Champion", 180, 30, 9, 16, ElementType.NORMAL, EnemyType.WILD_DOG, Arrays.asList(
			new Move("Crushing Bite", ElementType.NORMAL, 1.5, 0, 0, 0),
			new Move("Final Howl", ElementType.NORMAL, 2.0, 0.1, 0.2, 0), Moves.SNARL, Moves.SHAKE_OFF)),

	// The coast, from south to north. The six city leaders stand in their gyms.
	DUSTY(17, "Dusty", 190, 31, 9, 17, ElementType.NORMAL, EnemyType.BOULDER_MOLE, Arrays.asList(
			Moves.TACKLE, Moves.POWER_BITE, Moves.SHAKE_OFF)),
	SANDY(19, "Sandy", 205, 33, 10, 18, ElementType.WATER, EnemyType.FORTRESS_CRAB, Arrays.asList(
			Moves.WATER_SNAP, Moves.TOXIC_NIP, Moves.SOAK)),
	MARINA(41, "Marina", 238, 38, 11, 19, ElementType.WATER, EnemyType.TIDE_HOUND, Arrays.asList(
			Moves.WATER_SNAP, Moves.RIPTIDE, Moves.TIDAL_CRASH, Moves.SOOTHE)),
	CLIFF(20, "Cliff", 235, 37, 12, 20, ElementType.NORMAL, EnemyType.GALE_FALCON, Arrays.asList(
			Moves.QUICK_NIP, Moves.POWER_BITE, Moves.HOWL)),
	STELLA(22, "Stella", 250, 39, 12, 21, ElementType.FIRE, EnemyType.SOLAR_HAWK, Arrays.asList(
			Moves.FLAME_SNAP, Moves.SAVAGE_BITE, Moves.SMOLDER)),
	NOVA(42, "Nova", 286, 44, 13, 22, ElementType.FIRE, EnemyType.HELLHOUND, Arrays.asList(
			Moves.FLAME_BITE, Moves.INFERNO, Moves.KINDLE, Moves.SMOLDER)),
	RIDGE(23, "Ridge", 280, 43, 14, 23, ElementType.NORMAL, EnemyType.BRAMBLE_TUSKER, Arrays.asList(
			Moves.SAVAGE_BITE, Moves.POWER_BITE, Moves.SNARL)),
	HAYES(25, "Hayes", 295, 45, 15, 24, ElementType.NORMAL, EnemyType.DIRE_WOLF, Arrays.asList(
			Moves.BITE, Moves.LEECH_BITE, Moves.HYPER_FANG, Moves.HOWL)),
	BRUME(43, "Brume", 335, 51, 16, 25, ElementType.ICE, EnemyType.AURORA_OWL, Arrays.asList(
			Moves.ICE_FANG, Moves.AVALANCHE, Moves.DEEP_CHILL, Moves.ICE_ARMOR)),
	SPAN(27, "Span", 325, 49, 17, 26, ElementType.WATER, EnemyType.TEMPEST_EEL, Arrays.asList(
			Moves.RIPTIDE, Moves.SHOCK_BITE, Moves.STATIC_HOWL)),
	SEQUOIA(28, "Sequoia", 340, 51, 18, 27, ElementType.NORMAL, EnemyType.DIRE_WOLF, Arrays.asList(
			Moves.POWER_BITE, Moves.LEECH_BITE, Moves.SHAKE_OFF)),
	BOREAS(30, "Boreas", 355, 53, 18, 28, ElementType.ICE, EnemyType.BLIZZARD_HARE, Arrays.asList(
			Moves.FROST_BITE, Moves.AVALANCHE, Moves.SNARL)),
	DASH(44, "Dash", 400, 59, 19, 29, ElementType.NORMAL, EnemyType.THUNDER_HOUND, Arrays.asList(
			Moves.QUICK_NIP, Moves.SHOCK_BITE, Moves.THUNDER_CRASH, Moves.HOWL)),
	BARLEY(32, "Barley", 385, 57, 20, 30, ElementType.FIRE, EnemyType.FURNACE_BEETLE, Arrays.asList(
			Moves.FLAME_BITE, Moves.POWER_BITE, Moves.SMOLDER)),
	BROOK(34, "Brook", 400, 59, 21, 31, ElementType.WATER, EnemyType.RAPIDS_OTTER, Arrays.asList(
			Moves.RIPTIDE, Moves.QUICK_NIP, Moves.SOAK)),
	BRIAR(45, "Briar", 448, 66, 22, 32, ElementType.NORMAL, EnemyType.BRAMBLE_TUSKER, Arrays.asList(
			Moves.SAVAGE_BITE, Moves.HYPER_FANG, Moves.TOXIC_HOWL, Moves.SHAKE_OFF)),
	MOSS(35, "Moss", 430, 63, 23, 33, ElementType.WATER, EnemyType.LAGOON_FROG, Arrays.asList(
			Moves.RIPTIDE, Moves.TOXIC_NIP, Moves.SOOTHE)),
	CINDER(37, "Cinder", 445, 65, 23, 34, ElementType.FIRE, EnemyType.VOLCANO_TOAD, Arrays.asList(
			Moves.INFERNO, Moves.FLAME_BITE, Moves.KINDLE)),
	FINN(39, "Finn", 460, 67, 24, 35, ElementType.WATER, EnemyType.TEMPEST_EEL, Arrays.asList(
			Moves.TIDAL_CRASH, Moves.SHOCK_BITE, Moves.SOAK)),
	RAINA(46, "Raina", 513, 75, 25, 36, ElementType.WATER, EnemyType.TIDE_HOUND, Arrays.asList(
			Moves.RIPTIDE, Moves.TIDAL_CRASH, Moves.SOOTHE, Moves.SOAK)),
	ZENITH(40, "Zenith", 720, 76, 26, 37, ElementType.ICE, EnemyType.POLAR_TITAN, Arrays.asList(
			Moves.AVALANCHE, Moves.HYPER_FANG, Moves.INFERNO, Moves.ICE_ARMOR));

	private final int roomId;
	private final String displayName;
	private final int maximumHealth;
	private final int attackPower;
	private final int defense;
	private final int level;
	private final ElementType elementType;
	private final EnemyType spriteType;
	private final List<Move> moves;

	TrainerType(int roomId, String displayName, int maximumHealth, int attackPower, int defense, int level,
			ElementType elementType, EnemyType spriteType, List<Move> moves) {
		this.roomId = roomId;
		this.displayName = displayName;
		this.maximumHealth = maximumHealth;
		this.attackPower = attackPower;
		this.defense = defense;
		this.level = level;
		this.elementType = elementType;
		this.spriteType = spriteType;
		this.moves = moves;
	}

	public Combatant newCombatant() {
		Combatant combatant = new Combatant(displayName, maximumHealth, attackPower, defense, level);
		combatant.setElementType(elementType);
		combatant.setMoves(moves);
		return combatant;
	}

	public EnemyType getSpriteType() {
		return spriteType;
	}

	/** Returns the trainer guarding the corridor room with this id, or null if it isn't a trainer room. */
	public static TrainerType forRoomId(int roomId) {
		for (TrainerType trainer : values())
			if (trainer.roomId == roomId)
				return trainer;
		return null;
	}

	/** Word of what beating this trainer opened up, or null if it opened nothing. */
	public String getVictoryText() {
		switch (this) {
		case CHAMPION:
			return "You are the Valley Champion! The north gate of the Outpost is open. Beyond it lies Route 5 and the coast!";
		case MARINA:
			return "Marina: You've got salt in your veins! Route 5 is open to you. Follow it north to Los Astros.";
		case NOVA:
			return "Nova: What a show! The road up to Grapevine Pass is open now. Take a jacket.";
		case BRUME:
			return "Brume: You saw right through the fog. The Golden Span is open. Go north, to the redwoods.";
		case DASH:
			return "Dash: You left me standing! The gate to Willow Farms is open. Roseport is just past it.";
		case BRIAR:
			return "Briar: Ouch! I'm the one who got pricked. Evergreen Road is open, all the way to Rainspire.";
		case RAINA:
			return "Raina: The sun came out for you! The Spire is unlocked. The Coast Champion is waiting at the top.";
		default:
			return null;
		}
	}

	public static boolean isFinalTrainerRoom(int roomId) {
		return forRoomId(roomId) == ZENITH;
	}
}
