/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.emulator;

/**
 * Cursor position and visibility state for a terminal screen.
 */
public final class TerminalCursor {

    private final int column;
    private final int row;
    private final boolean visible;

    public TerminalCursor(int column, int row, boolean visible) {
        this.column = column;
        this.row = row;
        this.visible = visible;
    }

    public int column() {
        return column;
    }

    public int row() {
        return row;
    }

    public boolean visible() {
        return visible;
    }
}
