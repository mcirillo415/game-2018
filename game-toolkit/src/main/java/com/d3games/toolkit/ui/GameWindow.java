package com.d3games.toolkit.ui;

import javax.swing.JFrame;

/** Opens a window around a game's canvas. Closing it ends the program. */
public final class GameWindow {

	private GameWindow() {
	}

	public static JFrame open(String title, GameCanvas canvas) {
		JFrame frame = new JFrame(title);
		frame.add(canvas);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setResizable(true);
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
		return frame;
	}
}
