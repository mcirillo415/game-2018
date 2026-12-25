package com.d3games.engine.menu;

import java.util.List;

import com.d3games.engine.battle.Combo;
import com.d3games.engine.battle.Move;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;

/** Shows a finished combo and waits for the go-ahead. Going back takes back the last pick. */
public class ComboConfirmMenu extends Menu implements ComboPreview {
	private final ComboMenu picker;

	ComboConfirmMenu(ComboMenu picker) {
		super("COMBO");
		this.picker = picker;
		setParentMenu(picker);
		add("Go!", new ComboAttack(picker.getPicks()));
		add("Start over", () -> {
			picker.clear();
			return MenuResult.open(picker);
		});
	}

	@Override
	public Menu back() {
		picker.undo();
		return picker;
	}

	@Override
	public List<Move> getPicks() {
		return picker.getPicks();
	}

	@Override
	public Combo getCombo() {
		return picker.getCombo();
	}
}
