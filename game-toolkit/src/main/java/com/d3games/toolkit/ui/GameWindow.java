package com.d3games.toolkit.ui;

import java.awt.EventQueue;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;

import javax.swing.JFrame;

import com.d3games.toolkit.menu.MenuResult;
import com.d3games.toolkit.settings.Settings;

/** A window around a game's canvas, which can fill the screen. Closing it ends the program. */
public final class GameWindow {
	private final JFrame frame;
	private final GameCanvas canvas;
	private final Settings settings;
	/** Where the window goes when it leaves full screen. */
	private Rectangle windowBounds;
	private boolean switchDue;

	private GameWindow(String title, GameCanvas canvas, Settings settings) {
		this.canvas = canvas;
		this.settings = settings;
		frame = new JFrame(title);
		frame.add(canvas);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setResizable(true);
		frame.pack();
		frame.setLocationRelativeTo(null);
		windowBounds = frame.getBounds();
	}

	/** Opens the window, on the whole screen if the settings say so. */
	public static JFrame open(String title, GameCanvas canvas, Settings settings) {
		GameWindow window = new GameWindow(title, canvas, settings);
		if (settings.isFullScreen())
			window.fillScreen();
		window.frame.setVisible(true);
		settings.setFullScreenListener(() -> window.switchDue = true);
		KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(window::switchOnRelease);
		return window.frame;
	}

	/** Ends the program; made to be a menu item. */
	public static MenuResult quit() {
		System.exit(0);
		return MenuResult.none();
	}

	/**
	 * Switching replaces the window, which loses track of any key being held. So it waits until the
	 * key that asked for it is let go, or its repeats would switch back and forth.
	 */
	private boolean switchOnRelease(KeyEvent event) {
		if (switchDue && event.getID() == KeyEvent.KEY_RELEASED) {
			switchDue = false;
			EventQueue.invokeLater(this::applyFullScreen);
		}
		return false;
	}

	private void applyFullScreen() {
		if (settings.isFullScreen() == frame.isUndecorated())
			return;
		if (settings.isFullScreen())
			windowBounds = frame.getBounds();
		frame.dispose(); // the title bar can only be changed while the window isn't showing
		if (settings.isFullScreen()) {
			fillScreen();
		} else {
			frame.setUndecorated(false);
			frame.setBounds(windowBounds);
		}
		frame.setVisible(true);
		canvas.requestFocusInWindow();
	}

	private void fillScreen() {
		frame.dispose();
		frame.setUndecorated(true);
		frame.setBounds(frame.getGraphicsConfiguration().getBounds());
	}
}
