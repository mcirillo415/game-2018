package com.d3games.gameui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.map.GameMap;
import com.d3games.engine.map.MapCreator;
import com.d3games.engine.map.NPC;
import com.d3games.engine.map.Space;
import com.d3games.engine.map.TransitLine;
import com.d3games.engine.map.TransitNPC;
import com.d3games.engine.map.Unit;

/** Checks that the shipped rooms and the game code agree with each other. */
public class WorldTest {
	private final GameManager game = GameManager.getInstance();

	@Before
	public void setup() throws Exception {
		game.reset();
		MapCreator.getInstance().generateWorld(WildAreaTest.MANIFEST);
	}

	@After
	public void cleanup() {
		game.reset();
	}

	private static List<Unit> tilesOf(GameMap map) {
		List<Unit> tiles = new ArrayList<Unit>();
		for (int x = 0; x < map.getWidth(); x++)
			for (int y = 0; y < map.getHeight(); y++)
				tiles.add(map.get(x, y));
		return tiles;
	}

	@Test
	public void everyTileStyleAndThemeHasAPicture() {
		for (GameMap map : game.getAll()) {
			assertNotNull(map.getRoomName(), TileArt.ground(map.getTheme(), 0, 0));
			for (Unit unit : tilesOf(map))
				if (unit.getStyle() != null && !"gate".equals(unit.getStyle()))
					assertNotNull(map.getRoomName() + " " + unit.getStyle(), TileArt.image(unit.getStyle(), 0, 0, 0));
		}
	}

	@Test
	public void everyTrainerWaitsAloneInTheirRoom() {
		for (TrainerType trainer : TrainerType.values()) {
			int waiting = 0;
			for (GameMap map : game.getAll()) {
				if (TrainerType.forRoomId(map.getId()) != trainer)
					continue;
				for (Unit unit : tilesOf(map))
					if (unit.getCharacter() instanceof NPC && ((NPC) unit.getCharacter()).initiatesBattle())
						waiting++;
			}
			assertEquals(trainer.name(), 1, waiting);
		}
	}

	@Test
	public void everyStopHasRoomToGetOff() {
		for (TransitLine line : TransitLine.values()) {
			assertTrue(TransitNPC.stopsOf(line).size() >= 6);
			for (TransitNPC stop : TransitNPC.stopsOf(line)) {
				assertEquals(stop.getMap().getRoomName(), Space.class, stop.getArrival().getClass());
				assertFalse(stop.getMap().getRoomName(), stop.getArrival().hasCharacter());
			}
		}
	}
}
