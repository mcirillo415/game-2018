package com.d3games.survivors.world;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Blades that circle the hero, cutting whatever they pass through. */
class Blades extends Weapon {
	static final double ORBIT_RADIUS = 72;
	static final double OUTER_ORBIT_RADIUS = 125;
	/** How long before the blades can cut the same enemy again. */
	static final double RECUT_SECONDS = 0.35;

	private final List<Blade> blades = new ArrayList<>();
	private final Map<Enemy, Double> secondsToRecut = new IdentityHashMap<>();
	private double angle;

	@Override
	void update(World world, double seconds) {
		Hero hero = world.getHero();
		double hurried = seconds * hero.getAttackSpeed();
		angle += (getLevel() >= 5 ? 4 : 2.8) * hurried;
		secondsToRecut.replaceAll((enemy, left) -> left - hurried);
		secondsToRecut.values().removeIf(left -> left <= 0);
		while (blades.size() < getCount() * (isLegendary() ? 2 : 1))
			blades.add(new Blade(hero.getX(), hero.getY()));
		for (int i = 0; i < blades.size(); i++) {
			Blade blade = blades.get(i);
			boolean outer = i >= getCount(); // these go round the other way
			double at = (outer ? -angle : angle) + i * 2 * Math.PI / getCount();
			double orbit = outer ? OUTER_ORBIT_RADIUS : ORBIT_RADIUS;
			blade.rememberPosition();
			blade.moveBy(hero.getX() + Math.cos(at) * orbit - blade.getX(),
					hero.getY() + Math.sin(at) * orbit - blade.getY());
			world.forEachEnemyWithin(blade.getX(), blade.getY(), blade.getRadius(), enemy -> {
				if (secondsToRecut.putIfAbsent(enemy, RECUT_SECONDS) == null)
					world.strike(enemy, getDamage() * getPower(hero));
			});
		}
	}

	List<Blade> getBlades() {
		return blades;
	}

	private int getCount() {
		return getLevel() >= 5 ? 5 : getLevel() >= 4 ? 4 : getLevel() >= 2 ? 3 : 2;
	}

	private double getDamage() {
		return getLevel() >= 3 ? 27 : 18;
	}

	@Override
	boolean attack(World world) {
		return false; // always at work instead; see update
	}

	@Override
	double getSecondsPerAttack() {
		return 0;
	}
}
