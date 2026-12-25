package com.d3games.pokemon.balance;

import java.io.OutputStream;
import java.io.PrintStream;

/** Ignores everything, without first spending time on formatting it as a plain stream to nowhere would. */
final class SilentPrintStream extends PrintStream {
	SilentPrintStream() {
		super(OutputStream.nullOutputStream());
	}

	@Override
	public PrintStream printf(String format, Object... args) {
		return this;
	}

	@Override
	public void println(String text) {
	}
}
