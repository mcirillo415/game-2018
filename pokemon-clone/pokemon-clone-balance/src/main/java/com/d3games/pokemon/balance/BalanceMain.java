package com.d3games.pokemon.balance;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.d3games.balance.Analysis;
import com.d3games.balance.BalanceLab;
import com.d3games.balance.BalanceReport;
import com.d3games.engine.battle.Combatant;
import com.d3games.gameui.EnemyType;
import com.d3games.gameui.TrainerType;
import com.d3games.gameui.WildArea;
import com.d3games.toolkit.sound.SoundPlayer;

/** Runs the balance lab on this game: every wild creature against the trainer nearest to where it lives. */
public final class BalanceMain {
	private static final String HELP = "Finds the strongest combos and warns about balance problems.\n\n"
			+ "  (no options)        every wild creature against the trainer nearest its home\n"
			+ "  --monster <name>    only this creature, evolved ones too, such as \"Shell Crab\"\n"
			+ "  --trainer <name>    against this trainer, such as Fang\n"
			+ "  --level <number>    the creature's level; normally the highest found near the trainer\n"
			+ "  --effort <number>   battles per first try of a strategy, normally " + BalanceLab.DEFAULT_EFFORT
			+ "; more is slower but surer\n";

	private BalanceMain() {
	}

	public static void main(String[] args) {
		PrintStream out = System.out;
		try {
			run(args, out);
		} catch (IllegalArgumentException e) {
			out.println(e.getMessage() + "\n\n" + HELP);
			System.exit(1);
		}
	}

	static void run(String[] args, PrintStream out) {
		EnemyType monster = null;
		TrainerType trainer = null;
		int level = 0;
		int effort = BalanceLab.DEFAULT_EFFORT;
		for (int i = 0; i < args.length; i += 2) {
			if ("--help".equals(args[i])) {
				out.print(HELP);
				return;
			}
			String value = i + 1 < args.length ? args[i + 1] : null;
			if (value == null)
				throw new IllegalArgumentException(args[i] + " needs a value");
			if ("--monster".equals(args[i]))
				monster = findMonster(value);
			else if ("--trainer".equals(args[i]))
				trainer = findTrainer(value);
			else if ("--level".equals(args[i]))
				level = positive(value);
			else if ("--effort".equals(args[i]))
				effort = positive(value);
			else
				throw new IllegalArgumentException("Unknown option " + args[i]);
		}

		List<EnemyType> monsters = new ArrayList<EnemyType>();
		if (monster != null)
			monsters.add(monster);
		else
			for (EnemyType type : EnemyType.values())
				if (homeOf(type) != null)
					monsters.add(type);

		// The battle code describes every blow on the console.
		PrintStream console = System.out;
		System.setOut(new SilentPrintStream());
		SoundPlayer.setMuted(true);
		try {
			BalanceLab lab = new BalanceLab(effort, new Random());
			BalanceReport<ComboChoice> report = new BalanceReport<ComboChoice>();
			for (EnemyType type : monsters) {
				Analysis<ComboChoice> analysis = lab.analyze(matchup(type, trainer, level));
				report.add(analysis);
				out.println(report.describe(analysis));
			}
			if (monsters.size() > 1)
				out.print(report.summarize());
		} finally {
			SoundPlayer.setMuted(false);
			System.setOut(console);
		}
	}

	/** @param trainer null for the one nearest the creature's home; level 0 for the usual one there */
	static ComboBattleGame matchup(EnemyType type, TrainerType trainer, int level) {
		WildArea home = homeOf(type);
		TrainerType opponent = trainer != null ? trainer : home != null ? trainerNear(home) : TrainerType.CHAMPION;
		int fightLevel = level > 0 ? level : usualLevel(opponent);
		Combatant player = type.newCombatant(fightLevel);
		return new ComboBattleGame(player.getName() + " Lv" + fightLevel + " vs " + opponent.newCombatant().getName()
				+ " Lv" + opponent.newCombatant().getLevel(), player, opponent::newCombatant);
	}

	/** The first area on the way where it is found, or null for an evolved form. */
	private static WildArea homeOf(EnemyType type) {
		for (WildArea area : WildArea.values())
			if (area.isHomeOf(type))
				return area;
		return null;
	}

	private static TrainerType trainerNear(WildArea area) {
		for (TrainerType trainer : TrainerType.values())
			if (areaOf(trainer) == area)
				return trainer;
		return TrainerType.PEBBLE; // the Crossroads has no trainer, and this is the first one after it
	}

	private static int usualLevel(TrainerType trainer) {
		int coastPosition = trainer.ordinal() - TrainerType.CHAMPION.ordinal();
		if (coastPosition > 0)
			return WildArea.GLACIER_CAVE.getMaximumLevel() + 1 + coastPosition; // about a level gained per trainer
		WildArea area = areaOf(trainer);
		return area != null ? area.getMaximumLevel() : WildArea.GLACIER_CAVE.getMaximumLevel() + 1;
	}

	/** The area a trainer stands in, or null for the Champion, whose hall has no wild creatures. */
	private static WildArea areaOf(TrainerType trainer) {
		switch (trainer) {
		case PEBBLE:
			return WildArea.PEBBLE_PATH;
		case EMBER:
			return WildArea.EMBER_RIDGE;
		case FROST:
			return WildArea.FROSTBITE_PASS;
		case TORRENT:
			return WildArea.TORRENT_FALLS;
		case FANG:
			return WildArea.FANG_FOREST;
		case BLAZE:
			return WildArea.BLAZE_CANYON;
		case GLACIER:
			return WildArea.GLACIER_CAVE;
		default:
			return null;
		}
	}

	private static EnemyType findMonster(String name) {
		for (EnemyType type : EnemyType.values())
			if (type.name().replace('_', ' ').equalsIgnoreCase(name.trim()))
				return type;
		throw new IllegalArgumentException("There is no creature called " + name);
	}

	private static TrainerType findTrainer(String name) {
		for (TrainerType trainer : TrainerType.values())
			if (trainer.name().equalsIgnoreCase(name.trim()))
				return trainer;
		throw new IllegalArgumentException("There is no trainer called " + name);
	}

	private static int positive(String value) {
		if (!value.matches("[1-9][0-9]{0,4}"))
			throw new IllegalArgumentException("Expected a number of 1 or more, not " + value);
		return Integer.parseInt(value);
	}
}
