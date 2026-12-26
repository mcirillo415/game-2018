package com.d3games.gameui;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.LongConsumer;

import com.d3games.engine.GameManager;
import com.d3games.engine.InvalidMoveException;
import com.d3games.engine.SaveManager;
import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.BattleState;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Evolution;
import com.d3games.engine.battle.Growth;
import com.d3games.engine.battle.SmartMoveSelector;
import com.d3games.engine.item.KeyRing;
import com.d3games.engine.map.Boulder;
import com.d3games.engine.map.Direction;
import com.d3games.engine.map.GameMap;
import com.d3games.engine.map.HazardTile;
import com.d3games.engine.map.MapCoordinate;
import com.d3games.engine.map.Player;
import com.d3games.engine.map.Teleporter;
import com.d3games.engine.map.Unit;
import com.d3games.engine.menu.ComboConfirmMenu;
import com.d3games.engine.menu.ComboMenu;
import com.d3games.engine.menu.ComboPreview;
import com.d3games.engine.menu.HealMenu;
import com.d3games.engine.menu.InventoryMenu;
import com.d3games.engine.menu.PartyMenu;
import com.d3games.engine.menu.ReviveMenu;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.input.HeldKeys;
import com.d3games.toolkit.input.KeyBindings;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;
import com.d3games.toolkit.settings.Settings;
import com.d3games.toolkit.settings.SettingsMenu;
import com.d3games.toolkit.sound.SoundPlayer;
import com.d3games.toolkit.ui.GameWindow;
import com.d3games.toolkit.ui.MenuScreen;

public class GameController extends KeyAdapter {
	private final Runnable onChange;
	private final KeyBindings<GameAction> keyBindings = KeyBindings.load(GameAction.values(),
			GameController.class.getResource("keybindings.properties"));

	private final HeldKeys<GameAction> heldKeys = new HeldKeys<>(keyBindings);
	private Menu activeMenu;
	private Battle battle;
	private EnemyType enemyType = EnemyType.ANGRY_DOG;
	private Player player;
	private String message;
	private boolean returnToBattle;
	private GameMode gameMode;
	private final MenuScreen startMenu;
	private long lastMoveAtMillis;
	private long enemyHitAtMillis;
	private long playerHitAtMillis;
	private boolean battleEndHandled;

	/** How long the evolving creature flickers before its new form is revealed, and the pause after. */
	static final int EVOLUTION_REVEAL_MILLIS = 2400;
	private static final int EVOLUTION_PAUSE_MILLIS = 600;
	/** Messages and evolution scenes still to be shown after a battle, one per CONFIRM. */
	private final Deque<LongConsumer> followUps = new ArrayDeque<LongConsumer>();
	private Growth evolution;
	private long evolutionStartMillis;
	private boolean evolutionRevealed;
	private GameMode modeAfterEvolution;

	private Direction slideDirection;
	/** The speed the current slide, or else the last one, was started at. */
	private MoveSpeed slideSpeed = MoveSpeed.WALK;
	private boolean bikeOut;
	private long slideStartMillis;
	/** How many tiles the slide covers: 1 for a step, 2 for hopping over a ledge. */
	private int slideDistance = 1;
	private boolean pushingBoulder;
	private long teleportedAtMillis;
	private long partyHurtAtMillis;
	private Direction queuedDirection;
	private Direction heldDirection;
	private Direction blockedDirection;

	/** @param saveFile what Continue on the start menu loads; it is only offered if there is one */
	public GameController(Runnable onChange, boolean skipTitleScreen, Settings settings, File saveFile) {
		this.onChange = onChange;
		GameManager gameManager = GameManager.getInstance();
		player = gameManager.getPlayer();
		battle = gameManager.getBattle();
		activeMenu = gameManager.getActiveMenu();
		gameMode = skipTitleScreen ? GameMode.WORLD_MAP : GameMode.TITLE;
		startMenu = new MenuScreen(createStartMenu(settings, saveFile), SoundEffect.MENU_MOVE);
	}

