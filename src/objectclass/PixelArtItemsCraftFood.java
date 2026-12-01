package objectclass;

import static objectclass.PixelCanvas48.*;

/**
 * Native 48x48 pixel-art painters for placeable machines/structures, artisan preserves,
 * cooked meals, fishing gear, geodes, and all fish species (23 items + campfire_alt).
 */
final class PixelArtItemsCraftFood {
    private PixelArtItemsCraftFood() {}

    static PixelCanvas48 render(String key) {
        switch (key) {
            case "storage_chest": return storageChest();
            case "furnace": return furnace();
            case "preserve_jar": return preserveJar();
            case "sprinkler_basic": return sprinkler(IRON, COPPER, false);
            case "sprinkler_quality": return sprinkler(GOLD, BLUE, true);
            case "campfire": return campfire(false);
            case "campfire_alt": return campfire(true);
            case "scarecrow": return scarecrow();

            case "preserve_gold": return artisanPreserve(GOLD, RED);
            case "preserve_blue": return artisanPreserve(BLUE, RED);
            case "preserve_red": return artisanPreserve(BERRY, GOLD);
            case "preserve_green": return artisanPreserve(LEAF, ORANGE);

            case "meal_soup": return mealBowl(WOOD, GOLD, LEAF);
            case "meal_stew": return mealBowl(STONE, CLAY, GOLD);
            case "meal_tart": return mealTart();
            case "meal_feast": return mealFeast();

            case "fishing_rod": return fishingRod();
            case "geode": return geode();
            case "fish_gold": return fish(GOLD, 0);
            case "fish_silver": return fish(IRON, 1);
            case "fish_blue": return fish(BLUE, 2);
            case "fish_green": return fish(LEAF, 3);
            case "fish_purple": return fish(PURPLE, 4);
            case "fish_catfish": return catfish();
            case "fish_snapper": return fish(RED, 0);
            case "fish_tuna": return oceanTuna();
            case "fish_puffer": return pufferfish();
            case "fish_seabass": return fish(TEAL, 2);
            default: return null;
        }
    }

    // ---- Sturdy Oak Storage Chest with iron straps, rivets & brass keyhole clasp ----
    private static PixelCanvas48 storageChest() {
        PixelCanvas48 c = create();
        // Lower oak box
        c.shadeCylinderV(8, 22, 32, 18, WOOD, true);
        // Horizontal plank seams
        c.hline(8, 39, 28, WOOD[4]);
        c.hline(8, 39, 34, WOOD[4]);
        c.hline(8, 39, 29, WOOD[1]);
        c.hline(8, 39, 35, WOOD[1]);
        // Arched domed oak lid
        for (int y = 10; y <= 22; y++) {
            double t = (y - 10.0) / 12.0;
            int inset = (int) Math.round(3.0 * Math.pow(1.0 - t, 1.5));
            for (int x = 8 + inset; x <= 39 - inset; x++) {
                double nx = (x - 24.0) / 16.0;
                double lit = 0.62 - 0.30 * nx - 0.25 * t;
                c.set(x, y, quantize(lit, WOOD, x, y, true));
            }
        }
        // Dark seam between lid and base
        c.hline(8, 39, 22, INK);
        c.hline(8, 39, 23, WOOD[4]);

        // Forged iron vertical corner & strap bands
        for (int bx : new int[]{8, 13, 32, 37}) {
            int w = (bx == 8 || bx == 37) ? 3 : 3;
            for (int y = 11; y <= 39; y++) {
                if (c.isOpaque(bx, y)) {
                    c.set(bx, y, IRON[2]);
                    c.set(bx + 1, y, bx < 24 ? IRON[1] : IRON[3]);
                    c.set(bx + 2, y, IRON[4]);
                }
            }
        }
        // Iron rivets
        for (int rx : new int[]{14, 33}) {
            for (int ry : new int[]{14, 19, 26, 36}) {
                c.set(rx, ry, WHITE);
                c.set(rx, ry + 1, IRON[4]);
            }
        }
        // Gleaming brass/gold lock plate & clasp
        PixelCanvas48 lock = create();
        lock.shadeCylinderV(20, 19, 8, 10, GOLD, false);
        lock.fillCircle(24, 24, 1.4, INK);
        lock.vline(24, 25, 27, INK);
        lock.set(21, 20, WHITE);
        lock.outline4(INK);
        c.outline4(INK);
        c.blit(lock);
        return c;
    }

