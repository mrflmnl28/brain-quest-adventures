package world;

import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import my2dgame.Gamepanel;
import objectclass.WorldPixelSprites;
import ranch.PetCompanion;

/**
 * Interactive Pet Water Bowl at Map 0 (23, 22):
 * - Press [Enter] before adopting to adopt a loyal Dog (or open Ranch & Pet tab to choose Dog/Cat).
 * - Water daily with your Watering Can to boost pet friendship (+25 pts/day)!
 */
public class PetBowlNode extends WorldNode {
    public PetBowlNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.name = "Pet Water Bowl";
        this.collision = true;
        int tile = gp.PlayerTileSize;
        this.solidArea = new Rectangle(8, 18, tile - 16, tile - 20);
        this.solidAreaDefaultX = solidArea.x;
        this.solidAreaDefaultY = solidArea.y;
        this.solidAreax = solidArea.x;
        this.solidAreay = solidArea.y;
    }

    @Override
    public boolean onInteract(Player player) {
        if (!alive || gp.ranch == null) return false;
        shakeTimer = 6;
        if (!gp.ranch.pet.adopted) {
            gp.ui.openRanchShop(1); // Open straight to Ranch & Pet tab so player can pick Dog or Cat free!
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
            gp.ui.addMessage("Choose a free Golden Dog or Orange Tabby Cat on the Ranch & Pet tab!",
                    new Color(255, 214, 152));
            return true;
        }
        String speciesLbl = PetCompanion.CAT.equals(gp.ranch.pet.species) ? "Cat" : "Dog";
        String status = gp.ranch.petBowlFilled ? "Full of fresh water!" : "Dry — pour Watering Can to fill (+25 friendship)!";
        gp.ui.addMessage(gp.ranch.pet.name + " (" + speciesLbl + ", " + gp.ranch.pet.getHearts() + "/5 Hearts) — Bowl: " + status,
                new Color(148, 222, 255));
        gp.playSE(Sounclass.Sounds.SFX_SELECT);
        return true;
    }

    @Override
    public String serializeState() {
        return "1";
    }

    @Override
    public void applySerializedState(String state) {
        // State stored in RanchManager
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!alive) return;
        double sx = computeScreenX();
        double sy = computeScreenY();
        int tile = gp.PlayerTileSize;
        if (!isOnScreen(sx, sy, tile * 2)) return;
        boolean wet = gp.ranch != null && gp.ranch.petBowlFilled;
        String key = wet ? "pet_bowl_wet" : "pet_bowl_dry";
        g2.drawImage(WorldPixelSprites.get(key, tile, tile), (int) Math.round(sx) + shakeDx(), (int) Math.round(sy), tile, tile, null);
    }
}
