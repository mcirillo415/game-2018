package com.d3games.toolkit.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

/**
 * A game's picture: a canvas of fixed logical size, scaled to fit the window and redrawn as often as
 * the screen refreshes. A game draws in logical pixels, so it never has to care how big the window
 * actually is. Call {@link #start()} once the game is ready to run.
 */
public abstract class GameCanvas extends JPanel {
	private static final long serialVersionUID = 1L;

	private final int logicalWidth;
	private final int logicalHeight;
	private final transient FrameLoop frames = new FrameLoop(this::runFrame);
	/** The frame being drawn, at the size it has on screen. Much quicker to draw many sprites on than the window. */
	private transient BufferedImage picture;

	protected GameCanvas(int logicalWidth, int logicalHeight) {
		this.logicalWidth = logicalWidth;
		this.logicalHeight = logicalHeight;
		setFocusable(true);
		addFocusListener(new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {
				onFocusLost();
			}
		});
		setBackground(Color.BLACK);
	}

	private void runFrame() {
		tick(System.currentTimeMillis());
		paintImmediately(0, 0, getWidth(), getHeight());
	}

	/**
	 * Moves the game on, before each frame is drawn. Frames don't come at an even rate; a game that
	 * needs even steps can count them with a {@link com.d3games.toolkit.loop.FixedTimestep}.
	 */
	protected abstract void tick(long now);

	/** Draws one frame, in logical pixels. */
	protected abstract void render(Graphics2D g, long now);

	/** The window lost focus, so key releases won't be seen: forget any held keys here. */
	protected void onFocusLost() {
	}

	/** Starts the frames. A subclass that calls this in its constructor should do so last. */
	public void start() {
		frames.start();
	}

	public void stop() {
		frames.stop();
	}

	/** Opens at the largest of a few comfortable zoom levels that still fits on the screen. */
	@Override
	public Dimension getPreferredSize() {
		double scale = 1.0;
		if (!GraphicsEnvironment.isHeadless()) {
			Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
			for (double candidate : new double[] { 2.0, 1.75, 1.5, 1.25 }) {
				if (logicalHeight * candidate <= screen.height * 0.85
						&& logicalWidth * candidate <= screen.width * 0.9) {
					scale = candidate;
					break;
				}
			}
		}
		return new Dimension((int) (logicalWidth * scale), (int) (logicalHeight * scale));
	}

	@Override
	public void paint(Graphics g) {
		Graphics2D window = (Graphics2D) g.create();
		AffineTransform transform = window.getTransform();
		// Windows can scale everything up, so the window may have more real pixels than its size says.
		preparePicture((int) Math.ceil(getWidth() * transform.getScaleX()),
				(int) Math.ceil(getHeight() * transform.getScaleY()));
		Graphics2D g2d = picture.createGraphics();
		g2d.setColor(Color.BLACK);
		g2d.fillRect(0, 0, picture.getWidth(), picture.getHeight());
		g2d.scale(transform.getScaleX(), transform.getScaleY());
		double scale = Math.min(getWidth() / (double) logicalWidth, getHeight() / (double) logicalHeight);
		g2d.translate((getWidth() - logicalWidth * scale) / 2, (getHeight() - logicalHeight * scale) / 2);
		g2d.scale(scale, scale);
		g2d.clipRect(0, 0, logicalWidth, logicalHeight);
		renderFrame(g2d, System.currentTimeMillis());
		g2d.dispose();

		window.setTransform(AffineTransform.getTranslateInstance(transform.getTranslateX(), transform.getTranslateY()));
		window.drawImage(picture, 0, 0, null);
		window.dispose();
		Toolkit.getDefaultToolkit().sync();
	}

	private void preparePicture(int width, int height) {
		if (picture == null || picture.getWidth() != width || picture.getHeight() != height)
			picture = new BufferedImage(Math.max(1, width), Math.max(1, height), BufferedImage.TYPE_INT_RGB);
	}

	/** Draws one frame at logical size; separate from paint so it can be rendered off-screen. */
	public final void renderFrame(Graphics2D g, long now) {
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g.setFont(Ui.BODY);
		render(g, now);
	}
}
