package com.d3games.engine.battle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.d3games.engine.map.MapCoordinate;

public class Battle {
	private static final double PARALYSIS_SKIP_CHANCE = 0.25;
	private static final int MAX_STAT_STAGE = 3;
	private static final double STAT_STAGE_STEP = 0.25;
	/** What a combo keeps of its strength each time it is used again in a row, and the least it can fall to. */
	private static final double REPEAT_STRENGTH = 0.85;
	private static final double LEAST_STRENGTH = 0.5;
	/** What healing moves keep of their strength after each use, so no one can heal through a battle forever. */
	private static final double HEALING_KEPT = 0.75;

	private final Party party;
	private final Combatant enemy;
	private final boolean escapable;
	private final MapCoordinate sourceNpc;
	private BattleState state = BattleState.ACTIVE;
    private Combatant currentTurn;
	private MoveSelector enemyMoveSelector = new RandomMoveSelector();
	private Move lastEnemyMove;
	private String lastEnemyMoveEffect = "";
	private final List<Growth> growths = new ArrayList<Growth>();
	private boolean lastEnemyActionSkippedByParalysis;
	/** Raised and lowered stats. Kept here, not on the combatants, so they end with the battle. */
	private final Map<Combatant, Map<Stat, Integer>> statStages = new HashMap<Combatant, Map<Stat, Integer>>();
	/** Where the bag's cursor was left, so it opens there next time in this battle. */
	private int lastBagIndex;
	private List<String> lastCombo = Collections.emptyList();
	private int comboRepeats;
	private final Map<Combatant, Integer> healsUsed = new HashMap<Combatant, Integer>();
	/** The share of the enemy's next hit the player blocks. */
	private double block;

	public Battle(Party party, Combatant enemy) {
		this(party, enemy, true);
	}

	public Battle(Party party, Combatant enemy, boolean escapable) {
		this(party, enemy, escapable, null);
	}

	public Battle(Party party, Combatant enemy, boolean escapable, MapCoordinate sourceNpc) {
		this.party = Objects.requireNonNull(party, "A party is required");
		this.enemy = Objects.requireNonNull(enemy, "Enemy combatant is required");
		this.escapable = escapable;
		this.sourceNpc = sourceNpc;
        currentTurn = party.getActive(); // Player starts first
	}

	public boolean isEscapable() {
		return escapable;
	}

	public MapCoordinate getSourceNpc() {
		return sourceNpc;
	}

	public Party getParty() {
		return party;
	}

	public Combatant getPlayer() {
		return party.getActive();
	}

	public Combatant getEnemy() {
		return enemy;
	}

	public void setEnemyMoveSelector(MoveSelector enemyMoveSelector) {
		this.enemyMoveSelector = Objects.requireNonNull(enemyMoveSelector, "A move selector is required");
	}

	public Move getLastEnemyMove() {
		return lastEnemyMove;
	}

	public String describeLastEnemyAction() {
		if (lastEnemyActionSkippedByParalysis)
			return " " + enemy.getName() + " is paralyzed and can't move!";
		if (lastEnemyMove != null)
			return " " + enemy.getName() + " used " + lastEnemyMove.getName() + "!" + lastEnemyMoveEffect;
		return "";
	}

	public boolean rollParalysisSkip(Combatant combatant) {
		return combatant.getStatus() == StatusEffect.PARALYSIS && Math.random() < PARALYSIS_SKIP_CHANCE;
	}

    public void endTurn() {
        if (!isActive())
            throw new IllegalStateException("The battle is no longer active");
		System.out.println(currentTurn.getName() + "'s turn ended.");
        currentTurn = (currentTurn == enemy) ? party.getActive() : enemy;
		System.out.println("It is now " + currentTurn.getName() + "'s turn.");
    }

	public BattleState getState() {
		return state;
	}

	public boolean isActive() {
		return state == BattleState.ACTIVE;
	}

	public void playerAttack(int damage) {
		playerAttack(damage, null);
	}

	public void playerAttack(int damage, Move move) {
		playerHit(damage, move, false);
		finishPlayerActions();
	}

	/** The combo these moves make right now, weaker if it is being repeated. */
	public Combo combine(List<Move> moves) {
		double strength = 1;
		if (comboKey(moves).equals(lastCombo))
			strength = Math.max(LEAST_STRENGTH, Math.pow(REPEAT_STRENGTH, comboRepeats));
		return new Combo(moves, strength, getHealingStrength(party.getActive()));
	}

	/** How well healing moves still work for a combatant: 1 at first, less after each one in this battle. */
	public double getHealingStrength(Combatant combatant) {
		return Math.pow(HEALING_KEPT, healsUsed.getOrDefault(combatant, 0));
	}

	/** Remembers a combo as the last one used, so that using it again wears it down. */
	public void recordCombo(List<Move> moves) {
		List<String> key = comboKey(moves);
		comboRepeats = key.equals(lastCombo) ? comboRepeats + 1 : 1;
		lastCombo = key;
	}

