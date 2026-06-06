package dev.tamboui.demo.jitsi;

import java.util.List;

/**
 * Session seam for the native Jitsi room shell.
 * <p>
 * Phase 1 uses a simulated implementation, but the surface is intentionally shaped
 * so a real sidecar or bridge-backed implementation can replace it later.
 */
public interface JitsiShellSession {

    /**
     * Advances time-driven state for animations or simulated events.
     *
     * @param tick monotonically increasing render tick
     */
    void onTick(long tick);

    /**
     * Joins the given room or URL.
     *
     * @param roomText room identifier or URL
     */
    void join(String roomText);

    /**
     * Leaves the current room if connected.
     */
    void leave();

    /**
     * Toggles local microphone mute state.
     */
    void toggleMute();

    /**
     * Toggles local camera enablement state.
     */
    void toggleCamera();

    /**
     * Simulates a participant joining the room.
     */
    void seedParticipantJoin();

    /**
     * Simulates a participant leaving the room.
     */
    void seedParticipantLeave();

    /**
     * Sends a chat message into the room.
     *
     * @param message the message text
     */
    void sendChatMessage(String message);

    /**
     * Returns whether the session is currently connected.
     *
     * @return true when connected
     */
    boolean connected();

    /**
     * Returns whether the local microphone is muted.
     *
     * @return true when muted
     */
    boolean muted();

    /**
     * Returns whether the local camera is enabled.
     *
     * @return true when enabled
     */
    boolean cameraEnabled();

    /**
     * Returns the current room label.
     *
     * @return room label
     */
    String roomLabel();

    /**
     * Returns the human-readable connection state.
     *
     * @return connection state label
     */
    String connectionState();

    /**
     * Returns a compact connection status label.
     *
     * @return status label
     */
    String statusLabel();

    /**
     * Returns a description of the backend seam in use.
     *
     * @return backend description
     */
    String backendLabel();

    /**
     * Returns the planned next backend step.
     *
     * @return next-step description
     */
    String nextMilestone();

    /**
     * Returns current room participants.
     *
     * @return participants
     */
    List<Participant> participants();

    /**
     * Returns the event log.
     *
     * @return event lines
     */
    List<String> events();

    /**
     * Returns recent chat messages.
     *
     * @return chat messages
     */
    List<ChatMessage> chatMessages();

    /**
     * Immutable participant snapshot.
     *
     * @param name participant display name
     * @param muted whether the participant is muted
     * @param cameraOn whether the participant camera is on
     * @param active whether the participant is currently active/highlighted
     */
    record Participant(String name, boolean muted, boolean cameraOn, boolean active) {
    }

    /**
     * Immutable chat message snapshot.
     *
     * @param author message author
     * @param body message body
     * @param local whether the message originated from the local user
     */
    record ChatMessage(String author, String body, boolean local) {
    }
}
