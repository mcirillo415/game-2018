package com.d3games.engine.menu;

import java.util.List;

import com.d3games.engine.battle.Combo;
import com.d3games.engine.battle.Move;

/** A menu for building a combo, so the UI can show the picks and what they would do. */
public interface ComboPreview {
	List<Move> getPicks();

	/** The combo as it stands, or null while too little is picked to tell. */
	Combo getCombo();
}
