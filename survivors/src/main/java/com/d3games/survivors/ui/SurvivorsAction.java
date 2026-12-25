package com.d3games.survivors.ui;

import com.d3games.toolkit.input.BindableAction;

/** Everything a key can do, with its default keys. */
public enum SurvivorsAction implements BindableAction {
	MOVE_UP("move.up", "UP,W"),
	MOVE_DOWN("move.down", "DOWN,S"),
	MOVE_LEFT("move.left", "LEFT,A"),
	MOVE_RIGHT("move.right", "RIGHT,D"),
	PAUSE("pause", "P,ESCAPE"),
	CONFIRM("confirm", "SPACE,ENTER");

	private final String configName;
	private final String defaultKey;

	SurvivorsAction(String configName, String defaultKey) {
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
