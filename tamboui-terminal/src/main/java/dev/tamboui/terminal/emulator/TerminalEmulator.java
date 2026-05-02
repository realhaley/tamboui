/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.emulator;

import dev.tamboui.terminal.spi.TerminalSize;

/**
 * Consumes raw terminal bytes and updates an in-memory screen model.
 */
public interface TerminalEmulator {

    /**
     * Feeds raw terminal output bytes into the emulator.
     *
     * @param bytes terminal output
     */
    void accept(byte[] bytes);

    /**
     * Resizes the emulator screen.
     *
     * @param size new terminal size
     */
    void resize(TerminalSize size);

    /**
     * Returns the current screen snapshot.
     *
     * @return current screen model
     */
    TerminalScreen screen();

    /**
     * Resets screen and parser state.
     */
    void reset();
}
