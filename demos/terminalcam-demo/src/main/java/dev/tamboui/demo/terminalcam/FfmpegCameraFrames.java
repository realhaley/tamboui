package dev.tamboui.demo.terminalcam;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicReference;

import javax.imageio.ImageIO;

import dev.tamboui.image.ImageData;

final class FfmpegCameraFrames implements AutoCloseable {

    private final AtomicReference<ImageData> latestFrame;
    private final AtomicReference<String> status;
    private final Process process;
    private final Thread readerThread;
    private volatile boolean closed;

    private FfmpegCameraFrames(AtomicReference<ImageData> latestFrame, AtomicReference<String> status,
            Process process, Thread readerThread) {
        this.latestFrame = latestFrame;
        this.status = status;
        this.process = process;
        this.readerThread = readerThread;
    }

    static FfmpegCameraFrames start(int deviceIndex) throws IOException {
        AtomicReference<ImageData> latestFrame = new AtomicReference<ImageData>(SyntheticCameraFrames.create(160, 96, 0));
        AtomicReference<String> status = new AtomicReference<String>("Starting ffmpeg camera capture");

        ProcessBuilder builder = new ProcessBuilder(
            "ffmpeg",
            "-loglevel", "error",
            "-f", "avfoundation",
            "-framerate", "6",
            "-video_size", "320x240",
            "-i", deviceIndex + ":none",
            "-vf", "fps=4,scale=160:96:force_original_aspect_ratio=decrease,pad=160:96:(ow-iw)/2:(oh-ih)/2:black",
            "-f", "image2pipe",
            "-vcodec", "png",
            "-"
        );
        Process process = builder.start();

        Thread reader = new Thread(() -> readFrames(process.getInputStream(), latestFrame, status),
            "terminalcam-ffmpeg-reader");
        reader.setDaemon(true);
        reader.start();

        Thread stderrReader = new Thread(() -> readErrors(process.getErrorStream(), status),
            "terminalcam-ffmpeg-stderr");
        stderrReader.setDaemon(true);
        stderrReader.start();

        return new FfmpegCameraFrames(latestFrame, status, process, reader);
    }

    ImageData latestFrame() {
        return latestFrame.get();
    }

    String status() {
        return status.get();
    }

    private static void readFrames(InputStream input, AtomicReference<ImageData> latestFrame, AtomicReference<String> status) {
        try {
            while (true) {
                byte[] png = readNextPng(input);
                if (png == null) {
                    status.set("Camera stream ended");
                    return;
                }
                java.awt.image.BufferedImage frame = ImageIO.read(new ByteArrayInputStream(png));
                if (frame != null) {
                    latestFrame.set(ImageData.fromBufferedImage(frame));
                    status.set("Live camera feed active");
                }
            }
        } catch (Exception e) {
            status.set("Camera read failed: " + e.getMessage());
        }
    }

    private static void readErrors(InputStream input, AtomicReference<String> status) {
        try {
            byte[] bytes = input.readAllBytes();
            if (bytes.length > 0) {
                String text = new String(bytes).trim();
                if (!text.isEmpty()) {
                    status.set(text.replace('\n', ' '));
                }
            }
        } catch (IOException ignored) {
            // ignore
        }
    }

    private static byte[] readNextPng(InputStream input) throws IOException {
        byte[] signature = new byte[] { (byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a };
        byte[] buffer = new byte[8192];
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        int matched = 0;
        while (true) {
            int b = input.read();
            if (b == -1) {
                return null;
            }
            if ((byte) b == signature[matched]) {
                out.write(b);
                matched++;
                if (matched == signature.length) {
                    break;
                }
            } else {
                out.reset();
                matched = 0;
                if ((byte) b == signature[0]) {
                    out.write(b);
                    matched = 1;
                }
            }
        }

        while (true) {
            int length = readInt(input, out);
            byte[] type = readBytes(input, 4, out);
            readBytes(input, length, out);
            readBytes(input, 4, out);
            String chunkType = new String(type, java.nio.charset.StandardCharsets.US_ASCII);
            if ("IEND".equals(chunkType)) {
                return out.toByteArray();
            }
            if (length > buffer.length) {
                buffer = new byte[length];
            }
        }
    }

    private static int readInt(InputStream input, java.io.ByteArrayOutputStream out) throws IOException {
        byte[] bytes = readBytes(input, 4, out);
        return ((bytes[0] & 0xff) << 24)
            | ((bytes[1] & 0xff) << 16)
            | ((bytes[2] & 0xff) << 8)
            | (bytes[3] & 0xff);
    }

    private static byte[] readBytes(InputStream input, int length, java.io.ByteArrayOutputStream out) throws IOException {
        byte[] bytes = input.readNBytes(length);
        if (bytes.length != length) {
            throw new IOException("Unexpected end of stream");
        }
        out.write(bytes);
        return bytes;
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        process.destroyForcibly();
        readerThread.interrupt();
    }
}
