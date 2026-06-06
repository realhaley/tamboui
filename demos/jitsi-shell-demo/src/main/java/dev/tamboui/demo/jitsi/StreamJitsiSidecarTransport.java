package dev.tamboui.demo.jitsi;

import java.util.function.Consumer;

/**
 * Stream-shaped transport stub for a future process-backed sidecar.
 * <p>
 * Phase 1 keeps this in-memory, but the API mirrors what a stdio bridge would need:
 * write outbound JSON lines and accept inbound JSON lines.
 */
public final class StreamJitsiSidecarTransport implements JitsiSidecarTransport {

    private final Consumer<String> outboundLineSink;
    private final Consumer<String> activitySink;

    /**
     * Creates the transport.
     *
     * @param outboundLineSink sink for outbound JSON lines
     * @param activitySink sink for transport activity logs
     */
    public StreamJitsiSidecarTransport(Consumer<String> outboundLineSink, Consumer<String> activitySink) {
        this.outboundLineSink = outboundLineSink;
        this.activitySink = activitySink;
    }

    @Override
    public void send(JitsiSidecarProtocol.Command command) {
        String line = JitsiJsonLinesCodec.encode(command);
        outboundLineSink.accept(line);
        activitySink.accept("stdout " + line);
    }

    @Override
    public void publish(JitsiSidecarProtocol.Event event) {
        String line = JitsiJsonLinesCodec.encode(event);
        activitySink.accept("stdin  " + line);
    }

    /**
     * Accepts one inbound JSON-lines event from a future sidecar process.
     *
     * @param line encoded input line
     * @return decoded event
     */
    public JitsiSidecarProtocol.Event acceptInboundEvent(String line) {
        activitySink.accept("stdin  " + line);
        return JitsiJsonLinesCodec.decodeEvent(line);
    }
}
