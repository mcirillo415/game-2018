package com.d3games.gameui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Toolkit;

import javax.swing.JPanel;
import javax.swing.Timer;

import com.d3games.engine.battle.Battle;
import com.d3games.engine.map.GameMap;
import com.d3games.engine.map.Player;
import com.d3games.engine.map.Unit;
import com.d3games.engine.menu.AttackMenu;
import com.d3games.engine.menu.Menu;

public class GameScreen extends JPanel {
	private static final long serialVersionUID = 1L;

	private static final int MARGIN = 45;
	private static final int MAIN_BOX_SIZE = 260;
	private static final int MAIN_BOX_BOTTOM = MARGIN + MAIN_BOX_SIZE;
	private static final int BOX_GAP = 10;
	private static final int BATTLE_MENU_HEIGHT = 140;
	private static final int BATTLE_MENU_BOTTOM = MAIN_BOX_BOTTOM + BOX_GAP + BATTLE_MENU_HEIGHT;
	private static final int MESSAGE_Y = BATTLE_MENU_BOTTOM + 22;
	private static final int MESSAGE_LINE_HEIGHT = 16;
	private static final int PANEL_WIDTH = MARGIN * 2 + MAIN_BOX_SIZE;
	private static final int PANEL_HEIGHT = MESSAGE_Y + MESSAGE_LINE_HEIGHT * 2 + 15;

	private static final int ANIMATION_TICK_MS = 33;
	private static final int WALK_ANIMATION_WINDOW_MS = 220;
	private static final int WALK_BOB_PERIOD_MS = 140;
	private static final int WALK_BOB_AMPLITUDE_PX = 2;
	private static final int IDLE_BOB_PERIOD_MS = 1200;
	private static final int IDLE_BOB_AMPLITUDE_PX = 2;
	private static final int ATTACK_LUNGE_WINDOW_MS = 300;
	private static final int ATTACK_LUNGE_PX = 14;

	private final GameController controller;
	private final Timer animationTimer;

	public GameScreen() {
		this(false);
	}

	public GameScreen(boolean skipTitleScreen) {
		controller = new GameController(this::repaint, skipTitleScreen);
		addKeyListener(controller);
		setFocusable(true);
		setBackground(Color.BLACK);
		setDoubleBuffered(true);
		setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
		animationTimer = new Timer(ANIMATION_TICK_MS, e -> repaint());
		animationTimer.start();
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(PANEL_WIDTH, PANEL_HEIGHT);
	}

	public void paint(Graphics g) {
		super.paint(g);
		Graphics2D g2d = (Graphics2D) g;
		g2d.setFont(getFont());

		GameMode gameMode = controller.getGameMode();
		if (gameMode == GameMode.TITLE) {
			paintTitleScreen(g2d);
			Toolkit.getDefaultToolkit().sync();
			g.dispose();
			return;
		}

		Player player = controller.getPlayer();
		GameMap playerMap = player.getMap();

		String worldName = playerMap.getWorldName();
		if (worldName != null && !worldName.isEmpty()) {
			String roomLabel = playerMap.getRoomName() != null
					? playerMap.getRoomName()
					: "Map " + playerMap.getId();
			g2d.setColor(Color.WHITE);
			g2d.drawString(worldName + " - " + roomLabel, MARGIN + 5, 22);
		}

		g2d.setColor(Color.WHITE);
		g2d.drawRect(MARGIN, MARGIN, MAIN_BOX_SIZE, MAIN_BOX_SIZE);

		if (gameMode == GameMode.WORLD_MAP) {
			paintMapPlayerFixed(playerMap, player, g2d);
		} else if (gameMode == GameMode.MENU) {
			paintMenu(controller.getActiveMenu(), g2d);
		} else if (gameMode == GameMode.BATTLE) {
			paintBattleGraphics(player, controller.getBattle(), controller.getEnemyType(), g2d);
			paintBattleMenu(controller.getActiveMenu(), g2d);
		} else if (gameMode == GameMode.GAME_OVER) {
			paintGameOver(g2d);
		} else if (gameMode == GameMode.GAME_COMPLETE) {
			paintGameComplete(g2d);
		}

		String message = controller.getMessage();
		if (message != null) {
			g2d.setColor(Color.WHITE);
			drawWrapped(g2d, message, MARGIN + 5, MESSAGE_Y, MAIN_BOX_SIZE - 10, MESSAGE_LINE_HEIGHT);
		}

		Toolkit.getDefaultToolkit().sync();
		g.dispose();
	}

	private void paintTitleScreen(Graphics2D g2d) {
		g2d.setColor(Color.WHITE);
		g2d.drawString("GAME TITLE", MARGIN + 75, PANEL_HEIGHT / 2 - 20);
		g2d.drawString("Press CONFIRM to start", MARGIN + 40, PANEL_HEIGHT / 2 + 10);
	}

