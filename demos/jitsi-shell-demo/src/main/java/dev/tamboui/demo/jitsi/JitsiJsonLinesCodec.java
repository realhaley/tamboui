package dev.tamboui.demo.jitsi;

/**
 * Tiny JSON-lines codec for sidecar command and event envelopes.
 * <p>
 * This is intentionally minimal and hand-rolled for the demo so the protocol shape is explicit
 * without dragging in a serialization stack before a real sidecar exists.
 */
public final class JitsiJsonLinesCodec {

    private JitsiJsonLinesCodec() {
    }

    /**
     * Encodes a command as one JSON-lines string.
     *
     * @param command command to encode
     * @return encoded line without trailing newline
     */
    public static String encode(JitsiSidecarProtocol.Command command) {
        return "{\"direction\":\"command\",\"type\":\"" + escape(command.type())
            + "\",\"payload\":\"" + escape(command.payload()) + "\"}";
    }

    /**
     * Encodes an event as one JSON-lines string.
     *
     * @param event event to encode
     * @return encoded line without trailing newline
     */
    public static String encode(JitsiSidecarProtocol.Event event) {
        return "{\"direction\":\"event\",\"type\":\"" + escape(event.type())
            + "\",\"payload\":\"" + escape(event.payload()) + "\"}";
    }

    /**
     * Decodes a JSON-lines command produced by this codec.
     *
     * @param line encoded line
     * @return decoded command
     */
    public static JitsiSidecarProtocol.Command decodeCommand(String line) {
        return new JitsiSidecarProtocol.Command(extract(line, "type"), extract(line, "payload"));
    }

    /**
     * Decodes a JSON-lines event produced by this codec.
     *
     * @param line encoded line
     * @return decoded event
     */
    public static JitsiSidecarProtocol.Event decodeEvent(String line) {
        return new JitsiSidecarProtocol.Event(extract(line, "type"), extract(line, "payload"));
    }

    private static String extract(String line, String key) {
        String prefix = "\"" + key + "\":\"";
        int start = line.indexOf(prefix);
        if (start < 0) {
            return "";
        }
        start += prefix.length();
        int end = line.indexOf('"', start);
        if (end < 0) {
            return "";
        }
        return unescape(line.substring(start, end));
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String unescape(String text) {
        return text.replace("\\\"", "\"").replace("\\\\", "\\");
    }
}
