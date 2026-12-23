package com.d3games.engine.menu;

import java.util.ArrayList;
import java.util.List;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;

/** The creatures that can be put into storage, or taken out of it. Reopens itself after each one. */
public class StorageListMenu extends Menu {
	private final StorageMenu storageMenu;
	private final boolean depositing;

	StorageListMenu(StorageMenu storageMenu, boolean depositing) {
		super(depositing ? "DEPOSIT" : "WITHDRAW");
		this.storageMenu = storageMenu;
		this.depositing = depositing;
		setParentMenu(storageMenu);
		GameManager game = GameManager.getInstance();
		List<Combatant> listed = new ArrayList<Combatant>(
				depositing ? game.getParty().getMembers() : game.getStorage());
		for (Combatant creature : listed)
			add(PartyMenu.labelFor(creature), () -> depositing ? deposit(creature) : withdraw(creature));
	}

	private MenuResult deposit(Combatant creature) {
		GameManager game = GameManager.getInstance();
		if (creature.getName().equals(GameManager.PLAYER_NAME))
			return MenuResult.message("You can't put yourself in storage!");
		if (!game.getParty().canRemove(creature))
			return MenuResult.message("You need someone in your party who can still battle!");
		game.getParty().remove(creature);
		game.getStorage().add(creature);
		return reopen();
	}

	private MenuResult withdraw(Combatant creature) {
		GameManager game = GameManager.getInstance();
		if (game.getParty().isFull())
			return MenuResult.message("Your party is full! It can only hold " + Party.MAX_SIZE + ".");
		game.getStorage().remove(creature);
		game.getParty().add(creature);
		return reopen();
	}

	private MenuResult reopen() {
		boolean emptied = !depositing && GameManager.getInstance().getStorage().isEmpty();
		return MenuResult.open(emptied ? storageMenu : new StorageListMenu(storageMenu, depositing));
	}
}
