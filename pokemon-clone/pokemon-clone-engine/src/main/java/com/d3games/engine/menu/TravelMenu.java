package com.d3games.engine.menu;

import java.util.List;

import com.d3games.engine.GameManager;
import com.d3games.engine.item.Wallet;
import com.d3games.engine.map.TransitNPC;
import com.d3games.engine.map.Unit;
import com.d3games.engine.sound.SoundEffect;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;
import com.d3games.toolkit.sound.SoundPlayer;

/** Where a bus or train can go from here: the other stops the player has already been to. */
public class TravelMenu extends Menu {
	private final boolean hasDestinations;

	public TravelMenu(TransitNPC from) {
		super(from.getLine().getDisplayName().toUpperCase());
		List<TransitNPC> stops = TransitNPC.stopsOf(from.getLine());
		int here = stops.indexOf(from);
		boolean found = false;
		for (int i = 0; i < stops.size(); i++) {
			TransitNPC stop = stops.get(i);
			if (i == here || !GameManager.getInstance().isVisited(stop.getMap().getId()))
				continue;
			int fare = from.getLine().getFare(Math.abs(i - here));
			add(stop.getMap().getDisplayName() + " - " + fare, () -> ride(stop, fare));
			found = true;
		}
		hasDestinations = found;
		add("Exit", MenuResult::close);
	}

	public boolean hasDestinations() {
		return hasDestinations;
	}

	private static MenuResult ride(TransitNPC stop, int fare) {
		GameManager game = GameManager.getInstance();
		Wallet wallet = game.getWallet();
		if (wallet.getBalance() < fare)
			return MenuResult.message("You don't have enough Bones for that!");
		Unit arrival = stop.getArrival();
		if (arrival == null || arrival.hasCharacter())
			return MenuResult.message("That stop is closed right now.");
		wallet.spend(fare);
		stop.getMap().resetBoulders();
		game.getPlayer().setPos(arrival);
		SoundPlayer.play(SoundEffect.TRAVEL);
		game.triggerMessage("You paid " + fare + " Bones. Next stop: " + stop.getMap().getDisplayName() + "!");
		return MenuResult.close();
	}
}
