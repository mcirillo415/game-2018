package com.d3games.engine.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;
import com.d3games.engine.battle.StatusEffect;

public class WorldObjectTest {
	private GameMap map;
	private Player player;
	private Combatant member;

	@Before
	public void setup() {
		GameManager.getInstance().reset();
		member = new Combatant("Tired", 30, 5, 0);
		member.setHealth(4);
		member.setStatus(StatusEffect.POISON);
		GameManager.getInstance().setParty(new Party(member));
		map = new GameMap(0, 1, 2);
		GameManager.getInstance().add(map);
		map.add(new Space(), 0, 0);
		player = new Player(map.get(0, 0)); // facing down, at (0, 1)
	}

	@After
	public void cleanup() {
		GameManager.getInstance().reset();
	}

	private String engage(Unit tile, String style) {
		tile.setStyle(style);
		map.add(tile, 0, 1);
		return player.engage();
	}

	@Test
	public void plainObjectIsOnlyDescribed() {
		assertEquals("It's a sturdy wooden table.", engage(new Obstacle(), "table"));
		assertEquals(4, member.getHealth());
	}

	@Test
	public void bedIsDescribedAndHealsTheParty() {
		String message = engage(new Obstacle(), "bed");
		assertTrue(message, message.startsWith("It's a bed!"));
		assertTrue(message, message.endsWith("Your party is fully healed!"));
		assertEquals(30, member.getHealth());
		assertEquals(StatusEffect.NONE, member.getStatus());
	}

	@Test
	public void sceneryWithNothingToSayStaysSilent() {
		assertEquals("", engage(new Obstacle(), "wall"));
	}

	@Test
	public void tileWithoutAStyleStaysSilent() {
		assertEquals("", engage(new Space(), null));
	}

	@Test
	public void someoneStandingOnAnObjectIsTalkedToInstead() {
		Space flowers = new Space();
		flowers.setStyle("flowers");
		map.add(flowers, 0, 1);
		new DialogueNPC(flowers, "Hello!");
		assertEquals("Hello!", player.engage());
	}

	@Test
	public void lockedDoorSaysWhatItNeeds() {
		Door door = new Door(0, 0, 0);
		door.setKeyLock("BronzeKey");
		assertEquals("This door is locked. You need the BronzeKey.", engage(door, "gate"));
		GameManager.getInstance().getKeyRing().add("BronzeKey");
		assertFalse(player.engage().contains("locked"));
	}
}
