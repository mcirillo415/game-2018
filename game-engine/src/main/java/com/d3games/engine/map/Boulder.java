package com.d3games.engine.map;

import com.d3games.engine.InvalidMoveException;

/**
 * A rock the player can push. It stands on a tile the way a character does, and rolls only onto
 * plain, empty ground, never right beside a door where it could shut the player in. Coming back into the room puts it back where it started, so a puzzle can't be
 * spoiled for good.
 */
public class Boulder extends NPC {
	private final Unit home;

	public Boulder(Unit pos) {
		super(pos, false);
		home = pos;
		pos.getMap().addBoulder(this);
	}

	public Unit getHome() {
		return home;
	}

	public Unit getPos() {
		return pos;
	}

	/** Rolls one tile, or refuses if something is in the way. */
	void push(Direction direction) {
		Unit next = pos.getAdjacent(direction);
		if (!canRollOnto(next) || !placeAt(next))
			throw new InvalidMoveException("The boulder won't budge that way.");
	}

	/** Whether a kind of tile lets boulders roll onto it, whoever may be standing there. */
	static boolean canRollOnto(Unit tile) {
		if (tile.getClass() != Space.class)
			return false;
		for (Direction direction : Direction.values()) {
			try {
				if (tile.getAdjacent(direction) instanceof Door)
					return false;
			} catch (InvalidMoveException edgeOfRoom) {
				// nothing there to block
			}
		}
		return true;
	}

	/** Takes the boulder off the map for a moment, so others can be moved around first. */
	public void lift() {
		if (pos.getCharacter() == this)
			pos.leave();
	}

	/** Puts the boulder on a tile if it can rest there. */
	public boolean placeAt(Unit tile) {
		if (tile == null || tile.getClass() != Space.class || tile.hasCharacter())
			return false;
		setPos(tile);
		return true;
	}

	@Override
	public String prompt() {
		return "It's a big round boulder. It looks like you could push it.";
	}
}
