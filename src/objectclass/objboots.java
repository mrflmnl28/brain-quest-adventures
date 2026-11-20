
package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objboots extends Entity{
    public static final String objName = "boots";
    public objboots(Gamepanel gp){
        super(gp);
        name = objName;
        down1 = setup("objects/boots" , gp.PlayerTileSize, gp.PlayerTileSize);
        
    }
}
