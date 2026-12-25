package com.d3games.survivors.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Random;

/** The game's pictures, drawn once in code as placeholders until there is real art. */
final class Art {
	static final int SPRITE_SIZE = 32;
	static final int GROUND_SIZE = 200;
	static final Color GROUND_COLOR = new Color(44, 58, 46);

	static final BufferedImage HERO = hero(false);
	static final BufferedImage HERO_LEFT = hero(true);
	static final BufferedImage ENEMY = enemy(new Color(150, 62, 92), new Color(90, 30, 60));
	static final BufferedImage ENEMY_HIT = enemy(Color.WHITE, Color.WHITE);
	static final BufferedImage BOLT = bolt();
	static final BufferedImage GEM = gem();
	static final BufferedImage GROUND = ground();

	private Art() {
	}

	private static BufferedImage hero(boolean facingLeft) {
		BufferedImage image = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		if (facingLeft) {
			g.translate(SPRITE_SIZE, 0);
			g.scale(-1, 1);
		}
		g.setColor(new Color(40, 70, 140));
		g.fillRoundRect(7, 14, 18, 16, 10, 10);
		g.setColor(new Color(240, 204, 168));
		g.fillOval(8, 3, 17, 16);
		g.setColor(new Color(96, 60, 36));
		g.fillArc(7, 1, 19, 16, 20, 180);
		g.setColor(new Color(30, 26, 40));
		g.fillOval(16, 10, 3, 4);
		g.fillOval(21, 10, 3, 4);
		g.dispose();
		return image;
	}

	private static BufferedImage enemy(Color body, Color outline) {
		BufferedImage image = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		g.setColor(outline);
		g.fillPolygon(new int[] { 6, 8, 14 }, new int[] { 2, 12, 7 }, 3);
		g.fillPolygon(new int[] { 26, 24, 18 }, new int[] { 2, 12, 7 }, 3);
		g.fillOval(4, 5, 24, 24);
		g.setColor(body);
		g.fillOval(6, 7, 20, 20);
		g.setColor(new Color(255, 220, 90));
		g.fillOval(10, 13, 5, 5);
		g.fillOval(18, 13, 5, 5);
		g.dispose();
		return image;
	}

	private static BufferedImage bolt() {
		BufferedImage image = new BufferedImage(14, 14, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		g.setColor(new Color(120, 200, 255, 110));
		g.fillOval(0, 0, 14, 14);
		g.setColor(new Color(225, 245, 255));
		g.fillOval(3, 3, 8, 8);
		g.dispose();
		return image;
	}

	private static BufferedImage gem() {
		BufferedImage image = new BufferedImage(12, 14, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		g.setColor(new Color(16, 90, 70));
		g.fillPolygon(new int[] { 6, 12, 6, 0 }, new int[] { 0, 7, 14, 7 }, 4);
		g.setColor(new Color(80, 226, 160));
		g.fillPolygon(new int[] { 6, 10, 6, 2 }, new int[] { 2, 7, 12, 7 }, 4);
		g.dispose();
		return image;
	}

	/** Tufts and pebbles to lay over the ground color, so that walking can be seen. */
	private static BufferedImage ground() {
		BufferedImage image = new BufferedImage(GROUND_SIZE, GROUND_SIZE, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		Random random = new Random(7);
		for (int i = 0; i < 26; i++) {
			int x = 6 + random.nextInt(GROUND_SIZE - 16);
			int y = 8 + random.nextInt(GROUND_SIZE - 16);
			if (i % 5 == 0) {
				g.setColor(new Color(92, 100, 96));
				g.fillOval(x, y, 7, 5);
			} else {
				g.setColor(new Color(66, 88, 62));
				g.drawLine(x, y, x - 2, y - 5);
				g.drawLine(x + 2, y, x + 2, y - 6);
				g.drawLine(x + 4, y, x + 6, y - 5);
			}
		}
		g.dispose();
		return image;
	}

	private static Graphics2D pen(BufferedImage image) {
		Graphics2D g = image.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		return g;
	}
}
