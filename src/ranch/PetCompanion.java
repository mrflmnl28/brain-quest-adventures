package ranch;

import Sounclass.Sounds;
import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import my2dgame.Gamepanel;
import objectclass.WorldPixelSprites;
import objectclass.objGoldBar;

/**
 * Loyal Farm Pet Companion (Golden Farm Dog or Orange Tabby Cat):
 * - Non-blocking follow AI on outdoor maps (0, 2, 6, 7), sits happily when idle near player.
 * - Daily petting (+20 friendship) & Watering Can on Pet Bowl (+25 friendship).
 * - At 5 Hearts (1000 pts), brings a loyal one-time gift (Gold Bar x2 + Stardrop milestone progress!).
 */
public class PetCompanion extends Entity {
    public static final String DOG = "dog";
    public static final String CAT = "cat";
    public static final int MAX_FRIENDSHIP = 1000;

    public boolean adopted = false;
    public String species = DOG;
    public int friendship = 100;
    public boolean pettedToday = false;
    public boolean maxHeartGiftClaimed = false;
    public boolean sitting = true;
    public int heartFxTicks = 0;

    private int animTick = 0;
    private int lastMapId = -1;
    private boolean facingRight = false;

    public PetCompanion(Gamepanel gp) {
        super(gp);
        this.name = "Biscuit";
        this.type = type_npc;
        this.collision = false; // Strictly non-blocking: NEVER traps the player!
        this.worldx = 23 * gp.PlayerTileSize;
        this.worldy = 23 * gp.PlayerTileSize;
        this.solidArea = new Rectangle(10, 18, 28, 24);
    }

    public void adopt(String newSpecies) {
        this.adopted = true;
        this.species = CAT.equals(newSpecies) ? CAT : DOG;
        this.name = CAT.equals(this.species) ? "Mochi" : "Biscuit";
        this.worldx = gp.player.worldx + gp.PlayerTileSize;
        this.worldy = gp.player.worldy;
        this.lastMapId = gp.currentMap;
        this.heartFxTicks = 60;
        gp.playSE(Sounds.SFX_PET_HAPPY);
    }

    public int getHearts() {
        return Math.min(5, friendship / 200);
    }

    public boolean isOutdoorFollowMap(int mapId) {
        return mapId == 0 || mapId == 2 || mapId == 6 || mapId == 7;
    }

    public Rectangle getInteractBounds() {
        return new Rectangle((int) Math.round(worldx) + 4, (int) Math.round(worldy) + 6,
                gp.PlayerTileSize - 8, gp.PlayerTileSize - 6);
    }

    @Override
    public void update() {
        if (!adopted || !isOutdoorFollowMap(gp.currentMap)) return;
        animTick++;
        if (heartFxTicks > 0) heartFxTicks--;

        // Teleport neatly beside player when entering a new outdoor map
        if (lastMapId != gp.currentMap) {
            lastMapId = gp.currentMap;
            worldx = gp.player.worldx + gp.PlayerTileSize;
            worldy = gp.player.worldy;
            sitting = true;
            return;
        }

        double dx = gp.player.worldx - worldx;
        double dy = gp.player.worldy - worldy;
        double dist = Math.hypot(dx, dy);
        double followStart = gp.PlayerTileSize * 1.75;
        double followStop = gp.PlayerTileSize * 1.25;
        double snapDist = gp.PlayerTileSize * 9.0;

        if (dist > snapDist) {
            worldx = gp.player.worldx + gp.PlayerTileSize;
            worldy = gp.player.worldy;
            sitting = true;
        } else if (dist > followStart || (!sitting && dist > followStop)) {
            sitting = false;
            double spd = Math.min(3.4, Math.max(1.8, dist * 0.045));
            worldx += (dx / dist) * spd;
            worldy += (dy / dist) * spd;
            if (Math.abs(dx) > 2.0) facingRight = dx > 0;
        } else {
            sitting = true;
        }
    }

