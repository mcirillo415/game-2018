package com.d3games.survivors.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.Test;

public class WorldTest {
	private static final double STEP = 1 / 60.0;

	private final List<WorldEvent> events = new ArrayList<>();
	private final World world = new World(new Random(1), events::add);
	private final Hero hero = world.getHero();

	private static Enemy grunt(double x, double y, double speed) {
		return new Enemy(EnemyKind.GRUNT, x, y, speed, World.FIRST_HEALTH);
	}

	private void run(double seconds, double directionX, double directionY) {
		for (int i = 0; i < Math.round(seconds / STEP); i++)
			step(directionX, directionY);
	}

	private void step(double directionX, double directionY) {
		world.update(STEP, directionX, directionY);
		while (world.isChoosing())
			world.choose(world.getChoices().get(0));
	}

	/** Steps on until the hero has an upgrade to choose, by dropping gems at their feet. */
	private void reachNextLevel() {
		for (int i = world.getExperience(); i < world.getExperienceNeeded(); i++)
			world.add(new Gem(hero.getX(), hero.getY(), 1));
		world.update(STEP, 0, 0);
	}

	@Test
	public void beatenEnemiesDropGemsThatFlyToAHeroNearby() {
		world.add(grunt(150, 0, 0));
		run(1.5, 0, 0);
		assertEquals(1, world.getGems().size());
		assertEquals(0, world.getExperience());
		run(1, 1, 0);
		assertTrue(world.getGems().isEmpty());
		assertEquals(1, world.getExperience());
	}

	@Test
	public void theWorldWaitsWhileThereIsAnUpgradeToChoose() {
		reachNextLevel();
		assertEquals(2, world.getLevel());
		assertEquals(0, world.getExperience());
		assertEquals(3, world.getChoices().size());
		double time = world.getSecondsSurvived();
		world.update(STEP, 1, 0);
		assertEquals(time, world.getSecondsSurvived(), 0);
		Upgrade upgrade = world.getChoices().get(0).getUpgrade();
		world.choose(world.getChoices().get(0));
		assertEquals(upgrade == Upgrade.BOLTS ? 2 : 1, world.getPicks(upgrade));
		world.update(STEP, 1, 0);
		assertTrue(world.getSecondsSurvived() > time);
	}

	@Test
	public void severalLevelsAtOnceGiveAChoiceEach() {
		world.add(new Gem(0, 0, 5 + 8 + 2));
		world.update(STEP, 0, 0);
		assertEquals(2, world.getLevel());
		world.choose(world.getChoices().get(0));
		assertEquals(3, world.getLevel());
		world.choose(world.getChoices().get(0));
		assertFalse(world.isChoosing());
		assertEquals(2, world.getExperience());
	}

	@Test
	public void upgradesRunOutAndLevelsThenComeWithoutAChoice() {
		int total = World.MAX_WEAPONS * Weapon.MAX_LEVEL - 1; // the first weapon starts at level 1
		for (Upgrade upgrade : Upgrade.values())
			if (!upgrade.isWeapon())
				total += upgrade.getMaxPicks();
		for (int i = 0; i < total; i++) {
			hero.heal();
			reachNextLevel();
			world.choose(world.getChoices().get(0));
		}
		for (Upgrade upgrade : Upgrade.values())
			if (!upgrade.isWeapon() || world.getWeapons().contains(upgrade))
				assertEquals(upgrade.getMaxPicks(), world.getPicks(upgrade));
		assertEquals(World.MAX_WEAPONS, world.getWeapons().size());
		reachNextLevel();
		assertFalse(world.isChoosing());
		assertTrue("gems that count double can bring more levels", world.getLevel() >= total + 2);
	}