    // ---- Stonework Smelting Furnace with chimney flue & blazing coals ----
    private static PixelCanvas48 furnace() {
        PixelCanvas48 c = create();
        // Tapered stone chimney on top
        c.shadeCylinderV(17, 6, 14, 10, STONE, true);
        c.fillRect(15, 6, 18, 3, STONE[1]);
        c.hline(15, 32, 6, STONE[0]);
        c.hline(15, 32, 8, STONE[4]);

        // Main squat furnace masonry body
        c.shadePoly(new int[]{12, 36, 40, 8}, new int[]{15, 15, 41, 41}, STONE, -0.7, -0.7, true);
        // Brick mortar lines
        for (int y = 20; y <= 38; y += 5) {
            for (int x = 9; x <= 39; x++) {
                if (c.isOpaque(x, y)) c.set(x, y, STONE[4]);
            }
            int shift = (y % 10 == 0) ? 0 : 4;
            for (int x = 12 + shift; x <= 36; x += 8) {
                for (int yy = y; yy < Math.min(41, y + 5); yy++) {
                    if (c.isOpaque(x, yy)) c.set(x, yy, STONE[4]);
                }
            }
        }

        // Arched firebox opening with roaring flame & glowing coals
        PixelCanvas48 fire = create();
        fire.fillRoundRect(16, 22, 16, 16, 6, OBSIDIAN[4]);
        // Glowing orange-gold fire interior
        fire.shadeEllipsoid(24, 33, 6.5, 5.5, RED, false);
        fire.shadeEllipsoid(24, 32, 5.0, 5.0, ORANGE, false);
        fire.fillPoly(new int[]{24, 19, 24, 29}, new int[]{24, 34, 36, 34}, GOLD[1]);
        fire.fillPoly(new int[]{24, 21, 24, 27}, new int[]{27, 34, 35, 34}, GOLD[0]);
        fire.fillCircle(24, 32, 2.0, WHITE);
        // Iron grate bars across firebox
        fire.vline(20, 24, 37, COAL[3]);
        fire.vline(24, 23, 37, COAL[3]);
        fire.vline(28, 24, 37, COAL[3]);
        fire.hline(16, 31, 37, COAL[2]);
        fire.outline4(INK);
        c.blit(fire);

        // Clean flat chimney cap rim
        c.hline(17, 30, 5, STONE[3]);
        c.outline4(INK);
        return c;
    }

    // ---- Coopered Wooden Preserve Barrel/Jar with riveted iron hoops & knob lid ----
    private static PixelCanvas48 preserveJar() {
        PixelCanvas48 c = create();
        // Bulging coopered wooden barrel staves
        for (int y = 14; y <= 40; y++) {
            double t = (y - 14.0) / 26.0;
            double bulge = Math.sin(t * Math.PI);
            double halfW = 12.0 + 3.2 * bulge;
            for (int x = (int) Math.round(24 - halfW); x <= (int) Math.round(24 + halfW); x++) {
                double nx = (x - 24.0) / halfW;
                double nz = Math.sqrt(Math.max(0.0, 1.0 - Math.min(1.0, nx * nx)));
                double lit = 0.42 + 0.50 * (-0.68 * nx + 0.65 * nz) - 0.14 * t;
                int col = quantize(lit, WOOD, x, y, true);
                // Vertical wood stave joints
                if (Math.abs(x - 16) == 0 || Math.abs(x - 21) == 0 || Math.abs(x - 27) == 0 || Math.abs(x - 32) == 0) {
                    col = WOOD[4];
                }
                c.set(x, y, col);
            }
        }
        // Two heavy forged iron barrel hoops with rivets
        for (int hy : new int[]{19, 32}) {
            for (int y = hy; y < hy + 4; y++) {
                for (int x = 8; x <= 40; x++) {
                    if (c.isOpaque(x, y)) {
                        double nx = (x - 24.0) / 15.0;
                        double lit = (y == hy) ? 0.80 - 0.3 * nx : (y == hy + 3 ? 0.18 : 0.52 - 0.35 * nx);
                        c.set(x, y, quantize(lit, IRON, x, y, false));
                    }
                }
            }
            for (int rx : new int[]{14, 24, 34}) {
                c.set(rx, hy + 1, WHITE);
                c.set(rx, hy + 2, IRON[4]);
            }
        }
        // Domed wooden press lid & turned knob handle
        PixelCanvas48 lid = create();
        lid.shadeEllipsoid(24, 13, 13.5, 4.0, WOOD, false);
        lid.shadeCylinderV(21, 7, 6, 5, HARDWOOD, false);
        lid.shadeEllipsoid(24, 7, 4.0, 2.2, WOOD, false);
        lid.set(22, 6, WHITE);
        lid.outline4(INK);
        c.outline4(INK);
        c.blit(lid);
        return c;
    }

