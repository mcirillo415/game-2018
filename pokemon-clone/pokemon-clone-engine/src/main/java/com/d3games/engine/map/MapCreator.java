package com.d3games.engine.map;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

import com.d3games.engine.GameManager;
import com.d3games.engine.item.Reward;

public class MapCreator {
	private static MapCreator mc;

	private MapCreator() {

	}

	public static MapCreator getInstance() {
		if (mc == null)
			mc = new MapCreator();
		return mc;
	}

	public void generateWorld(File manifestFile) throws IOException {
		generateWorld(manifestFile.toURI().toURL());
	}

	/** Loads a world by URL, so it can come from inside a packaged jar as well as from a folder. */
	public void generateWorld(URL manifest) throws IOException {
		Map<String, Integer> roomNameToId = new HashMap<String, Integer>();
		Map<String, URL> roomFiles = new LinkedHashMap<String, URL>();
		try (Scanner manifestScanner = open(manifest)) {
			while (manifestScanner.hasNextLine()) {
				String manifestLine = manifestScanner.nextLine().trim();
				if (manifestLine.isEmpty() || manifestLine.indexOf('=') < 0)
					continue;
				String[] parts = manifestLine.split("=", 2);
				roomFiles.put(parts[0].trim(), new URL(manifest, parts[1].trim()));
			}
		}
		// Every room is created before anything is placed, so a door can name a room listed after its own.
		for (boolean creatingRooms : new boolean[] { true, false }) {
			for (Map.Entry<String, URL> room : roomFiles.entrySet()) {
				try (Scanner roomScanner = open(room.getValue())) {
					while (roomScanner.hasNextLine()) {
						String line = roomScanner.nextLine();
						if (line.startsWith("m") == creatingRooms)
							parseLine(line, room.getValue(), room.getKey(), roomNameToId);
					}
				}
			}
		}
	}

	private static Scanner open(URL url) throws IOException {
		return new Scanner(url.openStream(), "UTF-8");
	}

	private static String fileName(URL url) {
		return url.getPath().substring(url.getPath().lastIndexOf('/') + 1);
	}

