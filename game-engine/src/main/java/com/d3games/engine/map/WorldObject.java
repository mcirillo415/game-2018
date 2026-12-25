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

		// The coast
		add("palm", "It's a palm tree, swaying in the sea breeze.");
		add("redwood", "It's a giant redwood. You can't even see the top!");
		add("lamp", "It's a street lamp.");
		add("bench", "It's a bench. A good spot to watch people go by.");
		add("fountain", "It's a fountain. The bottom glitters with wishes.");
		add("letter_a", "It's one of the huge hillside letters. Together they spell ASTROS.");
		add("letter_s", "It's one of the huge hillside letters. Together they spell ASTROS.");
		add("letter_t", "It's one of the huge hillside letters. Together they spell ASTROS.");
		add("letter_r", "It's one of the huge hillside letters. Together they spell ASTROS.");
		add("letter_o", "It's one of the huge hillside letters. Together they spell ASTROS.");
		add("dome", "It's the observatory dome. The stars must look great from up here.");
		add("boat", "It's a boat, bobbing on the water.");
		add("container", "It's a shipping container. It smells of faraway places.");
		add("umbrella", "It's a beach umbrella.");
		add("surfboard", "It's a surfboard, waxed and ready.");
		add("sandcastle", "It's a sandcastle. Someone worked hard on this!");
		add("ferris_0", "It's a Ferris wheel! The lights blink on and off.");
		add("ferris_1", "It's a Ferris wheel! The lights blink on and off.");
		add("ferris_2", "It's a Ferris wheel! The lights blink on and off.");
		add("ferris_3", "It's a Ferris wheel! The lights blink on and off.");
		add("camera", "It's a film camera. Try not to walk into the shot.");
		add("cable_car", "Ding ding! It's a cable car, climbing the hill.");
		add("food_cart", "It's a food cart. It smells delicious!");
		add("roses", "They're roses, in full bloom. Mind the thorns.");
		add("crops", "Neat green rows. Harvest isn't far off.");
		add("corn", "The corn is taller than you are.");
		add("grapes", "It's a grapevine, heavy with fruit.");
		add("pumpkin", "It's a big orange pumpkin.");
		add("hay", "It's a bale of hay.");
		add("scarecrow", "It's a scarecrow. The sparrows don't seem to mind it.");
		add("fence", "It's a wooden fence.");
		add("barn", "It's a big red barn. Something inside goes \"moo\".");
		add("barn_roof", "It's a big red barn. Something inside goes \"moo\".");
		add("span_tower", "It's one of the great red towers of the Golden Span.");
		add("span_rail", "The bridge's red railing. It's a long way down!");
		add("waterfall", "Water thunders down the cliff.");
		add("bus_left", "It's the Route 5 bus.");
		add("bus_right", "It's the Route 5 bus.");
		add("train_front", "It's the Coast Express. It looks fast!");
		add("train_car", "It's the Coast Express. It looks fast!");
		add("rail", "They're railway tracks. Stand back!");
		add("needle_spike", "It's the Spire. Its top is lost in the clouds.");
		add("needle_left", "It's the Spire. Its top is lost in the clouds.");
		add("needle_mid", "It's the Spire. Its top is lost in the clouds.");
		add("needle_right", "It's the Spire. Its top is lost in the clouds.");
		add("needle_leg", "It's the Spire. Its top is lost in the clouds.");
		add("snowman", "It's a snowman. Its smile is a little crooked.");
		add("coffee", "It's a coffee stand. Rainspire runs on this stuff.");
		add("fish_stall", "It's a fish stall. Watch out for flying fish!");
		add("tower_blue_top", "It's a tall city building.");
		add("tower_tan_top", "It's a tall city building.");
		add("tower_brick_top", "It's a tall city building.");
		add("tower_grey_top", "It's a tall city building.");
		add("sign_inn", "The sign shows a bed. Everyone is welcome to rest here.");
		add("sign_gym", "The sign shows a paw. A city leader trains here!");
		add("sign_station", "The sign reads: \"STATION\". Talk to the conductor to ride.");
		add("sign_train", "The sign reads: \"COAST EXPRESS. All city stops.\"");
		add("sign_bus", "It's a bus stop. Talk to the driver to ride.");
		add("tower_blue", "It's a tall city building.");
		add("tower_tan", "It's a tall city building.");
		add("tower_brick", "It's a tall city building.");
		add("tower_grey", "It's a tall city building.");
		add("lady_pink", "It's a pretty painted house.");
		add("lady_mint", "It's a pretty painted house.");
		add("lady_blue", "It's a pretty painted house.");
		add("cabin", "It's a snug log cabin.");
		add("cabin_window", "It's a snug log cabin.");
		add("driftwood", "It's driftwood, bleached by the sun.");
		add("stage_light", "It's a stage light. It's very, very bright.");
		add("counter", "It's a shop counter.");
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
