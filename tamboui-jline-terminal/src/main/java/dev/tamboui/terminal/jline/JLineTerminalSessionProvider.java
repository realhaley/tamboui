/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.jline;

import java.io.IOException;

import org.jline.terminal.TerminalBuilder;

import dev.tamboui.terminal.spi.TerminalLaunchSpec;
import dev.tamboui.terminal.spi.TerminalSession;
import dev.tamboui.terminal.spi.TerminalSessionProvider;

/**
 * JLine-backed {@link TerminalSessionProvider} scaffold.
 * <p>
 * The module depends on JLine so future work can wire in PTY-backed sessions
 * without adding that dependency to tamboui-core or tamboui-terminal.
 */
public final class JLineTerminalSessionProvider implements TerminalSessionProvider {

    @Override
    public TerminalSession create(TerminalLaunchSpec spec) throws IOException {
        TerminalBuilder.builder();
        return new JLineTerminalSession(spec);
    }
}
