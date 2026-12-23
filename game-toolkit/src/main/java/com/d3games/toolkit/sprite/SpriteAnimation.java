package com.d3games.toolkit.sprite;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

import javax.imageio.ImageIO;

public class SpriteAnimation {
	private final Image[] frames;
	private final int frameDurationMillis;

	public SpriteAnimation(Image[] frames, int frameDurationMillis) {
		if (frames == null || frames.length == 0)
			throw new IllegalArgumentException("An animation needs at least one frame");
		if (frameDurationMillis <= 0)
			throw new IllegalArgumentException("Frame duration must be positive");
		this.frames = frames;
		this.frameDurationMillis = frameDurationMillis;
	}

	public static SpriteAnimation fromSheet(URL sheetUrl, int frameWidth, int frameDurationMillis) {
		try {
			BufferedImage sheet = ImageIO.read(sheetUrl);
			int frameCount = sheet.getWidth() / frameWidth;
			Image[] frames = new Image[frameCount];
			for (int i = 0; i < frameCount; i++)
				frames[i] = sheet.getSubimage(i * frameWidth, 0, frameWidth, sheet.getHeight());
			return new SpriteAnimation(frames, frameDurationMillis);
		} catch (IOException e) {
			throw new IllegalArgumentException("Could not load sprite sheet: " + sheetUrl, e);
		}
	}

	public Image getFrame(long elapsedMillis) {
		int index = (int) ((elapsedMillis / frameDurationMillis) % frames.length);
		if (index < 0)
			index += frames.length;
		return frames[index];
	}

	public int getFrameCount() {
		return frames.length;
	}
}
