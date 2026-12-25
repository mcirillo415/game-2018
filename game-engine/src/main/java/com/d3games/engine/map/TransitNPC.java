package com.d3games.engine.map;

import java.util.ArrayList;
import java.util.List;

import com.d3games.engine.GameManager;
import com.d3games.engine.menu.TravelMenu;

/** A bus driver or train conductor, who takes the player to any stop on the line they have been to. */
public class TransitNPC extends NPC {
	private final TransitLine line;
	private final int arrivalX;
	private final int arrivalY;

	/** @param arrivalX where in this room passengers get off, with arrivalY */
	public TransitNPC(Unit pos, TransitLine line, int arrivalX, int arrivalY) {
		super(pos, false);
		this.line = line;
		this.arrivalX = arrivalX;
		this.arrivalY = arrivalY;
	}

	public TransitLine getLine() {
		return line;
	}

	/** The tile passengers get off at. */
	public Unit getArrival() {
		return getMap().get(arrivalX, arrivalY);
	}

	/** Every stop of a line, in the order it is ridden, which is the order of the rooms. */
	public static List<TransitNPC> stopsOf(TransitLine line) {
		List<TransitNPC> stops = new ArrayList<TransitNPC>();
		for (GameMap map : GameManager.getInstance().getAll())
			for (int x = 0; x < map.getWidth(); x++)
				for (int y = 0; y < map.getHeight(); y++) {
					Unit unit = map.get(x, y);
					if (unit != null && unit.getCharacter() instanceof TransitNPC
							&& ((TransitNPC) unit.getCharacter()).line == line)
						stops.add((TransitNPC) unit.getCharacter());
				}
		return stops;
	}

	@Override
	public String prompt() {
		TravelMenu menu = new TravelMenu(this);
		if (!menu.hasDestinations())
			return "The " + line.getDisplayName().toLowerCase()
					+ " can take you back to any stop you have been to. You haven't found another one yet.";
		GameManager.getInstance().triggerMenu(menu);
		return "All aboard! Where would you like to go?";
	}
}
