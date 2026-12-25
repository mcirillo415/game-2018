package com.d3games.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import com.d3games.engine.battle.Battle;
import com.d3games.engine.battle.Combatant;
import com.d3games.engine.battle.Party;
import com.d3games.engine.item.Inventory;
import com.d3games.engine.item.KeyRing;
import com.d3games.engine.item.Wallet;
import com.d3games.engine.map.GameMap;
import com.d3games.engine.map.MapCoordinate;
import com.d3games.engine.map.Player;
import com.d3games.toolkit.menu.Menu;

public class GameManager {
	private static final int STARTING_BONES = 20;
	public static final String PLAYER_NAME = "Player";

	private static GameManager manager;

	/**
	 * Every piece of state a running game session touches, held as one object so {@link #reset()}
	 * can wipe it in a single assignment instead of nulling out fields one by one - a list that has
	 * repeatedly drifted out of sync as new state was added over time, silently leaking stale state
	 * between tests (and, in principle, between games) until each leak was found and patched by hand.
	 */
	private static final class GameState {
		private List<GameMap> maps = new ArrayList<GameMap>();
		private Player player;
		private Party party;
		private Inventory inventory;
		private Wallet wallet;
		private Battle battle;
		private Menu mainMenu;
		private Menu battleMenu;
		private Menu activeMenu;
		private boolean battlePending;
		private boolean pendingBattleEscapable = true;
		private Menu pendingMenu;
		private List<Combatant> storage = new ArrayList<Combatant>();
		private String pendingMessage;
		private List<MapCoordinate> collectedPickups = new ArrayList<MapCoordinate>();
		private List<MapCoordinate> defeatedNpcs = new ArrayList<MapCoordinate>();
		private Set<Integer> visitedMaps = new TreeSet<Integer>();
		private KeyRing keyRing;
		private MapCoordinate pendingSourceNpc;
	}

	private GameState state = new GameState();

	private GameManager() {

	}

	public static GameManager getInstance() {
		if (manager == null)
			manager = new GameManager();
		return manager;
	}

	/**
	 * Wipes every piece of session state back to a pristine, just-started slate: a fresh
	 * {@link GameState}, so no field can be forgotten the way a hand-maintained list of resets could
	 * be. Used to isolate tests from each other, and equally suited to backing a future "new game"
	 * option should one ever be added.
	 */
	public void reset() {
		state = new GameState();
	}

	public void add(GameMap map) {
		state.maps.add(map);
	}

	public GameMap get(int i) {
		return state.maps.get(i);
	}

	public List<GameMap> getAll() {
		return state.maps;
	}

	public Player getPlayer() {
		return state.player;
	}

	public void setPlayer(Player player) {
		state.player = player;
		recordVisited(player.getMap().getId());
	}

	/** Remembers a room the player has been to, so that buses and trains will go there. */
	public void recordVisited(int mapId) {
		state.visitedMaps.add(mapId);
	}

	public boolean isVisited(int mapId) {
		return state.visitedMaps.contains(mapId);
	}

	public Set<Integer> getVisitedMaps() {
		return state.visitedMaps;
	}

	public Combatant getPlayerCombatant() {
		return getParty().getActive();
	}

	public Party getParty() {
		if (state.party == null) {
			Combatant starter = new Combatant(PLAYER_NAME, 100, 20, 5);
			starter.resetMovesToLearnset();
			state.party = new Party(starter);
		}
		return state.party;
	}

	public Battle getBattle() {
		return state.battle;
	}

	public void setBattle(Battle battle) {
		state.battle = battle;
	}

	public void setParty(Party party) {
		state.party = party;
	}

	/** Creatures the player owns that aren't in the party. */
	public List<Combatant> getStorage() {
		return state.storage;
	}

	public Menu getMainMenu() {
		return state.mainMenu;
	}

	public void setMainMenu(Menu mainMenu) {
		state.mainMenu = mainMenu;
	}

	public Menu getBattleMenu() {
		return state.battleMenu;
	}

	public void setBattleMenu(Menu battleMenu) {
		state.battleMenu = battleMenu;
	}

	public Inventory getInventory() {
		if (state.inventory == null)
			state.inventory = new Inventory();
		return state.inventory;
	}

	public void setInventory(Inventory inventory) {
		state.inventory = inventory;
	}

	public Wallet getWallet() {
		if (state.wallet == null) {
			state.wallet = new Wallet();
			state.wallet.add(STARTING_BONES);
		}
		return state.wallet;
	}

	public void setWallet(Wallet wallet) {
		state.wallet = wallet;
	}

	public Menu getActiveMenu() {
		return state.activeMenu;
	}

	public void setActiveMenu(Menu activeMenu) {
		state.activeMenu = activeMenu;
	}

	public void triggerBattle() {
		triggerBattle(true);
	}

	public void triggerBattle(boolean escapable) {
		triggerBattle(escapable, null);
	}

	public void triggerBattle(boolean escapable, MapCoordinate sourceNpc) {
		state.battlePending = true;
		state.pendingBattleEscapable = escapable;
		state.pendingSourceNpc = sourceNpc;
	}

	public boolean isBattlePending() {
		return state.battlePending;
	}

	public boolean isPendingBattleEscapable() {
		return state.pendingBattleEscapable;
	}

	public MapCoordinate getPendingSourceNpc() {
		return state.pendingSourceNpc;
	}

	public void clearPendingBattle() {
		state.battlePending = false;
		state.pendingSourceNpc = null;
	}

	/** Asks the UI to open a menu over the world map, such as a shop or the storage box. */
	public void triggerMenu(Menu menu) {
		state.pendingMenu = menu;
	}

	/** The menu waiting to be opened, or null; it is only handed over once. */
	public Menu consumePendingMenu() {
		Menu menu = state.pendingMenu;
		state.pendingMenu = null;
		return menu;
	}

	public void triggerMessage(String message) {
		state.pendingMessage = message;
	}

	public boolean isMessagePending() {
		return state.pendingMessage != null;
	}

	public String consumePendingMessage() {
		String message = state.pendingMessage;
		state.pendingMessage = null;
		return message;
	}

	public void recordPickupCollected(int mapId, int x, int y) {
		state.collectedPickups.add(new MapCoordinate(mapId, x, y));
	}

	public boolean isPickupCollected(int mapId, int x, int y) {
		return state.collectedPickups.contains(new MapCoordinate(mapId, x, y));
	}

	public List<MapCoordinate> getCollectedPickups() {
		return state.collectedPickups;
	}

	public void clearCollectedPickups() {
		state.collectedPickups.clear();
	}

	public void recordNpcDefeated(MapCoordinate npc) {
		if (!state.defeatedNpcs.contains(npc))
			state.defeatedNpcs.add(npc);
	}

	public boolean isNpcDefeated(MapCoordinate npc) {
		return state.defeatedNpcs.contains(npc);
	}

	public List<MapCoordinate> getDefeatedNpcs() {
		return state.defeatedNpcs;
	}

	public void clearDefeatedNpcs() {
		state.defeatedNpcs.clear();
	}

	public KeyRing getKeyRing() {
		if (state.keyRing == null)
			state.keyRing = new KeyRing();
		return state.keyRing;
	}

	public void setKeyRing(KeyRing keyRing) {
		state.keyRing = keyRing;
	}
}
