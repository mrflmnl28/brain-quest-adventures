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
import objectclass.objAnimalProduct;
import systems.CalendarWeather;
import systems.SkillSystem;

/**
 * Interactive Farm Animal (White/Brown Chicken & White/Brown Dairy Cow) wandering Map 0's
 * West Farmyard Meadow (cols 11..18, rows 17..21) with friendship hearts, daily petting,
 * outdoor grazing vs rainy/winter Hay feeding, Egg collection, and Milk Pail milking!
 */
public class FarmAnimal extends Entity {
    public static final String SPECIES_WHITE_CHICKEN = "chicken_white";
    public static final String SPECIES_BROWN_CHICKEN = "chicken_brown";
    public static final String SPECIES_WHITE_COW = "cow_white";
    public static final String SPECIES_BROWN_COW = "cow_brown";

    public static final int MAX_FRIENDSHIP = 1000; // 5 hearts * 200 pts

    public final String animalId;
    public final String species;
    public int friendship = 100; // Starts warm (0.5 heart)
    public boolean pettedToday = false;
    public boolean fedToday = false;
    public String productReady = "";
    public int heartFxTicks = 0;

    private int wanderTicks = 0;
    private int moveDx = 0;
    private int moveDy = 0;
    private int animTick = 0;
    private boolean facingRight = false;

    public FarmAnimal(Gamepanel gp, String animalId, String species, String displayName, int tileCol, int tileRow) {
        super(gp);
        this.animalId = animalId;
        this.species = species;
        this.name = displayName;
        this.type = type_npc;
        this.speed = 1;
        this.worldx = tileCol * gp.PlayerTileSize;
        this.worldy = tileRow * gp.PlayerTileSize;
        this.solidArea = new Rectangle(10, 18, 28, 24);
        this.solidAreaDefaultX = solidArea.x;
        this.solidAreaDefaultY = solidArea.y;
        this.solidAreax = solidArea.x;
        this.solidAreay = solidArea.y;
        this.wanderTicks = 40 + Math.abs(animalId.hashCode()) % 90;
    }

    public boolean isChicken() {
        return SPECIES_WHITE_CHICKEN.equals(species) || SPECIES_BROWN_CHICKEN.equals(species);
    }

    public boolean isCow() {
        return SPECIES_WHITE_COW.equals(species) || SPECIES_BROWN_COW.equals(species);
    }

    public int getHearts() {
        return Math.min(5, friendship / 200);
    }

    public boolean hasReadyProduct() {
        return productReady != null && !productReady.isEmpty();
    }

    public Rectangle getInteractBounds() {
        return new Rectangle((int) Math.round(worldx) + 4, (int) Math.round(worldy) + 6,
                gp.PlayerTileSize - 8, gp.PlayerTileSize - 6);
    }

    @Override
    public void update() {
        animTick++;
        if (heartFxTicks > 0) heartFxTicks--;
        wanderTicks--;
        if (wanderTicks <= 0) {
            int hash = Math.abs(animalId.hashCode() * 31 + animTick * 17 + gp.dayNumber * 13);
            int roll = hash % 6;
            if (roll == 0) { moveDx = -1; moveDy = 0; facingRight = false; }
            else if (roll == 1) { moveDx = 1; moveDy = 0; facingRight = true; }
            else if (roll == 2) { moveDx = 0; moveDy = -1; }
            else if (roll == 3) { moveDx = 0; moveDy = 1; }
            else { moveDx = 0; moveDy = 0; }
            wanderTicks = (moveDx == 0 && moveDy == 0) ? (50 + hash % 70) : (26 + hash % 38);
        }

        if (moveDx != 0 || moveDy != 0) {
            int tile = gp.PlayerTileSize;
            double nx = worldx + moveDx * 0.75;
            double ny = worldy + moveDy * 0.75;
            // Stay safely within Map 0 West Farmyard Pasture (cols 13.2..19.8, rows 18.0..19.1 — pure open grass in front of Coop & Barn!)
            double minX = 13.2 * tile;
            double maxX = 19.8 * tile;
            double minY = 18.0 * tile;
            double maxY = 19.1 * tile;
            if (nx >= minX && nx <= maxX && ny >= minY && ny <= maxY) {
                worldx = nx;
                worldy = ny;
            } else {
                moveDx = -moveDx;
                moveDy = -moveDy;
                if (moveDx < 0) facingRight = false;
                if (moveDx > 0) facingRight = true;
            }
        }
    }

