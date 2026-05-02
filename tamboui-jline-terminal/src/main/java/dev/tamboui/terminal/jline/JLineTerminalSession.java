/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.jline;

import java.io.IOException;
import java.util.Objects;

import dev.tamboui.terminal.spi.TerminalExitListener;
import dev.tamboui.terminal.spi.TerminalLaunchSpec;
import dev.tamboui.terminal.spi.TerminalOutputListener;
import dev.tamboui.terminal.spi.TerminalSession;
import dev.tamboui.terminal.spi.TerminalSize;

/**
 * Minimal skeleton for a future JLine-backed terminal session.
 * <p>
 * This deliberately stops short of PTY wiring until the exact JLine provider
 * path is nailed down. It keeps the adapter module compile-safe while the SPI
 * settles.
 */
public final class JLineTerminalSession implements TerminalSession {

    private final TerminalLaunchSpec spec;
    private TerminalSize size;
    private TerminalOutputListener outputListener;
    private TerminalExitListener exitListener;
    private boolean started;
    private boolean alive;

    public JLineTerminalSession(TerminalLaunchSpec spec) {
        this.spec = Objects.requireNonNull(spec, "spec");
        this.size = spec.initialSize();
    }

    public TerminalLaunchSpec spec() {
        return spec;
    }

    @Override
    public void start() {
        started = true;
        alive = true;
    }

    @Override
    public void resize(TerminalSize size) {
        this.size = Objects.requireNonNull(size, "size");
    }

    @Override
    public void write(byte[] bytes) throws IOException {
        if (!started) {
            throw new IOException("Terminal session has not been started");
        }
    }

    @Override
    public void setOutputListener(TerminalOutputListener listener) {
        this.outputListener = listener;
    }

    @Override
    public void setExitListener(TerminalExitListener listener) {
        this.exitListener = listener;
    }

    @Override
    public TerminalSize size() {
        return size;
    }

    @Override
    public boolean isAlive() {
        return alive;
    }

    @Override
    public void close() {
        alive = false;
        if (exitListener != null) {
            exitListener.onExit(0);
        }
    }

    void emit(byte[] bytes) {
        if (outputListener != null) {
            outputListener.onOutput(bytes);
        }
    }
}
