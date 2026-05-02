/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.emulator;

import dev.tamboui.style.Style;

/**
 * One rendered cell in a terminal screen model.
 */
public final class TerminalCell {

    private static final TerminalCell BLANK = new TerminalCell(" ", Style.EMPTY);

    private final String text;
    private final Style style;

    public TerminalCell(String text, Style style) {
        this.text = text == null ? " " : text;
        this.style = style == null ? Style.EMPTY : style;
    }

    public String text() {
        return text;
    }

    public Style style() {
        return style;
    }

    public static TerminalCell blank() {
        return BLANK;
    }
}
