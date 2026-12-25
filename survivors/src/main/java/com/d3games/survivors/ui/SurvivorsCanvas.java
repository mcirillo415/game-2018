package com.d3games.survivors.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import com.d3games.survivors.world.Body;
import com.d3games.survivors.world.Bolt;
import com.d3games.survivors.world.Enemy;
import com.d3games.survivors.world.Gem;
import com.d3games.survivors.world.Hero;
import com.d3games.survivors.world.Upgrade;
import com.d3games.survivors.world.World;
import com.d3games.toolkit.input.HeldKeys;
import com.d3games.toolkit.input.KeyBindings;
import com.d3games.toolkit.loop.FixedTimestep;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;
import com.d3games.toolkit.sound.SoundPlayer;
import com.d3games.toolkit.sprite.SpriteScaler;
import com.d3games.toolkit.ui.GameCanvas;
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

	private final boolean stress;
	private final KeyBindings<SurvivorsAction> keys = KeyBindings.load(SurvivorsAction.values(), null);
	private final HeldKeys<SurvivorsAction> held = new HeldKeys<>(keys);
	private final FixedTimestep timestep = new FixedTimestep(STEPS_PER_SECOND, MAX_STEPS_PER_FRAME);
	private final transient SpriteScaler sprites = new SpriteScaler();
	private World world;
	private boolean paused;
	/** The upgrades on offer, or null while playing. */
	private Menu upgradeMenu;

	private int framesThisSecond;
	private int framesLastSecond;
	private long secondStartMillis;

	/** @param stress keep a full horde and an undying hero, and show the frame rate */
	public SurvivorsCanvas(boolean stress) {
		super(WIDTH, HEIGHT);
		this.stress = stress;
		startRun();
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

	private void startRun() {
		world = new World(new Random(), event -> SoundPlayer.play(SurvivorsSound.of(event)));
		upgradeMenu = null;
		timestep.reset();
	}

	private void act(SurvivorsAction action) {
		boolean alive = world.getHero().isAlive();
		if (action == SurvivorsAction.PAUSE && alive)
			setPaused(!paused);
		else if (action == SurvivorsAction.CONFIRM && paused)
			setPaused(false);
		else if (action == SurvivorsAction.CONFIRM && !alive)
			startRun();
		else if (upgradeMenu != null && !paused)
			useUpgradeMenu(action);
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
		upgradeMenu = new Menu("Level " + world.getLevel() + "! Choose an upgrade");
		for (Upgrade upgrade : world.getChoices())
			upgradeMenu.add(upgrade.getTitle(), () -> {
				world.choose(upgrade);
				openUpgradeMenu();
				return MenuResult.close();
			});
	}

	private void setPaused(boolean paused) {
		this.paused = paused;
		timestep.reset();
	}

	@Override
	protected void onFocusLost() {
		held.releaseAll();
		if (world.getHero().isAlive() && !stress)
			setPaused(true);
	}

	@Override
	protected void tick(long now) {
		if (paused || upgradeMenu != null)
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
		return paused;
	}

	// ---------------------------------------------------------------- drawing

	@Override
	protected void render(Graphics2D g, long now) {
		Hero hero = world.getHero();
		// Blending between steps keeps movement smooth. A stopped world has nothing to blend towards.
		double progress = paused || upgradeMenu != null || !hero.isAlive() ? 1 : timestep.getStepProgress();
		double left = hero.getDrawX(progress) - WIDTH / 2;
		double top = hero.getDrawY(progress) - HEIGHT / 2;

		paintGround(g, left, top);
		paintBodies(g, left, top, progress);
		paintHud(g);
		if (!hero.isAlive())
			paintBanner(g, "GAME OVER", new Color(240, 80, 70),
					"You lasted " + clock() + ", reached level " + world.getLevel() + " and beat " + world.getKills(), "to try again");
		else if (paused)
			paintBanner(g, "PAUSED", Ui.ACCENT, clock() + " so far", "to continue");
		else if (upgradeMenu != null)
			paintUpgradeMenu(g);
		if (stress)
			paintFrameRate(g, now);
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
		for (Gem gem : world.getGems())
			paint(g, Art.GEM, gem, left, top, progress);
		List<Enemy> inView = new ArrayList<>();
		for (Enemy enemy : world.getEnemies())
			if (Math.abs(enemy.getX() - hero.getX()) < WIDTH / 2 + Art.BIGGEST_SPRITE
					&& Math.abs(enemy.getY() - hero.getY()) < HEIGHT / 2 + Art.BIGGEST_SPRITE)
				inView.add(enemy);
		inView.sort(Comparator.comparingDouble(Body::getY));
		for (Enemy enemy : inView)
			paint(g, Art.of(enemy), enemy, left, top, progress);
		paintHero(g, hero);
		for (Bolt bolt : world.getBolts())
			paint(g, Art.BOLT, bolt, left, top, progress);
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
		Ui.hpBar(g, x - 20, y + 20, 40, 6, hero.getHealth(), hero.getMaxHealth());
	}

	/** Draws a body where it is in a view whose top left corner is at the given place in the world. */
	private void paint(Graphics2D g, BufferedImage image, Body body, double left, double top, double progress) {
		sprites.drawCentered(g, image, body.getDrawX(progress) - left, body.getDrawY(progress) - top);
	}

	private void paintHud(Graphics2D g) {
		Ui.bar(g, 4, 4, WIDTH - 8, 10, world.getExperience() / (double) world.getExperienceNeeded(), Ui.EXP_BAR);
		int clockWidth = Ui.hudPlate(g, clock(), 12, 20, Ui.TEXT, false);
		Ui.hudPlate(g, "Level " + world.getLevel(), 20 + clockWidth, 20, Ui.TEXT, false);
		Ui.hudPlate(g, "Beaten: " + world.getKills(), WIDTH - 12, 20, Ui.ACCENT, true);
		if (world.getSecondsSurvived() < HINT_SECONDS) {
			g.setFont(Ui.HEADING);
			Ui.centeredText(g, "Arrow keys or WASD to move. You shoot by yourself.", WIDTH / 2, HEIGHT - 60, Ui.TEXT);
			Ui.centeredText(g, keys.keyName(SurvivorsAction.PAUSE) + " to pause", WIDTH / 2, HEIGHT - 36, Ui.TEXT_DIM);
		}
	}

	private void paintBanner(Graphics2D g, String title, Color color, String text, String confirmText) {
		dimScene(g);
		int w = 340;
		int h = 140;
		int y = (HEIGHT - h) / 2;
		Ui.panel(g, (WIDTH - w) / 2, y, w, h);
		g.setFont(Ui.TITLE.deriveFont(30f));
		Ui.centeredText(g, title, WIDTH / 2, y + 52, color);
		g.setFont(Ui.BODY);
		Ui.centeredText(g, text, WIDTH / 2, y + 84, Ui.TEXT);
		Ui.centeredText(g, "Press " + keys.keyName(SurvivorsAction.CONFIRM) + " " + confirmText, WIDTH / 2, y + 114,
				Ui.TEXT_DIM);
	}

	private void paintUpgradeMenu(Graphics2D g) {
		dimScene(g);
		int w = 380;
		int rowHeight = 30;
		int h = 46 + upgradeMenu.getDisplayNames().size() * rowHeight + 74;
		int x = (WIDTH - w) / 2;
		int y = (HEIGHT - h) / 2;
		Upgrade selected = world.getChoices().get(upgradeMenu.getSelectedIndex());
		int contentY = Ui.titledPanel(g, upgradeMenu.getTitle(), null, x, y, w, h);
		g.setFont(Ui.HEADING);
		Ui.menuList(g, upgradeMenu.getDisplayNames(), upgradeMenu.getSelectedIndex(), x + 12, contentY, w - 24,
				h - 120, rowHeight);
		g.setFont(Ui.BODY);
		Ui.shadowedText(g, selected.getDescription(), x + 16, y + h - 48, Ui.TEXT);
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

	private String clock() {
		int seconds = (int) world.getSecondsSurvived();
		return String.format("%d:%02d", seconds / 60, seconds % 60);
	}
}
