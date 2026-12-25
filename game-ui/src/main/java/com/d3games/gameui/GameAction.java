package com.d3games.gameui;

import com.d3games.toolkit.input.BindableAction;

/** Everything a key can do; keybindings.properties can override the default keys given here. */
public enum GameAction implements BindableAction {
	MOVE_UP("move.up", "UP"),
	MOVE_DOWN("move.down", "DOWN"),
	MOVE_LEFT("move.left", "LEFT"),
	MOVE_RIGHT("move.right", "RIGHT"),
	CONFIRM("confirm", "SPACE"),
	MENU("menu", "P"),
	RUN("run", "SHIFT"),
	BIKE("bike", "C"),
	BATTLE("battle", "B");

	private final String configName;
	private final String defaultKey;

	GameAction(String configName, String defaultKey) {
		this.configName = configName;
		this.defaultKey = defaultKey;
	}

	@Override
	public String getConfigName() {
		return configName;
	}

	@Override
	public String getDefaultKey() {
		return defaultKey;
	}
}
