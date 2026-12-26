package com.d3games.survivors.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Random;
import java.util.function.Consumer;

/**
 * One run of the game: the hero and their weapons, the horde, what is flying through the air and the
 * gems on the ground, on a plain without edges.
 * Knows nothing about drawing or keys. Call {@link #update} in even steps.
 */
public class World {
	public static final int MAX_ENEMIES = 500;
	/** How far from the hero enemies appear: just out of sight, so more than half the view's diagonal. */
	public static final double SPAWN_DISTANCE = 555;
	/** Enemies left farther behind than this come back in from a new side. */
	static final double LOST_DISTANCE = 700;

	private static final double FIRST_SPAWNS_PER_SECOND = 1;
	/** How many more enemies appear each second, for every second survived. */
	private static final double SPAWN_GROWTH = 0.035;

	/**
	 * New enemies get tougher as time goes on, slowly at first and then faster, so that even a hero
	 * with every upgrade is overrun in the end.
	 */
	static final int FIRST_HEALTH = 20;
	private static final double HEALTH_GROWTH = 0.1;
	private static final double HEALTH_GROWTH_SQUARED = 0.0005;

	/** A boss comes each time this much has passed, until there are no more. Beating the last one wins. */
	public static final double SECONDS_BETWEEN_BOSSES = 150;
	private static final int RUNNERS_PER_CALL = 6;

	/**
	 * Pickups drop by the clock, from the first enemy beaten once one is due. If each enemy had a
	 * chance to drop one, a strong hero could live off the food.
	 */
	private static final double MIN_SECONDS_PER_PICKUP = 16;
	private static final double MAX_SECONDS_PER_PICKUP = 28;
	static final int FOOD_HEALTH = 30;
	/** A bomb reaches as far as can be seen. */
	private static final double BOMB_RADIUS = 500;
	private static final double BOMB_SHARE_OF_BOSS = 0.1;

	/** Past this many gems, new ones are added to the value of one already lying there. */
	static final int MAX_GEMS = 300;
	private static final int CHOICES_PER_LEVEL = 3;

	/** Coins go by time and bosses, not by enemies beaten, so that a bigger horde isn't worth more. */
	static final int SECONDS_PER_COIN = 6;
	static final int COINS_PER_BOSS = 20;
	static final int COINS_FOR_WINNING = 100;
	/** With more weapons to find than this, each run ends up with a different set. */
	public static final int MAX_WEAPONS = 4;
	private static final int FIRST_LEVEL_EXPERIENCE = 5;
	private static final int EXPERIENCE_GROWTH_PER_LEVEL = 3;

	private final Random random;
	private final Consumer<WorldEvent> listener;
	private final Hero hero = new Hero();
	private final List<Enemy> enemies = new ArrayList<>();
	private final List<Projectile> projectiles = new ArrayList<>();
	private final List<Effect> effects = new ArrayList<>();
	private final List<Gem> gems = new ArrayList<>();
	private final List<Pickup> pickups = new ArrayList<>();
	/** Enemies called by others this step, who join once everyone has moved. */
	private final List<Enemy> arrivals = new ArrayList<>();
	private final Map<Upgrade, Weapon> weapons = new EnumMap<>(Upgrade.class);
	private final Map<Upgrade, Integer> picks = new EnumMap<>(Upgrade.class);
	private final SpatialGrid<Enemy> grid = new SpatialGrid<>(48);

	private double secondsSurvived;
	private double spawnsDue;
	private int bossesSoFar;
	private double secondsToNextPickup = MIN_SECONDS_PER_PICKUP;
	private int treasuresToOpen;
	private boolean openingTreasure;
	private int bossesBeaten;
	private boolean won;
	private int kills;
	private int level = 1;
	private int experience;
	private List<Upgrade> choices = Collections.emptyList();

	public World(Random random, Consumer<WorldEvent> listener) {
		this(random, listener, Upgrade.BOLTS);
	}

	/** @param bought the level of each permanent upgrade the hero starts with */
	public World(Random random, Consumer<WorldEvent> listener, Map<PermanentUpgrade, Integer> bought) {
		this(random, listener);
		bought.forEach((upgrade, level) -> upgrade.apply(hero, level));
	}

