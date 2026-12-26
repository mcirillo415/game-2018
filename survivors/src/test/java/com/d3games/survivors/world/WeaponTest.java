package com.d3games.survivors.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Random;

import org.junit.Test;

public class WeaponTest {
	private static final double STEP = 1 / 60.0;

	private World world;

	private void start(Upgrade weapon) {
		world = new World(new Random(1), event -> {
		}, weapon);
	}

	/** An enemy that stands still and can take a lot. */
	private Enemy dummy(double x, double y) {
		Enemy enemy = new Enemy(EnemyKind.GRUNT, x, y, 0, 100_000);
		world.add(enemy);
		return enemy;
	}

	private void run(double seconds) {
		for (int i = 0; i < Math.round(seconds / STEP); i++) {
			world.getHero().heal();
			world.update(STEP, 0, 0);
		}
	}

	/** Whether each of these was hurt at some point within a while. */
	private void assertHurt(double seconds, boolean[] expected, Enemy... enemies) {
		boolean[] hurt = new boolean[enemies.length];
		for (int i = 0; i < Math.round(seconds / STEP); i++) {
			run(STEP);
			for (int e = 0; e < enemies.length; e++)
				hurt[e] |= enemies[e].isFlashing();
		}
		for (int e = 0; e < enemies.length; e++)
			assertEquals("enemy " + e, expected[e], hurt[e]);
	}

	private Choice offerOf(Upgrade upgrade) {
		return world.getChoices().stream().filter(choice -> choice.getUpgrade() == upgrade).findFirst().orElse(null);
	}

	private void levelUp(Weapon weapon, int level) {
		while (weapon.getLevel() < level)
			weapon.levelUp();
	}

	@Test
	public void aPlainBoltStopsAtTheFirstEnemy() {
		start(Upgrade.BOLTS);
		assertHurt(1.5, new boolean[] { true, false }, dummy(100, 0), dummy(160, 0));
	}

	@Test
	public void aSpearGoesThroughEverythingInItsWay() {
		start(Upgrade.SPEAR);
		assertHurt(1, new boolean[] { true, true, true, false }, dummy(100, 0), dummy(160, 0), dummy(250, 0),
				dummy(100, 120));
	}

	@Test
	public void aProjectileHurtsEachEnemyOnce() {
		start(Upgrade.AURA); // out of reach of these
		world.add(new Enemy(EnemyKind.BRUTE, 200, 0, 0, 50));
		world.launch(new Projectile(ProjectileKind.SPEAR, world.getHero(), 0, 30, Projectile.UNLIMITED, 0));
		run(1);
		assertEquals(0, world.getKills());
		world.launch(new Projectile(ProjectileKind.SPEAR, world.getHero(), 0, 30, Projectile.UNLIMITED, 0));
		run(1);
		assertEquals(1, world.getKills());
	}

	@Test
	public void projectilesHitAsManyEnemiesAsTheyCan() {
		start(Upgrade.AURA);
		Enemy[] row = { dummy(120, 0), dummy(160, 0), dummy(200, 0) };
		world.launch(new Projectile(ProjectileKind.BOLT, world.getHero(), 0, 10, 2, 0));
		assertHurt(1, new boolean[] { true, true, false }, row);
	}

	@Test
	public void aFireballStopsAtTheFirstEnemyButHurtsThoseAround() {
		start(Upgrade.FIREBALL);
		assertHurt(1, new boolean[] { true, true, true, false }, dummy(150, 0), dummy(185, 0), dummy(150, 50),
				dummy(260, 0));
	}

	@Test
	public void theSwordSweepsOneSideUntilItIsMastered() {
		start(Upgrade.SWORD);
		Enemy near = dummy(50, 0);
		Enemy beside = dummy(40, 45);
		Enemy behind = dummy(-60, 0);
		assertHurt(1, new boolean[] { true, true, false }, near, beside, behind);
		Weapon sword = new Sword();
		levelUp(sword, Weapon.MAX_LEVEL);
		run(0.5);
		sword.attack(world);
		assertTrue(behind.isFlashing());
	}

	@Test
	public void theSwordWaitsForSomethingWithinReach() {
		start(Upgrade.SWORD);
		dummy(200, 0);
		run(1);
		assertTrue(world.getEffects().isEmpty());
	}

	@Test
	public void bladesCutWhatTheyPassAndLeaveTheRest() {
		start(Upgrade.BLADES);
		assertHurt(2.5, new boolean[] { true, true, false }, dummy(Blades.ORBIT_RADIUS, 0),
				dummy(0, -Blades.ORBIT_RADIUS), dummy(150, 0));
		assertEquals(2, world.getBlades().size());
		for (Blade blade : world.getBlades())
			assertEquals(Blades.ORBIT_RADIUS, blade.distanceTo(world.getHero()), 1e-6);
	}

	@Test
	public void theAuraHurtsEverythingNear() {
		start(Upgrade.AURA);
		assertHurt(1, new boolean[] { true, true, false }, dummy(50, 0), dummy(-40, 40), dummy(120, 0));
	}

	@Test
	public void lightningJumpsFromEnemyToEnemy() {
		start(Upgrade.LIGHTNING);
		assertHurt(0.1, new boolean[] { true, true, true }, dummy(150, 0), dummy(230, 0), dummy(150, 90));
	}

