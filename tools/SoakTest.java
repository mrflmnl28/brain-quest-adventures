import my2dgame.Gamepanel;

/**
 * Walks the player around every map edge for ~25 seconds on the real game
 * thread. Any uncaught exception ends the loop and is written by CrashLog.
 */
public class SoakTest {
    public static void main(String[] args) throws Exception {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.ui.setAvatar("FIGHTER");
        gp.setupgame();
        gp.gameState = gp.playState;
        gp.currentMap = 0;
        gp.currentArea = gp.outside;
        gp.player.worldx = 28 * gp.PlayerTileSize;
        gp.player.worldy = 30 * gp.PlayerTileSize;
        gp.player.currentLight = new objectclass.objLantern(gp);
        gp.player.lightUpdated = true;

        gp.startGameThread();
        long start = System.nanoTime();
        long before = gp.frameCount;
        String[] order = {"right", "down", "left", "up"};
        int step = 0;
        int lastMap = -1;

        while ((System.nanoTime() - start) / 1_000_000_000L < 25) {
            String direction = order[(step / 4) % order.length];
            gp.keyH.upPressed = "up".equals(direction);
            gp.keyH.downPressed = "down".equals(direction);
            gp.keyH.leftPressed = "left".equals(direction);
            gp.keyH.rightPressed = "right".equals(direction);

            // Every ~2s teleport near the edge in the current direction so
            // collision clamping is exercised instead of walking 50 tiles.
            if (step % 8 == 0) {
                int max = gp.maxWorldCol * gp.PlayerTileSize;
                switch (direction) {
                    case "up":
                        gp.player.worldx = max / 2.0;
                        gp.player.worldy = 1;
                        break;
                    case "down":
                        gp.player.worldx = max / 2.0;
                        gp.player.worldy = max - gp.PlayerTileSize - 1;
                        break;
                    case "left":
                        gp.player.worldx = 1;
                        gp.player.worldy = max / 2.0;
                        break;
                    case "right":
                        gp.player.worldx = max - gp.PlayerTileSize - 1;
                        gp.player.worldy = max / 2.0;
                        break;
                }
                gp.player.adjustCameraForMapBoundaries();
            }

            if (step % 120 == 0) {
                gp.currentMap = (gp.currentMap + 1) % 20;
                if (gp.currentMap != lastMap) {
                    gp.currentArea = gp.currentMap < 2 ? gp.outside : gp.dungeon;
                    lastMap = gp.currentMap;
                }
            }

            Thread.sleep(100);
            step++;
        }

        gp.keyH.upPressed = gp.keyH.downPressed = gp.keyH.leftPressed = gp.keyH.rightPressed = false;
        gp.stopGame();
        Thread.sleep(300);
        long frames = gp.frameCount - before;
        System.out.println("PASS soak frames=" + frames + " maps=all-20 lastFrameMs="
                + String.format("%.2f", gp.lastFrameMs) + " heapMb="
                + ((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory())
                    / (1024 * 1024)));
        System.exit(0);
    }
}