	private Menu createStartMenu(Settings settings, File saveFile) {
		Menu menu = new Menu("");
		if (saveFile.exists())
			menu.add("Continue", () -> continueFrom(saveFile));
		menu.add("New game", () -> {
			gameMode = GameMode.WORLD_MAP;
			return MenuResult.none();
		});
		menu.add("Settings", new SettingsMenu(settings));
		menu.add("Quit", GameWindow::quit);
		return menu;
	}

	private MenuResult continueFrom(File saveFile) {
		try {
			SaveManager.getInstance().load(saveFile);
			gameMode = GameMode.WORLD_MAP;
			return MenuResult.none();
		} catch (IOException | RuntimeException ex) { // a damaged save fails in any number of ways
			ex.printStackTrace();
			return MenuResult.message("Failed to load the game.");
		}
	}

	public MenuScreen getStartMenu() {
		return startMenu;
	}

	public KeyBindings<GameAction> getKeyBindings() {
		return keyBindings;
	}

	public Menu getActiveMenu() {
		return activeMenu;
	}

	public Battle getBattle() {
		return battle;
	}

	public EnemyType getEnemyType() {
		return enemyType;
	}

	public Player getPlayer() {
		return player;
	}

	public String getMessage() {
		return message;
	}

	public GameMode getGameMode() {
		return gameMode;
	}

	/** True while a menu opened from battle (bag, party) is showing, so the battle stays behind it. */
	public boolean isReturnToBattle() {
		return returnToBattle;
	}

	public long getLastMoveAtMillis() {
		return lastMoveAtMillis;
	}

	public long getEnemyHitAtMillis() {
		return enemyHitAtMillis;
	}

	public long getPlayerHitAtMillis() {
		return playerHitAtMillis;
	}

	@Override
	public void keyPressed(KeyEvent e) {
		GameAction action = keyBindings.resolve(e.getKeyCode());
		boolean newPress = heldKeys.press(e.getKeyCode());
		if (action == GameAction.RUN)
			return; // only changes how the next step is taken, so messages stay up
		if (action == GameAction.BIKE && !newPress)
			return;
		long now = System.currentTimeMillis();
		if (gameMode == GameMode.EVOLUTION || !followUps.isEmpty()) {
			if (action == GameAction.CONFIRM)
				showNextFollowUp(now);
			onChange.run();
			return;
		}
		message = null;

		boolean trackingBattleHp = gameMode == GameMode.BATTLE && battle != null && battle.isActive();
		Combatant playerBeforeHit = trackingBattleHp ? battle.getPlayer() : null;
		int playerHpBefore = trackingBattleHp ? playerBeforeHit.getHealth() : 0;
		int enemyHpBefore = trackingBattleHp ? battle.getEnemy().getHealth() : 0;

		try {
			if (gameMode == GameMode.TITLE)
				useStartMenu(action);
			else if (gameMode == GameMode.WORLD_MAP) {
				Direction moveDirection = toDirection(action);
				if (moveDirection != null) {
					heldDirection = moveDirection;
					blockedDirection = null;
					// Mid-slide, remember the press and take the step once the slide finishes.
					if (isSliding(now))
						queuedDirection = moveDirection;
					else
						attemptMove(moveDirection, now);
				}
				else if (action == GameAction.CONFIRM)
					message = player.engage();
				else if (action == GameAction.MENU) {
					setActiveMenu(GameManager.getInstance().getMainMenu());
					gameMode = GameMode.MENU;
				}
				else if (action == GameAction.BIKE)
					toggleBike();
				else if (action == GameAction.BATTLE)
					startBattle(true, null);

				checkPendingWorldMapEffects(now);
			}
			else if (gameMode == GameMode.MENU || gameMode == GameMode.BATTLE) {
				if (action == GameAction.MENU) {
					if (inBattleSubmenu())
						backToBattleMenu();
					else
						closeMenu();
				}
				else if (action == GameAction.BATTLE) {
					setActiveMenu(GameManager.getInstance().getBattleMenu());
					gameMode = GameMode.BATTLE;
				}
				else if (action == GameAction.MOVE_UP) {
					if (activeMenu.up())
						SoundPlayer.play(SoundEffect.MENU_MOVE);
				}
				else if (action == GameAction.MOVE_DOWN) {
					if (activeMenu.down())
						SoundPlayer.play(SoundEffect.MENU_MOVE);
				}
				else if (action == GameAction.MOVE_RIGHT) {
					if (activeMenu.adjust(1))
						SoundPlayer.play(SoundEffect.MENU_MOVE);
					else
						handleMenuResult(activeMenu.accessSelected());
				}
				else if (action == GameAction.CONFIRM)
					handleMenuResult(activeMenu.triggerSelected());
				else if (action == GameAction.MOVE_LEFT) {
					if (activeMenu.adjust(-1))
						SoundPlayer.play(SoundEffect.MENU_MOVE);
					else if (activeMenu instanceof ComboConfirmMenu)
						setActiveMenu(activeMenu.back());
					else if (activeMenu instanceof ComboMenu && ((ComboMenu) activeMenu).undo())
						SoundPlayer.play(SoundEffect.MENU_MOVE);
					else if (inBattleSubmenu())
						backToBattleMenu();
					else {
						Menu previous = activeMenu.back();
						if (previous != null)
							setActiveMenu(previous);
						else if (gameMode == GameMode.MENU && activeMenu != GameManager.getInstance().getMainMenu())
							closeMenu(); // one opened straight from the map, like the shop
					}
				}
			}
			else if (gameMode == GameMode.GAME_OVER) {
				if (action == GameAction.CONFIRM) {
					GameManager.getInstance().getParty().healAll();
					setActiveMenu(GameManager.getInstance().getMainMenu());
					gameMode = GameMode.WORLD_MAP;
				}
			}
			else if (gameMode == GameMode.GAME_COMPLETE) {
				if (action == GameAction.CONFIRM) {
					setActiveMenu(GameManager.getInstance().getMainMenu());
					gameMode = GameMode.WORLD_MAP;
				}
			}
		} catch (InvalidMoveException ex) {
			System.out.println(ex.getError());
			if (!"Invalid Move".equals(ex.getError()))
				message = ex.getError();
		}

		if (trackingBattleHp && battle != null) {
			if (battle.getEnemy().getHealth() < enemyHpBefore)
				enemyHitAtMillis = now;
			if (battle.getPlayer() == playerBeforeHit && battle.getPlayer().getHealth() < playerHpBefore)
				playerHitAtMillis = now;
		}
		onChange.run();
	}

