package com.d3games.engine.editor;

import com.d3games.engine.map.Direction;

public class EditorCell {
	public enum GroundType {
		EMPTY, SPACE, OBSTACLE, WILD_GRASS, ITEM_PICKUP, DOOR, TELEPORTER, LEDGE, HAZARD
	}

	public enum CharacterType {
		NONE, NPC, SHOP, DIALOGUE, HEALER, QUEST, TRANSIT, BOULDER, PLAYER_START
	}

	public enum LockType {
		NONE, KEY, NPC
	}

	private GroundType groundType = GroundType.EMPTY;
	private String style;
	private String hiddenItem;
	private String signText;
	private double encounterChance = 1.0;

	private String pickupKind;
	private int pickupAmount;

	private Direction ledgeDirection = Direction.DOWN;
	private int hazardDamage = 4;

	private String targetRoom;
	private int targetX;
	private int targetY;
	private LockType lockType = LockType.NONE;
	private String lockKeyName;
	private String lockNpcRoom;
	private int lockNpcX;
	private int lockNpcY;

	private CharacterType characterType = CharacterType.NONE;
	private boolean npcInitiatesBattle = true;
	private String dialogueText;

	public GroundType getGroundType() {
		return groundType;
	}

	public void setGroundType(GroundType groundType) {
		this.groundType = groundType;
		style = null;
		hiddenItem = null;
		signText = null;
	}

	/** The tile's picture, or null for the ground type's default. Changing the ground type clears it. */
	public String getStyle() {
		return style;
	}

	public void setStyle(String style) {
		this.style = style;
	}

	/** What is hidden here, written as in the room file ("POTION,1"), or null. */
	public String getHiddenItem() {
		return hiddenItem;
	}

	public void setHiddenItem(String hiddenItem) {
		this.hiddenItem = hiddenItem;
	}

	/** What a sign here says, or null. */
	public String getSignText() {
		return signText;
	}

	public void setSignText(String signText) {
		this.signText = signText;
	}

	/** For wild grass: the chance of a battle on each step. */
	public double getEncounterChance() {
		return encounterChance;
	}

	public void setEncounterChance(double encounterChance) {
		this.encounterChance = encounterChance;
	}

	public String getPickupKind() {
		return pickupKind;
	}

	public void setPickupKind(String pickupKind) {
		this.pickupKind = pickupKind;
	}

	public int getPickupAmount() {
		return pickupAmount;
	}

	public void setPickupAmount(int pickupAmount) {
		this.pickupAmount = pickupAmount;
	}

	/** For a ledge: the one way it can be hopped over. */
	public Direction getLedgeDirection() {
		return ledgeDirection;
	}

	public void setLedgeDirection(Direction ledgeDirection) {
		this.ledgeDirection = ledgeDirection;
	}

	/** For a hazard: the HP each party member loses per step. */
	public int getHazardDamage() {
		return hazardDamage;
	}

	public void setHazardDamage(int hazardDamage) {
		this.hazardDamage = hazardDamage;
	}

	/** For a door or teleporter: the room it leads to. */
	public String getTargetRoom() {
		return targetRoom;
	}

	public void setTargetRoom(String targetRoom) {
		this.targetRoom = targetRoom;
	}

	public int getTargetX() {
		return targetX;
	}

	public void setTargetX(int targetX) {
		this.targetX = targetX;
	}

	public int getTargetY() {
		return targetY;
	}

	public void setTargetY(int targetY) {
		this.targetY = targetY;
	}

	public LockType getLockType() {
		return lockType;
	}

	public void setLockType(LockType lockType) {
		this.lockType = lockType;
	}

	public String getLockKeyName() {
		return lockKeyName;
	}

	public void setLockKeyName(String lockKeyName) {
		this.lockKeyName = lockKeyName;
	}

	public String getLockNpcRoom() {
		return lockNpcRoom;
	}

	public void setLockNpcRoom(String lockNpcRoom) {
		this.lockNpcRoom = lockNpcRoom;
	}

	public int getLockNpcX() {
		return lockNpcX;
	}

	public void setLockNpcX(int lockNpcX) {
		this.lockNpcX = lockNpcX;
	}

	public int getLockNpcY() {
		return lockNpcY;
	}

	public void setLockNpcY(int lockNpcY) {
		this.lockNpcY = lockNpcY;
	}

	public CharacterType getCharacterType() {
		return characterType;
	}

	public void setCharacterType(CharacterType characterType) {
		this.characterType = characterType;
	}

	public boolean isNpcInitiatesBattle() {
		return npcInitiatesBattle;
	}

	public void setNpcInitiatesBattle(boolean npcInitiatesBattle) {
		this.npcInitiatesBattle = npcInitiatesBattle;
	}

	/** What a dialogue NPC says; for a quest or transit NPC, its details as written in the room file. */
	public String getDialogueText() {
		return dialogueText;
	}

	public void setDialogueText(String dialogueText) {
		this.dialogueText = dialogueText;
	}
}
