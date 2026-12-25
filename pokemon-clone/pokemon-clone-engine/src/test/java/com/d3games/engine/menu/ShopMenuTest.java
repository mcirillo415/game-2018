package com.d3games.engine.menu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ShopMenuTest {

	@Test
	public void lastOptionExitsTheShop() {
		ShopMenu shop = new ShopMenu();
		shop.up(); // loops round to the last item
		assertEquals("Exit", shop.getDisplayNames().get(shop.getSelectedIndex()));
		assertTrue(shop.triggerSelected().isClose());
	}
}