	@Test
	public void aBoomerangCutsOnTheWayOutAndBack() {
		start(Upgrade.AURA);
		Enemy enemy = dummy(120, 0);
		world.launch(new Boomerang(world.getHero(), 0, 1000));
		run(0.6);
		assertEquals(0.99, enemy.getHealthShare(), 1e-9);
		run(1.2);
		assertEquals(0.98, enemy.getHealthShare(), 1e-9);
		assertTrue("caught again", world.getProjectiles().isEmpty());
	}

	@Test
	public void aMineWaitsForAnEnemyThenHurtsThoseAround() {
		start(Upgrade.MINES);
		run(STEP);
		assertEquals(1, world.getMines().size());
		assertHurt(0.1, new boolean[] { true, true, false }, dummy(15, 0), dummy(60, 0), dummy(150, 0));
	}

	@Test
	public void minesDoNotPileUpForever() {
		start(Upgrade.MINES);
		for (int i = 0; i < 30 / STEP; i++) {
			world.getHero().heal();
			world.update(STEP, 1, 0);
			while (world.isChoosing())
				world.choose(world.getChoices().get(0));
		}
		assertTrue(world.getMines().size() <= 2 * Mine.LIFE_SECONDS / 0.5);
	}

	@Test
	public void frostSlowsWhatIsNear() {
		start(Upgrade.FROST);
		Enemy near = new Enemy(EnemyKind.GRUNT, 110, 0, 50, 100_000);
		world.add(near);
		run(STEP);
		double x = near.getX();
		run(1);
		assertTrue(near.isCold());
		assertTrue(x - near.getX() < 38 && x - near.getX() > 25);
	}

	@Test
	public void bossesCannotBeFrozenAndAreHardlySlowed() {
		start(Upgrade.AURA);
		Boss boss = new Boss(1, 100, 1000, caller -> { });
		boss.placeAt(1000, 0);
		boss.freeze(5);
		boss.slow(0.1, 5);
		boss.update(world.getHero(), 1);
		assertEquals(920, boss.getX(), 1e-6);
	}

	@Test
	public void aStrongerSlowingIsNotReplacedByAWeakerOne() {
		start(Upgrade.AURA);
		Enemy enemy = new Enemy(EnemyKind.GRUNT, 1000, 0, 100, 1000);
		enemy.slow(0.4, 5);
		enemy.slow(0.9, 5);
		enemy.update(world.getHero(), 1);
		assertEquals(960, enemy.getX(), 1e-6);
		enemy.freeze(2);
		enemy.update(world.getHero(), 1);
		assertEquals(960, enemy.getX(), 0);
	}

	@Test
	public void legendaryWeaponsDoSomethingNew() {
		start(Upgrade.BOLTS);
		world.take(Upgrade.BOLTS, Rarity.LEGENDARY);
		assertHurt(0.5, new boolean[] { true, true }, dummy(150, 0), dummy(-170, 0));

		start(Upgrade.SPEAR);
		world.take(Upgrade.SPEAR, Rarity.LEGENDARY);
		Enemy frozen = dummy(150, 0);
		run(0.4);
		assertTrue(frozen.isCold());

		start(Upgrade.BLADES);
		world.take(Upgrade.BLADES, Rarity.LEGENDARY);
		run(STEP);
		assertEquals(6, world.getBlades().size());
		assertEquals(Blades.OUTER_ORBIT_RADIUS, world.getBlades().get(3).distanceTo(world.getHero()), 1e-6);
	}

	@Test
	public void strengthAndQuickHandsHelpEveryWeapon() {
		start(Upgrade.AURA);
		world.add(new Enemy(EnemyKind.GRUNT, 50, 0, 0, 14)); // 6 at a time, so 3 hits: at once, 0.5 s and 1 s
		run(0.7);
		assertEquals(0, world.getKills());

		start(Upgrade.AURA);
		for (int i = 0; i < 2; i++) {
			Upgrade.DAMAGE.apply(world.getHero(), Rarity.COMMON);
			Upgrade.ATTACK_SPEED.apply(world.getHero(), Rarity.COMMON);
		}
		world.add(new Enemy(EnemyKind.GRUNT, 50, 0, 0, 14)); // now 7.8 at a time, so 2 hits
		run(0.45);
		assertEquals(1, world.getKills());
	}

	@Test
	public void aNewWeaponIsAlwaysOfferedUntilThereAreTwo() {
		for (int seed = 0; seed < 50; seed++) {
			World fresh = new World(new Random(seed), event -> {
			});
			fresh.add(new Gem(0, 0, fresh.getExperienceNeeded()));
			fresh.update(STEP, 0, 0);
			assertTrue(fresh.getChoices().stream().map(Choice::getUpgrade)
					.anyMatch(upgrade -> upgrade.isWeapon() && upgrade != Upgrade.BOLTS));
		}
	}

	@Test
	public void everyWeaponImprovesUpToItsLastLevel() {
		for (Upgrade upgrade : Upgrade.values()) {
			if (!upgrade.isWeapon())
				continue;
			assertFalse(upgrade.getDescription(0, Rarity.COMMON)
					.equals(upgrade.getDescription(1, Rarity.COMMON)));
			start(upgrade);
			world.fillTo(60);
			for (int level = 1; level < Weapon.MAX_LEVEL; level++) {
				while (offerOf(upgrade) == null) {
					if (world.isChoosing())
						world.choose(world.getChoices().get(0));
					world.getHero().heal();
					world.add(new Gem(world.getHero().getX(), world.getHero().getY(), world.getExperienceNeeded()));
					world.update(STEP, 0, 0);
				}
				world.choose(offerOf(upgrade));
			}
			assertEquals(Weapon.MAX_LEVEL, world.getPicks(upgrade));
		}
	}
}
