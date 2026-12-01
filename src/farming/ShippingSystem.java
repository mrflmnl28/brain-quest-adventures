package farming;

import entity.Entity;
import java.util.ArrayList;
import java.util.List;

/**
 * Overnight Shipping Bin ledger modeled on StardewValley.Buildings.ShippingBin
 * (REA ref: ev_11723797... shipItem, showShipment).
 */
public class ShippingSystem {
    public static class ShippedEntry {
        public final String itemName;
        public final String category;
        public final int quantity;
        public final int unitPrice;

        public ShippedEntry(String itemName, String category, int quantity, int unitPrice) {
            this.itemName = itemName;
            this.category = category;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        public int totalGold() {
            return quantity * unitPrice;
        }
    }

    public static class DaySummary {
        public final int dayCompleted;
        public final int farmingGold;
        public final int foragingGold;
        public final int fishingGold;
        public final int miningGold;
        public final int artisanGold;
        public final int otherGold;
        public final int totalGold;
        public final int itemsShipped;

        public DaySummary(int dayCompleted, int farmingGold, int foragingGold, int otherGold, int itemsShipped) {
            this(dayCompleted, farmingGold, foragingGold, 0, 0, 0, otherGold, itemsShipped);
        }

        public DaySummary(int dayCompleted, int farmingGold, int foragingGold, int artisanGold, int otherGold, int itemsShipped) {
            this(dayCompleted, farmingGold, foragingGold, 0, 0, artisanGold, otherGold, itemsShipped);
        }

        public DaySummary(int dayCompleted, int farmingGold, int foragingGold, int fishingGold, int artisanGold, int otherGold, int itemsShipped) {
            this(dayCompleted, farmingGold, foragingGold, fishingGold, 0, artisanGold, otherGold, itemsShipped);
        }

        public DaySummary(int dayCompleted, int farmingGold, int foragingGold, int fishingGold, int miningGold, int artisanGold, int otherGold, int itemsShipped) {
            this.dayCompleted = dayCompleted;
            this.farmingGold = farmingGold;
            this.foragingGold = foragingGold;
            this.fishingGold = fishingGold;
            this.miningGold = miningGold;
            this.artisanGold = artisanGold;
            this.otherGold = otherGold;
            this.totalGold = farmingGold + foragingGold + fishingGold + miningGold + artisanGold + otherGold;
            this.itemsShipped = itemsShipped;
        }
    }

    private final List<ShippedEntry> queue = new ArrayList<>();
    public DaySummary lastSummary = null;
    public int summaryDisplayTicks = 0;

    public void reset() {
        queue.clear();
        lastSummary = null;
        summaryDisplayTicks = 0;
    }

    public boolean canShip(Entity item) {
        if (item == null || item.price <= 0) return false;
        // Tools, weapons, shields, lights, and quest keys/tickets are protected from accidental shipping.
        if (item.isEquippableToolOrWeapon() || item.type == item.type_shield || item.type == item.type_light) {
            return false;
        }
        String lower = item.name == null ? "" : item.name.toLowerCase();
        if (lower.contains("key") || lower.contains("ticket") || lower.contains("boots")) {
            return false;
        }
        return true;
    }

    public int shipItem(Entity item, int quantity) {
        return shipItem(item, quantity, null);
    }

    public int shipItem(Entity item, int quantity, systems.ProfessionSystem prof) {
        if (!canShip(item) || quantity <= 0) return 0;
        int unitPrice = applyProfessionPriceBonus(item, item.sellPrice(), prof);
        String cat = classifyCategory(item);
        queue.add(new ShippedEntry(item.name, cat, quantity, unitPrice));
        return unitPrice * quantity;
    }

