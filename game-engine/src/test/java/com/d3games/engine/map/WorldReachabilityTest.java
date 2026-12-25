package com.d3games.engine.map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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

	/** Ledges and pads only go one way, so make sure none of them strands the player. */
	@Test
	public void thereIsAlwaysAWayBackFromLedgesAndTeleporters() {
		Unit start = game.getPlayer().pos;
		explore(start); // collects the keys and beats the trainers
		for (GameMap map : game.getAll())
			for (int x = 0; x < map.getWidth(); x++)
				for (int y = 0; y < map.getHeight(); y++) {
					Unit unit = map.get(x, y);
					Unit landing = unit instanceof Teleporter ? ((Teleporter) unit).getTarget()
							: unit instanceof Ledge ? unit.getAdjacent(((Ledge) unit).getDirection()) : null;
					if (landing != null)
						assertTrue(map.getRoomName() + " " + x + "," + y, explore(landing).contains(start));
				}
	}

	/** Tries every way of pushing the boulders around: the player must always be able to get out again. */
	@Test
	public void bouldersCanNeverShutThePlayerIn() {
		pushBouldersEveryWay();
		explore(game.getPlayer().pos); // opens every gate, so there are more ways to come in
		pushBouldersEveryWay();
	}

	private void pushBouldersEveryWay() {
		for (GameMap map : game.getAll()) {
			if (map.getBoulders().isEmpty())
				continue;
			List<Unit> boulders = new ArrayList<Unit>();
			for (Boulder boulder : map.getBoulders())
				boulders.add(boulder.getHome());

			// Every arrangement that can come up, and which ones lead to it. A position is the player, then the boulders.
			Map<List<Unit>, List<List<Unit>>> cameFrom = new HashMap<List<Unit>, List<List<Unit>>>();
			Deque<List<Unit>> queue = new ArrayDeque<List<Unit>>();
			Deque<List<Unit>> canLeave = new ArrayDeque<List<Unit>>();
			for (int x = 0; x < map.getWidth(); x++)
				for (int y = 0; y < map.getHeight(); y++)
					if (map.get(x, y).getClass() == Space.class && isBesideDoor(map.get(x, y))) {
						List<Unit> entry = new ArrayList<Unit>();
						entry.add(map.get(x, y));
						entry.addAll(boulders);
						cameFrom.put(entry, new ArrayList<List<Unit>>());
						queue.add(entry);
					}
			assertFalse(queue.isEmpty());
			while (!queue.isEmpty()) {
				List<Unit> position = queue.poll();
				if (isBesideDoor(position.get(0)))
					canLeave.add(position);
				for (Direction direction : Direction.values()) {
					List<Unit> next = step(position, direction);
					if (next == null)
						continue;
					if (!cameFrom.containsKey(next)) {
						cameFrom.put(next, new ArrayList<List<Unit>>());
						queue.add(next);
					}
					cameFrom.get(next).add(position);
				}
			}

			Set<List<Unit>> safe = new HashSet<List<Unit>>(canLeave);
			while (!canLeave.isEmpty())
				for (List<Unit> earlier : cameFrom.get(canLeave.poll()))
					if (safe.add(earlier))
						canLeave.add(earlier);
			assertTrue(map.getRoomName() + " was never pushed around", cameFrom.size() > map.getWidth() * map.getHeight());
			assertEquals(map.getRoomName(), cameFrom.size(), safe.size());
		}
	}

	/** The position after one step inside the room, or null if the step is blocked. */
	private static List<Unit> step(List<Unit> position, Direction direction) {
		Unit next = position.get(0).getAdjacent(direction);
		List<Unit> after = new ArrayList<Unit>(position);
		int pushed = position.subList(1, position.size()).indexOf(next) + 1;
		if (pushed > 0) {
			Unit beyond = next.getAdjacent(direction);
			if (!Boulder.canRollOnto(beyond) || position.subList(1, position.size()).contains(beyond)
					|| isCharacter(beyond))
				return null;
			after.set(pushed, beyond);
		}
		if (next instanceof Ledge) {
			if (((Ledge) next).getDirection() != direction)
				return null;
			next = next.getAdjacent(direction);
		}
		if (next instanceof Teleporter)
			next = ((Teleporter) next).getTarget();
		if (next instanceof Obstacle || next instanceof Door || isCharacter(next)
				|| next.getMap() != position.get(0).getMap())
			return null;
		after.set(0, next);
		return after;
	}

	private static boolean isCharacter(Unit unit) {
		return unit.hasCharacter() && !(unit.getCharacter() instanceof Boulder);
	}

	private static boolean isBesideDoor(Unit unit) {
		for (Direction direction : Direction.values())
			if (unit.getAdjacent(direction) instanceof Door && !((Door) unit.getAdjacent(direction)).isLocked())
				return true;
		return false;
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
					if (next instanceof Ledge) {
						reached.add(next);
						if (((Ledge) next).getDirection() != direction)
							continue;
						next = next.getAdjacent(direction);
					}
					if (next.getCharacter() instanceof Boulder && !canRoll(next, direction))
						continue;
					if (next instanceof Obstacle)
						continue;
					// A pad already known as a landing spot still has to be followed when stepped on.
					boolean isNew = visit(next, reached);
					if (!isNew && !(next instanceof Teleporter))
						continue;
					if (next instanceof Teleporter) {
						next = ((Teleporter) next).getTarget();
						if (!reached.add(next))
							continue;
					}
					if (next instanceof Door) {
						if (((Door) next).isLocked())
							continue;
						next = ((Door) next).getTarget();
						if (!reached.add(next))
							continue;
					}
					if (!next.hasCharacter() || next == start || next.getCharacter() instanceof Boulder)
						queue.add(next);
				}
			}
		} while (reached.size() > before);
		return reached;
	}

	private static boolean canRoll(Unit boulder, Direction direction) {
		Unit beyond = boulder.getAdjacent(direction);
		return Boulder.canRollOnto(beyond) && !beyond.hasCharacter();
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
