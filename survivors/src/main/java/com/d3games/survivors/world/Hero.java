package com.d3games.survivors.world;

/** The player's character. */
public class Hero extends Body {
	/** What the hero starts with; upgrades add to these. */
	static final double SPEED = 130;
	static final int MAX_HEALTH = 100;
	static final double PICKUP_RANGE = 60;

	static final double SHIELD_SECONDS = 45;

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
	private boolean hurting;

	// What only some upgrades bring
	private double criticalChance;
	private double repeatChance;
	private double dodgeChance;
	private double doubleGemChance;
	private int thorns;
	private double healthPerSecond;
	private double healthPerKill;
	/** Healing that doesn't add up to a whole point yet. */
	private double healingDue;
	/** The share of every hit that gets through. */
	private double vulnerability = 1;
	private int shields;
	private double secondsToShield;
	private double luck = 1;
	private int extraChoices;
	private boolean facingLeft;

	Hero() {
		super(0, 0, 13);
	}

	/** Recovers a little health and gets the shield ready again, as time goes by. */
	void recoverOverTime(double seconds) {
		recover(healthPerSecond * seconds);
		secondsToShield = Math.max(0, secondsToShield - seconds);
	}

	/** Heals by any part of a point; it counts once there is a whole one. */
	void recover(double amount) {
		healingDue += amount;
		int whole = (int) healingDue;
		healingDue -= whole;
		heal(whole);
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
		health = Math.max(0, health - (int) Math.max(1, Math.round(damage * vulnerability)));
		safeSeconds = SAFE_SECONDS;
		hurting = true;
		return true;
	}

	/** Lets a hit pass without harm. */
	void avoidHit() {
		safeSeconds = SAFE_SECONDS;
		hurting = false;
	}

	boolean isSafe() {
		return safeSeconds > 0;
	}

	/** Has the shield take a hit, if it is ready; it then takes a while to come back. */
	boolean useShield() {
		if (!hasShield())
			return false;
		secondsToShield = SHIELD_SECONDS / shields;
		return true;
	}

	/** True while a shield is ready to stop a hit. */
	public boolean hasShield() {
		return shields > 0 && secondsToShield == 0;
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

	void addCriticalChance(double chance) {
		criticalChance += chance;
	}

	/** How likely a hit is to do much more damage. */
	double getCriticalChance() {
		return criticalChance;
	}

	void addRepeatChance(double chance) {
		repeatChance += chance;
	}

	/** How likely an attack is to be followed by another at once. */
	double getRepeatChance() {
		return repeatChance;
	}

	void addDodgeChance(double chance) {
		dodgeChance += chance;
	}

	double getDodgeChance() {
		return dodgeChance;
	}

	void addDoubleGemChance(double chance) {
		doubleGemChance += chance;
	}

	double getDoubleGemChance() {
		return doubleGemChance;
	}

	void addThorns() {
		thorns++;
	}

	/** How strong a blast goes off when the hero is hurt; 0 for none. */
	int getThorns() {
		return thorns;
	}

	void addRegeneration(double perSecond) {
		healthPerSecond += perSecond;
	}

	void addHealthPerKill(double health) {
		healthPerKill += health;
	}

	double getHealthPerKill() {
		return healthPerKill;
	}

	/** Makes every hit hurt this share less of what still gets through, though never less than 1. */
	void addArmor(double share) {
		vulnerability *= 1 - share;
	}

	/** The first one gives the shield; more make it come back sooner. */
	void addShield() {
		shields++;
	}

	void addLuck(double share) {
		luck += share;
	}

	/** How much likelier than usual rarer upgrades are, as a factor. */
	double getLuck() {
		return luck;
	}

	void addExtraChoice() {
		extraChoices++;
	}

	int getExtraChoices() {
		return extraChoices;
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
		return hurting && safeSeconds > 0;
	}

	public boolean isFacingLeft() {
		return facingLeft;
	}
}
