package com.d3games.gameui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.event.KeyEvent;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;

import javax.swing.JLabel;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import com.d3games.engine.GameManager;
import com.d3games.engine.SaveManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Move;
import com.d3games.engine.battle.Moves;
import com.d3games.engine.battle.Party;
import com.d3games.engine.item.ItemType;
import com.d3games.engine.item.KeyRing;
import com.d3games.engine.map.Boulder;
import com.d3games.engine.map.Direction;
import com.d3games.engine.map.GameMap;
import com.d3games.engine.map.HazardTile;
import com.d3games.engine.map.Ledge;
import com.d3games.engine.map.MapCoordinate;
import com.d3games.engine.map.MapCreator;
import com.d3games.engine.map.Space;
import com.d3games.engine.map.Teleporter;
import com.d3games.engine.map.TransitLine;
import com.d3games.engine.map.TransitNPC;
import com.d3games.engine.map.Unit;
import com.d3games.engine.menu.ComboPreview;
import com.d3games.engine.menu.MenuCreator;
import com.d3games.engine.menu.ShopMenu;
import com.d3games.toolkit.save.SaveFile;
import com.d3games.toolkit.settings.Settings;
import com.d3games.toolkit.settings.SettingsMenu;
import com.d3games.toolkit.sound.SoundPlayer;

public class GameControllerTest {
	private final GameManager game = GameManager.getInstance();
	private final Settings settings = new Settings(SaveFile.inMemory());
	private GameController controller;

	@Rule
	public final TemporaryFolder folder = new TemporaryFolder();

	@Before
	public void setup() throws Exception {
		game.reset();
		MapCreator.getInstance().generateWorld(WildAreaTest.MANIFEST);
		MenuCreator.getInstance().generateMenu();
		MenuCreator.getInstance().generateBattleMenu();
		controller = new GameController(() -> { }, true, settings, noSave());
	}

	private File noSave() {
		return new File(folder.getRoot(), "none.txt");
	}

	@Test
	public void theStartMenuBeginsANewGameWithOneKey() {
		controller = new GameController(() -> { }, false, settings, noSave());
		assertEquals(GameMode.TITLE, controller.getGameMode());
		assertEquals(Arrays.asList("New game", "Settings", "Quit"), controller.getStartMenu().getMenu().getDisplayNames());
		press(KeyEvent.VK_SPACE);
		assertEquals(GameMode.WORLD_MAP, controller.getGameMode());
	}

	@Test
	public void continueLoadsTheSave() throws Exception {
		File save = folder.newFile("save.txt");
		game.getWallet().add(123);
		int saved = game.getWallet().getBalance();
		SaveManager.getInstance().save(save);
		game.getWallet().add(1000);
		controller = new GameController(() -> { }, false, settings, save);
		press(KeyEvent.VK_SPACE);
		assertEquals(GameMode.WORLD_MAP, controller.getGameMode());
		assertEquals(saved, game.getWallet().getBalance());
	}

	@Test
	public void aSaveThatCannotBeReadLeavesTheStartMenuOpen() throws Exception {
		File damaged = folder.newFile("save.txt");
		Files.write(damaged.toPath(), "player=0,1,1".getBytes(StandardCharsets.UTF_8));
		controller = new GameController(() -> { }, false, settings, damaged);
		press(KeyEvent.VK_SPACE);
		assertEquals(GameMode.TITLE, controller.getGameMode());
		assertEquals("Failed to load the game.", controller.getStartMenu().getMessage());
	}

	@Test
	public void settingsCanBeChangedFromTheGameMenuToo() {
		MenuCreator.getInstance().getMainMenu().add("Settings", new SettingsMenu(settings));
		press(KeyEvent.VK_P, KeyEvent.VK_UP, KeyEvent.VK_RIGHT, KeyEvent.VK_LEFT, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT);
		assertEquals(Settings.MAX_VOLUME - 1, settings.getVolume());
		press(KeyEvent.VK_UP, KeyEvent.VK_SPACE); // Back
		assertEquals("MENU", controller.getActiveMenu().getTitle());
		assertEquals(GameMode.MENU, controller.getGameMode());
	}

