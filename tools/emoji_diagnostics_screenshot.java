///usr/bin/env jbang "$0" "$@" ; exit $?
//DEPS dev.tamboui:tamboui-core:LATEST

package dev.tamboui.demo.diagnostics;

import dev.tamboui.buffer.Buffer;
import dev.tamboui.buffer.Cell;
import dev.tamboui.layout.Rect;
import dev.tamboui.style.Color;
import dev.tamboui.style.Style;
import dev.tamboui.text.CharWidth;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Headless diagnostics renderer for emoji width and occupancy behavior.
 */
public class emoji_diagnostics_screenshot {

    private static final int TERM_WIDTH = 92;
    private static final int TERM_HEIGHT = 16;
    private static final int CELL_WIDTH = 18;
    private static final int CELL_HEIGHT = 30;
    private static final java.awt.Color DEFAULT_BG = new java.awt.Color(0x0E0E0E);
    private static final java.awt.Color DEFAULT_FG = new java.awt.Color(0xE6E6E6);
    private static final java.awt.Color GRID = new java.awt.Color(255, 255, 255, 36);
    private static final java.awt.Color CONT_BG = new java.awt.Color(0x3A233A);
    private static final java.awt.Color SAMPLE_BG = new java.awt.Color(0x1A1F2B);
    private static final java.awt.Color META_BG = new java.awt.Color(0x18261C);

    private static final String[] SAMPLES = {"❤️", "☺️", "✈️", "🇩🇰", "👨‍👩‍👧‍👦", "👍🏽", "☕", "⭐"};

    public static void main(String[] args) throws Exception {
        Path repoRoot = Paths.get("").toAbsolutePath().normalize();
        Path outputDir = repoRoot.resolve("output");
        Files.createDirectories(outputDir);
        Path output = args.length > 0 ? Paths.get(args[0]) : outputDir.resolve("emoji-diagnostics.png");

        Buffer buffer = buildDiagnosticsBuffer();
        writeBuffer(buffer, output);
        System.out.println("emoji diagnostics screenshot written to " + output);
    }

    public static Buffer buildDiagnosticsBuffer() {
        Buffer buffer = Buffer.empty(new Rect(0, 0, TERM_WIDTH, TERM_HEIGHT));
        drawDiagnostics(buffer);
        return buffer;
    }

    private static void drawDiagnostics(Buffer buffer) {
        fill(buffer, SAMPLE_BG, 0, 0, buffer.width(), buffer.height());
        write(buffer, 2, 1, "Emoji diagnostics: glyph, width, occupancy, continuation", Style.EMPTY.fg(Color.CYAN).bold());
        write(buffer, 2, 2, "Continuation cells are shaded magenta and marked with ·", Style.EMPTY.fg(Color.GRAY));

        int y = 4;
        for (String sample : SAMPLES) {
            renderSampleRow(buffer, y, sample);
            y++;
        }
    }

    private static void renderSampleRow(Buffer buffer, int y, String sample) {
        int measuredWidth = CharWidth.of(sample);
        Buffer sampleBuffer = Buffer.empty(Rect.of(8, 1));
        sampleBuffer.setString(0, 0, sample, Style.EMPTY.fg(Color.WHITE));

        fill(buffer, SAMPLE_BG, 1, y, 26, 1);
        fill(buffer, META_BG, 28, y, 62, 1);

        write(buffer, 2, y, sample, Style.EMPTY.fg(Color.WHITE));
        write(buffer, 8, y, "w=" + measuredWidth, Style.EMPTY.fg(Color.YELLOW));

        for (int x = 0; x < 8; x++) {
            Cell cell = sampleBuffer.get(x, 0);
            int targetX = 28 + x * 7;
            String symbol = cell.symbol();
            if (cell.isContinuation()) {
                fill(buffer, CONT_BG, targetX, y, 6, 1);
                write(buffer, targetX + 2, y, "·", Style.EMPTY.fg(Color.MAGENTA));
            } else if (!symbol.isEmpty() && !" ".equals(symbol)) {
                write(buffer, targetX + 1, y, symbol, Style.EMPTY.fg(Color.WHITE));
            }
            write(buffer, targetX, y, "|", Style.EMPTY.fg(Color.DARK_GRAY));
        }
        write(buffer, 28 + 8 * 7, y, "|", Style.EMPTY.fg(Color.DARK_GRAY));
    }

    private static void write(Buffer buffer, int x, int y, String text, Style style) {
        buffer.setString(x, y, text, style);
    }

    private static void fill(Buffer buffer, java.awt.Color color, int x, int y, int width, int height) {
        Style style = Style.EMPTY.bg(Color.rgb(color.getRed(), color.getGreen(), color.getBlue()));
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                buffer.set(x + col, y + row, new Cell(" ", style));
            }
        }
    }

    private static void writeBuffer(Buffer buffer, Path output) throws IOException {
        int width = buffer.width();
        int height = buffer.height();
        BufferedImage image = new BufferedImage(width * CELL_WIDTH, height * CELL_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        Font font = findFont("JetBrains Mono", CELL_HEIGHT - 8);
        g.setFont(font);
        FontMetrics metrics = g.getFontMetrics();
        int baseline = CELL_HEIGHT - metrics.getDescent() - 4;

        Rect area = buffer.area();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Cell cell = buffer.get(area.x() + x, area.y() + y);
                Style style = cell.style();
                java.awt.Color bg = style.bg().map(emoji_diagnostics_screenshot::toAwt).orElse(DEFAULT_BG);
                java.awt.Color fg = style.fg().map(emoji_diagnostics_screenshot::toAwt).orElse(DEFAULT_FG);

                int px = x * CELL_WIDTH;
                int py = y * CELL_HEIGHT;
                g.setColor(bg);
                g.fillRect(px, py, CELL_WIDTH, CELL_HEIGHT);
                g.setColor(GRID);
                g.drawRect(px, py, CELL_WIDTH, CELL_HEIGHT);

                String symbol = cell.symbol();
                if (!symbol.isEmpty() && !symbol.equals(" ")) {
                    g.setColor(fg);
                    g.drawString(symbol, px + 2, py + baseline);
                }
            }
        }

        g.setColor(new java.awt.Color(255, 255, 255, 55));
        g.setStroke(new BasicStroke(2f));
        g.drawRect(1, 1, width * CELL_WIDTH - 2, height * CELL_HEIGHT - 2);
        g.dispose();

        ImageIO.write(image, "png", output.toFile());
    }

    private static java.awt.Color toAwt(Color color) {
        Color.Rgb rgb = color.toRgb();
        return new java.awt.Color(rgb.r(), rgb.g(), rgb.b());
    }

    private static Font findFont(String preferred, int size) {
        Font font = new Font(preferred, Font.PLAIN, size);
        if (font.getFamily().equals("Dialog")) {
            return new Font(Font.MONOSPACED, Font.PLAIN, size);
        }
        return font;
    }
}