    // ---- Garden Sprinkler (Basic iron/copper or Quality gold/sapphire) with mist jets ----
    private static PixelCanvas48 sprinkler(int[] bodyRamp, int[] coreRamp, boolean quality) {
        PixelCanvas48 c = create();
        // 4 radiating pipes/nozzles
        PixelCanvas48 pipes = create();
        pipes.shadeCylinderH(6, 21, 36, 6, bodyRamp, false);
        pipes.shadeCylinderV(21, 6, 6, 36, bodyRamp, false);
        // Flared nozzle tips
        pipes.shadeCylinderV(5, 20, 4, 8, coreRamp, false);
        pipes.shadeCylinderV(39, 20, 4, 8, coreRamp, false);
        pipes.shadeCylinderH(20, 5, 8, 4, coreRamp, false);
        pipes.shadeCylinderH(20, 39, 8, 4, coreRamp, false);
        if (quality) {
            // Diagonal secondary mini-nozzles for Quality Sprinkler!
            pipes.shadeCapsule(11, 11, 37, 37, 2.4, bodyRamp, false);
            pipes.shadeCapsule(37, 11, 11, 37, 2.4, bodyRamp, false);
        }
        pipes.outline4(INK);
        c.blit(pipes);

        // Central octagonal/round pressure hub with glowing aqua core
        PixelCanvas48 hub = create();
        hub.shadeEllipsoid(24, 24, 9.5, 9.5, bodyRamp, true);
        hub.shadeEllipsoid(24, 24, 5.5, 5.5, coreRamp, false);
        hub.fillCircle(22, 22, 1.8, WHITE);
        hub.outline4(INK);
        c.blit(hub);

        // Sparkling aqua mist droplets at nozzle mouths
        int[][] mist = {{3, 24}, {44, 24}, {24, 3}, {24, 44}};
        for (int[] m : mist) {
            c.fillCircle(m[0], m[1], 1.5, ICE[1]);
            c.set(m[0], m[1], WHITE);
        }
        if (quality) {
            c.sparkle(10, 10, 2, ICE[0]);
            c.sparkle(38, 38, 2, ICE[0]);
        }
        return c;
    }

    // ---- Cozy Campfire: river-stone ring, crossed charred logs & dancing multi-layer flame ----
    private static PixelCanvas48 campfire(boolean altFrame) {
        PixelCanvas48 c = create();
        // Back river stones
        PixelCanvas48 backStones = create();
        int[][] bStones = {{13, 30, 5}, {24, 28, 5}, {35, 30, 5}};
        for (int[] s : bStones) backStones.shadeEllipsoid(s[0], s[1], s[2], 3.5, STONE, false);
        backStones.outline4(INK);
        c.blit(backStones);

        // Crossed firewood logs
        PixelCanvas48 logs = create();
        logs.shadeCapsule(10, 36, 36, 29, 3.0, HARDWOOD, false);
        logs.shadeCapsule(38, 36, 12, 29, 3.0, WOOD, false);
        logs.outline4(INK);
        c.blit(logs);

        // Lively multi-layered dancing flame
        PixelCanvas48 flame = create();
        int sway = altFrame ? 3 : -2;
        // Outer crimson-red tongue
        int[] rx = {14, 12, 17 + sway, 24 + sway, 31 + sway, 36, 34, 24};
        int[] ry = {32, 24, 15, 7, 15, 24, 32, 35};
        flame.shadePoly(rx, ry, RED, -0.3, -0.8, false);
        // Secondary side flame flick
        flame.fillPoly(new int[]{13, 10 - sway / 2, 18}, new int[]{28, 17, 25}, RED[2]);
        flame.fillPoly(new int[]{35, 38 - sway / 2, 30}, new int[]{28, 18, 25}, ORANGE[2]);
        // Mid orange flame body
        int[] ox = {17, 16, 24 + sway, 32, 31, 24};
        int[] oy = {32, 25, 11, 25, 32, 34};
        flame.shadePoly(ox, oy, ORANGE, -0.3, -0.8, false);
        // Hot golden-yellow inner tongue
        int[] yx = {19, 20, 24 + sway / 2, 28, 29, 24};
        int[] yy = {32, 26, 17, 26, 32, 34};
        flame.fillPoly(yx, yy, GOLD[1]);
        // White-hot core
        flame.shadeEllipsoid(24, 29, 3.5, 4.5, new int[]{WHITE, WHITE, GOLD[0], GOLD[1], ORANGE[1]}, false);
        flame.outline4(INK);
        c.blit(flame);

        // Front river stones framing the base
        PixelCanvas48 frontStones = create();
        int[][] fStones = {{10, 36, 5}, {18, 39, 5}, {29, 39, 5}, {38, 36, 5}};
        for (int[] s : fStones) frontStones.shadeEllipsoid(s[0], s[1], s[2], 3.5, STONE, false);
        frontStones.outline4(INK);
        c.blit(frontStones);

        // Rising embers
        c.set(17 - sway, 9, GOLD[0]);
        c.set(31 + sway, 11, ORANGE[1]);
        c.set(26 - sway, 5, WHITE);
        return c;
    }

