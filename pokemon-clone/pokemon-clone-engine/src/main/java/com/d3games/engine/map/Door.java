package com.d3games.engine.map;

import com.d3games.engine.GameManager;
import com.d3games.engine.InvalidMoveException;

public class Door extends Unit {
	public enum LockType {
		NONE, KEY, NPC_DEFEAT
	}

	private int targetKey;
	private int targetX;
	private int targetY;
	private LockType lockType = LockType.NONE;
	private String requiredKeyName;
	private MapCoordinate requiredNpc;

	public Door() {
		super();
	}

	public Door(GameMap target, int x, int y) {
		this();
		setTarget(target.getId(), x, y);
	}

	public Door(int target, int x, int y) {
		this();
		setTarget(target, x, y);
	}

	public void setTarget(int targetKey, int x, int y) {
		this.targetKey = targetKey;
		targetX = x;
		targetY = y;
	}

	public void setKeyLock(String keyName) {
		lockType = LockType.KEY;
		requiredKeyName = keyName;
	}

	public void setNpcLock(MapCoordinate npc) {
		lockType = LockType.NPC_DEFEAT;
		requiredNpc = npc;
	}

	/** The tile this door leads to, locked or not. */
	public Unit getTarget() {
		return GameManager.getInstance().get(targetKey).get(targetX, targetY);
	}

	public LockType getLockType() {
		return lockType;
	}

	/** Whether the lock, if there is one, still holds. */
	public boolean isLocked() {
		if (lockType == LockType.KEY)
			return !GameManager.getInstance().getKeyRing().has(requiredKeyName);
		if (lockType == LockType.NPC_DEFEAT)
			return !GameManager.getInstance().isNpcDefeated(requiredNpc);
		return false;
	}

	@Override
	public Unit approach() {
		if (isLocked())
			throw new InvalidMoveException(lockedMessage());

		Unit target = getTarget();
		if (target == null)
			throw new InvalidMoveException("Door locked!");
		return target;
	}

	@Override
	public String prompt() {
		return isLocked() ? lockedMessage() : "It's a door.";
	}

	private String lockedMessage() {
		if (lockType == LockType.KEY)
			return "This door is locked. You need the " + requiredKeyName + ".";
		return map == null || requiredNpc.mapId == map.getId() ? "This door is locked until you defeat the guard."
				: "This gate opens once you win at the " + GameManager.getInstance().get(requiredNpc.mapId).getDisplayName() + ".";
	}

}
