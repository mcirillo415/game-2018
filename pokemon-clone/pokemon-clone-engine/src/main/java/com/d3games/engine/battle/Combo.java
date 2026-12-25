package com.d3games.engine.battle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Three moves merged into a single action. What comes out depends on how many of them strike, affect
 * a status or guard, so every move fits into some combo without rules of its own. The order they were
 * picked in only matters for settling a tie over the combo's type. All the balancing numbers are here.
 */
public final class Combo {
	public static final int SIZE = 3;

	/** Every way of mixing three kinds of move. */
	public enum Type {
		HEAVY("Triple"),
		FLURRY("Flurry"),
		INFUSED("Infused Strike"),
		HEX("Hex Strike"),
		FOCUS("Full Focus"),
		GUARDED("Guarded Strike"),
		COUNTER("Counter"),
		IRON_GUARD("Iron Guard"),
		STANCE("Ready Stance"),
		ALL_ROUND("All-Rounder");

		private final String displayName;

		Type(String displayName) {
			this.displayName = displayName;
		}
	}

	/** Something a combo does besides damage: a status move, already scaled, and its chance to work. */
	public static final class Effect {
		private final Move move;
		private final double chance;

		private Effect(Move move, double chance) {
			this.move = move;
			this.chance = chance;
		}

		public Move getMove() {
			return move;
		}

		public double getChance() {
			return chance;
		}
	}

	/** Power as a multiple of the strikes' own average. */
	private static final double HEAVY_POWER = 1.4;
	private static final double FLURRY_POWER_PER_HIT = 0.4;
	private static final double TWO_STRIKE_POWER = 0.9;
	private static final double ONE_STRIKE_POWER = 0.45;
	private static final double COUNTER_POWER = 1.3;
	/** How much three of the same strike raise its chance of a burn, poison or paralysis. */
	private static final double HEAVY_STATUS_BOOST = 1.8;
	private static final double BEST_CHANCE = 0.95;
	/** The share of the next hit blocked by one, two or three guards. */
	private static final double[] BLOCK = { 0, 0.3, 0.6, 0.8 };
	private static final double IRON_GUARD_HEAL = 0.05;

	private final List<Move> moves;
	private final double strength;
	private final double healingStrength;
	private final Type type;
	private final ElementType elementType;
	private final List<Move> hits = new ArrayList<Move>();
	private final List<Effect> effects = new ArrayList<Effect>();
	private final int guards;

	public Combo(List<Move> moves) {
		this(moves, 1, 1);
	}

	/**
	 * @param strength below 1 for a combo that is wearing off from being repeated
	 * @param healingStrength below 1 once healing has been used in this battle
	 */
	public Combo(List<Move> moves, double strength, double healingStrength) {
		if (moves.size() != SIZE)
			throw new IllegalArgumentException("A combo takes " + SIZE + " moves");
		this.moves = Collections.unmodifiableList(new ArrayList<Move>(moves));
		this.strength = strength;
		this.healingStrength = healingStrength;
		List<Move> strikes = new ArrayList<Move>();
		Map<Move, Integer> statuses = new LinkedHashMap<Move, Integer>();
		int guardCount = 0;
		for (Move move : moves) {
			if (move.getKind() == MoveKind.STRIKE)
				strikes.add(move);
			else if (move.getKind() == MoveKind.STATUS)
				statuses.merge(move, 1, Integer::sum);
			else
				guardCount++;
		}
		guards = guardCount;
		type = typeOf(strikes, guards);
		elementType = mainElement(strikes.isEmpty() ? moves : strikes);
		addHits(strikes);
		for (Map.Entry<Move, Integer> status : statuses.entrySet())
			effects.add(effectOf(status.getKey(), status.getValue()));
		if (type == Type.IRON_GUARD)
			effects.add(new Effect(Move.healing("Iron Guard", ElementType.NORMAL, IRON_GUARD_HEAL * strength * healingStrength, false), 1));
	}

