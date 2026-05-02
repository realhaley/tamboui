package dev.tamboui.demo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import dev.tamboui.layout.Constraint;
import dev.tamboui.layout.Rect;
import dev.tamboui.style.Color;
import dev.tamboui.terminal.Frame;
import dev.tamboui.toolkit.element.Element;
import dev.tamboui.toolkit.element.RenderContext;
import dev.tamboui.toolkit.element.Size;
import dev.tamboui.toolkit.event.EventResult;
import dev.tamboui.tui.event.KeyCode;
import dev.tamboui.tui.event.KeyEvent;

import static dev.tamboui.toolkit.Toolkit.panel;
import static dev.tamboui.toolkit.Toolkit.terminalPane;

final class TerminalPlaygroundArea implements Element {

    private final List<TerminalWindow> windows = new ArrayList<TerminalWindow>();
    private final Random random = new Random();
    private int nextWindowId = 4;
    private long tick;

    TerminalPlaygroundArea() {
        try {
            windows.add(TerminalWindow.createShellWindow(1, "shell", 2, 1, 40, 10));
        } catch (Exception e) {
            windows.add(new TerminalWindow(1, "shell-fallback", 2, 1, 40, 10,
                    "$ shell launch failed\n" + e.getMessage() + "\n"));
        }
        windows.add(new TerminalWindow(2, "unicode", 24, 5, 34, 8,
                "$ emoji-check\n❤️  ☺️  ✈️  🇩🇰\n👨‍👩‍👧‍👦  👍🏽  ☕  ⭐\nwidth=2 occupancy=ok\n"));
        windows.add(new TerminalWindow(3, "server", 55, 2, 30, 9,
                "$ tail -f app.log\n19:40 server started\n19:41 GET /health 200\n19:42 GET /emoji 200\nready\n"));
    }

    @Override
    public void render(Frame frame, Rect area, RenderContext context) {
        tick++;
        animateWindows();

        for (int i = 0; i < windows.size(); i++) {
            TerminalWindow window = windows.get(i);
            if (context.isFocused(window.panelId()) && i < windows.size() - 1) {
                windows.remove(i);
                windows.add(window);
                break;
            }
        }

        for (TerminalWindow window : windows) {
            renderWindow(frame, area, context, window);
        }
    }

    private void renderWindow(Frame frame, Rect area, RenderContext context, TerminalWindow window) {
        int relX = Math.max(0, Math.min(window.x, Math.max(0, area.width() - window.width)));
        int relY = Math.max(0, Math.min(window.y, Math.max(0, area.height() - window.height)));
        Rect panelArea = new Rect(area.x() + relX, area.y() + relY, window.width, window.height);

        frame.buffer().clear(panelArea);

        boolean focused = context.isFocused(window.panelId());
        panel(window.title, () -> terminalPane(window.screen()).fill())
                .id(window.panelId())
                .rounded()
                .borderColor(focused ? Color.WHITE : Color.CYAN)
                .focusedBorderColor(Color.WHITE)
                .focusable()
                .draggable((deltaX, deltaY) -> {
                    window.x += deltaX;
                    window.y += deltaY;
                })
                .onKeyEvent(event -> handleWindowKey(window, event))
                .render(frame, panelArea, context);
    }