	World(Random random, Consumer<WorldEvent> listener, Upgrade firstWeapon) {
		this.random = random;
		this.listener = listener;
		take(firstWeapon);
	}

	/**
	 * Moves everything on by one step, the hero towards the given direction. Does nothing once the
	 * run is over, or while there is an upgrade to choose.
	 */
	public void update(double seconds, double directionX, double directionY) {
		if (isOver() || isChoosing())
			return;
		secondsSurvived += seconds;
		hero.rememberPosition();
		hero.walk(directionX, directionY, seconds);
		spawnDueEnemies(seconds);
		if (bossesSoFar < Boss.COUNT && secondsSurvived >= (bossesSoFar + 1) * SECONDS_BETWEEN_BOSSES)
			bringBoss(bossesSoFar + 1);
		moveEnemies(seconds);
		fight(seconds);
		touchHero();
		secondsToNextPickup -= seconds;
		collectPickups();
		collectGems(seconds);
	}

	private void spawnDueEnemies(double seconds) {
		spawnsDue += (FIRST_SPAWNS_PER_SECOND + SPAWN_GROWTH * secondsSurvived) * seconds;
		for (; spawnsDue >= 1; spawnsDue--)
			if (enemies.size() < MAX_ENEMIES)
				spawnEnemy(secondsSurvived);
	}

	/** Adds enemies of every kind until there are this many, to try the game with a full horde. */
	public void fillTo(int count) {
		while (enemies.size() < count)
			spawnEnemy(Double.MAX_VALUE);
	}

	/** Adds one enemy, of any kind that has started to appear by the given second. */
	private void spawnEnemy(double second) {
		EnemyKind kind = pickKind(second);
		double speed = kind.getMinSpeed() + random.nextDouble() * (kind.getMaxSpeed() - kind.getMinSpeed());
		Enemy enemy = Enemy.create(kind, speed, (int) Math.round(gruntHealth() * kind.getHealthFactor()));
		placeOutOfSight(enemy);
		enemies.add(enemy);
	}

	private EnemyKind pickKind(double second) {
		int total = 0;
		for (EnemyKind kind : EnemyKind.values())
			if (kind.getFirstSecond() <= second)
				total += kind.getWeight();
		int pick = random.nextInt(total);
		for (EnemyKind kind : EnemyKind.values()) {
			if (kind.getFirstSecond() > second)
				continue;
			pick -= kind.getWeight();
			if (pick < 0)
				return kind;
		}
		throw new AssertionError("The weights add up to more than their total");
	}

	private double gruntHealth() {
		return FIRST_HEALTH + HEALTH_GROWTH * secondsSurvived
				+ HEALTH_GROWTH_SQUARED * secondsSurvived * secondsSurvived;
	}

	void bringBoss(int number) {
		bossesSoFar = number;
		EnemyKind kind = EnemyKind.BOSS;
		Boss boss = new Boss(number, kind.getMaxSpeed(), (int) Math.round(gruntHealth() * kind.getHealthFactor()),
				this::callRunners);
		placeOutOfSight(boss);
		enemies.add(boss);
		report(WorldEvent.BOSS_APPEARED);
	}

	private void callRunners(Boss boss) {
		EnemyKind kind = EnemyKind.RUNNER;
		for (int i = 0; i < RUNNERS_PER_CALL; i++) {
			double angle = i * 2 * Math.PI / RUNNERS_PER_CALL;
			double distance = boss.getRadius() + kind.getRadius();
			Enemy runner = Enemy.create(kind, kind.getMaxSpeed(),
					(int) Math.round(gruntHealth() * kind.getHealthFactor()));
			runner.placeAt(boss.getX() + Math.cos(angle) * distance, boss.getY() + Math.sin(angle) * distance);
			arrivals.add(runner);
		}
	}

	private void placeOutOfSight(Enemy enemy) {
		double angle = random.nextDouble() * 2 * Math.PI;
		enemy.placeAt(hero.getX() + Math.cos(angle) * SPAWN_DISTANCE, hero.getY() + Math.sin(angle) * SPAWN_DISTANCE);
	}

