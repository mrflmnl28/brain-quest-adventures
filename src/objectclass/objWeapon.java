
package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objWeapon extends Entity{
    public static final String objName =  "sword";
    public objWeapon(Gamepanel gp) {
        super(gp);
        type = type_sword;
        name = objName;
        down1 = setup("objects/sword_normal", gp.PlayerTileSize, gp.PlayerTileSize);
        attackValue = 10;
        attackArea.width = 36;
        attackArea.height = 36;
        price = 10;
        description = "{" + name + "}\n An old Sword";
    }
}
