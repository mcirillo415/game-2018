package com.d3games.engine.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.nio.file.Files;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.InvalidMoveException;
import com.d3games.engine.SaveManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;

public class FloorTilesTest {
	private final GameManager game = GameManager.getInstance();
	private GameMap map;
	private Player player;

	@Before
	public void setup() {
		game.reset();
		map = new GameMap(0, 5, 1);
		game.add(map);
	}

	@After
	public void cleanup() {
		game.reset();
	}

	/** Lays out a row of tiles, filling the rest with plain ground, with the player on the first. */
	private void row(Unit... tiles) {
		for (int x = 0; x < 5; x++)
			map.add(x < tiles.length ? tiles[x] : new Space(), x, 0);
		player = new Player(map.get(0, 0));
		game.setPlayer(player);
	}

	private void assertBlocked(Direction direction) {
		int before = player.getXPos();
		try {
			player.move(direction);
			fail("Should have been blocked");
		} catch (InvalidMoveException expected) {
			assertEquals(before, player.getXPos());
		}
	}

	@Test
	public void teleportersLinkBothWaysWithoutLooping() {
		row(new Space(), new Teleporter(0, 4, 0), new Obstacle(), new Space(), new Teleporter(0, 1, 0));
		player.moveRight();
		assertEquals(4, player.getXPos());
		player.moveLeft();
		assertEquals(3, player.getXPos());
		player.moveRight();
		assertEquals(1, player.getXPos());
	}

	@Test
	public void ledgeIsHoppedOverOneWayOnly() {
		row(new Space(), new Ledge(Direction.RIGHT));
		player.moveRight();
		assertEquals(2, player.getXPos());
		assertBlocked(Direction.LEFT);
	}

	@Test
	public void ledgeWithABlockedLandingCannotBeHopped() {
		row(new Space(), new Ledge(Direction.RIGHT), new Obstacle());
		assertBlocked(Direction.RIGHT);
	}

	@Test
	public void hazardHurtsEveryoneButNobodyFaints() {
		Combatant healthy = new Combatant("A", 30, 1, 0);
		Combatant weak = new Combatant("B", 30, 1, 0);
		Combatant fainted = new Combatant("C", 30, 1, 0);
		weak.setHealth(3);
		fainted.setHealth(0);
		Party party = new Party(healthy);
		party.add(weak);
		party.add(fainted);
		game.setParty(party);
		row(new Space(), new HazardTile(5), new HazardTile(5));
		player.moveRight();
		assertEquals("Ouch! Your party lost 5 HP.", game.consumePendingMessage());
		player.moveRight();
		assertEquals(20, healthy.getHealth());
		assertEquals(1, weak.getHealth());
		assertEquals(0, fainted.getHealth());
	}

	@Test
	public void boulderRollsUntilSomethingIsInTheWay() {
		row(new Space(), new Space(), new Space(), new Space(), new HazardTile(1));
		Boulder boulder = new Boulder(map.get(1, 0));
		player.moveRight();
		player.moveRight();
		assertEquals(2, player.getXPos());
		assertSame(boulder, map.get(3, 0).getCharacter());
		assertBlocked(Direction.RIGHT); // it won't roll onto a hazard
		assertSame(boulder, map.get(3, 0).getCharacter());
	}

	@Test
	public void boulderWillNotRollInFrontOfADoor() {
		row(new Space(), new Space(), new Space(), new Space(), new Door(0, 0, 0));
		new Boulder(map.get(1, 0));
		player.moveRight();
		assertBlocked(Direction.RIGHT);
	}

	@Test
	public void boulderGoesHomeWhenTheRoomIsEnteredAgain() {
		GameMap other = new GameMap(1, 1, 1);
		game.add(other);
		other.add(new Door(0, 0, 0), 0, 0);
		row(new Space(), new Space());
		Boulder boulder = new Boulder(map.get(1, 0));
		player.moveRight();
		assertSame(map.get(2, 0), boulder.getPos());
		GameMap hall = new GameMap(2, 2, 1);
		game.add(hall);
		hall.add(new Space(), 0, 0);
		hall.add(new Door(0, 0, 0), 1, 0);
		player.setPos(hall.get(0, 0));
		player.moveRight();
		assertSame(map.get(0, 0), player.pos);
		assertSame(map.get(1, 0), boulder.getPos());
		assertSame(boulder, map.get(1, 0).getCharacter());
		assertTrue(!map.get(2, 0).hasCharacter());
	}

	@Test
	public void boulderPositionIsSavedEvenIfThePlayerNowStandsThere() throws Exception {
		row(new Space(), new Space());
		Boulder boulder = new Boulder(map.get(1, 0));
		player.moveRight();
		File file = Files.createTempFile("boulder", ".txt").toFile();
		file.deleteOnExit();
		SaveManager.getInstance().save(file); // player at 1, boulder at 2
		player.moveRight();
		assertEquals(2, player.getXPos());
		SaveManager.getInstance().load(file);
		assertEquals(1, player.getXPos());
		assertSame(player, map.get(1, 0).getCharacter());
		assertSame(boulder, map.get(2, 0).getCharacter());
		assertTrue(!map.get(3, 0).hasCharacter());
	}
}