	private void moveEnemies(double seconds) {
		for (Enemy enemy : enemies) {
			enemy.rememberPosition();
			enemy.update(hero, seconds);
			if (enemy.distanceTo(hero) > LOST_DISTANCE)
				placeOutOfSight(enemy);
		}
		enemies.addAll(arrivals);
		arrivals.clear();
		grid.rebuild(enemies);
		for (Enemy enemy : enemies)
			grid.forEachNear(enemy.getX(), enemy.getY(), enemy.getRadius() + EnemyKind.BIGGEST_RADIUS,
					other -> pushAway(enemy, other));
		grid.rebuild(enemies);
	}

	/**
	 * Moves an enemy a little out of another it overlaps, so the horde spreads out around the hero.
	 * Bigger ones give way less.
	 */
	private void pushAway(Enemy enemy, Enemy other) {
		if (enemy == other || !enemy.touches(other))
			return;
		double distance = enemy.distanceTo(other);
		if (distance == 0) {
			double angle = random.nextDouble() * 2 * Math.PI;
			enemy.moveBy(Math.cos(angle), Math.sin(angle));
			return;
		}
		double share = other.getRadius() / (enemy.getRadius() + other.getRadius());
		double push = (enemy.getRadius() + other.getRadius() - distance) * 0.5 * share / distance;
		enemy.moveBy((enemy.getX() - other.getX()) * push, (enemy.getY() - other.getY()) * push);
	}

	private void fight(double seconds) {
		effects.removeIf(effect -> !effect.update(seconds));
		for (Weapon weapon : weapons.values())
			weapon.update(this, seconds);
		for (Projectile projectile : projectiles)
			projectile.update(this, seconds);
		projectiles.removeIf(Projectile::isSpent);
		enemies.removeIf(enemy -> !enemy.isAlive());
	}

	// ---------------------------------------------------------------- what weapons can do

	/** The enemy nearest to the hero, or null if none is within range. */
	Enemy nearestEnemy(double range) {
		Enemy nearest = null;
		double nearestDistance = range;
		for (Enemy enemy : enemies) {
			double distance = enemy.distanceTo(hero);
			if (enemy.isAlive() && distance <= nearestDistance) {
				nearest = enemy;
				nearestDistance = distance;
			}
		}
		return nearest;
	}

	/** Visits every living enemy that a circle touches. */
	void forEachEnemyWithin(double x, double y, double radius, Consumer<Enemy> visitor) {
		grid.forEachNear(x, y, radius + EnemyKind.BIGGEST_RADIUS, enemy -> {
			if (enemy.isAlive() && Math.hypot(enemy.getX() - x, enemy.getY() - y) < radius + enemy.getRadius())
				visitor.accept(enemy);
		});
	}

	void launch(Projectile projectile) {
		projectiles.add(projectile);
		switch (projectile.getKind()) {
		case BOLT:
			report(WorldEvent.BOLT_SHOT);
			break;
		case SPEAR:
			report(WorldEvent.SPEAR_THROWN);
			break;
		case FIREBALL:
			report(WorldEvent.FIREBALL_THROWN);
			break;
		}
	}

	void explode(double x, double y, double radius, double damage) {
		forEachEnemyWithin(x, y, radius, enemy -> strike(enemy, damage));
		show(Effect.blast(x, y, radius));
		report(WorldEvent.EXPLOSION);
	}

	void strike(Enemy enemy, double damage) {
		enemy.hit(damage);
		if (!enemy.isAlive()) {
			kills++;
			report(WorldEvent.ENEMY_KILLED);
			if (enemy instanceof Boss)
				beatBoss((Boss) enemy);
			else
				dropPickupIfDue(enemy);
			dropGem(enemy);
		}
	}

	private void beatBoss(Boss boss) {
		bossesBeaten++;
		if (boss.isLast()) {
			won = true;
			report(WorldEvent.WON);
		} else {
			pickups.add(new Pickup(Pickup.Kind.CHEST, boss.getX(), boss.getY()));
		}
	}

	private void dropPickupIfDue(Enemy enemy) {
		if (secondsToNextPickup > 0)
			return;
		pickups.add(new Pickup(pickPickup(), enemy.getX(), enemy.getY()));
		secondsToNextPickup = MIN_SECONDS_PER_PICKUP
				+ random.nextDouble() * (MAX_SECONDS_PER_PICKUP - MIN_SECONDS_PER_PICKUP);
	}

