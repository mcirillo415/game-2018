package com.d3games.toolkit.sprite;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.Deque;

import javax.swing.ImageIcon;

/**
 * Some sprites were drawn on a solid white background instead of a transparent one, which shows
 * as a white box over the battle scene. This clears that background: it flood-fills from the
 * image's edges through near-white pixels, so white details inside the sprite (eyes, highlights)
 * are left alone.
 */
public final class SpriteBackground {
	private static final int NEAR_WHITE = 205;

	private SpriteBackground() {
	}

	public static Image clearWhiteBackground(Image source) {
		Image loaded = new ImageIcon(source).getImage();
		int w = loaded.getWidth(null);
		int h = loaded.getHeight(null);
		if (w <= 0 || h <= 0)
			return source;
		BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.drawImage(loaded, 0, 0, null);
		g.dispose();

		boolean[] visited = new boolean[w * h];
		Deque<int[]> queue = new ArrayDeque<int[]>();
		for (int x = 0; x < w; x++) {
			queue.add(new int[] { x, 0 });
			queue.add(new int[] { x, h - 1 });
		}
		for (int y = 0; y < h; y++) {
			queue.add(new int[] { 0, y });
			queue.add(new int[] { w - 1, y });
		}
		while (!queue.isEmpty()) {
			int[] p = queue.poll();
			int x = p[0];
			int y = p[1];
			if (x < 0 || y < 0 || x >= w || y >= h || visited[y * w + x])
				continue;
			visited[y * w + x] = true;
			if (!isBackground(image.getRGB(x, y)))
				continue;
			image.setRGB(x, y, 0);
			queue.add(new int[] { x + 1, y });
			queue.add(new int[] { x - 1, y });
			queue.add(new int[] { x, y + 1 });
			queue.add(new int[] { x, y - 1 });
		}
		return image;
	}

	private static boolean isBackground(int argb) {
		int alpha = (argb >>> 24) & 0xff;
		if (alpha < 16)
			return true;
		int r = (argb >> 16) & 0xff;
		int g = (argb >> 8) & 0xff;
		int b = argb & 0xff;
		return r >= NEAR_WHITE && g >= NEAR_WHITE && b >= NEAR_WHITE;
	}
}
