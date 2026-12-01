package world;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;
import objectclass.objArtisanPreserve;
import objectclass.objCoal;
import objectclass.objCopperBar;
import objectclass.objCopperOre;
import objectclass.objGoldBar;
import objectclass.objGoldOre;
import objectclass.objIronBar;
import objectclass.objIronOre;
import objectclass.objPlaceableItem;
import systems.SkillSystem;

/**
 * Timed Artisan/Smelting Machine modeled on StardewValley.GameData.Machines.MachineData
 * & MachineDataUtility (REA ref: ev_3ff1a518... WobbleWhileWorking, OutputMachine, ReadyForHarvest).
 *
 * State machine: IDLE -> PROCESSING -> READY -> IDLE.
 * Supports:
 * - Furnace: 5 Copper Ore + 1 Coal -> 1 Copper Bar (300 ticks, +12 Mining XP)
 *            5 Iron Ore   + 1 Coal -> 1 Iron Bar   (420 ticks, +18 Mining XP)
 * - Preserve Jar: 1 Crop/Forage -> 1 Artisan Preserve (2x+50g, 600 ticks or overnight, +12 Farming XP)
 */
public class MachineNode extends PlaceableNode {
    public enum State { IDLE, PROCESSING, READY }

    public static final int FURNACE_COPPER_TICKS = 300;
    public static final int FURNACE_IRON_TICKS = 420;
    public static final int FURNACE_GOLD_TICKS = 540;
    public static final int PRESERVE_JAR_TICKS = 600;
    public static final int SEED_MAKER_TICKS = 420;
    public static final int ANIMAL_MACHINE_TICKS = 360;
    public static final int OVERNIGHT_TICK_ADVANCE = 1200;

    public State state = State.IDLE;
    public String outputItemName = "";
    public int outputQty = 1;
    public int ticksRemaining = 0;
    public int totalTicks = 0;
    public int outputXpSkill = SkillSystem.MINING;
    public int outputXp = 0;
    private int animTick = 0;

    public MachineNode(Gamepanel gp, String kind, int mapId, int tileCol, int tileRow) {
        super(gp, kind, mapId, tileCol, tileRow);
        String nm = objPlaceableItem.itemNameForKind(kind);
        this.name = (nm != null) ? nm : objPlaceableItem.PRESERVE_JAR;
    }

    public boolean isFurnace() { return objPlaceableItem.KIND_FURNACE.equals(kind); }
    public boolean isPreserveJar() { return objPlaceableItem.KIND_PRESERVE_JAR.equals(kind); }
    public boolean isKeg() { return objPlaceableItem.KIND_KEG.equals(kind); }
    public boolean isSeedMaker() { return objPlaceableItem.KIND_SEED_MAKER.equals(kind); }
    public boolean isMayoMachine() { return objPlaceableItem.KIND_MAYO_MACHINE.equals(kind); }
    public boolean isCheesePress() { return objPlaceableItem.KIND_CHEESE_PRESS.equals(kind); }

    @Override
    public boolean canPickUp() {
        return state == State.IDLE;
    }

    @Override
    public void update() {
        super.update();
        animTick++;
        if (state == State.PROCESSING) {
            if (ticksRemaining > 0) {
                ticksRemaining--;
            }
            if (ticksRemaining <= 0) {
                ticksRemaining = 0;
                state = State.READY;
            }
        }
    }

    @Override
    public void onNewDay() {
        if (state == State.PROCESSING) {
            ticksRemaining = Math.max(0, ticksRemaining - OVERNIGHT_TICK_ADVANCE);
            if (ticksRemaining <= 0) {
                state = State.READY;
            }
        }
    }

    @Override
    public boolean onInteract(Player player) {
        if (state == State.READY) {
            return collectOutput(player);
        }
        if (state == State.PROCESSING) {
            int sec = Math.max(1, (ticksRemaining + 59) / 60);
            gp.ui.addMessage(name + " is working on " + outputItemName + " (" + sec + "s left).",
                    new Color(246, 212, 128));
            shakeTimer = 6;
            return true;
        }
        // IDLE: try loading active hotbar item
        return tryLoadInput(player, player.getActiveHotbarItem());
    }

    public boolean tryLoadInput(Player player, Entity heldItem) {
        if (state != State.IDLE || player == null) return false;
        if (isFurnace()) {
            return tryLoadFurnace(player, heldItem);
        }
        if (isKeg()) {
            return tryLoadKeg(player, heldItem);
        }
        if (isSeedMaker()) {
            return tryLoadSeedMaker(player, heldItem);
        }
        if (isMayoMachine()) {
            return tryLoadMayoMachine(player, heldItem);
        }
        if (isCheesePress()) {
            return tryLoadCheesePress(player, heldItem);
        }
        return tryLoadPreserveJar(player, heldItem);
    }

