package com.d3games.survivors.world;

import static org.junit.Assert.assertEquals;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

import org.junit.Test;

public class PermanentUpgradeTest {

	private static World worldWith(Map<PermanentUpgrade, Integer> bought) {
		return new World(new Random(1), event -> { }, bought);
	}

	@Test
	public void everyLevelCountsForTheHero() {
		Map<PermanentUpgrade, Integer> bought = new EnumMap<>(PermanentUpgrade.class);
		for (PermanentUpgrade upgrade : PermanentUpgrade.values())
			bought.put(upgrade, 2);
		Hero hero = worldWith(bought).getHero();
		assertEquals(1.1, hero.getAttackPower(), 1e-9);
		assertEquals(1.08, hero.getAttackSpeed(), 1e-9);
		assertEquals(120, hero.getMaxHealth());
		assertEquals(120, hero.getHealth());
		assertEquals(Hero.PICKUP_RANGE * 1.4, hero.getPickupRange(), 1e-9);
		assertEquals(1.2, hero.getCoinShare(), 1e-9);
		hero.walk(1, 0, 1);
		assertEquals(Hero.SPEED * 1.06, hero.getX(), 1e-9);
	}

	@Test
	public void coinsComeFromBossesAndWinning() {
		World world = worldWith(Collections.emptyMap());
		assertEquals(0, world.getCoins());
		world.bringBoss(1);
		world.strike(world.getBoss(), Double.MAX_VALUE);
		assertEquals(World.COINS_PER_BOSS, world.getCoins());
		World won = worldWith(Collections.singletonMap(PermanentUpgrade.GREED, 5));
		WorldTestAccess.win(won);
		assertEquals((World.COINS_PER_BOSS + World.COINS_FOR_WINNING) * 3 / 2, won.getCoins());
	}

	@Test
	public void coinsComeFromTime() {
		World world = worldWith(Collections.emptyMap());
		for (int i = 0; i < 60 * World.SECONDS_PER_COIN + 5; i++) {
			world.getHero().heal();
			world.update(1 / 60.0, 0, 0);
		}
		assertEquals(1, world.getCoins());
	}
}
