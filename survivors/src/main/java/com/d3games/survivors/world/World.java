package com.d3games.survivors.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;

/**
 * One run of the game: the hero, the horde, the shots in the air and the gems on the ground, on a
 * plain without edges.
 * Knows nothing about drawing or keys. Call {@link #update} in even steps.
 */
public class World {
	public static final int MAX_ENEMIES = 500;
	/** How far from the hero enemies appear: just out of sight, so more than half the view's diagonal. */
	public static final double SPAWN_DISTANCE = 540;
	/** Enemies left farther behind than this come back in from a new side. */
	static final double LOST_DISTANCE = 700;

	private static final double FIRST_SPAWNS_PER_SECOND = 1;
	/** How many more enemies appear each second, for every second survived. */
	private static final double SPAWN_GROWTH = 0.035;

	/**
	 * New enemies get tougher as time goes on, slowly at first and then faster, so that even a hero
	 * with every upgrade is overrun in the end.
	 */
	static final int FIRST_HEALTH = 20;
	private static final double HEALTH_GROWTH = 0.1;
	private static final double HEALTH_GROWTH_SQUARED = 0.0012;

	/** Past this many gems, new ones are added to the value of one already lying there. */
	static final int MAX_GEMS = 300;
	private static final int CHOICES_PER_LEVEL = 3;
	private static final int FIRST_LEVEL_EXPERIENCE = 5;
	private static final int EXPERIENCE_GROWTH_PER_LEVEL = 3;

	private final Random random;
	private final Consumer<WorldEvent> listener;
	private final Hero hero = new Hero();
	private final List<Enemy> enemies = new ArrayList<>();
	private final List<Bolt> bolts = new ArrayList<>();
	private final List<Gem> gems = new ArrayList<>();
	private final Weapon weapon = new Weapon();
	private final Map<Upgrade, Integer> picks = new EnumMap<>(Upgrade.class);
	private final SpatialGrid<Enemy> grid = new SpatialGrid<>(48);

	private double secondsSurvived;
	private double spawnsDue;
	private int kills;
	private int level = 1;
	private int experience;
	private List<Upgrade> choices = Collections.emptyList();

	public World(Random random, Consumer<WorldEvent> listener) {
		this.random = random;
		this.listener = listener;
	}

	/**
	 * Moves everything on by one step, the hero towards the given direction. Does nothing once they
	 * are dead, or while there is an upgrade to choose.
	 */
	public void update(double seconds, double directionX, double directionY) {
		if (!hero.isAlive() || isChoosing())
			return;
		secondsSurvived += seconds;
		hero.rememberPosition();
		hero.walk(directionX, directionY, seconds);
		spawnDueEnemies(seconds);
		moveEnemies(seconds);
		shoot(seconds);
		moveBolts(seconds);
		touchHero();
		collectGems(seconds);
	}

	private void spawnDueEnemies(double seconds) {
		spawnsDue += (FIRST_SPAWNS_PER_SECOND + SPAWN_GROWTH * secondsSurvived) * seconds;
		for (; spawnsDue >= 1; spawnsDue--)
			if (enemies.size() < MAX_ENEMIES)
				spawnEnemy(secondsSurvived);
	}

	/** Adds enemies of every kind until there are this many, to try the game with a full horde. */
	public void fillTo(int count) {
		while (enemies.size() < count)
			spawnEnemy(Double.MAX_VALUE);
	}

	/** Adds one enemy, of any kind that has started to appear by the given second. */
	private void spawnEnemy(double second) {
		EnemyKind kind = pickKind(second);
		double speed = kind.getMinSpeed() + random.nextDouble() * (kind.getMaxSpeed() - kind.getMinSpeed());
		Enemy enemy = Enemy.create(kind, speed, (int) Math.round(gruntHealth() * kind.getHealthFactor()));
		placeOutOfSight(enemy);
		enemies.add(enemy);
	}

	private EnemyKind pickKind(double second) {
		int total = 0;
		for (EnemyKind kind : EnemyKind.values())
			if (kind.getFirstSecond() <= second)
				total += kind.getWeight();
		int pick = random.nextInt(total);
		for (EnemyKind kind : EnemyKind.values()) {
			if (kind.getFirstSecond() > second)
				continue;
			pick -= kind.getWeight();
			if (pick < 0)
				return kind;
		}
		throw new AssertionError("The weights add up to more than their total");
	}

	private double gruntHealth() {
		return FIRST_HEALTH + HEALTH_GROWTH * secondsSurvived
				+ HEALTH_GROWTH_SQUARED * secondsSurvived * secondsSurvived;
	}

	private void placeOutOfSight(Enemy enemy) {
		double angle = random.nextDouble() * 2 * Math.PI;
		enemy.placeAt(hero.getX() + Math.cos(angle) * SPAWN_DISTANCE, hero.getY() + Math.sin(angle) * SPAWN_DISTANCE);
	}

	private void moveEnemies(double seconds) {
		for (Enemy enemy : enemies) {
			enemy.rememberPosition();
			enemy.update(hero, seconds);
			if (enemy.distanceTo(hero) > LOST_DISTANCE)
				placeOutOfSight(enemy);
		}
		grid.rebuild(enemies);
		for (Enemy enemy : enemies)
			grid.forEachNear(enemy.getX(), enemy.getY(), enemy.getRadius() + EnemyKind.BIGGEST_RADIUS,
					other -> pushAway(enemy, other));
		grid.rebuild(enemies);
	}

