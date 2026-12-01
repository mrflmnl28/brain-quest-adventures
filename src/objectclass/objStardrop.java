package objectclass;

import Sounclass.Sounds;
import entity.Entity;
import java.awt.Color;
import my2dgame.Gamepanel;
import systems.ProfessionSystem;

/**
 * Cosmic Stardrop Fruit (Pillar 5):
 * Permanently raises Max Energy by +34 (5 total: 100 -> 270 EN) and fully restores Energy!
 */
public class objStardrop extends Entity {
    public static final String objName = "Stardrop";
    public static final int ENERGY_BONUS = 34;

    public objStardrop(Gamepanel gp) {
        super(gp);
        this.type = type_consumable;
        this.name = objName;
        this.stackable = true;
        this.price = 0; // Priceless milestone artifact (cannot be accidentally sold/shipped!)
        this.down1 = PixelArtIcons.get("stardrop", gp.PlayerTileSize);
        this.description = "[" + name + "]\nA mysterious cosmic fruit pulsing with starlight.\nEat to permanently increase Max Energy by +34!";
    }

    @Override
    public boolean use(Entity entity) {
        if (gp.professions != null && gp.professions.stardropsConsumed >= ProfessionSystem.MAX_STARDROPS) {
            gp.player.stamina = gp.player.maxStamina;
            gp.playSE(Sounds.SFX_STARDROP);
            gp.ui.addMessage("Cosmic starlight restores your Energy to full!", new Color(224, 156, 255));
            return true;
        }
        gp.player.maxStamina += ENERGY_BONUS;
        gp.player.stamina = gp.player.maxStamina;
        gp.player.exhausted = false;
        if (gp.professions != null) {
            gp.professions.recordStardropConsumed();
        }
        gp.playSE(Sounds.SFX_STARDROP);
        gp.ui.addMessage("STARDROP! Max Energy permanently increased by +" + ENERGY_BONUS
                + " (" + gp.player.maxStamina + " EN)!", new Color(228, 152, 255));
        return true;
    }
}
