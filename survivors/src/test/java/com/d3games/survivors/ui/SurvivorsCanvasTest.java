package com.d3games.survivors.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.d3games.survivors.progress.Profile;
import com.d3games.survivors.world.PermanentUpgrade;
import com.d3games.survivors.world.Upgrade;
import com.d3games.survivors.world.World;
import com.d3games.survivors.world.WorldTestAccess;
import com.d3games.toolkit.save.SaveFile;
import com.d3games.toolkit.settings.Settings;
import com.d3games.toolkit.sound.SoundPlayer;

public class SurvivorsCanvasTest {
	private final SaveFile file = SaveFile.inMemory();
	private final Profile profile = new Profile(file);
	private final SurvivorsCanvas canvas = new SurvivorsCanvas(false, profile, new Settings(file));
	private long now = 1_700_000_000_000L;

	@Before
	public void play() {
		assertTrue(canvas.isAtStart());
		tap(KeyEvent.VK_SPACE);
		assertFalse(canvas.isAtStart());
	}

	@BeforeClass
	public static void mute() {
		SoundPlayer.setMuted(true);
	}

	@AfterClass
	public static void unmute() {
		SoundPlayer.setMuted(false);
	}

	private void press(int keyCode) {
		for (KeyListener listener : canvas.getKeyListeners())
			listener.keyPressed(new KeyEvent(canvas, KeyEvent.KEY_PRESSED, now, 0, keyCode, KeyEvent.CHAR_UNDEFINED));
	}

	private void release(int keyCode) {
		for (KeyListener listener : canvas.getKeyListeners())
			listener.keyReleased(new KeyEvent(canvas, KeyEvent.KEY_RELEASED, now, 0, keyCode, KeyEvent.CHAR_UNDEFINED));
	}

	private void tap(int keyCode) {
		press(keyCode);
		release(keyCode);
	}

	/** Paces to and fro until enough gems have come in for a level, healing so as to live that long. */
	private void reachALevel() {
		press(KeyEvent.VK_D);
		for (int i = 0; i < 20_000 && canvas.getUpgradeMenu() == null; i++) {
			canvas.getWorld().getHero().heal();
			if (i % 60 == 0) {
				release(i % 120 == 0 ? KeyEvent.VK_D : KeyEvent.VK_A);
				press(i % 120 == 0 ? KeyEvent.VK_A : KeyEvent.VK_D);
			}
			frames(1);
		}
		canvas.onFocusLost();
		tap(KeyEvent.VK_SPACE);
		assertNotNull(canvas.getUpgradeMenu());
	}

	private void frames(int count) {
		for (int i = 0; i < count; i++)
			canvas.tick(now += 16);
	}

	private void die() {
		for (int i = 0; i < 100_000 && canvas.getWorld().getHero().isAlive(); i++) {
			frames(1);
			if (canvas.getUpgradeMenu() != null)
				tap(KeyEvent.VK_SPACE);
		}
		assertFalse(canvas.getWorld().getHero().isAlive());
	}

	@Test
	public void holdingTwoKeysGoesDiagonally() {
		press(KeyEvent.VK_RIGHT);
		press(KeyEvent.VK_W);
		frames(30);
		double x = canvas.getWorld().getHero().getX();
		assertTrue(x > 0);
		assertEquals(-x, canvas.getWorld().getHero().getY(), 1e-6);
		release(KeyEvent.VK_RIGHT);
		release(KeyEvent.VK_W);
		frames(30);
		assertEquals(x, canvas.getWorld().getHero().getX(), 0);
	}

	@Test
	public void oppositeKeysCancelOut() {
		press(KeyEvent.VK_A);
		press(KeyEvent.VK_D);
		frames(10);
		assertEquals(0, canvas.getWorld().getHero().getX(), 0);
	}

	@Test
	public void timeStopsWhilePausedAndIsNotCaughtUpOn() {
		frames(10);
		press(KeyEvent.VK_P);
		double time = canvas.getWorld().getSecondsSurvived();
		frames(100);
		assertEquals(time, canvas.getWorld().getSecondsSurvived(), 0);
		release(KeyEvent.VK_P);
		press(KeyEvent.VK_P);
		frames(1);
		assertEquals(time, canvas.getWorld().getSecondsSurvived(), 0);
		frames(10);
		assertTrue(canvas.getWorld().getSecondsSurvived() > time);
	}

	@Test
	public void losingFocusPausesAndLetsGoOfTheKeys() {
		press(KeyEvent.VK_RIGHT);
		canvas.onFocusLost();
		assertTrue(canvas.isPaused());
		press(KeyEvent.VK_SPACE);
		assertFalse(canvas.isPaused());
		frames(10);
		assertEquals(0, canvas.getWorld().getHero().getX(), 0);
	}

	@Test
	public void confirmStartsAgainOnlyAfterDying() {
		World first = canvas.getWorld();
		press(KeyEvent.VK_SPACE);
		release(KeyEvent.VK_SPACE);
		assertSame(first, canvas.getWorld());
		die();
		press(KeyEvent.VK_SPACE);
		assertNotSame(first, canvas.getWorld());
		assertTrue(canvas.getWorld().getHero().isAlive());
	}

	@Test
	public void aNewLevelOffersUpgradesUntilOneIsPicked() {
		reachALevel();
		double time = canvas.getWorld().getSecondsSurvived();
		frames(50);
		assertEquals(time, canvas.getWorld().getSecondsSurvived(), 0);
		draw();
		Upgrade second = canvas.getWorld().getChoices().get(1).getUpgrade();
		int before = canvas.getWorld().getPicks(second);
		tap(KeyEvent.VK_DOWN);
		tap(KeyEvent.VK_SPACE);
		assertEquals(before + 1, canvas.getWorld().getPicks(second));
		assertNull(canvas.getUpgradeMenu());
		frames(10);
		assertTrue(canvas.getWorld().getSecondsSurvived() > time);
	}

