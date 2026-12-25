package com.d3games.gameui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

import org.junit.After;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Evolution;
import com.d3games.engine.battle.Learnset;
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

	@Test
	public void everySpeciesIsCompleteAndEvolves() {
		Set<EnemyType> metInTheWild = new HashSet<EnemyType>();
		for (WildArea area : WildArea.values())
			for (int i = 0; i < 1000; i++) {
				EnemyType type = area.randomSpecies();
				metInTheWild.add(type);
				Evolution evolution = Evolution.of(area.newCombatant(type).getName());
				assertNotNull(type.name(), evolution);
				assertNotNull(evolution.getIntoName(), EnemyType.fromDisplayName(evolution.getIntoName()));
			}
		assertEquals(20, metInTheWild.size());
		for (EnemyType type : EnemyType.values()) {
			Combatant creature = type.newCombatant();
			assertEquals(type, EnemyType.fromDisplayName(creature.getName()));
			assertTrue(type.name(), Learnset.of(creature.getName()).upTo(10).size() >= 7);
			assertNotNull(type.name(), EnemyType.class.getResource(type.getImagePath()));
			if (metInTheWild.contains(type)) {
				Evolution evolution = Evolution.of(creature.getName());
				EnemyType evolved = EnemyType.fromDisplayName(evolution.getIntoName());
				assertEquals(evolution.getLevel(), evolved.newCombatant().getLevel());
				assertEquals(creature.getElementType(), evolved.newCombatant().getElementType());
			}
		}
	}
}
