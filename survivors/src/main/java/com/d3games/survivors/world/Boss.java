package com.d3games.survivors.world;

import java.util.function.Consumer;

/**
 * A huge enemy that comes alone at set times. Every few seconds it dashes at the hero or, from the
 * second boss on, takes turns between that and calling runners to its side.
 */
public class Boss extends Enemy {
	private static final String[] TITLES = { "The Ram", "The Broodmother", "The Warlord", "The Horde King" };
	public static final int COUNT = TITLES.length;

	private static final double DASH_DISTANCE = 330;
	private static final double FIRST_REST_SECONDS = 4;
	/** How much sooner each boss acts again than the one before. */
	private static final double REST_SHORTER_BY = 0.6;

	private final int number;
	private final Consumer<Boss> callRunners;
	private final Dash dash = new Dash(0.8, 0.8, 360);
	private double restSecondsLeft;
	private boolean callsNext;

	/**
	 * @param number which boss this is, from 1 to COUNT
	 * @param callRunners called when it wants runners at its side
	 */
	Boss(int number, double speed, int health, Consumer<Boss> callRunners) {
		super(EnemyKind.BOSS, 0, 0, speed, health);
		this.number = number;
		this.callRunners = callRunners;
		restSecondsLeft = getRestSeconds();
	}

	private double getRestSeconds() {
		return FIRST_REST_SECONDS - REST_SHORTER_BY * (number - 1);
	}

	@Override
	void move(Body hero, double seconds) {
		if (dash.update(this, hero, seconds))
			return;
		super.move(hero, seconds);
		restSecondsLeft -= seconds;
		if (restSecondsLeft > 0 || distanceTo(hero) > DASH_DISTANCE)
			return;
		if (callsNext)
			callRunners.accept(this);
		else
			dash.start();
		callsNext = !callsNext && number > 1;
		restSecondsLeft = getRestSeconds();
	}

	@Override
	public boolean isWindingUp() {
		return dash.isWindingUp();
	}

	public int getNumber() {
		return number;
	}

	public String getTitle() {
		return TITLES[number - 1];
	}

	boolean isLast() {
		return number == COUNT;
	}
}
