
package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objAxe extends Entity {
    public static final String objName = "Woodcutter's Axe";
    public objAxe(Gamepanel gp){
        super(gp);
        
        type = type_axe;
        name = objName;
        down1 = setup("objects/axe", gp.PlayerTileSize, gp.PlayerTileSize);
        attackValue = 2;
        attackArea.width = 36;
        attackArea.height = 36;
        price = 10;
        description = "[" + name + "]\nA but rusty but still\ncan cut some trees.";
    }
}
