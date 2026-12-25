package com.d3games.survivors.world;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.Test;

public class SpatialGridTest {

	@Test
	public void findsEverythingInRangeAndNothingTwice() {
		Random random = new Random(1);
		List<Enemy> enemies = new ArrayList<>();
		for (int i = 0; i < 800; i++)
			enemies.add(new Enemy(EnemyKind.GRUNT, random.nextDouble() * 4000 - 2000,
					random.nextDouble() * 4000 - 2000, 0, 20));
		SpatialGrid<Enemy> grid = new SpatialGrid<>(48);
		grid.rebuild(enemies);

		for (int i = 0; i < 200; i++) {
			Enemy center = enemies.get(i);
			List<Enemy> found = new ArrayList<>();
			grid.forEachNear(center.getX(), center.getY(), 100, found::add);
			Set<Enemy> unique = new HashSet<>(found);
			assertEquals(unique.size(), found.size());
			for (Enemy enemy : enemies)
				if (center.distanceTo(enemy) <= 100)
					assertTrue(unique.contains(enemy));
		}
	}
}
