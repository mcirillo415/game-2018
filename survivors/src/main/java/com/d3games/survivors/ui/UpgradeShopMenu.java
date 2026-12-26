package com.d3games.survivors.ui;

import java.util.ArrayList;
import java.util.List;

import com.d3games.survivors.progress.Profile;
import com.d3games.survivors.world.PermanentUpgrade;
import com.d3games.toolkit.menu.Menu;
import com.d3games.toolkit.menu.MenuResult;

/** Sells permanent upgrades for coins. */
class UpgradeShopMenu extends Menu {
	private final Profile profile;

	UpgradeShopMenu(Profile profile) {
		super("Permanent upgrades");
		this.profile = profile;
		for (PermanentUpgrade upgrade : PermanentUpgrade.values())
			add(upgrade.getTitle(), () -> buy(upgrade));
		add("Back", MenuResult::back);
	}

	private MenuResult buy(PermanentUpgrade upgrade) {
		if (profile.buy(upgrade))
			return MenuResult.none();
		return MenuResult.message(isComplete(upgrade) ? "You have every level of this" : "Not enough coins");
	}

	private boolean isComplete(PermanentUpgrade upgrade) {
		return profile.getLevel(upgrade) == PermanentUpgrade.MAX_LEVEL;
	}

	@Override
	public List<String> getDisplayNames() {
		List<String> labels = new ArrayList<>();
		for (PermanentUpgrade upgrade : PermanentUpgrade.values()) {
			int level = profile.getLevel(upgrade);
			labels.add(upgrade.getTitle() + "  " + level + "/" + PermanentUpgrade.MAX_LEVEL + "\t"
					+ (isComplete(upgrade) ? "Complete" : upgrade.getPrice(level) + " coins"));
		}
		labels.add("Back");
		return labels;
	}

	@Override
	public String getDescription() {
		int index = getSelectedIndex();
		return index < PermanentUpgrade.values().length ? PermanentUpgrade.values()[index].getDescription() + " per level"
				: "Upgrades last for every run";
	}
}
