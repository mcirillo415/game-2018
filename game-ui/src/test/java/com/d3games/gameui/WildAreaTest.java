package com.d3games.gameui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;

import org.junit.After;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.map.GameMap;
import com.d3games.engine.map.MapCreator;
import com.d3games.engine.map.WildGrass;

public class WildAreaTest {
	static final File MANIFEST = new File(
			"../pokemon-clone/pokemon-clone-core/src/main/resources/com/d3games/pokemon/world3/manifest.txt");

	@After
	public void cleanup() {
		GameManager.getInstance().reset();
	}

	@Test
	public void everyRoomWithTallGrassHasWildCreatures() throws Exception {
		GameManager.getInstance().reset();
		MapCreator.getInstance().generateWorld(MANIFEST);
		for (GameMap map : GameManager.getInstance().getAll())
			for (int x = 0; x < map.getWidth(); x++)
				for (int y = 0; y < map.getHeight(); y++)
					if (map.get(x, y) instanceof WildGrass)
						assertNotNull(map.getRoomName(), WildArea.forRoom(map.getRoomName()));
	}

	@Test
	public void creaturesStayInTheirLevelRangeAndUnevolved() {
		for (int i = 0; i < 200; i++) {
			EnemyType type = WildArea.GLACIER_CAVE.randomSpecies();
			Combatant wild = WildArea.GLACIER_CAVE.newCombatant(type);
			assertTrue(wild.getLevel() == 7 || wild.getLevel() == 8);
			assertEquals(type, EnemyType.fromDisplayName(wild.getName()));
		}
		assertNull(WildArea.forRoom("town"));
	}
}
