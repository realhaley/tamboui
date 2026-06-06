package dev.tamboui.demo.jitsi;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import dev.tamboui.layout.Constraint;
import dev.tamboui.style.Color;
import dev.tamboui.toolkit.app.ToolkitRunner;
import dev.tamboui.toolkit.element.Element;
import dev.tamboui.toolkit.element.StyledElement;
import dev.tamboui.toolkit.elements.Panel;
import dev.tamboui.toolkit.event.EventResult;
import dev.tamboui.tui.TuiConfig;
import dev.tamboui.tui.event.KeyCode;
import dev.tamboui.tui.event.KeyEvent;
import dev.tamboui.widgets.input.TextInputState;

import static dev.tamboui.toolkit.Toolkit.*;

/**
 * First non-browser Jitsi room shell demo.
 * <p>
 * This phase-1 app proves a native TamboUI room shell with simulated room state,
 * participants, and events, while keeping a clean seam for a future real Jitsi backend.
 */
public class JitsiShellDemo {

    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Color CYAN = Color.rgb(0, 180, 216);
    private static final Color GREEN = Color.rgb(46, 204, 113);
    private static final Color YELLOW = Color.rgb(241, 196, 15);
    private static final Color DIM = Color.rgb(127, 140, 141);
    private static final Color BRIGHT = Color.rgb(236, 240, 241);

    private final TextInputState roomInput = new TextInputState("meet.jit.si/max-demo");
    private final TextInputState chatInput = new TextInputState("hello from native shell");
    private final JitsiShellSession session;
    private long tick;

    /**
     * Creates the demo with default simulated room state.
     */
    public JitsiShellDemo() {
        this.session = new FakeJitsiShellSession(new StreamJitsiSidecarTransport(this::discardOutboundLine, this::appendTransportLog));
    }

    /**
     * Launches the demo application.
     *
     * @param args ignored command line arguments
     * @throws Exception if terminal startup or rendering fails
     */
    public static void main(String[] args) throws Exception {
        new JitsiShellDemo().run();
    }

    /**
     * Runs the terminal UI until the user quits.
     *
     * @throws Exception if terminal startup or rendering fails
     */
    public void run() throws Exception {
        var config = TuiConfig.builder()
            .mouseCapture(true)
            .tickRate(Duration.ofMillis(150))
            .build();

        try (var runner = ToolkitRunner.builder().config(config).build()) {
            runner.run(this::render);
        }
    }

    private Element render() {
        tick++;
        session.onTick(tick);

        return column(
            header(),
            row(
                conferencePane().constraint(Constraint.percentage(38)),
                participantsPane().constraint(Constraint.percentage(22)),
                eventsPane().constraint(Constraint.percentage(20)),
                chatPane().constraint(Constraint.percentage(20))
            ).constraint(Constraint.fill()),
            controlsPane().constraint(Constraint.length(8))
        ).focusable().id("root").onKeyEvent(this::handleKey);
    }

    private StyledElement<?> header() {
        var statusColor = session.connected() ? GREEN : YELLOW;
        return row(
            text(" jitsi-shell ").fg(CYAN).bold(),
            text("native room shell demo  ").fg(BRIGHT),
            text(LocalTime.now().format(CLOCK)).fg(DIM),
            spacer(),
            text(session.statusLabel()).fg(statusColor).bold()
        ).constraint(Constraint.length(1));
    }

    private StyledElement<?> conferencePane() {
        var lines = new ArrayList<StyledElement<?>>();
        lines.add(text("Room").fg(CYAN).bold());
        lines.add(text(session.roomLabel()).fg(BRIGHT));
        lines.add(spacerLine());
        lines.add(text("Goal: prove room/session UX before audio/video").fg(DIM));
        lines.add(text("Connection state").fg(CYAN).bold());
        lines.add(text("- " + session.connectionState()).fg(BRIGHT));
        lines.add(text("- backend: " + session.backendLabel()).fg(DIM));
        lines.add(text("- transport: JSON lines over future sidecar stream").fg(DIM));
        lines.add(text("- media: not connected yet").fg(DIM));
        lines.add(spacerLine());
        lines.add(text("Next real milestone").fg(CYAN).bold());
        lines.add(text("- " + session.nextMilestone()).fg(BRIGHT));
        lines.add(text("- replace discard sink with real process IO").fg(BRIGHT));

        return panel("Conference", column(lines.toArray(new StyledElement<?>[0])));
    }

