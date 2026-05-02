/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.toolkit.elements;

import dev.tamboui.terminal.emulator.TerminalScreen;

/**
 * Mutable state holder for a terminal pane.
 */
public final class TerminalPaneState {

    private TerminalScreen screen;

    public TerminalScreen screen() {
        return screen;
    }

    public TerminalPaneState screen(TerminalScreen screen) {
        this.screen = screen;
        return this;
    }
}
