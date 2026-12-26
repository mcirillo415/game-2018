package com.d3games.survivors.world;

public enum ProjectileKind {
	BOLT(5, 420, 1.2),
	SPEAR(8, 520, 1.1),
	FIREBALL(8, 260, 1.8),
	BOOMERANG(11, 480, 4);

	private final double radius;
	private final double speed;
	private final double lifeSeconds;

	ProjectileKind(double radius, double speed, double lifeSeconds) {
		this.radius = radius;
		this.speed = speed;
		this.lifeSeconds = lifeSeconds;
	}

	double getRadius() {
		return radius;
	}

	double getSpeed() {
		return speed;
	}

	double getLifeSeconds() {
		return lifeSeconds;
	}
}
