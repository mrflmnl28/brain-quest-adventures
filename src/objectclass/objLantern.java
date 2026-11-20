
package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;


public class objLantern extends Entity {
    public static final String objName = "Lantern";
    public objLantern(Gamepanel gp){
        super(gp);
        
        type = type_light;
        name = objName;
        down1 = setup("objects/lantern", gp.PlayerTileSize, gp.PlayerTileSize);
        description = "{Lantern}\nIlluminates your \nsorroundings.";
        price = 200;
        lightRadius = 250;
    }
}
