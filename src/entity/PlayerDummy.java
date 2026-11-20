//MODIFIED 5-12-2025(WARREN)
package entity;

import my2dgame.Gamepanel;

public class PlayerDummy extends Entity {
    public static final String npcName = "Dummy";
    public PlayerDummy(Gamepanel gp){
        super(gp);
        name = npcName;
        getPlayerImage(gp.ui.pendingUserCharacter);
    }
    
    public void getPlayerImage(String names){
        up1 = setup("playerpic/BACK/" + names + " BACK1", gp.PlayerTileSize, gp.PlayerTileSize);
        up2 = setup("playerpic/BACK/" + names + " BACK2", gp.PlayerTileSize, gp.PlayerTileSize);
        up3 = setup("playerpic/BACK/" + names + " BACK3", gp.PlayerTileSize, gp.PlayerTileSize);
        up4 = setup("playerpic/BACK/" + names + " BACK4", gp.PlayerTileSize, gp.PlayerTileSize);
        down1 = setup("playerpic/FRONT/" + names + " FRONT1", gp.PlayerTileSize, gp.PlayerTileSize);
        down2 = setup("playerpic/FRONT/" + names + " FRONT2", gp.PlayerTileSize, gp.PlayerTileSize);
        down3 = setup("playerpic/FRONT/" + names + " FRONT3", gp.PlayerTileSize, gp.PlayerTileSize);
        down4 = setup("playerpic/FRONT/" + names + " FRONT4", gp.PlayerTileSize, gp.PlayerTileSize);
        left1 = setup("playerpic/LEFT/" + names + " LEFT1", gp.PlayerTileSize, gp.PlayerTileSize);
        left2 = setup("playerpic/LEFT/" + names + " LEFT2", gp.PlayerTileSize, gp.PlayerTileSize);
        left3 = setup("playerpic/LEFT/" + names + " LEFT3", gp.PlayerTileSize, gp.PlayerTileSize);
        left4 = setup("playerpic/LEFT/" + names + " LEFT4", gp.PlayerTileSize, gp.PlayerTileSize);
        right1 = setup("playerpic/RIGHT/" + names + " RIGHT1", gp.PlayerTileSize, gp.PlayerTileSize);
        right2 = setup("playerpic/RIGHT/" + names + " RIGHT2", gp.PlayerTileSize, gp.PlayerTileSize);
        right3 = setup("playerpic/RIGHT/" + names + " RIGHT3", gp.PlayerTileSize, gp.PlayerTileSize);
        right4 = setup("playerpic/RIGHT/" + names + " RIGHT4", gp.PlayerTileSize, gp.PlayerTileSize);
    }
}
