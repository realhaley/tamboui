/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.spi;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Launch configuration for a terminal session.
 */
public final class TerminalLaunchSpec {

    private final String command;
    private final List<String> args;
    private final Map<String, String> environment;
    private final Path workingDirectory;
    private final TerminalSize initialSize;

    public TerminalLaunchSpec(
            String command,
            List<String> args,
            Map<String, String> environment,
            Path workingDirectory,
            TerminalSize initialSize
    ) {
        this.command = command;
        this.args = args == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(args));
        this.environment = environment == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new LinkedHashMap<>(environment));
        this.workingDirectory = workingDirectory;
        this.initialSize = initialSize == null ? new TerminalSize(80, 24) : initialSize;
    }

    public String command() {
        return command;
    }

    public List<String> args() {
        return args;
    }

    public Map<String, String> environment() {
        return environment;
    }

    public Path workingDirectory() {
        return workingDirectory;
    }

    public TerminalSize initialSize() {
        return initialSize;
    }

    public List<String> commandLine() {
        ArrayList<String> line = new ArrayList<>(1 + args.size());
        line.add(command);
        line.addAll(args);
        return Collections.unmodifiableList(line);
    }
}
