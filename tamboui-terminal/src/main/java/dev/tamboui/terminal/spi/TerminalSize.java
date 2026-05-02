/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.spi;

/**
 * Terminal size in columns and rows.
 */
public final class TerminalSize {

    private final int columns;
    private final int rows;

    public TerminalSize(int columns, int rows) {
        if (columns <= 0) {
            throw new IllegalArgumentException("columns must be > 0");
        }
        if (rows <= 0) {
            throw new IllegalArgumentException("rows must be > 0");
        }
        this.columns = columns;
        this.rows = rows;
    }

    public int columns() {
        return columns;
    }

    public int rows() {
        return rows;
    }
}
