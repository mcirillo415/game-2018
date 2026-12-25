package com.d3games.gameui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.Timer;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Evolution;
import com.d3games.engine.battle.Growth;
import com.d3games.engine.battle.Learnset;
import com.d3games.engine.battle.Combo;
import com.d3games.engine.battle.Move;
import com.d3games.engine.battle.MoveKind;
import com.d3games.engine.battle.StatusEffect;
import com.d3games.engine.map.Boulder;
import com.d3games.engine.map.Direction;
import com.d3games.engine.map.GameMap;
import com.d3games.engine.map.Player;
import com.d3games.engine.map.Unit;
import com.d3games.engine.menu.MemberStatsMenu;
import com.d3games.engine.menu.ComboMenu;
import com.d3games.engine.menu.ComboPreview;
import com.d3games.engine.menu.MovePreview;
import com.d3games.toolkit.input.KeyBindings;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.ui.Ui;

/**
 * Draws the whole game onto a fixed logical canvas (LOGICAL_WIDTH x LOGICAL_HEIGHT), which is then
 * scaled to fit the window. Every position below is in logical pixels, so the layout never has to
 * care how big the window actually is.
 */
public class GameScreen extends JPanel {
	private static final long serialVersionUID = 1L;

	public static final String GAME_TITLE = "PokeClone Project";

	static final int TILE = 50;
	static final int VIEW_COLS = 9;
	static final int VIEW_ROWS = 7;
	private static final int PAD = 15;
	private static final int SCENE_X = PAD;
	private static final int SCENE_Y = PAD;
	private static final int SCENE_W = VIEW_COLS * TILE;
	private static final int SCENE_H = VIEW_ROWS * TILE;
	private static final int BOTTOM_Y = SCENE_Y + SCENE_H + 10;
	private static final int BOTTOM_H = 110;
	private static final int BATTLE_MENU_W = 190;
	static final int LOGICAL_WIDTH = SCENE_W + 2 * PAD;
	static final int LOGICAL_HEIGHT = BOTTOM_Y + BOTTOM_H + 14;
	private static final int BATTLE_SPRITE = 2 * TILE;

	private static final int ANIMATION_TICK_MS = 16;
	private static final int WALK_ANIMATION_WINDOW_MS = 220;
	private static final int WALK_BOB_PERIOD_MS = 140;
	private static final int WALK_BOB_AMPLITUDE_PX = 2;
	private static final int IDLE_BOB_PERIOD_MS = 1200;
	private static final int IDLE_BOB_AMPLITUDE_PX = 2;
	private static final int ATTACK_LUNGE_WINDOW_MS = 300;
	private static final int ATTACK_LUNGE_PX = 18;
	/** How far the player sits above the ground when riding. */
	private static final int BIKE_SEAT_PX = 8;
	private static final int LEDGE_HOP_PX = 20;
	private static final int HURT_FLASH_MS = 300;

	private final GameController controller;
	private final Timer animationTimer;
	private final KeyBindings<GameAction> keys;

	private GameMode previousMode;
	private int previousMapId = -1;
	private long previousTeleportMillis;
	private long transitionStartMillis;
	private int transitionDurationMillis;
	private Color transitionColor = Color.BLACK;

	public GameScreen() {
		this(false);
	}

