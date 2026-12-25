package com.d3games.engine.map;

import com.d3games.engine.GameManager;
import com.d3games.engine.InvalidMoveException;
import com.d3games.engine.item.Reward;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.sound.SoundPlayer;

public abstract class Unit {
	protected GameMap map;
	protected int xLoc;
	protected int yLoc;
	private Player character;
	private String style;
	private Reward hiddenItem;
	private String signText;

	public Unit() {
	}

	public void setLocation(GameMap map, int x, int y) {
		this.map = map;
		xLoc = x;
		yLoc = y;
	}

	public int getX() {
		return xLoc;
	}

	public int getY() {
		return yLoc;
	}

	public GameMap getMap() {
		return map;
	}

	/** Which picture the UI should draw for this tile, e.g. "path" or "tree"; null for the default. */
	public String getStyle() {
		return style;
	}

	public void setStyle(String style) {
		this.style = style;
	}

	/** What is written here, for signs; it is read out instead of the scenery's usual description. */
	public void setSignText(String signText) {
		this.signText = signText;
	}

	/** Hides something here for the player to find by interacting with the tile. */
	public void setHiddenItem(Reward hiddenItem) {
		this.hiddenItem = hiddenItem;
	}

	/** Whether there is something hidden here that hasn't been found yet. */
	public boolean hasHiddenItem() {
		return hiddenItem != null && !GameManager.getInstance().isPickupCollected(map.getId(), xLoc, yLoc);
	}

	private String takeHiddenItem() {
		if (!hasHiddenItem())
			return "";
		hiddenItem.give();
		GameManager.getInstance().recordPickupCollected(map.getId(), xLoc, yLoc);
		SoundPlayer.play(SoundEffect.ITEM_PICKUP);
		return "You found " + hiddenItem.describe() + " hidden here!";
	}

	public Unit getAdjacent(Direction dir) throws InvalidMoveException {
		switch (dir) {
		case UP:
			return getAdjacent(xLoc, yLoc - 1);
		case DOWN:
			return getAdjacent(xLoc, yLoc + 1);
		case RIGHT:
			return getAdjacent(xLoc + 1, yLoc);
		case LEFT:
			return getAdjacent(xLoc - 1, yLoc);
		default:
			return this;
		}
	}

	private Unit getAdjacent(int x, int y) {
		if (map == null || map.get(x, y) == null)
			throw new InvalidMoveException();
		return map.get(x, y);
	}

	public Unit approach() {
		if (character != null)
			throw new InvalidMoveException();
		return this;
	}

	/** Walking onto this tile in a direction, first pushing along any boulder standing on it. */
	public Unit approach(Direction heading) {
		if (character instanceof Boulder)
			((Boulder) character).push(heading);
		return approach();
	}

	public void leave() {
		character = null;
	}

	public void enter(Player newComer) {
		character = newComer;
	}

	public boolean hasCharacter() {
		return character != null;
	}

	public Player getCharacter() {
		return character;
	}

	public String prompt() {
		if (character != null)
			return character.prompt();
		if (signText != null)
			return signText;
		return (WorldObject.interact(this) + " " + takeHiddenItem()).trim();
	}
}