	private void useStartMenu(GameAction action) {
		if (action == GameAction.MOVE_UP)
			startMenu.up();
		else if (action == GameAction.MOVE_DOWN)
			startMenu.down();
		else if (action == GameAction.MOVE_LEFT)
			startMenu.left();
		else if (action == GameAction.MOVE_RIGHT)
			startMenu.right();
		else if (action == GameAction.CONFIRM)
			startMenu.confirm();
		else if (action == GameAction.MENU)
			startMenu.back();
	}

	/** Shows whatever choosing a menu item led to: the menu it opened, or its message. */
	private void handleMenuResult(MenuResult result) {
		if (result.isBack())
			setActiveMenu(activeMenu.back());
		else if (result.getMenu() != null)
			openMenu(result.getMenu());
		else if (result.getMessage() != null)
			showMenuMessage(result.getMessage());
		else if (result.isClose())
			closeMenu();
	}

	private void closeMenu() {
		setActiveMenu(GameManager.getInstance().getMainMenu());
		gameMode = GameMode.WORLD_MAP;
		if (GameManager.getInstance().isMessagePending())
			message = GameManager.getInstance().consumePendingMessage();
	}

	private void openMenu(Menu newMenu) {
		setActiveMenu(newMenu);
		SoundPlayer.play(SoundEffect.MENU_SELECT);
		if (newMenu instanceof InventoryMenu) {
			if (gameMode == GameMode.BATTLE) {
				gameMode = GameMode.MENU;
				returnToBattle = true;
			}
		} else if (newMenu instanceof ComboPreview) {
			returnToBattle = true;
		} else if (newMenu instanceof PartyMenu) {
			if (gameMode == GameMode.BATTLE) {
				gameMode = GameMode.MENU;
				returnToBattle = true;
			}
		}
	}

