package com.d3games.toolkit.ui;

import java.awt.Color;
import java.awt.Graphics2D;

/** A flash of color that clears to show the scene beneath it, for cutting from one scene to another. */
public class Fade {
	private long startMillis;
	private int durationMillis;
	private Color color = Color.BLACK;

	/** Starts a fade, replacing any still running. */
	public void start(long now, Color color, int durationMillis) {
		this.startMillis = now;
		this.color = color;
		this.durationMillis = durationMillis;
	}

	/** Covers the area with what is left of the fade. Call it after drawing the scene. */
	public void paint(Graphics2D g, long now, int width, int height) {
		int alpha = getAlpha(now);
		if (alpha == 0)
			return;
		g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
		g.fillRect(0, 0, width, height);
	}

	/** How solid the color is: 255 at the start, 0 once the fade is over. */
	int getAlpha(long now) {
		long elapsed = Math.max(0, now - startMillis);
		if (elapsed >= durationMillis)
			return 0;
		double left = 1 - elapsed / (double) durationMillis;
		return (int) Math.round(255 * left * left);
	}
}