	@After
	public void cleanup() {
		SoundPlayer.setVolume(1);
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

	/** Beats the trainer of a room with one combo of the starter's first move. */
	private void beatTrainerOf(int roomId) {
		game.triggerBattle(false, new MapCoordinate(roomId, 0, 0));
		controller.tick(System.currentTimeMillis());
		controller.getBattle().getEnemy().setHealth(1);
		for (int i = 0; i < 20 && controller.getBattle().isActive(); i++)
			press(KeyEvent.VK_SPACE);
		assertFalse(controller.getBattle().isActive());
	}

	@Test
	public void theValleyChampionOpensTheCoastAndTheCoastChampionEndsTheGame() {
		beatTrainerOf(10);
		assertEquals(GameMode.WORLD_MAP, controller.getGameMode());
		press(KeyEvent.VK_SPACE);
		assertTrue(controller.getMessage(), controller.getMessage().contains("Route 5"));
		assertFalse(controller.hasMoreToShow());
		beatTrainerOf(40);
		assertEquals(GameMode.GAME_COMPLETE, controller.getGameMode());
	}

	@Test
	public void ridingTheBusClosesTheMenuAndSaysWhereYouAre() {
		Unit driver = null;
		for (Direction direction : Direction.values()) {
			Unit beside = TransitNPC.stopsOf(TransitLine.BUS).get(0).getArrival().getAdjacent(direction);
			if (beside.getCharacter() instanceof TransitNPC)
				driver = beside;
		}
		assertEquals("town", driver.getMap().getRoomName());
		int junction = TransitNPC.stopsOf(TransitLine.BUS).get(1).getMap().getId();
		game.recordVisited(junction);
		game.getPlayer().setPos(driver.getAdjacent(Direction.DOWN));
		press(KeyEvent.VK_UP, KeyEvent.VK_SPACE); // face the driver and talk
		assertEquals(GameMode.MENU, controller.getGameMode());
		press(KeyEvent.VK_SPACE);
		assertEquals(GameMode.WORLD_MAP, controller.getGameMode());
		assertEquals(junction, game.getPlayer().getMap().getId());
		assertTrue(controller.getMessage(), controller.getMessage().contains("Desert Junction"));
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
		release(KeyEvent.VK_RIGHT); // or a slow run would step on and clear the message
		controller.tick(System.currentTimeMillis());
		assertTrue(controller.getPartyHurtAtMillis() > 0);
		assertTrue(controller.getMessage(), controller.getMessage().startsWith("Ouch!"));
	}

	private void release(int key) {
		controller.keyReleased(new KeyEvent(new JLabel(), KeyEvent.KEY_RELEASED, 0, 0, key, ' '));
	}

	/** Takes one step right, then lets the slide finish. */
	private MoveSpeed speedOfOneStep() {
		press(KeyEvent.VK_RIGHT);
		release(KeyEvent.VK_RIGHT);
		MoveSpeed speed = controller.getSlideSpeed();
		try {
			Thread.sleep(MoveSpeed.WALK.getMillisPerTile() + 30);
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
		return speed;
	}

	@Test
	public void shiftRunsAndTheBikeIsFastest() {
		standBefore(new Space());
		assertEquals(MoveSpeed.WALK, speedOfOneStep());
		press(KeyEvent.VK_SHIFT);
		assertEquals(MoveSpeed.RUN, speedOfOneStep());
		release(KeyEvent.VK_SHIFT);
		assertEquals(MoveSpeed.WALK, speedOfOneStep());

		press(KeyEvent.VK_C);
		release(KeyEvent.VK_C);
		assertEquals("You don't have a bike yet.", controller.getMessage());
		game.getKeyRing().add(KeyRing.BIKE);
		press(KeyEvent.VK_C, KeyEvent.VK_C, KeyEvent.VK_C); // held down, the key repeats
		assertTrue(controller.isRiding());
		assertEquals(MoveSpeed.BIKE, speedOfOneStep());
		game.getPlayer().getMap().setTheme("wood");
		assertFalse(controller.isRiding());
		game.getPlayer().getMap().setTheme("grass");
		assertTrue(controller.isRiding());
	}

	@Test
	public void bouldersArePushedAtWalkingSpeedEvenOnTheBike() {
		standBefore(new Space());
		new Boulder(game.getPlayer().getMap().get(1, 0));
		game.getKeyRing().add(KeyRing.BIKE);
		press(KeyEvent.VK_C);
		assertEquals(MoveSpeed.WALK, speedOfOneStep());
		assertEquals(1, game.getPlayer().getXPos());
	}

	@Test
	public void losingFocusLetsGoOfTheRunKey() {
		standBefore(new Space());
		press(KeyEvent.VK_SHIFT);
		controller.releaseAllKeys();
		assertEquals(MoveSpeed.WALK, speedOfOneStep());
	}

	@Test
	public void battleMenusOpenWhereTheyWereLeft() {
		Combatant lead = new Combatant("Lead", 100000, 5, 0);
		lead.setMoves(new ArrayList<>(Arrays.asList(Moves.BITE, Moves.TACKLE, Moves.HOWL)));
		game.setParty(new Party(lead));
		game.getInventory().setCount(ItemType.POKEBALL, 0); // a lucky catch would end the battle
		game.triggerBattle();
		controller.tick(System.currentTimeMillis());
		press(KeyEvent.VK_SPACE);
		assertEquals("Nothing to repeat yet", 0, picks().size());
		press(KeyEvent.VK_SPACE, KeyEvent.VK_DOWN, KeyEvent.VK_SPACE);
		assertEquals(Arrays.asList(Moves.BITE, Moves.TACKLE), picks());
		press(KeyEvent.VK_LEFT);
		assertEquals("Left takes back a pick", Arrays.asList(Moves.BITE), picks());
		press(KeyEvent.VK_SPACE, KeyEvent.VK_SPACE, KeyEvent.VK_LEFT);
		assertEquals("Also from the last step", 2, picks().size());
		press(KeyEvent.VK_SPACE, KeyEvent.VK_SPACE); // the third pick again, then Go
		assertEquals(GameMode.BATTLE, controller.getGameMode());
		java.util.List<Move> used = Arrays.asList(Moves.BITE, Moves.TACKLE, Moves.TACKLE);
		press(KeyEvent.VK_SPACE);
		assertEquals("Attack opens on the last combo", used, picks());
		press(KeyEvent.VK_DOWN, KeyEvent.VK_SPACE);
		assertEquals("Start over", 0, picks().size());
		press(KeyEvent.VK_LEFT);

		press(KeyEvent.VK_DOWN, KeyEvent.VK_SPACE, KeyEvent.VK_DOWN, KeyEvent.VK_SPACE); // Bag, then Pokeball
		assertEquals(1, controller.getActiveMenu().getSelectedIndex());
		press(KeyEvent.VK_SPACE);
		assertEquals("Bag opens on the last item", 1, controller.getActiveMenu().getSelectedIndex());
		press(KeyEvent.VK_LEFT);

		press(KeyEvent.VK_P);
		assertEquals(GameMode.WORLD_MAP, controller.getGameMode());
		game.triggerBattle();
		controller.tick(System.currentTimeMillis());
		assertEquals("A new battle starts on Attack", 0, controller.getActiveMenu().getSelectedIndex());
		press(KeyEvent.VK_SPACE);
		assertEquals("The last combo is kept between battles", used, picks());
		lead.setMoves(new ArrayList<>(Arrays.asList(Moves.BITE, Moves.HOWL)));
		press(KeyEvent.VK_LEFT, KeyEvent.VK_LEFT, KeyEvent.VK_LEFT, KeyEvent.VK_LEFT, KeyEvent.VK_SPACE);
		assertEquals("A combo with a move it no longer has is forgotten", 0, picks().size());
	}

	/** Opens the combo menu, picks the first move three times and confirms. */
	private void useComboOfFirstMove() {
		press(KeyEvent.VK_SPACE, KeyEvent.VK_SPACE, KeyEvent.VK_SPACE, KeyEvent.VK_SPACE, KeyEvent.VK_SPACE);
	}

	private java.util.List<Move> picks() {
		return ((ComboPreview) controller.getActiveMenu()).getPicks();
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
		useComboOfFirstMove();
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
