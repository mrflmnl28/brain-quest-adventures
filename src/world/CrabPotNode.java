package world;

import Sounclass.Sounds;
import entity.Entity;
import entity.Player;
import fishing.FishDefinition;
import java.awt.Color;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;
import objectclass.WorldPixelSprites;
import objectclass.objBaitTackle;
import objectclass.objPlaceableItem;
import objectclass.objShellfish;
import systems.SkillSystem;

/**
 * Water-tile placeable Crab Pot for Pillar 4:
 * - State machine: EMPTY -> BAITED -> READY (at dawn rollover)
 * - Ocean water catches Lobster, Crab, Shrimp, Oyster, Clam (+ rare Driftwood)
 * - Freshwater catches Crayfish, Snail, Periwinkle (+ rare Driftwood)
 */
public class CrabPotNode extends PlaceableNode {
    public enum State { EMPTY, BAITED, READY }

    private static final String[] OCEAN_LOOT = {
            objShellfish.LOBSTER, objShellfish.CRAB, objShellfish.SHRIMP,
            objShellfish.OYSTER, objShellfish.CLAM
    };
    private static final String[] FRESHWATER_LOOT = {
            objShellfish.CRAYFISH, objShellfish.SNAIL, objShellfish.PERIWINKLE
    };

    public State state = State.EMPTY;
    public boolean wildBaited = false;
    public String caughtItemName = "";
    private int animTick = 0;

    public CrabPotNode(Gamepanel gp, int mapId, int tileCol, int tileRow) {
        super(gp, objPlaceableItem.KIND_CRAB_POT, mapId, tileCol, tileRow);
        this.name = objPlaceableItem.CRAB_POT;
        this.collision = false; // Rests on water tile; never blocks walkable shore or pier!
    }

    public boolean isOceanWater() {
        return FishDefinition.AREA_OPEN_SEA.equals(FishDefinition.areaForCast(mapId, tileCol, tileRow));
    }

    @Override
    public boolean canPickUp() {
        return state == State.EMPTY;
    }

    @Override
    public void update() {
        super.update();
        animTick++;
    }

    @Override
    public boolean onInteract(Player player) {
        if (player == null) return false;
        if (state == State.READY && caughtItemName != null && !caughtItemName.isEmpty()) {
            Entity loot = gp.eGenerator.getObject(caughtItemName);
            if (loot == null) return false;
            if (!player.canObtainItem(loot)) {
                gp.ui.addMessage("Backpack full! Free a slot to empty Crab Pot.", new Color(255, 168, 96));
                return false;
            }
            caughtItemName = "";
            state = State.EMPTY;
            wildBaited = false;
            int xp = (gp.professions != null && gp.professions.has("trapper")) ? 10 : 5;
            player.gainSkillXp(SkillSystem.FISHING, xp);
            gp.playSE(Sounds.SFX_CRAB_POT);
            gp.ui.addMessage("Harvested " + loot.name + " from Crab Pot! (+" + xp + " Fishing XP)", new Color(146, 232, 255));
            return true;
        }
        if (state == State.BAITED) {
            gp.ui.addMessage("Crab Pot is baited and waiting for dawn!", new Color(156, 224, 255));
            shakeTimer = 5;
            return true;
        }
        // EMPTY: try baiting with held bait first, otherwise any bait in inventory
        Entity held = player.getActiveHotbarItem();
        String baitToUse = null;
        if (held != null && objBaitTackle.isBaitName(held.name)) {
            baitToUse = held.name;
        } else if (player.countItem(objBaitTackle.BAIT) > 0) {
            baitToUse = objBaitTackle.BAIT;
        } else if (player.countItem(objBaitTackle.WILD_BAIT) > 0) {
            baitToUse = objBaitTackle.WILD_BAIT;
        }
        if (baitToUse != null && player.consumeItem(baitToUse, 1)) {
            state = State.BAITED;
            wildBaited = objBaitTackle.WILD_BAIT.equals(baitToUse);
            shakeTimer = 6;
            gp.playSE(Sounds.SFX_CRAB_POT);
            gp.ui.addMessage("Baited Crab Pot with " + baitToUse + "! Check back tomorrow morning.",
                    new Color(148, 236, 255));
            return true;
        }
        gp.ui.addMessage("Crab Pot needs Bait! Buy Bait at the Harbor Tackle Stall or craft it [B].",
                new Color(255, 196, 118));
        return true;
    }

    @Override
    public void onNewDay() {
        boolean luremaster = gp.professions != null && gp.professions.has("luremaster");
        boolean mariner = gp.professions != null && gp.professions.has("mariner");
        if (state != State.BAITED && !luremaster) {
            return;
        }
        int hash = Math.abs(tileCol * 43 + tileRow * 29 + gp.dayNumber * 67 + mapId * 19);
        int trashChance = mariner ? 0 : (wildBaited ? 5 : 12);
        if ((hash % 100) < trashChance) {
            caughtItemName = objShellfish.DRIFTWOOD;
        } else {
            String[] pool = isOceanWater() ? OCEAN_LOOT : FRESHWATER_LOOT;
            caughtItemName = pool[(hash / 7) % pool.length];
        }
        state = State.READY;
    }

    @Override
    public String serializeState() {
        return state.name() + "," + (wildBaited ? 1 : 0) + ","
                + caughtItemName.replace(',', ' ').replace('|', ' ').replace(';', ' ');
    }

    @Override
    public void applySerializedState(String data) {
        if (data == null || data.isBlank()) return;
        String[] p = data.split(",", -1);
        try {
            if (p.length >= 1 && !p[0].isEmpty()) state = State.valueOf(p[0].trim());
            if (p.length >= 2) wildBaited = "1".equals(p[1].trim());
            if (p.length >= 3) caughtItemName = p[2].trim();
        } catch (Exception ignored) {
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        double sx = computeScreenX();
        double sy = computeScreenY();
        int tile = gp.PlayerTileSize;
        if (!isOnScreen(sx, sy, tile * 2)) return;

        int bob = (int) Math.round(Math.sin(animTick * 0.07 + tileCol) * 2.0);
        int x = (int) Math.round(sx) + shakeDx();
        int y = (int) Math.round(sy) + bob;
        String key = (state == State.READY) ? "crab_pot_ready"
                : (state == State.BAITED ? "crab_pot_baited" : "crab_pot_empty");
        g2.drawImage(WorldPixelSprites.get(key, tile, tile), x, y, tile, tile, null);

        if (state == State.READY && caughtItemName != null && !caughtItemName.isEmpty()) {
            int rise = (int) Math.round(Math.sin(animTick * 0.14) * 3.0);
            int bx = x + tile / 2 - 12;
            int by = y - 24 + rise;
            g2.setColor(new Color(252, 246, 224, 240));
            g2.fillRoundRect(bx, by, 24, 24, 6, 6);
            g2.setColor(objectclass.PixelArtIcons.INK);
            g2.drawRoundRect(bx, by, 24, 24, 6, 6);
            Entity preview = gp.eGenerator.getObject(caughtItemName);
            if (preview != null && preview.down1 != null) {
                g2.drawImage(preview.down1, bx + 4, by + 4, 16, 16, null);
            }
        }
    }
}
