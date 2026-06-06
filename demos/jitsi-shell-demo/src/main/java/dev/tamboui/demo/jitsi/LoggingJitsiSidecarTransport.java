package dev.tamboui.demo.jitsi;

import java.util.function.Consumer;

/**
 * In-memory logging transport used by the phase-1 demo.
 */
public final class LoggingJitsiSidecarTransport implements JitsiSidecarTransport {

    private final Consumer<String> sink;

    /**
     * Creates the transport.
     *
     * @param sink consumer used to record transport activity
     */
    public LoggingJitsiSidecarTransport(Consumer<String> sink) {
        this.sink = sink;
    }

    @Override
    public void send(JitsiSidecarProtocol.Command command) {
        sink.accept(JitsiSidecarProtocol.describe(command));
    }

    @Override
    public void publish(JitsiSidecarProtocol.Event event) {
        sink.accept(JitsiSidecarProtocol.describe(event));
    }
}