	private static int idleBobOffset(long nowMillis, int phaseMillis) {
		double t = Math.floorMod(nowMillis + phaseMillis, (long) IDLE_BOB_PERIOD_MS) / (double) IDLE_BOB_PERIOD_MS;
		return (int) Math.round(Math.sin(t * 2 * Math.PI) * IDLE_BOB_AMPLITUDE_PX);
	}

	private static int walkBobOffset(long nowMillis) {
		double t = Math.floorMod(nowMillis, (long) WALK_BOB_PERIOD_MS) / (double) WALK_BOB_PERIOD_MS;
		return (int) Math.round(Math.abs(Math.sin(t * Math.PI)) * WALK_BOB_AMPLITUDE_PX);
	}

	private static int lungeOffset(long nowMillis, long actionAtMillis, int direction) {
		long elapsed = nowMillis - actionAtMillis;
		if (actionAtMillis <= 0 || elapsed < 0 || elapsed >= ATTACK_LUNGE_WINDOW_MS)
			return 0;
		double t = elapsed / (double) ATTACK_LUNGE_WINDOW_MS;
		return (int) Math.round(Math.sin(t * Math.PI) * ATTACK_LUNGE_PX) * direction;
	}

	private void drawWrapped(Graphics2D g2d, String text, int x, int y, int maxWidth, int lineHeight) {
		FontMetrics metrics = g2d.getFontMetrics();
		StringBuilder line = new StringBuilder();
		int lineY = y;
		for (String word : text.split(" ")) {
			String candidate = line.length() == 0 ? word : line + " " + word;
			if (metrics.stringWidth(candidate) > maxWidth && line.length() > 0) {
				g2d.drawString(line.toString(), x, lineY);
				lineY += lineHeight;
				line = new StringBuilder(word);
			} else {
				line = new StringBuilder(candidate);
			}
		}
		if (line.length() > 0)
			g2d.drawString(line.toString(), x, lineY);
	}

	private void paintMenu(Menu activeMenu, Graphics2D g2d) {
		g2d.fillRect(MARGIN + 5, MARGIN + 5, MAIN_BOX_SIZE - 10, MAIN_BOX_SIZE - 10);
		g2d.setColor(Color.BLACK);
		int counter = 0;
		for (String item : activeMenu.getDisplayNames()) {
			String selector = counter == activeMenu.getSelectedIndex() ? "> " : "    ";
			g2d.drawString(selector + item, MARGIN + 30, MARGIN + 30 + 25 * counter);
			counter++;
		}
	}

	private void paintGameOver(Graphics2D g2d) {
		g2d.setColor(Color.BLACK);
		g2d.fillRect(MARGIN + 5, MARGIN + 5, MAIN_BOX_SIZE - 10, MAIN_BOX_SIZE - 10);
		g2d.setColor(Color.RED);
		g2d.drawString("GAME OVER", MARGIN + 80, MARGIN + 120);
		g2d.setColor(Color.WHITE);
		g2d.drawString("Press CONFIRM to continue", MARGIN + 50, MARGIN + 150);
	}

	private void paintGameComplete(Graphics2D g2d) {
		g2d.setColor(Color.BLACK);
		g2d.fillRect(MARGIN + 5, MARGIN + 5, MAIN_BOX_SIZE - 10, MAIN_BOX_SIZE - 10);
		g2d.setColor(Color.GREEN);
		g2d.drawString("GAME COMPLETE!", MARGIN + 55, MARGIN + 110);
		g2d.setColor(Color.WHITE);
		g2d.drawString("You defeated every corridor", MARGIN + 45, MARGIN + 135);
		g2d.drawString("trainer!", MARGIN + 95, MARGIN + 152);
		g2d.drawString("Press CONFIRM to continue", MARGIN + 50, MARGIN + 177);
	}

	private void paintBattleMenu(Menu activeMenu, Graphics2D g2d) {
		int menuX = MARGIN;
		int menuY = MAIN_BOX_BOTTOM + BOX_GAP;

		g2d.setColor(Color.WHITE);
		g2d.drawRect(menuX, menuY, MAIN_BOX_SIZE, BATTLE_MENU_HEIGHT);
		g2d.setColor(Color.BLACK);
		g2d.fillRect(menuX + 2, menuY + 2, MAIN_BOX_SIZE - 4, BATTLE_MENU_HEIGHT - 4);
		g2d.setColor(Color.WHITE);
		String title = activeMenu instanceof AttackMenu ? "SELECT ATTACK" : "BATTLE";
		g2d.drawString(title, menuX + 15, menuY + 22);
		g2d.drawLine(menuX + 10, menuY + 30, menuX + MAIN_BOX_SIZE - 10, menuY + 30);

		int rowY = menuY + 52;
		int counter = 0;
		for (String item : activeMenu.getDisplayNames()) {
			String selector = counter == activeMenu.getSelectedIndex() ? "> " : "   ";
			g2d.drawString(selector + item, menuX + 20, rowY);
			rowY += 24;
			counter++;
		}
	}

