package com.d3games.engine;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.ElementType;
import com.d3games.engine.battle.Move;
import com.d3games.engine.battle.Party;
import com.d3games.engine.battle.Stat;
import com.d3games.engine.battle.StatusEffect;
import com.d3games.engine.item.Inventory;
import com.d3games.engine.item.ItemType;
import com.d3games.engine.item.KeyRing;
import com.d3games.engine.item.Wallet;
import com.d3games.engine.map.Boulder;
import com.d3games.engine.map.GameMap;
import com.d3games.engine.map.ItemPickup;
import com.d3games.engine.map.MapCoordinate;
import com.d3games.engine.map.Obstacle;
import com.d3games.engine.map.Player;
import com.d3games.engine.map.Space;
import com.d3games.engine.map.Unit;

public class SaveManager {
	private static SaveManager instance;

	private SaveManager() {
	}

	/** The game's one save, in the folder it is started from. */
	public static final File SAVE_FILE = new File("save.txt");

	public static SaveManager getInstance() {
		if (instance == null)
			instance = new SaveManager();
		return instance;
	}

	public void save(File file) throws IOException {
		GameManager gameManager = GameManager.getInstance();
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
			Player player = gameManager.getPlayer();
			writer.write("player=" + player.getMap().getId() + "," + player.getXPos() + "," + player.getYPos());
			writer.newLine();

			writer.write("wallet=" + gameManager.getWallet().getBalance());
			writer.newLine();

			StringBuilder inventoryLine = new StringBuilder("inventory=");
			for (ItemType type : ItemType.values()) {
				if (inventoryLine.charAt(inventoryLine.length() - 1) != '=')
					inventoryLine.append(",");
				inventoryLine.append(type.name()).append(":").append(gameManager.getInventory().getCount(type));
			}
			writer.write(inventoryLine.toString());
			writer.newLine();

			Party party = gameManager.getParty();
			List<Combatant> members = party.getMembers();
			writer.write("party.active=" + members.indexOf(party.getActive()));
			writer.newLine();

			writeCreatures(writer, "party", members);
			writeCreatures(writer, "box", gameManager.getStorage());

			for (MapCoordinate pickup : gameManager.getCollectedPickups()) {
				writer.write("collected=" + pickup.mapId + "," + pickup.x + "," + pickup.y);
				writer.newLine();
			}

			for (MapCoordinate npc : gameManager.getDefeatedNpcs()) {
				writer.write("defeated=" + npc.mapId + "," + npc.x + "," + npc.y);
				writer.newLine();
			}

			for (GameMap map : gameManager.getAll()) {
				for (Boulder boulder : map.getBoulders()) {
					Unit home = boulder.getHome();
					Unit pos = boulder.getPos();
					if (pos == home)
						continue;
					writer.write("boulder=" + map.getId() + "," + home.getX() + "," + home.getY() + ","
							+ pos.getX() + "," + pos.getY());
					writer.newLine();
				}
			}

			for (int mapId : gameManager.getVisitedMaps()) {
				writer.write("visited=" + mapId);
				writer.newLine();
			}

			for (String keyName : gameManager.getKeyRing().getAll()) {
				writer.write("key=" + keyName);
				writer.newLine();
			}
		}
	}

	public void load(File file) throws IOException {
		String playerLine = null;
		String walletLine = null;
		String inventoryLine = null;
		int activeIndex = 0;
		CreatureLines partyLines = new CreatureLines();
		CreatureLines boxLines = new CreatureLines();
		List<String> collectedLines = new ArrayList<String>();
		List<String> defeatedLines = new ArrayList<String>();
		List<String> keyLines = new ArrayList<String>();
		List<String> boulderLines = new ArrayList<String>();
		List<Integer> visitedMaps = new ArrayList<Integer>();

		try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
			String line;
			while ((line = reader.readLine()) != null) {
				int splitIndex = line.indexOf('=');
				if (splitIndex < 0)
					continue;
				String key = line.substring(0, splitIndex);
				String value = line.substring(splitIndex + 1);
				if ("player".equals(key)) {
					playerLine = value;
				} else if ("wallet".equals(key)) {
					walletLine = value;
				} else if ("inventory".equals(key)) {
					inventoryLine = value;
				} else if ("party.active".equals(key)) {
					activeIndex = Integer.parseInt(value);
				} else if (key.startsWith("party.")) {
					partyLines.add(key.substring("party.".length()), value);
				} else if (key.startsWith("box.")) {
					boxLines.add(key.substring("box.".length()), value);
				} else if ("collected".equals(key)) {
					collectedLines.add(value);
				} else if ("defeated".equals(key)) {
					defeatedLines.add(value);
				} else if ("boulder".equals(key)) {
					boulderLines.add(value);
				} else if ("visited".equals(key)) {
					visitedMaps.add(Integer.parseInt(value));
				} else if ("key".equals(key)) {
					keyLines.add(value);
				}
			}
		}

		GameManager gameManager = GameManager.getInstance();

		List<Combatant> members = partyLines.parse();
		Party party = new Party(members.get(0));
		for (int i = 1; i < members.size(); i++)
			party.add(members.get(i));
		party.setActiveIndex(activeIndex);
		gameManager.setParty(party);
		gameManager.getStorage().clear();
		gameManager.getStorage().addAll(boxLines.parse());

		Inventory inventory = new Inventory();
		for (String entry : inventoryLine.split(",")) {
			String[] parts = entry.split(":");
			inventory.setCount(ItemType.valueOf(parts[0]), Integer.parseInt(parts[1]));
		}
		gameManager.setInventory(inventory);

		Wallet wallet = new Wallet();
		wallet.add(Integer.parseInt(walletLine));
		gameManager.setWallet(wallet);

		gameManager.clearCollectedPickups();
		for (String collectedLine : collectedLines) {
			String[] parts = collectedLine.split(",");
			int mapId = Integer.parseInt(parts[0]);
			int x = Integer.parseInt(parts[1]);
			int y = Integer.parseInt(parts[2]);
			// A save from before the map was changed can point at what is now a wall or a door.
			Unit savedTile = gameManager.get(mapId).get(x, y);
			if (savedTile instanceof ItemPickup) {
				Space collectedTile = new Space();
				collectedTile.setStyle(savedTile.getStyle());
				gameManager.get(mapId).replace(collectedTile, x, y);
			}
			gameManager.recordPickupCollected(mapId, x, y);
		}

		gameManager.clearDefeatedNpcs();
		for (String defeatedLine : defeatedLines) {
			String[] parts = defeatedLine.split(",");
			gameManager.recordNpcDefeated(new MapCoordinate(
					Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2])));
		}

		KeyRing keyRing = new KeyRing();
		for (String keyName : keyLines)
			keyRing.add(keyName);
		gameManager.setKeyRing(keyRing);

		// Boulders make way for the player to be placed, then go where they were when the game was saved.
		for (GameMap map : gameManager.getAll())
			for (Boulder boulder : map.getBoulders())
				boulder.lift();

		String[] playerParts = playerLine.split(",");
		int playerMapId = Integer.parseInt(playerParts[0]);
		int playerX = Integer.parseInt(playerParts[1]);
		int playerY = Integer.parseInt(playerParts[2]);
		Unit savedPosition = gameManager.get(playerMapId).get(playerX, playerY);
		if (canStandOn(savedPosition, gameManager.getPlayer()))
			gameManager.getPlayer().setPos(savedPosition);

		gameManager.getVisitedMaps().clear();
		gameManager.getVisitedMaps().addAll(visitedMaps);
		gameManager.recordVisited(gameManager.getPlayer().getMap().getId());

		for (GameMap map : gameManager.getAll())
			map.resetBoulders();
		for (String boulderLine : boulderLines) {
			String[] parts = boulderLine.split(",");
			GameMap map = gameManager.get(Integer.parseInt(parts[0]));
			Unit home = map.get(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
			for (Boulder boulder : map.getBoulders())
				if (boulder.getHome() == home)
					boulder.placeAt(map.get(Integer.parseInt(parts[3]), Integer.parseInt(parts[4])));
		}
	}

	/** Writes creatures as "prefix.member" lines, each followed by its usable and spare moves. */
	private static void writeCreatures(BufferedWriter writer, String prefix, List<Combatant> creatures)
			throws IOException {
		for (int i = 0; i < creatures.size(); i++) {
			Combatant member = creatures.get(i);
			writer.write(prefix + ".member=" + member.getName() + "," + member.getLevel() + ","
					+ member.getMaximumHealth() + "," + member.getAttackPower() + "," + member.getDefense() + ","
					+ member.getHealth() + "," + member.getExperience() + "," + member.getElementType() + ","
					+ member.getStatus());
			writer.newLine();
			for (Move move : member.getMoves()) {
				writer.write(prefix + ".move=" + i + "," + formatMove(move));
				writer.newLine();
			}
			for (Move move : member.getKnownMoves()) {
				if (member.getMoves().contains(move))
					continue;
				writer.write(prefix + ".known=" + i + "," + formatMove(move));
				writer.newLine();
			}
		}
	}

	/** Gathers the lines written by writeCreatures, to be turned back into creatures. */
	private static final class CreatureLines {
		private final List<String> members = new ArrayList<String>();
		private final Map<Integer, List<String>> moves = new HashMap<Integer, List<String>>();
		private final Map<Integer, List<String>> known = new HashMap<Integer, List<String>>();

		private void add(String kind, String value) {
			if ("member".equals(kind)) {
				members.add(value);
				return;
			}
			int commaIndex = value.indexOf(',');
			int memberIndex = Integer.parseInt(value.substring(0, commaIndex));
			("move".equals(kind) ? moves : known).computeIfAbsent(memberIndex, index -> new ArrayList<String>())
					.add(value.substring(commaIndex + 1));
		}

		private List<Combatant> parse() {
			List<Combatant> creatures = new ArrayList<Combatant>();
			for (int i = 0; i < members.size(); i++) {
				String[] parts = members.get(i).split(",");
				Combatant combatant = new Combatant(parts[0], Integer.parseInt(parts[2]),
						Integer.parseInt(parts[3]), Integer.parseInt(parts[4]), Integer.parseInt(parts[1]));
				combatant.setElementType(ElementType.valueOf(parts[7]));
				combatant.setHealth(Integer.parseInt(parts[5]));
				combatant.setExperience(Integer.parseInt(parts[6]));
				if (parts.length > 8)
					combatant.setStatus(StatusEffect.valueOf(parts[8]));

				List<Move> usable = parseMoves(moves.get(i));
				if (!usable.isEmpty())
					combatant.setMoves(usable);
				for (Move move : parseMoves(known.get(i)))
					combatant.learnMove(move);
				// A save from before moves were learned by level still gets the ones it has earned.
				combatant.learnMovesForLevel();
				creatures.add(combatant);
			}
			return creatures;
		}
	}

	private static String formatMove(Move move) {
		return move.getName() + "," + move.getElementType() + ","
				+ move.getDamageMultiplier() + "," + move.getRecoilFraction() + ","
				+ move.getLifestealFraction() + "," + move.getEvadeChance() + ","
				+ move.getInflictedStatus() + "," + move.getStatusChance() + ","
				+ move.getHealFraction() + "," + move.curesStatus() + ","
				+ move.getChangedStat() + "," + move.getStatStages();
	}

	/** Reads moves back; fields missing from an older save fall back to having no such effect. */
	private static List<Move> parseMoves(List<String> lines) {
		List<Move> moves = new ArrayList<Move>();
		if (lines == null)
			return moves;
		for (String line : lines) {
			String[] parts = line.split(",");
			boolean hasSupportEffects = parts.length > 11;
			moves.add(new Move(parts[0], ElementType.valueOf(parts[1]),
					Double.parseDouble(parts[2]), Double.parseDouble(parts[3]),
					Double.parseDouble(parts[4]), Double.parseDouble(parts[5]),
					parts.length > 6 ? StatusEffect.valueOf(parts[6]) : StatusEffect.NONE,
					parts.length > 7 ? Double.parseDouble(parts[7]) : 0,
					hasSupportEffects ? Double.parseDouble(parts[8]) : 0,
					hasSupportEffects && Boolean.parseBoolean(parts[9]),
					hasSupportEffects ? Stat.valueOf(parts[10]) : Stat.ATTACK,
					hasSupportEffects ? Integer.parseInt(parts[11]) : 0));
		}
		return moves;
	}

	/** False when the map has changed since the save and something else is there now. */
	private static boolean canStandOn(Unit tile, Player player) {
		return tile != null && !(tile instanceof Obstacle)
				&& (!tile.hasCharacter() || tile.getCharacter() == player);
	}
}
