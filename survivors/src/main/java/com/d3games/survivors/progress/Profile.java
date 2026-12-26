package com.d3games.survivors.progress;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import com.d3games.survivors.world.PermanentUpgrade;
import com.d3games.toolkit.save.SaveFile;

/** What the player keeps from run to run: records, coins and the upgrades bought with them. */
public class Profile {
	private static final String COINS = "coins";
	private static final String LONGEST_RUN = "longestRunSeconds";
	private static final String FASTEST_WIN = "fastestWinSeconds";
	private static final String WINS = "wins";

	private final SaveFile file;

	public Profile(SaveFile file) {
		this.file = file;
	}

	/** Adds a finished run and saves. True if it is the fastest win or, for a lost run, the longest so far. */
	public boolean recordRun(double seconds, boolean won, int coins) {
		int time = (int) seconds;
		boolean longest = time > getLongestRun();
		boolean fastest = won && (getWins() == 0 || time < getFastestWin());
		file.set(COINS, getCoins() + coins);
		if (longest)
			file.set(LONGEST_RUN, time);
		if (fastest)
			file.set(FASTEST_WIN, time);
		if (won)
			file.set(WINS, getWins() + 1);
		file.save();
		return won ? fastest : longest;
	}

	public int getCoins() {
		return Math.max(0, file.getInt(COINS, 0));
	}

	/** In seconds; 0 before the first run. */
	public int getLongestRun() {
		return Math.max(0, file.getInt(LONGEST_RUN, 0));
	}

	/** In seconds; means nothing before the first win. */
	public int getFastestWin() {
		return Math.max(0, file.getInt(FASTEST_WIN, 0));
	}

	public int getWins() {
		return Math.max(0, file.getInt(WINS, 0));
	}

	/** How often an upgrade has been bought. */
	public int getLevel(PermanentUpgrade upgrade) {
		return Math.max(0, Math.min(PermanentUpgrade.MAX_LEVEL, file.getInt(keyOf(upgrade), 0)));
	}

	public Map<PermanentUpgrade, Integer> getUpgrades() {
		Map<PermanentUpgrade, Integer> levels = new EnumMap<>(PermanentUpgrade.class);
		for (PermanentUpgrade upgrade : PermanentUpgrade.values())
			levels.put(upgrade, getLevel(upgrade));
		return levels;
	}

	/** Buys the next level and saves; false if there is none or it costs too much. */
	public boolean buy(PermanentUpgrade upgrade) {
		int level = getLevel(upgrade);
		int price = upgrade.getPrice(level);
		if (level == PermanentUpgrade.MAX_LEVEL || price > getCoins())
			return false;
		file.set(COINS, getCoins() - price);
		file.set(keyOf(upgrade), level + 1);
		file.save();
		return true;
	}

	private static String keyOf(PermanentUpgrade upgrade) {
		return "upgrade." + upgrade.name().toLowerCase(Locale.ROOT);
	}
}
