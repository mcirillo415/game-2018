package com.d3games.toolkit.sprite;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.awt.Color;
import java.awt.Image;
import java.awt.image.BufferedImage;

import org.junit.Test;

public class SpriteTest {

	@Test
	public void animationLoopsThroughItsFrames() {
		Image first = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		Image second = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		SpriteAnimation animation = new SpriteAnimation(new Image[] { first, second }, 100);
		assertSame(first, animation.getFrame(99));
		assertSame(second, animation.getFrame(100));
		assertSame(first, animation.getFrame(200));
	}

	@Test
	public void clearsWhiteAroundTheSpriteButNotInsideIt() {
		BufferedImage image = new BufferedImage(5, 5, BufferedImage.TYPE_INT_ARGB);
		for (int x = 0; x < 5; x++)
			for (int y = 0; y < 5; y++)
				image.setRGB(x, y, Color.WHITE.getRGB());
		for (int x = 1; x < 4; x++)
			for (int y = 1; y < 4; y++)
				if (x != 2 || y != 2)
					image.setRGB(x, y, Color.RED.getRGB());

		BufferedImage cleared = (BufferedImage) SpriteBackground.clearWhiteBackground(image);
		assertEquals(0, cleared.getRGB(0, 0));
		assertEquals(Color.RED.getRGB(), cleared.getRGB(1, 1));
		assertEquals(Color.WHITE.getRGB(), cleared.getRGB(2, 2));
	}
}