	private Pickup.Kind pickPickup() {
		List<Pickup.Kind> tickets = new ArrayList<>();
		for (Pickup.Kind kind : Pickup.Kind.values())
			tickets.addAll(Collections.nCopies(kind.getWeight(), kind));
		return tickets.get(random.nextInt(tickets.size()));
	}

	void show(Effect effect) {
		effects.add(effect);
	}

	void report(WorldEvent event) {
		listener.accept(event);
	}

	// ---------------------------------------------------------------- what happens to the hero

	/** Of everything touching the hero, the one that hurts most counts. */
	private void touchHero() {
		int worst = 0;
		for (Enemy enemy : enemies)
			if (enemy.touches(hero))
				worst = Math.max(worst, enemy.getKind().getTouchDamage());
		if (worst > 0 && hero.hurt(worst))
			listener.accept(hero.isAlive() ? WorldEvent.HERO_HURT : WorldEvent.HERO_DIED);
	}

	private void dropGem(Enemy enemy) {
		int value = enemy.getKind().getGemValue();
		if (gems.size() < MAX_GEMS)
			gems.add(new Gem(enemy.getX(), enemy.getY(), value));
		else
			gems.get(random.nextInt(gems.size())).addValue(value);
	}

	private void collectPickups() {
		if (isOver())
			return;
		List<Pickup> collected = new ArrayList<>();
		for (Pickup pickup : pickups)
			if (pickup.touches(hero) && (pickup.getKind() != Pickup.Kind.FOOD || hero.getHealth() < hero.getMaxHealth()))
				collected.add(pickup);
		pickups.removeAll(collected);
		for (Pickup pickup : collected) {
			report(WorldEvent.PICKUP_COLLECTED);
			use(pickup.getKind());
		}
	}

	private void use(Pickup.Kind kind) {
		switch (kind) {
		case FOOD:
			hero.heal(FOOD_HEALTH);
			break;
		case MAGNET:
			gems.forEach(Gem::pull);
			break;
		case BOMB:
			show(Effect.blast(hero.getX(), hero.getY(), BOMB_RADIUS));
			report(WorldEvent.EXPLOSION);
			forEachEnemyWithin(hero.getX(), hero.getY(), BOMB_RADIUS, enemy -> strike(enemy,
					enemy instanceof Boss ? enemy.getMaxHealth() * BOMB_SHARE_OF_BOSS : enemy.getMaxHealth()));
			enemies.removeIf(enemy -> !enemy.isAlive());
			break;
		case CHEST:
			treasuresToOpen++; // offered along with any new level, once the gems are in
			break;
		}
	}

	private void collectGems(double seconds) {
		if (isOver())
			return;
		for (Gem gem : gems) {
			gem.rememberPosition();
			gem.update(hero, seconds);
		}
		gems.removeIf(gem -> {
			if (!gem.touches(hero))
				return false;
			experience += gem.getValue();
			listener.accept(WorldEvent.GEM_COLLECTED);
			return true;
		});
		offerUpgradeIfDue();
	}

	private void offerUpgradeIfDue() {
		while (!isChoosing() && treasuresToOpen > 0) {
			treasuresToOpen--;
			openingTreasure = true;
			choices = pickChoices();
		}
		while (!isChoosing() && experience >= getExperienceNeeded()) {
			openingTreasure = false;
			experience -= getExperienceNeeded();
			level++;
			choices = pickChoices();
			listener.accept(WorldEvent.LEVEL_REACHED);
		}
	}

	/** A few different upgrades at random, or none if every one has been picked as often as it can be. */
	private List<Upgrade> pickChoices() {
		List<Upgrade> available = new ArrayList<>();
		for (Upgrade upgrade : Upgrade.values())
			if (getPicks(upgrade) < upgrade.getMaxPicks() && (!isNewWeapon(upgrade) || weapons.size() < MAX_WEAPONS))
				available.add(upgrade);
		Collections.shuffle(available, random);
		if (weapons.size() == 1) // make sure a second weapon can be had early on
			available.stream().filter(this::isNewWeapon).findFirst()
					.ifPresent(weapon -> Collections.swap(available, 0, available.indexOf(weapon)));
		return available.subList(0, Math.min(CHOICES_PER_LEVEL, available.size()));
	}