    private boolean tryLoadFurnace(Player player, Entity heldItem) {
        String oreName = null;
        String barName = null;
        int duration = 0;
        int xp = 0;

        if (heldItem != null && objCopperOre.objName.equals(heldItem.name)) {
            oreName = objCopperOre.objName;
            barName = objCopperBar.objName;
            duration = FURNACE_COPPER_TICKS;
            xp = 12;
        } else if (heldItem != null && objIronOre.objName.equals(heldItem.name)) {
            oreName = objIronOre.objName;
            barName = objIronBar.objName;
            duration = FURNACE_IRON_TICKS;
            xp = 18;
        } else if (heldItem != null && objGoldOre.objName.equals(heldItem.name)) {
            oreName = objGoldOre.objName;
            barName = objGoldBar.objName;
            duration = FURNACE_GOLD_TICKS;
            xp = 26;
        } else {
            gp.ui.addMessage("Furnace needs 5 Copper/Iron/Gold Ore + 1 Coal. Hold Ore & press [Enter].",
                    new Color(255, 196, 112));
            return true;
        }

        if (player.countItem(oreName) < 5) {
            gp.ui.addMessage("Need 5 " + oreName + " to smelt (have " + player.countItem(oreName) + ").",
                    new Color(255, 168, 108));
            return false;
        }
        if (player.countItem(objCoal.objName) < 1) {
            gp.ui.addMessage("Need 1 Coal to fuel the Furnace!", new Color(255, 168, 108));
            return false;
        }

        player.consumeItem(oreName, 5);
        player.consumeItem(objCoal.objName, 1);
        startProcessing(barName, 1, duration, SkillSystem.MINING, xp);
        gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
        gp.ui.addMessage("Smelting " + barName + " (" + (duration / 60) + "s)...", new Color(255, 178, 86));
        return true;
    }

    private boolean tryLoadPreserveJar(Player player, Entity heldItem) {
        if (heldItem == null || !objArtisanPreserve.isPreservable(heldItem)) {
            gp.ui.addMessage("Preserve Jar takes 1 Crop or Forage item -> 2x+50g Preserve!",
                    new Color(246, 218, 128));
            return false;
        }
        String outName = objArtisanPreserve.outputNameForInput(heldItem.name);
        if (outName == null) return false;

        if (!player.consumeItem(heldItem.name, 1)) {
            return false;
        }
        startProcessing(outName, 1, PRESERVE_JAR_TICKS, SkillSystem.FARMING, 12);
        gp.playSE(Sounclass.Sounds.SFX_SELECT);
        gp.ui.addMessage("Preserving " + outName + " (ready in " + (PRESERVE_JAR_TICKS / 60) + "s or overnight)!",
                new Color(172, 248, 165));
        return true;
    }

    private boolean tryLoadKeg(Player player, Entity heldItem) {
        if (heldItem == null || !objectclass.objArtisanDrink.isKegInput(heldItem)) {
            gp.ui.addMessage("Keg brews Fruit -> 3x Wine, Veg -> 2.25x Juice, Herb/Mushroom -> Forest Ale!",
                    new Color(246, 218, 128));
            return false;
        }
        String outName = objectclass.objArtisanDrink.outputNameForInput(heldItem.name);
        if (outName == null) return false;
        int dur = objectclass.objArtisanDrink.durationTicksForInput(heldItem.name);
        if (!player.consumeItem(heldItem.name, 1)) return false;
        int xp = outName.endsWith(" Wine") ? 18 : (outName.endsWith(" Juice") ? 15 : 12);
        startProcessing(outName, 1, dur, SkillSystem.FARMING, xp);
        gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
        gp.ui.addMessage("Brewing " + outName + " (" + (dur / 60) + "s or overnight)!", new Color(255, 214, 118));
        return true;
    }

