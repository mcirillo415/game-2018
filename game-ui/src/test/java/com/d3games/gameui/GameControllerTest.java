package com.d3games.gameui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;

import javax.swing.JLabel;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Moves;
import com.d3games.engine.battle.Party;
import com.d3games.engine.map.Direction;
import com.d3games.engine.map.GameMap;
import com.d3games.engine.map.HazardTile;
import com.d3games.engine.map.Ledge;
import com.d3games.engine.map.MapCreator;
import com.d3games.engine.map.Space;
import com.d3games.engine.map.Teleporter;
import com.d3games.engine.map.Unit;
import com.d3games.engine.menu.MenuCreator;
import com.d3games.engine.menu.ShopMenu;

public class GameControllerTest {
	private final GameManager game = GameManager.getInstance();
	private GameController controller;

	@Before
	public void setup() throws Exception {
		game.reset();
		MapCreator.getInstance().generateWorld(WildAreaTest.MANIFEST);
		MenuCreator.getInstance().generateMenu();
		MenuCreator.getInstance().generateBattleMenu();
		controller = new GameController(() -> { }, true);
	}

	@After
	public void cleanup() {
		game.reset();
	}

	private void press(int... keys) {
		for (int key : keys)
			controller.keyPressed(new KeyEvent(new JLabel(), KeyEvent.KEY_PRESSED, 0, 0, key, ' '));
	}

	/** Puts the player on an open row of ground, facing the given tile. */
	private void standBefore(Unit tile) {
		GameMap room = new GameMap(game.getAll().size(), 6, 1);
		game.add(room);
		for (int x = 0; x < 6; x++)
			room.add(x == 1 ? tile : new Space(), x, 0);
		game.getPlayer().setPos(room.get(0, 0));
	}

	@Test
	public void ledgeHopSlidesTwoTiles() {
		standBefore(new Ledge(Direction.RIGHT));
		press(KeyEvent.VK_RIGHT);
		assertEquals(2, game.getPlayer().getXPos());
		assertEquals(2, controller.getSlideDistance());
	}

	@Test
	public void teleportCutsInsteadOfSliding() {
		standBefore(new Teleporter(game.getAll().size(), 4, 0));
		press(KeyEvent.VK_RIGHT);
		assertEquals(4, game.getPlayer().getXPos());
		assertFalse(controller.isSliding(System.currentTimeMillis()));
		assertTrue(controller.getTeleportedAtMillis() > 0);
	}

	@Test
	public void hazardShowsAMessageAndFlashes() {
		standBefore(new HazardTile(2));
		press(KeyEvent.VK_RIGHT);
		controller.tick(System.currentTimeMillis());
		assertTrue(controller.getPartyHurtAtMillis() > 0);
		assertTrue(controller.getMessage(), controller.getMessage().startsWith("Ouch!"));
	}

	private static Combatant almost(String name, int level) {
		Combatant dog = new Combatant(name, 80, 30, 0, level);
		dog.resetMovesToLearnset();
		dog.setExperience(dog.getExperienceToNextLevel() - 1);
		return dog;
	}

	private void winABattle() {
		game.triggerBattle();
		controller.tick(System.currentTimeMillis());
		assertEquals(GameMode.BATTLE, controller.getGameMode());
		controller.getBattle().getEnemy().setHealth(1);
		press(KeyEvent.VK_SPACE, KeyEvent.VK_SPACE);
	}

	@Test
	public void winShowsBenchGrowthThenEvolutionThenReturnsToTheMap() {
		Party party = new Party(new Combatant("Lead", 100, 50, 5));
		Combatant dog = almost("Angry Dog", 4);
		dog.setMoves(new ArrayList<>(Arrays.asList(Moves.BITE)));
		party.add(dog);
		game.setParty(party);
		winABattle();
		assertTrue(controller.getMessage(), controller.getMessage().contains("Your party gained"));
		assertTrue(controller.hasMoreToShow());

		press(KeyEvent.VK_UP); // anything but CONFIRM waits
		assertTrue(controller.getMessage().contains("Your party gained"));
		press(KeyEvent.VK_SPACE);
		assertTrue(controller.getMessage(), controller.getMessage().startsWith("Angry Dog: Leveled up to level 5!"));
		press(KeyEvent.VK_SPACE);
		assertEquals(GameMode.EVOLUTION, controller.getGameMode());
		press(KeyEvent.VK_SPACE); // too early to skip
		assertEquals(GameMode.EVOLUTION, controller.getGameMode());
		assertFalse(controller.isEvolutionRevealed());

		controller.tick(controller.getEvolutionStartMillis() + GameController.EVOLUTION_REVEAL_MILLIS);
		assertTrue(controller.getMessage(), controller.getMessage().startsWith("Angry Dog evolved into Hellhound!"));
		sleepPastEvolution();
		press(KeyEvent.VK_SPACE);
		assertEquals(GameMode.WORLD_MAP, controller.getGameMode());
		assertFalse(controller.hasMoreToShow());
	}

	private void sleepPastEvolution() {
		try {
			Thread.sleep(Math.max(0, controller.getEvolutionStartMillis() + 3100 - System.currentTimeMillis()));
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
	}

	@Test
	public void shopStaysOpenAfterAPurchaseEvenOnceABattleHasBeenFought() {
		game.setParty(new Party(new Combatant("Lead", 100, 50, 5)));
		winABattle();
		assertEquals(GameMode.WORLD_MAP, controller.getGameMode());
		game.getWallet().add(100);
		game.triggerMenu(new ShopMenu());
		press(KeyEvent.VK_SPACE);
		assertEquals(GameMode.MENU, controller.getGameMode());
		press(KeyEvent.VK_SPACE);
		assertTrue(controller.getMessage(), controller.getMessage().startsWith("Bought"));
		assertEquals(GameMode.MENU, controller.getGameMode());
		press(KeyEvent.VK_LEFT);
		assertEquals(GameMode.WORLD_MAP, controller.getGameMode());
	}
}