	/** The same moves in another order are still the same combo. */
	private static List<String> comboKey(List<Move> moves) {
		List<String> names = new ArrayList<String>();
		for (Move move : moves)
			names.add(move.getName());
		Collections.sort(names);
		return names;
	}

	/** Softens the enemy's next hit, and makes its side effects less likely, by this share. */
	public void guard(double share) {
		block = share;
	}

	/** Lands one hit. Follow the last of a turn's hits and effects with finishPlayerActions. */
	public void playerHit(int damage, Move move, boolean ignoreDefense) {
		ensureActive();
		Combatant player = party.getActive();
		int actualDamage = ignoreDefense ? damage : applyDefense(damage, enemy);
		System.out.printf("%s attacks %s for %d damage.%n",
				player.getName(), enemy.getName(), actualDamage);
		enemy.takeDamage(actualDamage);
		System.out.printf("%s has %d/%d HP remaining.%n",
				enemy.getName(), enemy.getHealth(), enemy.getMaximumHealth());
		if (move != null)
			applyMoveStatus(move, enemy);
		resolveEnemyOutcome(player);
	}

	/** Lets poison or burn take its toll on the enemy, once per turn. */
	public void finishPlayerActions() {
		applyEnemyStatusDamage(party.getActive());
	}

	/** Uses the active member's status move on this turn, returning a description of what it did. */
	public String playerStatusMove(Move move) {
		String effect = playerEffect(move);
		finishPlayerActions();
		return effect;
	}

	/** As playerStatusMove, but as only a part of the turn. Any healing is taken to be scaled already, by combine. */
	public String playerEffect(Move move) {
		ensureActive();
		return applyStatusMove(move, party.getActive(), enemy, 1);
	}

	/** What each party member who can still battle gets for a win without having fought. */
	public int getSharedExperience() {
		return enemy.getExperienceReward() / 2;
	}

	/** Everyone who leveled up from winning, the member who fought first. */
	public List<Growth> getGrowths() {
		return Collections.unmodifiableList(growths);
	}

	/** How much a raised or lowered stat currently scales by; 1.0 when unchanged. */
	public double getStatMultiplier(Combatant combatant, Stat stat) {
		int stage = getStatStage(combatant, stat);
		double scale = 1 + STAT_STAGE_STEP * Math.abs(stage);
		return stage >= 0 ? scale : 1 / scale;
	}

	public int getStatStage(Combatant combatant, Stat stat) {
		Map<Stat, Integer> stages = statStages.get(combatant);
		return stages == null ? 0 : stages.getOrDefault(stat, 0);
	}

	private void applyEnemyStatusDamage(Combatant player) {
		if (isActive()) {
			int statusDamage = enemy.applyStatusDamage();
			if (statusDamage > 0) {
				System.out.printf("%s is hurt by its %s!%n", enemy.getName(), enemy.getStatus());
				resolveEnemyOutcome(player);
			}
		}
	}

	public void enemyAttack() {
		ensureActive();
		Combatant player = party.getActive();

		if (enemy.getStatus() == StatusEffect.PARALYSIS && Math.random() < PARALYSIS_SKIP_CHANCE) {
			lastEnemyMove = null;
			lastEnemyActionSkippedByParalysis = true;
			System.out.println(enemy.getName() + " is paralyzed and can't move!");
		} else {
			lastEnemyActionSkippedByParalysis = false;
			Move move = enemyMoveSelector.selectMove(enemy, player);
			lastEnemyMove = move;
			if (move.isStatusMove())
				lastEnemyMoveEffect = applyStatusMove(move, enemy, player, getHealingStrength(enemy));
			else
				enemyDamagingMove(move, player);
		}
		block = 0;

		if (isActive() && party.getActive() == player) {
			int statusDamage = player.applyStatusDamage();
			if (statusDamage > 0)
				System.out.printf("%s is hurt by its %s!%n", player.getName(), player.getStatus());
			// Checked even without damage here: recoil from the player's own move may have felled them.
			resolvePlayerOutcome(player);
		}
	}

	private void enemyDamagingMove(Move move, Combatant player) {
		lastEnemyMoveEffect = "";
		double effectiveness = TypeChart.getMultiplier(move.getElementType(), player.getElementType());
		int rawDamage = Math.max(1, (int) Math.round(enemy.getAttackPower() * move.getDamageMultiplier()
				* effectiveness * getStatMultiplier(enemy, Stat.ATTACK)));
		int actualDamage = Math.max(1, (int) Math.round(applyDefense(rawDamage, player) * (1 - block)));
		if (block > 0)
			lastEnemyMoveEffect = " " + player.getName() + " blocked some of it!";
		System.out.printf("%s used %s!%n", enemy.getName(), move.getName());
		System.out.printf("%s attacks %s for %d damage.%n",
				enemy.getName(), player.getName(), actualDamage);
		player.takeDamage(actualDamage);
		System.out.printf("%s has %d/%d HP remaining.%n",
				player.getName(), player.getHealth(), player.getMaximumHealth());
		applyMoveStatus(move, player);
		resolvePlayerOutcome(player);
	}

