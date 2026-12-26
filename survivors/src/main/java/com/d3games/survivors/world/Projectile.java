package com.d3games.survivors.world;

import java.util.ArrayList;
import java.util.List;

/** Something the hero shot or threw. It flies straight until it has hit all the enemies it can. */
public class Projectile extends Body {
	/** For maxHits: goes through everything. */
	static final int UNLIMITED = Integer.MAX_VALUE;

	private final ProjectileKind kind;
	private final double angle;
	private final double damage;
	private final double blastRadius;
	private final List<Enemy> alreadyHit = new ArrayList<>();
	private int hitsLeft;
	private double secondsLeft;

	/**
	 * @param maxHits how many enemies it can hit before one stops it
	 * @param blastRadius each hit hurts everything this near, or 0 to hurt only what it touches
	 */
	Projectile(ProjectileKind kind, Body from, double angle, double damage, int maxHits, double blastRadius) {
		super(from.getX(), from.getY(), kind.getRadius());
		this.kind = kind;
		this.angle = angle;
		this.damage = damage;
		this.blastRadius = blastRadius;
		hitsLeft = maxHits;
		secondsLeft = kind.getLifeSeconds();
	}

	void update(World world, double seconds) {
		rememberPosition();
		moveBy(Math.cos(angle) * kind.getSpeed() * seconds, Math.sin(angle) * kind.getSpeed() * seconds);
		secondsLeft -= seconds;
		world.forEachEnemyWithin(getX(), getY(), getRadius(), enemy -> hit(world, enemy));
	}

	private void hit(World world, Enemy enemy) {
		if (isSpent() || alreadyHit.contains(enemy))
			return;
		alreadyHit.add(enemy);
		hitsLeft--;
		if (blastRadius > 0)
			world.explode(getX(), getY(), blastRadius, damage);
		else
			world.strike(enemy, damage);
	}

	boolean isSpent() {
		return secondsLeft <= 0 || hitsLeft <= 0;
	}

	public ProjectileKind getKind() {
		return kind;
	}

	/** Which way it flies, in radians clockwise from the right. */
	public double getAngle() {
		return angle;
	}
}
