package dev.tamboui.demo.jitsi;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Simulated phase-1 session backend for the Jitsi shell demo.
 */
public final class FakeJitsiShellSession implements JitsiShellSession {

    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final List<Participant> participants = new ArrayList<Participant>();
    private final List<String> events = new ArrayList<String>();
    private final List<ChatMessage> chatMessages = new ArrayList<ChatMessage>();
    private final JitsiSidecarTransport transport;
    private boolean connected;
    private boolean muted = true;
    private boolean cameraEnabled;
    private String room = "not connected";
    private String connectionState = "idle";
    private int seedIndex;

    /**
     * Creates the simulated session backend.
     */
    public FakeJitsiShellSession() {
        this(new LoggingJitsiSidecarTransport(message -> {
        }));
    }

    /**
     * Creates the simulated session backend with an explicit transport seam.
     *
     * @param transport sidecar transport implementation
     */
    public FakeJitsiShellSession(JitsiSidecarTransport transport) {
        this.transport = transport;
        events.add("ready: awaiting room join");
    }

    @Override
    public void onTick(long tick) {
        if (connected && tick % 20 == 0 && !participants.isEmpty()) {
            int activeIndex = (int) ((tick / 20) % participants.size());
            for (int i = 0; i < participants.size(); i++) {
                Participant p = participants.get(i);
                participants.set(i, new Participant(p.name(), p.muted(), p.cameraOn(), i == activeIndex));
            }
        }
        if (connected && tick % 40 == 0) {
            maybeSimulateRemoteChat();
        }
    }

    @Override
    public void join(String roomText) {
        connected = true;
        room = roomText == null || roomText.isBlank() ? "meet.jit.si/max-demo" : roomText;
        connectionState = "joined";
        participants.clear();
        chatMessages.clear();
        participants.addAll(Arrays.asList(
            new Participant("max", muted, cameraEnabled, false),
            new Participant("haley-bot", true, false, true),
            new Participant("guest-1", false, true, false)
        ));
        chatMessages.add(new ChatMessage("haley-bot", "native shell connected, media bridge still simulated", false));
        send(new JitsiSidecarProtocol.Command("join", room));
        log("joined room " + room);
        log("conference shell ready, media bridge pending");
    }

    @Override
    public void leave() {
        if (!connected) {
            return;
        }
        send(new JitsiSidecarProtocol.Command("leave", room));
        connected = false;
        connectionState = "idle";
        participants.clear();
        chatMessages.clear();
        log("left room " + room);
        room = "not connected";
    }

    @Override
    public void toggleMute() {
        muted = !muted;
        if (connected && !participants.isEmpty()) {
            Participant me = participants.get(0);
            participants.set(0, new Participant(me.name(), muted, me.cameraOn(), me.active()));
        }
        send(new JitsiSidecarProtocol.Command("mute", Boolean.toString(muted)));
        log(muted ? "local mic muted" : "local mic unmuted");
    }

    @Override
    public void toggleCamera() {
        cameraEnabled = !cameraEnabled;
        if (connected && !participants.isEmpty()) {
            Participant me = participants.get(0);
            participants.set(0, new Participant(me.name(), me.muted(), cameraEnabled, me.active()));
        }
        send(new JitsiSidecarProtocol.Command("camera", Boolean.toString(cameraEnabled)));
        log(cameraEnabled ? "local camera enabled" : "local camera disabled");
    }

    @Override
    public void seedParticipantJoin() {
        if (!connected) {
            log("cannot seed join event before connecting");
            return;
        }
        seedIndex++;
        String name = "guest-" + (seedIndex + 1);
        participants.add(new Participant(name, true, seedIndex % 2 == 0, false));
        publish(new JitsiSidecarProtocol.Event("participant-joined", name));
        log("participant joined: " + name);
    }

    @Override
    public void seedParticipantLeave() {
        if (!connected || participants.size() <= 1) {
            log("no removable remote participant");
            return;
        }
        Participant removed = participants.remove(participants.size() - 1);
        publish(new JitsiSidecarProtocol.Event("participant-left", removed.name()));
        log("participant left: " + removed.name());
    }

    @Override
    public void sendChatMessage(String message) {
        if (!connected) {
            log("cannot send chat before connecting");
            return;
        }
        if (message == null || message.isBlank()) {
            log("ignored empty chat message");
            return;
        }
        chatMessages.add(new ChatMessage("max", message.trim(), true));
        send(new JitsiSidecarProtocol.Command("chat-send", message.trim()));
        log("chat sent: " + message.trim());
    }

    @Override
    public boolean connected() {
        return connected;
    }

    @Override
    public boolean muted() {
        return muted;
    }

    @Override
    public boolean cameraEnabled() {
        return cameraEnabled;
    }

    @Override
    public String roomLabel() {
        return room;
    }

    @Override
    public String connectionState() {
        return connectionState;
    }

    @Override
    public String statusLabel() {
        return connected ? "CONNECTED" : "DISCONNECTED";
    }

    @Override
    public String backendLabel() {
        return "transport-backed simulated sidecar";
    }

    @Override
    public String nextMilestone() {
        return "replace logging transport with real sidecar process bridge";
    }

    @Override
    public List<Participant> participants() {
        return participants;
    }

    @Override
    public List<String> events() {
        return events;
    }

    @Override
    public List<ChatMessage> chatMessages() {
        return chatMessages;
    }

    private void maybeSimulateRemoteChat() {
        if (chatMessages.size() % 2 == 0) {
            chatMessages.add(new ChatMessage("guest-1", "looks good, waiting for real media bridge", false));
            publish(new JitsiSidecarProtocol.Event("chat-received", "guest-1"));
            log("chat received from guest-1");
        }
    }

    private void send(JitsiSidecarProtocol.Command command) {
        transport.send(command);
        log(JitsiSidecarProtocol.describe(command));
    }

    private void publish(JitsiSidecarProtocol.Event event) {
        transport.publish(event);
        log(JitsiSidecarProtocol.describe(event));
    }

    private void log(String message) {
        events.add(LocalTime.now().format(CLOCK) + "  " + message);
        if (events.size() > 100) {
            events.remove(0);
        }
    }
}
