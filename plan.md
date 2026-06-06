# Jitsi Shell Demo Plan

## BLUF
This repo now contains an honest **native, non-browser Jitsi room shell prototype skeleton** under `demos/jitsi-shell-demo`.

It is **not** a real Jitsi client yet.
What exists today is the right shape to continue toward one without pretending the hard parts are solved.

## What exists now

### Demo module
- `demos/jitsi-shell-demo/build.gradle.kts`
- `demos/jitsi-shell-demo/src/main/java/dev/tamboui/demo/jitsi/JitsiShellDemo.java`
- `docs/video/jitsi-shell-demo.tape`

### Session / backend seam
- `JitsiShellSession.java`
- `FakeJitsiShellSession.java`

### Protocol / transport seam
- `JitsiSidecarProtocol.java`
- `JitsiSidecarTransport.java`
- `LoggingJitsiSidecarTransport.java`
- `StreamJitsiSidecarTransport.java`
- `JitsiJsonLinesCodec.java`

## What the current demo proves
- a native TamboUI shell can model a Jitsi-like room UI
- room/session lifecycle can be represented cleanly
- participant state and event flow can be rendered well
- chat flow can be represented in the UI
- a future backend can be isolated behind protocol + transport seams

## What it does not prove yet
- real Jitsi signaling
- real conference join to meet.jit.si or self-hosted Jitsi
- real WebRTC/media transport
- real audio capture/playback
- real video capture/rendering
- real sidecar process communication

## Current architecture

### 1. UI shell
`JitsiShellDemo`

Responsibilities:
- render room state
- render participants
- render event log
- render chat panel
- capture keyboard actions

### 2. Session API
`JitsiShellSession`

Responsibilities:
- room lifecycle
- local mute/camera state
- participant snapshots
- event log snapshots
- chat snapshots

### 3. Fake backend
`FakeJitsiShellSession`

Responsibilities:
- simulate room join/leave
- simulate participant changes
- simulate chat activity
- emit protocol/transport activity

### 4. Protocol model
`JitsiSidecarProtocol`

Responsibilities:
- define command/event envelope shape
- keep backend seam explicit

### 5. Concrete transport shape
`JitsiSidecarTransport`
`StreamJitsiSidecarTransport`
`JitsiJsonLinesCodec`

Responsibilities:
- make the future sidecar link concrete
- model JSON-lines over stdio/stream shape
- avoid burying transport details in UI code

## Recommended next steps

### Phase 2: real two-process stub
Goal: move from “single-process architecture demo” to “actual multi-process prototype”.

Needed:
1. Create a standalone sidecar stub module/app
2. Run it as a child process from the shell transport
3. Exchange JSON-lines over stdio
4. Feed sidecar events back into the shell
5. Replace local simulation triggers with sidecar-driven updates where possible

Expected outcome:
- the shell becomes a real frontend process
- the sidecar becomes a real backend process
- the transport abstraction gets validated

### Phase 3: real Jitsi backend investigation
Goal: determine the least-wrong implementation path for actual Jitsi compatibility.

Most likely path:
- sidecar built around **lib-jitsi-meet / JS runtime**, not pure Java-only media/signaling

Investigate:
1. Node-based sidecar using lib-jitsi-meet
2. conference join flow
3. participant/event subscriptions
4. chat/data channel support
5. mute/unmute control path

Reason:
Modern Jitsi Meet is fundamentally shaped around WebRTC + lib-jitsi-meet era architecture.
Trying to force the whole problem through `libjitsi` alone is likely the wrong bet.

### Phase 4: audio first
Goal: deliver the first genuinely useful native feature.

Needed:
1. local mute/unmute wired to real backend
2. remote participant presence from actual room
3. audio-only join path
4. playback and capture device handling
5. failure/status UX

Reason:
Audio-first is dramatically more realistic than jumping straight to full video tiles.

### Phase 5: video later
Goal: only after signaling and audio are stable.

Needed:
1. frame ingestion from backend
2. tile layout strategy in terminal/native UI
3. fallback modes for low bandwidth / no video
4. local preview strategy
5. performance testing

## Concrete implementation tasks

### A. Add a standalone sidecar stub module
Possible shape:
- `demos/jitsi-shell-sidecar-stub/` or `tools/jitsi-shell-sidecar/`

It should:
- read JSON-lines commands from stdin
- emit JSON-lines events on stdout
- simulate join/chat/participant activity deterministically

### B. Replace discard sink with real process IO
Current code still discards outbound transport lines.

Needed:
- spawn process
- write outbound commands to sidecar stdin
- read stdout on a background thread
- decode incoming events
- push them into session state safely

### C. Introduce event application API
The session side should gain something like:
- `applyEvent(JitsiSidecarProtocol.Event event)`

This will let the transport drive state changes instead of direct local simulation.

### D. Separate domain state from fake behavior
Likely split `FakeJitsiShellSession` into:
- room state model
- event applier
- fake simulation driver

That will make swapping to a real sidecar much less painful.

## Risks / reality checks
- **Hard part is not the shell UI**. The shell UI is already in reasonable shape.
- **Hard part is the real backend**: Jitsi signaling, WebRTC, media, device handling.
- `libjitsi` may help in narrow areas, but it is probably not the whole answer for a modern Jitsi Meet-compatible client.
- A pure Java terminal-native client may be possible in pieces, but the most credible path is still:
  - native TamboUI shell frontend
  - JS/lib-jitsi-meet sidecar backend
  - explicit transport between them

## Definition of “real progress” from here
A meaningful next milestone is **not** more mock state.
A meaningful next milestone is:
- a separate sidecar process exists
- the shell talks to it over stdio
- join/chat/participant events move across that boundary

That is the point where this becomes a real prototype rather than just a well-designed demo.

## Useful commands
Build current demo:
```bash
./gradlew :demos:jitsi-shell-demo:build
```

Format current demo:
```bash
./gradlew :demos:jitsi-shell-demo:spotlessApply
```

## Suggested branch intent
This branch is a planning + scaffold branch.
If continued, the next branch could focus specifically on:
- `sidecar-stdio-stub`
- `libjitsi-meet-sidecar-spike`
- `audio-first-backend`

## Bottom line
The right next move is to stop expanding the in-process fake and instead validate the **frontend/backend split** with a real sidecar stub.
That will tell us quickly whether this architecture is actually viable for a native Jitsi client without a browser.
