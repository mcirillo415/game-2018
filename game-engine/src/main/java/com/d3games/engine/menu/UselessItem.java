package com.d3games.engine.menu;

import org.apache.commons.lang3.StringUtils;

import com.d3games.toolkit.menu.MenuItem;
import com.d3games.toolkit.menu.MenuResult;


public class UselessItem implements MenuItem {
	private String description;

	public UselessItem() {

	}

	public UselessItem(String description) {
		this.description = description;
	}

	@Override
	public MenuResult trigger() {
		return MenuResult.message(StringUtils.defaultString(description, "Not sure what this is..."));
	}

}
