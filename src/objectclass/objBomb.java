package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

/**
 * Stackable Mining & Demolition Bombs (Cherry Bomb, Bomb, Mega Bomb)
 * modeled on Stardew Valley's mine explosives.
 * Place directly from the Quick Hotbar ([Space/J]) in Mines or Overworld.
 */
public class objBomb extends Entity {
    public static final String CHERRY_BOMB = "Cherry Bomb";
    public static final String BOMB = "Bomb";
    public static final String MEGA_BOMB = "Mega Bomb";

    public final int bombTier;          // 0 = Cherry, 1 = Bomb, 2 = Mega
    public final double blastRadiusTiles;
    public final int fuseTicks;
    public final int enemyDamage;
    public final int selfBaseDamage;
    public final String iconKey;
    public final String spritePrefix;   // cherry, black, mega

    public objBomb(Gamepanel gp, int tier) {
        super(gp);
        this.bombTier = Math.max(0, Math.min(2, tier));
        this.type = type_bomb;
        this.stackable = true;

        if (bombTier == 0) {
            this.name = CHERRY_BOMB;
            this.iconKey = "bomb_cherry";
            this.spritePrefix = "cherry";
            this.blastRadiusTiles = 2.2;
            this.fuseTicks = 90;
            this.enemyDamage = 12;
            this.selfBaseDamage = 2;
            this.price = 150;
            this.description = "[" + CHERRY_BOMB + "]\nSmall demolition blast (2.2-tile radius).\nShatters rocks, veins & crates.\nPlace with [Space/J] and step clear!";
        } else if (bombTier == 1) {
            this.name = BOMB;
            this.iconKey = "bomb_black";
            this.spritePrefix = "black";
            this.blastRadiusTiles = 3.5;
            this.fuseTicks = 105;
            this.enemyDamage = 22;
            this.selfBaseDamage = 3;
            this.price = 350;
            this.description = "[" + BOMB + "]\nHeavy mine explosive (3.5-tile radius).\nShatters ALL rocks & volcanic boulders.\nChains with nearby lit bombs!";
        } else {
            this.name = MEGA_BOMB;
            this.iconKey = "bomb_mega";
            this.spritePrefix = "mega";
            this.blastRadiusTiles = 5.2;
            this.fuseTicks = 120;
            this.enemyDamage = 36;
            this.selfBaseDamage = 4;
            this.price = 750;
            this.description = "[" + MEGA_BOMB + "]\nCavern-clearing blast (5.2-tile radius).\nObliterates boulders, veins & foes.\nStep well clear before detonation!";
        }
        this.down1 = PixelArtIcons.get(iconKey, gp.PlayerTileSize);
    }

    public static objBomb forName(Gamepanel gp, String name) {
        if (name == null) return null;
        if (CHERRY_BOMB.equals(name)) return new objBomb(gp, 0);
        if (BOMB.equals(name)) return new objBomb(gp, 1);
        if (MEGA_BOMB.equals(name)) return new objBomb(gp, 2);
        return null;
    }
}