	private void parseLine(String line, URL world, String roomName, Map<String, Integer> roomNameToId) {
		GameManager gameManager = GameManager.getInstance();
		if (line.trim().isEmpty())
			return;
		String[] values = line.split(",");
		char type = values[0].charAt(0);
		int mapRef;
		int x;
		int y;
		int valueOffset;
		if (values[0].length() > 1) {
			mapRef = Integer.parseInt(values[0].substring(1));
			x = Integer.parseInt(values[1]);
			y = Integer.parseInt(values[2]);
			valueOffset = 3;
		} else {
			mapRef = Integer.parseInt(values[1]);
			x = Integer.parseInt(values[2]);
			y = Integer.parseInt(values[3]);
			valueOffset = 4;
		}
		if (type == 'm') {
			GameMap newMap = new GameMap(fileName(world), mapRef, x, y);
			gameManager.add(newMap);
			if (roomName != null) {
				newMap.setRoomName(roomName);
				roomNameToId.put(roomName, mapRef);
			}
			if (values.length > valueOffset)
				newMap.setTheme(values[valueOffset]);
		} else if (type == 't') {
			gameManager.get(mapRef).get(x, y).setStyle(values[valueOffset]);
		} else if (type == 's') {
			gameManager.get(mapRef).add(new Space(), x, y);
		} else if (type == 'o') {
			gameManager.get(mapRef).add(new Obstacle(), x, y);
		} else if (type == 'w') {
			double chance = values.length > valueOffset
					? Double.parseDouble(values[valueOffset])
					: WildGrass.ALWAYS_ENCOUNTER;
			gameManager.get(mapRef).add(new WildGrass(chance), x, y);
		} else if (type == 'd') {
			int targetRef = resolveMapRef(values[valueOffset], roomNameToId);
			int targetX = Integer.parseInt(values[valueOffset + 1]);
			int targetY = Integer.parseInt(values[valueOffset + 2]);
			Door door = new Door(targetRef, targetX, targetY);
			int lockOffset = valueOffset + 3;
			if (values.length > lockOffset) {
				String lockKind = values[lockOffset];
				if ("KEY".equals(lockKind)) {
					door.setKeyLock(values[lockOffset + 1]);
				} else if ("NPC".equals(lockKind)) {
					int npcMapId = resolveMapRef(values[lockOffset + 1], roomNameToId);
					int npcX = Integer.parseInt(values[lockOffset + 2]);
					int npcY = Integer.parseInt(values[lockOffset + 3]);
					door.setNpcLock(new MapCoordinate(npcMapId, npcX, npcY));
				}
			}
			gameManager.get(mapRef).add(door, x, y);
		} else if (type == 'x') {
			gameManager.get(mapRef).add(new Teleporter(resolveMapRef(values[valueOffset], roomNameToId),
					Integer.parseInt(values[valueOffset + 1]), Integer.parseInt(values[valueOffset + 2])), x, y);
		} else if (type == 'l') {
			gameManager.get(mapRef).add(new Ledge(Direction.valueOf(values[valueOffset])), x, y);
		} else if (type == 'z') {
			gameManager.get(mapRef).add(new HazardTile(Integer.parseInt(values[valueOffset])), x, y);
		} else if (type == 'b') {
			new Boulder(gameManager.get(mapRef).get(x, y));
		} else if (type == 'p') {
			gameManager.setPlayer(new Player(gameManager.get(mapRef).get(x, y)));
		} else if (type == 'n') {
			boolean initiatesBattle = values.length <= valueOffset
					|| Boolean.parseBoolean(values[valueOffset]);
			new NPC(gameManager.get(mapRef).get(x, y), initiatesBattle);
		} else if (type == 'i') {
			String kind = values[valueOffset];
			int amount = Integer.parseInt(values[valueOffset + 1]);
			gameManager.get(mapRef).add(new ItemPickup(kind, amount), x, y);
		} else if (type == 'k') {
			new ShopNPC(gameManager.get(mapRef).get(x, y));
		} else if (type == 'v') {
			String dialogue = String.join(",", Arrays.copyOfRange(values, valueOffset, values.length));
			new DialogueNPC(gameManager.get(mapRef).get(x, y), dialogue);
		} else if (type == 'q') {
			Reward reward = new Reward(values[valueOffset + 2], Integer.parseInt(values[valueOffset + 3]));
			String request = String.join(",", Arrays.copyOfRange(values, valueOffset + 4, values.length));
			new QuestNPC(gameManager.get(mapRef).get(x, y), values[valueOffset],
					Integer.parseInt(values[valueOffset + 1]), reward, request);
		} else if (type == 'f') {
			gameManager.get(mapRef).get(x, y).setHiddenItem(
					new Reward(values[valueOffset], Integer.parseInt(values[valueOffset + 1])));
		} else if (type == 'r') {
			new TransitNPC(gameManager.get(mapRef).get(x, y), TransitLine.valueOf(values[valueOffset]),
					Integer.parseInt(values[valueOffset + 1]), Integer.parseInt(values[valueOffset + 2]));
		} else if (type == 'a') {
			gameManager.get(mapRef).get(x, y).setSignText(
					String.join(",", Arrays.copyOfRange(values, valueOffset, values.length)));
		} else if (type == 'h') {
			new HealerNPC(gameManager.get(mapRef).get(x, y));
		}
	}

	private int resolveMapRef(String token, Map<String, Integer> roomNameToId) {
		try {
			return Integer.parseInt(token);
		} catch (NumberFormatException ex) {
			Integer resolved = roomNameToId.get(token);
			if (resolved == null)
				throw new IllegalArgumentException("Unknown map reference: " + token);
			return resolved;
		}
	}
}
