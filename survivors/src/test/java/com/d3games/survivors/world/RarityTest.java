package com.d3games.survivors.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.Test;

public class RarityTest {
	private static final double STEP = 1 / 60.0;

	private final List<WorldEvent> events = new ArrayList<>();
	private final World world = new World(new Random(1), events::add, Upgrade.MINES);
	private final Hero hero = world.getHero();

	private static void offer(World world) {
		world.add(new Gem(world.getHero().getX(), world.getHero().getY(), world.getExperienceNeeded()));
		world.update(STEP, 0, 0);
	}

	/** How often each rarity is offered on the first new level, over many runs. */
	private static Map<Rarity, Integer> count(double luck) {
		Map<Rarity, Integer> counts = new EnumMap<>(Rarity.class);
		Random random = new Random(1); // shared, as neighbouring seeds start out alike
		for (int i = 0; i < 3000; i++) {
			World world = new World(random, event -> { });
			world.getHero().addLuck(luck - 1);
			offer(world);
			for (Choice choice : world.getChoices())
				counts.merge(choice.getRarity(), 1, Integer::sum);
		}
		return counts;
	}

	@Test
	public void rarerUpgradesTurnUpLessUnlessTheHeroIsLucky() {
		Map<Rarity, Integer> usual = count(1);
		for (int i = 1; i < Rarity.values().length; i++)
			assertTrue(usual.get(Rarity.values()[i]) < usual.get(Rarity.values()[i - 1]));
		Map<Rarity, Integer> lucky = count(3);
		assertTrue(lucky.get(Rarity.LEGENDARY) > 1.5 * usual.get(Rarity.LEGENDARY));
		assertTrue(lucky.get(Rarity.COMMON) < usual.get(Rarity.COMMON));
	}

	@Test
	public void chestsHoldNothingCommon() {
		for (int seed = 0; seed < 200; seed++) {
			World other = new World(new Random(seed), event -> { });
			other.add(new Pickup(Pickup.Kind.CHEST, 0, 0));
			other.update(STEP, 0, 0);
			assertTrue(other.isOpeningTreasure());
			for (Choice choice : other.getChoices())
				assertNotEquals(Rarity.COMMON, choice.getRarity());
		}
	}

	@Test
	public void aWeaponIsOfferedAsLegendaryOnlyOnce() {
		for (int seed = 0; seed < 300; seed++) {
			World other = new World(new Random(seed), event -> { });
			other.take(Upgrade.BOLTS, Rarity.LEGENDARY);
			other.getHero().addLuck(1000);
			offer(other);
			for (Choice choice : other.getChoices())
				assertFalse(choice.getUpgrade() == Upgrade.BOLTS && choice.getRarity() == Rarity.LEGENDARY);
		}
	}

	@Test
	public void rarerVersionsAreStrongerAndSayWhatTheyDo() {
		for (Upgrade upgrade : Upgrade.values()) {
			assertNull(upgrade.getBonus(Rarity.COMMON));
			assertNotNull(upgrade.getBonus(Rarity.LEGENDARY));
			if (!upgrade.isWeapon())
				assertNotEquals(upgrade.getDescription(0, Rarity.COMMON), upgrade.getDescription(0, Rarity.RARE));
		}
		assertEquals("+32% damage with every weapon", Upgrade.DAMAGE.getDescription(0, Rarity.LEGENDARY));
		Upgrade.DAMAGE.apply(hero, Rarity.EPIC);
		assertEquals(1.32, hero.getAttackPower(), 1e-9);
		assertEquals(0, hero.getCriticalChance(), 0);
		Weapon weapon = new Bolts();
		weapon.strengthen(Rarity.EPIC);
		assertEquals(1.32 * 1.25, weapon.getPower(hero), 1e-9);
		assertFalse(weapon.isLegendary());
	}

	@Test
	public void criticalHitsHurtMore() {
		hero.addCriticalChance(1);
		Enemy enemy = new Enemy(EnemyKind.GRUNT, 900, 0, 0, 100);
		world.strike(enemy, 10);
		assertEquals(1 - 0.1 * World.CRITICAL_FACTOR, enemy.getHealthShare(), 1e-9);
	}

	/** Has a grunt touch the hero for one step. */
	private Enemy touch() {
		Enemy enemy = new Enemy(EnemyKind.GRUNT, hero.getX() + 15, hero.getY(), 0, 10_000);
		world.add(enemy);
		world.update(STEP, 0, 0);
		return enemy;
	}

	@Test
	public void armorTakesTheEdgeOffAHit() {
		hero.addArmor(0.5);
		hero.addArmor(0.5);
		touch();
		assertEquals(Hero.MAX_HEALTH - EnemyKind.GRUNT.getTouchDamage() / 4, hero.getHealth());
	}

	@Test
	public void aDodgedHitDoesNothing() {
		hero.addDodgeChance(1);
		touch();
		assertEquals(Hero.MAX_HEALTH, hero.getHealth());
		assertFalse(hero.isHurting());
		assertTrue(events.contains(WorldEvent.HIT_AVOIDED));
	}

	@Test
	public void theShieldStopsOneHitAndComesBack() {
		hero.addShield();
		assertTrue(hero.hasShield());
		touch();
		assertEquals(Hero.MAX_HEALTH, hero.getHealth());
		assertFalse(hero.hasShield());
		hero.recoverOverTime(Hero.SHIELD_SECONDS - 1);
		assertFalse(hero.hasShield());
		hero.recoverOverTime(1);
		assertTrue(hero.hasShield());
	}

	@Test
	public void thornsHitBackAtEverythingAround() {
		hero.addThorns();
		assertTrue(touch().isFlashing());
		assertTrue(events.contains(WorldEvent.EXPLOSION));
	}

	@Test
	public void smallPartsOfHealingAddUp() {
		hero.hurt(50);
		hero.addRegeneration(15 / 60.0);
		for (int i = 0; i < 60 * 60 + 5; i++)
			hero.recoverOverTime(STEP);
		assertEquals(Hero.MAX_HEALTH - 50 + 15, hero.getHealth());
	}

	@Test
	public void gemsCanCountDouble() {
		hero.addDoubleGemChance(1);
		world.add(new Gem(0, 0, 2));
		world.update(STEP, 0, 0);
		assertEquals(4, world.getExperience());
	}

	@Test
	public void aLegendaryLuckOffersOneMore() {
		Upgrade.LUCK.apply(hero, Rarity.LEGENDARY);
		offer(world);
		assertEquals(4, world.getChoices().size());
	}
}