    public static int applyProfessionPriceBonus(Entity item, int baseSellPrice, systems.ProfessionSystem prof) {
        if (item == null || prof == null || baseSellPrice <= 0) return baseSellPrice;
        String n = item.name == null ? "" : item.name;
        double mult = 1.0;
        if (objectclass.objArtisanPreserve.isArtisanPreserveName(n)
                || objectclass.objArtisanDrink.isArtisanDrinkName(n)
                || objectclass.objAnimalProduct.isAnimalArtisanName(n)) {
            if (prof.has("artisan")) mult = Math.max(mult, 1.40);
        } else if (objectclass.objAnimalProduct.isAnimalProductName(n)) {
            if (prof.has("rancher")) mult = Math.max(mult, 1.20);
        } else if (CropDefinition.isCropName(n)
                || n.startsWith("Sunturnip") || n.startsWith("Dewberry") || n.startsWith("Golden Melon")) {
            if (prof.has("tiller")) mult = Math.max(mult, 1.10);
        } else if (fishing.FishDefinition.isFishName(n)) {
            if (prof.has("angler")) mult = Math.max(mult, 1.50);
            else if (prof.has("fisher")) mult = Math.max(mult, 1.25);
        } else if (objectclass.objShellfish.isShellfishName(n) && !objectclass.objShellfish.DRIFTWOOD.equals(n)) {
            if (prof.has("angler")) mult = Math.max(mult, 1.50);
            else if (prof.has("fisher") || prof.has("trapper")) mult = Math.max(mult, 1.25);
        } else if (objectclass.objTreeResin.isResinName(n)) {
            if (prof.has("tapper")) mult = Math.max(mult, 1.25);
        } else if (n.endsWith(" Bar")) {
            if (prof.has("blacksmith")) mult = Math.max(mult, 1.50);
        } else if (objectclass.objMineGem.isMineGemOrOre(n) && !n.endsWith(" Ore")) {
            if (prof.has("gemologist")) mult = Math.max(mult, 1.30);
        }
        return (int) Math.round(baseSellPrice * mult);
    }

    public int getQueuedCount() {
        int total = 0;
        for (ShippedEntry e : queue) total += e.quantity;
        return total;
    }

    public int getQueuedValue() {
        int total = 0;
        for (ShippedEntry e : queue) total += e.totalGold();
        return total;
    }

    /** Settles all queued shipped items overnight and returns the summary. */
    public DaySummary settleOvernight(int completedDay) {
        int farm = 0, forage = 0, fish = 0, mining = 0, artisan = 0, other = 0, count = 0;
        for (ShippedEntry e : queue) {
            count += e.quantity;
            switch (e.category) {
                case "Farming": farm += e.totalGold(); break;
                case "Foraging": forage += e.totalGold(); break;
                case "Fishing": fish += e.totalGold(); break;
                case "Mining": mining += e.totalGold(); break;
                case "Artisan": artisan += e.totalGold(); break;
                default: other += e.totalGold(); break;
            }
        }
        queue.clear();
        lastSummary = new DaySummary(completedDay, farm, forage, fish, mining, artisan, other, count);
        if (lastSummary.totalGold > 0) {
            summaryDisplayTicks = 300; // 5 seconds banner/overlay
        }
        return lastSummary;
    }

    public static String classifyCategory(Entity item) {
        String n = item.name == null ? "" : item.name;
        if (fishing.FishDefinition.isFishName(n) || objectclass.objShellfish.isShellfishName(n)) {
            return "Fishing";
        }
        if (objectclass.objMineGem.isMineGemOrOre(n)) {
            return "Mining";
        }
        if (objectclass.objArtisanPreserve.isArtisanPreserveName(n)
                || objectclass.objArtisanDrink.isArtisanDrinkName(n)
                || objectclass.objAnimalProduct.isAnimalArtisanName(n)
                || objectclass.objCookedMeal.isCookedMealName(n)) {
            return "Artisan";
        }
        if (CropDefinition.isCropName(n)
                || objectclass.objAnimalProduct.isAnimalProductName(n)
                || n.startsWith("Sunturnip") || n.startsWith("Dewberry") || n.startsWith("Golden Melon")) {
            return "Farming";
        }
        String baseName = CropDefinition.stripQuality(n);
        if (objectclass.objTreeResin.isResinName(n)
                || baseName.equals("Wild Berry") || baseName.equals("Forest Mushroom") || baseName.equals("Island Herb")
                || n.equals("Timber") || n.equals("Hardwood") || n.equals("Sap") || n.equals("Clay Shard")) {
            return "Foraging";
        }
        return "Other";
    }

    public String serializeQueue() {
        StringBuilder sb = new StringBuilder();
        for (ShippedEntry e : queue) {
            if (sb.length() > 0) sb.append(';');
            sb.append(e.itemName.replace(';', ' ').replace('|', ' '))
                    .append('|').append(e.category)
                    .append('|').append(e.quantity)
                    .append('|').append(e.unitPrice);
        }
        return sb.toString();
    }

    public void deserializeQueue(String data) {
        queue.clear();
        if (data == null || data.isBlank()) return;
        for (String row : data.split(";")) {
            String[] p = row.split("\\|");
            if (p.length >= 4) {
                try {
                    queue.add(new ShippedEntry(p[0], p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3])));
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }
}
