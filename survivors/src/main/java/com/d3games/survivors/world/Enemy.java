package com.d3games.survivors.world;

/** One of the horde. It walks straight at the hero and hurts them by touch. */
public class Enemy extends Body {
	private static final double FLASH_SECONDS = 0.1;
	private static final double BOSS_SPEED_SHARE = 0.8;

	private final EnemyKind kind;
	private final double speed;
	private final int maxHealth;
	private double health;
	private double flashSeconds;
	private double speedShare = 1;
	private double slowSeconds;
	private double frozenSeconds;

	Enemy(EnemyKind kind, double x, double y, double speed, int health) {
		super(x, y, kind.getRadius());
		this.kind = kind;
		this.speed = speed;
		this.maxHealth = health;
		this.health = health;
	}

	/** @param world what the enemy acts on, if it does more than walk */
	static Enemy create(EnemyKind kind, double speed, int health, World world) {
		switch (kind) {
		case CHARGER:
			return new Charger(0, 0, speed, health);
		case EXPLODER:
			return new Exploder(speed, health, () -> world.report(WorldEvent.FUSE_LIT), world::blowUp);
		case SPITTER:
			return new Spitter(speed, health, world::spit);
		default:
			return new Enemy(kind, 0, 0, speed, health);
		}
	}

	final void update(Body hero, double seconds) {
		flashSeconds = Math.max(0, flashSeconds - seconds);
		slowSeconds = Math.max(0, slowSeconds - seconds);
		frozenSeconds = Math.max(0, frozenSeconds - seconds);
		if (frozenSeconds == 0)
			move(hero, slowSeconds > 0 ? seconds * speedShare : seconds);
	}

	/**
	 * Makes everything this does take longer, down to the given share of its speed. A weaker slowing
	 * doesn't replace a stronger one. Bosses are slowed only a little.
	 */
	void slow(double share, double seconds) {
		double possible = kind == EnemyKind.BOSS ? Math.max(share, BOSS_SPEED_SHARE) : share;
		if (slowSeconds > 0 && possible > speedShare)
			return;
		speedShare = possible;
		slowSeconds = seconds;
	}

	/** Stops this altogether for a while. Bosses can't be frozen. */
	void freeze(double seconds) {
		if (kind != EnemyKind.BOSS)
			frozenSeconds = Math.max(frozenSeconds, seconds);
	}

	/** True while slowed or frozen. */
	public boolean isCold() {
		return slowSeconds > 0 || frozenSeconds > 0;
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
