package objectclass;

import entity.Entity;
import java.awt.Color;
import my2dgame.Gamepanel;

public class objGoldenMelon extends Entity {
    public static final String objName = "Golden Melon";

    public objGoldenMelon(Gamepanel gp) {
        this(gp, 0);
    }

    public objGoldenMelon(Gamepanel gp, int qualityTier) {
        super(gp);
        type = type_consumable;
        quality = Math.max(0, Math.min(2, qualityTier));
        name = objName + qualitySuffixFor(quality);
        value = 5 + quality * 2;
        staminaRestore = (int) Math.round(65 * qualityMultiplier());
        price = 220;
        stackable = true;
        down1 = PixelArtIcons.get("golden_melon", gp.PlayerTileSize);
        description = "[" + name + "]\nPrized sweet island melon.\nRestores +" + value + " HP & +" + staminaRestore
                + " EN. Sells for " + sellPrice() + "g.";
    }

    @Override
    public boolean use(Entity entity) {
        entity.life = Math.min(entity.maxLife, entity.life + value);
        gp.player.restoreStamina(staminaRestore);
        gp.ui.addMessage("Ate " + name + " (+" + value + " HP, +" + staminaRestore + " EN)", new Color(255, 214, 92));
        return true;
    }
}
