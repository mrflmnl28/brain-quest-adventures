package objectclass;

import entity.Entity;
import java.awt.Color;
import my2dgame.Gamepanel;

public class objWildBerry extends Entity {
    public static final String objName = "Wild Berry";

    public objWildBerry(Gamepanel gp) {
        super(gp);
        type = type_consumable;
        name = objName;
        value = 2;
        staminaRestore = 25;
        price = 15;
        stackable = true;
        down1 = PixelArtIcons.get("wild_berry", gp.PlayerTileSize);
        description = "[" + name + "]\nForaged sweet berry.\nRestores +" + value + " HP & +" + staminaRestore + " Stamina.";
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
