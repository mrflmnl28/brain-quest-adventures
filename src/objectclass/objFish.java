package objectclass;

import entity.Entity;
import fishing.FishDefinition;
import java.awt.Color;
import my2dgame.Gamepanel;

/**
 * Quality-tiered caught fish item (Normal 1.0x / Silver 1.25x / Gold 1.5x).
 */
public class objFish extends Entity {
    public final FishDefinition fishDef;

    public objFish(Gamepanel gp, FishDefinition def, int qualityTier) {
        super(gp);
        this.fishDef = def;
        type = type_consumable;
        quality = Math.max(0, Math.min(2, qualityTier));
        name = def.displayName + qualitySuffixFor(quality);
        value = def.hpRestore + quality;
        staminaRestore = (int) Math.round(def.staminaRestore * qualityMultiplier());
        price = def.basePrice;
        stackable = true;
        down1 = PixelArtIcons.get(def.iconKey, gp.PlayerTileSize);
        description = "[" + name + "]\nCaught in " + def.areas[0] + ".\nRestores +" + value + " HP & +"
                + staminaRestore + " EN. Sells for " + sellPrice() + "g.";
    }

    public static objFish forName(Gamepanel gp, String baseName, int qualityTier) {
        FishDefinition def = FishDefinition.byName(baseName);
        if (def == null) return null;
        return new objFish(gp, def, qualityTier);
    }

    @Override
    public boolean use(Entity entity) {
        entity.life = Math.min(entity.maxLife, entity.life + value);
        gp.player.restoreStamina(staminaRestore);
        gp.ui.addMessage("Ate " + name + " (+" + value + " HP, +" + staminaRestore + " EN)",
                new Color(142, 224, 255));
        return true;
    }
}
