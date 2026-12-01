package crafting;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import my2dgame.Gamepanel;
import objectclass.objBomb;
import objectclass.objClayShard;
import objectclass.objCoal;
import objectclass.objCookedMeal;
import objectclass.objCopperBar;
import objectclass.objCopperOre;
import objectclass.objDewberry;
import objectclass.objFieldSnack;
import objectclass.objForestMushroom;
import objectclass.objGoldBar;
import objectclass.objGoldOre;
import objectclass.objGoldenMelon;
import objectclass.objIronBar;
import objectclass.objIronOre;
import objectclass.objIslandHerb;
import objectclass.objLooseStone;
import objectclass.objMineGem;
import objectclass.objPlaceableItem;
import objectclass.objQualitySoil;
import objectclass.objRing;
import objectclass.objSap;
import objectclass.objSunturnip;
import objectclass.objTimber;
import objectclass.objTravelRation;
import objectclass.objTreeSeed;
import objectclass.objWildBerry;
import systems.SkillSystem;

/**
 * Central Crafting & Cooking recipe registry and execution engine
 * modeled on StardewValley.CraftingRecipe (REA ref: ev_3ff1a518...).
 */
public class CraftingSystem {
    private final Gamepanel gp;
    private final List<CraftingRecipe> craftingRecipes = new ArrayList<>();
    private final List<CraftingRecipe> cookingRecipes = new ArrayList<>();

    public CraftingSystem(Gamepanel gp) {
        this.gp = gp;
        registerDefaults();
    }

