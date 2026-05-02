//DEPS dev.tamboui:tamboui-toolkit:LATEST
//DEPS dev.tamboui:tamboui-terminal:LATEST
//DEPS dev.tamboui:tamboui-jline3-backend:LATEST
/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.demo;

import dev.tamboui.layout.Constraint;
import dev.tamboui.style.Color;
import dev.tamboui.terminal.BackendFactory;
import dev.tamboui.terminal.emulator.InMemoryTerminalEmulator;
import dev.tamboui.toolkit.app.ToolkitApp;
import dev.tamboui.toolkit.element.Element;
import dev.tamboui.toolkit.elements.TerminalPaneState;
import dev.tamboui.toolkit.event.EventResult;
import dev.tamboui.tui.event.KeyEvent;

import static dev.tamboui.toolkit.Toolkit.*;

/**
 * Minimal demo for the terminal pane scaffold.
 */
public class TerminalPaneDemo extends ToolkitApp {

    private final InMemoryTerminalEmulator emulator = new InMemoryTerminalEmulator();
    private final TerminalPaneState terminalState = new TerminalPaneState();
    private int tick;

    public static void main(String[] args) throws Exception {
        BackendFactory.initRecording();
        new TerminalPaneDemo().run();
    }

    public TerminalPaneDemo() {
        banner();
        prompt("pwd");
        output("/workspace/tamboui");
        prompt("git status --short");
        output("A  tamboui-terminal/");
        output("A  tamboui-jline-terminal/");
        output("M  tamboui-toolkit/");
        prompt("ls demos | tail -4");
        output("filemanager-demo");
        output("inline-progress-demo");
        output("terminal-pane-demo");
        output("unicode-demo");
        prompt("echo ready");
        success("ready");
        promptOnly();
        syncState();
    }

    @Override
    protected Element render() {
        return column(
                panel(
                        text(" Terminal Pane Demo ").bold().cyan()
                ).rounded().borderColor(Color.CYAN).length(3),

                row(
                        panel(
                                terminalPane(terminalState)
                        )
                                .title("terminal")
                                .rounded()
                                .borderColor(Color.WHITE)
                                .constraint(Constraint.percentage(70)),

                        panel(
                                column(
                                        text("What this shows").bold().cyan(),
                                        text(""),
                                        text("- neutral terminal SPI"),
                                        text("- in-memory emulator"),
                                        text("- toolkit terminal pane"),
                                        text("- cursor rendering"),
                                        text(""),
                                        text("Press SPACE for fake command"),
                                        text("Press q to quit").dim()
                                )
                        )
                                .title("notes")
                                .rounded()
                                .borderColor(Color.DARK_GRAY)
                                .constraint(Constraint.percentage(30))
                ).fill(),

                panel(
                        text(" space: add line | q: quit ").dim()
                ).rounded().borderColor(Color.DARK_GRAY).length(3)
        ).onKeyEvent(this::handleKey);
    }

    private EventResult handleKey(KeyEvent event) {
        if (event.isChar('q') || event.isChar('Q')) {
            return EventResult.UNHANDLED;
        }
        if (event.isChar(' ')) {
            tick++;
            prompt("run build --tick " + tick);
            info("[info] compiling terminal pane module");
            success("[ok] build completed in 0." + tick + "s");
            promptOnly();
            syncState();
            return EventResult.HANDLED;
        }
        return EventResult.UNHANDLED;
    }

    private void feed(String text) {
        emulator.accept(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private void banner() {
        info("tamboui@demo terminal scaffold preview");
        info("-------------------------------------");
    }

    private void prompt(String command) {
        feed("max@haley tamboui % " + command + "\n");
    }

    private void promptOnly() {
        feed("max@haley tamboui % ");
    }

    private void output(String line) {
        feed(line + "\n");
    }

    private void info(String line) {
        output(line);
    }

    private void success(String line) {
        output(line);
    }

    private void syncState() {
        terminalState.screen(emulator.screen());
    }
}