    // ---- Charming Farm Scarecrow on post: straw hat, burlap button-eye head, patched coat ----
    private static PixelCanvas48 scarecrow() {
        PixelCanvas48 c = create();
        // Wooden cross-post
        PixelCanvas48 post = create();
        post.shadeCylinderV(22, 26, 4, 17, WOOD, false);
        post.shadeCylinderH(7, 22, 34, 4, WOOD, false);
        // Straw tufts bursting from sleeve cuffs
        for (int dy = -2; dy <= 2; dy++) {
            post.line(8, 24 + dy, 4, 23 + dy * 2, GOLD[1]);
            post.line(40, 24 + dy, 44, 23 + dy * 2, GOLD[1]);
        }
        post.outline4(INK);
        c.blit(post);

        // Patched blue denim tunic/coat
        PixelCanvas48 coat = create();
        coat.shadePoly(new int[]{15, 33, 36, 12}, new int[]{21, 21, 35, 35}, BLUE, -0.7, -0.7, true);
        // Sleeves along crossbar
        coat.shadeCylinderH(9, 20, 30, 7, BLUE, false);
        // Stitched terracotta patch on chest
        coat.fillRect(26, 26, 6, 6, CLAY[2]);
        coat.drawRect(26, 26, 6, 6, CREAM[0]);
        // Straw rope belt
        coat.fillRect(14, 30, 20, 3, GOLD[2]);
        coat.hline(14, 33, 30, GOLD[0]);
        // Straw collar tufts
        for (int x = 18; x <= 30; x += 3) {
            coat.line(x, 21, x - 1, 24, GOLD[1]);
        }
        coat.outline4(INK);
        c.blit(coat);

        // Burlap sack head with stitched button eyes & grin
        PixelCanvas48 head = create();
        head.shadeEllipsoid(24, 16, 6.8, 6.2, PARCHMENT, false);
        // Button eyes
        head.fillCircle(21, 16, 1.4, INK);
        head.fillCircle(27, 16, 1.4, INK);
        head.set(21, 15, WHITE);
        head.set(27, 15, WHITE);
        // Stitched smile
        head.hline(21, 27, 19, HARDWOOD[4]);
        head.set(22, 18, HARDWOOD[4]);
        head.set(24, 20, HARDWOOD[4]);
        head.set(26, 18, HARDWOOD[4]);
        head.outline4(INK);
        c.blit(head);

        // Wide conical straw hat with red ribbon band
        PixelCanvas48 hat = create();
        hat.shadeEllipsoid(24, 12, 13.5, 3.2, WOOD, false);
        hat.shadePoly(new int[]{16, 25, 32}, new int[]{11, 4, 11}, WOOD, -0.7, -0.7, false);
        hat.fillRect(17, 10, 14, 2, RED[2]);
        hat.hline(17, 30, 10, RED[1]);
        hat.outline4(INK);
        c.blit(hat);
        return c;
    }

    // ---- Faceted Glass Mason Jar of Artisan Preserve / Jam with cloth lid & twine ----
    private static PixelCanvas48 artisanPreserve(int[] jamRamp, int[] clothRamp) {
        PixelCanvas48 c = create();
        // Rounded glass jar body
        PixelCanvas48 jar = create();
        jar.fillRoundRect(11, 15, 26, 26, 6, GLASS[2]);
        jar.shadeCylinderV(12, 16, 24, 24, GLASS, false);
        // Rich glossy jam filling inside (18..39)
        for (int y = 19; y <= 39; y++) {
            for (int x = 13; x <= 34; x++) {
                if (!insideRoundRect(x, y, 12, 16, 24, 24, 5)) continue;
                double nx = (x - 24.0) / 11.0;
                double ny = (y - 29.0) / 11.0;
                double lit = 0.46 - 0.36 * nx - 0.24 * ny;
                jar.set(x, y, quantize(lit, jamRamp, x, y, true));
            }
        }
        // Jam meniscus surface oval
        jar.fillEllipse(24, 19, 10.5, 2.0, jamRamp[0]);
        // Cream parchment artisan label in center
        jar.fillRoundRect(16, 24, 16, 11, 2, CREAM[0]);
        jar.drawRect(16, 24, 16, 11, PARCHMENT[3]);
        // Mini fruit dot & script lines on label
        jar.fillCircle(24, 28, 2.4, jamRamp[2]);
        jar.set(23, 27, jamRamp[0]);
        jar.hline(19, 29, 32, PARCHMENT[4]);
        // Crisp curved glass highlight reflections along left & right walls
        jar.vline(14, 19, 36, WHITE);
        jar.vline(15, 20, 35, GLASS[0]);
        jar.vline(33, 22, 34, GLASS[1]);
        jar.outline4(INK);
        c.blit(jar);

        // Ruffled gingham cloth topper & twine bow on jar neck
        PixelCanvas48 lid = create();
        lid.shadePoly(new int[]{13, 35, 37, 11}, new int[]{8, 8, 16, 16}, clothRamp, -0.7, -0.7, false);
        // Subtle gingham checker accent on cloth cap
        for (int y = 9; y <= 14; y += 2) {
            for (int x = 13; x <= 34; x += 4) {
                lid.set(x, y, clothRamp[0]);
            }
        }
        // Twine tie around collar
        lid.fillRect(13, 14, 22, 3, CORK[1]);
        lid.hline(13, 34, 16, CORK[4]);
        lid.fillCircle(24, 15, 2.0, CORK[0]);
        lid.outline4(INK);
        c.blit(lid);
        return c;
    }