    private StyledElement<?> participantsPane() {
        return panel("Participants",
            list()
                .displayOnly()
                .data(session.participants(), participant -> text(formatParticipant(participant)).fg(participant.active() ? GREEN : BRIGHT))
                .scrollToEnd());
    }

    private StyledElement<?> eventsPane() {
        return panel("Event Log",
            list()
                .displayOnly()
                .data(session.events(), event -> text(event).fg(BRIGHT))
                .scrollToEnd());
    }

    private StyledElement<?> chatPane() {
        return panel("Chat",
            list()
                .displayOnly()
                .data(session.chatMessages(), message -> text(formatChat(message)).fg(message.local() ? CYAN : BRIGHT))
                .scrollToEnd());
    }

    private StyledElement<?> controlsPane() {
        return panel("Controls",
            column(
                row(text("Room: ").fg(CYAN), textInput(roomInput).placeholder("server/room or URL")).constraint(Constraint.length(1)),
                row(text("Chat: ").fg(CYAN), textInput(chatInput).placeholder("type message, press s to send")).constraint(Constraint.length(1)),
                row(
                    hint("Enter", "join/leave"),
                    hint("S", "send chat"),
                    hint("M", session.muted() ? "unmute" : "mute"),
                    hint("C", session.cameraEnabled() ? "camera off" : "camera on"),
                    hint("J", "seed join"),
                    hint("L", "seed leave"),
                    hint("Q", "quit")
                ).constraint(Constraint.length(1)),
                text("This is a real shell architecture stub, not a browser launcher.").fg(DIM),
                text("It is intentionally media-free for phase 1, but protocol and transport shapes are now concrete.").fg(DIM)
            )
        );
    }

    private Panel panel(String title, StyledElement<?> content) {
        return dev.tamboui.toolkit.Toolkit.panel(content).title(title).rounded().borderColor(Color.CYAN).padding(1);
    }

    private StyledElement<?> spacerLine() {
        return text("");
    }

    private StyledElement<?> hint(String key, String label) {
        return row(
            text("[" + key + "]").fg(YELLOW).bold(),
            text(" " + label + "  ").fg(DIM)
        );
    }

    private String formatParticipant(JitsiShellSession.Participant participant) {
        String flags = (participant.muted() ? " muted" : " live") + (participant.cameraOn() ? " cam" : " nocam");
        return participant.name() + " ·" + flags;
    }

    private String formatChat(JitsiShellSession.ChatMessage message) {
        return message.author() + ": " + message.body();
    }

    private void discardOutboundLine(String line) {
        // phase-1 stub, intentionally no real process yet
    }

    private void appendTransportLog(String line) {
        if (session instanceof FakeJitsiShellSession fakeSession) {
            fakeSession.events().add(LocalTime.now().format(CLOCK) + "  transport " + line);
        }
    }

    private EventResult handleKey(KeyEvent event) {
        if (event.code() == KeyCode.ENTER) {
            if (session.connected()) {
                session.leave();
            } else {
                session.join(roomInput.text());
            }
            return EventResult.HANDLED;
        }
        if (event.code() == KeyCode.CHAR) {
            switch (Character.toLowerCase(event.character())) {
                case 'q':
                    return EventResult.UNHANDLED;
                case 's':
                    session.sendChatMessage(chatInput.text());
                    return EventResult.HANDLED;
                case 'm':
                    session.toggleMute();
                    return EventResult.HANDLED;
                case 'c':
                    session.toggleCamera();
                    return EventResult.HANDLED;
                case 'j':
                    session.seedParticipantJoin();
                    return EventResult.HANDLED;
                case 'l':
                    session.seedParticipantLeave();
                    return EventResult.HANDLED;
                default:
                    break;
            }
        }
        return EventResult.UNHANDLED;
    }
}
