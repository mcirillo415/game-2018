package com.d3games.engine.map;

import com.d3games.engine.GameManager;
import com.d3games.engine.item.Reward;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.sound.SoundPlayer;

public class ItemPickup extends Space {
	private final Reward reward;

	public ItemPickup(String kind, int amount) {
		super();
		reward = new Reward(kind, amount);
	}

	@Override
	public Unit approach() {
		super.approach();

		reward.give();
		SoundPlayer.play(SoundEffect.ITEM_PICKUP);
		GameManager.getInstance().triggerMessage("Found " + reward.describe() + "!");
		GameManager.getInstance().recordPickupCollected(map.getId(), xLoc, yLoc);

		Space collectedTile = new Space();
		collectedTile.setStyle(getStyle());
		map.replace(collectedTile, xLoc, yLoc);
		return collectedTile;
	}

	/** The name of the key lying here, or null if this is something else. */
	public String getKeyName() {
		return reward.getKeyName();
	}
}
