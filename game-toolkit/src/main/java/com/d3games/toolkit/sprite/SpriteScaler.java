package com.d3games.toolkit.sprite;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Draws many moving sprites quickly and smoothly on a scaled canvas. Each picture is scaled once and
 * kept, and is placed on the nearest pixel of the screen rather than of the canvas, whose pixels are
 * bigger. For canvases that are scaled and shifted but not turned.
 */
public class SpriteScaler {
	private static final AffineTransform SCREEN = new AffineTransform();

	private final Map<Image, BufferedImage> scaledImages = new IdentityHashMap<>();
	private double scaleX;
	private double scaleY;

	/** Draws a picture with its top left corner at a position that needn't be whole. */
	public void draw(Graphics2D g, BufferedImage image, double x, double y) {
		AffineTransform canvas = g.getTransform();
		if (canvas.getScaleX() != scaleX || canvas.getScaleY() != scaleY) {
			scaledImages.clear();
			scaleX = canvas.getScaleX();
			scaleY = canvas.getScaleY();
		}
		int screenX = (int) Math.round(canvas.getTranslateX() + x * scaleX);
		int screenY = (int) Math.round(canvas.getTranslateY() + y * scaleY);
		g.setTransform(SCREEN);
		g.drawImage(scaledImages.computeIfAbsent(image, key -> scale(image)), screenX, screenY, null);
		g.setTransform(canvas);
	}

	/** Draws a picture with its middle at a position. */
	public void drawCentered(Graphics2D g, BufferedImage image, double x, double y) {
		draw(g, image, x - image.getWidth() / 2.0, y - image.getHeight() / 2.0);
	}

	private BufferedImage scale(BufferedImage image) {
		int width = Math.max(1, (int) Math.round(image.getWidth() * scaleX));
		int height = Math.max(1, (int) Math.round(image.getHeight() * scaleY));
		BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB_PRE);
		Graphics2D g = scaled.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		g.drawImage(image, 0, 0, width, height, null);
		g.dispose();
		return scaled;
	}
}
