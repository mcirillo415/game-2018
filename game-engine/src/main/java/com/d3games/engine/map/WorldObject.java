package com.d3games.engine.map;

import java.util.HashMap;
import java.util.Map;

import com.d3games.engine.GameManager;
import com.d3games.engine.menu.StorageMenu;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.sound.SoundPlayer;

/**
 * What the player finds on interacting with a piece of scenery: a description, and for some objects
 * an action too. Objects are matched to map tiles by tile style, so every bed in the world shares
 * one entry here.
 */
public final class WorldObject {

	/** Something an object does when interacted with. */
	@FunctionalInterface
	public interface Action {
		/** Does it, and returns text to show after the object's description; "" for none. */
		String perform(Unit tile);
	}

	private static final String[] TIPS = {
			"Fire melts Ice, and Water puts out Fire.",
			"A weakened creature is much easier to catch.",
			"Strong moves hurt the one using them, too.",
			"Everyone in the party learns a little from each victory, even those who didn't fight.",
			"Many dogs change form once they are strong enough.",
			"Raised attack and defense only last until the battle ends.",
			"Not everything lying around is junk. Take a closer look at plants and bushes!",
			"Moves can be swapped at any time outside battle. Look under Party." };

	private static final Map<String, WorldObject> BY_STYLE = new HashMap<String, WorldObject>();
	static {
		// Things that do something
		add("bed", "It's a bed! It looks comfy.", WorldObject::sleep);
		add("storage_box", "It's a storage box for creatures.", WorldObject::openStorage);
		add("bookshelf", "It's a bookshelf. You open a book...", WorldObject::readTip);

		// Furniture and buildings
		add("table", "It's a sturdy wooden table.");
		add("plant", "It's a potted plant. Someone waters it every day.");
		add("house_window", "It's a window. You can't quite see inside.");
		add("shop_sign", "The sign reads: \"SHOP\".");
		add("pillar", "It's a tall stone pillar.");
		add("brazier", "It's a brazier. The fire is burning brightly.");

		// Nature
		add("thorns", "They're sharp thorns. Walking through them would hurt!");
		add("hot_coals", "The ground is glowing hot. Walking on it would hurt!");
		add("flowers", "They're pretty flowers. They smell sweet!");
		add("bush", "It's a leafy bush.");
		add("cactus", "It's a cactus. Better not touch it!");
		add("tree", "It's a tall tree.");
		add("tree_dark", "It's a gnarled old tree. It blocks out the light.");
		add("tree_snow", "It's a tree, heavy with snow.");
		add("rock", "It's a big rock. It won't budge.");
		add("rock_ash", "It's a scorched rock. It's still warm.");
		add("rock_sand", "It's a rock, worn smooth by the sand.");
		add("rock_ice", "It's a rock covered in ice. It's freezing!");
		add("water", "The water is clear and cool.");
		add("lava", "It's bubbling lava! Stay back!");
	}

	private final String description;
	private final Action action;

	private WorldObject(String description, Action action) {
		this.description = description;
		this.action = action;
	}

	private static void add(String style, String description) {
		add(style, description, tile -> "");
	}

	private static void add(String style, String description, Action action) {
		BY_STYLE.put(style, new WorldObject(description, action));
	}

	/** Interacts with whatever object is on the tile, returning the text to show; "" if there is none. */
	static String interact(Unit tile) {
		WorldObject object = BY_STYLE.get(tile.getStyle());
		if (object == null)
			return "";
		String result = object.action.perform(tile);
		return result.isEmpty() ? object.description : object.description + " " + result;
	}

	private static String openStorage(Unit tile) {
		GameManager.getInstance().triggerMenu(new StorageMenu());
		return "";
	}

	private static String readTip(Unit tile) {
		return "\"" + TIPS[(int) (Math.random() * TIPS.length)] + "\"";
	}

	private static String sleep(Unit tile) {
		GameManager.getInstance().getParty().healAll();
		SoundPlayer.play(SoundEffect.REST);
		return "You take a nap... Your party is fully healed!";
	}
}