    // ---- Steaming Bowl of Soup / Stew with chunks & curling steam ----
    private static PixelCanvas48 mealBowl(int[] bowlRamp, int[] brothRamp, int[] garnishRamp) {
        PixelCanvas48 c = create();
        // Carved rounded bowl base
        PixelCanvas48 bowl = create();
        for (int y = 21; y <= 40; y++) {
            double t = (y - 21.0) / 19.0;
            double halfW = 18.0 * Math.pow(Math.max(0.0, 1.0 - t * t * 0.62), 0.72);
            for (int x = (int) Math.round(24 - halfW); x <= (int) Math.round(24 + halfW); x++) {
                double nx = (x - 24.0) / Math.max(1.0, halfW);
                double lit = 0.44 - 0.42 * nx - 0.22 * t;
                bowl.set(x, y, quantize(lit, bowlRamp, x, y, true));
            }
        }
        // Foot ring
        bowl.shadeCylinderV(16, 38, 16, 4, bowlRamp, false);
        // Bowl rim + rich broth ellipse
        bowl.shadeEllipsoid(24, 21, 18.0, 6.2, bowlRamp, false);
        bowl.shadeEllipsoid(24, 21, 15.2, 4.6, brothRamp, true);
        // Chunky vegetables, herbs & glossy broth droplets
        int[][] bits = {{17, 21, 2}, {23, 23, 2}, {29, 20, 2}, {21, 19, 2}, {27, 23, 2}};
        for (int i = 0; i < bits.length; i++) {
            int[] b = bits[i];
            int[] r = (i % 2 == 0) ? garnishRamp : ORANGE;
            bowl.fillEllipse(b[0], b[1], b[2] + 0.5, 1.6, r[1]);
            bowl.set(b[0] - 1, b[1] - 1, r[0]);
        }
        bowl.line(14, 20, 19, 19, WHITE);
        bowl.outline4(INK);
        c.blit(bowl);

        // Wooden spoon handle resting on rim
        PixelCanvas48 spoon = create();
        spoon.shadeCapsule(31, 19, 41, 10, 1.8, WOOD, false);
        spoon.outline4(INK);
        c.blit(spoon);

        // Soft curling pixel-art steam wisps rising above bowl
        for (int sx : new int[]{16, 23, 30}) {
            c.quadCurve(sx, 14, sx - 2, 10, sx + 1, 6, 0.7, CREAM[0]);
            c.set(sx + 1, 5, WHITE);
        }
        return c;
    }

    // ---- Fluted Golden Pastry Berry Tart with lattice glaze & mint garnish ----
    private static PixelCanvas48 mealTart() {
        PixelCanvas48 c = create();
        // Fluted golden-brown crust base in 3/4 view
        PixelCanvas48 tart = create();
        tart.shadeEllipsoid(24, 29, 17.5, 11.5, WOOD, true);
        tart.shadeEllipsoid(24, 24, 18.0, 11.5, WOOD, true);
        // Scalloped crimped crust rim bumps
        for (int i = 0; i < 16; i++) {
            double ang = i * Math.PI * 2 / 16.0;
            int bx = (int) Math.round(24 + Math.cos(ang) * 16.2);
            int by = (int) Math.round(24 + Math.sin(ang) * 9.8);
            tart.fillCircle(bx, by, 2.2, (ang > Math.PI * 0.9 && ang < Math.PI * 1.9) ? WOOD[0] : WOOD[2]);
        }
        // Glossy deep blueberry-berry jam filling
        tart.shadeEllipsoid(24, 23, 13.8, 8.2, BLUE, true);
        // Plump glazed berries nestled in the tart
        int[][] berries = {{17, 22}, {23, 19}, {30, 22}, {21, 26}, {27, 26}, {24, 23}};
        for (int i = 0; i < berries.length; i++) {
            int[] br = (i % 2 == 0) ? BLUE : BERRY;
            tart.shadeEllipsoid(berries[i][0], berries[i][1], 3.0, 2.4, br, false);
            tart.set(berries[i][0] - 1, berries[i][1] - 1, WHITE);
        }
        // Crisp diagonal lattice pastry strips across top
        tart.line(14, 20, 32, 27, WOOD[1]);
        tart.line(16, 18, 34, 25, WOOD[0]);
        tart.line(15, 26, 33, 19, WOOD[1]);
        // Fresh mint leaf garnish on center
        tart.fillEllipse(22, 17, 3.5, 1.8, LEAF[1]);
        tart.fillEllipse(27, 17, 3.2, 1.8, LEAF[2]);
        tart.set(22, 16, LEAF[0]);
        tart.outline4(INK);
        c.blit(tart);
        return c;
    }

    // ---- Grand Silver Banquet Platter Feast ----
    private static PixelCanvas48 mealFeast() {
        PixelCanvas48 c = create();
        // Gleaming oval silver banquet platter
        PixelCanvas48 plate = create();
        plate.shadeEllipsoid(24, 29, 19.5, 11.5, IRON, true);
        plate.shadeEllipsoid(24, 27, 16.0, 8.8, STEEL, false);
        plate.line(10, 26, 17, 21, WHITE);
        plate.outline4(INK);
        c.blit(plate);

        // Fresh herb garnish bed
        for (int x = 11; x <= 37; x += 5) {
            c.shadeEllipsoid(x, 28 + (x % 2), 4.0, 2.5, LEAF, false);
        }
        // Centerpiece golden roasted feast joint / glazed roast
        PixelCanvas48 roast = create();
        roast.shadeEllipsoid(22, 23, 10.5, 7.2, ORANGE, true);
        roast.quadCurve(16, 20, 22, 18, 28, 21, 0.8, HARDWOOD[3]);
        roast.quadCurve(15, 24, 22, 22, 29, 25, 0.8, HARDWOOD[3]);
        roast.fillEllipse(18, 19, 2.5, 1.4, WHITE);
        // Bone tip sticking out right with paper frill
        roast.shadeCapsule(30, 21, 37, 17, 1.8, CREAM, false);
        roast.fillCircle(38, 16, 2.0, WHITE);
        roast.outline4(INK);
        c.blit(roast);

        // Glazed berries & golden turnip medallions on sides
        PixelCanvas48 sides = create();
        sides.shadeEllipsoid(14, 30, 3.4, 2.8, RED, false);
        sides.shadeEllipsoid(19, 32, 3.0, 2.4, GOLD, false);
        sides.shadeEllipsoid(32, 30, 3.2, 2.6, BLUE, false);
        sides.set(13, 29, WHITE);
        sides.set(31, 29, WHITE);
        sides.outline4(INK);
        c.blit(sides);

        c.sparkle(20, 12, 2, GOLD[0]);
        return c;
    }