	@Test
	public void thickSkinRaisesHealthNowAndForLater() {
		hero.hurt(30);
		Upgrade.HEALTH.apply(hero, Rarity.COMMON);
		assertEquals(95, hero.getHealth());
		assertEquals(125, hero.getMaxHealth());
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
		Enemy enemy = grunt(400, 300, 60);
		world.add(enemy);
		run(1, 0, 0);
		assertEquals(440, enemy.distanceTo(hero), 0.01);
	}

	@Test
	public void theWeaponShootsTheNearestEnemyByItself() {
		Enemy near = grunt(200, 0, 0);
		Enemy far = grunt(-250, 0, 0);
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
		world.add(grunt(500, 0, 0));
		run(0.5, 0, 0);
		assertTrue(world.getProjectiles().isEmpty());
	}

	@Test
	public void aCrowdHurtsNoFasterThanOneEnemy() {
		for (int i = 0; i < 20; i++)
			world.add(grunt(15 + i * 0.1, 0, 0));
		run(Hero.SAFE_SECONDS / 2, 0, 0);
		assertEquals(Hero.MAX_HEALTH - EnemyKind.GRUNT.getTouchDamage(), hero.getHealth());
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
		Enemy first = grunt(450, 0, 0);
		Enemy second = grunt(450, 0, 0);
		world.add(first);
		world.add(second);
		run(1, 0, 0);
		assertTrue(first.distanceTo(second) > EnemyKind.GRUNT.getRadius() * 1.8);
	}

	@Test
	public void enemiesLeftBehindComeBackFromJustOutOfSight() {
		Enemy lost = grunt(World.LOST_DISTANCE + 50, 0, 0);
		world.add(lost);
		world.update(STEP, 0, 0);
		assertEquals(World.SPAWN_DISTANCE, lost.distanceTo(hero), 0.01);
		assertEquals("must not be drawn sliding there", lost.getX(), lost.getDrawX(0), 0);
	}

	@Test
	public void newKindsAppearAsTimeGoesOn() {
		Set<EnemyKind> seen = EnumSet.noneOf(EnemyKind.class);
		while (world.getSecondsSurvived() < 300) {
			hero.heal();
			step(1, 0);
			for (Enemy enemy : world.getEnemies())
				if (seen.add(enemy.getKind()))
					assertTrue(world.getSecondsSurvived() >= enemy.getKind().getFirstSecond());
		}
		assertEquals(EnumSet.allOf(EnemyKind.class), seen);
	}

	@Test
	public void beatingABruteIsWorthMore() {
		world.add(new Enemy(EnemyKind.BRUTE, 100, 0, 0, 10));
		run(0.5, 0, 0);
		assertEquals(1, world.getGems().size());
		assertEquals(EnemyKind.BRUTE.getGemValue(), world.getGems().get(0).getValue());
	}

	@Test
	public void theWorstOfSeveralEnemiesTouchingCounts() {
		world.add(grunt(15, 0, 0));
		world.add(new Enemy(EnemyKind.BRUTE, -20, 0, 0, 1000));
		world.update(STEP, 0, 0);
		assertEquals(Hero.MAX_HEALTH - EnemyKind.BRUTE.getTouchDamage(), hero.getHealth());
	}

	@Test
	public void aChargerStopsThenDashesWhereTheHeroWas() {
		Charger charger = new Charger(Charger.CHARGE_DISTANCE - 1, 0, 50, 1000);
		charger.update(hero, STEP);
		assertTrue(charger.isWindingUp());
		double x = charger.getX();
		charger.update(hero, Charger.WIND_UP_SECONDS / 2);
		assertEquals(x, charger.getX(), 0);
		charger.update(hero, Charger.WIND_UP_SECONDS / 2);
		assertFalse(charger.isWindingUp());
		hero.placeAt(0, 100);
		for (int i = 0; i < 30; i++)
			charger.update(hero, STEP);
		assertEquals(x - Charger.DASH_SPEED / 2, charger.getX(), 0.01);
		assertEquals("a dash doesn't turn", 0, charger.getY(), 1e-9);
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
