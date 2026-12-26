package com.d3games.survivors.world;

/** The kinds of enemy, when they start to appear and how they differ. */
public enum EnemyKind {
	GRUNT(new Stats().radius(12).health(1).speed(50, 85).damage(8).gems(1).from(0).weight(10)),
	/** Weak, but nearly as fast as the hero. */
	RUNNER(new Stats().radius(9).health(0.4).speed(100, 118).damage(5).gems(1).from(40).weight(4)),
	/** Slow, and takes a lot of shooting. Worth going after for its gem. */
	BRUTE(new Stats().radius(20).health(5).speed(32, 42).damage(16).gems(8).from(70).weight(1)),
	/** Stops when it gets near, then dashes; see {@link Charger}. */
	CHARGER(new Stats().radius(12).health(1.5).speed(50, 65).damage(12).gems(3).from(100).weight(2)),
	/** Bursts into {@link #SPLITLING}s when beaten. */
	SPLITTER(new Stats().radius(17).health(2.5).speed(45, 58).damage(10).gems(2).from(130).weight(2)),
	/** Only ever comes out of a splitter. */
	SPLITLING(new Stats().radius(8).health(0.4).speed(80, 98).damage(5).gems(1).from(130).weight(0)),
	/** Blows up next to the hero; see {@link Exploder}. */
	EXPLODER(new Stats().radius(13).health(1.2).speed(105, 120).damage(8).gems(2).from(180).weight(2)),
	/** Shoots from a distance; see {@link Spitter}. Too many at once would leave nowhere to dodge to. */
	SPITTER(new Stats().radius(14).health(1.2).speed(50, 60).damage(8).gems(4).from(220).weight(1).atMost(4)),
	/** Never comes with the horde, only at its own times; see {@link Boss}. */
	BOSS(new Stats().radius(38).health(16).speed(62, 62).damage(25).gems(30).from(World.SECONDS_BETWEEN_BOSSES).weight(0));

	static final double BIGGEST_RADIUS = BOSS.stats.radius;

	private final Stats stats;

	EnemyKind(Stats stats) {
		this.stats = stats;
	}

	double getRadius() {
		return stats.radius;
	}

	/** Health compared to a grunt appearing at the same time. */
	double getHealthFactor() {
		return stats.healthFactor;
	}

	double getMinSpeed() {
		return stats.minSpeed;
	}

	double getMaxSpeed() {
		return stats.maxSpeed;
	}

	int getTouchDamage() {
		return stats.touchDamage;
	}

	int getGemValue() {
		return stats.gemValue;
	}

	/** How many seconds into a run this kind starts to appear. */
	double getFirstSecond() {
		return stats.firstSecond;
	}

	/** How often this kind appears, compared to the others. */
	int getWeight() {
		return stats.weight;
	}

	/** How many of this kind there can be at the same time. */
	int getMaxAtOnce() {
		return stats.maxAtOnce;
	}

	/** Names the numbers above, which would be hard to tell apart in a plain list. */
	private static class Stats {
		private double radius;
		private double healthFactor;
		private double minSpeed;
		private double maxSpeed;
		private int touchDamage;
		private int gemValue;
		private double firstSecond;
		private int weight;
		private int maxAtOnce = Integer.MAX_VALUE;

		Stats radius(double value) {
			radius = value;
			return this;
		}

		Stats health(double factor) {
			healthFactor = factor;
			return this;
		}

		Stats speed(double min, double max) {
			minSpeed = min;
			maxSpeed = max;
			return this;
		}

		Stats damage(int value) {
			touchDamage = value;
			return this;
		}

		Stats gems(int value) {
			gemValue = value;
			return this;
		}

		Stats from(double second) {
			firstSecond = second;
			return this;
		}

		Stats atMost(int count) {
			maxAtOnce = count;
			return this;
		}

		Stats weight(int value) {
			weight = value;
			return this;
		}
	}
}
