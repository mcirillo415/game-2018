package com.d3games.toolkit.sprite;

import static org.junit.Assert.assertEquals;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

import org.junit.Test;

public class SpriteScalerTest {
	private final BufferedImage sprite = filled(4, 4, Color.RED);
	private final BufferedImage screen = filled(100, 100, Color.BLACK);
	private final Graphics2D g = screen.createGraphics();
	private final SpriteScaler scaler = new SpriteScaler();

	private static BufferedImage filled(int width, int height, Color color) {
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setColor(color);
		g.fillRect(0, 0, width, height);
		g.dispose();
		return image;
	}

	private void assertDrawnAt(int left, int top, int size) {
		for (int y = 0; y < 100; y++)
			for (int x = 0; x < 100; x++) {
				boolean inside = x >= left && x < left + size && y >= top && y < top + size;
				assertEquals(x + "," + y, inside ? Color.RED : Color.BLACK, new Color(screen.getRGB(x, y)));
			}
	}

	@Test
	public void placesSpritesBetweenThePixelsOfTheCanvas() {
		g.translate(10, 0);
		g.scale(2, 2);
		AffineTransform before = g.getTransform();
		scaler.draw(g, sprite, 5.5, 20);
		assertDrawnAt(21, 40, 8);
		assertEquals(before, g.getTransform());
	}

	@Test
	public void rescalesWhenTheCanvasDoes() {
		g.scale(2, 2);
		scaler.draw(g, sprite, 5, 5);
		g.setTransform(AffineTransform.getScaleInstance(5, 5));
		scaler.draw(g, sprite, 1, 1); // covers the first
		assertDrawnAt(5, 5, 20);
	}

	@Test
	public void centersOnAPoint() {
		scaler.drawCentered(g, sprite, 50, 60);
		assertDrawnAt(48, 58, 4);
	}
}
