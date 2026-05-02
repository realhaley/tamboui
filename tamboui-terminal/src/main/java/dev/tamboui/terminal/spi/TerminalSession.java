/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.spi;

import java.io.IOException;

/**
 * Represents a live terminal session backed by a PTY or similar transport.
 * <p>
 * A session owns process lifecycle and byte transport only. Parsing terminal
 * output into a screen model is handled separately by a terminal emulator.
 */
public interface TerminalSession extends AutoCloseable {

    /**
     * Starts the session if it has not already been started.
     *
     * @throws IOException if startup fails
     */
    void start() throws IOException;

    /**
     * Resizes the underlying terminal session.
     *
     * @param size new terminal size in columns and rows
     * @throws IOException if resize fails
     */
    void resize(TerminalSize size) throws IOException;

    /**
     * Writes raw input bytes to the terminal session.
     *
     * @param bytes encoded terminal input
     * @throws IOException if writing fails
     */
    void write(byte[] bytes) throws IOException;

    /**
     * Registers a listener for terminal output.
     *
     * @param listener output listener
     */
    void setOutputListener(TerminalOutputListener listener);

    /**
     * Registers a listener for session exit.
     *
     * @param listener exit listener
     */
    void setExitListener(TerminalExitListener listener);

    /**
     * Returns the last known terminal size.
     *
     * @return current size
     */
    TerminalSize size();

    /**
     * Returns whether the underlying process is still alive.
     *
     * @return {@code true} when alive
     */
    boolean isAlive();

    @Override
    void close() throws IOException;
}
