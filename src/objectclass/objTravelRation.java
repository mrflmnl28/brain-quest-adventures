package objectclass;

import entity.Entity;
import java.awt.Color;
import my2dgame.Gamepanel;

public class objTravelRation extends Entity {
    public static final String objName = "Travel Ration";

    public objTravelRation(Gamepanel gp) {
        super(gp);
        type = type_consumable;
        name = objName;
        value = 6;
        staminaRestore = 75;
        price = 75;
        stackable = true;
        down1 = PixelArtIcons.get("travel_ration", gp.PlayerTileSize);
        description = "[" + name + "]\nPacked farm meal for cave runs.\nRestores +" + value + " HP & +" + staminaRestore + " EN.";
    }

    @Override
    public boolean use(Entity entity) {
        entity.life = Math.min(entity.maxLife, entity.life + value);
        gp.player.restoreStamina(staminaRestore);
        gp.player.fieldJournal.recordSnackCraftedOrEaten();
        gp.ui.addMessage("Ate " + name + " (+" + value + " HP, +" + staminaRestore + " EN)", new Color(165, 250, 165));
        return true;
    }
}