    private boolean tryLoadSeedMaker(Player player, Entity heldItem) {
        farming.CropDefinition def = (heldItem != null)
                ? farming.CropDefinition.byHarvestItemName(heldItem.name) : null;
        if (def == null) {
            gp.ui.addMessage("Seed Maker converts 1 harvested Crop into 1-3 matching Seed Packets!",
                    new Color(188, 246, 165));
            return false;
        }
        if (!player.consumeItem(heldItem.name, 1)) return false;
        int hash = Math.abs(tileCol * 31 + tileRow * 17 + gp.dayNumber * 53 + animTick);
        int qty = 1 + (hash % 3); // 1..3 seeds, avg 2.0 matching Stardew!
        String seedOut = def.seedItemName;
        // 1.5% rare bonus roll -> Starfruit Seeds (or Sweet Gem Seeds)!
        if ((hash % 200) < 3 && !"sweet_gem_berry".equals(def.id)) {
            seedOut = "Starfruit Seeds";
            qty = 1;
        }
        startProcessing(seedOut, qty, SEED_MAKER_TICKS, SkillSystem.FARMING, 10);
        gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
        gp.ui.addMessage("Extracting " + seedOut + " x" + qty + " (" + (SEED_MAKER_TICKS / 60) + "s)...",
                new Color(178, 248, 158));
        return true;
    }

    private boolean tryLoadMayoMachine(Player player, Entity heldItem) {
        if (heldItem == null || !objectclass.objAnimalProduct.isEggName(heldItem.name)) {
            gp.ui.addMessage("Mayonnaise Machine turns Egg -> Mayonnaise, Large Egg -> Mayonnaise [Gold]!",
                    new Color(246, 218, 128));
            return false;
        }
        String base = farming.CropDefinition.stripQuality(heldItem.name);
        boolean isLarge = objectclass.objAnimalProduct.LARGE_EGG.equals(base);
        if (!player.consumeItem(heldItem.name, 1)) return false;
        String outName = isLarge ? (objectclass.objAnimalProduct.MAYONNAISE + " [Gold]")
                : objectclass.objAnimalProduct.MAYONNAISE;
        startProcessing(outName, 1, ANIMAL_MACHINE_TICKS, SkillSystem.FARMING, 10);
        gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
        gp.ui.addMessage("Churning " + outName + " (" + (ANIMAL_MACHINE_TICKS / 60) + "s)...",
                new Color(255, 228, 138));
        return true;
    }

    private boolean tryLoadCheesePress(Player player, Entity heldItem) {
        if (heldItem == null || !objectclass.objAnimalProduct.isMilkName(heldItem.name)) {
            gp.ui.addMessage("Cheese Press turns Milk -> Cheese, Large Milk -> Cheese [Gold]!",
                    new Color(246, 218, 128));
            return false;
        }
        String base = farming.CropDefinition.stripQuality(heldItem.name);
        boolean isLarge = objectclass.objAnimalProduct.LARGE_MILK.equals(base);
        if (!player.consumeItem(heldItem.name, 1)) return false;
        String outName = isLarge ? (objectclass.objAnimalProduct.CHEESE + " [Gold]")
                : objectclass.objAnimalProduct.CHEESE;
        startProcessing(outName, 1, ANIMAL_MACHINE_TICKS, SkillSystem.FARMING, 12);
        gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
        gp.ui.addMessage("Pressing " + outName + " (" + (ANIMAL_MACHINE_TICKS / 60) + "s)...",
                new Color(255, 218, 92));
        return true;
    }

    private void startProcessing(String outName, int qty, int durationTicks, int xpSkill, int xp) {
        this.state = State.PROCESSING;
        this.outputItemName = outName;
        this.outputQty = Math.max(1, qty);
        this.totalTicks = Math.max(1, durationTicks);
        this.ticksRemaining = this.totalTicks;
        this.outputXpSkill = xpSkill;
        this.outputXp = xp;
        this.shakeTimer = 10;
    }

    public boolean collectOutput(Player player) {
        if (state != State.READY || player == null) return false;
        Entity out = gp.eGenerator.getObject(outputItemName);
        if (out == null) return false;
        out.amount = outputQty;
        if (!player.canObtainItem(out)) {
            gp.ui.addMessage("Backpack full! Free a slot to collect " + out.name + ".",
                    new Color(255, 168, 96));
            return false;
        }
        if (outputXp > 0) {
            player.gainSkillXp(outputXpSkill, outputXp);
        }
        player.fieldJournal.recordMachineProcessed();
        gp.playSE(Sounclass.Sounds.SFX_FANFARE);
        String qtyTag = outputQty > 1 ? " x" + outputQty : "";
        gp.ui.addMessage("Collected " + out.name + qtyTag + " (+" + outputXp + " "
                + SkillSystem.SKILL_NAMES[outputXpSkill] + " XP)!", new Color(255, 226, 98));
        state = State.IDLE;
        outputItemName = "";
        outputQty = 1;
        ticksRemaining = 0;
        totalTicks = 0;
        outputXp = 0;
        return true;
    }

