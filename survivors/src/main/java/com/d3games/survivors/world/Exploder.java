package com.d3games.survivors.world;

import java.util.function.Consumer;

/**
 * Walks up to the hero, stops and lights a fuse. The blast hurts the hero and the horde alike;
 * running out of its reach or beating it in time avoids it.
 */
public class Exploder extends Enemy {
	public static final double BLAST_RADIUS = 90;
	static final int BLAST_DAMAGE = 22;
	static final double FUSE_SECONDS = 0.8;
	/** Near enough that standing still is a mistake, far enough to get away from. */
	static final double LIGHT_DISTANCE = 60;

	private final Runnable whenLit;
	private final Consumer<Exploder> whenBurnt;
	private boolean lit;
	private double secondsLeft = FUSE_SECONDS;

	/** @param whenBurnt called once the fuse has burnt down, to do the damage */
	Exploder(double speed, int health, Runnable whenLit, Consumer<Exploder> whenBurnt) {
		super(EnemyKind.EXPLODER, 0, 0, speed, health);
		this.whenLit = whenLit;
		this.whenBurnt = whenBurnt;
	}

	@Override
	void move(Body hero, double seconds) {
		if (lit) {
			boolean burning = secondsLeft > 0;
			secondsLeft -= seconds;
			if (burning && secondsLeft <= 0)
				whenBurnt.accept(this);
			return;
		}
		super.move(hero, seconds);
		if (distanceTo(hero) < LIGHT_DISTANCE) {
			lit = true;
			whenLit.run();
		}
	}

	@Override
	public boolean isWindingUp() {
		return lit;
	}
}