	private static Type typeOf(List<Move> strikes, int guards) {
		switch (strikes.size()) {
		case 3:
			boolean allSame = strikes.get(0) == strikes.get(1) && strikes.get(1) == strikes.get(2);
			return allSame ? Type.HEAVY : Type.FLURRY;
		case 2:
			return guards == 1 ? Type.GUARDED : Type.INFUSED;
		case 1:
			return guards == 0 ? Type.HEX : guards == 1 ? Type.ALL_ROUND : Type.COUNTER;
		default:
			return guards == 0 ? Type.FOCUS : guards == 3 ? Type.IRON_GUARD : Type.STANCE;
		}
	}

	/** The element most of the combo's moves share; the strike picked first decides a tie. */
	private ElementType mainElement(List<Move> candidates) {
		Map<ElementType, Integer> counts = new EnumMap<ElementType, Integer>(ElementType.class);
		for (Move move : moves)
			if (move.getKind() != MoveKind.GUARD)
				counts.merge(move.getElementType(), 1, Integer::sum);
		ElementType best = candidates.get(0).getElementType();
		for (Map.Entry<ElementType, Integer> count : counts.entrySet())
			if (count.getValue() > counts.getOrDefault(best, 0))
				best = count.getKey();
		return best;
	}

	private void addHits(List<Move> strikes) {
		if (strikes.isEmpty())
			return;
		if (type == Type.FLURRY) {
			for (Move strike : strikes)
				hits.add(hit(Collections.singletonList(strike), strike.getElementType(), FLURRY_POWER_PER_HIT, 0.5));
			return;
		}
		double power = type == Type.HEAVY ? HEAVY_POWER : type == Type.COUNTER ? COUNTER_POWER
				: strikes.size() == 2 ? TWO_STRIKE_POWER : ONE_STRIKE_POWER;
		hits.add(hit(strikes, elementType, power, type == Type.HEAVY ? HEAVY_STATUS_BOOST : 1));
	}

	/** Several strikes landing as one: average power and recoil, with the likeliest side effect. */
	private Move hit(List<Move> strikes, ElementType element, double power, double statusScale) {
		double damage = 0;
		double recoil = 0;
		double lifesteal = 0;
		double evade = 0;
		Move statusSource = strikes.get(0);
		for (Move strike : strikes) {
			damage += strike.getDamageMultiplier() / strikes.size();
			recoil += strike.getRecoilFraction() / strikes.size();
			lifesteal += strike.getLifestealFraction() / strikes.size();
			evade += strike.getEvadeChance() / SIZE;
			if (strike.getStatusChance() > statusSource.getStatusChance())
				statusSource = strike;
		}
		return new Move(getName(), element, damage * power * strength, recoil, lifesteal, evade * strength,
				statusSource.getInflictedStatus(),
				Math.min(BEST_CHANCE, statusSource.getStatusChance() * statusScale) * strength);
	}

	/** One pick of a status move is a gamble, two work as the move normally does, three go beyond it. */
	private Effect effectOf(Move move, int count) {
		if (move.getInflictedStatus() != StatusEffect.NONE) {
			double chance = count == 1 ? move.getStatusChance() * 0.7 : count == 2 ? BEST_CHANCE : 1;
			return new Effect(Move.inflicting(move.getName(), move.getElementType(), move.getInflictedStatus(), 1),
					chance * strength);
		}
		if (move.getHealFraction() > 0) {
			double scale = count == 1 ? 0.5 : count == 2 ? 1 : 1.6;
			return new Effect(Move.healing(move.getName(), move.getElementType(),
					move.getHealFraction() * scale * strength * healingStrength, move.curesStatus()), 1);
		}
		int stages = move.getStatStages() * (count == 3 ? 2 : 1);
		return new Effect(Move.changingStat(move.getName(), move.getElementType(), move.getChangedStat(), stages),
				(count == 1 ? 0.5 : 1) * strength);
	}

