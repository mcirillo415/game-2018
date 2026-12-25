package com.d3games.engine.map;

/** A way of riding between stops. The bus stops almost everywhere; the train runs only between cities. */
public enum TransitLine {
	BUS("Bus", 3, 0), TRAIN("Train", 0, 20);

	private final String displayName;
	private final int farePerStop;
	private final int baseFare;

	TransitLine(String displayName, int farePerStop, int baseFare) {
		this.displayName = displayName;
		this.farePerStop = farePerStop;
		this.baseFare = baseFare;
	}

	public String getDisplayName() {
		return displayName;
	}

	/** The price in Bones of riding past this many stops, counting the one to get off at. */
	public int getFare(int stops) {
		return baseFare + farePerStop * stops;
	}
}
