/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.spi;

/**
 * Runtime exception for terminal session discovery and startup failures.
 */
public class TerminalSessionException extends RuntimeException {

    public TerminalSessionException(String message) {
        super(message);
    }

    public TerminalSessionException(String message, Throwable cause) {
        super(message, cause);
    }
}
