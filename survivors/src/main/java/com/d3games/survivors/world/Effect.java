package com.d3games.survivors.world;

/** Something to be seen for a moment, such as an explosion. By then it has already done its damage. */
public class Effect {
	public enum Kind {
		SWING, BLAST, PULSE, LIGHTNING
	}

	private static final double SWING_SECONDS = 0.18;
	private static final double BLAST_SECONDS = 0.3;

	private final Kind kind;
	private final double x;
	private final double y;
	private final double angle;
	private final double arc;
	private final double radius;
	private final double totalSeconds;
	private double secondsLeft;

	private Effect(Kind kind, double x, double y, double angle, double arc, double radius, double seconds) {
		this.kind = kind;
		this.x = x;
		this.y = y;
		this.angle = angle;
		this.arc = arc;
		this.radius = radius;
		totalSeconds = seconds;
		secondsLeft = seconds;
	}

	static Effect swing(Body hero, double angle, double arc, double reach) {
		return new Effect(Kind.SWING, hero.getX(), hero.getY(), angle, arc, reach, SWING_SECONDS);
	}

	static Effect blast(double x, double y, double radius) {
		return new Effect(Kind.BLAST, x, y, 0, 2 * Math.PI, radius, BLAST_SECONDS);
	}

	static Effect pulse(Body hero, double radius) {
		return new Effect(Kind.PULSE, hero.getX(), hero.getY(), 0, 2 * Math.PI, radius, BLAST_SECONDS);
	}

	/** Its radius is its length, along its angle. */
	static Effect lightning(Body from, Body to) {
		return new Effect(Kind.LIGHTNING, from.getX(), from.getY(), from.angleTo(to), 0, from.distanceTo(to),
				SWING_SECONDS);
	}

	/** False once it is over. */
	boolean update(double seconds) {
		secondsLeft -= seconds;
		return secondsLeft > 0;
	}

	public Kind getKind() {
		return kind;
	}

	public double getX() {
		return x;
	}

	public double getY() {
		return y;
	}

	/** The middle of the arc, in radians clockwise from the right. */
	public double getAngle() {
		return angle;
	}

	public double getArc() {
		return arc;
	}

	public double getRadius() {
		return radius;
	}

	/** From 0 when it starts to 1 when it is over. */
	public double getProgress() {
		return 1 - Math.max(0, secondsLeft) / totalSeconds;
	}
}
