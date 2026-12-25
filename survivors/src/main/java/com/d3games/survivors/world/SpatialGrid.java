package com.d3games.survivors.world;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Sorts bodies into square cells, so finding what is near a point doesn't mean checking everything.
 * The world has no edges, so cells share a fixed number of buckets.
 */
class SpatialGrid<T extends Body> {
	private static final int BUCKETS = 1024; // a power of two, for the mask in bucketOf

	private final double cellSize;
	private final List<List<T>> buckets = new ArrayList<>(BUCKETS);

	SpatialGrid(double cellSize) {
		this.cellSize = cellSize;
		for (int i = 0; i < BUCKETS; i++)
			buckets.add(new ArrayList<>());
	}

	void rebuild(List<T> bodies) {
		for (List<T> bucket : buckets)
			bucket.clear();
		for (T body : bodies) {
			body.cellX = cellOf(body.getX());
			body.cellY = cellOf(body.getY());
			bucketOf(body.cellX, body.cellY).add(body);
		}
	}

	/**
	 * Visits everything whose center was within range of a point at the last rebuild, along with
	 * some that are a little farther, so the caller must still check the distance.
	 */
	void forEachNear(double x, double y, double range, Consumer<T> visitor) {
		int lastX = cellOf(x + range);
		int lastY = cellOf(y + range);
		for (int cellX = cellOf(x - range); cellX <= lastX; cellX++)
			for (int cellY = cellOf(y - range); cellY <= lastY; cellY++)
				for (T body : bucketOf(cellX, cellY))
					if (body.cellX == cellX && body.cellY == cellY) // not another cell sharing the bucket
						visitor.accept(body);
	}

	private int cellOf(double position) {
		return (int) Math.floor(position / cellSize);
	}

	private List<T> bucketOf(int cellX, int cellY) {
		return buckets.get((cellX * 73856093 ^ cellY * 19349663) & BUCKETS - 1);
	}
}