    // ---- Bamboo Angling Fishing Rod with cork grip, brass reel, taut line & bobber ----
    private static PixelCanvas48 fishingRod() {
        PixelCanvas48 c = create();
        // Slender tapered bamboo/wood angling shaft (bottom-left to top-right)
        PixelCanvas48 rod = create();
        rod.shadeCapsule(7, 40, 23, 22, 2.2, WOOD, false);
        rod.shadeCapsule(23, 22, 38, 7, 1.3, WOOD, false);
        // Cork handle grip at base
        rod.shadeCapsule(7, 40, 14, 32, 2.6, CORK, false);
        // Brass spinning reel mounted above grip
        rod.shadeEllipsoid(18, 34, 4.2, 4.2, GOLD, false);
        rod.fillCircle(18, 34, 1.8, IRON[2]);
        rod.set(17, 33, WHITE);
        // Line guide eyelets along shaft
        for (int[] e : new int[][]{{24, 22}, {30, 16}, {36, 10}}) {
            rod.set(e[0] + 1, e[1] + 1, IRON[0]);
            rod.set(e[0] + 2, e[1] + 2, IRON[3]);
        }
        rod.outline4(INK);
        c.blit(rod);

        // Taut silver fishing line dropping from tip (38, 7) down to bobber (37, 29)
        c.vline(38, 9, 25, IRON[0]);
        c.vline(39, 9, 25, IRON[3]);

        // Classic red-and-white round bobber & curved steel hook
        PixelCanvas48 bobber = create();
        bobber.shadeEllipsoid(38, 30, 4.8, 5.2, RED, false);
        // White bottom half of bobber
        for (int y = 30; y <= 36; y++) {
            for (int x = 33; x <= 43; x++) {
                if (bobber.isOpaque(x, y)) {
                    double nx = (x - 38.0) / 5.0;
                    bobber.set(x, y, nx < 0.1 ? WHITE : IRON[1]);
                }
            }
        }
        bobber.set(36, 27, WHITE);
        // Curved steel fishing hook hanging beneath bobber
        bobber.quadCurve(38, 35, 38, 42, 33, 39, 0.8, IRON[1]);
        bobber.set(33, 38, WHITE);
        bobber.outline4(INK);
        c.blit(bobber);
        return c;
    }

    // ---- Cracked River Geode: irregular rugged rock split open revealing vibrant crystal cavity ----
    private static PixelCanvas48 geode() {
        PixelCanvas48 c = create();
        // Craggy irregular stone exterior (clearly rock, never round eyeball!)
        int[] rockX = {10, 18, 30, 39, 42, 37, 26, 13, 6, 7};
        int[] rockY = {14, 7, 8, 14, 26, 37, 41, 39, 31, 21};
        c.shadePoly(rockX, rockY, STONE, -0.7, -0.7, true);
        // Dark rough back-stone band + pale quartz mineral rind around cracked opening
        int[] rindX = {14, 22, 33, 38, 34, 24, 15, 11};
        int[] rindY = {17, 11, 13, 23, 34, 37, 34, 24};
        c.shadePoly(rindX, rindY, CREAM, -0.6, -0.6, false);
        // Deep shadowed crystal cavity
        int[] cavX = {16, 23, 31, 35, 31, 23, 17, 14};
        int[] cavY = {19, 14, 16, 24, 32, 34, 31, 24};
        c.fillPoly(cavX, cavY, OBSIDIAN[4]);

        // Bold sharp glowing sapphire & amethyst crystal spires erupting from cavity walls
        PixelCanvas48 crystals = create();
        int[][][] spires = {
                {{15, 22, 20}, {24, 15, 27}},
                {{21, 26, 30}, {15, 24, 17}},
                {{27, 34, 31}, {20, 24, 30}},
                {{17, 25, 22}, {31, 25, 34}},
                {{24, 31, 27}, {27, 32, 34}}
        };
        for (int i = 0; i < spires.length; i++) {
            int[] ramp = (i % 2 == 0) ? BLUE : PURPLE;
            crystals.shadePoly(spires[i][0], spires[i][1], ramp, -0.7, -0.7, false);
            crystals.line(spires[i][0][0], spires[i][1][0], spires[i][0][1], spires[i][1][1], WHITE);
        }
        crystals.outline4(INK);
        c.blit(crystals);

        // Outer rock facet cracks
        c.line(8, 22, 13, 24, STONE[4]);
        c.line(18, 8, 21, 12, STONE[4]);
        c.line(35, 34, 38, 37, STONE[4]);
        c.outline4(INK);
        c.sparkle(22, 18, 3, WHITE);
        c.sparkle(30, 26, 2, ICE[0]);
        return c;
    }

