package com.d3games.toolkit.sound;

import java.util.List;

/** A short tune of notes, for {@link SoundPlayer}. A game typically lists its sounds as an enum. */
public interface Sound {

	List<Note> getNotes();

}
