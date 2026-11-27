package com.d3games.gameui;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import com.d3games.engine.GameManager;
import com.d3games.engine.GameMessage;
import com.d3games.engine.InvalidMoveException;
import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.BattleState;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.map.MapCoordinate;
import com.d3games.engine.map.Player;
import com.d3games.engine.menu.AttackMenu;
import com.d3games.engine.menu.HealMenu;
import com.d3games.engine.menu.InventoryMenu;
import com.d3games.engine.menu.Menu;
import com.d3games.engine.menu.PartyMenu;
import com.d3games.engine.menu.ReviveMenu;
import com.d3games.engine.menu.ShopMenu;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.engine.sound.SoundPlayer;

public class GameController extends KeyAdapter {
	private final Runnable onChange;
	private final KeyBindings keyBindings = KeyBindings.getInstance();

	private Menu activeMenu;
	private Battle battle;
	private EnemyType enemyType = EnemyType.ANGRY_DOG;
	private Player player;
	private String message;
	private boolean returnToBattle;
	private GameMode gameMode;
	private long lastMoveAtMillis;
	private long enemyHitAtMillis;
	private long playerHitAtMillis;

	public GameController(Runnable onChange) {
		this(onChange, false);
	}

	public GameController(Runnable onChange, boolean skipTitleScreen) {
		this.onChange = onChange;
		GameManager gameManager = GameManager.getInstance();
		player = gameManager.getPlayer();
		battle = gameManager.getBattle();
		activeMenu = gameManager.getActiveMenu();
		gameMode = skipTitleScreen ? GameMode.WORLD_MAP : GameMode.TITLE;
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
		message = null;
		GameAction action = keyBindings.resolve(e.getKeyCode());
		long now = System.currentTimeMillis();

		boolean trackingBattleHp = gameMode == GameMode.BATTLE && battle != null && battle.isActive();
		Combatant playerBeforeHit = trackingBattleHp ? battle.getPlayer() : null;
		int playerHpBefore = trackingBattleHp ? playerBeforeHit.getHealth() : 0;
		int enemyHpBefore = trackingBattleHp ? battle.getEnemy().getHealth() : 0;

		try {
			if (gameMode == GameMode.TITLE) {
				if (action == GameAction.CONFIRM)
					gameMode = GameMode.WORLD_MAP;
			}
			else if (gameMode == GameMode.WORLD_MAP) {
				if (action == GameAction.MOVE_LEFT)
					player.moveLeft();
				else if (action == GameAction.MOVE_RIGHT)
					player.moveRight();
				else if (action == GameAction.MOVE_UP)
					player.moveUp();
				else if (action == GameAction.MOVE_DOWN)
					player.moveDown();
				else if (action == GameAction.CONFIRM)
					message = player.engage();
				else if (action == GameAction.MENU) {
					setActiveMenu(GameManager.getInstance().getMainMenu());
					gameMode = GameMode.MENU;
				}
				else if (action == GameAction.BATTLE)
					startBattle(true, null);

				if (action == GameAction.MOVE_LEFT || action == GameAction.MOVE_RIGHT
						|| action == GameAction.MOVE_UP || action == GameAction.MOVE_DOWN)
					lastMoveAtMillis = now;

				if (gameMode == GameMode.WORLD_MAP && GameManager.getInstance().isBattlePending()) {
					boolean escapable = GameManager.getInstance().isPendingBattleEscapable();
					MapCoordinate sourceNpc = GameManager.getInstance().getPendingSourceNpc();
					GameManager.getInstance().clearPendingBattle();
					startBattle(escapable, sourceNpc);
				}
				if (gameMode == GameMode.WORLD_MAP && GameManager.getInstance().isShopPending()) {
					GameManager.getInstance().clearPendingShop();
					setActiveMenu(new ShopMenu());
					gameMode = GameMode.MENU;
				}
				if (GameManager.getInstance().isMessagePending())
					message = GameManager.getInstance().consumePendingMessage();
			}
			else if (gameMode == GameMode.MENU || gameMode == GameMode.BATTLE) {
				if (action == GameAction.MENU) {
					if (returnToBattle) {
						setActiveMenu(GameManager.getInstance().getBattleMenu());
						gameMode = GameMode.BATTLE;
						returnToBattle = false;
					}
					else {
						setActiveMenu(GameManager.getInstance().getMainMenu());
						gameMode = GameMode.WORLD_MAP;
					}
				}
				else if (action == GameAction.BATTLE) {
					setActiveMenu(GameManager.getInstance().getBattleMenu());
					gameMode = GameMode.BATTLE;
				}
				else if (action == GameAction.MOVE_UP) {
					activeMenu.up();
					SoundPlayer.play(SoundEffect.MENU_MOVE);
				}
				else if (action == GameAction.MOVE_DOWN) {
					activeMenu.down();
					SoundPlayer.play(SoundEffect.MENU_MOVE);
				}
				else if (action == GameAction.MOVE_RIGHT)
					activeMenu.accessSelected();
				else if (action == GameAction.CONFIRM)
					activeMenu.triggerSelected();
				else if (action == GameAction.MOVE_LEFT) {
					if (returnToBattle) {
						setActiveMenu(GameManager.getInstance().getBattleMenu());
						gameMode = GameMode.BATTLE;
						returnToBattle = false;
					}
					else
						setActiveMenu(activeMenu.back());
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
		} catch (Menu newMenu) {
			setActiveMenu(newMenu);
			SoundPlayer.play(SoundEffect.MENU_SELECT);
			if (newMenu instanceof InventoryMenu) {
				if (gameMode == GameMode.BATTLE) {
					gameMode = GameMode.MENU;
					returnToBattle = true;
				}
			} else if (newMenu instanceof AttackMenu) {
				returnToBattle = true;
			} else if (newMenu instanceof PartyMenu) {
				if (gameMode == GameMode.BATTLE) {
					gameMode = GameMode.MENU;
					returnToBattle = true;
				}
			}
		} catch (GameMessage gameMessage) {
			message = gameMessage.getMessage();
			boolean menuTiedToBattleAction = activeMenu instanceof InventoryMenu || activeMenu instanceof HealMenu
					|| activeMenu instanceof ReviveMenu || activeMenu instanceof AttackMenu
					|| activeMenu instanceof PartyMenu;
			if (returnToBattle && menuTiedToBattleAction && battle != null && battle.isActive()) {
				setActiveMenu(GameManager.getInstance().getBattleMenu());
				gameMode = GameMode.BATTLE;
				returnToBattle = false;
			}
			returnToWorldIfBattleEnded();
		}

		if (trackingBattleHp && battle != null) {
			if (battle.getEnemy().getHealth() < enemyHpBefore)
				enemyHitAtMillis = now;
			if (battle.getPlayer() == playerBeforeHit && battle.getPlayer().getHealth() < playerHpBefore)
				playerHitAtMillis = now;
		}
		onChange.run();
	}

	private void startBattle(boolean escapable, MapCoordinate sourceNpc) {
		TrainerType trainerType = sourceNpc != null ? TrainerType.forRoomId(sourceNpc.mapId) : null;
		Combatant enemyCombatant;
		if (trainerType != null) {
			enemyType = trainerType.getSpriteType();
			enemyCombatant = trainerType.newCombatant();
		} else {
			enemyType = EnemyType.random();
			enemyCombatant = enemyType.newCombatant();
		}
		battle = new Battle(
			GameManager.getInstance().getParty(),
			enemyCombatant,
			escapable,
			sourceNpc
		);
		GameManager.getInstance().setBattle(battle);
		setActiveMenu(GameManager.getInstance().getBattleMenu());
		gameMode = GameMode.BATTLE;
	}

	private void returnToWorldIfBattleEnded() {
		if (battle == null || battle.isActive())
			return;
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

	private void setActiveMenu(Menu menu) {
		activeMenu = menu;
		GameManager.getInstance().setActiveMenu(menu);
	}
}