	private void showMenuMessage(String menuMessage) {
		message = menuMessage;
		boolean menuTiedToBattleAction = activeMenu instanceof InventoryMenu || activeMenu instanceof HealMenu
				|| activeMenu instanceof ReviveMenu || activeMenu instanceof ComboConfirmMenu
				|| activeMenu instanceof PartyMenu;
		if (menuTiedToBattleAction && inBattleSubmenu())
			backToBattleMenu();
		returnToWorldIfBattleEnded();
	}

	@Override
	public void keyReleased(KeyEvent e) {
		heldKeys.release(e.getKeyCode());
		GameAction action = keyBindings.resolve(e.getKeyCode());
		Direction released = toDirection(action);
		if (released != null && released == heldDirection && !heldKeys.isHeld(action))
			heldDirection = null;
	}

	/** Forgets every held key, for when the window loses focus and their releases won't be seen. */
	public void releaseAllKeys() {
		heldDirection = null;
		heldKeys.releaseAll();
	}

	/**
	 * Called every animation frame. Once a slide finishes, this takes the next step (a press queued
	 * mid-slide, or the direction key still held down, so holding a key walks continuously) and
	 * starts any battle the last step triggered, which waits so the step is seen to finish first.
	 */
	public void tick(long now) {
		if (gameMode == GameMode.EVOLUTION && !evolutionRevealed
				&& now - evolutionStartMillis >= EVOLUTION_REVEAL_MILLIS)
			revealEvolution();
		if (gameMode != GameMode.WORLD_MAP || isSliding(now) || !followUps.isEmpty())
			return;
		boolean changed = false;
		if (GameManager.getInstance().isBattlePending()) {
			checkPendingWorldMapEffects(now);
			changed = true;
		}
		Direction next = queuedDirection;
		if (next == null && heldDirection != null && heldDirection != blockedDirection)
			next = heldDirection;
		queuedDirection = null;
		if (gameMode == GameMode.WORLD_MAP && next != null) {
			message = null;
			attemptMove(next, now);
			checkPendingWorldMapEffects(now);
			changed = true;
		}
		if (changed)
			onChange.run();
	}

	public boolean isSliding(long now) {
		return slideDirection != null && now - slideStartMillis < getSlideMillis();
	}

	private int getSlideMillis() {
		return slideSpeed.getMillisPerTile() * slideDistance;
	}

	public MoveSpeed getSlideSpeed() {
		return slideSpeed;
	}

	public boolean hasBike() {
		return GameManager.getInstance().getKeyRing().has(KeyRing.BIKE);
	}

	/** The bike is put away inside buildings, and got out again on leaving. */
	public boolean isRiding() {
		return bikeOut && hasBike() && !player.getMap().isIndoors();
	}

	private void toggleBike() {
		if (!hasBike())
			message = "You don't have a bike yet.";
		else if (player.getMap().isIndoors())
			message = "You can't ride a bike in here!";
		else
			bikeOut = !bikeOut;
	}

	/** Boulders are too heavy to do more than walk behind. */
	private MoveSpeed chooseSpeed(boolean pushing) {
		if (pushing)
			return MoveSpeed.WALK;
		if (isRiding())
			return MoveSpeed.BIKE;
		return heldKeys.isHeld(GameAction.RUN) ? MoveSpeed.RUN : MoveSpeed.WALK;
	}

	public Direction getSlideDirection() {
		return slideDirection;
	}

	/** How much of the current slide is left, from 1 (just started) to 0 (finished). */
	public double getSlideRemaining(long now) {
		if (!isSliding(now))
			return 0;
		return 1 - (now - slideStartMillis) / (double) getSlideMillis();
	}

	public int getSlideDistance() {
		return slideDistance;
	}

	/** True while the current slide is rolling a boulder along in front of the player. */
	public boolean isPushingBoulder(long now) {
		return pushingBoulder && isSliding(now);
	}

	public long getTeleportedAtMillis() {
		return teleportedAtMillis;
	}

