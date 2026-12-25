package com.d3games.survivors.ui;

import java.util.Arrays;
import java.util.List;

import com.d3games.survivors.world.WorldEvent;
import com.d3games.toolkit.sound.Note;
import com.d3games.toolkit.sound.Sound;

public enum SurvivorsSound implements Sound {
	SHOT(new Note(700, 20)),
	KILL(new Note(220, 30), new Note(140, 40)),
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
		case SHOT_FIRED:
			return SHOT;
		case ENEMY_KILLED:
			return KILL;
		case HERO_HURT:
			return HURT;
		case HERO_DIED:
			return GAME_OVER;
		default:
			throw new IllegalArgumentException("No sound for " + event);
		}
	}
}
