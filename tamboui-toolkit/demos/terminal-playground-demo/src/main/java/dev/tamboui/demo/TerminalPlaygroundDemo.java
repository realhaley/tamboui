///usr/bin/env jbang "$0" "$@" ; exit $?
//DEPS dev.tamboui:tamboui-toolkit:LATEST
//DEPS dev.tamboui:tamboui-jline3-backend:LATEST
//SOURCES TerminalPlaygroundArea.java TerminalWindow.java LocalShellSession.java
package dev.tamboui.demo;

import java.time.Duration;

import dev.tamboui.style.Color;
import dev.tamboui.toolkit.app.ToolkitRunner;
import dev.tamboui.tui.TuiConfig;

import static dev.tamboui.toolkit.Toolkit.dock;
import static dev.tamboui.toolkit.Toolkit.panel;
import static dev.tamboui.toolkit.Toolkit.row;
import static dev.tamboui.toolkit.Toolkit.spacer;
import static dev.tamboui.toolkit.Toolkit.text;

public class TerminalPlaygroundDemo {

    public static void main(String[] args) throws Exception {
        new TerminalPlaygroundDemo().run();
    }

    public void run() throws Exception {
        var config = TuiConfig.builder()
                .mouseCapture(true)
                .tickRate(Duration.ofMillis(100))
                .build();

        try (var runner = ToolkitRunner.create(config)) {
            var playground = new TerminalPlaygroundArea();
            runner.run(() -> dock()
                    .top(panel(() -> row(
                            text(" Terminal Playground ").bold().cyan(),
                            spacer(),
                            text(" [Alt n] New Pane ").dim(),
                            text(" [Alt x] Close Pane ").dim(),
                            text(" [Alt Arrows] Resize ").dim(),
                            text(" [Type] Shell Input ").dim(),
                            text(" [Tab] Focus ").dim(),
                            text(" [Drag] Move ").dim(),
                            text(" [Shift] Faster ").dim(),
                            text(" [CTRL c] Quit ").dim()
                    )).rounded().borderColor(Color.DARK_GRAY))
                    .center(playground)
            );
        }
    }
}
