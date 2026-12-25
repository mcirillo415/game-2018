package com.d3games.engine.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.file.Files;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.SaveManager;
import com.d3games.toolkit.menu.Menu;

public class TransitTest {
	private final GameManager game = GameManager.getInstance();
	private final TransitNPC[] drivers = new TransitNPC[3];

	@Before
	public void threeStopsInARow() {
		game.reset();
		for (int id = 0; id < 3; id++) {
			GameMap map = new GameMap(id, 3, 1);
			map.setRoomName("stop_" + "abc".charAt(id));
			game.add(map);
			for (int x = 0; x < 3; x++)
				map.add(new Space(), x, 0);
			drivers[id] = new TransitNPC(map.get(2, 0), TransitLine.BUS, 1, 0);
		}
		game.setPlayer(new Player(game.get(0).get(0, 0)));
	}

	@After
	public void cleanup() {
		game.reset();
	}

	private Menu talkTo(TransitNPC driver) {
		driver.prompt();
		return game.consumePendingMenu();
	}

	@Test
	public void onlyGoesWhereThePlayerHasBeen() {
		assertNull(talkTo(drivers[0]));
		game.recordVisited(2);
		assertEquals("[Stop C - 6, Exit]", talkTo(drivers[0]).getDisplayNames().toString());
	}

	@Test
	public void ridingCostsTheFareAndArrivesAtTheStop() {
		game.recordVisited(1);
		game.recordVisited(2);
		int before = game.getWallet().getBalance();
		Menu menu = talkTo(drivers[0]);
		assertEquals("[Stop B - 3, Stop C - 6, Exit]", menu.getDisplayNames().toString());
		menu.select(1);
		assertTrue(menu.triggerSelected().isClose());
		assertSame(game.get(2).get(1, 0), game.getPlayer().pos);
		assertFalse(game.get(0).get(0, 0).hasCharacter());
		assertEquals(before - 6, game.getWallet().getBalance());
		assertTrue(game.consumePendingMessage().contains("Stop C"));
	}

	@Test
	public void nobodyRidesForFree() {
		game.recordVisited(1);
		game.getWallet().spend(game.getWallet().getBalance());
		assertNotNull(talkTo(drivers[0]).triggerSelected().getMessage());
		assertSame(game.get(0), game.getPlayer().getMap());
	}

	@Test
	public void visitedStopsAreSaved() throws Exception {
		game.recordVisited(1);
		File file = File.createTempFile("transit", ".txt");
		try {
			SaveManager.getInstance().save(file);
			game.recordVisited(2);
			SaveManager.getInstance().load(file);
			assertTrue(game.isVisited(0));
			assertTrue(game.isVisited(1));
			assertFalse("Been to only after saving", game.isVisited(2));
		} finally {
			Files.delete(file.toPath());
		}
	}

	@Test
	public void signsSayWhatIsWrittenOnThem() {
		Unit sign = game.get(0).get(1, 0);
		sign.setStyle("tree");
		sign.setSignText("North, 5 miles");
		assertEquals("North, 5 miles", sign.prompt());
	}
}
