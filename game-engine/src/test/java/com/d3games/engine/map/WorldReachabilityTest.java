package com.d3games.engine.map;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.d3games.engine.GameManager;
import com.d3games.engine.InvalidMoveException;

/** Walks the real world the way a player would, to catch dead ends whenever its rooms are edited. */
public class WorldReachabilityTest {
	private static final File MANIFEST = new File(
			"../pokemon-clone/pokemon-clone-core/src/main/resources/com/d3games/pokemon/world3/manifest.txt");

	private final GameManager game = GameManager.getInstance();

	@Before
	public void setup() throws Exception {
		game.reset();
		MapCreator.getInstance().generateWorld(MANIFEST);
	}

	@After
	public void cleanup() {
		game.reset();
	}

	@Test
	public void everyRoomPickupAndCharacterCanBeReached() {
		Set<Unit> reached = explore(game.getPlayer().pos);
		List<String> missed = new ArrayList<String>();
		for (GameMap map : game.getAll())
			for (int x = 0; x < map.getWidth(); x++)
				for (int y = 0; y < map.getHeight(); y++) {
					Unit unit = map.get(x, y);
					if (unit == null)
						continue;
					boolean matters = unit instanceof Door || unit instanceof ItemPickup || unit.hasCharacter();
					boolean usable = unit.hasHiddenItem() || "storage_box".equals(unit.getStyle());
					if (usable && !hasReachedNeighbour(unit, reached))
						missed.add(map.getRoomName() + " " + x + "," + y + " object");
					if (matters && !reached.contains(unit))
						missed.add(map.getRoomName() + " " + x + "," + y + " " + unit.getClass().getSimpleName());
				}
		assertTrue("Unreachable: " + missed, missed.isEmpty());
	}

	@Test
	public void everyRoomIsNamedAndNoDoorLandsOnAnotherDoorOrCharacter() {
		for (GameMap map : game.getAll()) {
			assertTrue(map.getRoomName() != null);
			for (int x = 0; x < map.getWidth(); x++)
				for (int y = 0; y < map.getHeight(); y++)
					if (map.get(x, y) instanceof Door) {
						Unit landing = ((Door) map.get(x, y)).getTarget();
						String door = map.getRoomName() + " " + x + "," + y;
						assertTrue(door, landing instanceof Space);
						assertFalse(door, landing.hasCharacter() && landing.getCharacter() != game.getPlayer());
					}
		}
	}

	private static boolean hasReachedNeighbour(Unit unit, Set<Unit> reached) {
		for (int[] step : new int[][] { { 0, 1 }, { 0, -1 }, { 1, 0 }, { -1, 0 } }) {
			Unit neighbour = unit.getMap().get(unit.getX() + step[0], unit.getY() + step[1]);
			if (reached.contains(neighbour) && !neighbour.hasCharacter())
				return true;
		}
		return false;
	}

	/** Flood-fills from the start, taking keys and beating trainers as they are met, until nothing new opens. */
	private Set<Unit> explore(Unit start) {
		Set<Unit> reached = new HashSet<Unit>();
		int before;
		do {
			before = reached.size();
			reached.clear();
			Deque<Unit> queue = new ArrayDeque<Unit>();
			reached.add(start);
			queue.add(start);
			while (!queue.isEmpty()) {
				Unit unit = queue.poll();
				for (Direction direction : Direction.values()) {
					Unit next;
					try {
						next = unit.getAdjacent(direction);
					} catch (InvalidMoveException edgeOfRoom) {
						continue;
					}
					if (next instanceof Obstacle || !visit(next, reached))
						continue;
					if (next instanceof Door) {
						if (((Door) next).isLocked())
							continue;
						next = ((Door) next).getTarget();
						if (!reached.add(next))
							continue;
					}
					if (!next.hasCharacter() || next == start)
						queue.add(next);
				}
			}
		} while (reached.size() > before);
		return reached;
	}

	private boolean visit(Unit unit, Set<Unit> reached) {
		if (!reached.add(unit))
			return false;
		if (unit instanceof ItemPickup && ((ItemPickup) unit).getKeyName() != null)
			game.getKeyRing().add(((ItemPickup) unit).getKeyName());
		if (unit.hasCharacter() && unit != game.getPlayer().pos)
			game.recordNpcDefeated(new MapCoordinate(unit.getMap().getId(), unit.getX(), unit.getY()));
		return true;
	}
}
