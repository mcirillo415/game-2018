package com.d3games.gameui.editor;

import java.awt.Image;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.ImageIcon;

import com.d3games.engine.editor.EditorCell;
import com.d3games.engine.editor.EditorCell.CharacterType;
import com.d3games.gameui.TileArt;

/** Loads the same sprite PNGs the live game uses (via com.d3games.gameui's resources), so the editor renders identically. */
public class EditorSprites {

	private static final Map<CharacterType, Image> CHARACTER_IMAGES = new EnumMap<>(CharacterType.class);

	static {
		CHARACTER_IMAGES.put(CharacterType.NPC, load("/com/d3games/gameui/characters/npc/dog.png"));
		CHARACTER_IMAGES.put(CharacterType.SHOP, load("/com/d3games/gameui/characters/npc/shopkeeper.png"));
		CHARACTER_IMAGES.put(CharacterType.DIALOGUE, load("/com/d3games/gameui/characters/npc/villager.png"));
		CHARACTER_IMAGES.put(CharacterType.QUEST, load("/com/d3games/gameui/characters/npc/villager.png"));
		CHARACTER_IMAGES.put(CharacterType.TRANSIT, load("/com/d3games/gameui/characters/npc/conductor.png"));
		CHARACTER_IMAGES.put(CharacterType.BOULDER, load("/com/d3games/gameui/characters/boulder.png"));
		CHARACTER_IMAGES.put(CharacterType.HEALER, load("/com/d3games/gameui/characters/npc/healer.png"));
		CHARACTER_IMAGES.put(CharacterType.PLAYER_START, load("/com/d3games/gameui/characters/player/playerFront.png"));
	}

	private EditorSprites() {
	}

	private static Image load(String resourcePath) {
		URL url = EditorSprites.class.getResource(resourcePath);
		if (url == null)
			return null;
		return new ImageIcon(url).getImage();
	}

	/** The picture on top of a cell's ground, or null for bare ground. */
	public static Image getTileImage(EditorCell cell, String theme, int x, int y) {
		if (cell.getStyle() != null)
			return TileArt.image("gate".equals(cell.getStyle()) ? "gate_open" : cell.getStyle(), x, y, 0);
		switch (cell.getGroundType()) {
		case OBSTACLE:
			return TileArt.image("brick", x, y, 0);
		case WILD_GRASS:
			return TileArt.image(TileArt.wildGrassStyle(theme), x, y, 0);
		case ITEM_PICKUP:
			return TileArt.image("itemPickup", x, y, 0);
		case DOOR:
			return TileArt.image("door", x, y, 0);
		case TELEPORTER:
			return TileArt.image(TileArt.TELEPORTER, x, y, 0);
		case LEDGE:
			return TileArt.image(TileArt.ledgeStyle(cell.getLedgeDirection()), x, y, 0);
		case HAZARD:
			return TileArt.image(TileArt.HAZARD, x, y, 0);
		default:
			return null;
		}
	}

	public static Image getCharacterImage(CharacterType characterType) {
		return CHARACTER_IMAGES.get(characterType);
	}
}
