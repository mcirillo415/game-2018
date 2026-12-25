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
	private static final String ROAD = "road";
	private static final Map<String, Color> EDGE_COLORS = new HashMap<>();
	static {
		EDGE_COLORS.put("water", new Color(0xBFE3F7));
		EDGE_COLORS.put("lava", new Color(0x7E2A12));
		EDGE_COLORS.put(PATH, new Color(0xA98650));
		EDGE_COLORS.put(ROAD, new Color(0xD8D4CC));
	}
	private static final int GROUND_VARIANTS = 3;
	private static final int ANIMATION_FRAMES = 2;
	private static final int ANIMATION_FRAME_MILLIS = 700;

	private static final Map<String, Image> IMAGES = new HashMap<>();

	private TileArt() {
	}

	/** Draws one tile of the map; a tile with nothing there continues the room's surroundings. */
	static void paint(Graphics2D g, GameMap map, int tileX, int tileY, int x, int y, int size, long now) {
		Unit unit = map.get(tileX, tileY);
		String style = unit != null ? styleOf(unit) : surroundings(map, tileX, tileY);
		if (unit == null && style == null)
			return;
		g.drawImage(ground(map.getTheme(), tileX, tileY), x, y, size, size, null);
		if (style == null)
			return;
		if (GATE.equals(style)) {
			g.drawImage(image(isRoad(map, tileX, tileY) ? ROAD : PATH, tileX, tileY, now), x, y, size, size, null);
			style = ((Door) unit).isLocked() ? "gate_locked" : "gate_open";
		}
		g.drawImage(image(style, tileX, tileY, now), x, y, size, size, null);
		if (EDGE_COLORS.containsKey(family(style)) && !isBuiltOnWater(style))
			paintEdges(g, map, style, tileX, tileY, x, y, size);
	}

	/** The bare ground of a themed room. */
	public static Image ground(String theme, int tileX, int tileY) {
		return image(theme != null ? theme : DEFAULT_THEME, tileX, tileY, 0);
	}

	/** The picture for a style, or null if there is no such picture. */
	public static Image image(String style, int tileX, int tileY, long now) {
		if (isLiquid(style) || TELEPORTER.equals(style) || "waterfall".equals(style))
			return load(style + "_" + now / ANIMATION_FRAME_MILLIS % ANIMATION_FRAMES);
		Image single = load(style);
		return single != null ? single
				: load(style + "_" + Math.floorMod(tileX * 7 + tileY * 13 + tileX * tileY, GROUND_VARIANTS));
	}

	/** The tall grass that suits a room's theme. */
	public static String wildGrassStyle(String theme) {
		if ("snow".equals(theme) || "ice".equals(theme))
			return "tall_grass_snow";
		if ("sand".equals(theme) || "beach".equals(theme) || "hills".equals(theme))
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

	/** Beyond the edge of a room, whatever nature is at the edge carries on: the sea, a forest, a cliff. */
	private static String surroundings(GameMap map, int tileX, int tileY) {
		Unit edge = map.get(Math.max(0, Math.min(map.getWidth() - 1, tileX)),
				Math.max(0, Math.min(map.getHeight() - 1, tileY)));
		String style = edge instanceof Obstacle ? edge.getStyle() : null;
		boolean carriesOn = style != null
				&& (isLiquid(style) || style.startsWith("tree") || style.startsWith("rock") || "redwood".equals(style));
		return carriesOn ? style : surroundings(map.getTheme());
	}

	/** What a room's theme alone says lies beyond it: more forest, more rocks; nothing around an interior. */
	private static String surroundings(String theme) {
		if (theme == null)
			return null;
		switch (theme) {
		case "grass":
		case "city":
			return "tree";
		case "forest":
			return "tree_dark";
		case "snow":
			return "tree_snow";
		case "ash":
			return "rock_ash";
		case "sand":
		case "beach":
		case "hills":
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

	/** Outlines a path, road or pool where it meets something else, so runs of tiles read as one shape. */
	private static void paintEdges(Graphics2D g, GameMap map, String style, int tileX, int tileY, int x, int y,
			int size) {
		int edge = size / 12;
		String family = family(style);
		g.setColor(EDGE_COLORS.get(family));
		if (!joins(map.get(tileX, tileY - 1), family))
			g.fillRect(x, y, size, edge);
		if (!joins(map.get(tileX, tileY + 1), family))
			g.fillRect(x, y + size - edge, size, edge);
		if (!joins(map.get(tileX - 1, tileY), family))
			g.fillRect(x, y, edge, size);
		if (!joins(map.get(tileX + 1, tileY), family))
			g.fillRect(x + size - edge, y, edge, size);
	}

	private static boolean joins(Unit neighbour, String family) {
		if (neighbour == null)
			return true; // carries on beyond the edge of the room
		return neighbour instanceof Door || "bridge".equals(neighbour.getStyle())
				|| neighbour.getStyle() != null && family.equals(family(neighbour.getStyle()));
	}

	/** Styles that run together without an edge between them: lane markings are still road. */
	private static String family(String style) {
		if (style.startsWith(ROAD) || "crosswalk".equals(style))
			return ROAD;
		return isBuiltOnWater(style) ? "water" : style;
	}

	private static boolean isBuiltOnWater(String style) {
		return "boat".equals(style) || "waterfall".equals(style) || "span_rail".equals(style)
				|| "span_tower".equals(style);
	}

	/** Whether the tile a gate at the edge of a room opens onto is road. */
	private static boolean isRoad(GameMap map, int tileX, int tileY) {
		for (Direction direction : Direction.values()) {
			int dx = direction == Direction.LEFT ? -1 : direction == Direction.RIGHT ? 1 : 0;
			int dy = direction == Direction.UP ? -1 : direction == Direction.DOWN ? 1 : 0;
			Unit next = map.get(tileX + dx, tileY + dy);
			if (next != null && next.getStyle() != null && ROAD.equals(family(next.getStyle())))
				return true;
		}
		return false;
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