    /** Pets the animal (+20 friendship, +5 Farming XP once/day). Also collects ready Chicken Eggs via [Enter]! */
    public boolean onInteract(Player player) {
        if (player == null) return false;
        boolean didSomething = false;

        if (!pettedToday) {
            pettedToday = true;
            int petGain = 20;
            if (gp.professions != null && ((isChicken() && gp.professions.has("coopmaster"))
                    || (isCow() && gp.professions.has("shepherd")))) {
                petGain += 10;
            }
            friendship = Math.min(MAX_FRIENDSHIP, friendship + petGain);
            heartFxTicks = 54;
            player.gainSkillXp(SkillSystem.FARMING, 5);
            gp.playSE(isChicken() ? Sounds.SFX_ANIMAL_CHICK : Sounds.SFX_ANIMAL_COW);
            gp.ui.addMessage("Petted " + name + "! (" + getHearts() + "/5 Hearts, +5 Farming XP)",
                    new Color(255, 198, 214));
            didSomething = true;
        }

        // Chickens let you pick up their ready Egg right on [Enter]!
        if (isChicken() && hasReadyProduct()) {
            collectReadyProduct(player, false);
            return true;
        }

        // Cows with ready milk remind the player to use their Milk Pail (or milk directly if holding Milk Pail!)
        if (isCow() && hasReadyProduct()) {
            Entity held = player.getActiveHotbarItem();
            if (held != null && held.type == held.type_milkPail) {
                collectReadyProduct(player, true);
                return true;
            }
            if (!didSomething) {
                gp.playSE(Sounds.SFX_ANIMAL_COW);
                gp.ui.addMessage(name + " is ready to milk! Equip your Milk Pail & press [Space/J]!",
                        new Color(246, 224, 134));
            }
            return true;
        }

        if (!didSomething) {
            gp.playSE(isChicken() ? Sounds.SFX_ANIMAL_CHICK : Sounds.SFX_ANIMAL_COW);
            gp.ui.addMessage(name + " (" + getHearts() + "/5 Hearts) looks "
                    + (fedToday ? "well-fed and content!" : "hungry — stock Hay for rainy/winter days!"),
                    new Color(238, 232, 206));
        }
        return true;
    }

    /** Dedicated Milk Pail harvest for Cows. */
    public boolean milkWithPail(Player player) {
        if (!isCow()) return false;
        if (!hasReadyProduct()) {
            gp.ui.addMessage(name + " has no milk ready today.", new Color(224, 216, 192));
            return false;
        }
        return collectReadyProduct(player, true);
    }

    private boolean collectReadyProduct(Player player, boolean isMilking) {
        int q = rollProductQuality(player);
        objAnimalProduct item = new objAnimalProduct(gp, productReady, q);
        if (!player.canObtainItem(item)) {
            gp.ui.addMessage("Backpack full! Free a slot to collect " + item.name + ".", new Color(255, 168, 108));
            return false;
        }
        productReady = "";
        friendship = Math.min(MAX_FRIENDSHIP, friendship + 5);
        heartFxTicks = 42;
        int xp = isMilking ? 8 : 6;
        player.gainSkillXp(SkillSystem.FARMING, xp);
        gp.playSE(isMilking ? Sounds.SFX_ANIMAL_COW : Sounds.SFX_ANIMAL_CHICK);
        gp.ui.addMessage("Collected " + item.name + " from " + name + "! (+" + xp + " Farming XP)",
                new Color(255, 228, 102));
        return true;
    }

    private int rollProductQuality(Player player) {
        int hearts = getHearts();
        int roll = Math.abs(animalId.hashCode() * 19 + gp.dayNumber * 41 + friendship) % 100;
        int goldOdds = hearts >= 5 ? 45 : (hearts >= 4 ? 25 : (hearts >= 3 ? 10 : 0));
        int silverOdds = hearts >= 3 ? 40 : (hearts >= 2 ? 25 : 10);
        if (gp.professions != null && ((isChicken() && gp.professions.has("coopmaster"))
                || (isCow() && gp.professions.has("shepherd")))) {
            goldOdds += 25;
        }
        if (roll < goldOdds) return 2;
        if (roll < goldOdds + silverOdds) return 1;
        return 0;
    }

