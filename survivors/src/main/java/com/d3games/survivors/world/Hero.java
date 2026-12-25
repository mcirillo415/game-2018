package com.d3games.survivors.world;

/** The player's character. */
public class Hero extends Body {
	static final double SPEED = 130;
	static final int MAX_HEALTH = 100;
	/** After being hit, how long before the next hit counts. */
	static final double SAFE_SECONDS = 0.4;

	private int health = MAX_HEALTH;
	private double safeSeconds;
	private boolean facingLeft;

	Hero() {
		super(0, 0, 13);
	}

	/** Walks towards a direction, no faster diagonally than straight. */
	void walk(double directionX, double directionY, double seconds) {
		safeSeconds = Math.max(0, safeSeconds - seconds);
		double length = Math.hypot(directionX, directionY);
		if (length == 0)
			return;
		if (directionX != 0)
			facingLeft = directionX < 0;
		moveBy(directionX / length * SPEED * seconds, directionY / length * SPEED * seconds);
	}

	/** False if the hero was hit too recently for this to hurt. */
	boolean hurt(int damage) {
		if (safeSeconds > 0)
			return false;
		health = Math.max(0, health - damage);
		safeSeconds = SAFE_SECONDS;
		return true;
	}

	/** Back to full health. */
	public void heal() {
		health = MAX_HEALTH;
	}

	public int getHealth() {
		return health;
	}

	public int getMaxHealth() {
		return MAX_HEALTH;
	}

	public boolean isAlive() {
		return health > 0;
	}

	public boolean isHurting() {
		return safeSeconds > 0;
	}

	public boolean isFacingLeft() {
		return facingLeft;
	}
}
