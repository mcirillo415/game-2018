package com.d3games.survivors.world;

/** Something round that moves about the world. Positions are in pixels, y pointing down. */
public abstract class Body {
	private final double radius;
	private double x;
	private double y;
	private double previousX;
	private double previousY;
	/** Which cell of the {@link SpatialGrid} this was last put in. */
	int cellX;
	int cellY;

	Body(double x, double y, double radius) {
		this.radius = radius;
		placeAt(x, y);
	}

	/** Puts this somewhere without it seeming to have travelled there. */
	final void placeAt(double x, double y) {
		this.x = x;
		this.y = y;
		previousX = x;
		previousY = y;
	}

	/** Call at the start of each step, so drawing can blend between the last step and this one. */
	final void rememberPosition() {
		previousX = x;
		previousY = y;
	}

	final void moveBy(double dx, double dy) {
		x += dx;
		y += dy;
	}

	public double getX() {
		return x;
	}

	public double getY() {
		return y;
	}

	public double getRadius() {
		return radius;
	}

	/** Where to draw this, part way (0 to 1) from its position a step ago to its current one. */
	public double getDrawX(double progress) {
		return previousX + (x - previousX) * progress;
	}

	public double getDrawY(double progress) {
		return previousY + (y - previousY) * progress;
	}

	double distanceTo(Body other) {
		return Math.hypot(other.x - x, other.y - y);
	}

	/** The direction of something from here, in radians clockwise from the right. */
	double angleTo(Body other) {
		return Math.atan2(other.y - y, other.x - x);
	}

	boolean touches(Body other) {
		return distanceTo(other) < radius + other.radius;
	}
}
