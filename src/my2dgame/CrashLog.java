package my2dgame;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Writes a crash report instead of dying silently.
 *
 * The Swing window only shows the last painted frame, so an exception on the
 * game thread used to look like a freeze. Every report contains the stack
 * trace plus a snapshot of map/position/game state so the exact situation can
 * be reproduced.
 */
public final class CrashLog {
    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private static volatile Gamepanel context;
    private static boolean installed;

    private CrashLog() {
    }

    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        Thread.setDefaultUncaughtExceptionHandler(
                (thread, error) -> report("Uncaught in thread " + thread.getName(), error));
    }

    public static void setContext(Gamepanel gp) {
        context = gp;
    }

    /** Writes logs/crash-*.log and logs/last-crash.log; never throws. */
    public static synchronized Path report(String source, Throwable error) {
        String when = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
        StringBuilder text = new StringBuilder(4096);
        text.append("Brain Quest Adventures crash report\n")
            .append("time   : ").append(when).append('\n')
            .append("source : ").append(source).append('\n')
            .append("java   : ").append(System.getProperty("java.version"))
            .append(" (").append(System.getProperty("java.vendor")).append(")\n")
            .append("os     : ").append(System.getProperty("os.name"))
            .append(' ').append(System.getProperty("os.version"))
            .append(" / ").append(System.getProperty("os.arch")).append('\n')
            .append("memory : used ").append(usedMb()).append(" MB of max ")
            .append(Runtime.getRuntime().maxMemory() / (1024L * 1024L)).append(" MB\n");

        Gamepanel gp = context;
        if (gp != null) {
            text.append("map    : ").append(safe(() -> gp.currentMap)).append('\n')
                .append("area   : ").append(safe(() -> gp.currentArea)).append('\n')
                .append("state  : ").append(safe(() -> gp.gameState)).append('\n')
                .append("player : x=").append(safe(() -> (int) gp.player.worldx))
                .append(" y=").append(safe(() -> (int) gp.player.worldy))
                .append(" tile=").append(safe(() -> gp.PlayerTileSize)).append('\n')
                .append("frames : ").append(safe(() -> gp.frameCount)).append('\n');
        }

        text.append("\n");
        StringWriter stack = new StringWriter();
        if (error != null) {
            error.printStackTrace(new PrintWriter(stack));
            text.append(stack);
        } else {
            text.append("(no throwable supplied)\n");
        }

        Path written = null;
        try {
            Path dir = Paths.get(System.getProperty("my2d.crash.dir", "logs"));
            Files.createDirectories(dir);
            written = dir.resolve("crash-" + LocalDateTime.now().format(STAMP) + ".log");
            byte[] bytes = text.toString().getBytes(StandardCharsets.UTF_8);
            Files.write(written, bytes);
            Files.write(dir.resolve("last-crash.log"), bytes);
        } catch (Throwable ignored) {
            // Logging must never replace the original failure.
        }

        System.err.println(text);
        if (written != null) {
            System.err.println("[CrashLog] report written to " + written.toAbsolutePath());
        }
        return written;
    }

    private static long usedMb() {
        Runtime runtime = Runtime.getRuntime();
        return (runtime.totalMemory() - runtime.freeMemory()) / (1024L * 1024L);
    }

    private interface Value {
        Object get();
    }

    private static String safe(Value value) {
        try {
            return String.valueOf(value.get());
        } catch (Throwable t) {
            return "?";
        }
    }
}
