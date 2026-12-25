package com.d3games.survivors.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/**
 * One run of the game: the hero, the horde and the shots in the air, on a plain without edges.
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
	private static final double SPAWN_GROWTH = 0.05;
	private static final double MIN_ENEMY_SPEED = 50;
	private static final double MAX_ENEMY_SPEED = 85;

	private static final double SECONDS_PER_SHOT = 0.35;
	private static final double WEAPON_RANGE = 320;

	private final Random random;
	private final Consumer<WorldEvent> listener;
	private final Hero hero = new Hero();
	private final List<Enemy> enemies = new ArrayList<>();
	private final List<Bolt> bolts = new ArrayList<>();
	private final SpatialGrid<Enemy> grid = new SpatialGrid<>(4 * Enemy.RADIUS);

	private double secondsSurvived;
	private double spawnsDue;
	private double secondsToNextShot;
	private int kills;

	public World(Random random, Consumer<WorldEvent> listener) {
		this.random = random;
		this.listener = listener;
	}

	/** Moves everything on by one step, the hero towards the given direction. Does nothing once they are dead. */
	public void update(double seconds, double directionX, double directionY) {
		if (!hero.isAlive())
			return;
		secondsSurvived += seconds;
		hero.rememberPosition();
		hero.walk(directionX, directionY, seconds);
		spawnDueEnemies(seconds);
		moveEnemies(seconds);
		shoot(seconds);
		moveBolts(seconds);
		touchHero();
	}

	private void spawnDueEnemies(double seconds) {
		spawnsDue += (FIRST_SPAWNS_PER_SECOND + SPAWN_GROWTH * secondsSurvived) * seconds;
		for (; spawnsDue >= 1; spawnsDue--)
			if (enemies.size() < MAX_ENEMIES)
				spawnEnemy();
	}

	/** Adds enemies until there are this many. */
	public void fillTo(int count) {
		while (enemies.size() < count)
			spawnEnemy();
	}

	private void spawnEnemy() {
		double speed = MIN_ENEMY_SPEED + random.nextDouble() * (MAX_ENEMY_SPEED - MIN_ENEMY_SPEED);
		Enemy enemy = new Enemy(0, 0, speed);
		placeOutOfSight(enemy);
		enemies.add(enemy);
	}

	private void placeOutOfSight(Enemy enemy) {
		double angle = random.nextDouble() * 2 * Math.PI;
		enemy.placeAt(hero.getX() + Math.cos(angle) * SPAWN_DISTANCE, hero.getY() + Math.sin(angle) * SPAWN_DISTANCE);
	}

	private void moveEnemies(double seconds) {
		for (Enemy enemy : enemies) {
			enemy.rememberPosition();
			enemy.chase(hero, seconds);
			if (enemy.distanceTo(hero) > LOST_DISTANCE)
				placeOutOfSight(enemy);
		}
		grid.rebuild(enemies);
		for (Enemy enemy : enemies)
			grid.forEachNear(enemy.getX(), enemy.getY(), 2 * Enemy.RADIUS, other -> pushAway(enemy, other));
		grid.rebuild(enemies);
	}

	/** Moves an enemy a little out of another it overlaps, so the horde spreads out around the hero. */
	private void pushAway(Enemy enemy, Enemy other) {
		if (enemy == other || !enemy.touches(other))
			return;
		double distance = enemy.distanceTo(other);
		if (distance == 0) {
			double angle = random.nextDouble() * 2 * Math.PI;
			enemy.moveBy(Math.cos(angle), Math.sin(angle));
			return;
		}
		double push = (2 * Enemy.RADIUS - distance) * 0.25 / distance;
		enemy.moveBy((enemy.getX() - other.getX()) * push, (enemy.getY() - other.getY()) * push);
	}

	/** The weapon fires by itself at the nearest enemy in range. */
	private void shoot(double seconds) {
		secondsToNextShot = Math.max(0, secondsToNextShot - seconds);
		if (secondsToNextShot > 0)
			return;
		Enemy target = nearestEnemy();
		if (target == null || target.distanceTo(hero) > WEAPON_RANGE)
			return;
		bolts.add(new Bolt(hero, target));
		secondsToNextShot = SECONDS_PER_SHOT;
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
			grid.forEachNear(bolt.getX(), bolt.getY(), bolt.getRadius() + Enemy.RADIUS, enemy -> hit(bolt, enemy));
		}
		bolts.removeIf(Bolt::isSpent);
		enemies.removeIf(enemy -> !enemy.isAlive());
	}

	private void hit(Bolt bolt, Enemy enemy) {
		if (bolt.isSpent() || !enemy.isAlive() || !bolt.touches(enemy))
			return;
		bolt.useUp();
		enemy.hit(Bolt.DAMAGE);
		if (!enemy.isAlive()) {
			kills++;
			listener.accept(WorldEvent.ENEMY_KILLED);
		}
	}

	private void touchHero() {
		for (Enemy enemy : enemies) {
			if (enemy.touches(hero)) {
				if (hero.hurt(Enemy.TOUCH_DAMAGE))
					listener.accept(hero.isAlive() ? WorldEvent.HERO_HURT : WorldEvent.HERO_DIED);
				return;
			}
		}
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

	public double getSecondsSurvived() {
		return secondsSurvived;
	}

	public int getKills() {
		return kills;
	}
}
