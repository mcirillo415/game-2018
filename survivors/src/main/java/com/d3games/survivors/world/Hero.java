package com.d3games.survivors.world;

/** The player's character. */
public class Hero extends Body {
	/** What the hero starts with; upgrades add to these. */
	static final double SPEED = 130;
	static final int MAX_HEALTH = 100;
	static final double PICKUP_RANGE = 60;

	/** After being hit, how long before the next hit counts. */
	static final double SAFE_SECONDS = 0.4;

	private double speed = SPEED;
	private double pickupRange = PICKUP_RANGE;
	private double attackPower = 1;
	private double attackSpeed = 1;
	private double coinShare = 1;
	private int maxHealth = MAX_HEALTH;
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
		moveBy(directionX / length * speed * seconds, directionY / length * speed * seconds);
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
		health = maxHealth;
	}

	void heal(int amount) {
		health = Math.min(maxHealth, health + amount);
	}

	void addMaxHealth(int extra) {
		maxHealth += extra;
		health += extra;
	}

	/** @param share of the starting speed, so 0.1 adds a tenth of it */
	void addSpeed(double share) {
		speed += SPEED * share;
	}

	/** @param share of the starting range */
	void addPickupRange(double share) {
		pickupRange += PICKUP_RANGE * share;
	}

	void addAttackPower(double share) {
		attackPower += share;
	}

	void addAttackSpeed(double share) {
		attackSpeed += share;
	}

	void addCoinShare(double share) {
		coinShare += share;
	}

	/** What the coins a run earns are multiplied by. */
	double getCoinShare() {
		return coinShare;
	}

	/** What the damage of every weapon is multiplied by. */
	double getAttackPower() {
		return attackPower;
	}

	/** How fast every weapon works, compared to its normal speed. */
	double getAttackSpeed() {
		return attackSpeed;
	}

	double getPickupRange() {
		return pickupRange;
	}

	public int getHealth() {
		return health;
	}

	public int getMaxHealth() {
		return maxHealth;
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
