package com.d3games.engine.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Combo;
import com.d3games.engine.battle.Move;
import com.d3games.engine.battle.Moves;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;
import com.d3games.toolkit.sound.SoundPlayer;

/** Where a combo is put together, one move at a time. The third pick leads to {@link ComboConfirmMenu}. */
public class ComboMenu extends Menu implements MovePreview, ComboPreview {
	private final List<Move> choices;
	private final List<Move> picks = new ArrayList<Move>();

	public ComboMenu(Combatant attacker) {
		super("COMBO");
		choices = new ArrayList<Move>(attacker.getMoves());
		choices.add(Moves.GUARD);
		for (Move move : choices)
			add(move.getName(), () -> pick(move));
	}

	/** Opens ready to use the creature's last combo again, or empty if it can't be repeated. */
	static Menu openFor(Combatant attacker) {
		ComboMenu menu = new ComboMenu(attacker);
		if (attacker.getLastCombo().isEmpty() || !menu.choices.containsAll(attacker.getLastCombo()))
			return menu;
		menu.picks.addAll(attacker.getLastCombo());
		return new ComboConfirmMenu(menu);
	}

	private MenuResult pick(Move move) {
		picks.add(move);
		if (picks.size() == Combo.SIZE)
			return MenuResult.open(new ComboConfirmMenu(this));
		SoundPlayer.play(SoundEffect.MENU_SELECT);
		return MenuResult.none();
	}

	/** Takes back the last pick; false if there is none. */
	public boolean undo() {
		if (picks.isEmpty())
			return false;
		picks.remove(picks.size() - 1);
		return true;
	}

	void clear() {
		picks.clear();
	}

	@Override
	public List<Move> getPicks() {
		return Collections.unmodifiableList(picks);
	}

	@Override
	public Move getSelectedMove() {
		return choices.get(getSelectedIndex());
	}

	/** With two moves picked, what the one under the cursor would complete; null before that. */
	@Override
	public Combo getCombo() {
		if (picks.size() < Combo.SIZE - 1)
			return null;
		List<Move> moves = new ArrayList<Move>(picks);
		if (moves.size() < Combo.SIZE)
			moves.add(getSelectedMove());
		return comboOf(moves);
	}

	private static Combo comboOf(List<Move> moves) {
		Battle battle = GameManager.getInstance().getBattle();
		return battle != null ? battle.combine(moves) : new Combo(moves);
	}
}
