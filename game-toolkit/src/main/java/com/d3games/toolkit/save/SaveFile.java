package com.d3games.toolkit.save;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/**
 * Named values that a game keeps between runs, such as settings and records. A value that is missing
 * or makes no sense counts as its default, so a damaged file never stops a game from starting.
 */
public class SaveFile {
	private final Path path;
	private final Properties values = new Properties();

	/** @param path where to keep the values; it need not exist yet */
	public SaveFile(Path path) {
		this.path = path;
		if (path != null && Files.exists(path))
			load();
	}

	/** The file of a game, in the player's home folder, so it is found wherever the game is started from. */
	public static SaveFile of(String game) {
		return new SaveFile(Paths.get(System.getProperty("user.home"), ".d3games", game + ".properties"));
	}

	/** Keeps nothing once the program ends, for tests and for trying things out. */
	public static SaveFile inMemory() {
		return new SaveFile(null);
	}

	private void load() {
		try (InputStream in = Files.newInputStream(path)) {
			values.load(in);
		} catch (IOException | IllegalArgumentException ex) {
			values.clear();
			System.err.println("Couldn't read " + path + ": " + ex);
			setAside();
		}
	}

	/** Keeps a file that can't be read from being overwritten, in case it can still be repaired. */
	private void setAside() {
		try {
			Files.move(path, path.resolveSibling(path.getFileName() + ".damaged"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException ex) {
			System.err.println("Couldn't set it aside: " + ex);
		}
	}

	public int getInt(String name, int defaultValue) {
		try {
			return Integer.parseInt(values.getProperty(name, "").trim());
		} catch (NumberFormatException ex) {
			return defaultValue;
		}
	}

	public boolean getBoolean(String name, boolean defaultValue) {
		String value = values.getProperty(name, "").trim();
		return value.equalsIgnoreCase("true") || !value.equalsIgnoreCase("false") && defaultValue;
	}

	/** Changes a value; call {@link #save()} to keep it. */
	public void set(String name, Object value) {
		values.setProperty(name, String.valueOf(value));
	}

	/** Writes to a second file first, so that being cut off halfway can't lose what was there. */
	public void save() {
		if (path == null)
			return;
		try {
			Files.createDirectories(path.toAbsolutePath().getParent());
			Path unfinished = path.resolveSibling(path.getFileName() + ".new");
			try (OutputStream out = Files.newOutputStream(unfinished)) {
				values.store(out, null);
			}
			Files.move(unfinished, path, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException ex) {
			System.err.println("Couldn't save " + path + ": " + ex);
		}
	}
}
