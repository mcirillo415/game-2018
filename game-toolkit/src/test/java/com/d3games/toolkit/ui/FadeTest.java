package com.d3games.toolkit.ui;

import static org.junit.Assert.assertEquals;

import java.awt.Color;

import org.junit.Test;

public class FadeTest {

	@Test
	public void fadesFromSolidToNothing() {
		Fade fade = new Fade();
		assertEquals(0, fade.getAlpha(1000));
		fade.start(1000, Color.WHITE, 400);
		assertEquals(255, fade.getAlpha(1000));
		assertEquals(64, fade.getAlpha(1200));
		assertEquals(0, fade.getAlpha(1400));
	}
}
