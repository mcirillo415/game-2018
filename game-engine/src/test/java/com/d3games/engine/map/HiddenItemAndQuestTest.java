package com.d3games.engine.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.item.KeyRing;
import com.d3games.engine.item.ItemType;
import com.d3games.engine.item.Reward;

public class HiddenItemAndQuestTest {
	private final GameManager game = GameManager.getInstance();
	private GameMap map;

	@Before
	public void setup() {
		game.reset();
		map = new GameMap(0, 1, 1);
		game.add(map);
	}

	@After
	public void cleanup() {
		game.reset();
	}

	@Test
	public void hiddenItemIsFoundOnlyOnce() {
		Obstacle plant = new Obstacle();
		plant.setStyle("plant");
		map.add(plant, 0, 0);
		plant.setHiddenItem(new Reward("POTION", 2));
		int before = game.getInventory().getCount(ItemType.POTION);

		assertTrue(plant.prompt().endsWith("You found 2 Potions hidden here!"));
		assertEquals("It's a potted plant. Someone waters it every day.", plant.prompt());
		assertEquals(before + 2, game.getInventory().getCount(ItemType.POTION));
	}

	@Test
	public void itemQuestExplainsThenTradesOnceItCan() {
		map.add(new Space(), 0, 0);
		QuestNPC villager = new QuestNPC(map.get(0, 0), "POTION", 2, new Reward("REVIVE", 1), "Bring 2, please?");
		game.getInventory().setCount(ItemType.POTION, 3);
		int revives = game.getInventory().getCount(ItemType.REVIVE);

		assertEquals("Bring 2, please?", villager.prompt());
		assertEquals(3, game.getInventory().getCount(ItemType.POTION));
		game.getInventory().setCount(ItemType.POTION, 1);
		assertEquals("Bring 2, please?", villager.prompt());
		game.getInventory().setCount(ItemType.POTION, 3);
		assertTrue(villager.prompt().contains("Please take a Revive."));
		assertEquals(1, game.getInventory().getCount(ItemType.POTION));
		assertEquals(revives + 1, game.getInventory().getCount(ItemType.REVIVE));
		assertEquals("Thanks again for your help!", villager.prompt());
		assertEquals(1, game.getInventory().getCount(ItemType.POTION));
	}

	@Test
	public void creatureQuestOnlyNeedsItShown() {
		map.add(new Space(), 0, 0);
		QuestNPC villager = new QuestNPC(map.get(0, 0), "Ice Dog", 1, new Reward("CURRENCY", 5), "Show me!");
		int bones = game.getWallet().getBalance();
		villager.prompt();
		assertEquals("Show me!", villager.prompt());
		game.getParty().add(new Combatant("Ice Dog", 10, 1, 1));
		assertTrue(villager.prompt().startsWith("Wow, a real Ice Dog!"));
		assertEquals(bones + 5, game.getWallet().getBalance());
		assertEquals(2, game.getParty().getMembers().size());
	}

	@Test
	public void questAcceptsTheEvolvedFormAndCanGiveTheBike() {
		map.add(new Space(), 0, 0);
		QuestNPC villager = new QuestNPC(map.get(0, 0), "Field Sparrow", 1, new Reward("KEY:Bike", 1), "Show me!");
		game.getParty().add(new Combatant("Gale Falcon", 10, 1, 1));
		assertEquals("Show me!", villager.prompt());
		assertTrue(villager.prompt().contains("the Bike"));
		assertTrue(game.getKeyRing().has(KeyRing.BIKE));
	}
}
