package dev.tamboui.demo;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

import dev.tamboui.terminal.emulator.InMemoryTerminalEmulator;
import dev.tamboui.terminal.emulator.TerminalScreen;
import dev.tamboui.terminal.spi.TerminalSize;

final class LocalShellSession implements AutoCloseable {

    private final String title;
    private final InMemoryTerminalEmulator emulator;
    private final Process process;
    private final OutputStream stdin;
    private final Thread outputThread;
    private final AtomicBoolean closed = new AtomicBoolean(false);
    private volatile boolean alive;
    private volatile int exitCode = Integer.MIN_VALUE;

    private LocalShellSession(String title, Process process, InMemoryTerminalEmulator emulator) {
        this.title = title;
        this.process = process;
        this.emulator = emulator;
        this.stdin = process.getOutputStream();
        this.alive = true;
        this.outputThread = new Thread(this::pumpOutput, "terminal-playground-shell-" + title);
        this.outputThread.setDaemon(true);
        this.outputThread.start();
        startExitWatcher();
    }

    static LocalShellSession launch(String title, int columns, int rows) throws IOException {
        TerminalSize size = new TerminalSize(Math.max(8, columns), Math.max(4, rows));
        InMemoryTerminalEmulator emulator = new InMemoryTerminalEmulator(size);
        Process process = startShellProcess();
        LocalShellSession session = new LocalShellSession(title, process, emulator);
        session.appendBanner("[local-shell] started: " + title + "\n");
        return session;
    }

    private static Process startShellProcess() throws IOException {
        String shell = System.getenv().getOrDefault("SHELL", "/bin/bash");
        ProcessBuilder pb = new ProcessBuilder(shell, "-i");
        pb.redirectErrorStream(true);
        pb.environment().putIfAbsent("TERM", "xterm-256color");
        return pb.start();
    }

    void resize(int columns, int rows) {
        emulator.resize(new TerminalSize(Math.max(8, columns), Math.max(4, rows)));
    }

    TerminalScreen screen() {
        return emulator.screen();
    }

    boolean isAlive() {
        return alive;
    }

    String title() {
        return title;
    }

    void sendKey(dev.tamboui.tui.event.KeyEvent event) {
        Objects.requireNonNull(event, "event");
        try {
            if (event.code() == dev.tamboui.tui.event.KeyCode.CHAR && !event.hasAlt() && !event.hasCtrl()) {
                write(String.valueOf(event.character()));
                return;
            }
            switch (event.code()) {
                case ENTER:
                    write("\n");
                    return;
                case TAB:
                    write("\t");
                    return;
                case BACKSPACE:
                    stdin.write(0x7f);
                    stdin.flush();
                    return;
                case DELETE:
                    write("\u001B[3~");
                    return;
                case LEFT:
                    write("\u001B[D");
                    return;
                case RIGHT:
                    write("\u001B[C");
                    return;
                case UP:
                    write("\u001B[A");
                    return;
                case DOWN:
                    write("\u001B[B");
                    return;
                case HOME:
                    write("\u001B[H");
                    return;
                case END:
                    write("\u001B[F");
                    return;
                case ESCAPE:
                    write("\u001B");
                    return;
                default:
                    if (event.hasCtrl() && event.code() == dev.tamboui.tui.event.KeyCode.CHAR) {
                        char c = Character.toLowerCase(event.character());
                        if (c >= 'a' && c <= 'z') {
                            stdin.write(c - 'a' + 1);
                            stdin.flush();
                        }
                    }
            }
        } catch (IOException ignored) {
            appendBanner("\n[local-shell] input failed\n");
        }
    }

    private void write(String text) throws IOException {
        stdin.write(text.getBytes(StandardCharsets.UTF_8));
        stdin.flush();
    }

    private void pumpOutput() {
        try (InputStream out = process.getInputStream()) {
            byte[] buffer = new byte[4096];
            int read;
            while ((read = out.read(buffer)) != -1) {
                byte[] copy = new byte[read];
                System.arraycopy(buffer, 0, copy, 0, read);
                emulator.accept(copy);
            }
        } catch (IOException e) {
            if (!closed.get()) {
                appendBanner("\n[local-shell] output pump failed: " + e.getMessage() + "\n");
            }
        }
    }

    private void startExitWatcher() {
        Thread watcher = new Thread(() -> {
            try {
                exitCode = process.waitFor();
                alive = false;
                appendBanner("\n[local-shell] process exited with code " + exitCode + "\n");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "terminal-playground-shell-exit-" + title);
        watcher.setDaemon(true);
        watcher.start();
    }

    private void appendBanner(String text) {
        emulator.accept(text.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        alive = false;
        process.destroy();
    }
}
