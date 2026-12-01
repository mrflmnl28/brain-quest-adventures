package objectclass;

import entity.Entity;
import java.awt.Color;
import my2dgame.Gamepanel;

public class objFieldSnack extends Entity {
    public static final String objName = "Field Snack";

    public objFieldSnack(Gamepanel gp) {
        super(gp);
        type = type_consumable;
        name = objName;
        value = 3;
        staminaRestore = 45;
        price = 25;
        stackable = true;
        down1 = PixelArtIcons.get("field_snack", gp.PlayerTileSize);
        description = "[" + name + "]\nTrail ration (Seed+Sap+Timber).\nRestores +" + value + " HP & +" + staminaRestore + " Stamina.";
    }

    @Override
    public boolean use(Entity entity) {
        entity.life = Math.min(entity.maxLife, entity.life + value);
        gp.player.restoreStamina(staminaRestore);
        gp.player.fieldJournal.recordSnackCraftedOrEaten();
        gp.ui.addMessage("Ate " + name + " (+" + value + " HP, +" + staminaRestore + " Energy)", new Color(255, 224, 110));
        return true;
    }
}
