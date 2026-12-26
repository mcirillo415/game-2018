package com.d3games.survivors.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.Test;

public class SpecialEnemiesTest {
	private static final double STEP = 1 / 60.0;

	private final List<WorldEvent> events = new ArrayList<>();
	private final World world = new World(new Random(1), events::add);
	private final Hero hero = world.getHero();

	private Enemy add(EnemyKind kind, double x, double y, int health) {
		Enemy enemy = Enemy.create(kind, 60, health, world);
		enemy.placeAt(x, y);
		world.add(enemy);
		return enemy;
	}

	private void run(double seconds, double directionX, double directionY) {
		for (int i = 0; i < Math.round(seconds / STEP); i++) {
			world.update(STEP, directionX, directionY);
			while (world.isChoosing())
				world.choose(world.getChoices().get(0));
		}
	}

	private long count(EnemyKind kind) {
		return world.getEnemies().stream().filter(enemy -> enemy.getKind() == kind).count();
	}

	@Test
	public void aSplitterBurstsOnceIntoSmallerOnes() {
		world.strike(add(EnemyKind.SPLITTER, 400, 0, 10), 10);
		world.update(STEP, 0, 0);
		assertEquals(0, count(EnemyKind.SPLITTER));
		assertEquals(World.SPLITLINGS_PER_SPLITTER, count(EnemyKind.SPLITLING));
		for (Enemy enemy : new ArrayList<>(world.getEnemies()))
			world.strike(enemy, 10_000);
		world.update(STEP, 0, 0);
		assertEquals(0, count(EnemyKind.SPLITLING));
	}

	@Test
	public void splittingDoesNotGrowTheHordePastItsLimit() {
		Enemy splitter = add(EnemyKind.SPLITTER, 400, 0, 10);
		world.fillTo(World.MAX_ENEMIES);
		world.strike(splitter, 10);
		world.update(STEP, 0, 0);
		assertTrue(world.getEnemies().size() <= World.MAX_ENEMIES);
	}

	@Test
	public void anExploderHurtsTheHeroAndTheHordeAround() {
		add(EnemyKind.EXPLODER, Exploder.LIGHT_DISTANCE - 1, 0, 10_000);
		Enemy grunt = new Enemy(EnemyKind.GRUNT, 110, 0, 0, 15);
		world.add(grunt);
		world.update(STEP, 0, 0);
		assertTrue(events.contains(WorldEvent.FUSE_LIT));
		assertEquals(Hero.MAX_HEALTH, hero.getHealth());
		run(Exploder.FUSE_SECONDS + STEP, 0, 0);
		assertEquals(Hero.MAX_HEALTH - Exploder.BLAST_DAMAGE, hero.getHealth());
		assertEquals(0, count(EnemyKind.EXPLODER));
		assertFalse(grunt.isAlive());
		assertEquals("only the grunt leaves a gem", 1, world.getGems().size());
	}

	@Test
	public void theHeroCanRunFromAnExploder() {
		add(EnemyKind.EXPLODER, -Exploder.LIGHT_DISTANCE + 10, 0, 10_000);
		run(Exploder.FUSE_SECONDS + 0.1, 1, 0);
		assertTrue(events.contains(WorldEvent.EXPLOSION));
		assertEquals(Hero.MAX_HEALTH, hero.getHealth());
	}

	@Test
	public void anExploderBeatenInTimeDoesNotGoOff() {
		Enemy exploder = add(EnemyKind.EXPLODER, 40, 0, 10_000);
		run(Exploder.FUSE_SECONDS / 2, 0, 0);
		world.strike(exploder, 10_000);
		run(1, 0, 0);
		assertFalse(events.contains(WorldEvent.EXPLOSION));
		assertEquals(Hero.MAX_HEALTH, hero.getHealth());
	}

	@Test
	public void aSpitterStopsAtADistanceAndWarnsBeforeItShoots() {
		Enemy spitter = add(EnemyKind.SPITTER, Spitter.SETTLE_DISTANCE + 20, 0, 10_000);
		run(1, 0, 0);
		double x = spitter.getX();
		assertEquals(Spitter.SETTLE_DISTANCE, x, 2);
		boolean warned = false;
		while (world.getEnemyShots().isEmpty()) {
			warned = spitter.isWindingUp();
			run(STEP, 0, 0);
			assertTrue(world.getSecondsSurvived() < 5);
		}
		assertTrue(warned);
		assertEquals(x, spitter.getX(), 0);
	}

	@Test
	public void aShotHitsAHeroWhoStandsStillButNotOneWhoStepsAside() {
		add(EnemyKind.SPITTER, 200, 0, 10_000);
		while (world.getEnemyShots().isEmpty())
			run(STEP, 0, 0);
		run(0.4, 0, 1);
		run(1.4, 0, 0);
		assertEquals(Hero.MAX_HEALTH, hero.getHealth());
		while (hero.getHealth() == Hero.MAX_HEALTH) {
			run(STEP, 0, 0);
			assertTrue(world.getSecondsSurvived() < 12);
		}
		assertEquals(Hero.MAX_HEALTH - EnemyShot.DAMAGE, hero.getHealth());
	}

	@Test
	public void aSpitterFollowsAHeroWhoLeaves() {
		Enemy spitter = add(EnemyKind.SPITTER, 200, 0, 10_000);
		run(0.5, 0, 0);
		assertEquals(200, spitter.getX(), 0);
		hero.placeAt(-200, 0);
		run(0.5, 0, 0);
		assertTrue(spitter.getX() < 200);
	}

	@Test
	public void thereAreNeverMoreThanAFewSpitters() {
		world.fillTo(World.MAX_ENEMIES);
		assertEquals(EnemyKind.SPITTER.getMaxAtOnce(), count(EnemyKind.SPITTER));
	}
}
