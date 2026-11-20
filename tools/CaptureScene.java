import my2dgame.Gamepanel;

import javax.imageio.ImageIO;
import java.io.File;

/** Renders one play-state frame at a map/tile position for visual checks. */
public class CaptureScene {
    public static void main(String[] args) throws Exception {
        int map = args.length > 0 ? Integer.parseInt(args[0]) : 0;
        int col = args.length > 1 ? Integer.parseInt(args[1]) : 20;
        int row = args.length > 2 ? Integer.parseInt(args[2]) : 34;
        String output = args.length > 3 ? args[3] : "tools/scene.png";
        String area = args.length > 4 ? args[4] : "outside";

        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.ui.setAvatar("FIGHTER");
        gp.setupgame();
        gp.gameState = gp.playState;
        gp.currentMap = map;
        if ("dungeon".equals(area)) {
            gp.currentArea = gp.dungeon;
            gp.player.currentLight = new objectclass.objLantern(gp);
        } else if ("lobby".equals(area)) {
            gp.currentArea = gp.lobby;
        } else {
            gp.currentArea = gp.outside;
        }
        gp.player.worldx = col * gp.PlayerTileSize;
        gp.player.worldy = row * gp.PlayerTileSize;
        gp.player.adjustCameraForMapBoundaries();
        gp.update();

        for (int i = 0; i < 3; i++) {
            gp.drawToTempScreen();
        }
        ImageIO.write(gp.captureFrame(), "png", new File(output));
        System.out.println("saved " + output + " map=" + map + " tile=" + col + "," + row);
        System.exit(0);
    }
}