    // ---- Expressive 48x48 RPG Fish Sprites (species-varied silhouettes + layered scales) ----
    private static PixelCanvas48 fish(int[] ramp, int variant) {
        PixelCanvas48 c = create();
        // Forked tail fin on left
        PixelCanvas48 fins = create();
        int tailSpread = (variant == 0 || variant == 4) ? 10 : 8;
        fins.shadePoly(new int[]{15, 5, 10, 5, 15},
                new int[]{24, 24 - tailSpread, 24, 24 + tailSpread, 24}, ramp, -0.5, -0.7, false);
        // Dorsal fin crest along top back
        fins.shadePoly(new int[]{17, 23, 31, 28, 19},
                new int[]{17, 9 - (variant % 2), 13, 19, 19}, ramp, -0.6, -0.8, false);
        // Ventral lower fin
        fins.shadePoly(new int[]{19, 25, 29, 22}, new int[]{31, 38, 35, 30}, ramp, -0.5, -0.7, false);
        // Fin ray striations
        fins.line(13, 23, 7, 24 - tailSpread + 2, ramp[4]);
        fins.line(13, 25, 7, 24 + tailSpread - 2, ramp[4]);
        fins.line(23, 17, 24, 11, ramp[0]);
        fins.line(26, 17, 28, 13, ramp[4]);
        fins.outline4(INK);
        c.blit(fins);

        // Streamlined curved fish body
        PixelCanvas48 body = create();
        double ry = (variant == 0) ? 9.6 : (variant == 1 ? 7.6 : 8.6);
        for (int y = 12; y <= 36; y++) {
            for (int x = 12; x <= 43; x++) {
                double nx = (x - 27.5) / 14.5;
                double ny = (y - 24.0) / ry;
                // Slightly sleeker snout on right, tapered tail peduncle on left
                double taper = (nx < 0) ? (1.0 - 0.35 * Math.abs(nx)) : (1.0 - 0.15 * nx);
                if (nx * nx + (ny / Math.max(0.2, taper)) * (ny / Math.max(0.2, taper)) <= 1.0) {
                    double nz = Math.sqrt(Math.max(0.0, 1.0 - Math.min(1.0, nx * nx * 0.5 + ny * ny * 0.7)));
                    double lit = 0.44 + 0.52 * (-0.30 * nx - 0.65 * ny + 0.45 * nz);
                    // Pale pearlescent belly highlight
                    int col = (ny > 0.45) ? (ny > 0.72 ? CREAM[1] : CREAM[0]) : quantize(lit, ramp, x, y, true);
                    // Iridescent layered scale crescent marks
                    if (nx > -0.55 && nx < 0.38 && ny > -0.55 && ny < 0.45) {
                        if (((x + (y / 3) * 2) % 4 == 0) && (y % 3 == 0)) {
                            col = (ny < 0) ? ramp[0] : ramp[3];
                        }
                    }
                    body.set(x, y, col);
                }
            }
        }
        // Curved gill plate arch + glossy pectoral fin
        body.quadCurve(31, 18, 29, 24, 31, 30, 0.8, ramp[4]);
        body.quadCurve(32, 19, 30, 24, 32, 29, 0.5, ramp[0]);
        body.shadePoly(new int[]{27, 22, 24, 29}, new int[]{25, 29, 32, 28}, ramp, -0.7, -0.7, false);

        // Expressive glossy eye & subtle mouth line
        body.fillCircle(36, 22, 2.5, WHITE);
        body.fillCircle(37, 22, 1.4, INK);
        body.set(36, 21, WHITE);
        body.line(39, 26, 42, 25, ramp[4]);
        body.outline4(INK);
        c.blit(body);
        return c;
    }