    @Override
    public String serializeState() {
        return state.name() + "," + outputItemName.replace(',', ' ').replace('|', ' ').replace(';', ' ')
                + "," + outputQty + "," + ticksRemaining + "," + totalTicks + "," + outputXpSkill + "," + outputXp;
    }

    @Override
    public void applySerializedState(String data) {
        if (data == null || data.isBlank()) return;
        String[] p = data.split(",", -1);
        try {
            if (p.length >= 1 && !p[0].isEmpty()) state = State.valueOf(p[0].trim());
            if (p.length >= 2) outputItemName = p[1].trim();
            if (p.length >= 3 && !p[2].isEmpty()) outputQty = Math.max(1, Integer.parseInt(p[2].trim()));
            if (p.length >= 4 && !p[3].isEmpty()) ticksRemaining = Math.max(0, Integer.parseInt(p[3].trim()));
            if (p.length >= 5 && !p[4].isEmpty()) totalTicks = Math.max(0, Integer.parseInt(p[4].trim()));
            if (p.length >= 6 && !p[5].isEmpty()) outputXpSkill = Integer.parseInt(p[5].trim());
            if (p.length >= 7 && !p[6].isEmpty()) outputXp = Integer.parseInt(p[6].trim());
        } catch (Exception ignored) {
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        double sx = computeScreenX();
        double sy = computeScreenY();
        int tile = gp.PlayerTileSize;
        if (!isOnScreen(sx, sy, tile * 2)) return;

        // Stardew WobbleWhileWorking when PROCESSING
        int wobbleX = (state == State.PROCESSING) ? (int) Math.round(Math.sin(animTick * 0.35) * 1.5) : 0;
        int wobbleY = (state == State.PROCESSING) ? (int) Math.round(Math.cos(animTick * 0.45) * 1.2) : 0;
        int x = (int) Math.round(sx) + shakeDx() + wobbleX;
        int y = (int) Math.round(sy) + wobbleY;

        g2.setColor(new Color(28, 22, 38, 72));
        g2.fillOval(x + 6, y + tile - 10, tile - 12, 10);

        if (isFurnace()) {
            if (state == State.PROCESSING) {
                g2.setColor(new Color(255, 138, 42, 60));
                g2.fillOval(x - 10, y - 6, tile + 20, tile + 14);
            }
            String key = (state == State.PROCESSING)
                    ? (((animTick / 10) % 2 == 0) ? "furnace_lit_1" : "furnace_lit_2")
                    : "furnace_idle";
            g2.drawImage(objectclass.WorldPixelSprites.get(key, tile, tile), x, y, tile, tile, null);
        } else if (isKeg()) {
            g2.drawImage(objectclass.WorldPixelSprites.get("keg_world", tile, tile), x, y, tile, tile, null);
        } else if (isSeedMaker()) {
            g2.drawImage(objectclass.WorldPixelSprites.get("seed_maker_world", tile, tile), x, y, tile, tile, null);
        } else if (isMayoMachine()) {
            g2.drawImage(objectclass.WorldPixelSprites.get("mayo_machine_world", tile, tile), x, y, tile, tile, null);
        } else if (isCheesePress()) {
            g2.drawImage(objectclass.WorldPixelSprites.get("cheese_press_world", tile, tile), x, y, tile, tile, null);
        } else {
            g2.drawImage(objectclass.WorldPixelSprites.get("preserve_jar_world", tile, tile), x, y, tile, tile, null);
        }

        // Progress bar while working
        if (state == State.PROCESSING && totalTicks > 0) {
            int bw = tile - 10;
            float pct = 1f - (ticksRemaining / (float) totalTicks);
            g2.setColor(new Color(18, 20, 26, 210));
            g2.fillRect(x + 5, y - 8, bw, 5);
            g2.setColor(isFurnace() ? new Color(255, 168, 56) : new Color(138, 234, 128));
            g2.fillRect(x + 5, y - 8, Math.max(1, Math.round(bw * pct)), 5);
        }

        // Floating ready bubble when output is ready to harvest
        if (state == State.READY) {
            int bob = (int) Math.round(Math.sin(animTick * 0.14) * 3.0);
            int bx = x + tile / 2 - 12;
            int by = y - 24 + bob;
            g2.setColor(new Color(252, 246, 224, 240));
            g2.fillRoundRect(bx, by, 24, 24, 6, 6);
            g2.setColor(objectclass.PixelArtIcons.INK);
            g2.drawRoundRect(bx, by, 24, 24, 6, 6);
            Entity preview = gp.eGenerator.getObject(outputItemName);
            if (preview != null && preview.down1 != null) {
                g2.drawImage(preview.down1, bx + 4, by + 4, 16, 16, null);
            }
        }
    }
}
