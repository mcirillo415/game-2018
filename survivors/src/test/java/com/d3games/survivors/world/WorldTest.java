package com.d3games.survivors.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.Test;

public class WorldTest {
	private static final double STEP = 1 / 60.0;

	private final List<WorldEvent> events = new ArrayList<>();
	private final World world = new World(new Random(1), events::add);
	private final Hero hero = world.getHero();

	private void run(double seconds, double directionX, double directionY) {
		for (int i = 0; i < Math.round(seconds / STEP); i++)
			world.update(STEP, directionX, directionY);
	}

	@Test
	public void theHeroIsNoFasterDiagonally() {
		run(0.5, 1, 0);
		assertEquals(Hero.SPEED / 2, hero.getX(), 0.01);
		assertEquals(0, hero.getY(), 0.01);
		run(0.5, -1, 1);
		assertEquals(Hero.SPEED / 2, Math.hypot(hero.getX() - Hero.SPEED / 2, hero.getY()), 0.01);
	}

	@Test
	public void enemiesChaseTheHero() {
		Enemy enemy = new Enemy(400, 300, 60);
		world.add(enemy);
		run(1, 0, 0);
		assertEquals(440, enemy.distanceTo(hero), 0.01);
	}

	@Test
	public void theWeaponShootsTheNearestEnemyByItself() {
		Enemy near = new Enemy(200, 0, 0);
		Enemy far = new Enemy(-250, 0, 0);
		world.add(far);
		world.add(near);
		run(0.5, 0, 0);
		assertTrue(near.isFlashing());
		run(0.5, 0, 0);
		assertFalse(world.getEnemies().contains(near));
		assertTrue(far.isAlive());
		assertEquals(1, world.getKills());
		assertEquals(1, Collections.frequency(events, WorldEvent.ENEMY_KILLED));
	}

	@Test
	public void theWeaponHoldsFireWithNothingInRange() {
		world.add(new Enemy(500, 0, 0));
		run(0.5, 0, 0);
		assertTrue(world.getBolts().isEmpty());
	}

	@Test
	public void aCrowdHurtsNoFasterThanOneEnemy() {
		for (int i = 0; i < 20; i++)
			world.add(new Enemy(15 + i * 0.1, 0, 0));
		run(Hero.SAFE_SECONDS / 2, 0, 0);
		assertEquals(Hero.MAX_HEALTH - Enemy.TOUCH_DAMAGE, hero.getHealth());
	}

	@Test
	public void everythingStopsWhenTheHeroDies() {
		for (int i = 0; i < 120 && hero.isAlive(); i++) {
			world.fillTo(200);
			run(1, 0, 0);
		}
		assertFalse(hero.isAlive());
		assertEquals(1, Collections.frequency(events, WorldEvent.HERO_DIED));
		double time = world.getSecondsSurvived();
		double x = hero.getX();
		run(1, 1, 0);
		assertEquals(time, world.getSecondsSurvived(), 0);
		assertEquals(x, hero.getX(), 0);
	}

	@Test
	public void enemiesOnTheSameSpotSpreadOut() {
		Enemy first = new Enemy(450, 0, 0);
		Enemy second = new Enemy(450, 0, 0);
		world.add(first);
		world.add(second);
		run(1, 0, 0);
		assertTrue(first.distanceTo(second) > Enemy.RADIUS * 1.8);
	}

	@Test
	public void enemiesLeftBehindComeBackFromJustOutOfSight() {
		Enemy lost = new Enemy(World.LOST_DISTANCE + 50, 0, 0);
		world.add(lost);
		world.update(STEP, 0, 0);
		assertEquals(World.SPAWN_DISTANCE, lost.distanceTo(hero), 0.01);
		assertEquals("must not be drawn sliding there", lost.getX(), lost.getDrawX(0), 0);
	}

	@Test
	public void theHordeGrowsButNotForever() {
		run(10, 1, 0);
		int early = world.getEnemies().size() + world.getKills();
		assertTrue(early > 3);
		hero.heal();
		run(10, 1, 0);
		assertTrue(world.getEnemies().size() + world.getKills() > 2 * early);
		world.fillTo(World.MAX_ENEMIES);
		for (int i = 0; i < 5; i++) {
			hero.heal();
			run(1, 1, 0);
			assertTrue(world.getEnemies().size() <= World.MAX_ENEMIES);
		}
	}
}
