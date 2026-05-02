/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.emulator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.tamboui.buffer.Buffer;
import dev.tamboui.terminal.spi.TerminalSize;

/**
 * Immutable snapshot of a terminal screen plus scrollback.
 */
public final class TerminalScreen {

    private final TerminalSize size;
    private final TerminalCursor cursor;
    private final List<List<TerminalCell>> rows;
    private final List<List<TerminalCell>> scrollback;
    private final boolean alternateScreen;
    private final Buffer buffer;

    public TerminalScreen(
            TerminalSize size,
            TerminalCursor cursor,
            List<List<TerminalCell>> rows,
            List<List<TerminalCell>> scrollback,
            boolean alternateScreen,
            Buffer buffer
    ) {
        this.size = size;
        this.cursor = cursor;
        this.rows = rows == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(rows));
        this.scrollback = scrollback == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(scrollback));
        this.alternateScreen = alternateScreen;
        this.buffer = buffer;
    }

    public TerminalScreen(
            TerminalSize size,
            TerminalCursor cursor,
            List<List<TerminalCell>> rows,
            List<List<TerminalCell>> scrollback,
            boolean alternateScreen
    ) {
        this(size, cursor, rows, scrollback, alternateScreen, null);
    }

    public TerminalSize size() {
        return size;
    }

    public TerminalCursor cursor() {
        return cursor;
    }

    public List<List<TerminalCell>> rows() {
        return rows;
    }

    public List<List<TerminalCell>> scrollback() {
        return scrollback;
    }

    public boolean alternateScreen() {
        return alternateScreen;
    }

    public Buffer buffer() {
        return buffer;
    }
}