    private void registerDefaults() {
        craftingRecipes.clear();
        cookingRecipes.clear();

        // --- CRAFTING TAB ---
        craftingRecipes.add(new CraftingRecipe(
                "storage_chest", "Storage Chest",
                "24-slot placeable container (persists in Derby).",
                false, objPlaceableItem.STORAGE_CHEST, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objTimber.objName, 5),
                        new CraftingRecipe.Ingredient(objLooseStone.objName, 2)),
                -1, 0, null,
                SkillSystem.FORAGING, 6, "storage_chest"));

        craftingRecipes.add(new CraftingRecipe(
                "furnace", "Furnace",
                "Smelts 5 Ore + 1 Coal into a Metal Bar.",
                false, objPlaceableItem.FURNACE, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objLooseStone.objName, 6),
                        new CraftingRecipe.Ingredient(objClayShard.objName, 2)),
                -1, 0, null,
                SkillSystem.MINING, 8, "furnace"));

        craftingRecipes.add(new CraftingRecipe(
                "preserve_jar", "Preserve Jar",
                "Turns 1 Crop/Forage into 2x+50g Artisan Preserve.",
                false, objPlaceableItem.PRESERVE_JAR, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objTimber.objName, 6),
                        new CraftingRecipe.Ingredient(objLooseStone.objName, 4),
                        new CraftingRecipe.Ingredient(objCoal.objName, 1)),
                SkillSystem.FARMING, 1, "farming_water",
                SkillSystem.FARMING, 10, "preserve_jar"));

        craftingRecipes.add(new CraftingRecipe(
                "basic_sprinkler", "Basic Sprinkler",
                "Waters 4 cardinal tilled plots automatically at dawn.",
                false, objPlaceableItem.BASIC_SPRINKLER, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objCopperBar.objName, 1),
                        new CraftingRecipe.Ingredient(objLooseStone.objName, 2)),
                SkillSystem.FARMING, 2, "farming_water",
                SkillSystem.FARMING, 10, "sprinkler_basic"));

        craftingRecipes.add(new CraftingRecipe(
                "quality_sprinkler", "Quality Sprinkler",
                "Waters all 8 surrounding tilled plots at dawn.",
                false, objPlaceableItem.QUALITY_SPRINKLER, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objCopperBar.objName, 1),
                        new CraftingRecipe.Ingredient(objIronBar.objName, 1),
                        new CraftingRecipe.Ingredient(objClayShard.objName, 2)),
                SkillSystem.FARMING, 3, null,
                SkillSystem.FARMING, 15, "sprinkler_quality"));

        craftingRecipes.add(new CraftingRecipe(
                "scarecrow", "Scarecrow",
                "Guards farm plots within an 8-tile radius.",
                false, objPlaceableItem.SCARECROW, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objTimber.objName, 4),
                        new CraftingRecipe.Ingredient(objCoal.objName, 1),
                        new CraftingRecipe.Ingredient(objSap.objName, 2)),
                SkillSystem.FARMING, 1, null,
                SkillSystem.FARMING, 8, "scarecrow"));

        craftingRecipes.add(new CraftingRecipe(
                "campfire", "Campfire",
                "Warm placeable light & instant Cooking access.",
                false, objPlaceableItem.CAMPFIRE, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objTimber.objName, 3),
                        new CraftingRecipe.Ingredient(objLooseStone.objName, 3),
                        new CraftingRecipe.Ingredient(objSap.objName, 1)),
                -1, 0, null,
                SkillSystem.FORAGING, 5, "campfire"));

        craftingRecipes.add(new CraftingRecipe(
                "field_snack", "Field Snack",
                "Quick trail bar: +3 HP & +45 Energy.",
                false, objFieldSnack.objName, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objTreeSeed.objName, 1),
                        new CraftingRecipe.Ingredient(objSap.objName, 1),
                        new CraftingRecipe.Ingredient(objTimber.objName, 1)),
                -1, 0, null,
                SkillSystem.FORAGING, 5, "field_snack"));

        craftingRecipes.add(new CraftingRecipe(
                "quality_soil", "Quality Soil (x2)",
                "Boosts Silver & Gold harvest odds on tilled plots.",
                false, objQualitySoil.objName, 2,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objSap.objName, 2),
                        new CraftingRecipe.Ingredient(objClayShard.objName, 1)),
                SkillSystem.FARMING, 1, null,
                SkillSystem.FARMING, 4, "fert_quality"));

        // --- MINING BOMBS & CRAFTABLE PASSIVE RINGS (indices 9..15, scrollable in [B]) ---
        craftingRecipes.add(new CraftingRecipe(
                "cherry_bomb", objBomb.CHERRY_BOMB,
                "2.2-tile mine blast. Breaks rocks, veins & crates.",
                false, objBomb.CHERRY_BOMB, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objCopperOre.objName, 4),
                        new CraftingRecipe.Ingredient(objCoal.objName, 1)),
                SkillSystem.MINING, 1, null,
                SkillSystem.MINING, 8, "bomb_cherry"));

        craftingRecipes.add(new CraftingRecipe(
                "bomb", objBomb.BOMB,
                "3.5-tile demolition blast. Shatters ALL boulders!",
                false, objBomb.BOMB, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objIronOre.objName, 4),
                        new CraftingRecipe.Ingredient(objCoal.objName, 1)),
                SkillSystem.MINING, 3, null,
                SkillSystem.MINING, 14, "bomb_black"));

        craftingRecipes.add(new CraftingRecipe(
                "mega_bomb", objBomb.MEGA_BOMB,
                "5.2-tile cavern-clearing blast. Huge radius & damage.",
                false, objBomb.MEGA_BOMB, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objGoldOre.objName, 4),
                        new CraftingRecipe.Ingredient(objCoal.objName, 2),
                        new CraftingRecipe.Ingredient(objMineGem.QUARTZ, 1)),
                SkillSystem.MINING, 6, null,
                SkillSystem.MINING, 22, "bomb_mega"));

        craftingRecipes.add(new CraftingRecipe(
                "glow_ring", objRing.GLOW_RING,
                "Passive Ring: Warm 175px glow aura in Mines & Night.",
                false, objRing.GLOW_RING, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objCopperBar.objName, 2),
                        new CraftingRecipe.Ingredient(objMineGem.QUARTZ, 2)),
                SkillSystem.MINING, 1, null,
                SkillSystem.MINING, 14, "ring_glow"));

        craftingRecipes.add(new CraftingRecipe(
                "magnet_ring", objRing.MAGNET_RING,
                "Passive Ring: Pulls drops (4.5t) + +15% Mine ore.",
                false, objRing.MAGNET_RING, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objIronBar.objName, 2),
                        new CraftingRecipe.Ingredient(objCoal.objName, 2)),
                SkillSystem.MINING, 2, null,
                SkillSystem.MINING, 16, "ring_magnet"));

        craftingRecipes.add(new CraftingRecipe(
                "ruby_ring", objRing.RUBY_RING,
                "Passive Ring: +2 Attack on melee, bows, spells & skills.",
                false, objRing.RUBY_RING, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objGoldBar.objName, 2),
                        new CraftingRecipe.Ingredient(objMineGem.RUBY, 1)),
                SkillSystem.MINING, 4, null,
                SkillSystem.MINING, 20, "ring_ruby"));

        craftingRecipes.add(new CraftingRecipe(
                "iridium_band", objRing.IRIDIUM_BAND,
                "Legendary Ring: Glow (230px) + Magnet (5t) + +3 Attack!",
                false, objRing.IRIDIUM_BAND, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objGoldBar.objName, 5),
                        new CraftingRecipe.Ingredient(objMineGem.RUBY, 2),
                        new CraftingRecipe.Ingredient(objMineGem.AMETHYST, 2),
                        new CraftingRecipe.Ingredient(objMineGem.FROST_CRYSTAL, 2)),
                SkillSystem.MINING, 8, null,
                SkillSystem.MINING, 35, "ring_iridium"));

        // --- PILLAR 2 ARTISAN MACHINES (appended at indices 16..18, indices 0..15 untouched) ---
        craftingRecipes.add(new CraftingRecipe(
                "keg", objPlaceableItem.KEG,
                "Brews Fruits into 3x Wine, Veggies into 2.25x Juice, Herbs into Ale.",
                false, objPlaceableItem.KEG, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objTimber.objName, 6),
                        new CraftingRecipe.Ingredient(objCopperBar.objName, 1),
                        new CraftingRecipe.Ingredient(objIronBar.objName, 1),
                        new CraftingRecipe.Ingredient(objectclass.objTreeResin.OAK_RESIN, 1)),
                SkillSystem.FARMING, 5, null,
                SkillSystem.FARMING, 22, "keg"));

        craftingRecipes.add(new CraftingRecipe(
                "tapper", objPlaceableItem.TAPPER,
                "Mounts on any mature Tree to harvest Oak Resin or Pine Tar every 3 days.",
                false, objPlaceableItem.TAPPER, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objTimber.objName, 8),
                        new CraftingRecipe.Ingredient(objCopperBar.objName, 2)),
                SkillSystem.FORAGING, 2, null,
                SkillSystem.FORAGING, 14, "tapper"));

        craftingRecipes.add(new CraftingRecipe(
                "seed_maker", objPlaceableItem.SEED_MAKER,
                "Extracts 1-3 matching Seed packets from any harvested crop.",
                false, objPlaceableItem.SEED_MAKER, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objTimber.objName, 6),
                        new CraftingRecipe.Ingredient(objCoal.objName, 4),
                        new CraftingRecipe.Ingredient(objGoldBar.objName, 1)),
                SkillSystem.FARMING, 4, null,
                SkillSystem.FARMING, 18, "seed_maker"));

        // --- PILLAR 3 RANCH ARTISAN MACHINES (appended at indices 19..20) ---
        craftingRecipes.add(new CraftingRecipe(
                "mayo_machine", objPlaceableItem.MAYO_MACHINE,
                "Turns Egg -> Mayonnaise (190g) or Large Egg -> Gold Mayonnaise (285g)!",
                false, objPlaceableItem.MAYO_MACHINE, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objTimber.objName, 4),
                        new CraftingRecipe.Ingredient(objLooseStone.objName, 4),
                        new CraftingRecipe.Ingredient(objCopperBar.objName, 1)),
                SkillSystem.FARMING, 2, null,
                SkillSystem.FARMING, 14, "mayo_machine"));

        craftingRecipes.add(new CraftingRecipe(
                "cheese_press", objPlaceableItem.CHEESE_PRESS,
                "Presses Milk -> Cheese (230g) or Large Milk -> Gold Cheese (345g)!",
                false, objPlaceableItem.CHEESE_PRESS, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objTimber.objName, 6),
                        new CraftingRecipe.Ingredient(objectclass.objHardwood.objName, 2),
                        new CraftingRecipe.Ingredient(objCopperBar.objName, 1)),
                SkillSystem.FARMING, 4, null,
                SkillSystem.FARMING, 18, "cheese_press"));

        // --- PILLAR 4 FISHING BAIT, TACKLES & CRAB POT (appended at indices 21..27) ---
        craftingRecipes.add(new CraftingRecipe(
                "bait_basic", objectclass.objBaitTackle.BAIT,
                "Attaches to Fiberglass/Iridium Rod (-50% bite wait) or baits Crab Pots!",
                false, objectclass.objBaitTackle.BAIT, 5,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objSap.objName, 1),
                        new CraftingRecipe.Ingredient(objWildBerry.objName, 1)),
                SkillSystem.FISHING, 1, null,
                SkillSystem.FISHING, 6, "bait_basic"));

        craftingRecipes.add(new CraftingRecipe(
                "bait_wild", objectclass.objBaitTackle.WILD_BAIT,
                "-60% bite wait & 20% chance to hook DOUBLE fish on a single cast!",
                false, objectclass.objBaitTackle.WILD_BAIT, 5,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objSap.objName, 2),
                        new CraftingRecipe.Ingredient(objForestMushroom.objName, 1),
                        new CraftingRecipe.Ingredient(objWildBerry.objName, 1)),
                SkillSystem.FISHING, 2, null,
                SkillSystem.FISHING, 10, "bait_wild"));

        craftingRecipes.add(new CraftingRecipe(
                "tackle_trap_bobber", objectclass.objBaitTackle.TRAP_BOBBER,
                "Iridium Rod Tackle (20 uses): slows fish escape drain by 33%!",
                false, objectclass.objBaitTackle.TRAP_BOBBER, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objCopperBar.objName, 1),
                        new CraftingRecipe.Ingredient(objSap.objName, 2)),
                SkillSystem.FISHING, 3, null,
                SkillSystem.FISHING, 14, "tackle_trap_bobber"));

        craftingRecipes.add(new CraftingRecipe(
                "tackle_cork_bobber", objectclass.objBaitTackle.CORK_BOBBER,
                "Iridium Rod Tackle (20 uses): adds +24px height to green catch bar!",
                false, objectclass.objBaitTackle.CORK_BOBBER, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objTimber.objName, 2),
                        new CraftingRecipe.Ingredient(objectclass.objHardwood.objName, 1),
                        new CraftingRecipe.Ingredient(objSap.objName, 1)),
                SkillSystem.FISHING, 3, null,
                SkillSystem.FISHING, 14, "tackle_cork_bobber"));

        craftingRecipes.add(new CraftingRecipe(
                "tackle_spinner", objectclass.objBaitTackle.SPINNER,
                "Iridium Rod Tackle (20 uses): cuts bite waiting time by 25%!",
                false, objectclass.objBaitTackle.SPINNER, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objIronBar.objName, 2)),
                SkillSystem.FISHING, 2, null,
                SkillSystem.FISHING, 12, "tackle_spinner"));

        craftingRecipes.add(new CraftingRecipe(
                "tackle_treasure", objectclass.objBaitTackle.TREASURE_HUNTER,
                "Iridium Rod Tackle (20 uses): +25% treasure & pauses drain on chests!",
                false, objectclass.objBaitTackle.TREASURE_HUNTER, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objGoldBar.objName, 2)),
                SkillSystem.FISHING, 4, null,
                SkillSystem.FISHING, 18, "tackle_treasure"));

        craftingRecipes.add(new CraftingRecipe(
                "crab_pot", objPlaceableItem.CRAB_POT,
                "Place on ocean or pond water & bait to catch shellfish overnight!",
                false, objPlaceableItem.CRAB_POT, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objTimber.objName, 4),
                        new CraftingRecipe.Ingredient(objIronBar.objName, 2)),
                SkillSystem.FISHING, 2, null,
                SkillSystem.FISHING, 12, "crab_pot"));

        // --- COOKING TAB ---
        cookingRecipes.add(new CraftingRecipe(
                "travel_ration", "Travel Ration",
                "Expedition pack: +6 HP & +75 Energy.",
                true, objTravelRation.objName, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objSunturnip.objName, 1),
                        new CraftingRecipe.Ingredient(objWildBerry.objName, 1)),
                -1, 0, null,
                SkillSystem.FARMING, 6, "travel_ration"));

        cookingRecipes.add(new CraftingRecipe(
                "sunturnip_soup", objCookedMeal.SUNTURNIP_SOUP,
                "+4 HP, +65 EN | Buff 30s: +2 SPD, +20 Max EN.",
                true, objCookedMeal.SUNTURNIP_SOUP, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objSunturnip.objName, 1),
                        new CraftingRecipe.Ingredient(objIslandHerb.objName, 1)),
                -1, 0, null,
                SkillSystem.FARMING, 8, "meal_soup"));

        cookingRecipes.add(new CraftingRecipe(
                "dewberry_tart", objCookedMeal.DEWBERRY_TART,
                "+5 HP, +75 EN | Buff 30s: +2 ATK, +2 Fishing.",
                true, objCookedMeal.DEWBERRY_TART, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objDewberry.objName, 1),
                        new CraftingRecipe.Ingredient(objWildBerry.objName, 1)),
                -1, 0, null,
                SkillSystem.FARMING, 10, "meal_tart"));

        cookingRecipes.add(new CraftingRecipe(
                "miner_stew", objCookedMeal.MINER_STEW,
                "+6 HP, +90 EN | Buff 40s: +2 DEF, +2 Mining, +25 Max EN.",
                true, objCookedMeal.MINER_STEW, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objForestMushroom.objName, 1),
                        new CraftingRecipe.Ingredient(objSunturnip.objName, 1),
                        new CraftingRecipe.Ingredient(objIslandHerb.objName, 1)),
                SkillSystem.FORAGING, 1, "foraging",
                SkillSystem.FORAGING, 12, "meal_stew"));

        cookingRecipes.add(new CraftingRecipe(
                "golden_feast", objCookedMeal.GOLDEN_FEAST,
                "+8 HP, +120 EN | Buff 50s: +2 SPD, +3 ATK, +2 DEF, +30 Max EN.",
                true, objCookedMeal.GOLDEN_FEAST, 1,
                Arrays.asList(
                        new CraftingRecipe.Ingredient(objGoldenMelon.objName, 1),
                        new CraftingRecipe.Ingredient(objDewberry.objName, 1),
                        new CraftingRecipe.Ingredient(objForestMushroom.objName, 1)),
                SkillSystem.FARMING, 2, null,
                SkillSystem.FARMING, 16, "meal_feast"));
    }

    public List<CraftingRecipe> getRecipesForTab(int tab) {
        return Collections.unmodifiableList(tab == 1 ? cookingRecipes : craftingRecipes);
    }

    public CraftingRecipe findById(String id) {
        for (CraftingRecipe r : craftingRecipes) {
            if (r.id.equals(id)) return r;
        }
        for (CraftingRecipe r : cookingRecipes) {
            if (r.id.equals(id)) return r;
        }
        return null;
    }

    /** Counts items matching baseName, including quality variants like "Sunturnip [Silver]". */
    public static int countMatching(Player player, String baseName) {
        if (player == null || baseName == null) return 0;
        int total = 0;
        for (Entity e : player.inventory) {
            if (matchesBaseName(e, baseName)) {
                total += e.stackable ? Math.max(1, e.amount) : 1;
            }
        }
        return total;
    }

    private static boolean matchesBaseName(Entity e, String baseName) {
        if (e == null || e.name == null) return false;
        return e.name.equals(baseName) || e.name.startsWith(baseName + " [");
    }

    /** Consumes exact count of matching items (normal quality first, then silver, then gold). */
    public static boolean consumeMatching(Player player, String baseName, int qty) {
        if (qty <= 0) return true;
        if (countMatching(player, baseName) < qty) return false;
        int remaining = qty;
        for (int qTier = 0; qTier <= 2 && remaining > 0; qTier++) {
            String target = baseName + Entity.qualitySuffixFor(qTier);
            for (int i = 0; i < player.inventory.size() && remaining > 0; i++) {
                Entity e = player.inventory.get(i);
                if (e != null && target.equals(e.name)) {
                    if (e.stackable) {
                        int take = Math.min(e.amount, remaining);
                        e.amount -= take;
                        remaining -= take;
                        if (e.amount <= 0) {
                            player.inventory.remove(i);
                            i--;
                        }
                    } else {
                        player.inventory.remove(i);
                        remaining--;
                        i--;
                    }
                }
            }
        }
        return remaining == 0;
    }

    public boolean hasIngredients(Player player, CraftingRecipe recipe) {
        if (player == null || recipe == null) return false;
        for (CraftingRecipe.Ingredient ing : recipe.ingredients) {
            if (countMatching(player, ing.itemName) < ing.qty) {
                return false;
            }
        }
        return true;
    }

    public boolean canCraft(Player player, CraftingRecipe recipe) {
        if (player == null || recipe == null) return false;
        if (!recipe.isUnlocked(player)) return false;
        if (!hasIngredients(player, recipe)) return false;
        return hasInventoryRoom(player, recipe);
    }

    private boolean hasInventoryRoom(Player player, CraftingRecipe recipe) {
        if (player.inventory.size() < player.maxinventorySize) return true;
        Entity probe = gp.eGenerator.getObject(recipe.outputItemName);
        if (probe != null && probe.stackable && player.searchItemInInventory(probe.name) != 999) {
            return true;
        }
        // Check if consuming exact ingredients frees at least one inventory slot
        for (CraftingRecipe.Ingredient ing : recipe.ingredients) {
            if (countMatching(player, ing.itemName) == ing.qty) {
                return true;
            }
        }
        return false;
    }

    /** Attempts to craft or cook the given recipe. Never partially consumes ingredients on failure. */
    public boolean craft(Player player, CraftingRecipe recipe) {
        if (player == null || recipe == null) return false;
        if (!recipe.isUnlocked(player)) {
            gp.ui.addMessage("Locked: requires " + recipe.unlockRequirementText() + ".", new Color(255, 168, 108));
            return false;
        }
        if (!hasIngredients(player, recipe)) {
            gp.ui.addMessage("Missing ingredients for " + recipe.displayName + ".", new Color(255, 168, 108));
            return false;
        }
        if (!hasInventoryRoom(player, recipe)) {
            gp.ui.addMessage("Backpack full! Free a slot before crafting " + recipe.displayName + ".",
                    new Color(255, 168, 108));
            return false;
        }

        Entity out = gp.eGenerator.getObject(recipe.outputItemName);
        if (out == null) return false;
        out.amount = recipe.outputQty;

        for (CraftingRecipe.Ingredient ing : recipe.ingredients) {
            consumeMatching(player, ing.itemName, ing.qty);
        }
        if (out.stackable) {
            player.canObtainItem(out);
        } else {
            for (int n = 0; n < recipe.outputQty; n++) {
                player.canObtainItem(n == 0 ? out : gp.eGenerator.getObject(recipe.outputItemName));
            }
        }

        if (recipe.xpReward > 0) {
            player.gainSkillXp(recipe.xpSkill, recipe.xpReward);
        }
        if (recipe.isCooking) {
            player.fieldJournal.recordMealCooked();
        } else {
            player.fieldJournal.recordItemCrafted();
        }
        gp.playSE(14);
        String verb = recipe.isCooking ? "Cooked " : "Crafted ";
        String qtySuffix = recipe.outputQty > 1 ? " x" + recipe.outputQty : "";
        gp.ui.addMessage(verb + recipe.displayName + qtySuffix + "!",
                recipe.isCooking ? new Color(165, 250, 165) : new Color(255, 224, 110));
        return true;
    }
}
