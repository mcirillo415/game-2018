package com.d3games.survivors.ui;

import java.util.Arrays;
import java.util.List;

import com.d3games.survivors.world.WorldEvent;
import com.d3games.toolkit.sound.Note;
import com.d3games.toolkit.sound.Sound;

public enum SurvivorsSound implements Sound {
	SHOT(new Note(700, 20)),
	THROW(new Note(420, 25), new Note(520, 25)),
	EXPLOSION(new Note(110, 50), new Note(75, 90)),
	SWING(new Note(320, 20), new Note(250, 30)),
	KILL(new Note(220, 30), new Note(140, 40)),
	GEM(new Note(988, 25), new Note(1319, 35)),
	LEVEL_UP(new Note(523, 70), new Note(659, 70), new Note(784, 70), new Note(1047, 120)),
	PICKUP(new Note(587, 50), new Note(880, 90)),
	BOSS(new Note(147, 160), new Note(139, 160), new Note(131, 320)),
	WIN(new Note(523, 120), new Note(659, 120), new Note(784, 120), new Note(1047, 360)),
	MENU_MOVE(new Note(220, 30)),
	HURT(new Note(180, 60), new Note(120, 80)),
	GAME_OVER(new Note(392, 120), new Note(330, 120), new Note(262, 120), new Note(196, 220));

	private final List<Note> notes;

	SurvivorsSound(Note... notes) {
		this.notes = Arrays.asList(notes);
	}

	@Override
	public List<Note> getNotes() {
		return notes;
	}

	static SurvivorsSound of(WorldEvent event) {
		switch (event) {
		case BOLT_SHOT:
			return SHOT;
		case SPEAR_THROWN:
		case FIREBALL_THROWN:
			return THROW;
		case EXPLOSION:
			return EXPLOSION;
		case SWORD_SWUNG:
			return SWING;
		case ENEMY_KILLED:
			return KILL;
		case GEM_COLLECTED:
			return GEM;
		case PICKUP_COLLECTED:
			return PICKUP;
		case BOSS_APPEARED:
			return BOSS;
		case WON:
			return WIN;
		case LEVEL_REACHED:
			return LEVEL_UP;
		case HERO_HURT:
			return HURT;
		case HERO_DIED:
			return GAME_OVER;
		default:
			throw new IllegalArgumentException("No sound for " + event);
		}
	}
}