	@Test
	public void winningEndsTheRunAndConfirmStartsAnother() {
		World first = canvas.getWorld();
		WorldTestAccess.win(first);
		assertTrue(first.isWon());
		draw();
		tap(KeyEvent.VK_P);
		assertFalse(canvas.isPaused());
		tap(KeyEvent.VK_SPACE);
		assertNotSame(first, canvas.getWorld());
	}

	@Test
	public void aRunIsPutOnRecordOnceWhenItEnds() {
		WorldTestAccess.win(canvas.getWorld());
		int coins = canvas.getWorld().getCoins();
		assertTrue(coins > 0);
		frames(20);
		draw();
		assertEquals(coins, profile.getCoins());
		tap(KeyEvent.VK_ESCAPE);
		assertTrue(canvas.isAtStart());
		assertEquals(coins, profile.getCoins());
		assertEquals(1, profile.getWins());
		draw();
	}

	@Test
	public void endingARunFromThePauseMenuKeepsItsTimeAndCoins() {
		for (int i = 0; i < 800; i++) {
			canvas.getWorld().getHero().heal();
			frames(1);
			if (canvas.getUpgradeMenu() != null)
				tap(KeyEvent.VK_SPACE);
		}
		int coins = canvas.getWorld().getCoins();
		assertTrue(coins > 0);
		tap(KeyEvent.VK_P);
		draw();
		tap(KeyEvent.VK_UP);
		tap(KeyEvent.VK_SPACE);
		assertTrue(canvas.isAtStart());
		assertEquals(coins, profile.getCoins());
		assertTrue(profile.getLongestRun() > 10);
	}

	@Test
	public void escapeLeavesSettingsBeforeItLeavesThePauseMenu() {
		tap(KeyEvent.VK_ESCAPE);
		tap(KeyEvent.VK_DOWN);
		tap(KeyEvent.VK_SPACE);
		draw();
		tap(KeyEvent.VK_ESCAPE);
		assertTrue(canvas.isPaused());
		tap(KeyEvent.VK_ESCAPE);
		assertFalse(canvas.isPaused());
	}

	@Test
	public void losingFocusLeavesAnOpenMenuAlone() {
		tap(KeyEvent.VK_P);
		tap(KeyEvent.VK_DOWN);
		tap(KeyEvent.VK_SPACE);
		canvas.onFocusLost();
		assertEquals("Settings", canvas.getMenuScreen().getMenu().getTitle());
	}

	@Test
	public void upgradesBoughtOnTheStartScreenCountInTheNextRun() {
		profile.recordRun(1, false, PermanentUpgrade.STRENGTH.getPrice(0));
		tap(KeyEvent.VK_P);
		tap(KeyEvent.VK_UP);
		tap(KeyEvent.VK_SPACE);
		tap(KeyEvent.VK_DOWN);
		tap(KeyEvent.VK_SPACE);
		tap(KeyEvent.VK_DOWN);
		tap(KeyEvent.VK_DOWN); // health, after strength and attack speed
		tap(KeyEvent.VK_SPACE);
		assertEquals(1, profile.getLevel(PermanentUpgrade.HEALTH));
		draw();
		tap(KeyEvent.VK_SPACE);
		assertEquals("Not enough coins", canvas.getMenuScreen().getMessage());
		draw();
		tap(KeyEvent.VK_ESCAPE);
		tap(KeyEvent.VK_UP);
		tap(KeyEvent.VK_SPACE);
		assertTrue(canvas.getWorld().getHero().getMaxHealth() > 100);
	}

	@Test
	public void bossesChestsAndPickupsCanBeDrawn() {
		WorldTestAccess.addBossAndPickups(canvas.getWorld());
		frames(2);
		draw();
	}

	@Test
	public void fusesAndEnemyShotsCanBeDrawn() {
		WorldTestAccess.addSpecialEnemies(canvas.getWorld());
		for (int i = 0; i < 150 && canvas.getWorld().getEnemyShots().isEmpty(); i++) {
			frames(1);
			draw();
		}
		assertFalse(canvas.getWorld().getEnemyShots().isEmpty());
	}

	@Test
	public void everyWeaponAndItsSpecialTrickCanBeDrawn() {
		WorldTestAccess.takeEverythingLegendary(canvas.getWorld());
		canvas.getWorld().fillTo(150);
		for (int i = 0; i < 300; i++) {
			canvas.getWorld().getHero().heal();
			frames(1);
			if (canvas.getUpgradeMenu() != null)
				tap(KeyEvent.VK_SPACE);
			if (i % 5 == 0)
				draw();
		}
		assertFalse(canvas.getWorld().getMines().isEmpty());
	}

	@Test
	public void enemiesAppearOutOfSight() {
		double corner = Math.hypot(SurvivorsCanvas.WIDTH, SurvivorsCanvas.HEIGHT) / 2;
		assertTrue(World.SPAWN_DISTANCE > corner + Art.BIGGEST_SPRITE / 2);
	}

	@Test
	public void everyStateCanBeDrawn() {
		draw();
		press(KeyEvent.VK_P);
		draw();
		press(KeyEvent.VK_SPACE);
		die();
		draw();
	}

	private void draw() {
		BufferedImage image = new BufferedImage(SurvivorsCanvas.WIDTH, SurvivorsCanvas.HEIGHT, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		canvas.renderFrame(g, now);
		g.dispose();
	}
}
