package dev.tamboui.demo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import dev.tamboui.terminal.emulator.InMemoryTerminalEmulator;
import dev.tamboui.terminal.emulator.TerminalScreen;
import dev.tamboui.terminal.spi.TerminalSize;
import dev.tamboui.tui.event.KeyEvent;

final class TerminalWindow {
    final int id;
    String title;
    final InMemoryTerminalEmulator emulator;
    final LocalShellSession shellSession;
    int x;
    int y;
    int width;
    int height;

    TerminalWindow(int id, String title, int x, int y, int width, int height, String initialContent) {
        this(id, title, x, y, width, height, initialContent, null);
    }

    private TerminalWindow(int id, String title, int x, int y, int width, int height, String initialContent, LocalShellSession shellSession) {
        this.id = id;
        this.title = title;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.shellSession = shellSession;
        if (shellSession != null) {
            this.emulator = null;
        } else {
            this.emulator = new InMemoryTerminalEmulator(new TerminalSize(width - 2, height - 2));
            append(initialContent);
        }
    }

    static TerminalWindow createShellWindow(int id, String title, int x, int y, int width, int height) throws IOException {
        LocalShellSession shellSession = LocalShellSession.launch(title, width - 2, height - 2);
        return new TerminalWindow(id, title, x, y, width, height, null, shellSession);
    }

    boolean isShell() {
        return shellSession != null;
    }

    void append(String text) {
        if (emulator != null) {
            emulator.accept(text.getBytes(StandardCharsets.UTF_8));
        }
    }

    void sendKey(KeyEvent event) {
        if (shellSession != null) {
            shellSession.sendKey(event);
        }
    }

    void resizeBy(int deltaWidth, int deltaHeight) {
        width = Math.max(16, width + deltaWidth);
        height = Math.max(6, height + deltaHeight);
        if (shellSession != null) {
            shellSession.resize(width - 2, height - 2);
        } else {
            emulator.resize(new TerminalSize(width - 2, height - 2));
        }
    }

    TerminalScreen screen() {
        return shellSession != null ? shellSession.screen() : emulator.screen();
    }

    void close() {
        if (shellSession != null) {
            shellSession.close();
        }
    }

    String panelId() {
        return "terminal-window-" + id;
    }
}
