import my2dgame.Gamepanel;

public class LoopTest {
    public static void main(String[] args) throws Exception {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.setupgame();
        gp.gameState = gp.playState;
        gp.currentMap = 0;
        gp.player.worldx = 25 * gp.PlayerTileSize;
        gp.player.worldy = 25 * gp.PlayerTileSize;

        // Keep the pacing test free of gameplay state changes (QnA, events).
        java.util.Arrays.fill(gp.monster[0], null);
        java.util.Arrays.fill(gp.npc[0], null);

        gp.startGameThread();
        Thread.sleep(4000);
        gp.resetStats();

        long prev = gp.frameCount;
        long prevTime = System.nanoTime();
        long totalFrames = 0;
        long totalStart = prevTime;
        for (int sec = 0; sec < 6; sec++) {
            Thread.sleep(1000);
            long now = System.nanoTime();
            long frames = gp.frameCount - prev;
            double elapsed = (now - prevTime) / 1e9;
            totalFrames += frames;
            System.out.printf(
                    "sec %d: %d frames (%.1f fps) last=%.2f avg=%.2f p99=%.2f max=%.2f%n",
                    sec + 1, frames, frames / elapsed,
                    gp.lastFrameMs, gp.avgFrameMs, gp.p99FrameMs, gp.maxFrameMs);
            prev = gp.frameCount;
            prevTime = now;
        }
        double wall = (System.nanoTime() - totalStart) / 1e9;
        System.out.printf("steady wall_fps=%.1f%n", totalFrames / wall);
        gp.stopGame();
        System.exit(0);
    }
}
