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

import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * A game's picture: a canvas of fixed logical size, scaled to fit the window and redrawn about 60
 * times a second. A game draws in logical pixels, so it never has to care how big the window
 * actually is. Call {@link #start()} once the game is ready to run.
 */
public abstract class GameCanvas extends JPanel {
	private static final long serialVersionUID = 1L;

	/** Windows timers move in steps of about 15.6 ms, so asking for 16 would wait for two of them: 32 frames a second. */
	private static final int FRAME_MILLIS = 15;

	private final int logicalWidth;
	private final int logicalHeight;
	private final Timer frameTimer;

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
		setDoubleBuffered(true);
		frameTimer = new Timer(FRAME_MILLIS, e -> {
			tick(System.currentTimeMillis());
			repaint();
		});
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
		frameTimer.start();
	}

	public void stop() {
		frameTimer.stop();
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
		super.paint(g);
		Graphics2D g2d = (Graphics2D) g.create();
		double scale = Math.min(getWidth() / (double) logicalWidth, getHeight() / (double) logicalHeight);
		g2d.translate((getWidth() - logicalWidth * scale) / 2, (getHeight() - logicalHeight * scale) / 2);
		g2d.scale(scale, scale);
		g2d.clipRect(0, 0, logicalWidth, logicalHeight);
		renderFrame(g2d, System.currentTimeMillis());
		g2d.dispose();
		Toolkit.getDefaultToolkit().sync();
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
