package objectclass;
import entity.Entity;
import my2dgame.Gamepanel;

public class objdoor extends Entity{
    Gamepanel gp;
    public static final String objName = "door";
    public objdoor(Gamepanel gp){
        super(gp);
        this.gp = gp;
        type = type_obstacle;
        name = objName;
        down1 = WorldPixelSprites.get("door_wood", gp.PlayerTileSize, gp.PlayerTileSize);
        collision = true;
        
        solidArea.x = 0;
        solidArea.y = 8;
        solidArea.width = 48;
        solidArea.height = 38;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
    }
    
    public void interact(){
        gp.gameState = gp.dialoguestate;
        gp.ui.currentdialogue = "You need key to open this!";
    }
}
