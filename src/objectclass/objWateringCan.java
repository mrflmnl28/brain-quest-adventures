package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

/**
 * Refillable watering can modeled on StardewValley.Tools.WateringCan
 * (REA ref: ev_9b461579... waterLeft, waterCanMax, OnUpgradeLevelChanged).
 */
public class objWateringCan extends Entity {
    public static final String objName = "Watering Can";

    public int waterCanMax = 40;
    public int waterLeft = 40;

    public objWateringCan(Gamepanel gp) {
        super(gp);
        type = type_wateringCan;
        toolTier = 0;
        name = objName;
        down1 = PixelArtIcons.get("watering_can", gp.PlayerTileSize);
        attackValue = 1;
        attackArea.width = 40;
        attackArea.height = 40;
        price = 30;
        updateDescription();
    }

    public void refill() {
        waterLeft = waterCanMax;
        updateDescription();
    }

    public void consumeWater(int amount) {
        waterLeft = Math.max(0, waterLeft - amount);
        updateDescription();
    }

    public void updateDescription() {
        description = "[" + name + "]\nWaters tilled farm soil.\nWater: " + waterLeft + " / " + waterCanMax;
    }
}
