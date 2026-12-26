package com.d3games.survivors.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.Test;

public class BossAndPickupTest {
	private static final double STEP = 1 / 60.0;

	private final List<WorldEvent> events = new ArrayList<>();
	private final World world = new World(new Random(1), events::add);
	private final Hero hero = world.getHero();

	private void run(double seconds) {
		for (int i = 0; i < Math.round(seconds / STEP); i++) {
			world.update(STEP, 0, 0);
			while (world.isChoosing())
				world.choose(world.getChoices().get(0));
		}
	}

	private void drop(Pickup.Kind kind) {
		world.add(new Pickup(kind, hero.getX(), hero.getY()));
	}

	private Enemy grunt(double x, double y) {
		Enemy enemy = new Enemy(EnemyKind.GRUNT, x, y, 0, World.FIRST_HEALTH);
		world.add(enemy);
		return enemy;
	}

	@Test
	public void theFirstBossComesOnTime() {
		while (world.getSecondsSurvived() < World.SECONDS_BETWEEN_BOSSES - 1) {
			hero.heal();
			run(STEP);
		}
		assertNull(world.getBoss());
		hero.heal();
		run(1.1);
		assertEquals(1, world.getBoss().getNumber());
		assertTrue(events.contains(WorldEvent.BOSS_APPEARED));
	}

	@Test
	public void aBeatenBossLeavesAChestWithAnUpgradeThatIsNotALevel() {
		world.bringBoss(1);
		world.getBoss().placeAt(200, 0);
		world.strike(world.getBoss(), Double.MAX_VALUE);
		assertFalse(world.isOver());
		assertEquals(Pickup.Kind.CHEST, world.getPickups().get(0).getKind());
		world.getPickups().get(0).placeAt(hero.getX(), hero.getY());
		world.update(STEP, 0, 0);
		assertTrue(world.isOpeningTreasure());
		assertEquals(1, world.getLevel());
		world.choose(world.getChoices().get(0));
		assertFalse(world.isChoosing());
		assertTrue(world.getPickups().isEmpty());
	}

	@Test
	public void beatingTheLastBossWins() {
		WorldTestAccess.win(world);
		assertTrue(world.isWon());
		assertTrue(world.isOver());
		double time = world.getSecondsSurvived();
		world.update(STEP, 1, 0);
		assertEquals(time, world.getSecondsSurvived(), 0);
	}

	@Test
	public void laterBossesTakeTurnsDashingAndCallingRunners() {
		int[] calls = { 0 };
		Boss boss = new Boss(2, 0, 1000, caller -> calls[0]++);
		boss.placeAt(200, 0);
		boolean dashedFirst = false;
		for (int i = 0; i < 15 / STEP && calls[0] == 0; i++) {
			boss.update(hero, STEP);
			dashedFirst |= boss.isWindingUp();
		}
		assertTrue(dashedFirst);
		assertEquals(1, calls[0]);
	}

	@Test
	public void theFirstBossOnlyDashes() {
		Boss boss = new Boss(1, 0, 1000, caller -> {
			throw new AssertionError("called runners");
		});
		boss.placeAt(200, 0);
		for (int i = 0; i < 30 / STEP; i++)
			boss.update(hero, STEP);
	}

	@Test
	public void calledRunnersJoinTheHorde() {
		world.bringBoss(2);
		world.getBoss().placeAt(250, 0);
		for (int i = 0; i < 12 / STEP; i++) {
			hero.heal();
			run(STEP);
			if (world.getEnemies().stream().anyMatch(enemy -> enemy.getKind() == EnemyKind.RUNNER))
				return; // too early in the run for any to have come by themselves
		}
		throw new AssertionError("no runners came");
	}

	@Test
	public void foodHealsButWaitsUntilItIsNeeded() {
		drop(Pickup.Kind.FOOD);
		run(STEP);
		assertEquals(1, world.getPickups().size());
		hero.hurt(50);
		run(STEP);
		assertTrue(world.getPickups().isEmpty());
		assertEquals(Hero.MAX_HEALTH - 50 + World.FOOD_HEALTH, hero.getHealth());
	}

	@Test
	public void aMagnetPullsInGemsFromAnywhere() {
		world.add(new Gem(900, 0, 1));
		run(1);
		assertEquals(1, world.getGems().size());
		drop(Pickup.Kind.MAGNET);
		run(3);
		assertTrue(world.getGems().isEmpty());
	}

	@Test
	public void aBombBeatsTheHordeInSightButOnlyHurtsABoss() {
		Enemy near = grunt(-300, 100);
		Enemy outOfSight = grunt(650, 0);
		world.bringBoss(1);
		world.getBoss().placeAt(400, 0);
		drop(Pickup.Kind.BOMB);
		world.update(STEP, 0, 0);
		assertFalse(near.isAlive());
		assertTrue(outOfSight.isAlive());
		assertNotNull(world.getBoss());
		assertEquals(0.9, world.getBoss().getHealthShare(), 0.02);
	}

	@Test
	public void pickupsComeByTheClockNotByTheKill() {
		run(30);
		int before = world.getPickups().size();
		hero.heal();
		for (int i = 0; i < 200; i++)
			world.strike(grunt(400, 0), 1000);
		assertTrue(world.getPickups().size() <= before + 1);
	}

	@Test
	public void onlyBossesDropChests() {
		Set<Pickup.Kind> seen = EnumSet.noneOf(Pickup.Kind.class);
		for (int seed = 0; seed < 60; seed++) {
			World other = new World(new Random(seed), event -> {
			});
			for (int i = 0; i < 17 / STEP; i++) {
				other.getHero().heal();
				other.update(STEP, 0, 0);
				while (other.isChoosing())
					other.choose(other.getChoices().get(0));
			}
			Enemy enemy = new Enemy(EnemyKind.GRUNT, 900, 0, 0, 1);
			other.strike(enemy, 1);
			for (Pickup pickup : other.getPickups())
				seen.add(pickup.getKind());
		}
		assertEquals(EnumSet.of(Pickup.Kind.FOOD, Pickup.Kind.MAGNET, Pickup.Kind.BOMB), seen);
	}
}