	public GameScreen(boolean skipTitleScreen) {
		controller = new GameController(this::repaint, skipTitleScreen);
		keys = controller.getKeyBindings();
		addKeyListener(controller);
		setFocusable(true);
		addFocusListener(new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {
				controller.releaseAllKeys();
			}
		});
		setBackground(Color.BLACK);
		setDoubleBuffered(true);
		animationTimer = new Timer(ANIMATION_TICK_MS, e -> {
			controller.tick(System.currentTimeMillis());
			repaint();
		});
		animationTimer.start();
	}

	/** Opens at the largest of a few comfortable zoom levels that still fits on the screen. */
	@Override
	public Dimension getPreferredSize() {
		double scale = 1.0;
		if (!GraphicsEnvironment.isHeadless()) {
			Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
			for (double candidate : new double[] { 2.0, 1.75, 1.5, 1.25 }) {
				if (LOGICAL_HEIGHT * candidate <= screen.height * 0.85
						&& LOGICAL_WIDTH * candidate <= screen.width * 0.9) {
					scale = candidate;
					break;
				}
			}
		}
		return new Dimension((int) (LOGICAL_WIDTH * scale), (int) (LOGICAL_HEIGHT * scale));
	}

	@Override
	public void paint(Graphics g) {
		super.paint(g);
		Graphics2D g2d = (Graphics2D) g.create();
		double scale = Math.min(getWidth() / (double) LOGICAL_WIDTH, getHeight() / (double) LOGICAL_HEIGHT);
		g2d.translate((getWidth() - LOGICAL_WIDTH * scale) / 2, (getHeight() - LOGICAL_HEIGHT * scale) / 2);
		g2d.scale(scale, scale);
		g2d.clipRect(0, 0, LOGICAL_WIDTH, LOGICAL_HEIGHT);
		renderLogical(g2d, System.currentTimeMillis());
		g2d.dispose();
		Toolkit.getDefaultToolkit().sync();
	}

	/** Draws one frame at logical size; separate from paint so it can be rendered off-screen. */
	void renderLogical(Graphics2D g2d, long now) {
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g2d.setFont(Ui.BODY);

		g2d.setPaint(new GradientPaint(0, 0, new Color(16, 18, 34), 0, LOGICAL_HEIGHT, new Color(34, 26, 52)));
		g2d.fillRect(0, 0, LOGICAL_WIDTH, LOGICAL_HEIGHT);

		GameMode gameMode = controller.getGameMode();
		Player player = controller.getPlayer();
		int mapId = gameMode == GameMode.TITLE ? -1 : player.getMap().getId();
		updateTransition(gameMode, mapId, now);

		if (gameMode == GameMode.TITLE) {
			paintTitleScreen(g2d, now);
		} else {
			if (gameMode == GameMode.WORLD_MAP) {
				paintWorld(g2d, player, now);
				paintWorldHud(g2d, player.getMap());
				paintMessageOrHint(g2d, BOTTOM_Y, SCENE_W, worldHint());
			} else if (gameMode == GameMode.MENU) {
				paintMenuMode(g2d, player, now);
			} else if (gameMode == GameMode.BATTLE) {
				paintBattleScene(g2d, player, controller.getBattle(), controller.getEnemyType(), now);
				paintBattleBottom(g2d, controller.getActiveMenu(), controller.getBattle());
			} else if (gameMode == GameMode.EVOLUTION) {
				paintEvolution(g2d, player, now);
			} else if (gameMode == GameMode.GAME_OVER) {
				paintEndScreen(g2d, player, now, "GAME OVER", new Color(240, 80, 70),
						"Your party will be healed.");
			} else if (gameMode == GameMode.GAME_COMPLETE) {
				paintEndScreen(g2d, player, now, "GAME COMPLETE!", new Color(110, 230, 120),
						"You are the Coast Champion!");
			}
		}
		paintTransition(g2d, now);
	}

	// ---------------------------------------------------------------- transitions

	private void updateTransition(GameMode mode, int mapId, long now) {
		if (previousMode != null) {
			if (previousMode == GameMode.TITLE && mode != GameMode.TITLE)
				startTransition(now, Color.BLACK, 600);
			else if (mode == GameMode.BATTLE && previousMode == GameMode.WORLD_MAP)
				startTransition(now, Color.WHITE, 500);
			else if (mode == GameMode.WORLD_MAP && previousMode == GameMode.BATTLE)
				startTransition(now, Color.BLACK, 400);
			else if (mode == GameMode.WORLD_MAP && previousMode == GameMode.MENU && mapId != previousMapId)
				startTransition(now, Color.BLACK, 1400); // a bus or train ride
			else if (mode == GameMode.WORLD_MAP && previousMode == GameMode.WORLD_MAP && mapId != previousMapId)
				startTransition(now, Color.BLACK, 350);
			if (controller.getTeleportedAtMillis() != previousTeleportMillis)
				startTransition(now, new Color(190, 170, 255), 500);
		}
		previousTeleportMillis = controller.getTeleportedAtMillis();
		previousMode = mode;
		previousMapId = mapId;
	}

	private void startTransition(long now, Color color, int durationMillis) {
		transitionStartMillis = now;
		transitionDurationMillis = durationMillis;
		transitionColor = color;
	}

	private void paintTransition(Graphics2D g2d, long now) {
		long elapsed = now - transitionStartMillis;
		if (transitionDurationMillis <= 0 || elapsed >= transitionDurationMillis)
			return;
		double t = elapsed / (double) transitionDurationMillis;
		int alpha = (int) Math.round(255 * (1 - t) * (1 - t));
		g2d.setColor(new Color(transitionColor.getRed(), transitionColor.getGreen(), transitionColor.getBlue(), alpha));
		g2d.fillRect(0, 0, LOGICAL_WIDTH, LOGICAL_HEIGHT);
	}

	// ---------------------------------------------------------------- shared pieces

	/** Location and Bones, laid over the top corners of the map view. */
	private void paintWorldHud(Graphics2D g2d, GameMap map) {
		Ui.hudPlate(g2d, locationName(map), SCENE_X + 8, SCENE_Y + 8, Ui.TEXT, false);
		Ui.hudPlate(g2d, bonesLabel(), SCENE_X + SCENE_W - 8, SCENE_Y + 8, Ui.ACCENT, true);
	}

	/** "World · Room", or just one of them when they match or the other is missing. */
	static String locationName(GameMap map) {
		String world = map.getWorldName();
		if (world != null && world.contains("."))
			world = world.substring(0, world.lastIndexOf('.'));
		String room = map.getRoomName();
		boolean hasWorld = world != null && !world.trim().isEmpty();
		boolean hasRoom = room != null && !room.trim().isEmpty();
		if (!hasRoom)
			return hasWorld ? Ui.titleCase(world) : "Map " + map.getId();
		if (!hasWorld || world.trim().equalsIgnoreCase(room.trim()))
			return Ui.titleCase(room);
		return Ui.titleCase(world) + "  ·  " + Ui.titleCase(room);
	}

	private static String bonesLabel() {
		return GameManager.getInstance().getWallet().getBalance() + " Bones";
	}

	private void paintMessageOrHint(Graphics2D g2d, int y, int width, String hint) {
		Ui.panel(g2d, SCENE_X, y, width, BOTTOM_H);
		String message = controller.getMessage();
		if (message != null) {
			g2d.setFont(Ui.BODY);
			Ui.wrappedText(g2d, message, SCENE_X + 16, y + 26, width - 32, BOTTOM_H - 20);
			if (controller.hasMoreToShow()) {
				String more = keys.keyName(GameAction.CONFIRM) + " ▶";
				g2d.setFont(Ui.SMALL);
				Ui.shadowedText(g2d, more, SCENE_X + width - 16 - g2d.getFontMetrics().stringWidth(more),
						y + BOTTOM_H - 12, Ui.ACCENT);
			}
		} else {
			g2d.setFont(Ui.BODY);
			g2d.setColor(Ui.TEXT_DIM);
			g2d.drawString(hint, SCENE_X + 16, y + BOTTOM_H / 2 + 5);
		}
	}

	private String worldHint() {
		return arrowsHint() + " Move   " + keys.keyName(GameAction.CONFIRM) + " Interact   "
				+ keys.keyName(GameAction.MENU) + " Menu   " + keys.keyName(GameAction.RUN) + " Run"
				+ (controller.hasBike() ? "   " + keys.keyName(GameAction.BIKE) + " Bike" : "");
	}

	private String menuHint() {
		return "↑↓ Choose   " + keys.keyName(GameAction.CONFIRM) + " Select   ← Back   "
				+ keys.keyName(GameAction.MENU) + " Close";
	}

	private String arrowsHint() {
		return "←↑↓→";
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

	/** The picture of a combatant: its dog sprite, or the player's own sprite for the starter. */
	private Image portraitOf(Combatant combatant, Player player, Direction facing) {
		EnemyType species = EnemyType.fromDisplayName(combatant.getName());
		return species != null ? ImageResources.getBattleEnemyImage(species) : ImageResources.getImage(player, facing);
	}

	private void dimScene(Graphics2D g2d) {
		g2d.setColor(new Color(6, 8, 18, 120));
		g2d.fillRect(SCENE_X, SCENE_Y, SCENE_W, SCENE_H);
	}

	// ---------------------------------------------------------------- title

	private void paintTitleScreen(Graphics2D g2d, long now) {
		int w = LOGICAL_WIDTH;
		int h = LOGICAL_HEIGHT;
		g2d.setPaint(new GradientPaint(0, 0, new Color(58, 92, 168), 0, h * 0.62f, new Color(168, 206, 240)));
		g2d.fillRect(0, 0, w, h);
		g2d.setColor(new Color(92, 156, 92));
		g2d.fillOval(-120, (int) (h * 0.55), w / 2 + 200, 260);
		g2d.setColor(new Color(78, 140, 80));
		g2d.fillOval(w / 2 - 60, (int) (h * 0.58), w / 2 + 200, 260);
		g2d.setPaint(new GradientPaint(0, h * 0.68f, new Color(104, 176, 92), 0, h, new Color(58, 118, 64)));
		g2d.fillRect(0, (int) (h * 0.68), w, h);

		g2d.setFont(Ui.TITLE);
		FontMetrics metrics = g2d.getFontMetrics();
		int titleWidth = metrics.stringWidth(GAME_TITLE);
		int titleX = (w - titleWidth) / 2;
		int titleY = 130;
		g2d.setColor(new Color(20, 24, 48));
		for (int dx = -3; dx <= 3; dx++)
			for (int dy = -3; dy <= 3; dy++)
				g2d.drawString(GAME_TITLE, titleX + dx, titleY + dy + 2);
		g2d.setPaint(new GradientPaint(0, titleY - 34, new Color(255, 236, 140), 0, titleY, new Color(255, 170, 50)));
		g2d.drawString(GAME_TITLE, titleX, titleY);

		int bob = idleBobOffset(now, 0);
		int spriteX = w / 2 - BATTLE_SPRITE / 2;
		int spriteY = (int) (h * 0.68) - BATTLE_SPRITE + 12;
		Ui.groundShadow(g2d, w / 2, spriteY + BATTLE_SPRITE - 6, 80, 16);
		g2d.drawImage(ImageResources.getImage(controller.getPlayer(), Direction.DOWN), spriteX, spriteY + bob, BATTLE_SPRITE,
				BATTLE_SPRITE, this);

		if ((now / 600) % 2 == 0) {
			g2d.setFont(Ui.HEADING);
			Ui.centeredText(g2d, "Press " + keys.keyName(GameAction.CONFIRM) + " to start", w / 2, h - 70, Color.WHITE);
		}
		g2d.setFont(Ui.BODY);
	}

	// ---------------------------------------------------------------- world

	private void paintWorld(Graphics2D g2d, Player player, long now) {
		GameMap map = player.getMap();
		Shape previousClip = g2d.getClip();
		g2d.clipRect(SCENE_X, SCENE_Y, SCENE_W, SCENE_H);
		g2d.setColor(new Color(10, 10, 16));
		g2d.fillRect(SCENE_X, SCENE_Y, SCENE_W, SCENE_H);

		// The player has already arrived on the new tile; while the slide plays, the camera lags
		// behind by the part of the step still to go, so the world glides past instead of jumping.
		int offsetX = 0;
		int offsetY = 0;
		double remaining = controller.getSlideRemaining(now);
		Direction slide = controller.getSlideDirection();
		if (remaining > 0 && slide != null) {
			int shift = (int) Math.round(remaining * TILE * controller.getSlideDistance());
			if (slide == Direction.LEFT)
				offsetX = -shift;
			else if (slide == Direction.RIGHT)
				offsetX = shift;
			else if (slide == Direction.UP)
				offsetY = -shift;
			else
				offsetY = shift;
		}

		List<int[]> boulders = new ArrayList<int[]>();
		int centerCol = VIEW_COLS / 2;
		int centerRow = VIEW_ROWS / 2;
		// Extra tiles all round, so the edge being slid into view is never blank.
		int extra = controller.getSlideDistance();
		for (int i = -centerCol - extra; i <= centerCol + extra; i++) {
			for (int j = -centerRow - extra; j <= centerRow + extra; j++) {
				int x = SCENE_X + (i + centerCol) * TILE + offsetX;
				int y = SCENE_Y + (j + centerRow) * TILE + offsetY;
				TileArt.paint(g2d, map, player.getXPos() + i, player.getYPos() + j, x, y, TILE, now);
				Unit unit = map.get(player.getXPos() + i, player.getYPos() + j);
				if (unit == null)
					continue;
				// The player's own tile holds the player as its character too. Skip it here so the
				// player is drawn once, below, with its walk animation; drawing it here as well
				// left a still, idle-bobbing ghost behind the walking sprite.
				if (unit.getCharacter() instanceof Boulder) {
					// One being pushed keeps its place just ahead of the player while the world slides by.
					boolean pushed = controller.isPushingBoulder(now) && isAhead(slide, i, j);
					int boulderX = pushed ? x - offsetX : x;
					int boulderY = pushed ? y - offsetY : y;
					boulders.add(new int[] { boulderX, boulderY });
				} else if (unit.hasCharacter() && unit.getCharacter() != player) {
					int phase = System.identityHashCode(unit) % IDLE_BOB_PERIOD_MS;
					Ui.groundShadow(g2d, x + TILE / 2, y + TILE - 5, 30, 8);
					g2d.drawImage(ImageResources.getMapImage(unit.getCharacter()), x, y + idleBobOffset(now, phase),
							TILE, TILE, this);
				}
			}
		}

		// Drawn after every tile, so the ground sliding past can't cover one being pushed.
		for (int[] boulder : boulders) {
			Ui.groundShadow(g2d, boulder[0] + TILE / 2, boulder[1] + TILE - 5, 38, 10);
			g2d.drawImage(ImageResources.getBoulderImage(), boulder[0], boulder[1], TILE, TILE, this);
		}

		boolean walking = controller.isSliding(now)
				|| now - controller.getLastMoveAtMillis() < WALK_ANIMATION_WINDOW_MS;
		int playerBob = walking ? -walkBobOffset(now) : idleBobOffset(now, 0);
		boolean riding = controller.isRiding();
		if (riding)
			playerBob = 0;
		if (remaining > 0 && controller.getSlideDistance() > 1)
			playerBob = -(int) Math.round(Math.sin(remaining * Math.PI) * LEDGE_HOP_PX);
		int playerX = SCENE_X + centerCol * TILE;
		int playerY = SCENE_Y + centerRow * TILE;
		Ui.groundShadow(g2d, playerX + TILE / 2, playerY + TILE - 5, 30, 8);
		if (riding) {
			g2d.drawImage(ImageResources.getImage(player), playerX, playerY + playerBob - BIKE_SEAT_PX, TILE, TILE, this);
			g2d.drawImage(ImageResources.getBikeImage(player.getGaze(), now, walking), playerX, playerY + playerBob,
					TILE, TILE, this);
		} else {
			// The legs move faster when running.
			long stride = controller.getSlideSpeed() == MoveSpeed.RUN ? now * 3 / 2 : now;
			g2d.drawImage(ImageResources.getImage(player, stride, walking), playerX, playerY + playerBob, TILE, TILE,
					this);
		}

		long sinceHurt = now - controller.getPartyHurtAtMillis();
		if (sinceHurt < HURT_FLASH_MS) {
			g2d.setColor(new Color(220, 30, 30, (int) (110 * (1 - sinceHurt / (double) HURT_FLASH_MS))));
			g2d.fillRect(SCENE_X, SCENE_Y, SCENE_W, SCENE_H);
		}

		// A soft vignette draws the eye to the middle of the view.
		g2d.setPaint(new GradientPaint(0, SCENE_Y, new Color(0, 0, 0, 70), 0, SCENE_Y + 40, new Color(0, 0, 0, 0)));
		g2d.fillRect(SCENE_X, SCENE_Y, SCENE_W, 40);
		g2d.setPaint(new GradientPaint(0, SCENE_Y + SCENE_H - 40, new Color(0, 0, 0, 0), 0, SCENE_Y + SCENE_H,
				new Color(0, 0, 0, 70)));
		g2d.fillRect(SCENE_X, SCENE_Y + SCENE_H - 40, SCENE_W, 40);

		g2d.setClip(previousClip);
		Ui.frame(g2d, SCENE_X, SCENE_Y, SCENE_W, SCENE_H);
	}

	/** Whether a tile offset from the player is the one directly in front of them. */
	private static boolean isAhead(Direction direction, int offsetCol, int offsetRow) {
		switch (direction) {
		case LEFT:
			return offsetCol == -1 && offsetRow == 0;
		case RIGHT:
			return offsetCol == 1 && offsetRow == 0;
		case UP:
			return offsetCol == 0 && offsetRow == -1;
		default:
			return offsetCol == 0 && offsetRow == 1;
		}
	}

	// ---------------------------------------------------------------- menus

	private void paintMenuMode(Graphics2D g2d, Player player, long now) {
		Battle battle = controller.getBattle();
		if (controller.isReturnToBattle() && battle != null && battle.isActive())
			paintBattleScene(g2d, player, battle, controller.getEnemyType(), now);
		else
			paintWorld(g2d, player, now);
		dimScene(g2d);

		Menu menu = controller.getActiveMenu();
		if (menu instanceof MemberStatsMenu)
			paintMemberStats(g2d, (MemberStatsMenu) menu, player);
		else
			paintMenuPanel(g2d, menu);
		if (menu instanceof MovePreview && controller.getMessage() == null) {
			Ui.panel(g2d, SCENE_X, BOTTOM_Y, SCENE_W, BOTTOM_H);
			paintMoveDetails(g2d, ((MovePreview) menu).getSelectedMove(), SCENE_X + 16, BOTTOM_Y + 26, 4);
		} else {
			paintMessageOrHint(g2d, BOTTOM_Y, SCENE_W, menuHint());
		}
	}

	private void paintMenuPanel(Graphics2D g2d, Menu menu) {
		List<String> items = menu.getDisplayNames();
		int rowHeight = 28;
		int width = 250;
		int height = Math.min(SCENE_H - 20, 52 + items.size() * rowHeight + 12);
		int x = SCENE_X + SCENE_W - width - 12;
		int y = SCENE_Y + 12;
		// The map's Bones plate sits under this panel, so overworld menus carry the balance instead.
		String headerRight = controller.isReturnToBattle() ? null : bonesLabel();
		int contentY = Ui.titledPanel(g2d, menu.getTitle(), headerRight, x, y, width, height);

		g2d.setFont(Ui.BODY);
		Ui.menuList(g2d, items, menu.getSelectedIndex(), x + 10, contentY, width - 20, y + height - 10 - contentY,
				rowHeight);
	}

	private void paintMemberStats(Graphics2D g2d, MemberStatsMenu statsMenu, Player player) {
		Combatant member = statsMenu.getMember();
		boolean isLead = GameManager.getInstance().getParty().getActive() == member;
		int x = SCENE_X + 12;
		int y = SCENE_Y + 12;
		int w = SCENE_W - 24;
		int h = SCENE_H - 24;
		Ui.titledPanel(g2d, statsMenu.getTitle(), null, x, y, w, h);

		// Portrait on a lit backdrop.
		int portraitX = x + 22;
		int portraitY = y + 50;
		g2d.setPaint(new GradientPaint(0, portraitY, new Color(90, 120, 200, 120), 0, portraitY + 110,
				new Color(40, 50, 100, 60)));
		g2d.fillRoundRect(portraitX - 6, portraitY - 4, BATTLE_SPRITE + 12, BATTLE_SPRITE + 14, 14, 14);
		Ui.groundShadow(g2d, portraitX + BATTLE_SPRITE / 2, portraitY + BATTLE_SPRITE - 4, 70, 14);
		g2d.drawImage(portraitOf(member, player, Direction.DOWN), portraitX, portraitY, BATTLE_SPRITE, BATTLE_SPRITE, this);

		int textX = portraitX + BATTLE_SPRITE + 24;
		int barW = x + w - 20 - textX;
		g2d.setFont(Ui.HEADING);
		Ui.shadowedText(g2d, member.getName(), textX, y + 64, Color.WHITE);
		int nameWidth = g2d.getFontMetrics().stringWidth(member.getName());
		g2d.setFont(Ui.BODY_BOLD);
		Ui.shadowedText(g2d, "Lv " + member.getLevel(), textX + nameWidth + 10, y + 64, Ui.TEXT_DIM);
		if (isLead)
			Ui.tag(g2d, "LEAD", x + w - 56, y + 63, new Color(200, 150, 30));

		int tagX = textX;
		tagX += Ui.tag(g2d, member.getElementType().name(), tagX, y + 84, BattleStyle.elementColor(member.getElementType())) + 6;
		if (member.isFainted())
			Ui.tag(g2d, "FAINTED", tagX, y + 84, new Color(170, 40, 40));
		else if (member.getStatus() != StatusEffect.NONE)
			Ui.tag(g2d, member.getStatus().name(), tagX, y + 84, BattleStyle.statusColor(member.getStatus()));

		g2d.setFont(Ui.BODY_BOLD);
		int hpY = y + 108;
		Ui.shadowedText(g2d, "HP", textX, hpY, Ui.TEXT);
		String hpText = member.getHealth() + " / " + member.getMaximumHealth();
		Ui.shadowedText(g2d, hpText, textX + barW - g2d.getFontMetrics().stringWidth(hpText), hpY, Ui.TEXT);
		Ui.hpBar(g2d, textX, hpY + 5, barW, 10, member.getHealth(), member.getMaximumHealth());

		int expY = hpY + 34;
		Ui.shadowedText(g2d, "EXP", textX, expY, Ui.TEXT);
		String expText = member.getExperience() + " / " + member.getExperienceToNextLevel();
		Ui.shadowedText(g2d, expText, textX + barW - g2d.getFontMetrics().stringWidth(expText), expY, Ui.TEXT);
		Ui.bar(g2d, textX, expY + 5, barW, 8,
				member.getExperience() / (double) Math.max(1, member.getExperienceToNextLevel()), Ui.EXP_BAR);

		int statY = expY + 34;
		Ui.shadowedText(g2d, "ATK", textX, statY, Ui.TEXT_DIM);
		Ui.shadowedText(g2d, String.valueOf(member.getAttackPower()), textX + 34, statY, Color.WHITE);
		Ui.shadowedText(g2d, "DEF", textX + 90, statY, Ui.TEXT_DIM);
		Ui.shadowedText(g2d, String.valueOf(member.getDefense()), textX + 124, statY, Color.WHITE);
		Evolution evolution = Evolution.of(member.getName());
		if (evolution != null) {
			g2d.setFont(Ui.BODY);
			// One already past the level, from an older save, evolves on its next level-up.
			String evolveText = "Evolves at Lv " + Math.max(evolution.getLevel(), member.getLevel() + 1);
			Ui.shadowedText(g2d, evolveText, textX + barW - g2d.getFontMetrics().stringWidth(evolveText), statY,
					Ui.TEXT_DIM);
		}

		// Moves as a 2x2 grid of cards.
		int movesTop = y + 196;
		g2d.setFont(Ui.BODY_BOLD);
		Ui.shadowedText(g2d, "MOVES", x + 18, movesTop, Ui.ACCENT);
		Learnset.Entry next = Learnset.of(member.getName()).nextAfter(member.getLevel());
		if (next != null) {
			g2d.setFont(Ui.BODY);
			String nextText = "Next: " + next.getMove().getName() + " at Lv " + next.getLevel();
			Ui.shadowedText(g2d, nextText, x + w - 16 - g2d.getFontMetrics().stringWidth(nextText), movesTop, Ui.TEXT_DIM);
		}
		List<Move> moves = member.getMoves();
		int cardW = (w - 44) / 2;
		int cardH = 30;
		for (int i = 0; i < moves.size() && i < 4; i++) {
			int cardX = x + 16 + (i % 2) * (cardW + 12);
			int cardY = movesTop + 8 + (i / 2) * (cardH + 6);
			paintMoveCard(g2d, moves.get(i), cardX, cardY, cardW, cardH);
		}

		// The screen's options, plus how to leave.
		int optionY = y + h - 52;
		List<String> option = statsMenu.getDisplayNames();
		g2d.setFont(Ui.BODY);
		Ui.menuList(g2d, option, statsMenu.getSelectedIndex(), x + 14, optionY, 150, 46, 23);
		g2d.setColor(Ui.TEXT_DIM);
		g2d.drawString("← Back", x + w - 70, optionY + 39);
	}

	private void paintMoveCard(Graphics2D g2d, Move move, int x, int y, int w, int h) {
		g2d.setColor(new Color(255, 255, 255, 22));
		g2d.fillRoundRect(x, y, w, h, 10, 10);
		g2d.setColor(new Color(255, 255, 255, 60));
		g2d.drawRoundRect(x, y, w, h, 10, 10);
		g2d.setFont(Ui.BODY_BOLD);
		Ui.shadowedText(g2d, move.getName(), x + 10, y + 20, Color.WHITE);
		String type = move.getElementType().name();
		g2d.setFont(Ui.SMALL);
		int tagWidth = g2d.getFontMetrics().stringWidth(type) + 10;
		Ui.tag(g2d, type, x + w - tagWidth - 8, y + 19, BattleStyle.elementColor(move.getElementType()));
		g2d.setFont(Ui.BODY);
	}

	// ---------------------------------------------------------------- battle

	private void paintBattleScene(Graphics2D g2d, Player player, Battle battle, EnemyType enemyType, long now) {
		int x = SCENE_X;
		int y = SCENE_Y;
		int w = SCENE_W;
		int h = SCENE_H;
		Shape previousClip = g2d.getClip();
		g2d.clipRect(x, y, w, h);

		int horizon = y + (int) (h * 0.46);
		g2d.setPaint(new GradientPaint(0, y, new Color(96, 146, 214), 0, horizon, new Color(196, 222, 244)));
		g2d.fillRect(x, y, w, horizon - y);
		g2d.setColor(new Color(132, 184, 120));
		g2d.fillOval(x - 60, horizon - 40, w / 2 + 80, 90);
		g2d.setColor(new Color(116, 170, 108));
		g2d.fillOval(x + w / 2 - 40, horizon - 30, w / 2 + 120, 80);
		g2d.setPaint(new GradientPaint(0, horizon, new Color(126, 190, 102), 0, y + h, new Color(78, 146, 74)));
		g2d.fillRect(x, horizon, w, y + h - horizon);

		int enemyCx = x + (int) (w * 0.71);
		int enemyFloor = y + (int) (h * 0.44);
		int playerCx = x + (int) (w * 0.27);
		int playerFloor = y + (int) (h * 0.90);
		paintPlatform(g2d, enemyCx, enemyFloor, 180, 42);
		paintPlatform(g2d, playerCx, playerFloor, 200, 46);

		int enemyBob = idleBobOffset(now, 500);
		int enemyLunge = lungeOffset(now, controller.getPlayerHitAtMillis(), -1);
		g2d.drawImage(ImageResources.getBattleEnemyImage(enemyType), enemyCx - BATTLE_SPRITE / 2 + enemyLunge,
				enemyFloor - BATTLE_SPRITE + 6 + enemyBob, BATTLE_SPRITE, BATTLE_SPRITE, this);

		int playerBob = idleBobOffset(now, 0);
		int playerLunge = lungeOffset(now, controller.getEnemyHitAtMillis(), 1);
		// The player is seen from behind in battle, facing the enemy.
		Image playerImage = battle != null ? portraitOf(battle.getPlayer(), player, Direction.UP)
				: ImageResources.getImage(player, Direction.UP);
		g2d.drawImage(playerImage, playerCx - BATTLE_SPRITE / 2 + playerLunge,
				playerFloor - BATTLE_SPRITE + 6 + playerBob, BATTLE_SPRITE, BATTLE_SPRITE, this);

		g2d.setClip(previousClip);
		if (battle != null) {
			paintNamePlate(g2d, battle.getEnemy(), x + 12, y + 16, 214, false);
			paintNamePlate(g2d, battle.getPlayer(), x + w - 12 - 224, y + (int) (h * 0.56), 224, true);
		}
		Ui.frame(g2d, x, y, w, h);
	}

	private void paintPlatform(Graphics2D g2d, int cx, int cy, int w, int h) {
		g2d.setColor(new Color(60, 112, 56));
		g2d.fillOval(cx - w / 2, cy - h / 2 + 4, w, h);
		g2d.setPaint(new GradientPaint(0, cy - h / 2, new Color(170, 214, 132), 0, cy + h / 2, new Color(104, 160, 88)));
		g2d.fillOval(cx - w / 2, cy - h / 2, w, h - 4);
	}

	private void paintNamePlate(Graphics2D g2d, Combatant combatant, int x, int y, int w, boolean detailed) {
		int h = detailed ? 72 : 56;
		Ui.panel(g2d, x, y, w, h);

		g2d.setFont(Ui.BODY_BOLD);
		Ui.shadowedText(g2d, combatant.getName(), x + 12, y + 20, Color.WHITE);
		String level = "Lv" + combatant.getLevel();
		int levelWidth = g2d.getFontMetrics().stringWidth(level);
		Ui.shadowedText(g2d, level, x + w - 12 - levelWidth, y + 20, Ui.TEXT);
		if (combatant.getStatus() != StatusEffect.NONE) {
			String status = BattleStyle.statusLabel(combatant.getStatus());
			g2d.setFont(Ui.SMALL);
			int statusWidth = g2d.getFontMetrics().stringWidth(status) + 10;
			Ui.tag(g2d, status, x + w - 18 - levelWidth - statusWidth, y + 19, BattleStyle.statusColor(combatant.getStatus()));
		}

		g2d.setFont(Ui.SMALL);
		Ui.shadowedText(g2d, "HP", x + 12, y + 40, Ui.ACCENT);
		Ui.hpBar(g2d, x + 32, y + 32, w - 44, 9, combatant.getHealth(), combatant.getMaximumHealth());
		if (detailed) {
			g2d.setFont(Ui.BODY_BOLD);
			String hp = combatant.getHealth() + " / " + combatant.getMaximumHealth();
			Ui.shadowedText(g2d, hp, x + w - 12 - g2d.getFontMetrics().stringWidth(hp), y + 58, Ui.TEXT);
			Ui.bar(g2d, x + 12, y + 62, w - 24, 4,
					combatant.getExperience() / (double) Math.max(1, combatant.getExperienceToNextLevel()), Ui.EXP_BAR);
		}
		g2d.setFont(Ui.BODY);
	}

	private void paintBattleBottom(Graphics2D g2d, Menu menu, Battle battle) {
		int menuX = SCENE_X + SCENE_W - BATTLE_MENU_W;
		int leftW = SCENE_W - BATTLE_MENU_W - 8;

		Ui.panel(g2d, SCENE_X, BOTTOM_Y, leftW, BOTTOM_H);
		String message = controller.getMessage();
		g2d.setFont(Ui.BODY);
		if (message != null) {
			Ui.wrappedText(g2d, message, SCENE_X + 16, BOTTOM_Y + 26, leftW - 32, BOTTOM_H - 20);
		} else if (menu instanceof ComboPreview) {
			paintComboPreview(g2d, menu, SCENE_X + 12, BOTTOM_Y + 9, leftW - 24);
		} else if (battle != null) {
			g2d.setFont(Ui.HEADING);
			Ui.shadowedText(g2d, "What will", SCENE_X + 16, BOTTOM_Y + 44, Ui.TEXT);
			Ui.shadowedText(g2d, battle.getPlayer().getName() + " do?", SCENE_X + 16, BOTTOM_Y + 66, Ui.TEXT);
		}

		Ui.panel(g2d, menuX, BOTTOM_Y, BATTLE_MENU_W, BOTTOM_H);
		g2d.setFont(Ui.BODY);
		List<String> items = menu.getDisplayNames();
		Ui.menuList(g2d, items, menu.getSelectedIndex(), menuX + 8, BOTTOM_Y + 8, BATTLE_MENU_W - 16, BOTTOM_H - 16,
				menu instanceof ComboMenu ? 18 : 23);
	}

	/** The three slots being filled, over what the move under the cursor or the finished combo does. */
	private void paintComboPreview(Graphics2D g2d, Menu menu, int x, int y, int w) {
		List<Move> picks = ((ComboPreview) menu).getPicks();
		int gap = 5;
		int slotW = (w - gap * (Combo.SIZE - 1)) / Combo.SIZE;
		g2d.setFont(Ui.SMALL);
		for (int i = 0; i < Combo.SIZE; i++) {
			int slotX = x + i * (slotW + gap);
			boolean filled = i < picks.size();
			g2d.setColor(filled ? BattleStyle.elementColor(picks.get(i).getElementType()) : new Color(255, 255, 255, 18));
			g2d.fillRoundRect(slotX, y, slotW, 18, 8, 8);
			g2d.setColor(i == picks.size() ? Ui.ACCENT : new Color(255, 255, 255, 70));
			g2d.drawRoundRect(slotX, y, slotW, 18, 8, 8);
			Ui.centeredText(g2d, filled ? picks.get(i).getName() : String.valueOf(i + 1), slotX + slotW / 2, y + 13,
					filled ? Color.WHITE : Ui.TEXT_DIM);
		}

		Combo combo = ((ComboPreview) menu).getCombo();
		if (combo == null) {
			paintMoveDetails(g2d, ((MovePreview) menu).getSelectedMove(), x + 4, y + 37, 3);
			return;
		}
		g2d.setFont(Ui.HEADING);
		Ui.shadowedText(g2d, combo.getName(), x + 4, y + 37, Color.WHITE);
		int tagX = x + 14 + g2d.getFontMetrics().stringWidth(combo.getName());
		if (!combo.getHits().isEmpty())
			tagX += Ui.tag(g2d, combo.getElementType().name(), tagX, y + 36, BattleStyle.elementColor(combo.getElementType())) + 5;
		if (combo.isTired())
			Ui.tag(g2d, "TIRED", tagX, y + 36, new Color(170, 40, 40));
		g2d.setFont(Ui.BODY);
		List<String> lines = combo.describe();
		for (int i = 0; i < lines.size() && i < 3; i++)
			Ui.shadowedText(g2d, lines.get(i), x + 4, y + 56 + i * Ui.LINE_HEIGHT, Ui.TEXT_DIM);
	}

	private void paintMoveDetails(Graphics2D g2d, Move move, int x, int y, int maxLines) {
		g2d.setFont(Ui.HEADING);
		Ui.shadowedText(g2d, move.getName(), x, y, Color.WHITE);
		int nameWidth = g2d.getFontMetrics().stringWidth(move.getName());
		Ui.tag(g2d, move.getElementType().name(), x + nameWidth + 10, y - 1, BattleStyle.elementColor(move.getElementType()));

		g2d.setFont(Ui.BODY);
		List<String> effects = new ArrayList<String>();
		String tier = Ui.capitalize(move.getTier().name());
		effects.add(move.getKind() == MoveKind.GUARD ? "Blocks part of the next hit"
				: move.isStatusMove() ? tier + " move"
				: tier + "  ·  Power " + Math.round(move.getDamageMultiplier() * 100) + "%");
		if (move.getHealFraction() > 0)
			effects.add("Restores " + Math.round(move.getHealFraction() * 100) + "% of max HP");
		if (move.curesStatus())
			effects.add("Cures poison, burn and paralysis");
		if (move.getStatStages() != 0)
			effects.add((move.getStatStages() > 0 ? "Raises own " : "Lowers enemy ")
					+ move.getChangedStat().name().toLowerCase()
					+ (Math.abs(move.getStatStages()) > 1 ? " sharply" : ""));
		if (move.getInflictedStatus() != null && move.getInflictedStatus() != StatusEffect.NONE)
			effects.add(Math.round(move.getStatusChance() * 100) + "% chance to "
					+ Ui.capitalize(move.getInflictedStatus().name()).toLowerCase());
		if (move.getLifestealFraction() > 0)
			effects.add("Heals " + Math.round(move.getLifestealFraction() * 100) + "% of damage dealt");
		if (move.getRecoilFraction() > 0)
			effects.add("Takes " + Math.round(move.getRecoilFraction() * 100) + "% recoil");
		if (move.getEvadeChance() > 0)
			effects.add(Math.round(move.getEvadeChance() * 100) + "% chance to dodge back");
		for (int i = 0; i < effects.size() && i < maxLines; i++)
			Ui.shadowedText(g2d, effects.get(i), x, y + 22 + i * Ui.LINE_HEIGHT, Ui.TEXT_DIM);
	}

	// ---------------------------------------------------------------- evolution

	/** The old form flickers faster and faster into the new one, which then appears in a flash. */
	private void paintEvolution(Graphics2D g2d, Player player, long now) {
		Growth growth = controller.getEvolution();
		int centerX = SCENE_X + SCENE_W / 2;
		int centerY = SCENE_Y + SCENE_H / 2;
		int size = 3 * TILE;
		long elapsed = now - controller.getEvolutionStartMillis();
		boolean revealed = controller.isEvolutionRevealed();
		double progress = revealed ? 1 : Math.min(1, elapsed / (double) GameController.EVOLUTION_REVEAL_MILLIS);

		g2d.setPaint(new RadialGradientPaint(centerX, centerY, SCENE_W * 0.6f, new float[] { 0, 1 },
				new Color[] { new Color(110, 130, 220), new Color(18, 16, 44) }));
		g2d.fillRect(SCENE_X, SCENE_Y, SCENE_W, SCENE_H);
		Ui.groundShadow(g2d, centerX, centerY + size / 2 - 4, 120, 22);

		boolean showNew = revealed || (int) (progress * progress * 16) % 2 == 1;
		EnemyType species = EnemyType.fromDisplayName(showNew ? growth.getMember().getName() : growth.getNameBefore());
		Image image = species != null ? ImageResources.getBattleEnemyImage(species)
				: portraitOf(growth.getMember(), player, Direction.DOWN);
		g2d.drawImage(image, centerX - size / 2, centerY - size / 2, size, size, this);
		double whiteness = revealed ? 1 - (elapsed - GameController.EVOLUTION_REVEAL_MILLIS) / 500.0
				: Math.min(1, progress * 4);
		if (whiteness > 0)
			g2d.drawImage(whiteSilhouette(image, Math.min(1, whiteness)), centerX - size / 2, centerY - size / 2,
					size, size, this);
		Ui.frame(g2d, SCENE_X, SCENE_Y, SCENE_W, SCENE_H);
		paintMessageOrHint(g2d, BOTTOM_Y, SCENE_W, "");
	}

	private static Image whiteSilhouette(Image image, double opacity) {
		int w = image.getWidth(null);
		int h = image.getHeight(null);
		BufferedImage silhouette = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = silhouette.createGraphics();
		g.drawImage(image, 0, 0, null);
		g.setComposite(AlphaComposite.SrcIn);
		g.setColor(new Color(255, 255, 255, (int) Math.round(255 * opacity)));
		g.fillRect(0, 0, w, h);
		g.dispose();
		return silhouette;
	}

	// ---------------------------------------------------------------- end screens

	private void paintEndScreen(Graphics2D g2d, Player player, long now, String title, Color titleColor,
			String subtitle) {
		Battle battle = controller.getBattle();
		if (battle != null)
			paintBattleScene(g2d, player, battle, controller.getEnemyType(), now);
		else
			paintWorld(g2d, player, now);
		dimScene(g2d);
		g2d.setColor(new Color(0, 0, 0, 80));
		g2d.fillRect(SCENE_X, SCENE_Y, SCENE_W, SCENE_H);

		int w = 320;
		int h = 130;
		int x = SCENE_X + (SCENE_W - w) / 2;
		int y = SCENE_Y + (SCENE_H - h) / 2;
		Ui.panel(g2d, x, y, w, h);
		g2d.setFont(Ui.TITLE.deriveFont(30f));
		Ui.centeredText(g2d, title, x + w / 2, y + 50, titleColor);
		g2d.setFont(Ui.BODY);
		Ui.centeredText(g2d, subtitle, x + w / 2, y + 80, Ui.TEXT);
		if ((now / 600) % 2 == 0)
			Ui.centeredText(g2d, "Press " + keys.keyName(GameAction.CONFIRM) + " to continue", x + w / 2, y + 108,
					Ui.TEXT_DIM);
		paintMessageOrHint(g2d, BOTTOM_Y, SCENE_W, "");
	}

}
