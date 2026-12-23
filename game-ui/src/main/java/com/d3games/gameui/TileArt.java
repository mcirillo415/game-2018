package com.d3games.gameui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import com.d3games.engine.map.Direction;
import com.d3games.engine.map.Door;
import com.d3games.engine.map.GameMap;
import com.d3games.engine.map.HazardTile;
import com.d3games.engine.map.ItemPickup;
import com.d3games.engine.map.Ledge;
import com.d3games.engine.map.Obstacle;
import com.d3games.engine.map.Teleporter;
import com.d3games.engine.map.Unit;
import com.d3games.engine.map.WildGrass;
import com.d3games.toolkit.sprite.SimpleImage;

/**
 * Draws map tiles. Each is the room theme's ground with the tile's own picture on top, where a
 * tile's style names a file in the tiles folder. Styles with numbered files (water_0, water_1) are
 * either animated or, for ground, varied from tile to tile.
 */
public final class TileArt {
	private static final String DEFAULT_THEME = "grass";
	private static final String GATE = "gate";
	private static final String PATH = "path";
	public static final String TELEPORTER = "teleporter";
	public static final String HAZARD = "thorns";
	private static final int GROUND_VARIANTS = 3;
	private static final int ANIMATION_FRAMES = 2;
	private static final int ANIMATION_FRAME_MILLIS = 700;

	private static final Map<String, Image> IMAGES = new HashMap<>();

	private TileArt() {
	}

	/** Draws one tile of the map; a tile with nothing there continues the room's surroundings. */
	static void paint(Graphics2D g, GameMap map, int tileX, int tileY, int x, int y, int size, long now) {
		Unit unit = map.get(tileX, tileY);
		String style = unit != null ? styleOf(unit) : surroundings(map.getTheme());
		if (unit == null && style == null)
			return;
		g.drawImage(ground(map.getTheme(), tileX, tileY), x, y, size, size, null);
		if (style == null)
			return;
		if (GATE.equals(style)) {
			g.drawImage(image(PATH, tileX, tileY, now), x, y, size, size, null);
			style = ((Door) unit).isLocked() ? "gate_locked" : "gate_open";
		}
		g.drawImage(image(style, tileX, tileY, now), x, y, size, size, null);
		if (isLiquid(style) || PATH.equals(style))
			paintEdges(g, map, style, tileX, tileY, x, y, size);
	}

	/** The bare ground of a themed room. */
	public static Image ground(String theme, int tileX, int tileY) {
		return image(theme != null ? theme : DEFAULT_THEME, tileX, tileY, 0);
	}

	/** The picture for a style, or null if there is no such picture. */
	public static Image image(String style, int tileX, int tileY, long now) {
		if (isLiquid(style) || TELEPORTER.equals(style))
			return load(style + "_" + now / ANIMATION_FRAME_MILLIS % ANIMATION_FRAMES);
		Image single = load(style);
		return single != null ? single
				: load(style + "_" + Math.floorMod(tileX * 7 + tileY * 13 + tileX * tileY, GROUND_VARIANTS));
	}

	/** The tall grass that suits a room's theme. */
	public static String wildGrassStyle(String theme) {
		if ("snow".equals(theme) || "ice".equals(theme))
			return "tall_grass_snow";
		if ("sand".equals(theme))
			return "tall_grass_dry";
		return "ash".equals(theme) ? "tall_grass_ash" : "tall_grass";
	}

	/** The picture of a ledge that drops away in the given direction. */
	public static String ledgeStyle(Direction direction) {
		return "ledge_" + direction.name().toLowerCase();
	}

	private static String styleOf(Unit unit) {
		if (unit.getStyle() != null)
			return unit.getStyle();
		if (unit instanceof WildGrass)
			return wildGrassStyle(unit.getMap().getTheme());
		if (unit instanceof ItemPickup)
			return "itemPickup";
		if (unit instanceof Door)
			return "door";
		if (unit instanceof Teleporter)
			return TELEPORTER;
		if (unit instanceof Ledge)
			return ledgeStyle(((Ledge) unit).getDirection());
		if (unit instanceof HazardTile)
			return HAZARD;
		return unit instanceof Obstacle ? "brick" : null;
	}

	/** What lies beyond the edge of a room: more forest, more rocks; nothing around an interior. */
	private static String surroundings(String theme) {
		if (theme == null)
			return null;
		switch (theme) {
		case "grass":
			return "tree";
		case "forest":
			return "tree_dark";
		case "snow":
			return "tree_snow";
		case "ash":
			return "rock_ash";
		case "sand":
			return "rock_sand";
		case "ice":
			return "rock_ice";
		default:
			return null;
		}
	}

	private static boolean isLiquid(String style) {
		return "water".equals(style) || "lava".equals(style);
	}

	/** Outlines a path or pool where it meets something else, so runs of tiles read as one shape. */
	private static void paintEdges(Graphics2D g, GameMap map, String style, int tileX, int tileY, int x, int y,
			int size) {
		int edge = size / 12;
		g.setColor("water".equals(style) ? new Color(0xBFE3F7) : "lava".equals(style) ? new Color(0x7E2A12)
				: new Color(0xA98650));
		if (!joins(map.get(tileX, tileY - 1), style))
			g.fillRect(x, y, size, edge);
		if (!joins(map.get(tileX, tileY + 1), style))
			g.fillRect(x, y + size - edge, size, edge);
		if (!joins(map.get(tileX - 1, tileY), style))
			g.fillRect(x, y, edge, size);
		if (!joins(map.get(tileX + 1, tileY), style))
			g.fillRect(x + size - edge, y, edge, size);
	}

	private static boolean joins(Unit neighbour, String style) {
		return neighbour != null && (style.equals(neighbour.getStyle()) || neighbour instanceof Door
				|| "bridge".equals(neighbour.getStyle()));
	}

	private static Image load(String name) {
		if (!IMAGES.containsKey(name)) {
			URL url = TileArt.class.getResource("tiles/" + name + ".png");
			if (url == null)
				url = TileArt.class.getResource(name + ".png");
			IMAGES.put(name, url != null ? new SimpleImage(url).getImage() : null);
		}
		return IMAGES.get(name);
	}
}
