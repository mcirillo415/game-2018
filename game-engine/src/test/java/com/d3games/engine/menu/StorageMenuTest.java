package com.d3games.engine.menu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.file.Files;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.SaveManager;
import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;
import com.d3games.engine.item.ItemType;
import com.d3games.engine.map.GameMap;
import com.d3games.engine.map.Player;
import com.d3games.engine.map.Space;
import com.d3games.toolkit.menu.Menu;

public class StorageMenuTest {
	private final GameManager game = GameManager.getInstance();
	private Combatant dog;

	@Before
	public void setup() {
		game.reset();
		dog = new Combatant("Ice Dog", 70, 8, 4, 2);
		dog.resetMovesToLearnset();
		game.getParty().add(dog);
	}

	@After
	public void cleanup() {
		game.reset();
	}

	@Test
	public void depositsTheLeadAndWithdrawsItAgain() {
		game.getParty().setActive(dog);
		StorageMenu storage = new StorageMenu();
		Menu deposit = storage.triggerSelected().getMenu();
		deposit.down();
		Menu after = deposit.triggerSelected().getMenu();
		assertEquals(1, after.getDisplayNames().size());
		assertSame(storage, after.back());
		assertSame(dog, game.getStorage().get(0));
		assertEquals("Player", game.getParty().getActive().getName());

		storage.down();
		Menu withdraw = storage.triggerSelected().getMenu();
		assertSame(storage, withdraw.triggerSelected().getMenu());
		assertTrue(game.getStorage().isEmpty());
		assertEquals(2, game.getParty().getMembers().size());
	}

	@Test
	public void playerAndLastOneStandingStayInTheParty() {
		Menu deposit = new StorageMenu().triggerSelected().getMenu();
		assertEquals("You can't put yourself in storage!", deposit.triggerSelected().getMessage());
		game.getParty().getMembers().get(0).setHealth(0);
		deposit.down();
		assertTrue(deposit.triggerSelected().getMessage().contains("can still battle"));
		assertEquals(2, game.getParty().getMembers().size());
	}

	@Test
	public void catchingWithAFullPartySendsItToStorage() {
		while (!game.getParty().isFull())
			game.getParty().add(new Combatant("Filler", 10, 1, 1));
		game.getInventory().setCount(ItemType.POKEBALL, 500);
		Combatant wild = new Combatant("Water Dog", 100, 0, 0);
		wild.setHealth(1);
		Battle battle = new Battle(game.getParty(), wild);
		game.setBattle(battle);
		String message = "";
		while (battle.isActive())
			message = new CatchItem().trigger().getMessage();
		assertTrue(message, message.contains("sent to the storage box"));
		assertEquals(Party.MAX_SIZE, game.getParty().getMembers().size());
		assertEquals("Water Dog", game.getStorage().get(0).getName());
	}

	@Test
	public void storageIsSaved() throws Exception {
		GameMap map = new GameMap(0, 1, 1);
		game.add(map);
		map.add(new Space(), 0, 0);
		game.setPlayer(new Player(map.get(0, 0)));
		game.getParty().remove(dog);
		game.getStorage().add(dog);
		File file = Files.createTempFile("storage", ".txt").toFile();
		file.deleteOnExit();
		SaveManager.getInstance().save(file);
		game.getStorage().clear();
		SaveManager.getInstance().load(file);
		assertEquals(1, game.getParty().getMembers().size());
		assertEquals("Ice Dog", game.getStorage().get(0).getName());
		assertEquals(dog.getMoves().size(), game.getStorage().get(0).getMoves().size());
	}
}
