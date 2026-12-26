package com.d3games.survivors.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

import com.d3games.survivors.world.Boss;
import com.d3games.survivors.world.Enemy;
import com.d3games.survivors.world.EnemyKind;
import com.d3games.survivors.world.Pickup;
import com.d3games.survivors.world.Rarity;

/** The game's pictures, drawn once in code as placeholders until there is real art. */
final class Art {
	static final int SPRITE_SIZE = 32;
	static final int BIGGEST_SPRITE = 100;
	static final int GROUND_SIZE = 200;
	static final Color GROUND_COLOR = new Color(44, 58, 46);

	static final BufferedImage HERO = hero(false);
	static final BufferedImage HERO_LEFT = hero(true);
	private static final Map<EnemyKind, BufferedImage> ENEMIES = enemies(null);
	private static final Map<EnemyKind, BufferedImage> HIT_ENEMIES = enemies(Color.WHITE);
	private static final Map<EnemyKind, BufferedImage> ANGRY_ENEMIES = enemies(new Color(214, 40, 48));
	static final BufferedImage BOLT = bolt();
	private static final BufferedImage[][] BOSSES = bosses();
	private static final Map<Pickup.Kind, BufferedImage> PICKUPS = pickups();
	static final BufferedImage FIREBALL = fireball();
	static final BufferedImage ENEMY_SHOT = enemyShot();
	static final BufferedImage BLADE = blade();
	static final BufferedImage BOOMERANG = boomerang();
	static final BufferedImage MINE = mine();
	static final BufferedImage GEM = gem();
	static final BufferedImage GROUND = ground();

	private Art() {
	}

	static Color of(Rarity rarity) {
		switch (rarity) {
		case RARE:
			return new Color(64, 128, 232);
		case EPIC:
			return new Color(160, 76, 214);
		case LEGENDARY:
			return new Color(226, 134, 24);
		default:
			return new Color(104, 112, 136);
		}
	}

	/** White for a moment when hit, and red while winding up. */
	static BufferedImage of(Enemy enemy) {
		if (enemy instanceof Boss) {
			BufferedImage[] looks = BOSSES[((Boss) enemy).getNumber() - 1];
			return looks[enemy.isWindingUp() ? 2 : enemy.isFlashing() ? 1 : 0];
		}
		return (enemy.isFlashing() ? HIT_ENEMIES : enemy.isWindingUp() ? ANGRY_ENEMIES : ENEMIES).get(enemy.getKind());
	}

	private static BufferedImage hero(boolean facingLeft) {
		BufferedImage image = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		if (facingLeft) {
			g.translate(SPRITE_SIZE, 0);
			g.scale(-1, 1);
		}
		g.setColor(new Color(40, 70, 140));
		g.fillRoundRect(7, 14, 18, 16, 10, 10);
		g.setColor(new Color(240, 204, 168));
		g.fillOval(8, 3, 17, 16);
		g.setColor(new Color(96, 60, 36));
		g.fillArc(7, 1, 19, 16, 20, 180);
		g.setColor(new Color(30, 26, 40));
		g.fillOval(16, 10, 3, 4);
		g.fillOval(21, 10, 3, 4);
		g.dispose();
		return image;
	}

	static BufferedImage of(Pickup pickup) {
		return PICKUPS.get(pickup.getKind());
	}

	/** For each boss: as it is, just hit, and winding up. Being so big, they only brighten when hit. */
	private static BufferedImage[][] bosses() {
		Color[] colors = { new Color(150, 84, 48), new Color(86, 132, 72), new Color(70, 96, 150), new Color(124, 58, 142) };
		BufferedImage[][] looks = new BufferedImage[Boss.COUNT][];
		for (int i = 0; i < looks.length; i++)
			looks[i] = new BufferedImage[] { boss(colors[i]), boss(colors[i].brighter()), boss(new Color(214, 40, 48)) };
		return looks;
	}

	private static BufferedImage boss(Color body) {
		BufferedImage image = enemy(BIGGEST_SPRITE, null, body, body.darker().darker(), 3);
		Graphics2D g = pen(image);
		g.setColor(new Color(255, 206, 84));
		g.fillPolygon(new int[] { 33, 30, 41, 50, 59, 70, 67 }, new int[] { 24, 4, 14, 2, 14, 4, 24 }, 7);
		g.dispose();
		return image;
	}

	private static Map<Pickup.Kind, BufferedImage> pickups() {
		Map<Pickup.Kind, BufferedImage> images = new EnumMap<>(Pickup.Kind.class);
		for (Pickup.Kind kind : Pickup.Kind.values())
			images.put(kind, pickup(kind));
		return images;
	}