	public long getPartyHurtAtMillis() {
		return partyHurtAtMillis;
	}

	private static Direction toDirection(GameAction action) {
		if (action == GameAction.MOVE_LEFT)
			return Direction.LEFT;
		if (action == GameAction.MOVE_RIGHT)
			return Direction.RIGHT;
		if (action == GameAction.MOVE_UP)
			return Direction.UP;
		if (action == GameAction.MOVE_DOWN)
			return Direction.DOWN;
		return null;
	}

	/** Takes one step. A step within the same room slides; a door or teleporter cuts instead. */
	private void attemptMove(Direction direction, long now) {
		GameMap mapBefore = player.getMap();
		int xBefore = player.getXPos();
		int yBefore = player.getYPos();
		Unit ahead;
		boolean boulderAhead;
		try {
			ahead = mapBefore.get(xBefore, yBefore).getAdjacent(direction);
			boulderAhead = ahead.getCharacter() instanceof Boulder;
			player.move(direction);
		} catch (InvalidMoveException ex) {
			blockedDirection = direction;
			if (!"Invalid Move".equals(ex.getError()))
				message = ex.getError();
			return;
		}
		boolean moved = player.getMap() != mapBefore || player.getXPos() != xBefore || player.getYPos() != yBefore;
		if (!moved)
			return;
		lastMoveAtMillis = now;
		boolean teleported = ahead instanceof Teleporter;
		if (teleported)
			teleportedAtMillis = now;
		if (player.getMap().get(player.getXPos(), player.getYPos()) instanceof HazardTile)
			partyHurtAtMillis = now;
		pushingBoulder = boulderAhead;
		slideSpeed = chooseSpeed(boulderAhead);
		if (player.getMap() == mapBefore && !teleported) {
			slideDirection = direction;
			slideStartMillis = now;
			slideDistance = Math.abs(player.getXPos() - xBefore) + Math.abs(player.getYPos() - yBefore);
		} else {
			slideDirection = null;
		}
	}

	/** Acts on what the last step or interaction set off: a battle, the shop, or a message. */
	private void checkPendingWorldMapEffects(long now) {
		GameManager manager = GameManager.getInstance();
		if (gameMode == GameMode.WORLD_MAP && manager.isBattlePending() && !isSliding(now)) {
			boolean escapable = manager.isPendingBattleEscapable();
			MapCoordinate sourceNpc = manager.getPendingSourceNpc();
			manager.clearPendingBattle();
			startBattle(escapable, sourceNpc);
		}
		Menu pendingMenu = gameMode == GameMode.WORLD_MAP ? manager.consumePendingMenu() : null;
		if (pendingMenu != null) {
			setActiveMenu(pendingMenu);
			gameMode = GameMode.MENU;
		}
		if (manager.isMessagePending())
			message = manager.consumePendingMessage();
	}

	private void startBattle(boolean escapable, MapCoordinate sourceNpc) {
		returnToBattle = false;
		battleEndHandled = false;
		queuedDirection = null;
		slideDirection = null;
		TrainerType trainerType = sourceNpc != null ? TrainerType.forRoomId(sourceNpc.mapId) : null;
		Combatant enemyCombatant;
		if (trainerType != null) {
			enemyType = trainerType.getSpriteType();
			enemyCombatant = trainerType.newCombatant();
		} else {
			WildArea area = WildArea.forRoom(player.getMap().getRoomName());
			enemyType = area != null ? area.randomSpecies() : EnemyType.random();
			enemyCombatant = area != null ? area.newCombatant(enemyType) : enemyType.newCombatant();
		}
		battle = new Battle(
			GameManager.getInstance().getParty(),
			enemyCombatant,
			escapable,
			sourceNpc
		);
		if (trainerType != null)
			battle.setEnemyMoveSelector(new SmartMoveSelector());
		GameManager.getInstance().setBattle(battle);
		GameManager.getInstance().getBattleMenu().select(0); // or it would open on Run after running away
		setActiveMenu(GameManager.getInstance().getBattleMenu());
		gameMode = GameMode.BATTLE;
	}

