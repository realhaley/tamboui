package dev.tamboui.demo.jitsi;

/**
 * Transport seam for sending commands to, and receiving events from, a future Jitsi sidecar.
 * <p>
 * The phase-1 demo uses an in-memory logging transport, but the interface is intentionally shaped
 * so a real stdio, socket, or process bridge can slot in later.
 */
public interface JitsiSidecarTransport {

    /**
     * Sends a command toward the backend sidecar.
     *
     * @param command command envelope
     */
    void send(JitsiSidecarProtocol.Command command);

    /**
     * Publishes a backend-originated event into the shell.
     *
     * @param event event envelope
     */
    void publish(JitsiSidecarProtocol.Event event);
}
