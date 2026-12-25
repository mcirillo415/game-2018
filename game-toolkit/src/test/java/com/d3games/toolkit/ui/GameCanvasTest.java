package com.d3games.toolkit.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.Test;

public class GameCanvasTest {

	@Test
	public void scalesToFitAndCentersWithBlackAround() {
		GameCanvas canvas = new GameCanvas(100, 50) {
			private static final long serialVersionUID = 1L;

			@Override
			protected void tick(long now) {
			}

			@Override
			protected void render(Graphics2D g, long now) {
				g.setColor(Color.RED);
				g.fillRect(-500, -500, 2000, 2000); // drawing outside the canvas must not show
				g.setColor(Color.BLUE);
				g.fillRect(90, 40, 10, 10);
			}
		};
		canvas.setSize(200, 200);
		BufferedImage image = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		canvas.paint(g);
		g.dispose();

		assertEquals(Color.BLACK, new Color(image.getRGB(100, 40)));
		assertEquals(Color.RED, new Color(image.getRGB(2, 60)));
		assertEquals(Color.BLUE, new Color(image.getRGB(190, 140)));
		assertEquals(Color.BLACK, new Color(image.getRGB(190, 160)));
	}

	@Test
	public void ticksUntilStopped() throws Exception {
		CountDownLatch ticks = new CountDownLatch(5);
		int[] count = { 0 };
		GameCanvas canvas = new GameCanvas(100, 50) {
			private static final long serialVersionUID = 1L;

			@Override
			protected void tick(long now) {
				count[0]++;
				ticks.countDown();
			}

			@Override
			protected void render(Graphics2D g, long now) {
			}
		};
		canvas.start();
		assertTrue(ticks.await(10, TimeUnit.SECONDS));
		canvas.stop();
		Thread.sleep(100); // one more may already have been on its way
		int stoppedAt = count[0];
		Thread.sleep(100);
		assertEquals(stoppedAt, count[0]);
	}
}
