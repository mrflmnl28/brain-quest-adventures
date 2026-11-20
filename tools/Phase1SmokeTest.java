import my2dgame.Gamepanel;

import javax.imageio.ImageIO;
import java.io.File;

/**
 * Headless Phase-1 smoke benchmark.
 * Builds the game, loads all assets, renders the play state for N frames,
 * and prints startup/draw timings plus tile-atlas counters.
 */
public class Phase1SmokeTest {
    public static void main(String[] args) {
        long t0 = System.nanoTime();
        Gamepanel gp = new Gamepanel();
        long t1 = System.nanoTime();

        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.setupgame();
        long t2 = System.nanoTime();

        gp.gameState = gp.playState;
        gp.currentMap = 0;
        gp.player.worldx = 25 * gp.PlayerTileSize;
        gp.player.worldy = 25 * gp.PlayerTileSize;

        // Warm up JIT / image pipelines.
        for (int i = 0; i < 60; i++) {
            gp.drawToTempScreen();
        }

        int frames = 600;
        long s = System.nanoTime();
        for (int i = 0; i < frames; i++) {
            gp.player.worldx += 1;
            gp.drawToTempScreen();
        }
        long e = System.nanoTime();

        for (int i = 0; i < 60; i++) {
            gp.update();
            gp.drawToTempScreen();
        }
        long s2 = System.nanoTime();
        for (int i = 0; i < frames; i++) {
            gp.update();
            gp.drawToTempScreen();
        }
        long e2 = System.nanoTime();

        int loaded = 0;
        int withImage = 0;
        for (int i = 0; i < gp.tileM.tile.length; i++) {
            if (gp.tileM.tile[i] != null) {
                loaded++;
                if (gp.tileM.tile[i].image != null) {
                    withImage++;
                }
            }
        }

        Runtime rt = Runtime.getRuntime();
        System.gc();
        try {
            Thread.sleep(150);
        } catch (InterruptedException ignored) {
        }
        long used = rt.totalMemory() - rt.freeMemory();
        System.out.printf(
                "construct_ms=%.1f setup_ms=%.1f draw_avg_ms=%.2f draw_fps=%.1f full_avg_ms=%.2f full_fps=%.1f tiles=%d images=%d heap_mb=%.1f%n",
                (t1 - t0) / 1_000_000.0,
                (t2 - t1) / 1_000_000.0,
                (e - s) / 1_000_000.0 / frames,
                frames / ((e - s) / 1_000_000_000.0),
                (e2 - s2) / 1_000_000.0 / frames,
                frames / ((e2 - s2) / 1_000_000_000.0),
                loaded, withImage, used / (1024.0 * 1024.0));
        System.out.flush();

        // Fixed-timestep loop check: run the real game thread for 3 seconds.
        long framesBefore = gp.frameCount;
        long wallStart = System.nanoTime();
        gp.startGameThread();
        try {
            Thread.sleep(3000);
        } catch (InterruptedException ignored) {
        }
        gp.stopGame();
        try {
            Thread.sleep(150);
        } catch (InterruptedException ignored) {
        }
        long loopFrames = gp.frameCount - framesBefore;
        double wallSeconds = (System.nanoTime() - wallStart) / 1e9;
        System.out.printf(
                "loop frames=%d wall_fps=%.1f work_avg_ms=%.2f p99_ms=%.2f max_ms=%.2f%n",
                loopFrames, loopFrames / wallSeconds,
                gp.avgFrameMs, gp.p99FrameMs, gp.maxFrameMs);

        try {
            ImageIO.write(gp.captureFrame(), "png", new File("D:\\My2dGame\\tools\\frame.png"));
            System.out.println("frame saved: tools/frame.png");
        } catch (Exception ex) {
            System.out.println("frame save failed: " + ex);
        }
        System.exit(0);
    }
}
