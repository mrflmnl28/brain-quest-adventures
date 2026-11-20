
package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objShieldBlue extends Entity{
    public static final String objName = "Blue Shield";
    public objShieldBlue(Gamepanel gp) {
        super(gp);
        type = type_shield;
        name = objName;
        down1 = setup("objects/shield_blue", gp.PlayerTileSize, gp.PlayerTileSize);
        defenseValue = 2;
        price = 10;
        description = "{" + name + "}\nA shiny blue shield.";
    }
}
