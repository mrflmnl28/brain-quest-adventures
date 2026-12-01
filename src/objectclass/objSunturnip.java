package objectclass;

import entity.Entity;
import java.awt.Color;
import my2dgame.Gamepanel;

public class objSunturnip extends Entity {
    public static final String objName = "Sunturnip";

    public objSunturnip(Gamepanel gp) {
        this(gp, 0);
    }

    public objSunturnip(Gamepanel gp, int qualityTier) {
        super(gp);
        type = type_consumable;
        quality = Math.max(0, Math.min(2, qualityTier));
        name = objName + qualitySuffixFor(quality);
        value = 2 + quality;
        staminaRestore = (int) Math.round(30 * qualityMultiplier());
        price = 45;
        stackable = true;
        down1 = PixelArtIcons.get("sunturnip", gp.PlayerTileSize);
        description = "[" + name + "]\nCrisp golden root crop.\nRestores +" + value + " HP & +" + staminaRestore
                + " EN. Sells for " + sellPrice() + "g.";
    }

    @Override
    public boolean use(Entity entity) {
        entity.life = Math.min(entity.maxLife, entity.life + value);
        gp.player.restoreStamina(staminaRestore);
        gp.ui.addMessage("Ate " + name + " (+" + value + " HP, +" + staminaRestore + " EN)", new Color(255, 224, 112));
        return true;
    }
}