	private boolean isNewWeapon(Upgrade upgrade) {
		return upgrade.isWeapon() && !weapons.containsKey(upgrade);
	}

	/** Takes one of the {@link #getChoices() choices} and lets the world move again, unless another level is due. */
	public void choose(Upgrade upgrade) {
		if (!choices.contains(upgrade))
			throw new IllegalArgumentException(upgrade + " is not on offer");
		take(upgrade);
		choices = Collections.emptyList();
		offerUpgradeIfDue();
	}

	private void take(Upgrade upgrade) {
		picks.merge(upgrade, 1, Integer::sum);
		if (!upgrade.isWeapon())
			upgrade.apply(hero);
		else if (weapons.containsKey(upgrade))
			weapons.get(upgrade).levelUp();
		else
			weapons.put(upgrade, upgrade.createWeapon());
	}

	/** What the run has earned so far, to spend on permanent upgrades. */
	public int getCoins() {
		double coins = Math.floor(secondsSurvived / SECONDS_PER_COIN) + bossesBeaten * COINS_PER_BOSS
				+ (won ? COINS_FOR_WINNING : 0);
		return (int) Math.round(coins * hero.getCoinShare());
	}

	/** True while the world waits for the player to pick an upgrade. */
	public boolean isChoosing() {
		return !choices.isEmpty();
	}

	/** True if the upgrade to choose comes from a chest, not from a new level. */
	public boolean isOpeningTreasure() {
		return isChoosing() && openingTreasure;
	}

	public List<Upgrade> getChoices() {
		return Collections.unmodifiableList(choices);
	}

	/** How many times an upgrade has been picked in this run. */
	public int getPicks(Upgrade upgrade) {
		return picks.getOrDefault(upgrade, 0);
	}

	void add(Pickup pickup) {
		pickups.add(pickup);
	}

	void add(Gem gem) {
		gems.add(gem);
	}

	void add(Enemy enemy) {
		enemies.add(enemy);
	}

	public Hero getHero() {
		return hero;
	}

	public List<Enemy> getEnemies() {
		return Collections.unmodifiableList(enemies);
	}

	public List<Projectile> getProjectiles() {
		return Collections.unmodifiableList(projectiles);
	}

	public List<Effect> getEffects() {
		return Collections.unmodifiableList(effects);
	}

	/** The weapons the hero has, in no special order. {@link #getPicks} tells the level of each. */
	public Set<Upgrade> getWeapons() {
		return Collections.unmodifiableSet(weapons.keySet());
	}

	/** The blades circling the hero, if they have any. */
	public List<Blade> getBlades() {
		Blades blades = (Blades) weapons.get(Upgrade.BLADES);
		return blades == null ? Collections.emptyList() : Collections.unmodifiableList(blades.getBlades());
	}

	/** How far the hero's aura reaches, or 0 if they have none. */
	public double getAuraRadius() {
		Aura aura = (Aura) weapons.get(Upgrade.AURA);
		return aura == null ? 0 : aura.getRadius();
	}

	public List<Pickup> getPickups() {
		return Collections.unmodifiableList(pickups);
	}

	/** The boss to beat right now, or null. With two at once, the one that came first. */
	public Boss getBoss() {
		for (Enemy enemy : enemies)
			if (enemy instanceof Boss)
				return (Boss) enemy;
		return null;
	}

	public boolean isWon() {
		return won;
	}

	/** True once the hero has died or won. */
	public boolean isOver() {
		return won || !hero.isAlive();
	}

	public List<Gem> getGems() {
		return Collections.unmodifiableList(gems);
	}

	public int getLevel() {
		return level;
	}

	/** Experience gathered towards the next level. */
	public int getExperience() {
		return experience;
	}

	public int getExperienceNeeded() {
		return FIRST_LEVEL_EXPERIENCE + EXPERIENCE_GROWTH_PER_LEVEL * (level - 1);
	}

	public double getSecondsSurvived() {
		return secondsSurvived;
	}

	public int getKills() {
		return kills;
	}
}
