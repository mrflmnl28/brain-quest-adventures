package objectclass;

import entity.Entity;
import java.awt.Color;
import my2dgame.Gamepanel;

public class objForestMushroom extends Entity {
    public static final String objName = "Forest Mushroom";

    public objForestMushroom(Gamepanel gp) {
        super(gp);
        type = type_consumable;
        name = objName;
        value = 3;
        staminaRestore = 35;
        price = 30;
        stackable = true;
        down1 = PixelArtIcons.get("mushroom", gp.PlayerTileSize);
        description = "[" + name + "]\nHearty wild mushroom.\nRestores +" + value + " HP & +" + staminaRestore + " Stamina.";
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
