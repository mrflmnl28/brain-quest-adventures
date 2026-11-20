package objectclass;

import entity.Entity;
import java.awt.Color;
import my2dgame.Gamepanel;

public class objCoinBronze extends Entity {
    Gamepanel gp;
    public static final String objName = "Bronze Coin";

    public objCoinBronze(Gamepanel gp) {
        this(gp, 1);
    }

    public objCoinBronze(Gamepanel gp, int value) {
        super(gp);
        this.gp = gp;
        
        type = type_consumable;
        name = objName;
        this.value = value;
        stackable = true;
        down1 = setup("objects/coin_bronze", gp.PlayerTileSize, gp.PlayerTileSize);
        description = "[" + name + "]\nA bronze coin worth " + value + ".";
    }

    @Override
    public boolean use(Entity entity) {
        gp.playSE(13);
        gp.ui.addMessage("Coin +" + value, Color.WHITE);
        gp.player.coin += value;
        return true;
    }
}