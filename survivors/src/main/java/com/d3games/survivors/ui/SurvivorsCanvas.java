package com.d3games.survivors.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import com.d3games.survivors.progress.Profile;
import com.d3games.survivors.world.Body;
import com.d3games.survivors.world.Blade;
import com.d3games.survivors.world.Boss;
import com.d3games.survivors.world.Choice;
import com.d3games.survivors.world.Effect;
import com.d3games.survivors.world.Enemy;
import com.d3games.survivors.world.EnemyShot;
import com.d3games.survivors.world.Exploder;
import com.d3games.survivors.world.Gem;
import com.d3games.survivors.world.Hero;
import com.d3games.survivors.world.Mine;
import com.d3games.survivors.world.Pickup;
import com.d3games.survivors.world.Projectile;
import com.d3games.survivors.world.ProjectileKind;
import com.d3games.survivors.world.Rarity;
import com.d3games.survivors.world.Upgrade;
import com.d3games.survivors.world.World;
import com.d3games.survivors.world.WorldEvent;
import com.d3games.toolkit.input.HeldKeys;
import com.d3games.toolkit.input.KeyBindings;
import com.d3games.toolkit.loop.FixedTimestep;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;
import com.d3games.toolkit.settings.Settings;
import com.d3games.toolkit.settings.SettingsMenu;
import com.d3games.toolkit.sound.SoundPlayer;
import com.d3games.toolkit.sprite.SpriteScaler;
import com.d3games.toolkit.ui.GameCanvas;
import com.d3games.toolkit.ui.GameWindow;
import com.d3games.toolkit.ui.MenuScreen;
import com.d3games.toolkit.ui.Ui;

/** Runs the world from the player's keys and draws it, with the hero always in the middle. */
public class SurvivorsCanvas extends GameCanvas {
	private static final long serialVersionUID = 1L;

	public static final String GAME_TITLE = "Survivors";

	static final int WIDTH = 800;
	static final int HEIGHT = 600;
	private static final int STEPS_PER_SECOND = 60;
	private static final int MAX_STEPS_PER_FRAME = 5;
	private static final int HINT_SECONDS = 6;
	private static final int BOSS_WARNING_SECONDS = 3;

	private final boolean stress;
	private final Profile profile;
	private final Settings settings;
	private final KeyBindings<SurvivorsAction> keys = KeyBindings.load(SurvivorsAction.values(), null);
	private final HeldKeys<SurvivorsAction> held = new HeldKeys<>(keys);
	private final FixedTimestep timestep = new FixedTimestep(STEPS_PER_SECOND, MAX_STEPS_PER_FRAME);
	private final transient SpriteScaler sprites = new SpriteScaler();
	private World world;
	/** Until when, in seconds survived, to warn that a boss is coming. */
	private double bossWarningEnd;
	/** The start screen's menu, or null during a run. */
	private MenuScreen startMenu;
	/** The pause menu, or null while not paused. */
	private MenuScreen pauseMenu;
	/** What to say about the coins and records of the run that just ended, or null before it does. */
	private String runResult;
	/** The upgrades on offer, or null while playing. */
	private Menu upgradeMenu;

	private int framesThisSecond;
	private int framesLastSecond;
	private long secondStartMillis;

	/** @param stress keep a full horde and an undying hero, and show the frame rate */
	public SurvivorsCanvas(boolean stress, Profile profile, Settings settings) {
		super(WIDTH, HEIGHT);
		this.stress = stress;
		this.profile = profile;
		this.settings = settings;
		startRun();
		if (!stress)
			openStartMenu();
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (held.press(e.getKeyCode()))
					act(keys.resolve(e.getKeyCode()));
			}

