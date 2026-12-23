package com.d3games.engine.menu;

import java.util.ArrayList;
import java.util.List;

import com.d3games.engine.GameManager;
import com.d3games.engine.item.ItemType;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuItem;

public class InventoryMenu extends Menu {
	private final List<ItemType> types = new ArrayList<ItemType>();

	public InventoryMenu() {
		super("BAG");
		add(ItemType.POTION, new PotionItem());
		add(ItemType.POKEBALL, new CatchItem());
		add(ItemType.REVIVE, new ReviveItem());
	}

	private void add(ItemType type, MenuItem item) {
		types.add(type);
		add(type.getDisplayName(), item);
	}

	/** Built when drawn, so the counts stay current after something is used. */
	@Override
	public List<String> getDisplayNames() {
		List<String> labels = new ArrayList<String>();
		for (ItemType type : types)
			labels.add(type.getDisplayName() + " x" + GameManager.getInstance().getInventory().getCount(type));
		return labels;
	}
}
