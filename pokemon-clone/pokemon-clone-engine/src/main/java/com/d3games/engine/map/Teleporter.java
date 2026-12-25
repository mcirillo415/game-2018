package com.d3games.engine.map;

import com.d3games.engine.GameManager;
import com.d3games.engine.InvalidMoveException;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.sound.SoundPlayer;

/**
 * A pad that sends whoever steps on it to another tile, in this room or any other. Point two at each
 * other for a two-way link: arriving on a pad doesn't set it off, only stepping onto one does.
 */
public class Teleporter extends Space {
	private final int targetMap;
	private final int targetX;
	private final int targetY;

	public Teleporter(int targetMap, int targetX, int targetY) {
		this.targetMap = targetMap;
		this.targetX = targetX;
		this.targetY = targetY;
	}

	public Unit getTarget() {
		return GameManager.getInstance().get(targetMap).get(targetX, targetY);
	}

	@Override
	public Unit approach() {
		super.approach();
		Unit target = getTarget();
		if (target == null || target.hasCharacter())
			throw new InvalidMoveException("Something is blocking the other side.");
		SoundPlayer.play(SoundEffect.TELEPORT);
		return target;
	}

	@Override
	public String prompt() {
		return hasCharacter() ? super.prompt() : "It's a glowing pad. It hums softly...";
	}
}
