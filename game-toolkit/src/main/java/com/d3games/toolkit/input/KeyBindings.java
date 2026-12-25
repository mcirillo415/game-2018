package com.d3games.toolkit.input;

import java.awt.event.KeyEvent;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/** Which key does what, for one game's set of actions. */
public class KeyBindings<A extends BindableAction> {
	private final Map<Integer, A> keyCodeToAction = new LinkedHashMap<>();

	/**
	 * Binds every action to its keys in a properties file (several are separated by commas), or to
	 * its default where the file doesn't set any. A null or unreadable file means all defaults.
	 */
	public static <A extends BindableAction> KeyBindings<A> load(A[] actions, URL config) {
		Properties properties = new Properties();
		if (config != null) {
			try (InputStream in = config.openStream()) {
				properties.load(in);
			} catch (IOException e) {
				System.out.println("Unable to load " + config + ", using default key bindings: " + e.getMessage());
			}
		}
		KeyBindings<A> bindings = new KeyBindings<>();
		for (A action : actions)
			for (String keyName : properties.getProperty(action.getConfigName(), action.getDefaultKey()).split(","))
				bindings.bind(action, keyName);
		return bindings;
	}

	/**
	 * Adds a key for an action, keeping any it already has.
	 *
	 * @param keyName a KeyEvent.VK_* constant name without the prefix, e.g. "SPACE"
	 */
	public void bind(A action, String keyName) {
		keyCodeToAction.put(resolveKeyCode(keyName), action);
	}

	/** The action bound to a key, or null. */
	public A resolve(int keyCode) {
		return keyCodeToAction.get(keyCode);
	}

	/** The display name of the first key bound to an action, for on-screen control hints. */
	public String keyName(A action) {
		for (Map.Entry<Integer, A> entry : keyCodeToAction.entrySet())
			if (entry.getValue() == action)
				return KeyEvent.getKeyText(entry.getKey());
		return "?";
	}

	private static int resolveKeyCode(String keyName) {
		try {
			return KeyEvent.class.getField("VK_" + keyName.trim().toUpperCase()).getInt(null);
		} catch (ReflectiveOperationException e) {
			throw new IllegalArgumentException("Unrecognized key name in key bindings: " + keyName, e);
		}
	}
}
