package com.d3games.engine.map;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Evolution;
import com.d3games.engine.item.Inventory;
import com.d3games.engine.item.ItemType;
import com.d3games.engine.item.Reward;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.sound.SoundPlayer;

/**
 * A villager with a request: either to be brought some items, which they keep, or to be shown a
 * certain creature in the party. They explain it first, and pay the reward when talked to again.
 */
public class QuestNPC extends DialogueNPC {
	private final String wanted;
	private final int wantedAmount;
	private final Reward reward;
	private boolean explained;

	/** @param wanted an {@link ItemType} name such as "POTION", or a creature's name such as "Ice Dog" */
	public QuestNPC(Unit pos, String wanted, int wantedAmount, Reward reward, String request) {
		super(pos, request);
		this.wanted = wanted;
		this.wantedAmount = wantedAmount;
		this.reward = reward;
	}

	@Override
	public String prompt() {
		GameManager game = GameManager.getInstance();
		int mapId = pos.getMap().getId();
		if (game.isPickupCollected(mapId, pos.getX(), pos.getY()))
			return "Thanks again for your help!";
		if (!explained || !isSatisfied()) {
			explained = true;
			return super.prompt();
		}
		ItemType item = wantedItem();
		if (item != null)
			for (int i = 0; i < wantedAmount; i++)
				game.getInventory().use(item);
		reward.give();
		game.recordPickupCollected(mapId, pos.getX(), pos.getY());
		SoundPlayer.play(SoundEffect.ITEM_PICKUP);
		return (item != null ? "That's just what I needed!" : "Wow, a real " + wanted + "!")
				+ " Thank you! Please take " + reward.describe() + ".";
	}

	private boolean isSatisfied() {
		ItemType item = wantedItem();
		Inventory inventory = GameManager.getInstance().getInventory();
		if (item != null)
			return inventory.getCount(item) >= wantedAmount;
		Evolution evolved = Evolution.of(wanted); // raising the creature doesn't spoil the quest
		for (Combatant member : GameManager.getInstance().getParty().getMembers())
			if (member.getName().equals(wanted) || evolved != null && member.getName().equals(evolved.getIntoName()))
				return true;
		return false;
	}

	/** The item asked for, or null when it is a creature they want to see. */
	private ItemType wantedItem() {
		for (ItemType type : ItemType.values())
			if (type.name().equals(wanted))
				return type;
		return null;
	}
}
