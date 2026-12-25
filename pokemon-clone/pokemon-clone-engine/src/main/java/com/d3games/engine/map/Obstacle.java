package com.d3games.engine.map;

import com.d3games.engine.InvalidMoveException;

public class Obstacle extends Unit{
	
	public Obstacle() {
		super();
	}
	
	@Override
	public Unit approach() {
		throw new InvalidMoveException();
	}
}
