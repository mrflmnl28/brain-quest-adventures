
package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objShield extends Entity{
    public static final String objName = "shield";
    public objShield(Gamepanel gp) {
        super(gp);
         type = type_shield;
        name = objName;
        down1 = setup("objects/shield_wood", gp.PlayerTileSize, gp.PlayerTileSize);
        defenseValue = 1;
        price = 10;
        description = "{" + name + "}\n An old Shield";
    }
}
