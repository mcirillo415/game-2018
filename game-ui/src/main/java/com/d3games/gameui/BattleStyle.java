package com.d3games.gameui;

import java.awt.Color;

import com.d3games.engine.battle.ElementType;
import com.d3games.engine.battle.StatusEffect;

/** Colors and short labels for this game's element types and status conditions. */
final class BattleStyle {

	private BattleStyle() {
	}

	static Color elementColor(ElementType type) {
		switch (type) {
		case FIRE:
			return new Color(222, 92, 52);
		case WATER:
			return new Color(56, 128, 226);
		case ICE:
			return new Color(86, 186, 206);
		default:
			return new Color(126, 128, 140);
		}
	}

	static Color statusColor(StatusEffect status) {
		switch (status) {
		case POISON:
			return new Color(150, 70, 190);
		case BURN:
			return new Color(226, 96, 40);
		case PARALYSIS:
			return new Color(206, 170, 30);
		default:
			return new Color(126, 128, 140);
		}
	}

	static String statusLabel(StatusEffect status) {
		switch (status) {
		case POISON:
			return "PSN";
		case BURN:
			return "BRN";
		case PARALYSIS:
			return "PAR";
		default:
			return "";
		}
	}
}
