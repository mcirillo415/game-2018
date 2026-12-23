package com.d3games.engine.menu;

import com.d3games.engine.battle.Move;

/** A menu listing moves, so the UI can show the details of the one under the cursor. */
public interface MovePreview {
	Move getSelectedMove();
}