    private EventResult handleWindowKey(TerminalWindow window, KeyEvent event) {
        if (event.isCharIgnoreCase('x') && event.hasAlt()) {
            closeWindow(window);
            return EventResult.HANDLED;
        }

        if (window.isShell() && !event.hasAlt()) {
            if (event.code() == KeyCode.UP || event.code() == KeyCode.DOWN || event.code() == KeyCode.LEFT || event.code() == KeyCode.RIGHT
                    || event.code() == KeyCode.ENTER || event.code() == KeyCode.BACKSPACE || event.code() == KeyCode.DELETE
                    || event.code() == KeyCode.TAB || event.code() == KeyCode.HOME || event.code() == KeyCode.END
                    || event.code() == KeyCode.ESCAPE || event.code() == KeyCode.CHAR || event.hasCtrl()) {
                window.sendKey(event);
                return EventResult.HANDLED;
            }
        }

        int step = event.hasShift() ? 5 : 1;
        if (event.hasAlt()) {
            if (event.code() == KeyCode.UP) {
                window.resizeBy(0, -step);
                return EventResult.HANDLED;
            }
            if (event.code() == KeyCode.DOWN) {
                window.resizeBy(0, step);
                return EventResult.HANDLED;
            }
            if (event.code() == KeyCode.LEFT) {
                window.resizeBy(-step, 0);
                return EventResult.HANDLED;
            }
            if (event.code() == KeyCode.RIGHT) {
                window.resizeBy(step, 0);
                return EventResult.HANDLED;
            }
        }

        if (event.code() == KeyCode.UP) {
            window.y = Math.max(0, window.y - step);
            return EventResult.HANDLED;
        }
        if (event.code() == KeyCode.DOWN) {
            window.y += step;
            return EventResult.HANDLED;
        }
        if (event.code() == KeyCode.LEFT) {
            window.x = Math.max(0, window.x - step);
            return EventResult.HANDLED;
        }
        if (event.code() == KeyCode.RIGHT) {
            window.x += step;
            return EventResult.HANDLED;
        }
        return EventResult.UNHANDLED;
    }

    private void closeWindow(TerminalWindow window) {
        if (windows.size() > 1) {
            windows.remove(window);
            window.close();
        }
    }

    private void createWindow() {
        int x = 3 + random.nextInt(20);
        int y = 2 + random.nextInt(8);
        int variant = nextWindowId % 4;
        TerminalWindow window;
        try {
            if (variant == 0) {
                window = TerminalWindow.createShellWindow(nextWindowId, "shell-" + nextWindowId, x, y, 40, 10);
            } else if (variant == 1) {
                window = new TerminalWindow(nextWindowId, "worker-" + nextWindowId, x, y, 32, 8,
                        "$ worker --follow\njob queued\njob started\n");
            } else if (variant == 2) {
                window = new TerminalWindow(nextWindowId, "notes-" + nextWindowId, x, y, 34, 8,
                        "$ cat unicode.txt\n★ shipping\n☕ break pending\n❤️ emoji pass\n");
            } else {
                window = new TerminalWindow(nextWindowId, "metrics-" + nextWindowId, x, y, 30, 8,
                        "$ watch metrics\ncpu 12%\nmem 48%\nlatency 22ms\n");
            }
        } catch (Exception e) {
            window = new TerminalWindow(nextWindowId, "shell-fallback-" + nextWindowId, x, y, 40, 8,
                    "$ shell launch failed\n" + e.getMessage() + "\n");
        }
        nextWindowId++;
        windows.add(window);
    }

    private void animateWindows() {
        int nonShellIndex = 0;
        for (TerminalWindow window : windows) {
            if (window.isShell()) {
                continue;
            }
            if (nonShellIndex == 0 && tick % 10 == 0) {
                window.append(String.format("> Task :suite:test-%02d\n", Long.valueOf((tick / 10) % 60)));
            } else if (nonShellIndex == 1 && tick % 14 == 0) {
                window.append(String.format("sample[%02d] ❤️ ☺️ ✈️ 🇩🇰 👍🏽\n", Long.valueOf((tick / 14) % 60)));
            } else if (nonShellIndex == 2 && tick % 8 == 0) {
                window.append(String.format("19:%02d GET /stream 200\n", Long.valueOf((40 + (tick / 8)) % 60)));
            }
            nonShellIndex++;
        }
    }

    @Override
    public Size preferredSize(int availableWidth, int availableHeight, RenderContext context) {
        return Size.UNKNOWN;
    }

    @Override
    public Constraint constraint() {
        return Constraint.fill();
    }

    @Override
    public EventResult handleKeyEvent(KeyEvent event, boolean focused) {
        if (event.hasAlt() && event.isCharIgnoreCase('n')) {
            createWindow();
            return EventResult.HANDLED;
        }
        return EventResult.UNHANDLED;
    }
}
