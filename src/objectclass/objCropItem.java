package objectclass;

import entity.Entity;
import farming.CropDefinition;
import java.awt.Color;
import my2dgame.Gamepanel;

/**
 * Data-driven harvested crop item for the 9 expanded seasonal crops
 * (Kale, Strawberry, Cauliflower, Hot Pepper, Sunburst Corn, Starfruit,
 * Cranberry, Pumpkin, Sweet Gem Berry) with Normal/Silver/Gold quality support.
 */
public class objCropItem extends Entity {
    public objCropItem(Gamepanel gp, CropDefinition def, int qualityTier) {
        super(gp);
        this.quality = Math.max(0, Math.min(2, qualityTier));
        this.type = type_consumable;
        this.cropId = def.id;
        this.name = def.harvestItemName + qualitySuffixFor(this.quality);
        this.price = def.baseSellPrice;
        this.value = Math.max(2, Math.min(8, def.baseSellPrice / 45 + 1));
        this.staminaRestore = Math.max(25, Math.min(110, 22 + def.baseSellPrice / 6 + this.quality * 10));
        this.stackable = true;
        this.down1 = PixelArtIcons.get(def.iconKey, gp.PlayerTileSize);
        this.description = "[" + this.name + "]\nSeasonal " + def.seasonsLabel() + " harvest.\n"
                + "Sells for " + sellPrice() + "g. +" + staminaRestore + " EN.";
    }

    public static objCropItem forName(Gamepanel gp, String rawName) {
        if (rawName == null) return null;
        int q = 0;
        String base = rawName;
        if (rawName.endsWith(" [Gold]")) {
            q = 2;
            base = rawName.substring(0, rawName.length() - " [Gold]".length());
        } else if (rawName.endsWith(" [Silver]")) {
            q = 1;
            base = rawName.substring(0, rawName.length() - " [Silver]".length());
        }
        // Baseline 3 crops stay on their dedicated legacy classes
        if (objSunturnip.objName.equals(base) || objDewberry.objName.equals(base) || objGoldenMelon.objName.equals(base)) {
            return null;
        }
        CropDefinition def = CropDefinition.byHarvestItemName(base);
        if (def == null) return null;
        return new objCropItem(gp, def, q);
    }

    @Override
    public boolean use(Entity entity) {
        if ("sweet_gem_berry".equals(cropId)) {
            gp.ui.addMessage("Sweet Gem Berry is prized for shipping or Seed Makers, not eating!", new Color(255, 198, 226));
            return false;
        }
        entity.life = Math.min(entity.maxLife, entity.life + value);
        gp.player.restoreStamina(staminaRestore);
        gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
        gp.ui.addMessage("Ate " + name + " (+" + value + " HP, +" + staminaRestore + " EN)", new Color(165, 250, 155));
        return true;
    }
}