    public boolean onInteract(Player player) {
        if (!adopted || player == null) return false;
        if (!pettedToday) {
            pettedToday = true;
            addFriendship(player, 20, "You petted " + name + "!");
        } else {
            heartFxTicks = 36;
            gp.playSE(Sounds.SFX_PET_HAPPY);
            gp.ui.addMessage(name + " (" + getHearts() + "/5 Hearts) wags happily beside you!",
                    new Color(255, 204, 218));
        }
        return true;
    }

    public void addFriendship(Player player, int pts, String prefixMsg) {
        if (!adopted) return;
        friendship = Math.min(MAX_FRIENDSHIP, friendship + Math.max(0, pts));
        heartFxTicks = 56;
        gp.playSE(Sounds.SFX_PET_HAPPY);
        if (gp.ui != null) {
            gp.ui.addMessage(prefixMsg + " (" + getHearts() + "/5 Hearts)", new Color(255, 198, 214));
        }
        if (friendship >= MAX_FRIENDSHIP && !maxHeartGiftClaimed && player != null) {
            maxHeartGiftClaimed = true;
            objGoldBar bar = new objGoldBar(gp);
            bar.amount = 2;
            if (!player.canObtainItem(bar)) {
                player.dropItem(bar);
            }
            gp.playSE(Sounds.SFX_FANFARE);
            if (gp.ui != null) {
                gp.ui.addMessage(name + " loves you! (5/5 Hearts) Brought you Gold Bar x2!",
                        new Color(255, 226, 92));
            }
        }
    }

    public void onNewDay(boolean bowlFilledYesterday) {
        if (!adopted) return;
        if (bowlFilledYesterday) {
            friendship = Math.min(MAX_FRIENDSHIP, friendship + 10);
        }
        pettedToday = false;
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!adopted || !isOutdoorFollowMap(gp.currentMap)) return;
        double sx = worldx - gp.player.worldx + gp.player.screenX;
        double sy = worldy - gp.player.worldy + gp.player.screenY;
        int tile = gp.PlayerTileSize;
        if (sx + tile * 2 < 0 || sx - tile > gp.screenWidth || sy + tile * 2 < 0 || sy - tile > gp.screenHeight) return;

        String prefix = CAT.equals(species) ? "pet_cat_" : "pet_dog_";
        String key = sitting ? (prefix + "sit") : (prefix + (((animTick / 10) % 2 == 0) ? "1" : "2"));
        BufferedImage img = WorldPixelSprites.get(key, tile, tile);
        int x = (int) Math.round(sx);
        int y = (int) Math.round(sy);
        if (!sitting && facingRight) {
            g2.drawImage(img, x + tile, y, -tile, tile, null);
        } else {
            g2.drawImage(img, x, y, tile, tile, null);
        }

        if (heartFxTicks > 0) {
            int rise = (56 - heartFxTicks) / 3;
            g2.drawImage(WorldPixelSprites.get("vfx_heart_48", 24, 24), x + 12, y - 16 - rise, 24, 24, null);
        }
    }

    public String serialize() {
        return (adopted ? 1 : 0) + "," + species + "," + name.replace(',', ' ').replace('|', ' ')
                + "," + friendship + "," + (pettedToday ? 1 : 0) + "," + (maxHeartGiftClaimed ? 1 : 0);
    }

    public void deserialize(String raw) {
        adopted = false;
        species = DOG;
        name = "Biscuit";
        friendship = 100;
        pettedToday = false;
        maxHeartGiftClaimed = false;
        if (raw == null || raw.isBlank()) return;
        String[] p = raw.split(",", -1);
        try {
            if (p.length >= 1) adopted = "1".equals(p[0].trim());
            if (p.length >= 2 && !p[1].isEmpty()) species = CAT.equals(p[1].trim()) ? CAT : DOG;
            if (p.length >= 3 && !p[2].isEmpty()) name = p[2].trim();
            if (p.length >= 4) friendship = Math.max(0, Math.min(MAX_FRIENDSHIP, Integer.parseInt(p[3].trim())));
            if (p.length >= 5) pettedToday = "1".equals(p[4].trim());
            if (p.length >= 6) maxHeartGiftClaimed = "1".equals(p[5].trim());
        } catch (Exception ignored) {
        }
    }
}
