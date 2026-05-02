/*
 * Copyright TamboUI Contributors
 * SPDX-License-Identifier: MIT
 */
package dev.tamboui.terminal.spi;

import java.util.List;
import java.util.stream.Collectors;

import dev.tamboui.util.SafeServiceLoader;

/**
 * Discovers {@link TerminalSessionProvider} implementations via {@link java.util.ServiceLoader}.
 */
public final class TerminalSessionProviderFactory {

    private TerminalSessionProviderFactory() {
        // Utility class
    }

    /**
     * Returns the preferred terminal session provider.
     * <p>
     * Selection order matches existing backend resolution conventions:
     * system property {@code tamboui.terminal.provider}, then environment variable
     * {@code TAMBOUI_TERMINAL_PROVIDER}, then classpath order.
     *
     * @return resolved provider
     */
    public static TerminalSessionProvider create() {
        String selected = System.getProperty("tamboui.terminal.provider");
        if (selected == null || selected.isEmpty()) {
            selected = System.getenv("TAMBOUI_TERMINAL_PROVIDER");
        }

        List<TerminalSessionProvider> providers = SafeServiceLoader.load(TerminalSessionProvider.class);
        if (providers.isEmpty()) {
            throw new TerminalSessionException(
                    "No TerminalSessionProvider found on classpath.\n" +
                            "Add a terminal provider module such as tamboui-jline-terminal."
            );
        }

        if (selected == null || selected.isEmpty()) {
            return providers.get(0);
        }

        final String providerSelection = selected;

        return providers.stream()
                .filter(provider -> provider.name().equals(providerSelection)
                        || provider.getClass().getName().equals(providerSelection))
                .findFirst()
                .orElseThrow(() -> new TerminalSessionException(
                        "No TerminalSessionProvider found for '" + providerSelection + "'.\n" +
                                "Available providers: " + formatProviders(providers)
                ));
    }

    private static String formatProviders(List<TerminalSessionProvider> providers) {
        return providers.stream()
                .map(provider -> provider.name() + " (" + provider.getClass().getName() + ")")
                .collect(Collectors.joining(", "));
    }
}
