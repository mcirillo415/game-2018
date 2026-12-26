package com.d3games.toolkit.save;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class SaveFileTest {
	@Rule
	public final TemporaryFolder folder = new TemporaryFolder();

	private Path path() {
		return folder.getRoot().toPath().resolve("not there yet").resolve("game.properties");
	}

	@Test
	public void valuesAreThereNextTime() {
		SaveFile file = new SaveFile(path());
		file.set("coins", 42);
		file.set("fullScreen", true);
		file.save();
		SaveFile next = new SaveFile(path());
		assertEquals(42, next.getInt("coins", 0));
		assertTrue(next.getBoolean("fullScreen", false));
	}

	@Test
	public void savingAgainReplacesTheOldValues() {
		SaveFile file = new SaveFile(path());
		file.set("coins", 1);
		file.save();
		file.set("coins", 2);
		file.save();
		assertEquals(2, new SaveFile(path()).getInt("coins", 0));
		assertEquals(1, path().getParent().toFile().list().length);
	}

	@Test
	public void missingAndSenselessValuesCountAsTheDefault() {
		SaveFile file = SaveFile.inMemory();
		file.set("coins", "lots");
		file.set("fullScreen", "maybe");
		assertEquals(7, file.getInt("coins", 7));
		assertEquals(8, file.getInt("missing", 8));
		assertTrue(file.getBoolean("fullScreen", true));
		assertFalse(file.getBoolean("missing", false));
		file.save();
	}

	@Test
	public void aDamagedFileIsSetAsideNotOverwritten() throws Exception {
		Path path = folder.getRoot().toPath().resolve("game.properties");
		Files.write(path, "coins=\\u12".getBytes("ISO-8859-1"));
		SaveFile file = new SaveFile(path);
		assertEquals(0, file.getInt("coins", 0));
		file.save();
		assertTrue(Files.exists(path.resolveSibling("game.properties.damaged")));
	}
}
