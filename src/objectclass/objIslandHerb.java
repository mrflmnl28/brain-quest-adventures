package objectclass;

import entity.Entity;
import java.awt.Color;
import my2dgame.Gamepanel;

public class objIslandHerb extends Entity {
    public static final String objName = "Island Herb";

    public objIslandHerb(Gamepanel gp) {
        super(gp);
        type = type_consumable;
        name = objName;
        value = 1;
        staminaRestore = 20;
        price = 20;
        stackable = true;
        down1 = PixelArtIcons.get("herb", gp.PlayerTileSize);
        description = "[" + name + "]\nFragrant wild herb.\nRestores +" + value + " HP & +" + staminaRestore + " Stamina.";
    }

    @Override
    public boolean use(Entity entity) {
        entity.life = Math.min(entity.maxLife, entity.life + value);
        gp.player.restoreStamina(staminaRestore);
        gp.player.fieldJournal.recordSnackCraftedOrEaten();
        gp.ui.addMessage("Ate " + name + " (+" + value + " HP, +" + staminaRestore + " Energy)", new Color(150, 255, 160));
        return true;
    }
}
