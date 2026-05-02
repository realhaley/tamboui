/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.emulator;

import dev.tamboui.buffer.Buffer;
import dev.tamboui.layout.Rect;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.tamboui.terminal.spi.TerminalSize;
import dev.tamboui.style.Style;

/**
 * Tiny in-memory emulator that treats input as plain text.
 * <p>
 * This is intentionally not a VT/xterm emulator. It exists to validate the SPI,
 * viewport model, and future widget integration before escape-sequence support is added.
 */
public final class InMemoryTerminalEmulator implements TerminalEmulator {

    private TerminalSize size;
    private final List<StringBuilder> lines = new ArrayList<StringBuilder>();

    public InMemoryTerminalEmulator() {
        this(new TerminalSize(80, 24));
    }

    public InMemoryTerminalEmulator(TerminalSize size) {
        this.size = size;
        reset();
    }

    @Override
    public void accept(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return;
        }

        String text = new String(bytes, StandardCharsets.UTF_8);
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '\r') {
                currentLine().setLength(0);
            } else if (ch == '\n') {
                lines.add(new StringBuilder());
                trimScrollback();
            } else {
                currentLine().append(ch);
            }
        }
    }

    @Override
    public void resize(TerminalSize size) {
        this.size = size;
        trimScrollback();
    }

    @Override
    public TerminalScreen screen() {
        Buffer buffer = Buffer.empty(Rect.of(size.columns(), size.rows()));
        List<List<TerminalCell>> visibleRows = new ArrayList<List<TerminalCell>>();
        List<List<TerminalCell>> scrollbackRows = new ArrayList<List<TerminalCell>>();

        int total = lines.size();
        int visibleStart = Math.max(0, total - size.rows());
        for (int i = 0; i < total; i++) {
            String lineText = lines.get(i).toString();
            List<TerminalCell> row = toCells(lineText);
            if (i < visibleStart) {
                scrollbackRows.add(row);
            } else {
                visibleRows.add(row);
                int bufferY = i - visibleStart;
                if (bufferY >= 0 && bufferY < size.rows()) {
                    buffer.setString(0, bufferY, lineText, Style.EMPTY);
                }
            }
        }

        while (visibleRows.size() < size.rows()) {
            visibleRows.add(blankRow());
        }

        StringBuilder current = currentLine();
        int cursorRow = Math.min(size.rows() - 1, Math.max(0, visibleRows.size() - 1));
        int cursorColumn = Math.min(size.columns() - 1, current.length());

        return new TerminalScreen(
                size,
                new TerminalCursor(cursorColumn, cursorRow, true),
                visibleRows,
                scrollbackRows,
                false,
                buffer
        );
    }

    @Override
    public void reset() {
        lines.clear();
        lines.add(new StringBuilder());
    }

    private StringBuilder currentLine() {
        return lines.get(lines.size() - 1);
    }

    private void trimScrollback() {
        int maxLines = Math.max(size.rows(), size.rows() * 10);
        while (lines.size() > maxLines) {
            lines.remove(0);
        }
    }

    private List<TerminalCell> toCells(String text) {
        ArrayList<TerminalCell> cells = new ArrayList<TerminalCell>(size.columns());
        Buffer lineBuffer = Buffer.empty(Rect.of(size.columns(), 1));
        lineBuffer.setString(0, 0, text, Style.EMPTY);

        for (int x = 0; x < size.columns(); x++) {
            dev.tamboui.buffer.Cell cell = lineBuffer.get(x, 0);
            cells.add(new TerminalCell(cell.symbol(), cell.style()));
        }

        while (cells.size() < size.columns()) {
            cells.add(TerminalCell.blank());
        }

        return Collections.unmodifiableList(cells.subList(0, size.columns()));
    }

    private List<TerminalCell> blankRow() {
        ArrayList<TerminalCell> cells = new ArrayList<TerminalCell>(size.columns());
        for (int i = 0; i < size.columns(); i++) {
            cells.add(TerminalCell.blank());
        }
        return Collections.unmodifiableList(cells);
    }
}
