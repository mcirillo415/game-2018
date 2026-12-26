package com.d3games.toolkit.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.List;

/** Shared look for every on-screen panel, bar and piece of text: one place to restyle the game. */
public final class Ui {
	public static final Color PANEL_FILL = new Color(22, 26, 46, 250);
	public static final Color PANEL_FILL_TOP = new Color(42, 50, 86, 250);
	public static final Color PANEL_BORDER = new Color(236, 238, 248);
	public static final Color PANEL_BORDER_DARK = new Color(8, 10, 20);
	public static final Color TEXT = new Color(242, 244, 250);
	public static final Color TEXT_DIM = new Color(150, 158, 186);
	public static final Color ACCENT = new Color(255, 206, 84);
	public static final Color SELECTION = new Color(74, 98, 176);
	public static final Color BAR_TRACK = new Color(12, 14, 26);
	public static final Color EXP_BAR = new Color(80, 170, 255);

	public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
	public static final Font BODY_BOLD = new Font(Font.SANS_SERIF, Font.BOLD, 13);
	public static final Font SMALL = new Font(Font.SANS_SERIF, Font.BOLD, 10);
	public static final Font HEADING = new Font(Font.SANS_SERIF, Font.BOLD, 15);
	public static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 40);

	public static final int LINE_HEIGHT = 17;
	private static final int ARC = 14;

	private Ui() {
	}

	/** A rounded, two-tone bordered panel: the frame every box on screen shares. */
	public static void panel(Graphics2D g, int x, int y, int w, int h) {
		g.setPaint(new GradientPaint(x, y, PANEL_FILL_TOP, x, y + h, PANEL_FILL));
		g.fillRoundRect(x, y, w, h, ARC, ARC);
		Stroke previous = g.getStroke();
		g.setStroke(new BasicStroke(3f));
		g.setColor(PANEL_BORDER_DARK);
		g.drawRoundRect(x, y, w, h, ARC, ARC);
		g.setStroke(new BasicStroke(1.6f));
		g.setColor(PANEL_BORDER);
		g.drawRoundRect(x + 2, y + 2, w - 4, h - 4, ARC - 3, ARC - 3);
		g.setStroke(previous);
	}

	/**
	 * A panel with a title in its header and a divider underneath, plus optional right-aligned
	 * header text (e.g. the Bones balance). Returns the y where the panel's content should start.
	 */
	public static int titledPanel(Graphics2D g, String title, String headerRight, int x, int y, int w, int h) {
		panel(g, x, y, w, h);
		Font previous = g.getFont();
		g.setFont(HEADING);
		shadowedText(g, title, x + 16, y + 26, ACCENT);
		if (headerRight != null) {
			g.setFont(BODY_BOLD);
			int rightWidth = g.getFontMetrics().stringWidth(headerRight);
			shadowedText(g, headerRight, x + w - rightWidth - 16, y + 26, TEXT);
		}
		g.setColor(new Color(255, 255, 255, 50));
		g.drawLine(x + 12, y + 38, x + w - 12, y + 38);
		g.setFont(previous);
		return y + 46;
	}

	/**
	 * A small translucent plate of text laid over the scene, for the map's heads-up display. The
	 * plate grows leftward from x when rightAligned is set. Returns the plate's width.
	 */
	public static int hudPlate(Graphics2D g, String text, int x, int y, Color color, boolean rightAligned) {
		Font previous = g.getFont();
		g.setFont(BODY_BOLD);
		FontMetrics metrics = g.getFontMetrics();
		int w = metrics.stringWidth(text) + 20;
		int h = 24;
		int left = rightAligned ? x - w : x;
		g.setColor(new Color(10, 12, 24, 175));
		g.fillRoundRect(left, y, w, h, h, h);
		g.setColor(new Color(255, 255, 255, 90));
		g.drawRoundRect(left, y, w, h, h, h);
		shadowedText(g, text, left + 10, y + (h + metrics.getAscent() - metrics.getDescent()) / 2, color);
		g.setFont(previous);
		return w;
	}

	/** A bordered frame with no fill, for framing the map or battle scene. */
	public static void frame(Graphics2D g, int x, int y, int w, int h) {
		Stroke previous = g.getStroke();
		g.setStroke(new BasicStroke(3f));
		g.setColor(PANEL_BORDER_DARK);
		g.drawRoundRect(x - 2, y - 2, w + 4, h + 4, 8, 8);
		g.setStroke(new BasicStroke(1.6f));
		g.setColor(PANEL_BORDER);
		g.drawRoundRect(x - 1, y - 1, w + 2, h + 2, 6, 6);
		g.setStroke(previous);
	}

	public static void hpBar(Graphics2D g, int x, int y, int w, int h, int value, int max) {
		double ratio = max <= 0 ? 0 : Math.max(0, Math.min(1, value / (double) max));
		Color fill = ratio > 0.5 ? new Color(84, 214, 110) : ratio > 0.2 ? new Color(246, 198, 60) : new Color(236, 74, 66);
		bar(g, x, y, w, h, ratio, fill);
	}

	public static void bar(Graphics2D g, int x, int y, int w, int h, double ratio, Color fill) {
		ratio = Math.max(0, Math.min(1, ratio));
		g.setColor(BAR_TRACK);
		g.fillRoundRect(x, y, w, h, h, h);
		int filled = (int) Math.round((w - 2) * ratio);
		if (filled > 0) {
			g.setPaint(new GradientPaint(x, y, fill.brighter(), x, y + h, fill.darker()));
			g.fillRoundRect(x + 1, y + 1, filled, h - 2, h - 2, h - 2);
		}
		g.setColor(new Color(255, 255, 255, 70));
		g.drawRoundRect(x, y, w, h, h, h);
	}

	/** A small rounded label, e.g. an element type or status condition. */
	public static int tag(Graphics2D g, String text, int x, int baselineY, Color color) {
		Font previous = g.getFont();
		g.setFont(SMALL);
		FontMetrics metrics = g.getFontMetrics();
		int w = metrics.stringWidth(text) + 10;
		int h = 14;
		g.setColor(color);
		g.fillRoundRect(x, baselineY - h + 3, w, h, h, h);
		g.setColor(Color.WHITE);
		g.drawString(text, x + 5, baselineY);
		g.setFont(previous);
		return w;
	}

	public static String capitalize(String enumName) {
		return enumName.charAt(0) + enumName.substring(1).toLowerCase();
	}

	/** "dark_forest" or "dark forest" becomes "Dark Forest". */
	public static String titleCase(String name) {
		StringBuilder result = new StringBuilder();
		for (String word : name.trim().split("[\\s_]+")) {
			if (word.isEmpty())
				continue;
			if (result.length() > 0)
				result.append(' ');
			result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
		}
		return result.toString();
	}

	/** Text with a one-pixel drop shadow, readable over any background. */
	public static void shadowedText(Graphics2D g, String text, int x, int y, Color color) {
		g.setColor(new Color(0, 0, 0, 170));
		g.drawString(text, x + 1, y + 1);
		g.setColor(color);
		g.drawString(text, x, y);
	}

	public static void centeredText(Graphics2D g, String text, int centerX, int y, Color color) {
		int width = g.getFontMetrics().stringWidth(text);
		shadowedText(g, text, centerX - width / 2, y, color);
	}

	/** A game's name in big golden letters with a dark edge, for its start screen. */
	public static void gameTitle(Graphics2D g, String title, int centerX, int y) {
		Font previous = g.getFont();
		g.setFont(TITLE);
		int x = centerX - g.getFontMetrics().stringWidth(title) / 2;
		g.setColor(new Color(20, 24, 48));
		for (int dx = -3; dx <= 3; dx++)
			for (int dy = -3; dy <= 3; dy++)
				g.drawString(title, x + dx, y + dy + 2);
		g.setPaint(new GradientPaint(0, y - 34, new Color(255, 236, 140), 0, y, new Color(255, 170, 50)));
		g.drawString(title, x, y);
		g.setFont(previous);
	}

	public static List<String> wrap(Graphics2D g, String text, int maxWidth) {
		FontMetrics metrics = g.getFontMetrics();
		List<String> lines = new ArrayList<String>();
		StringBuilder line = new StringBuilder();
		for (String word : text.split(" ")) {
			String candidate = line.length() == 0 ? word : line + " " + word;
			if (metrics.stringWidth(candidate) > maxWidth && line.length() > 0) {
				lines.add(line.toString());
				line = new StringBuilder(word);
			} else {
				line = new StringBuilder(candidate);
			}
		}
		if (line.length() > 0)
			lines.add(line.toString());
		return lines;
	}

	/**
	 * Draws as many lines as fit in the box. When the text runs longer, the last visible line ends
	 * with an ellipsis rather than spilling outside the panel.
	 */
	public static void wrappedText(Graphics2D g, String text, int x, int y, int maxWidth, int maxHeight) {
		List<String> lines = wrap(g, text, maxWidth);
		int maxLines = Math.max(1, maxHeight / LINE_HEIGHT);
		for (int i = 0; i < lines.size() && i < maxLines; i++) {
			String line = lines.get(i);
			if (i == maxLines - 1 && lines.size() > maxLines)
				line = line + " …";
			shadowedText(g, line, x, y + i * LINE_HEIGHT, TEXT);
		}
	}

	/**
	 * A selectable list with a highlight bar on the chosen row. Lists longer than the box scroll to
	 * keep the selection visible, with arrows showing there is more above or below. The part of an
	 * item after a tab goes at the right edge.
	 */
	public static void menuList(Graphics2D g, List<String> items, int selected, int x, int y, int w, int h,
			int rowHeight) {
		int visibleRows = Math.max(1, h / rowHeight);
		int first = 0;
		if (selected >= visibleRows)
			first = selected - visibleRows + 1;
		FontMetrics metrics = g.getFontMetrics();
		int textOffset = (rowHeight + metrics.getAscent() - metrics.getDescent()) / 2;
		for (int row = 0; row < visibleRows && first + row < items.size(); row++) {
			int index = first + row;
			int rowY = y + row * rowHeight;
			if (index == selected) {
				g.setPaint(new GradientPaint(x, rowY, SELECTION.brighter(), x, rowY + rowHeight, SELECTION));
				g.fillRoundRect(x, rowY + 1, w, rowHeight - 2, 8, 8);
				g.setColor(ACCENT);
				g.drawString("▶", x + 5, rowY + textOffset);
			}
			Color color = index == selected ? Color.WHITE : TEXT;
			String[] parts = items.get(index).split("\t", 2);
			shadowedText(g, parts[0], x + 22, rowY + textOffset, color);
			if (parts.length > 1)
				shadowedText(g, parts[1], x + w - metrics.stringWidth(parts[1]) - 10, rowY + textOffset, color);
		}
		g.setColor(TEXT_DIM);
		if (first > 0)
			g.drawString("▲", x + w - 14, y + 10);
		if (first + visibleRows < items.size())
			g.drawString("▼", x + w - 14, y + visibleRows * rowHeight - 2);
	}

	/** A soft oval shadow, to ground a sprite on the floor beneath it. */
	public static void groundShadow(Graphics2D g, int centerX, int centerY, int w, int h) {
		g.setColor(new Color(0, 0, 0, 70));
		g.fillOval(centerX - w / 2, centerY - h / 2, w, h);
	}
}
