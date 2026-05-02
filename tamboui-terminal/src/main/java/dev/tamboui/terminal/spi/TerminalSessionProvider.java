/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.spi;

import java.io.IOException;

/**
 * Service provider interface for creating terminal sessions.
 * <p>
 * Implementations are expected to handle process launching and PTY integration,
 * while higher layers remain responsible for terminal emulation and rendering.
 */
public interface TerminalSessionProvider {

    /**
     * Returns a simple identifier for this provider.
     *
     * @return a stable provider name such as {@code jline}
     */
    default String name() {
        String className = getClass().getSimpleName();
        if (className.endsWith("TerminalSessionProvider")) {
            return className.substring(0, className.length() - "TerminalSessionProvider".length()).toLowerCase();
        }
        return className.toLowerCase();
    }

    /**
     * Starts a new terminal session.
     *
     * @param spec launch configuration
     * @return a live terminal session
     * @throws IOException if the session cannot be created
     */
    TerminalSession create(TerminalLaunchSpec spec) throws IOException;
}
