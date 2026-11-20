import my2dgame.Gamepanel;

/**
 * Regression test for the walking freeze: the collision code used to index
 * tile arrays with -1 / 50 when an entity touched a map edge.
 */
public class EdgeCollisionTest {
    public static void main(String[] args) {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.setupgame();
        gp.gameState = gp.playState;
        gp.currentMap = 0;

        int tile = gp.PlayerTileSize;
        int max = gp.maxWorldCol * tile;
        String[] directions = {"up", "down", "left", "right"};
        double[][] spots = {
                {-500, -500}, {max + 500, -500}, {-500, max + 500}, {max + 500, max + 500},
                {-1, max / 2.0}, {max + 1, max / 2.0}, {max / 2.0, -1}, {max / 2.0, max + 1},
                {-tile, 0}, {max, max}, {0, 0}, {max - tile, max - tile}
        };

        int checks = 0;
        for (double[] spot : spots) {
            for (String direction : directions) {
                gp.player.worldx = spot[0];
                gp.player.worldy = spot[1];
                gp.player.direction = direction;
                gp.player.collision = false;
                gp.checker.checkTile(gp.player);
                checks++;
            }
        }

        // Simulate walking straight through every map edge for many frames.
        for (String direction : directions) {
            gp.player.worldx = max / 2.0;
            gp.player.worldy = max / 2.0;
            gp.player.direction = direction;
            for (int frame = 0; frame < 4000; frame++) {
                switch (direction) {
                    case "up": gp.player.worldy -= gp.player.speed; break;
                    case "down": gp.player.worldy += gp.player.speed; break;
                    case "left": gp.player.worldx -= gp.player.speed; break;
                    case "right": gp.player.worldx += gp.player.speed; break;
                }
                gp.player.collision = false;
                gp.checker.checkTile(gp.player);
                checks++;
            }
        }

        // The broken tree quadrant in way.txt (map 2, row 10, column 37)
        // must stay fixed.
        gp.currentMap = 2;
        int wayTile = gp.tileM.mapTileNum[2][37][10];
        if (wayTile != 3083) {
            System.err.println("FAIL: way.txt tile [37][10] = " + wayTile + ", expected 3083");
            System.exit(1);
        }

        // Lighting cache: repeated updates with a light equipped must be stable.
        gp.currentMap = 0;
        gp.currentArea = gp.dungeon;
        gp.player.currentLight = new objectclass.objLantern(gp);
        gp.player.lightUpdated = true;
        gp.update();
        long start = System.nanoTime();
        for (int i = 0; i < 1200; i++) {
            gp.update();
        }
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        System.out.println("PASS edge-collision checks=" + checks
                + " wayTile=3083 lighting_1200_updates=" + elapsedMs + "ms");
        System.exit(0);
    }
}
