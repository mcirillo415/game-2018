package com.d3games.toolkit.input;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.awt.event.KeyEvent;
import java.io.File;
import java.nio.file.Files;
import java.util.Collections;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class KeyBindingsTest {
	private enum Action implements BindableAction {
		JUMP("jump", "SPACE"), DUCK("duck", "DOWN");

		private final String configName;
		private final String defaultKey;

		Action(String configName, String defaultKey) {
			this.configName = configName;
			this.defaultKey = defaultKey;
		}

		@Override
		public String getConfigName() {
			return configName;
		}

		@Override
		public String getDefaultKey() {
			return defaultKey;
		}
	}

	@Rule
	public TemporaryFolder folder = new TemporaryFolder();

	@Test
	public void usesDefaultsWithoutAConfigFile() {
		KeyBindings<Action> keys = KeyBindings.load(Action.values(), null);
		assertEquals(Action.JUMP, keys.resolve(KeyEvent.VK_SPACE));
		assertEquals(KeyEvent.getKeyText(KeyEvent.VK_DOWN), keys.keyName(Action.DUCK));
		assertNull(keys.resolve(KeyEvent.VK_Q));
	}

	@Test
	public void configFileOverridesOnlyTheKeysItSets() throws Exception {
		KeyBindings<Action> keys = load("jump=W");
		assertEquals(Action.JUMP, keys.resolve(KeyEvent.VK_W));
		assertNull(keys.resolve(KeyEvent.VK_SPACE));
		assertEquals(Action.DUCK, keys.resolve(KeyEvent.VK_DOWN));
	}

	@Test
	public void oneActionCanHaveSeveralKeysAndIsNamedAfterTheFirst() throws Exception {
		KeyBindings<Action> keys = load("jump=W, UP,SPACE");
		assertEquals(Action.JUMP, keys.resolve(KeyEvent.VK_W));
		assertEquals(Action.JUMP, keys.resolve(KeyEvent.VK_UP));
		assertEquals(Action.JUMP, keys.resolve(KeyEvent.VK_SPACE));
		assertEquals(KeyEvent.getKeyText(KeyEvent.VK_W), keys.keyName(Action.JUMP));
	}

	@Test(expected = IllegalArgumentException.class)
	public void unknownKeyNameIsRejected() throws Exception {
		load("jump=NOT_A_KEY");
	}

	private KeyBindings<Action> load(String line) throws Exception {
		File config = folder.newFile();
		Files.write(config.toPath(), Collections.singletonList(line));
		return KeyBindings.load(Action.values(), config.toURI().toURL());
	}
}
