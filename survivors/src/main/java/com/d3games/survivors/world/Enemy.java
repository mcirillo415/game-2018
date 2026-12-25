package com.d3games.survivors.world;

/** One of the horde. It walks straight at the hero and hurts them by touch. */
public class Enemy extends Body {
	static final double RADIUS = 12;
	static final int HEALTH = 20;
	static final int TOUCH_DAMAGE = 8;
	private static final double FLASH_SECONDS = 0.1;

	private final double speed;
	private int health;
	private double flashSeconds;

	Enemy(double x, double y, double speed) {
		this(x, y, speed, HEALTH);
	}

	Enemy(double x, double y, double speed, int health) {
		super(x, y, RADIUS);
		this.speed = speed;
		this.health = health;
	}

	void chase(Body target, double seconds) {
		flashSeconds = Math.max(0, flashSeconds - seconds);
		double distance = distanceTo(target);
		// Stops just inside touching distance instead of standing on top of the hero.
		double gap = distance - (getRadius() + target.getRadius()) * 0.9;
		if (gap <= 0)
			return;
		double step = Math.min(gap, speed * seconds) / distance;
		moveBy((target.getX() - getX()) * step, (target.getY() - getY()) * step);
	}

	void hit(int damage) {
		health -= damage;
		flashSeconds = FLASH_SECONDS;
	}

	public boolean isAlive() {
		return health > 0;
	}

	/** True for a moment after being hit. */
	public boolean isFlashing() {
		return flashSeconds > 0;
	}
}
