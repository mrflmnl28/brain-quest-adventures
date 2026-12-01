import my2dgame.Gamepanel;
import my2dgame.PlayerLocation;

import javax.imageio.ImageIO;
import java.io.File;

/** Loads the cheat account through the same SaveLoad path the login screen uses. */
public class CheatLoginTest {
    public static void main(String[] args) throws Exception {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.setupgame();

        String character = gp.ui.getUserCharacter("CHEAT", "cheat");
        if (character == null) {
            throw new IllegalStateException("login rejected CHEAT/cheat");
        }
        System.out.println("login ok: character=" + character + " userid=" + gp.player.userid);

        gp.saveLoad.loadFromDatabase(gp.player.userid);
        PlayerLocation loc = gp.ui.loadPlayerLocation(gp.player.userid);
        if (loc == null) {
            throw new IllegalStateException("no PLAYER_SAVE row for CHEAT1");
        }
        gp.player.worldx = loc.posX * gp.PlayerTileSize;
        gp.player.worldy = loc.posY * gp.PlayerTileSize;
        gp.player.direction = loc.direction;
        gp.currentMap = loc.mapId;
        gp.gameState = gp.playState;

        System.out.printf("level=%d life=%d/%d str=%d dex=%d coin=%d map=%d at %d,%d%n",
                gp.player.level, gp.player.life, gp.player.maxLife,
                gp.player.strength, gp.player.dexterity, gp.player.coin,
                gp.currentMap, loc.posX, loc.posY);
        System.out.println("inventory slots=" + gp.player.inventory.size());
        for (String ticket : new String[]{
                "Winter Ticket", "Forest Ticket", "Cave Ticket", "Cliff Ticket", "Desert Ticket"}) {
            int idx = gp.player.searchItemInInventory(ticket);
            System.out.printf("  %-14s %s%n", ticket, idx == 999 ? "MISSING" : "ok");
            if (idx == 999) {
                throw new IllegalStateException("missing " + ticket);
            }
        }

        gp.drawToTempScreen();
        File outFile = new File("tools", "cheat-login.png");
        ImageIO.write(gp.captureFrame(), "png", outFile);
        System.out.println("frame saved: " + outFile.getPath());
        System.exit(0);
    }
}
