package com.d3games.engine.menu;

import java.util.Arrays;
import java.util.List;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Party;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;

/** The storage box: moves creatures between the party and storage. */
public class StorageMenu extends Menu {

	public StorageMenu() {
		super("STORAGE");
		add("Deposit", () -> MenuResult.open(new StorageListMenu(this, true)));
		add("Withdraw", () -> GameManager.getInstance().getStorage().isEmpty()
				? MenuResult.message("Nobody is in storage.")
				: MenuResult.open(new StorageListMenu(this, false)));
		add("Exit", MenuResult::close);
	}

	@Override
	public List<String> getDisplayNames() {
		GameManager game = GameManager.getInstance();
		return Arrays.asList("Deposit (party " + game.getParty().getMembers().size() + "/" + Party.MAX_SIZE + ")",
				"Withdraw (" + game.getStorage().size() + " stored)", "Exit");
	}
}