	public String getName() {
		return type == Type.HEAVY ? type.displayName + " " + moves.get(0).getName() : type.displayName;
	}

	public List<Move> getMoves() {
		return moves;
	}

	public Type getType() {
		return type;
	}

	public ElementType getElementType() {
		return elementType;
	}

	/** The blows it lands, as moves with their power already worked out. */
	public List<Move> getHits() {
		return Collections.unmodifiableList(hits);
	}

	public List<Effect> getEffects() {
		return Collections.unmodifiableList(effects);
	}

	/** The share of the enemy's next hit it blocks. */
	public double getBlock() {
		return BLOCK[guards] * strength;
	}

	/** Many small hits find the gaps in any armor. */
	public boolean ignoresDefense() {
		return type == Type.FLURRY;
	}

	/** The chance to dodge the enemy's answer. A counter waits to be hit, so it never dodges. */
	public double getEvadeChance() {
		double total = 0;
		if (type != Type.COUNTER)
			for (Move hit : hits)
				total += hit.getEvadeChance();
		return total;
	}

	public boolean isTired() {
		return strength < 1;
	}

	/** What it will do, in short lines, for showing before it is used. */
	public List<String> describe() {
		List<String> lines = new ArrayList<String>();
		if (!hits.isEmpty())
			lines.add(describeHits());
		StringBuilder extras = new StringBuilder();
		if (!hits.isEmpty()) {
			if (hits.get(0).getRecoilFraction() > 0)
				append(extras, percent(hits.get(0).getRecoilFraction()) + " recoil");
			if (hits.get(0).getLifestealFraction() > 0)
				append(extras, "heals " + percent(hits.get(0).getLifestealFraction()) + " of damage");
			if (getEvadeChance() > 0)
				append(extras, percent(getEvadeChance()) + " dodge");
		}
		if (extras.length() > 0)
			lines.add(capitalize(extras.toString()));
		StringBuilder support = new StringBuilder();
		for (Effect effect : effects)
			append(support, (effects.size() == 1 && !hits.isEmpty() ? effect.getMove().getName() + ": " : "")
					+ describe(effect));
		if (support.length() > 0)
			lines.add(capitalize(support.toString()));
		if (guards > 0)
			lines.add("Blocks " + percent(getBlock()) + " of the next hit");
		return lines;
	}

	private String describeHits() {
		double total = 0;
		for (Move hit : hits)
			total += hit.getDamageMultiplier();
		if (type == Type.FLURRY)
			return hits.size() + " hits, " + percent(total) + ", ignores DEF";
		String text = type == Type.COUNTER ? "Hits back for " + percent(total) : percent(total) + " power hit";
		Move hit = hits.get(0);
		return hit.getInflictedStatus() == StatusEffect.NONE ? text
				: text + ", " + percent(hit.getStatusChance()) + " " + hit.getInflictedStatus().name().toLowerCase();
	}

	private static String describe(Effect effect) {
		Move move = effect.getMove();
		String chance = effect.getChance() < 1 ? percent(effect.getChance()) + " " : "";
		if (move.getInflictedStatus() != StatusEffect.NONE)
			return (chance.isEmpty() ? "sure " : chance) + move.getInflictedStatus().name().toLowerCase();
		if (move.getHealFraction() > 0)
			return "heals " + percent(move.getHealFraction()) + (move.curesStatus() ? " and cures" : "");
		return chance + (move.getStatStages() > 0 ? "own " : "enemy ")
				+ (move.getChangedStat() == Stat.ATTACK ? "ATK " : "DEF ")
				+ (move.getStatStages() > 0 ? "+" : "") + move.getStatStages();
	}

	private static void append(StringBuilder text, String part) {
		text.append(text.length() == 0 ? "" : ", ").append(part);
	}

	private static String capitalize(String text) {
		return Character.toUpperCase(text.charAt(0)) + text.substring(1);
	}

	private static String percent(double fraction) {
		return Math.round(fraction * 100) + "%";
	}
}
