package com.d3games.survivors.world;

/** Experience dropped by a beaten enemy. Once the hero comes near, it flies to them. */
public class Gem extends Body {
	static final double RADIUS = 6;
	private static final double FLY_SPEED = 380;

	private int value;
	private boolean pulled;

	Gem(double x, double y, int value) {
		super(x, y, RADIUS);
		this.value = value;
	}

	void update(Hero hero, double seconds) {
		double distance = distanceTo(hero);
		if (distance <= hero.getPickupRange())
			pulled = true;
		if (!pulled || distance == 0)
			return;
		double step = Math.min(distance, FLY_SPEED * seconds) / distance;
		moveBy((hero.getX() - getX()) * step, (hero.getY() - getY()) * step);
	}

	/** Makes this fly to the hero from wherever it is. */
	void pull() {
		pulled = true;
	}

	void addValue(int extra) {
		value += extra;
	}

	public int getValue() {
		return value;
	}
}
