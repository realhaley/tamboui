/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.spi;

/**
 * Receives exit notifications for a terminal session.
 */
@FunctionalInterface
public interface TerminalExitListener {

    /**
     * Called when the terminal session exits.
     *
     * @param exitCode process exit code
     */
    void onExit(int exitCode);
}