    /** Overnight rollover: graze outdoors on sunny non-winter days, or eat Hay on rainy/winter days! */
    public boolean onNewDay(int season, boolean rainy, boolean hasHayAvailable) {
        boolean consumedHay = false;
        boolean canGrazeOutdoors = !rainy && season != CalendarWeather.WINTER;
        if (canGrazeOutdoors) {
            fedToday = true;
            friendship = Math.min(MAX_FRIENDSHIP, friendship + 8);
        } else if (hasHayAvailable) {
            fedToday = true;
            consumedHay = true;
            friendship = Math.min(MAX_FRIENDSHIP, friendship + 4);
        } else {
            fedToday = false;
            friendship = Math.max(0, friendship - 12);
        }
        pettedToday = false;

        if (fedToday) {
            boolean large = friendship >= 600; // 3+ hearts -> Large Egg / Large Milk!
            if (isChicken()) {
                productReady = large ? objAnimalProduct.LARGE_EGG : objAnimalProduct.EGG;
            } else if (isCow()) {
                productReady = large ? objAnimalProduct.LARGE_MILK : objAnimalProduct.MILK;
            }
        }
        return consumedHay;
    }

    @Override
    public void draw(Graphics2D g2) {
        if (gp.currentMap != 0) return;
        double sx = worldx - gp.player.worldx + gp.player.screenX;
        double sy = worldy - gp.player.worldy + gp.player.screenY;
        int tile = gp.PlayerTileSize;
        if (sx + tile * 2 < 0 || sx - tile > gp.screenWidth || sy + tile * 2 < 0 || sy - tile > gp.screenHeight) return;

        int frame = ((moveDx != 0 || moveDy != 0) && ((animTick / 12) % 2 == 1)) ? 2 : 1;
        String key = species + "_" + frame;
        BufferedImage img = WorldPixelSprites.get(key, tile, tile);
        int x = (int) Math.round(sx);
        int y = (int) Math.round(sy);
        if (facingRight) {
            g2.drawImage(img, x + tile, y, -tile, tile, null);
        } else {
            g2.drawImage(img, x, y, tile, tile, null);
        }

        // Floating product-ready indicator bubble (Egg or Milk!)
        if (hasReadyProduct()) {
            int bob = (int) Math.round(Math.sin(animTick * 0.12) * 2.0);
            int bx = x + tile / 2 - 12;
            int by = y - 24 + bob;
            g2.setColor(new Color(255, 250, 232, 235));
            g2.fillRoundRect(bx, by, 24, 24, 7, 7);
            g2.setColor(new Color(92, 66, 44));
            g2.drawRoundRect(bx, by, 24, 24, 7, 7);
            String icKey = isChicken()
                    ? (objAnimalProduct.LARGE_EGG.equals(productReady) ? "egg_large" : "egg_white")
                    : (objAnimalProduct.LARGE_MILK.equals(productReady) ? "milk_large" : "milk_bottle");
            g2.drawImage(objectclass.PixelArtIcons.get(icKey, 24), bx, by, 24, 24, null);
        }

        // Floating heart celebration animation on petting
        if (heartFxTicks > 0) {
            int rise = (54 - heartFxTicks) / 3;
            g2.drawImage(WorldPixelSprites.get("vfx_heart_48", 24, 24), x + 12, y - 18 - rise, 24, 24, null);
        }
    }

    public String serialize() {
        return animalId + "," + species + "," + name.replace(',', ' ').replace(';', ' ').replace('|', ' ')
                + "," + friendship + "," + (pettedToday ? 1 : 0) + "," + (fedToday ? 1 : 0)
                + "," + (productReady == null ? "" : productReady.replace(',', ' '))
                + "," + (int) Math.round(worldx) + "," + (int) Math.round(worldy);
    }

    public static FarmAnimal deserialize(Gamepanel gp, String raw) {
        if (raw == null || raw.isBlank()) return null;
        String[] p = raw.split(",", -1);
        if (p.length < 7) return null;
        try {
            FarmAnimal a = new FarmAnimal(gp, p[0].trim(), p[1].trim(), p[2].trim(), 13, 20);
            a.friendship = Math.max(0, Math.min(MAX_FRIENDSHIP, Integer.parseInt(p[3].trim())));
            a.pettedToday = "1".equals(p[4].trim());
            a.fedToday = "1".equals(p[5].trim());
            a.productReady = p[6].trim();
            if (p.length >= 9) {
                a.worldx = Integer.parseInt(p[7].trim());
                a.worldy = Integer.parseInt(p[8].trim());
            }
            return a;
        } catch (Exception ignored) {
            return null;
        }
    }
}