	public void escape() {
		ensureActive();
		if (!escapable)
			throw new IllegalStateException("This battle cannot be escaped");
		state = BattleState.ESCAPED;
		System.out.println(party.getActive().getName() + " escaped from the battle.");
	}

	public void catchEnemy() {
		ensureActive();
		if (!escapable)
			throw new IllegalStateException("This battle's enemy cannot be caught");
		state = BattleState.CAUGHT;
		System.out.println(enemy.getName() + " was caught!");
	}

	private void resolveEnemyOutcome(Combatant player) {
		if (!isActive() || !enemy.isFainted())
			return;
		state = BattleState.PLAYER_WON;
		System.out.println("Player won the battle.");
		int experienceReward = enemy.getExperienceReward();
		System.out.printf("%s gained %d experience.%n", player.getName(), experienceReward);
		awardExperience(player, experienceReward);
		for (Combatant member : party.getMembers())
			if (member != player && !member.isFainted())
				awardExperience(member, getSharedExperience());
	}

	private void awardExperience(Combatant member, int experience) {
		Growth growth = Growth.award(member, experience);
		if (growth != null)
			growths.add(growth);
	}

	private void resolvePlayerOutcome(Combatant player) {
		if (!isActive() || !player.isFainted())
			return;
		if (party.allFainted()) {
			state = BattleState.PLAYER_LOST;
			System.out.println("Player lost the battle.");
		} else {
			Combatant next = party.nextAlive(player);
			party.setActive(next);
			System.out.printf("%s fainted! %s was sent out.%n", player.getName(), next.getName());
		}
	}

	private String applyStatusMove(Move move, Combatant user, Combatant target, double healingStrength) {
		StringBuilder effect = new StringBuilder();
		StatusEffect targetStatusBefore = target.getStatus();
		applyMoveStatus(move, target);
		if (target.getStatus() != targetStatusBefore)
			effect.append(" ").append(target.getName()).append(" was afflicted with ")
					.append(target.getStatus()).append("!");
		else if (move.getInflictedStatus() != StatusEffect.NONE && targetStatusBefore == StatusEffect.NONE)
			effect.append(" But it missed!");

		int healthBefore = user.getHealth();
		user.heal((int) Math.round(user.getMaximumHealth() * move.getHealFraction() * healingStrength));
		if (user.getHealth() > healthBefore) {
			healsUsed.merge(user, 1, Integer::sum);
			effect.append(" ").append(user.getName()).append(" recovered ")
					.append(user.getHealth() - healthBefore).append(" HP!");
		}
		if (move.curesStatus() && user.getStatus() != StatusEffect.NONE) {
			effect.append(" ").append(user.getName()).append(" is no longer affected by ")
					.append(user.getStatus()).append("!");
			user.setStatus(StatusEffect.NONE);
		}

		if (move.getStatStages() != 0) {
			Combatant changed = move.getStatStages() > 0 ? user : target;
			boolean didChange = shiftStat(changed, move.getChangedStat(), move.getStatStages());
			effect.append(" ").append(changed.getName()).append("'s ")
					.append(move.getChangedStat().name().toLowerCase())
					.append(didChange ? "" : " can't go any")
					.append(move.getStatStages() > 0 ? (didChange ? " rose!" : " higher!")
							: (didChange ? " fell!" : " lower!"));
		}
		return effect.length() == 0 ? " But it had no effect." : effect.toString();
	}

	private boolean shiftStat(Combatant combatant, Stat stat, int stages) {
		int before = getStatStage(combatant, stat);
		int after = Math.max(-MAX_STAT_STAGE, Math.min(MAX_STAT_STAGE, before + stages));
		statStages.computeIfAbsent(combatant, c -> new EnumMap<Stat, Integer>(Stat.class)).put(stat, after);
		return after != before;
	}

	private void applyMoveStatus(Move move, Combatant target) {
		if (move.getInflictedStatus() == StatusEffect.NONE)
			return;
		if (target.isFainted() || target.getStatus() != StatusEffect.NONE)
			return;
		double chance = target == enemy ? move.getStatusChance() : move.getStatusChance() * (1 - block);
		if (Math.random() < chance) {
			target.setStatus(move.getInflictedStatus());
			System.out.printf("%s was afflicted with %s!%n", target.getName(), move.getInflictedStatus());
		}
	}

	private void ensureActive() {
		if (!isActive())
			throw new IllegalStateException("The battle is no longer active");
	}

	private int applyDefense(int damage, Combatant target) {
		if (damage < 0)
			throw new IllegalArgumentException("Damage cannot be negative");
		int reduced = (int) Math.round(damage / getStatMultiplier(target, Stat.DEFENSE));
		return Math.max(1, reduced - target.getDefense());
	}

	public int getLastBagIndex() {
		return lastBagIndex;
	}

	public void setLastBagIndex(int index) {
		lastBagIndex = index;
	}
}
