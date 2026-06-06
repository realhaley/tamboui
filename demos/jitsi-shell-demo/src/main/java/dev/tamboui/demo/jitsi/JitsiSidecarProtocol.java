package dev.tamboui.demo.jitsi;

/**
 * Minimal sidecar-shaped protocol model for a future real backend.
 * <p>
 * This is intentionally tiny in phase 1. It documents the contract shape the UI expects
 * without pretending a transport or Jitsi engine already exists.
 */
public final class JitsiSidecarProtocol {

    private JitsiSidecarProtocol() {
    }

    /**
     * Command envelope the shell could send to a real backend sidecar.
     *
     * @param type command type
     * @param payload command payload
     */
    public record Command(String type, String payload) {
    }

    /**
     * Event envelope the shell could receive from a real backend sidecar.
     *
     * @param type event type
     * @param payload event payload
     */
    public record Event(String type, String payload) {
    }

    /**
     * Produces a readable command description for logs or debugging.
     *
     * @param command the command to describe
     * @return formatted command text
     */
    public static String describe(Command command) {
        return "command " + command.type() + " -> " + command.payload();
    }

    /**
     * Produces a readable event description for logs or debugging.
     *
     * @param event the event to describe
     * @return formatted event text
     */
    public static String describe(Event event) {
        return "event " + event.type() + " <- " + event.payload();
    }
}
