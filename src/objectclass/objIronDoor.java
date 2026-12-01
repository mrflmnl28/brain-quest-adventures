//MODIFIED 5-12-2025(WARREN)
package objectclass;
import entity.Entity;
import my2dgame.Gamepanel;
public class objIronDoor extends Entity{
    Gamepanel gp;
    public static final String objName = "ironDoor";
    public objIronDoor(Gamepanel gp){
        super(gp);
        this.gp = gp;
        type = type_obstacle;
        name = objName;
        image = WorldPixelSprites.get("door_iron", gp.PlayerTileSize, gp.PlayerTileSize); 
        down1 = image;
        collision = true;
        
        solidArea.x = 0;
        solidArea.y = 16;
        solidArea.width = 48;
        solidArea.height = 38;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
    }
}