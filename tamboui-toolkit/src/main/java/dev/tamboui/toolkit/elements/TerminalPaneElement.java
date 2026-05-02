/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.toolkit.elements;

import java.util.List;

import dev.tamboui.buffer.Buffer;
import dev.tamboui.buffer.Cell;
import dev.tamboui.layout.Rect;
import dev.tamboui.style.Style;
import dev.tamboui.terminal.Frame;
import dev.tamboui.terminal.emulator.TerminalCell;
import dev.tamboui.terminal.emulator.TerminalScreen;
import dev.tamboui.toolkit.element.RenderContext;
import dev.tamboui.toolkit.element.Size;
import dev.tamboui.toolkit.element.StyledElement;

/**
 * Minimal terminal pane that renders a {@link TerminalScreen} into a toolkit element.
 * <p>
 * This is intentionally simple: no input translation and no scrolling controls.
 * It exists to validate the bridge between terminal screen
 * models and tamboui's element pipeline.
 */
public final class TerminalPaneElement extends StyledElement<TerminalPaneElement> {

    private final TerminalPaneState state;

    public TerminalPaneElement() {
        this(new TerminalPaneState());
    }

    public TerminalPaneElement(TerminalPaneState state) {
        this.state = state != null ? state : new TerminalPaneState();
    }

    public TerminalPaneElement screen(TerminalScreen screen) {
        state.screen(screen);
        return this;
    }

    public TerminalPaneElement state(TerminalPaneState state) {
        return new TerminalPaneElement(state).style(style).constraint(layoutConstraint);
    }

    public TerminalPaneState state() {
        return state;
    }

    @Override
    public Size preferredSize(int availableWidth, int availableHeight, RenderContext context) {
        TerminalScreen screen = state.screen();
        if (screen == null || screen.size() == null) {
            return Size.of(0, 0);
        }
        return Size.of(screen.size().columns(), screen.size().rows());
    }

    @Override
    protected void renderContent(Frame frame, Rect area, RenderContext context) {
        TerminalScreen screen = state.screen();
        if (screen == null || area.width() <= 0 || area.height() <= 0) {
            return;
        }

        Style baseStyle = context.currentStyle();
        if (screen.buffer() != null) {
            renderBuffer(frame, area, baseStyle, screen.buffer());
        } else {
            renderCells(frame, area, baseStyle, screen.rows());
        }

        if (screen.cursor() != null && screen.cursor().visible()) {
            int cursorX = area.x() + Math.min(Math.max(screen.cursor().column(), 0), area.width() - 1);
            int cursorY = area.y() + Math.min(Math.max(screen.cursor().row(), 0), area.height() - 1);
            frame.setCursorPosition(cursorX, cursorY);
        }
    }

    private void renderBuffer(Frame frame, Rect area, Style baseStyle, Buffer buffer) {
        int maxRows = Math.min(area.height(), buffer.height());
        int maxCols = Math.min(area.width(), buffer.width());

        for (int y = 0; y < maxRows; y++) {
            for (int x = 0; x < maxCols; x++) {
                Cell cell = buffer.get(x, y);
                if (cell.isContinuation()) {
                    continue;
                }
                String text = cell.symbol().isEmpty() ? " " : cell.symbol();
                Style cellStyle = baseStyle.patch(cell.style());
                frame.buffer().setString(area.x() + x, area.y() + y, text, cellStyle);
            }
        }
    }

    private void renderCells(Frame frame, Rect area, Style baseStyle, List<List<TerminalCell>> rows) {
        int maxRows = Math.min(area.height(), rows.size());
        int maxCols = area.width();

        for (int y = 0; y < maxRows; y++) {
            List<TerminalCell> row = rows.get(y);
            int cols = Math.min(maxCols, row.size());
            for (int x = 0; x < cols; x++) {
                TerminalCell cell = row.get(x);
                String text = cell.text();
                if (text == null || text.isEmpty()) {
                    text = " ";
                }
                Style cellStyle = cell.style() == null ? baseStyle : baseStyle.patch(cell.style());
                frame.buffer().setString(area.x() + x, area.y() + y, text, cellStyle);
            }
        }
    }
}