	/** Each has a pale glow behind it, to stand out from the gems. */
	private static BufferedImage pickup(Pickup.Kind kind) {
		BufferedImage image = new BufferedImage(36, 36, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		g.setColor(new Color(255, 250, 210, 70));
		g.fillOval(0, 0, 36, 36);
		switch (kind) {
		case FOOD: // an apple
			g.setColor(new Color(206, 48, 48));
			g.fillOval(8, 11, 13, 17);
			g.fillOval(15, 11, 13, 17);
			g.setColor(new Color(98, 66, 40));
			g.fillRect(17, 6, 2, 7);
			g.setColor(new Color(104, 190, 80));
			g.fillOval(19, 6, 8, 5);
			break;
		case MAGNET:
			g.setColor(new Color(208, 52, 60));
			g.fillArc(7, 7, 22, 22, 0, 180);
			g.fillRect(7, 17, 7, 7);
			g.fillRect(22, 17, 7, 7);
			g.setColor(new Color(230, 234, 242));
			g.fillRect(7, 24, 7, 5);
			g.fillRect(22, 24, 7, 5);
			g.setColor(new Color(78, 88, 76));
			g.fillArc(14, 14, 8, 8, 0, 180);
			g.fillRect(14, 17, 8, 7);
			break;
		case BOMB:
			g.setColor(new Color(34, 36, 48));
			g.fillOval(8, 11, 19, 19);
			g.setColor(new Color(120, 126, 146));
			g.fillOval(12, 15, 5, 5);
			g.setColor(new Color(190, 160, 110));
			g.drawLine(23, 13, 27, 8);
			g.setColor(new Color(255, 190, 60));
			g.fillOval(25, 4, 6, 6);
			break;
		case CHEST:
			g.setColor(new Color(122, 76, 38));
			g.fillRoundRect(5, 9, 26, 19, 7, 7);
			g.setColor(new Color(255, 206, 84));
			g.fillRect(5, 16, 26, 3);
			g.fillRect(15, 14, 6, 8);
			break;
		}
		g.dispose();
		return image;
	}

	/** Each kind differs in size and outline as well as color, so they can be told apart in a crowd. */
	private static Map<EnemyKind, BufferedImage> enemies(Color all) {
		Map<EnemyKind, BufferedImage> images = new EnumMap<>(EnemyKind.class);
		images.put(EnemyKind.GRUNT, enemy(32, all, new Color(150, 62, 92), new Color(90, 30, 60), 0));
		images.put(EnemyKind.RUNNER, enemy(24, all, new Color(226, 132, 48), new Color(136, 64, 20), 1));
		images.put(EnemyKind.BRUTE, enemy(52, all, new Color(168, 158, 146), new Color(92, 80, 74), 2));
		images.put(EnemyKind.CHARGER, enemy(36, all, new Color(92, 92, 190), new Color(44, 44, 110), 3));
		images.put(EnemyKind.SPLITTER, enemy(46, all, new Color(70, 160, 150), new Color(24, 84, 84), 4));
		images.put(EnemyKind.SPLITLING, enemy(22, all, new Color(100, 196, 184), new Color(24, 84, 84), 4));
		images.put(EnemyKind.EXPLODER, enemy(36, all, new Color(58, 56, 68), new Color(20, 18, 26), 5));
		images.put(EnemyKind.SPITTER, enemy(40, all, new Color(112, 170, 64), new Color(196, 74, 140), 6));
		return images;
	}

	/** @param all one color for the whole body, or null for its own */
	private static BufferedImage enemy(int size, Color all, Color body, Color outline, int shape) {
		BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		g.scale(size / 32.0, size / 32.0);
		g.setColor(all != null ? all : outline);
		if (shape == 0) { // ears
			g.fillPolygon(new int[] { 6, 8, 14 }, new int[] { 2, 12, 7 }, 3);
			g.fillPolygon(new int[] { 26, 24, 18 }, new int[] { 2, 12, 7 }, 3);
		} else if (shape == 1) { // a crest
			g.fillPolygon(new int[] { 10, 16, 22 }, new int[] { 9, 0, 9 }, 3);
		} else if (shape == 2) { // shoulders
			g.fillRoundRect(1, 14, 30, 14, 12, 12);
		} else if (shape == 4) { // lumps, about to come off
			g.fillOval(0, 14, 12, 12);
			g.fillOval(20, 14, 12, 12);
			g.fillOval(10, 0, 12, 12);
		} else if (shape == 5) { // a burning fuse
			g.fillRect(14, 2, 4, 6);
			g.setColor(new Color(255, 170, 50));
			g.fillOval(12, 0, 8, 5);
			g.setColor(all != null ? all : outline);
		} else if (shape == 6) { // petals
			for (int i = 0; i < 8; i++)
				g.fillOval((int) Math.round(11 + 11 * Math.cos(i * Math.PI / 4)),
						(int) Math.round(12 + 11 * Math.sin(i * Math.PI / 4)), 10, 10);
		} else { // long horns
			g.fillPolygon(new int[] { 0, 6, 13 }, new int[] { 0, 15, 8 }, 3);
			g.fillPolygon(new int[] { 32, 26, 19 }, new int[] { 0, 15, 8 }, 3);
		}
		g.fillOval(4, 5, 24, 24);
		g.setColor(all != null ? all : body);
		g.fillOval(6, 7, 20, 20);
		g.setColor(new Color(255, 220, 90));
		g.fillOval(10, 13, 5, 5);
		g.fillOval(18, 13, 5, 5);
		g.dispose();
		return image;
	}

	private static BufferedImage bolt() {
		BufferedImage image = new BufferedImage(14, 14, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		g.setColor(new Color(120, 200, 255, 110));
		g.fillOval(0, 0, 14, 14);
		g.setColor(new Color(225, 245, 255));
		g.fillOval(3, 3, 8, 8);
		g.dispose();
		return image;
	}

	private static BufferedImage fireball() {
		BufferedImage image = new BufferedImage(22, 22, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		g.setColor(new Color(255, 120, 30, 120));
		g.fillOval(0, 0, 22, 22);
		g.setColor(new Color(255, 160, 50));
		g.fillOval(4, 4, 14, 14);
		g.setColor(new Color(255, 240, 180));
		g.fillOval(7, 7, 8, 8);
		g.dispose();
		return image;
	}

	/** Pink with a dark edge, unlike anything of the hero's. */
	private static BufferedImage enemyShot() {
		BufferedImage image = new BufferedImage(18, 18, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		g.setColor(new Color(90, 10, 60));
		g.fillOval(0, 0, 18, 18);
		g.setColor(new Color(255, 80, 170));
		g.fillOval(2, 2, 14, 14);
		g.setColor(new Color(255, 215, 235));
		g.fillOval(6, 6, 6, 6);
		g.dispose();
		return image;
	}

	/** A four-pointed star, which looks right whichever way it is going. */
	private static BufferedImage blade() {
		BufferedImage image = new BufferedImage(22, 22, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		g.setColor(new Color(60, 68, 84));
		g.fillPolygon(new int[] { 11, 14, 22, 14, 11, 8, 0, 8 }, new int[] { 0, 8, 11, 14, 22, 14, 11, 8 }, 8);
		g.setColor(new Color(214, 224, 238));
		g.fillPolygon(new int[] { 11, 13, 19, 13, 11, 9, 3, 9 }, new int[] { 3, 9, 11, 13, 19, 13, 11, 9 }, 8);
		g.dispose();
		return image;
	}

	private static BufferedImage boomerang() {
		BufferedImage image = new BufferedImage(28, 28, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		int[] x = { 3, 14, 25, 21, 14, 7 };
		int[] y = { 22, 3, 22, 25, 13, 25 };
		g.setColor(new Color(236, 176, 84));
		g.fillPolygon(x, y, 6);
		g.setColor(new Color(110, 66, 26));
		g.drawPolygon(x, y, 6);
		g.dispose();
		return image;
	}

	private static BufferedImage mine() {
		BufferedImage image = new BufferedImage(22, 22, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		g.setColor(new Color(150, 200, 240, 60));
		g.fillOval(0, 0, 22, 22);
		g.setColor(new Color(70, 84, 104));
		g.fillOval(3, 5, 16, 13);
		g.setColor(new Color(130, 150, 176));
		g.fillOval(5, 6, 12, 8);
		g.setColor(new Color(90, 220, 255));
		g.fillOval(9, 8, 4, 4);
		g.dispose();
		return image;
	}

	private static BufferedImage gem() {
		BufferedImage image = new BufferedImage(12, 14, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		g.setColor(new Color(16, 90, 70));
		g.fillPolygon(new int[] { 6, 12, 6, 0 }, new int[] { 0, 7, 14, 7 }, 4);
		g.setColor(new Color(80, 226, 160));
		g.fillPolygon(new int[] { 6, 10, 6, 2 }, new int[] { 2, 7, 12, 7 }, 4);
		g.dispose();
		return image;
	}

	/** Tufts and pebbles to lay over the ground color, so that walking can be seen. */
	private static BufferedImage ground() {
		BufferedImage image = new BufferedImage(GROUND_SIZE, GROUND_SIZE, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = pen(image);
		Random random = new Random(7);
		for (int i = 0; i < 26; i++) {
			int x = 6 + random.nextInt(GROUND_SIZE - 16);
			int y = 8 + random.nextInt(GROUND_SIZE - 16);
			if (i % 5 == 0) {
				g.setColor(new Color(92, 100, 96));
				g.fillOval(x, y, 7, 5);
			} else {
				g.setColor(new Color(66, 88, 62));
				g.drawLine(x, y, x - 2, y - 5);
				g.drawLine(x + 2, y, x + 2, y - 6);
				g.drawLine(x + 4, y, x + 6, y - 5);
			}
		}
		g.dispose();
		return image;
	}

	private static Graphics2D pen(BufferedImage image) {
		Graphics2D g = image.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		return g;
	}
}