    // ---- Broad Whiskered River Catfish with sweeping barbels ----
    private static PixelCanvas48 catfish() {
        PixelCanvas48 c = create();
        // Sweeping whiskers/barbels extending forward from snout
        PixelCanvas48 barbels = create();
        barbels.quadCurve(38, 26, 43, 30, 44, 36, 0.8, STONE[2]);
        barbels.quadCurve(39, 24, 44, 23, 45, 19, 0.7, STONE[1]);
        barbels.quadCurve(37, 28, 40, 35, 37, 40, 0.7, STONE[3]);
        barbels.outline4(INK);
        c.blit(barbels);

        // Broad rounded paddle tail & low dorsal fin
        PixelCanvas48 fins = create();
        fins.shadeEllipsoid(9, 24, 6.2, 8.2, STONE, false);
        fins.shadePoly(new int[]{19, 25, 30, 26}, new int[]{17, 11, 16, 18}, STONE, -0.6, -0.7, false);
        fins.shadePoly(new int[]{14, 26, 22, 13}, new int[]{30, 34, 36, 33}, STONE, -0.5, -0.7, false);
        fins.outline4(INK);
        c.blit(fins);

        // Thick mottled river catfish body
        PixelCanvas48 body = create();
        body.shadeEllipsoid(26, 24, 16.0, 9.2, STONE, true);
        // Mottled olive-slate river spots along back
        int[][] spots = {{18, 20}, {24, 18}, {30, 20}, {21, 23}, {27, 22}};
        for (int[] s : spots) body.fillEllipse(s[0], s[1], 2.2, 1.4, MOSS[3]);
        // Pale cream belly
        for (int y = 28; y <= 33; y++) {
            for (int x = 14; x <= 38; x++) {
                if (body.isOpaque(x, y)) body.set(x, y, y < 30 ? CREAM[0] : CREAM[1]);
            }
        }
        // Small keen eye & wide smiling mouth
        body.fillCircle(36, 22, 1.8, GOLD[0]);
        body.set(36, 22, INK);
        body.set(35, 21, WHITE);
        body.line(35, 27, 41, 26, STONE[4]);
        body.outline4(INK);
        c.blit(body);
        return c;
    }

    // ---- Sleek Deep-Sea Azure Tuna (metallic cobalt back, silver belly, yellow finlets) ----
    private static PixelCanvas48 oceanTuna() {
        PixelCanvas48 c = create();
        PixelCanvas48 fins = create();
        // Sharp crescent sickle tail fin
        fins.shadePoly(new int[]{14, 4, 9, 4, 14}, new int[]{24, 11, 24, 37, 24}, BLUE, -0.5, -0.7, false);
        // Swept dorsal & golden tuna finlets
        fins.shadePoly(new int[]{22, 27, 31, 25}, new int[]{17, 9, 16, 18}, BLUE, -0.6, -0.8, false);
        for (int fx : new int[]{16, 19}) {
            fins.fillCircle(fx, 16, 1.4, GOLD[1]);
            fins.fillCircle(fx, 32, 1.4, GOLD[1]);
        }
        fins.outline4(INK);
        c.blit(fins);

        PixelCanvas48 body = create();
        for (int y = 13; y <= 35; y++) {
            for (int x = 11; x <= 44; x++) {
                double nx = (x - 28.0) / 15.5;
                double ny = (y - 24.0) / 8.8;
                double taper = (nx < 0) ? (1.0 - 0.42 * Math.abs(nx)) : (1.0 - 0.18 * nx);
                if (nx * nx + (ny / Math.max(0.18, taper)) * (ny / Math.max(0.18, taper)) <= 1.0) {
                    double lit = 0.50 - 0.55 * ny - 0.20 * nx;
                    int col = (ny > 0.18) ? quantize(lit + 0.18, IRON, x, y, true) : quantize(lit, BLUE, x, y, true);
                    if (Math.abs(ny - 0.12) < 0.12) col = ICE[0]; // metallic lateral stripe
                    body.set(x, y, col);
                }
            }
        }
        body.shadePoly(new int[]{28, 22, 24, 30}, new int[]{25, 31, 33, 27}, IRON, -0.7, -0.7, false);
        body.fillCircle(37, 22, 2.3, WHITE);
        body.fillCircle(38, 22, 1.3, INK);
        body.set(37, 21, WHITE);
        body.outline4(INK);
        c.blit(body);
        return c;
    }

    // ---- Plump Spiky Golden Pufferfish (coastal reef specialty) ----
    private static PixelCanvas48 pufferfish() {
        PixelCanvas48 c = create();
        // Little fluttering tail & side fin
        PixelCanvas48 fins = create();
        fins.shadePoly(new int[]{13, 5, 8, 5, 13}, new int[]{24, 18, 24, 30, 24}, GOLD, -0.5, -0.7, false);
        fins.shadeEllipsoid(23, 12, 4.0, 2.5, GOLD, false);
        fins.outline4(INK);
        c.blit(fins);

        // Round spiny puffed body
        PixelCanvas48 body = create();
        body.shadeEllipsoid(26, 25, 13.5, 12.5, GOLD, true);
        // Pale cream puffed belly
        for (int y = 28; y <= 37; y++) {
            for (int x = 14; x <= 38; x++) {
                if (body.isOpaque(x, y)) {
                    double nx = (x - 26.0) / 13.5;
                    body.set(x, y, nx < 0.25 ? CREAM[0] : CREAM[2]);
                }
            }
        }
        // Cute radial spikes around rim
        int[][] spikes = {{16, 15}, {25, 11}, {35, 15}, {39, 25}, {35, 35}, {25, 38}, {15, 33}};
        for (int[] s : spikes) {
            body.fillCircle(s[0], s[1], 1.8, GOLD[0]);
            body.set(s[0], s[1], WHITE);
        }
        // Big expressive eyes & pursed mouth
        body.fillCircle(32, 21, 3.0, WHITE);
        body.fillCircle(33, 21, 1.6, INK);
        body.set(32, 20, WHITE);
        body.fillCircle(39, 26, 1.6, ORANGE[2]);
        body.outline4(INK);
        c.blit(body);
        return c;
    }
}
