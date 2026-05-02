///usr/bin/env jbang "$0" "$@" ; exit $?

package dev.tamboui.demo.diagnostics;

import dev.tamboui.buffer.Buffer;
import dev.tamboui.buffer.Cell;
import dev.tamboui.export.ExportRequest;
import dev.tamboui.layout.Rect;
import dev.tamboui.style.Color;
import dev.tamboui.style.Style;
import dev.tamboui.text.CharWidth;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Exports the emoji diagnostics buffer through multiple tamboui export paths,
 * intended to run against local compiled repo classes via jbang --class-path.
 */
public class emoji_diagnostics_export_local {

    private static final int TERM_WIDTH = 92;
    private static final int TERM_HEIGHT = 16;
    private static final java.awt.Color CONT_BG = new java.awt.Color(0x3A233A);
    private static final java.awt.Color SAMPLE_BG = new java.awt.Color(0x1A1F2B);
    private static final java.awt.Color META_BG = new java.awt.Color(0x18261C);
    private static final String[] SAMPLES = {"❤️", "☺️", "✈️", "🇩🇰", "👨‍👩‍👧‍👦", "👍🏽", "☕", "⭐"};

    public static void main(String[] args) throws Exception {
        Path repoRoot = Paths.get("").toAbsolutePath().normalize();
        Path outputDir = args.length > 0 ? Paths.get(args[0]) : repoRoot.resolve("output/emoji-diagnostics-export-local");
        Files.createDirectories(outputDir);

        Buffer buffer = buildDiagnosticsBuffer();

        ExportRequest.export(buffer).svg().options(o -> o.title("Emoji Diagnostics Local")).toFile(outputDir.resolve("emoji-diagnostics.svg"));
        ExportRequest.export(buffer).html().toFile(outputDir.resolve("emoji-diagnostics.html"));
        ExportRequest.export(buffer).text().toFile(outputDir.resolve("emoji-diagnostics.txt"));
        ExportRequest.export(buffer).text().options(o -> o.styles(true)).toFile(outputDir.resolve("emoji-diagnostics.ansi"));

        System.out.println("emoji diagnostics local exports written to " + outputDir);
    }

    private static Buffer buildDiagnosticsBuffer() {
        Buffer buffer = Buffer.empty(new Rect(0, 0, TERM_WIDTH, TERM_HEIGHT));
        fill(buffer, SAMPLE_BG, 0, 0, buffer.width(), buffer.height());
        write(buffer, 2, 1, "Emoji diagnostics: glyph, width, occupancy, continuation", Style.EMPTY.fg(Color.CYAN).bold());
        write(buffer, 2, 2, "Continuation cells are shaded magenta and marked with ·", Style.EMPTY.fg(Color.GRAY));

        int y = 4;
        for (String sample : SAMPLES) {
            renderSampleRow(buffer, y, sample);
            y++;
        }
        return buffer;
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
}
