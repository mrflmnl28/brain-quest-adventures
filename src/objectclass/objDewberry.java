package objectclass;

import entity.Entity;
import java.awt.Color;
import my2dgame.Gamepanel;

public class objDewberry extends Entity {
    public static final String objName = "Dewberry";

    public objDewberry(Gamepanel gp) {
        this(gp, 0);
    }

    public objDewberry(Gamepanel gp, int qualityTier) {
        super(gp);
        type = type_consumable;
        quality = Math.max(0, Math.min(2, qualityTier));
        name = objName + qualitySuffixFor(quality);
        value = 3 + quality;
        staminaRestore = (int) Math.round(35 * qualityMultiplier());
        price = 40;
        stackable = true;
        down1 = PixelArtIcons.get("dewberry", gp.PlayerTileSize);
        description = "[" + name + "]\nJuicy multi-harvest berry.\nRestores +" + value + " HP & +" + staminaRestore
                + " EN. Sells for " + sellPrice() + "g.";
    }

    @Override
    public boolean use(Entity entity) {
        entity.life = Math.min(entity.maxLife, entity.life + value);
        gp.player.restoreStamina(staminaRestore);
        gp.ui.addMessage("Ate " + name + " (+" + value + " HP, +" + staminaRestore + " EN)", new Color(138, 212, 255));
        return true;
    }
}
