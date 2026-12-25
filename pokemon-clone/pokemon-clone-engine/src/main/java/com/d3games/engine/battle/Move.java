package com.d3games.engine.battle;

public class Move {
	private final String name;
	private final ElementType elementType;
	private final double damageMultiplier;
	private final double recoilFraction;
	private final double lifestealFraction;
	private final double evadeChance;
	private final StatusEffect inflictedStatus;
	private final double statusChance;
	private final double healFraction;
	private final boolean curesStatus;
	private final Stat changedStat;
	private final int statStages;

	public Move(String name, ElementType elementType, double damageMultiplier,
			double recoilFraction, double lifestealFraction, double evadeChance) {
		this(name, elementType, damageMultiplier, recoilFraction, lifestealFraction, evadeChance,
				StatusEffect.NONE, 0);
	}

	public Move(String name, ElementType elementType, double damageMultiplier,
			double recoilFraction, double lifestealFraction, double evadeChance,
			StatusEffect inflictedStatus, double statusChance) {
		this(name, elementType, damageMultiplier, recoilFraction, lifestealFraction, evadeChance,
				inflictedStatus, statusChance, 0, false, Stat.ATTACK, 0);
	}

	/**
	 * @param damageMultiplier 0 for a status move, which deals no damage
	 * @param healFraction the share of the user's maximum HP a status move restores
	 * @param curesStatus whether a status move also clears the user's own status condition
	 * @param statStages how far a status move shifts changedStat: positive raises the user's,
	 *                   negative lowers the opponent's, 0 leaves stats alone
	 */
	public Move(String name, ElementType elementType, double damageMultiplier,
			double recoilFraction, double lifestealFraction, double evadeChance,
			StatusEffect inflictedStatus, double statusChance,
			double healFraction, boolean curesStatus, Stat changedStat, int statStages) {
		this.name = name;
		this.elementType = elementType;
		this.damageMultiplier = damageMultiplier;
		this.recoilFraction = recoilFraction;
		this.lifestealFraction = lifestealFraction;
		this.evadeChance = evadeChance;
		this.inflictedStatus = inflictedStatus;
		this.statusChance = statusChance;
		this.healFraction = healFraction;
		this.curesStatus = curesStatus;
		this.changedStat = changedStat;
		this.statStages = statStages;
	}

	/** A status move that gives the opponent a status condition. */
	public static Move inflicting(String name, ElementType elementType, StatusEffect status, double chance) {
		return new Move(name, elementType, 0, 0, 0, 0, status, chance);
	}

	/** A status move that restores a share of the user's maximum HP. */
	public static Move healing(String name, ElementType elementType, double healFraction, boolean curesStatus) {
		return new Move(name, elementType, 0, 0, 0, 0, StatusEffect.NONE, 0, healFraction, curesStatus, Stat.ATTACK, 0);
	}

	/** A status move that raises the user's stat (positive stages) or lowers the opponent's (negative). */
	public static Move changingStat(String name, ElementType elementType, Stat stat, int stages) {
		return new Move(name, elementType, 0, 0, 0, 0, StatusEffect.NONE, 0, 0, false, stat, stages);
	}

	public boolean isStatusMove() {
		return damageMultiplier == 0;
	}

	public MoveKind getKind() {
		if (this == Moves.GUARD)
			return MoveKind.GUARD;
		return isStatusMove() ? MoveKind.STATUS : MoveKind.STRIKE;
	}

	public MoveTier getTier() {
		if (isStatusMove())
			return MoveTier.STATUS;
		if (damageMultiplier < 1.0)
			return MoveTier.WEAK;
		return damageMultiplier < 1.5 ? MoveTier.MEDIUM : MoveTier.STRONG;
	}

	/** False for a status move with nothing to do, such as healing at full HP. */
	public boolean isWorthUsing(Combatant user, Combatant opponent) {
		if (!isStatusMove() || statStages != 0)
			return true;
		if (inflictedStatus != StatusEffect.NONE)
			return opponent.getStatus() == StatusEffect.NONE;
		return user.getHealth() < user.getMaximumHealth()
				|| curesStatus && user.getStatus() != StatusEffect.NONE;
	}

	public String getName() {
		return name;
	}

	public ElementType getElementType() {
		return elementType;
	}

	public double getDamageMultiplier() {
		return damageMultiplier;
	}

	public double getRecoilFraction() {
		return recoilFraction;
	}

	public double getLifestealFraction() {
		return lifestealFraction;
	}

	public double getEvadeChance() {
		return evadeChance;
	}

	public StatusEffect getInflictedStatus() {
		return inflictedStatus;
	}

	public double getStatusChance() {
		return statusChance;
	}

	public double getHealFraction() {
		return healFraction;
	}

	public boolean curesStatus() {
		return curesStatus;
	}

	public Stat getChangedStat() {
		return changedStat;
	}

	public int getStatStages() {
		return statStages;
	}
}
