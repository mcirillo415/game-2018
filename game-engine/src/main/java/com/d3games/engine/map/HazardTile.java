package com.d3games.engine.map;

import com.d3games.engine.GameManager;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.sound.SoundPlayer;

/** Ground that hurts the whole party a little on every step, though never enough to make anyone faint. */
public class HazardTile extends Space {
	private final int damage;

	public HazardTile(int damage) {
		if (damage < 1)
			throw new IllegalArgumentException("A hazard must do some damage");
		this.damage = damage;
	}

	@Override
	public Unit approach() {
		Unit target = super.approach();
		boolean hurt = GameManager.getInstance().getParty().hurtAll(damage);
		SoundPlayer.play(SoundEffect.HURT);
		GameManager.getInstance().triggerMessage(hurt ? "Ouch! Your party lost " + damage + " HP."
				: "Your party can barely stand!");
		return target;
	}
}
