package com.d3games.survivors.world;

/** One of the horde. It walks straight at the hero and hurts them by touch. */
public class Enemy extends Body {
	private static final double FLASH_SECONDS = 0.1;

	private final EnemyKind kind;
	private final double speed;
	private final int maxHealth;
	private double health;
	private double flashSeconds;

	Enemy(EnemyKind kind, double x, double y, double speed, int health) {
		super(x, y, kind.getRadius());
		this.kind = kind;
		this.speed = speed;
		this.maxHealth = health;
		this.health = health;
	}

	static Enemy create(EnemyKind kind, double speed, int health) {
		return kind == EnemyKind.CHARGER ? new Charger(0, 0, speed, health) : new Enemy(kind, 0, 0, speed, health);
	}

	final void update(Body hero, double seconds) {
		flashSeconds = Math.max(0, flashSeconds - seconds);
		move(hero, seconds);
	}

	/** Override for an enemy that does more than walk at the hero. */
	void move(Body hero, double seconds) {
		double distance = distanceTo(hero);
		// Stops just inside touching distance instead of standing on top of the hero.
		double gap = distance - (getRadius() + hero.getRadius()) * 0.9;
		if (gap <= 0)
			return;
		double step = Math.min(gap, speed * seconds) / distance;
		moveBy((hero.getX() - getX()) * step, (hero.getY() - getY()) * step);
	}

	void hit(double damage) {
		health -= damage;
		flashSeconds = FLASH_SECONDS;
	}

	public EnemyKind getKind() {
		return kind;
	}

	int getMaxHealth() {
		return maxHealth;
	}

	/** How much health is left, from 1 down to 0. */
	public double getHealthShare() {
		return Math.max(0, health / maxHealth);
	}

	public boolean isAlive() {
		return health > 0;
	}

	/** True for a moment after being hit. */
	public boolean isFlashing() {
		return flashSeconds > 0;
	}

	/** True while about to do something the player should get out of the way of. */
	public boolean isWindingUp() {
		return false;
	}
}
