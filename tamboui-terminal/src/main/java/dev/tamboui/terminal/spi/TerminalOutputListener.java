/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.spi;

/**
 * Receives raw bytes emitted by a terminal session.
 */
@FunctionalInterface
public interface TerminalOutputListener {

    /**
     * Called when output bytes are available.
     *
     * @param bytes raw terminal output
     */
    void onOutput(byte[] bytes);
}
