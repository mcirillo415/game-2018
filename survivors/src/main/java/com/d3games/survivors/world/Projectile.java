package com.d3games.survivors.world;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/** Something the hero shot or threw. It flies straight until it has hit all the enemies it can. */
public class Projectile extends Body {
	/** For maxHits: goes through everything. */
	static final int UNLIMITED = Integer.MAX_VALUE;

	private final ProjectileKind kind;
	private final double angle;
	private final double damage;
	private final double blastRadius;
	private final List<Enemy> alreadyHit = new ArrayList<>();
	private BiConsumer<World, Enemy> hitEffect = (world, enemy) -> { };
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
		move(world, seconds);
		secondsLeft -= seconds;
		world.forEachEnemyWithin(getX(), getY(), getRadius(), enemy -> hit(world, enemy));
	}

	/** Override for one that doesn't fly straight. */
	void move(World world, double seconds) {
		fly(angle, kind.getSpeed() * seconds);
	}

	final void fly(double direction, double distance) {
		moveBy(Math.cos(direction) * distance, Math.sin(direction) * distance);
	}

	/** Lets this hit the same enemies again. */
	final void forgetHits() {
		alreadyHit.clear();
	}

	/** Something more to do to each enemy hit, once it has been hurt. */
	void setHitEffect(BiConsumer<World, Enemy> effect) {
		hitEffect = effect;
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
		hitEffect.accept(world, enemy);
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
