package com.d3games.engine.map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameMap {
	private int id;
	private int size = 0;
	private int width = 0;
	private int height = 0;
	private Unit[][] map;
	String worldName;
	private String roomName;
	private String theme;
	private final List<Boulder> boulders = new ArrayList<Boulder>();

	public GameMap(int id, int x, int y) {
		this.id = id;
		map = new Unit[x][y];
		width = x;
		height = y;
	}

	public GameMap(String worldName, int id, int x, int y) {
		this.worldName=worldName;
		this.id = id;
		map = new Unit[x][y];
		width = x;
		height = y;
	}

	public int getId() {
		return id;
	}

	public String getWorldName() {
		return worldName;
	}

	public String getRoomName() {
		return roomName;
	}

	public void setRoomName(String roomName) {
		this.roomName = roomName;
	}

	/** The room's name as players see it, e.g. "Port Solmar" for port_solmar. */
	public String getDisplayName() {
		if (roomName == null)
			return "Map " + id;
		StringBuilder name = new StringBuilder();
		for (String word : roomName.split("_"))
			name.append(name.length() > 0 ? " " : "").append(word.substring(0, 1).toUpperCase()).append(word.substring(1));
		return name.toString();
	}

	/** The room's setting, e.g. "snow", which decides its base ground; null for the default. */
	public String getTheme() {
		return theme;
	}

	/** Buildings, as opposed to the open air and caves. */
	public boolean isIndoors() {
		return "wood".equals(theme) || "stone".equals(theme);
	}

	public void setTheme(String theme) {
		this.theme = theme;
	}

	public void add(Unit unit, int x, int y) {
		if (map[x][y] != null)
			throw new InvalidMapSetupException();
		map[x][y] = unit;
		unit.setLocation(this, x, y);
		size++;
	}

	public void replace(Unit unit, int x, int y) {
		map[x][y] = unit;
		unit.setLocation(this, x, y);
	}

	void addBoulder(Boulder boulder) {
		boulders.add(boulder);
	}

	public List<Boulder> getBoulders() {
		return Collections.unmodifiableList(boulders);
	}

	/** Puts every boulder back where it started. */
	public void resetBoulders() {
		for (Boulder boulder : boulders)
			boulder.lift();
		for (Boulder boulder : boulders)
			boulder.placeAt(boulder.getHome());
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}

	public int size() {
		return size;
	}

	public int maxSize() {
		return width * height;
	}

	public Unit get(int x, int y) {
		if (x < 0 || y < 0 || x >= width || y >= height)
			return null;
		return map[x][y];
	}

}