	/**
	 * Moves an enemy a little out of another it overlaps, so the horde spreads out around the hero.
	 * Bigger ones give way less.
	 */
	private void pushAway(Enemy enemy, Enemy other) {
		if (enemy == other || !enemy.touches(other))
			return;
		double distance = enemy.distanceTo(other);
		if (distance == 0) {
			double angle = random.nextDouble() * 2 * Math.PI;
			enemy.moveBy(Math.cos(angle), Math.sin(angle));
			return;
		}
		double share = other.getRadius() / (enemy.getRadius() + other.getRadius());
		double push = (enemy.getRadius() + other.getRadius() - distance) * 0.5 * share / distance;
		enemy.moveBy((enemy.getX() - other.getX()) * push, (enemy.getY() - other.getY()) * push);
	}

	/** The weapon fires by itself at the nearest enemy in range. */
	private void shoot(double seconds) {
		if (!weapon.reload(seconds))
			return;
		Enemy target = nearestEnemy();
		if (target == null || target.distanceTo(hero) > Weapon.RANGE)
			return;
		weapon.fire(hero, target, bolts);
		listener.accept(WorldEvent.SHOT_FIRED);
	}

	private Enemy nearestEnemy() {
		Enemy nearest = null;
		for (Enemy enemy : enemies)
			if (nearest == null || enemy.distanceTo(hero) < nearest.distanceTo(hero))
				nearest = enemy;
		return nearest;
	}

	private void moveBolts(double seconds) {
		for (Bolt bolt : bolts) {
			bolt.rememberPosition();
			bolt.fly(seconds);
			grid.forEachNear(bolt.getX(), bolt.getY(), bolt.getRadius() + EnemyKind.BIGGEST_RADIUS,
					enemy -> hit(bolt, enemy));
		}
		bolts.removeIf(Bolt::isSpent);
		enemies.removeIf(enemy -> !enemy.isAlive());
	}

	private void hit(Bolt bolt, Enemy enemy) {
		if (bolt.tryHit(enemy) && !enemy.isAlive()) {
			kills++;
			dropGem(enemy);
			listener.accept(WorldEvent.ENEMY_KILLED);
		}
	}

	/** Of everything touching the hero, the one that hurts most counts. */
	private void touchHero() {
		int worst = 0;
		for (Enemy enemy : enemies)
			if (enemy.touches(hero))
				worst = Math.max(worst, enemy.getKind().getTouchDamage());
		if (worst > 0 && hero.hurt(worst))
			listener.accept(hero.isAlive() ? WorldEvent.HERO_HURT : WorldEvent.HERO_DIED);
	}

	private void dropGem(Enemy enemy) {
		int value = enemy.getKind().getGemValue();
		if (gems.size() < MAX_GEMS)
			gems.add(new Gem(enemy.getX(), enemy.getY(), value));
		else
			gems.get(random.nextInt(gems.size())).addValue(value);
	}

	private void collectGems(double seconds) {
		if (!hero.isAlive())
			return;
		for (Gem gem : gems) {
			gem.rememberPosition();
			gem.update(hero, seconds);
		}
		gems.removeIf(gem -> {
			if (!gem.touches(hero))
				return false;
			experience += gem.getValue();
			listener.accept(WorldEvent.GEM_COLLECTED);
			return true;
		});
		levelUpIfDue();
	}

	private void levelUpIfDue() {
		while (!isChoosing() && experience >= getExperienceNeeded()) {
			experience -= getExperienceNeeded();
			level++;
			choices = pickChoices();
			listener.accept(WorldEvent.LEVEL_REACHED);
		}
	}

	/** A few different upgrades at random, or none if every one has been picked as often as it can be. */
	private List<Upgrade> pickChoices() {
		List<Upgrade> available = new ArrayList<>();
		for (Upgrade upgrade : Upgrade.values())
			if (getPicks(upgrade) < upgrade.getMaxPicks())
				available.add(upgrade);
		Collections.shuffle(available, random);
		return available.subList(0, Math.min(CHOICES_PER_LEVEL, available.size()));
	}

	/** Takes one of the {@link #getChoices() choices} and lets the world move again, unless another level is due. */
	public void choose(Upgrade upgrade) {
		if (!choices.contains(upgrade))
			throw new IllegalArgumentException(upgrade + " is not on offer");
		picks.merge(upgrade, 1, Integer::sum);
		upgrade.apply(hero, weapon);
		choices = Collections.emptyList();
		levelUpIfDue();
	}

	/** True while the world waits for the player to pick an upgrade. */
	public boolean isChoosing() {
		return !choices.isEmpty();
	}

	public List<Upgrade> getChoices() {
		return Collections.unmodifiableList(choices);
	}

	/** How many times an upgrade has been picked in this run. */
	public int getPicks(Upgrade upgrade) {
		return picks.getOrDefault(upgrade, 0);
	}

	void add(Gem gem) {
		gems.add(gem);
	}

	void add(Enemy enemy) {
		enemies.add(enemy);
	}

	public Hero getHero() {
		return hero;
	}

	public List<Enemy> getEnemies() {
		return Collections.unmodifiableList(enemies);
	}

	public List<Bolt> getBolts() {
		return Collections.unmodifiableList(bolts);
	}

	public List<Gem> getGems() {
		return Collections.unmodifiableList(gems);
	}

	public int getLevel() {
		return level;
	}

	/** Experience gathered towards the next level. */
	public int getExperience() {
		return experience;
	}

	public int getExperienceNeeded() {
		return FIRST_LEVEL_EXPERIENCE + EXPERIENCE_GROWTH_PER_LEVEL * (level - 1);
	}

	public double getSecondsSurvived() {
		return secondsSurvived;
	}

	public int getKills() {
		return kills;
	}
}
