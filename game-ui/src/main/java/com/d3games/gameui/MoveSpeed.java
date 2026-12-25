package com.d3games.gameui;

/** How the player is getting around, and how long each tile takes that way. */
public enum MoveSpeed {
	WALK(170),
	RUN(110),
	BIKE(75);

	private final int millisPerTile;

	MoveSpeed(int millisPerTile) {
		this.millisPerTile = millisPerTile;
	}

	public int getMillisPerTile() {
		return millisPerTile;
	}
}
