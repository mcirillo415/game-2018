package com.d3games.engine.map;

import com.d3games.engine.InvalidMoveException;

/** A drop that can only be hopped over one way, landing on the tile beyond it. */
public class Ledge extends Space {
	private final Direction direction;

	public Ledge(Direction direction) {
		this.direction = direction;
	}

	public Direction getDirection() {
		return direction;
	}

	@Override
	public Unit approach() {
		throw new InvalidMoveException();
	}

	@Override
	public Unit approach(Direction heading) {
		if (heading != direction)
			throw new InvalidMoveException("It's too steep to climb from this side.");
		return getAdjacent(direction).approach();
	}

	@Override
	public String prompt() {
		return "It's a ledge. You could hop down, but not back up.";
	}
}