	private void paintBattleGraphics(Player player, Battle battle, EnemyType enemyType, Graphics2D g2d) {
		FontMetrics metrics = g2d.getFontMetrics();
		int boxRight = MARGIN + MAIN_BOX_SIZE - 10;
		long now = System.currentTimeMillis();

		int enemyBob = idleBobOffset(now, 500);
		int enemyLunge = lungeOffset(now, controller.getPlayerHitAtMillis(), -1);
		g2d.drawImage(ImageResources.getBattleEnemyImage(enemyType),
				MARGIN + 165 + enemyLunge, MARGIN + 25 + enemyBob, 64, 64, this);

		int playerBob = idleBobOffset(now, 0);
		int playerLunge = lungeOffset(now, controller.getEnemyHitAtMillis(), 1);
		EnemyType activeSpecies = battle != null ? EnemyType.fromDisplayName(battle.getPlayer().getName()) : null;
		if (activeSpecies != null)
			g2d.drawImage(ImageResources.getBattleEnemyImage(activeSpecies),
					MARGIN + 30 + playerLunge, MARGIN + 150 + playerBob, 64, 64, this);
		else
			g2d.drawImage(ImageResources.getImage(player),
					MARGIN + 30 + playerLunge, MARGIN + 150 + playerBob, 64, 64, this);

		String enemyLabel = battle != null
				? battle.getEnemy().getName() + " Lv" + battle.getEnemy().getLevel()
				: "ENEMY";
		g2d.drawString(enemyLabel, boxRight - metrics.stringWidth(enemyLabel), MARGIN + 110);
		g2d.drawString(battle != null ? battle.getPlayer().getName() : "PLAYER", MARGIN + 30, MARGIN + 232);

		if (battle != null) {
			String enemyHp = "HP " + battle.getEnemy().getHealth() + "/" + battle.getEnemy().getMaximumHealth();
			g2d.drawString(enemyHp, boxRight - metrics.stringWidth(enemyHp), MARGIN + 125);
			g2d.drawString("Lv" + battle.getPlayer().getLevel() + "  HP " + battle.getPlayer().getHealth() + "/"
					+ battle.getPlayer().getMaximumHealth(), MARGIN + 30, MARGIN + 247);
		}
	}

	@SuppressWarnings("unused")
	private void paintFixedMap(GameMap playerMap, Player player, Graphics2D g2d) {
		for (int i = 0; i < playerMap.getWidth(); i++) {
			for (int j = 0; j < playerMap.getHeight(); j++) {
				if (playerMap.get(i, j) != null) {
					Unit unit = playerMap.get(i, j);
					g2d.drawImage(ImageResources.getImage(unit), i * 50, j * 50, this);
					if (unit.hasCharacter())
						g2d.drawImage(ImageResources.getImage(unit.getCharacter()),
								i * 50, j * 50, this);
				}
			}
		}
		g2d.drawImage(ImageResources.getImage(player), player.getXPos() * 50,
				player.getYPos() * 50, this);
	}

	private void paintMapPlayerFixed(GameMap playerMap, Player player, Graphics2D g2d) {
		long now = System.currentTimeMillis();
		for (int i = -2; i < 3; i++) {
			for (int j = -2; j < 3; j++) {
				if (playerMap.get(player.getXPos() + i, player.getYPos() + j) != null) {
					Unit unit = playerMap.get(player.getXPos() + i, player.getYPos() + j);
					g2d.drawImage(ImageResources.getImage(unit), (i + 3) * 50, (j + 3) * 50, this);
					if (unit.hasCharacter()) {
						int phase = System.identityHashCode(unit) % IDLE_BOB_PERIOD_MS;
						int bob = idleBobOffset(now, phase);
						g2d.drawImage(ImageResources.getImage(unit.getCharacter()),
								(i + 3) * 50, (j + 3) * 50 + bob, this);
					}
				}
			}
		}
		boolean walking = now - controller.getLastMoveAtMillis() < WALK_ANIMATION_WINDOW_MS;
		int playerBob = walking ? -walkBobOffset(now) : idleBobOffset(now, 0);
		g2d.drawImage(ImageResources.getImage(player, now, walking), 3 * 50, 3 * 50 + playerBob, this);
	}
}