			@Override
			public void keyReleased(KeyEvent e) {
				held.release(e.getKeyCode());
			}
		});
	}

	private void openStartMenu() {
		pauseMenu = null;
		upgradeMenu = null;
		Menu menu = new Menu("");
		menu.add("Play", () -> {
			startRun();
			return MenuResult.none();
		});
		menu.add("Upgrades", new UpgradeShopMenu(profile));
		menu.add("Settings", new SettingsMenu(settings));
		menu.add("Quit", GameWindow::quit);
		startMenu = new MenuScreen(menu, SurvivorsSound.MENU_MOVE);
	}

	private void openPauseMenu() {
		Menu menu = new Menu("Paused at " + clock(world.getSecondsSurvived()));
		menu.add("Continue", () -> {
			resume();
			return MenuResult.none();
		});
		menu.add("Settings", new SettingsMenu(settings));
		menu.add("End this run\t+" + world.getCoins() + " coins", () -> {
			finishRun();
			openStartMenu();
			return MenuResult.none();
		});
		pauseMenu = new MenuScreen(menu, SurvivorsSound.MENU_MOVE);
	}

	private void resume() {
		pauseMenu = null;
		timestep.reset();
	}

	/** Puts the run's time and coins on record, once. */
	private void finishRun() {
		if (runResult != null)
			return;
		boolean record = profile.recordRun(world.getSecondsSurvived(), world.isWon(), world.getCoins());
		runResult = "+" + world.getCoins() + " coins"
				+ (!record ? "" : world.isWon() ? ", and your fastest win!" : ", and your longest run!");
	}

	private void startRun() {
		startMenu = null;
		pauseMenu = null;
		runResult = null;
		bossWarningEnd = 0;
		world = new World(new Random(), this::react, profile.getUpgrades());
		upgradeMenu = null;
		timestep.reset();
	}

	private void react(WorldEvent event) {
		SoundPlayer.play(SurvivorsSound.of(event));
		if (event == WorldEvent.BOSS_APPEARED)
			bossWarningEnd = world.getSecondsSurvived() + BOSS_WARNING_SECONDS;
	}

	private void act(SurvivorsAction action) {
		if (startMenu != null) {
			useMenuScreen(startMenu, action);
		} else if (pauseMenu != null) {
			if (!useMenuScreen(pauseMenu, action))
				resume();
		} else if (world.isOver()) {
			finishRun();
			if (action == SurvivorsAction.CONFIRM)
				startRun();
			else if (action == SurvivorsAction.PAUSE)
				openStartMenu();
		} else if (action == SurvivorsAction.PAUSE) {
			openPauseMenu();
		} else if (upgradeMenu != null) {
			useUpgradeMenu(action);
		}
	}

	/** False if the player wants to leave the menu altogether. */
	private static boolean useMenuScreen(MenuScreen menu, SurvivorsAction action) {
		if (action == null)
			return true;
		switch (action) {
		case MOVE_UP:
			menu.up();
			return true;
		case MOVE_DOWN:
			menu.down();
			return true;
		case MOVE_LEFT:
			menu.left();
			return true;
		case MOVE_RIGHT:
			menu.right();
			return true;
		case CONFIRM:
			menu.confirm();
			return true;
		default:
			return menu.back();
		}
	}

	private void useUpgradeMenu(SurvivorsAction action) {
		if (action == SurvivorsAction.CONFIRM)
			upgradeMenu.triggerSelected();
		else if (action == SurvivorsAction.MOVE_UP && upgradeMenu.up()
				|| action == SurvivorsAction.MOVE_DOWN && upgradeMenu.down())
			SoundPlayer.play(SurvivorsSound.MENU_MOVE);
	}

	/** Offers the world's current choices, or goes back to playing if there are none. */
	private void openUpgradeMenu() {
		upgradeMenu = null;
		timestep.reset();
		if (!world.isChoosing())
			return;
		upgradeMenu = new Menu((world.isOpeningTreasure() ? "Treasure" : "Level " + world.getLevel()) + "! Choose an upgrade");
		for (Choice choice : world.getChoices())
			upgradeMenu.add(labelOf(choice.getUpgrade()), () -> {
				world.choose(choice);
				openUpgradeMenu();
				return MenuResult.close();
			});
	}

	private String labelOf(Upgrade upgrade) {
		int picks = world.getPicks(upgrade);
		return upgrade.isWeapon() && picks == 0 ? "New weapon: " + upgrade.getTitle()
				: upgrade.getTitle() + " " + (picks + 1);
	}

	@Override
	protected void onFocusLost() {
		held.releaseAll();
		if (startMenu == null && pauseMenu == null && !world.isOver() && !stress)
			openPauseMenu();
	}

	@Override
	protected void tick(long now) {
		if (startMenu != null || pauseMenu != null || upgradeMenu != null)
			return;
		for (int i = timestep.advance(now); i > 0; i--) {
			if (stress) {
				world.fillTo(World.MAX_ENEMIES);
				world.getHero().heal();
			}
			world.update(timestep.getStepSeconds(),
					direction(SurvivorsAction.MOVE_LEFT, SurvivorsAction.MOVE_RIGHT),
					direction(SurvivorsAction.MOVE_UP, SurvivorsAction.MOVE_DOWN));
			if (stress && world.isChoosing()) {
				world.choose(world.getChoices().get(0));
			} else if (world.isChoosing()) {
				openUpgradeMenu();
				return;
			}
		}
		if (world.isOver())
			finishRun();
	}

	private int direction(SurvivorsAction back, SurvivorsAction forward) {
		return (held.isHeld(forward) ? 1 : 0) - (held.isHeld(back) ? 1 : 0);
	}

	World getWorld() {
		return world;
	}

	Menu getUpgradeMenu() {
		return upgradeMenu;
	}

	boolean isPaused() {
		return pauseMenu != null;
	}

	/** The start or pause menu, or null if neither is open. */
	MenuScreen getMenuScreen() {
		return startMenu != null ? startMenu : pauseMenu;
	}

	boolean isAtStart() {
		return startMenu != null;
	}

	// ---------------------------------------------------------------- drawing

	@Override
	protected void render(Graphics2D g, long now) {
		if (startMenu != null) {
			paintStartScreen(g, now);
			return;
		}
		Hero hero = world.getHero();
		// Blending between steps keeps movement smooth. A stopped world has nothing to blend towards.
		double progress = pauseMenu != null || upgradeMenu != null || world.isOver() ? 1 : timestep.getStepProgress();
		double left = hero.getDrawX(progress) - WIDTH / 2;
		double top = hero.getDrawY(progress) - HEIGHT / 2;

		paintGround(g, left, top);
		paintBodies(g, left, top, progress);
		paintPointers(g, left, top);
		paintHud(g);
		if (world.isWon())
			paintBanner(g, "YOU WIN!", new Color(110, 230, 120),
					"The horde is beaten in " + clock(world.getSecondsSurvived()) + ", with " + world.getKills() + " down", "to play again");
		else if (!hero.isAlive())
			paintBanner(g, "GAME OVER", new Color(240, 80, 70),
					"You lasted " + clock(world.getSecondsSurvived()) + ", reached level " + world.getLevel() + " and beat " + world.getKills(), "to try again");
		else if (pauseMenu != null)
			paintPauseMenu(g);
		else if (upgradeMenu != null)
			paintUpgradeMenu(g);
		if (stress)
			paintFrameRate(g, now);
	}

	/** The hero over drifting ground, with the records above and the menu below. */
	private void paintStartScreen(Graphics2D g, long now) {
		paintGround(g, now % 1_000_000 * 0.02, 0);
		dimScene(g);
		Ui.gameTitle(g, GAME_TITLE, WIDTH / 2, 110);
		g.setFont(Ui.HEADING);
		Ui.centeredText(g, profile.getLongestRun() == 0 ? "Outlast the horde" : "Best time " + clock(profile.getLongestRun())
				+ (profile.getWins() == 0 ? "" : "    Fastest win " + clock(profile.getFastestWin())
						+ "    Wins " + profile.getWins()), WIDTH / 2, 150, Ui.TEXT);
		int y = 190 + (int) Math.round(2 * Math.sin(now / 300.0));
		Ui.groundShadow(g, WIDTH / 2, 206, 24, 8);
		sprites.drawCentered(g, Art.HERO, WIDTH / 2, y);
		Ui.hudPlate(g, profile.getCoins() + " coins", WIDTH - 12, 12, Ui.ACCENT, true);
		startMenu.paint(g, WIDTH / 2, 230, 360);
		g.setFont(Ui.BODY);
		Ui.centeredText(g, "Arrow keys to look, " + keys.keyName(SurvivorsAction.CONFIRM) + " to choose, "
				+ keys.keyName(SurvivorsAction.PAUSE) + " to go back", WIDTH / 2, HEIGHT - 20, Ui.TEXT_DIM);
	}

	private void paintPauseMenu(Graphics2D g) {
		dimScene(g);
		pauseMenu.paint(g, WIDTH / 2, 220, 320);
	}

	private void paintGround(Graphics2D g, double left, double top) {
		g.setColor(Art.GROUND_COLOR);
		g.fillRect(0, 0, WIDTH, HEIGHT);
		for (double x = -floorMod(left, Art.GROUND_SIZE); x < WIDTH; x += Art.GROUND_SIZE)
			for (double y = -floorMod(top, Art.GROUND_SIZE); y < HEIGHT; y += Art.GROUND_SIZE)
				sprites.draw(g, Art.GROUND, x, y);
	}

	private static double floorMod(double value, int size) {
		return value - Math.floor(value / size) * size;
	}

	/** Enemies are drawn from the back of the scene to the front; the hero goes on top, to stay in sight. */
	private void paintBodies(Graphics2D g, double left, double top, double progress) {
		Hero hero = world.getHero();
		paintAura(g);
		for (Mine mine : world.getMines())
			paint(g, Art.MINE, mine, left, top, progress);
		for (Gem gem : world.getGems())
			paint(g, Art.GEM, gem, left, top, progress);
		for (Pickup pickup : world.getPickups())
			paint(g, Art.of(pickup), pickup, left, top, progress);
		List<Enemy> inView = new ArrayList<>();
		for (Enemy enemy : world.getEnemies())
			if (Math.abs(enemy.getX() - hero.getX()) < WIDTH / 2 + Art.BIGGEST_SPRITE
					&& Math.abs(enemy.getY() - hero.getY()) < HEIGHT / 2 + Art.BIGGEST_SPRITE)
				inView.add(enemy);
		inView.sort(Comparator.comparingDouble(Body::getY));
		for (Enemy enemy : inView)
			if (enemy instanceof Exploder && enemy.isWindingUp())
				paintBlastWarning(g, enemy, left, top, progress);
		for (Enemy enemy : inView)
			paintEnemy(g, enemy, left, top, progress);
		paintHero(g, hero);
		for (Blade blade : world.getBlades())
			paint(g, Art.BLADE, blade, left, top, progress);
		for (Projectile projectile : world.getProjectiles()) {
			if (projectile.getKind() == ProjectileKind.SPEAR)
				paintSpear(g, projectile, left, top, progress);
			else if (projectile.getKind() == ProjectileKind.BOOMERANG)
				paintBoomerang(g, projectile, left, top, progress);
			else
				paint(g, projectile.getKind() == ProjectileKind.FIREBALL ? Art.FIREBALL : Art.BOLT, projectile, left, top,
						progress);
		}
		for (Effect effect : world.getEffects())
			paintEffect(g, effect, left, top);
		for (EnemyShot shot : world.getEnemyShots())
			paint(g, Art.ENEMY_SHOT, shot, left, top, progress);
	}

	/** Slowed and frozen enemies have a pale blue sheen. */
	private void paintEnemy(Graphics2D g, Enemy enemy, double left, double top, double progress) {
		paint(g, Art.of(enemy), enemy, left, top, progress);
		if (!enemy.isCold())
			return;
		double radius = enemy.getRadius();
		g.setColor(new Color(150, 220, 255, 120));
		g.fill(new Ellipse2D.Double(enemy.getDrawX(progress) - left - radius, enemy.getDrawY(progress) - top - radius,
				2 * radius, 2 * radius));
	}

	private void paintBoomerang(Graphics2D g, Projectile boomerang, double left, double top, double progress) {
		Graphics2D turned = (Graphics2D) g.create();
		turned.translate(boomerang.getDrawX(progress) - left, boomerang.getDrawY(progress) - top);
		turned.rotate(world.getSecondsSurvived() * 16);
		turned.drawImage(Art.BOOMERANG, -Art.BOOMERANG.getWidth() / 2, -Art.BOOMERANG.getHeight() / 2, null);
		turned.dispose();
	}

	/** Shows how far to run from an exploder. */
	private static void paintBlastWarning(Graphics2D g, Enemy exploder, double left, double top, double progress) {
		double radius = Exploder.BLAST_RADIUS;
		Ellipse2D circle = new Ellipse2D.Double(exploder.getDrawX(progress) - left - radius,
				exploder.getDrawY(progress) - top - radius, 2 * radius, 2 * radius);
		g.setColor(new Color(255, 70, 50, 45));
		g.fill(circle);
		g.setColor(new Color(255, 90, 60, 170));
		g.draw(circle);
	}

	private void paintAura(Graphics2D g) {
		double radius = world.getAuraRadius();
		if (radius == 0)
			return;
		Ellipse2D circle = new Ellipse2D.Double(WIDTH / 2 - radius, HEIGHT / 2 - radius, 2 * radius, 2 * radius);
		g.setColor(new Color(150, 220, 120, 38));
		g.fill(circle);
		g.setColor(new Color(180, 240, 150, 90));
		g.draw(circle);
	}

	private static void paintSpear(Graphics2D g, Projectile spear, double left, double top, double progress) {
		double x = spear.getDrawX(progress) - left;
		double y = spear.getDrawY(progress) - top;
		double alongX = Math.cos(spear.getAngle());
		double alongY = Math.sin(spear.getAngle());
		g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(new Color(146, 104, 62));
		g.draw(new Line2D.Double(x - alongX * 24, y - alongY * 24, x + alongX * 8, y + alongY * 8));
		g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(new Color(226, 232, 242));
		g.draw(new Line2D.Double(x + alongX * 6, y + alongY * 6, x + alongX * 14, y + alongY * 14));
		g.setStroke(new BasicStroke(1));
	}

	/** Explosions grow as they fade. The sword sweeps round as an open curve, to leave enemies in sight, and stays with the hero. */
	private static void paintEffect(Graphics2D g, Effect effect, double left, double top) {
		int alpha = (int) (170 * (1 - effect.getProgress()));
		if (effect.getKind() == Effect.Kind.BLAST) {
			double radius = effect.getRadius() * (0.5 + 0.5 * effect.getProgress());
			g.setColor(new Color(255, 150, 50, alpha));
			g.fill(new Ellipse2D.Double(effect.getX() - left - radius, effect.getY() - top - radius, 2 * radius,
					2 * radius));
		} else if (effect.getKind() == Effect.Kind.PULSE) {
			double radius = effect.getRadius() * (0.3 + 0.7 * effect.getProgress());
			Ellipse2D circle = new Ellipse2D.Double(effect.getX() - left - radius, effect.getY() - top - radius, 2 * radius,
					2 * radius);
			g.setColor(new Color(140, 215, 255, alpha / 3));
			g.fill(circle);
			g.setColor(new Color(200, 240, 255, alpha));
			g.setStroke(new BasicStroke(3));
			g.draw(circle);
			g.setStroke(new BasicStroke(1));
		} else if (effect.getKind() == Effect.Kind.LIGHTNING) {
			paintLightning(g, effect, left, top, alpha);
		} else {
			double radius = effect.getRadius();
			double inner = radius * 0.72;
			double arc = Math.toDegrees(effect.getArc());
			double swept = arc * Math.min(1, 0.4 + 1.2 * effect.getProgress());
			Area curve = new Area(new Arc2D.Double(WIDTH / 2 - radius, HEIGHT / 2 - radius, 2 * radius, 2 * radius,
					-Math.toDegrees(effect.getAngle()) - arc / 2, swept, Arc2D.PIE));
			curve.subtract(new Area(new Ellipse2D.Double(WIDTH / 2 - inner, HEIGHT / 2 - inner, 2 * inner, 2 * inner)));
			g.setColor(new Color(230, 238, 255, alpha));
			g.fill(curve);
		}
	}

	/** A zigzag that is different each time but doesn't jitter while it can be seen. */
	private static void paintLightning(Graphics2D g, Effect effect, double left, double top, int alpha) {
		Random random = new Random(Double.hashCode(effect.getX() + effect.getAngle()));
		int parts = Math.max(2, (int) (effect.getRadius() / 18));
		Path2D path = new Path2D.Double();
		for (int i = 0; i <= parts; i++) {
			double along = effect.getRadius() * i / parts;
			double aside = i == 0 || i == parts ? 0 : random.nextDouble() * 16 - 8;
			double x = effect.getX() - left + Math.cos(effect.getAngle()) * along - Math.sin(effect.getAngle()) * aside;
			double y = effect.getY() - top + Math.sin(effect.getAngle()) * along + Math.cos(effect.getAngle()) * aside;
			if (i == 0)
				path.moveTo(x, y);
			else
				path.lineTo(x, y);
		}
		g.setColor(new Color(120, 150, 255, alpha));
		g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(path);
		g.setColor(new Color(240, 245, 255, Math.min(255, alpha + 80)));
		g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(path);
		g.setStroke(new BasicStroke(1));
	}

	/** The view follows the hero, so they are always in the middle of it. */
	private void paintHero(Graphics2D g, Hero hero) {
		int x = WIDTH / 2;
		int y = HEIGHT / 2;
		Ui.groundShadow(g, x, y + 14, 24, 8);
		sprites.drawCentered(g, hero.isFacingLeft() ? Art.HERO_LEFT : Art.HERO, x, y);
		if (hero.isHurting()) {
			g.setColor(new Color(255, 60, 50, 110));
			g.fillOval(x - 16, y - 16, 32, 32);
		}
		if (hero.hasShield()) {
			g.setColor(new Color(130, 210, 255, 200));
			g.drawOval(x - 20, y - 20, 40, 40);
		}
		Ui.hpBar(g, x - 20, y + 20, 40, 6, hero.getHealth(), hero.getMaxHealth());
	}

	/** Draws a body where it is in a view whose top left corner is at the given place in the world. */
	private void paint(Graphics2D g, BufferedImage image, Body body, double left, double top, double progress) {
		sprites.drawCentered(g, image, body.getDrawX(progress) - left, body.getDrawY(progress) - top);
	}

	/** Arrows at the edge of the view, towards a boss or a chest that is out of sight. */
	private void paintPointers(Graphics2D g, double left, double top) {
		if (world.getBoss() != null)
			paintPointer(g, world.getBoss(), left, top, new Color(240, 80, 70));
		for (Pickup pickup : world.getPickups())
			if (pickup.getKind() == Pickup.Kind.CHEST)
				paintPointer(g, pickup, left, top, Ui.ACCENT);
	}

	private static void paintPointer(Graphics2D g, Body target, double left, double top, Color color) {
		double x = target.getX() - left - WIDTH / 2;
		double y = target.getY() - top - HEIGHT / 2;
		// How much too far away it is to fit in the view, a little in from the edges.
		double tooFar = Math.max(Math.abs(x) / (WIDTH / 2 - 24), Math.abs(y) / (HEIGHT / 2 - 60));
		if (tooFar <= 1)
			return;
		Graphics2D arrow = (Graphics2D) g.create();
		arrow.translate(WIDTH / 2 + x / tooFar, HEIGHT / 2 + y / tooFar);
		arrow.rotate(Math.atan2(y, x));
		arrow.setColor(color);
		arrow.fillPolygon(new int[] { 14, -8, -3, -8 }, new int[] { 0, -10, 0, 10 }, 4);
		arrow.dispose();
	}

	private void paintBossBar(Graphics2D g) {
		Boss boss = world.getBoss();
		if (boss == null)
			return;
		int w = 320;
		g.setFont(Ui.BODY_BOLD);
		Ui.centeredText(g, boss.getTitle(), WIDTH / 2, 32, Ui.TEXT);
		Ui.bar(g, (WIDTH - w) / 2, 38, w, 12, boss.getHealthShare(), new Color(214, 60, 60));
		if (world.getSecondsSurvived() < bossWarningEnd) {
			g.setFont(Ui.TITLE.deriveFont(30f));
			Ui.centeredText(g, boss.getTitle() + " is coming!", WIDTH / 2, 120, new Color(255, 120, 100));
		}
	}

	private void paintHud(Graphics2D g) {
		paintBossBar(g);
		Ui.bar(g, 4, 4, WIDTH - 8, 10, world.getExperience() / (double) world.getExperienceNeeded(), Ui.EXP_BAR);
		int clockWidth = Ui.hudPlate(g, clock(world.getSecondsSurvived()), 12, 20, Ui.TEXT, false);
		Ui.hudPlate(g, "Level " + world.getLevel(), 20 + clockWidth, 20, Ui.TEXT, false);
		Ui.hudPlate(g, "Beaten: " + world.getKills(), WIDTH - 12, 20, Ui.ACCENT, true);
		int weaponX = 12;
		for (Upgrade weapon : world.getWeapons())
			weaponX += 6 + Ui.hudPlate(g, weapon.getTitle() + " " + world.getPicks(weapon), weaponX, HEIGHT - 32,
					world.isLegendary(weapon) ? Ui.ACCENT : Ui.TEXT, false);
		if (world.getSecondsSurvived() < HINT_SECONDS) {
			g.setFont(Ui.HEADING);
			Ui.centeredText(g, "Arrow keys or WASD to move. You attack by yourself.", WIDTH / 2, HEIGHT - 80, Ui.TEXT);
			Ui.centeredText(g, keys.keyName(SurvivorsAction.PAUSE) + " to pause", WIDTH / 2, HEIGHT - 56, Ui.TEXT_DIM);
		}
	}

	private void paintBanner(Graphics2D g, String title, Color color, String text, String confirmText) {
		dimScene(g);
		int w = 340;
		int h = 164;
		int y = (HEIGHT - h) / 2;
		Ui.panel(g, (WIDTH - w) / 2, y, w, h);
		g.setFont(Ui.TITLE.deriveFont(30f));
		Ui.centeredText(g, title, WIDTH / 2, y + 52, color);
		g.setFont(Ui.BODY);
		Ui.centeredText(g, text, WIDTH / 2, y + 84, Ui.TEXT);
		if (runResult != null)
			Ui.centeredText(g, runResult, WIDTH / 2, y + 108, Ui.ACCENT);
		Ui.centeredText(g, keys.keyName(SurvivorsAction.CONFIRM) + " " + confirmText + ", "
				+ keys.keyName(SurvivorsAction.PAUSE) + " for the menu", WIDTH / 2, y + 138, Ui.TEXT_DIM);
	}

	private void paintUpgradeMenu(Graphics2D g) {
		dimScene(g);
		int w = 460;
		int rowHeight = 30;
		int h = 46 + upgradeMenu.getDisplayNames().size() * rowHeight + 94;
		int x = (WIDTH - w) / 2;
		int y = (HEIGHT - h) / 2;
		Choice choice = world.getChoices().get(upgradeMenu.getSelectedIndex());
		Upgrade selected = choice.getUpgrade();
		int contentY = Ui.titledPanel(g, upgradeMenu.getTitle(), null, x, y, w, h);
		g.setFont(Ui.HEADING);
		Ui.menuList(g, upgradeMenu.getDisplayNames(), upgradeMenu.getSelectedIndex(), x + 12, contentY, w - 24,
				h - 140, rowHeight);
		for (int i = 0; i < world.getChoices().size(); i++) {
			Rarity rarity = world.getChoices().get(i).getRarity();
			g.setFont(Ui.SMALL);
			int tagWidth = g.getFontMetrics().stringWidth(rarity.getTitle()) + 10;
			Ui.tag(g, rarity.getTitle(), x + w - 22 - tagWidth, contentY + i * rowHeight + 19, Art.of(rarity));
		}
		g.setFont(Ui.BODY);
		Ui.shadowedText(g, selected.getDescription(world.getPicks(selected), choice.getRarity()), x + 16, y + h - 68,
				Ui.TEXT);
		if (selected.getBonus(choice.getRarity()) != null)
			Ui.shadowedText(g, selected.getBonus(choice.getRarity()), x + 16, y + h - 48, Ui.ACCENT);
		Ui.shadowedText(g, "Picked " + world.getPicks(selected) + " of " + selected.getMaxPicks() + " times", x + 16,
				y + h - 28, Ui.TEXT_DIM);
		g.setFont(Ui.BODY);
		Ui.centeredText(g, "Up and down to look, " + keys.keyName(SurvivorsAction.CONFIRM) + " to pick", WIDTH / 2,
				y + h + 24, Ui.TEXT_DIM);
	}

	private static void dimScene(Graphics2D g) {
		g.setColor(new Color(6, 8, 18, 140));
		g.fillRect(0, 0, WIDTH, HEIGHT);
	}

	private void paintFrameRate(Graphics2D g, long now) {
		framesThisSecond++;
		if (now - secondStartMillis >= 1000) {
			framesLastSecond = framesThisSecond;
			framesThisSecond = 0;
			secondStartMillis = now;
		}
		Ui.hudPlate(g, world.getEnemies().size() + " enemies, " + framesLastSecond + " frames a second", 12, 52,
				Ui.TEXT, false);
	}

	private static String clock(double time) {
		int seconds = (int) time;
		return String.format("%d:%02d", seconds / 60, seconds % 60);
	}
}
