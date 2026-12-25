package com.d3games.engine.menu;

import static org.junit.Assert.assertEquals;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;
import com.d3games.engine.item.ItemType;
import com.d3games.toolkit.menu.Menu;

public class BagMenuTest {
	private final GameManager game = GameManager.getInstance();
	private Combatant dog;

	@Before
	public void setup() {
		game.reset();
		dog = new Combatant("Dog", 100, 5, 0);
		game.setParty(new Party(dog));
	}

	@After
	public void cleanup() {
		game.reset();
	}

	@Test
	public void potionUpdatesTheHealthAndCountShown() {
		dog.setHealth(10);
		game.getInventory().setCount(ItemType.POTION, 1);
		InventoryMenu bag = new InventoryMenu();
		Menu targets = bag.triggerSelected().getMenu();
		assertEquals("Dog Lv1 10/100", targets.getDisplayNames().get(0));
		targets.triggerSelected();
		assertEquals("Dog Lv1 30/100", targets.getDisplayNames().get(0));
		assertEquals("Potion x0", bag.getDisplayNames().get(0));

		assertEquals("You're out of Potions!", targets.triggerSelected().getMessage());
		assertEquals(30, dog.getHealth());
	}

	@Test
	public void reviveUpdatesTheHealthShown() {
		dog.setHealth(0);
		game.getInventory().setCount(ItemType.REVIVE, 1);
		Menu targets = new ReviveMenu();
		assertEquals("Dog Lv1 OUT", targets.getDisplayNames().get(0));
		targets.triggerSelected();
		assertEquals("Dog Lv1 50/100", targets.getDisplayNames().get(0));
		assertEquals("You're out of Revives!", targets.triggerSelected().getMessage());
	}
}