	/** True while a menu opened from the battle menu (moves, bag, party) is showing mid-battle. */
	private boolean inBattleSubmenu() {
		return returnToBattle && battle != null && battle.isActive();
	}

	private void backToBattleMenu() {
		setActiveMenu(GameManager.getInstance().getBattleMenu());
		gameMode = GameMode.BATTLE;
		returnToBattle = false;
	}

	private void returnToWorldIfBattleEnded() {
		// Messages from menus opened later on also come through here; the ending only counts once.
		if (battle == null || battle.isActive() || battleEndHandled && gameMode != GameMode.BATTLE)
			return;
		if (!battleEndHandled)
			queueFollowUps();
		battleEndHandled = true;
		// The battle can end from inside one of its submenus (a winning attack, say). Drop the
		// way back to it, or Left in a later overworld menu would reopen the finished battle.
		returnToBattle = false;
		MapCoordinate sourceNpc = battle.getSourceNpc();
		if (battle.getState() == BattleState.PLAYER_LOST) {
			message = battle.getPlayer().getName() + " was defeated by " + battle.getEnemy().getName() + "!";
			gameMode = GameMode.GAME_OVER;
		} else if (battle.getState() == BattleState.PLAYER_WON
				&& sourceNpc != null && TrainerType.isFinalTrainerRoom(sourceNpc.mapId)) {
			gameMode = GameMode.GAME_COMPLETE;
		} else {
			setActiveMenu(GameManager.getInstance().getMainMenu());
			gameMode = GameMode.WORLD_MAP;
		}
	}

	/** Lines up what winning did for the party beyond what the battle's own message says. */
	private void queueFollowUps() {
		for (Growth growth : battle.getGrowths()) {
			if (growth.getMember() != battle.getPlayer())
				followUps.add(now -> message = growth.getNameBefore() + ": " + growth.describe());
			if (growth.isEvolved())
				followUps.add(now -> startEvolution(growth, now));
		}
		TrainerType trainer = battle.getSourceNpc() != null ? TrainerType.forRoomId(battle.getSourceNpc().mapId) : null;
		if (battle.getState() == BattleState.PLAYER_WON && trainer != null && trainer.getVictoryText() != null)
			followUps.add(now -> message = trainer.getVictoryText());
	}

	/** Moves on to the next message or scene; an evolution can't be skipped before its reveal. */
	private void showNextFollowUp(long now) {
		if (gameMode == GameMode.EVOLUTION) {
			if (!evolutionRevealed || now - evolutionStartMillis < EVOLUTION_REVEAL_MILLIS + EVOLUTION_PAUSE_MILLIS)
				return;
			gameMode = modeAfterEvolution;
			evolution = null;
		}
		message = null;
		if (!followUps.isEmpty())
			followUps.poll().accept(now);
	}

	private void startEvolution(Growth growth, long now) {
		evolution = growth;
		evolutionStartMillis = now;
		evolutionRevealed = false;
		modeAfterEvolution = gameMode;
		gameMode = GameMode.EVOLUTION;
		message = "What? " + growth.getNameBefore() + " is evolving!";
	}

	private void revealEvolution() {
		evolutionRevealed = true;
		Evolution gains = Evolution.of(evolution.getNameBefore());
		message = evolution.getNameBefore() + " evolved into " + evolution.getMember().getName() + "!  HP +"
				+ gains.getHealthGain() + "   ATK +" + gains.getAttackGain() + "   DEF +" + gains.getDefenseGain();
		SoundPlayer.play(SoundEffect.EVOLVE);
	}

	/** The evolution being shown, or null. */
	public Growth getEvolution() {
		return evolution;
	}

	public long getEvolutionStartMillis() {
		return evolutionStartMillis;
	}

	public boolean isEvolutionRevealed() {
		return evolutionRevealed;
	}

	/** True when CONFIRM will show something more, so the screen can say so. */
	public boolean hasMoreToShow() {
		return gameMode == GameMode.EVOLUTION ? evolutionRevealed : !followUps.isEmpty();
	}

	private void setActiveMenu(Menu menu) {
		activeMenu = menu;
		GameManager.getInstance().setActiveMenu(menu);
	}
}
