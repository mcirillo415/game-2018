package com.d3games.toolkit.menu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MenuTest {

	@Test
	public void cursorLoopsRoundAtBothEnds() {
		Menu menu = new Menu("MAIN");
		menu.add("One", MenuResult::none);
		assertFalse("Nowhere to go with one item", menu.down());
		menu.add("Two", MenuResult::none);
		menu.add("Three", MenuResult::none);
		assertTrue(menu.up());
		assertEquals(2, menu.getSelectedIndex());
		assertTrue(menu.down());
		assertEquals(0, menu.getSelectedIndex());
		assertTrue(menu.down());
		assertEquals(1, menu.getSelectedIndex());
	}

	@Test
	public void actionReturnsItsMessage() {
		Menu menu = new Menu("MAIN");
		menu.add("Greet", () -> MenuResult.message("Hello"));
		MenuResult result = menu.triggerSelected();
		assertEquals("Hello", result.getMessage());
		assertNull(result.getMenu());
	}

	@Test
	public void nestedMenuOpensAndGoesBackWithItsCursorReset() {
		Menu main = new Menu("MAIN");
		Menu sub = new Menu("SUB");
		sub.add("One", MenuResult::none);
		sub.add("Two", MenuResult::none);
		main.add("Sub", sub);
		assertSame(sub, main.accessSelected().getMenu());
		sub.down();
		assertSame(main, sub.back());
		assertEquals(0, sub.getSelectedIndex());
		assertNull(main.back());
	}

	@Test
	public void menuBuiltByAnActionGoesBackToWhereItWasOpened() {
		Menu main = new Menu("MAIN");
		main.add("Dynamic", () -> MenuResult.open(new Menu("DYNAMIC")));
		assertNull("Only direct submenus open with access", main.accessSelected().getMenu());
		assertSame(main, main.triggerSelected().getMenu().back());
	}

	@Test
	public void emptyMenuIsSafeToNavigate() {
		Menu menu = new Menu("EMPTY");
		assertFalse(menu.up());
		assertFalse(menu.down());
		assertNull(menu.triggerSelected().getMenu());
		assertNull(menu.accessSelected().getMenu());
	}
}
