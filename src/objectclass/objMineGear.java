package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

/**
 * Milestone Mine Chest gear rewards (Floors 10, 20, 30).
 */
public final class objMineGear {
    public static final String STEEL_CUTLASS = "Steel Cutlass";
    public static final String FROSTGUARD_SHIELD = "Frostguard Shield";
    public static final String EMBERBLADE = "Emberblade";

    private objMineGear() {}

    public static Entity forName(Gamepanel gp, String name) {
        if (name == null) return null;
        switch (name) {
            case STEEL_CUTLASS: {
                Entity e = new Entity(gp);
                e.type = e.type_sword;
                e.name = STEEL_CUTLASS;
                e.attackValue = 5;
                e.price = 300;
                e.attackArea.width = 44;
                e.attackArea.height = 44;
                e.down1 = PixelArtIcons.get("steel_cutlass", gp.PlayerTileSize);
                e.description = "[" + STEEL_CUTLASS + "]\nFloor 10 Mine Chest blade.\nAttack: 5. Crisp counter arc.";
                return e;
            }
            case FROSTGUARD_SHIELD: {
                Entity e = new Entity(gp);
                e.type = e.type_shield;
                e.name = FROSTGUARD_SHIELD;
                e.defenseValue = 4;
                e.price = 450;
                e.down1 = PixelArtIcons.get("frost_shield", gp.PlayerTileSize);
                e.description = "[" + FROSTGUARD_SHIELD + "]\nFloor 20 Mine Chest ward.\nDefense: 4.";
                return e;
            }
            case EMBERBLADE: {
                Entity e = new Entity(gp);
                e.type = e.type_sword;
                e.name = EMBERBLADE;
                e.attackValue = 9;
                e.price = 800;
                e.attackArea.width = 48;
                e.attackArea.height = 48;
                e.down1 = PixelArtIcons.get("emberblade", gp.PlayerTileSize);
                e.description = "[" + EMBERBLADE + "]\nFloor 30 Mine Chest relic.\nAttack: 9. Forged in Ember Depths.";
                return e;
            }
            default:
                return null;
        }
    }
}
