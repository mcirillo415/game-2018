package com.d3games.survivors.progress;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.d3games.survivors.world.PermanentUpgrade;
import com.d3games.toolkit.save.SaveFile;

public class ProfileTest {
	private final SaveFile file = SaveFile.inMemory();
	private final Profile profile = new Profile(file);

	@Test
	public void onlyALongerRunIsANewRecord() {
		assertTrue(profile.recordRun(100.9, false, 5));
		assertFalse(profile.recordRun(90, false, 5));
		assertTrue(profile.recordRun(101, false, 5));
		assertEquals(101, profile.getLongestRun());
		assertEquals(15, profile.getCoins());
		assertEquals(0, profile.getWins());
	}

	@Test
	public void winsAreJudgedByHowFastTheyAre() {
		assertTrue(profile.recordRun(700, true, 0));
		assertFalse(profile.recordRun(720, true, 0));
		assertTrue(profile.recordRun(650, true, 0));
		assertEquals(650, profile.getFastestWin());
		assertEquals(720, profile.getLongestRun());
		assertEquals(3, profile.getWins());
	}

	@Test
	public void eachLevelCostsMoreUntilThereAreNoMore() {
		PermanentUpgrade upgrade = PermanentUpgrade.STRENGTH;
		assertFalse(profile.buy(upgrade));
		int total = 0;
		for (int level = 0; level < PermanentUpgrade.MAX_LEVEL; level++) {
			assertTrue(level == 0 || upgrade.getPrice(level) > upgrade.getPrice(level - 1));
			total += upgrade.getPrice(level);
		}
		profile.recordRun(1, false, total + 1000);
		for (int level = 0; level < PermanentUpgrade.MAX_LEVEL; level++)
			assertTrue(profile.buy(upgrade));
		assertFalse(profile.buy(upgrade));
		assertEquals(1000, profile.getCoins());
	}

	@Test
	public void everythingIsKeptInTheFile() {
		profile.recordRun(60, false, 50);
		profile.buy(PermanentUpgrade.REACH);
		Profile next = new Profile(file);
		assertEquals(60, next.getLongestRun());
		assertEquals(10, next.getCoins());
		assertEquals(1, (int) next.getUpgrades().get(PermanentUpgrade.REACH));
	}
}
