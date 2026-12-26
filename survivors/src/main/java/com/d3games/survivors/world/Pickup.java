package com.d3games.survivors.world;

/** Something useful lying on the ground, for the hero to walk over. */
public class Pickup extends Body {
	public enum Kind {
		/** Heals. Stays where it is while the hero has nothing to heal. */
		FOOD(5),
		/** Pulls in every gem there is. */
		MAGNET(2),
		/** Beats everything in sight, except for bosses. */
		BOMB(2),
		/** Dropped by bosses only. Holds a free upgrade. */
		CHEST(0);

		private final int weight;

		Kind(int weight) {
			this.weight = weight;
		}

		/** How often ordinary enemies drop this, compared to the others. */
		int getWeight() {
			return weight;
		}
	}

	private final Kind kind;

	Pickup(Kind kind, double x, double y) {
		super(x, y, 13);
		this.kind = kind;
	}

	public Kind getKind() {
		return kind;
	}
}
