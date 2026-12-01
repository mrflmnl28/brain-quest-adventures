package objectclass;

import static objectclass.PixelCanvas48.*;

/**
 * Native 48x48 pixel-art painters for foraging, raw resources, seeds, crops,
 * fertilizers, ores, and smelted metal bars (27 items).
 */
final class PixelArtItemsResources {
    private PixelArtItemsResources() {}

    static PixelCanvas48 render(String key) {
        switch (key) {
            case "timber": return timber(WOOD, CREAM, false);
            case "hardwood": return timber(HARDWOOD, GOLD, true);
            case "sap": return sap();
            case "stone": return rockChunk(STONE, false);
            case "coal": return rockChunk(COAL, true);
            case "tree_seed": return treeSeed();
            case "wild_berry": return berryCluster(BERRY, false);
            case "mushroom": return mushroom();
            case "herb": return islandHerb();
            case "field_snack": return fieldSnack();
            case "clay_shard": return clayShard();
            case "travel_ration": return travelRation();

            case "seed_turnip": return seedPacket(GOLD, "turnip");
            case "seed_berry": return seedPacket(BLUE, "berry");
            case "seed_melon": return seedPacket(ORANGE, "melon");
            case "sunturnip": return sunturnip();
            case "dewberry": return berryCluster(BLUE, true);
            case "golden_melon": return goldenMelon();
            case "fert_quality": return fertilizerSack(GOLD, "star");
            case "fert_swift": return fertilizerSack(BERRY, "bolt");
            case "fert_moisture": return fertilizerSack(BLUE, "drop");

            case "copper_ore": return oreNode(STONE, COPPER);
            case "iron_ore": return oreNode(COAL, IRON);
            case "gold_ore": return oreNode(STONE, GOLD);
            case "copper_bar": return metalBar(COPPER);
            case "iron_bar": return metalBar(IRON);
            case "gold_bar": return metalBar(GOLD);
            default: return null;
        }
    }

    // ---- Stacked cut timber / hardwood logs with wood grain, cut-end rings, and twine ----
    private static PixelCanvas48 timber(int[] bark, int[] heart, boolean rich) {
        PixelCanvas48 c = create();
        // Back upper log
        PixelCanvas48 topLog = create();
        drawLog(topLog, 11, 10, 36, 17, 6, bark, heart, rich);
        topLog.outline4(INK);
        c.blit(topLog);

        // Front lower-left log
        PixelCanvas48 botLeft = create();
        drawLog(botLeft, 6, 22, 31, 29, 7, bark, heart, rich);
        botLeft.outline4(INK);
        c.blit(botLeft);

        // Front lower-right log (slightly tucked)
        PixelCanvas48 botRight = create();
        drawLog(botRight, 15, 27, 40, 34, 6, bark, heart, rich);
        botRight.outline4(INK);
        c.blit(botRight);

        // Twine strap binding logs together
        PixelCanvas48 rope = create();
        rope.thickLine(18, 13, 14, 34, 1.4, CORK[1]);
        rope.thickLine(21, 14, 17, 35, 1.4, CORK[2]);
        rope.line(18, 13, 14, 34, CORK[0]);
        rope.line(22, 14, 18, 35, CORK[3]);
        rope.outline4(INK);
        c.blit(rope);
        return c;
    }

    private static void drawLog(PixelCanvas48 g, int x0, int y0, int x1, int y1, int rad, int[] bark, int[] heart, boolean rich) {
        // Cylindrical body
        double dx = x1 - x0, dy = y1 - y0;
        double len = Math.hypot(dx, dy);
        double nx = -dy / len, ny = dx / len;
        if (ny > 0) { nx = -nx; ny = -ny; }
        for (int y = 2; y < SIZE - 2; y++) {
            for (int x = 2; x < SIZE - 2; x++) {
                double t = ((x - x0) * dx + (y - y0) * dy) / (len * len);
                if (t < 0 || t > 1) continue;
                double cx = x0 + t * dx, cy = y0 + t * dy;
                double side = ((x - cx) * nx + (y - cy) * ny) / rad;
                if (Math.abs(side) <= 1.0) {
                    double lit = 0.50 + 0.42 * side - 0.10 * t;
                    int col = quantize(lit, bark, x, y, false);
                    // Bark striations along length
                    int grain = Math.abs((int) Math.round(side * 5));
                    if (grain == 2 && ((int) (t * 20) % 5 != 0)) col = bark[Math.min(4, side > 0 ? 2 : 4)];
                    if (rich && grain == 1 && ((int) (t * 16) % 4 == 0)) col = bark[1];
                    g.set(x, y, col);
                }
            }
        }
        // Cut end oval at (x1, y1)
        double rx = rad * 0.65, ry = rad * 1.02;
        for (int y = (int) (y1 - ry - 1); y <= (int) (y1 + ry + 1); y++) {
            for (int x = (int) (x1 - rx - 1); x <= (int) (x1 + rx + 1); x++) {
                double ex = (x - x1) / rx, ey = (y - y1) / ry;
                double d2 = ex * ex + ey * ey;
                if (d2 <= 1.0) {
                    double d = Math.sqrt(d2);
                    int col;
                    if (d > 0.82) col = bark[3];
                    else if (d > 0.60 && d < 0.72) col = heart[3];
                    else if (d > 0.28 && d < 0.40) col = heart[2];
                    else if (d < 0.16) col = heart[3];
                    else col = (ey < 0 ? heart[0] : heart[1]);
                    g.set(x, y, col);
                }
            }
        }
        // Subtle outline around cut face
        for (int a = 0; a < 36; a++) {
            double ang = a * Math.PI * 2 / 36.0;
            g.set((int) Math.round(x1 + Math.cos(ang) * rx), (int) Math.round(y1 + Math.sin(ang) * ry), bark[4]);
        }
    }

    // ---- Translucent golden amber resin sap droplet ----
    private static PixelCanvas48 sap() {
        PixelCanvas48 c = create();
        // Teardrop silhouette
        for (int y = 5; y <= 41; y++) {
            double t = (y - 5.0) / 36.0; // 0 top tip, 1 bottom
            double halfW;
            if (t < 0.58) {
                halfW = 13.5 * Math.pow(t / 0.58, 1.35);
            } else {
                double u = (t - 0.58) / 0.42;
                halfW = 13.5 * Math.sqrt(Math.max(0.0, 1.0 - u * u));
            }
            if (halfW < 0.5) continue;
            int x0 = (int) Math.round(24 - halfW);
            int x1 = (int) Math.round(24 + halfW);
            for (int x = x0; x <= x1; x++) {
                double nx = (x - 24.0) / Math.max(1.0, halfW);
                double ny = (t - 0.64) * 1.4;
                double nz = Math.sqrt(Math.max(0.0, 1.0 - Math.min(1.0, nx * nx * 0.7 + ny * ny * 0.5)));
                // Amber has warm internal glow at the bottom-right (caustic transmission!)
                double lit = 0.44 + 0.46 * (-0.55 * nx - 0.45 * ny + 0.55 * nz);
                if (t > 0.68 && nx > -0.1 && nx < 0.55 && t < 0.88) {
                    lit = Math.max(lit, 0.76); // amber translucent caustic glow!
                }
                c.set(x, y, quantize(lit, GOLD, x, y, true));
            }
        }
        // Crisp specular curved highlight on upper-left cheek
        c.quadCurve(19, 17, 15, 25, 16, 31, 1.3, WHITE);
        c.set(17, 14, WHITE);
        c.set(18, 14, GOLD[0]);
        c.outline4(INK);
        // Cleanly detached tiny amber bead floating upper-right
        PixelCanvas48 drop = create();
        drop.shadeEllipsoid(37, 14, 2.5, 3.2, GOLD, false);
        drop.set(36, 12, WHITE);
        drop.outline4(INK);
        c.blit(drop);
        c.sparkle(14, 15, 2, WHITE);
        return c;
    }

    // ---- Faceted chiseled stone or jagged anthracite coal ----
    private static PixelCanvas48 rockChunk(int[] ramp, boolean isCoal) {
        PixelCanvas48 c = create();
        int[] xs = isCoal
                ? new int[]{10, 18, 30, 39, 41, 34, 21, 9, 7}
                : new int[]{11, 20, 32, 40, 39, 31, 17, 8, 7};
        int[] ys = isCoal
                ? new int[]{16, 8, 9, 17, 28, 38, 39, 32, 22}
                : new int[]{15, 9, 11, 19, 31, 38, 38, 31, 21};
        // Main polygonal body shaded top-left to bottom-right
        c.shadePoly(xs, ys, ramp, -0.7, -0.7, true);

        // Explicit chiseled facet planes for crisp 3D rock volume
        int[] topFacetX = isCoal ? new int[]{18, 30, 27, 16, 10} : new int[]{20, 32, 26, 15, 11};
        int[] topFacetY = isCoal ? new int[]{8, 9, 18, 21, 16} : new int[]{9, 11, 19, 21, 15};
        c.fillPoly(topFacetX, topFacetY, ramp[1]);

        int[] brightRidgeX = {18, 28, 23, 14};
        int[] brightRidgeY = {10, 11, 16, 17};
        c.fillPoly(brightRidgeX, brightRidgeY, ramp[0]);

        int[] botFacetX = {16, 28, 39, 34, 21, 10};
        int[] botFacetY = {26, 24, 29, 38, 39, 32};
        c.fillPoly(botFacetX, botFacetY, ramp[3]);

        int[] deepFacetX = {24, 39, 34, 21};
        int[] deepFacetY = {31, 29, 38, 39};
        c.fillPoly(deepFacetX, deepFacetY, ramp[4]);

        // Facet ridge highlight lines & dark crack lines
        c.line(16, 21, 27, 18, ramp[3]);
        c.line(27, 18, 36, 24, ramp[4]);
        c.line(27, 18, 24, 31, ramp[4]);
        c.line(16, 21, 11, 30, ramp[3]);
        c.line(17, 20, 26, 17, ramp[0]);

        if (isCoal) {
            // Anthracite glassy sheen glints
            c.line(15, 13, 21, 11, WHITE);
            c.set(16, 14, BLUE[1]);
            c.set(29, 14, BLUE[2]);
            c.sparkle(21, 12, 2, ramp[0]);
        } else {
            // Mineral speckles
            c.set(19, 24, ramp[0]);
            c.set(32, 21, ramp[1]);
            c.set(14, 27, ramp[4]);
            c.set(29, 33, ramp[2]);
        }
        c.outline4(INK);
        return c;
    }

    // ---- Oak Acorn (Tree Seed) with cross-hatched woody cap & twin sprout leaf ----
    private static PixelCanvas48 treeSeed() {
        PixelCanvas48 c = create();
        // Sprouting leaf behind stem
        PixelCanvas48 leaf = create();
        leaf.shadeEllipsoid(32, 11, 7.5, 4.0, LEAF, false);
        leaf.line(26, 12, 37, 9, LEAF[3]);
        leaf.line(28, 10, 35, 8, LEAF[0]);
        leaf.outline4(INK);
        c.blit(leaf);

        // Acorn nut body
        PixelCanvas48 nut = create();
        for (int y = 20; y <= 41; y++) {
            double t = (y - 20.0) / 21.0;
            double halfW = 11.5 * Math.sin(Math.acos(Math.max(-1, Math.min(1, t * 1.18 - 0.18))));
            if (t > 0.85) halfW *= (1.0 - (t - 0.85) / 0.18);
            for (int x = (int) Math.round(23 - halfW); x <= (int) Math.round(23 + halfW); x++) {
                double nx = (x - 23.0) / Math.max(1.0, halfW);
                double ny = (t - 0.4) * 1.2;
                double nz = Math.sqrt(Math.max(0.0, 1.0 - Math.min(1.0, nx * nx * 0.75 + ny * ny * 0.4)));
                double lit = 0.44 + 0.50 * (-0.65 * nx - 0.45 * ny + 0.50 * nz);
                nut.set(x, y, quantize(lit, WOOD, x, y, true));
            }
        }
        // Glossy specular strip on left nut cheek
        nut.quadCurve(17, 24, 15, 29, 17, 34, 1.1, WOOD[0]);
        nut.set(17, 25, WHITE);
        nut.set(16, 26, WHITE);
        // Tiny bottom tip nub
        nut.set(23, 42, WOOD[4]);
        nut.outline4(INK);
        c.blit(nut);

        // Cross-hatched woody acorn cap
        PixelCanvas48 cap = create();
        cap.shadeEllipsoid(23, 18, 13.5, 6.8, HARDWOOD, false);
        // Flatten bottom rim slightly & add cross-hatch scales
        for (int y = 12; y <= 23; y++) {
            for (int x = 10; x <= 36; x++) {
                if (cap.isOpaque(x, y)) {
                    if ((x + y) % 4 == 0 || (x - y + 48) % 4 == 0) {
                        cap.set(x, y, y < 17 ? HARDWOOD[3] : HARDWOOD[4]);
                    }
                    if (y >= 22) cap.set(x, y, HARDWOOD[4]);
                }
            }
        }
        // Curled stem on top of cap
        cap.shadeCapsule(23, 12, 26, 7, 1.8, HARDWOOD, false);
        cap.outline4(INK);
        c.blit(cap);
        return c;
    }

    // ---- Wild Berry / Dewberry cluster with glossy berries & serrated green leaves ----
    private static PixelCanvas48 berryCluster(int[] ramp, boolean dewdrops) {
        PixelCanvas48 c = create();
        // Twin serrated leaves behind berries
        PixelCanvas48 leaves = create();
        leaves.shadeEllipsoid(15, 13, 9.0, 5.2, LEAF, false);
        leaves.shadeEllipsoid(33, 13, 9.0, 5.2, LEAF, false);
        leaves.line(10, 12, 22, 15, LEAF[3]);
        leaves.line(38, 12, 26, 15, LEAF[3]);
        leaves.line(12, 11, 19, 13, LEAF[0]);
        leaves.line(35, 11, 29, 13, LEAF[0]);
        leaves.shadeCapsule(24, 16, 24, 7, 1.6, LEAF, false);
        leaves.outline4(INK);
        c.blit(leaves);

        // 4 plump overlapping glossy berries
        int[][] pos = {{16, 24, 8}, {32, 24, 8}, {24, 21, 8}, {24, 33, 9}};
        for (int[] p : pos) {
            PixelCanvas48 b = create();
            b.shadeEllipsoid(p[0], p[1], p[2], p[2] * 0.96, ramp, true);
            // Glossy curved specular highlight
            b.fillEllipse(p[0] - p[2] * 0.34, p[1] - p[2] * 0.32, 2.2, 1.6, ramp[0]);
            b.set(p[0] - (int) (p[2] * 0.38), p[1] - (int) (p[2] * 0.36), WHITE);
            b.set(p[0] - (int) (p[2] * 0.38) + 1, p[1] - (int) (p[2] * 0.36), WHITE);
            // Tiny bottom calyx crown
            b.set(p[0], p[1] + p[2] - 2, ramp[4]);
            b.set(p[0] - 1, p[1] + p[2] - 1, ramp[4]);
            b.set(p[0] + 1, p[1] + p[2] - 1, ramp[4]);
            b.outline4(INK);
            c.blit(b);
        }
        if (dewdrops) {
            // Sparkling aqua water droplets for Dewberry
            c.sparkle(13, 21, 2, ICE[0]);
            c.sparkle(34, 29, 2, ICE[1]);
            c.set(27, 36, WHITE);
            c.set(28, 36, ICE[1]);
        }
        return c;
    }

    // ---- Iconic Forest Mushroom (curved crimson spotted cap, fluted gills, cream stem) ----
    private static PixelCanvas48 mushroom() {
        PixelCanvas48 c = create();
        // Cream tapered stem
        PixelCanvas48 stem = create();
        for (int y = 24; y <= 41; y++) {
            double t = (y - 24.0) / 17.0;
            double halfW = 5.2 + 2.6 * Math.sin(t * Math.PI * 0.75);
            for (int x = (int) Math.round(24 - halfW); x <= (int) Math.round(24 + halfW); x++) {
                double nx = (x - 24.0) / halfW;
                double lit = 0.48 - 0.38 * nx - 0.14 * (1.0 - t); // cast shadow under cap!
                if (y < 29) lit -= 0.25 * (29 - y) / 5.0;
                stem.set(x, y, quantize(lit, CREAM, x, y, true));
            }
        }
        // Bulbous stem base
        stem.shadeEllipsoid(24, 40, 7.5, 3.0, CREAM, false);
        stem.outline4(INK);
        c.blit(stem);

        // Under-cap fluted gills rim
        PixelCanvas48 gills = create();
        gills.shadeEllipsoid(24, 25, 16.5, 4.8, CREAM, false);
        for (int x = 10; x <= 38; x += 3) {
            gills.line(x, 24, 24, 27, CREAM[3]);
        }
        gills.outline4(INK);
        c.blit(gills);

        // Domed crimson cap
        PixelCanvas48 cap = create();
        for (int y = 8; y <= 26; y++) {
            double t = (y - 8.0) / 18.0;
            double halfW = 18.0 * Math.pow(Math.sin(t * Math.PI * 0.62), 0.72);
            if (y > 23) halfW *= (1.0 - (y - 23) * 0.04);
            for (int x = (int) Math.round(24 - halfW); x <= (int) Math.round(24 + halfW); x++) {
                double nx = (x - 24.0) / Math.max(1.0, halfW);
                double ny = (t - 0.55) * 1.4;
                double nz = Math.sqrt(Math.max(0.0, 1.0 - Math.min(1.0, nx * nx * 0.75 + ny * ny * 0.5)));
                double lit = 0.44 + 0.52 * (-0.60 * nx - 0.55 * ny + 0.45 * nz);
                cap.set(x, y, quantize(lit, RED, x, y, true));
            }
        }
        // Cream spots with subtle bottom shadow
        int[][] spots = {{15, 16, 3}, {25, 12, 3}, {33, 18, 3}, {23, 20, 2}, {12, 22, 2}, {36, 22, 2}};
        for (int[] sp : spots) {
            cap.fillEllipse(sp[0], sp[1] + 1, sp[2], sp[2] * 0.85, RED[3]);
            cap.fillEllipse(sp[0], sp[1], sp[2], sp[2] * 0.8, CREAM[0]);
            cap.set(sp[0] - 1, sp[1] - 1, WHITE);
        }
        cap.outline4(INK);
        c.blit(cap);
        return c;
    }

    // ---- Aromatic Island Herb sprig with 5 veined leaves & pale blossom buds ----
    private static PixelCanvas48 islandHerb() {
        PixelCanvas48 c = create();
        // Central curving stem
        c.quadCurve(22, 42, 23, 28, 27, 10, 1.5, LEAF[3]);
        c.quadCurve(21, 41, 22, 27, 26, 10, 0.8, LEAF[1]);

        // 5 layered veined leaves
        drawLeaf(c, 15, 31, -0.55, 8.5, 4.2, LEAF);
        drawLeaf(c, 33, 29, 0.45, 8.5, 4.2, LEAF);
        drawLeaf(c, 15, 20, -0.45, 8.0, 4.0, LEAF);
        drawLeaf(c, 33, 19, 0.50, 7.8, 3.8, LEAF);
        drawLeaf(c, 26, 10, -0.10, 6.5, 4.2, LEAF);

        // Delicate pale dew blossoms
        int[][] buds = {{19, 13}, {31, 12}, {26, 6}};
        for (int[] b : buds) {
            c.fillCircle(b[0], b[1], 2.2, CREAM[0]);
            c.set(b[0], b[1], GOLD[1]);
            c.set(b[0] - 1, b[1] - 1, WHITE);
        }
        c.outline4(INK);
        return c;
    }

    private static void drawLeaf(PixelCanvas48 c, double cx, double cy, double angle, double rx, double ry, int[] ramp) {
        double ca = Math.cos(angle), sa = Math.sin(angle);
        PixelCanvas48 lf = create();
        for (int y = 2; y < SIZE - 2; y++) {
            for (int x = 2; x < SIZE - 2; x++) {
                double dx = x - cx, dy = y - cy;
                double lx = (dx * ca + dy * sa) / rx;
                double ly = (-dx * sa + dy * ca) / ry;
                // Pointed almond leaf shape
                double shape = lx * lx + Math.pow(Math.abs(ly) / Math.max(0.15, 1.0 - 0.35 * Math.abs(lx)), 2);
                if (shape <= 1.0) {
                    double lit = 0.55 - 0.32 * ly - 0.18 * lx;
                    int col = quantize(lit, ramp, x, y, false);
                    if (Math.abs(ly) < 0.15 && Math.abs(lx) < 0.8) col = ramp[0]; // midrib vein
                    lf.set(x, y, col);
                }
            }
        }
        lf.outline4(INK);
        c.blit(lf);
    }

    // ---- Field Snack: hearty trail bar studded with oats, nuts & berries tied in twine ----
    private static PixelCanvas48 fieldSnack() {
        PixelCanvas48 c = create();
        // Isometric granola / trail bar
        int[] topX = {8, 30, 41, 19};
        int[] topY = {22, 12, 20, 31};
        int[] leftX = {8, 19, 19, 8};
        int[] leftY = {22, 31, 38, 29};
        int[] rightX = {19, 41, 41, 19};
        int[] rightY = {31, 20, 27, 38};
        c.shadePoly(topX, topY, WOOD, -0.5, -0.8, true);
        c.shadePoly(leftX, leftY, HARDWOOD, -0.4, -0.6, false);
        c.shadePoly(rightX, rightY, HARDWOOD, -0.2, -0.9, false);

        // Oat clusters, nuts & ruby dried berries embedded on top
        int[][] oats = {{15, 22}, {21, 19}, {27, 16}, {33, 19}, {22, 25}, {29, 22}, {18, 27}};
        for (int[] o : oats) {
            c.fillEllipse(o[0], o[1], 2.2, 1.4, GOLD[1]);
            c.set(o[0] - 1, o[1] - 1, GOLD[0]);
        }
        int[][] berries = {{18, 23}, {25, 20}, {32, 21}, {24, 26}};
        for (int[] b : berries) {
            c.fillCircle(b[0], b[1], 1.8, BERRY[2]);
            c.set(b[0] - 1, b[1] - 1, BERRY[0]);
        }
        // Parchment wrapper band around the middle
        int[] bandX = {17, 25, 34, 26};
        int[] bandY = {18, 14, 23, 27};
        c.shadePoly(bandX, bandY, PARCHMENT, -0.6, -0.7, false);
        c.line(17, 18, 26, 27, PARCHMENT[4]);
        c.line(25, 14, 34, 23, PARCHMENT[4]);
        c.line(26, 27, 26, 34, PARCHMENT[3]);
        c.line(34, 23, 34, 30, PARCHMENT[4]);
        c.outline4(INK);
        return c;
    }

    // ---- Clay Shard: curved broken terracotta pottery fragment with painted slip bands ----
    private static PixelCanvas48 clayShard() {
        PixelCanvas48 c = create();
        int[] xs = {10, 21, 33, 40, 36, 26, 15, 8};
        int[] ys = {15, 9, 12, 23, 35, 40, 37, 25};
        c.shadePoly(xs, ys, CLAY, -0.7, -0.7, true);
        // Fractured thick terracotta edge along right/bottom
        c.thickLine(39, 23, 35, 35, 1.5, CLAY[4]);
        c.thickLine(35, 35, 25, 39, 1.5, CLAY[4]);
        c.line(11, 15, 21, 10, CLAY[0]);
        c.line(21, 10, 32, 13, CLAY[0]);
        // Painted ancient cream pottery wave/chevron motifs
        c.quadCurve(11, 21, 22, 16, 35, 20, 1.0, CREAM[0]);
        c.quadCurve(12, 29, 23, 25, 34, 29, 1.0, CREAM[1]);
        for (int x = 15; x <= 31; x += 5) {
            c.line(x, 23, x + 2, 21, CREAM[0]);
            c.line(x + 2, 21, x + 4, 23, CREAM[1]);
        }
        // Fracture crack line
        c.line(22, 10, 20, 18, CLAY[4]);
        c.line(20, 18, 23, 24, CLAY[4]);
        c.outline4(INK);
        return c;
    }

    // ---- Travel Ration: crusty adventurer's sandwich/wrap bundle tied in parchment & ribbon ----
    private static PixelCanvas48 travelRation() {
        PixelCanvas48 c = create();
        // Bottom bread loaf
        PixelCanvas48 bot = create();
        bot.shadeEllipsoid(24, 31, 16.5, 7.2, WOOD, true);
        bot.outline4(INK);
        c.blit(bot);

        // Crisp lettuce & golden cheese filling layer
        PixelCanvas48 fill = create();
        for (int x = 10; x <= 38; x += 5) {
            fill.shadeEllipsoid(x, 26, 4.2, 2.8, LEAF, false);
        }
        fill.fillPoly(new int[]{13, 24, 35, 24}, new int[]{24, 29, 25, 22}, GOLD[1]);
        fill.line(14, 24, 24, 28, GOLD[0]);
        fill.outline4(INK);
        c.blit(fill);

        // Top domed crusty roll with slash marks
        PixelCanvas48 top = create();
        top.shadeEllipsoid(24, 20, 16.5, 8.2, WOOD, true);
        top.quadCurve(16, 15, 20, 18, 21, 22, 0.8, WOOD[3]);
        top.quadCurve(24, 14, 28, 17, 29, 21, 0.8, WOOD[3]);
        top.quadCurve(15, 15, 19, 18, 20, 21, 0.6, WOOD[0]);
        top.quadCurve(23, 14, 27, 17, 28, 20, 0.6, WOOD[0]);
        top.outline4(INK);
        c.blit(top);

        // Wax parchment wrap + red twine bow on right half
        PixelCanvas48 wrap = create();
        wrap.fillPoly(new int[]{25, 39, 41, 27}, new int[]{13, 16, 33, 36}, PARCHMENT[1]);
        wrap.shadePoly(new int[]{25, 39, 41, 27}, new int[]{13, 16, 33, 36}, PARCHMENT, -0.7, -0.7, false);
        wrap.thickLine(25, 23, 40, 26, 1.3, RED[2]);
        wrap.line(25, 22, 40, 25, RED[0]);
        wrap.fillCircle(33, 25, 2.4, RED[1]);
        wrap.outline4(INK);
        c.blit(wrap);
        return c;
    }

    // ---- Vintage Botanical Seed Packet with mini crop emblem ----
    private static PixelCanvas48 seedPacket(int[] emblemRamp, String kind) {
        PixelCanvas48 c = create();
        // Packet body (slight tilt-free crisp upright vintage envelope)
        for (int y = 7; y <= 41; y++) {
            for (int x = 10; x <= 38; x++) {
                double lit = 0.72 - 0.22 * (x - 10.0) / 28.0 - 0.16 * (y - 7.0) / 34.0;
                c.set(x, y, quantize(lit, PARCHMENT, x, y, false));
            }
        }
        // Crimped top & bottom seal bands
        for (int x = 10; x <= 38; x++) {
            c.set(x, 7, (x & 1) == 0 ? PARCHMENT[0] : PARCHMENT[2]);
            c.set(x, 8, (x & 1) == 0 ? PARCHMENT[1] : PARCHMENT[3]);
            c.set(x, 9, PARCHMENT[3]);
            c.set(x, 10, PARCHMENT[4]);
            c.set(x, 39, PARCHMENT[3]);
            c.set(x, 40, (x & 1) == 0 ? PARCHMENT[2] : PARCHMENT[4]);
            c.set(x, 41, (x & 1) == 0 ? PARCHMENT[3] : PARCHMENT[4]);
        }
        // Botanical colored header strip & inner cream frame
        c.fillRect(12, 12, 25, 4, emblemRamp[2]);
        c.hline(12, 36, 12, emblemRamp[1]);
        c.drawRect(12, 17, 25, 20, emblemRamp[3]);
        c.fillRect(13, 18, 23, 18, CREAM[0]);

        // Mini crop emblem centered at (24, 27)
        if ("turnip".equals(kind)) {
            c.shadeEllipsoid(24, 29, 6.2, 5.2, GOLD, false);
            c.fillPoly(new int[]{21, 24, 27}, new int[]{33, 36, 33}, GOLD[2]);
            c.fillEllipse(21, 22, 3.0, 2.0, LEAF[1]);
            c.fillEllipse(27, 22, 3.0, 2.0, LEAF[2]);
            c.set(22, 27, WHITE);
        } else if ("berry".equals(kind)) {
            c.fillEllipse(21, 22, 3.2, 1.8, LEAF[1]);
            c.fillEllipse(27, 22, 3.2, 1.8, LEAF[2]);
            c.shadeEllipsoid(21, 27, 4.0, 4.0, BLUE, false);
            c.shadeEllipsoid(27, 27, 4.0, 4.0, BLUE, false);
            c.shadeEllipsoid(24, 31, 4.2, 4.0, BLUE, false);
            c.set(20, 26, WHITE);
            c.set(23, 30, WHITE);
        } else {
            c.shadeEllipsoid(24, 28, 7.2, 6.4, GOLD, false);
            c.quadCurve(24, 22, 20, 28, 24, 34, 0.7, ORANGE[3]);
            c.quadCurve(24, 22, 28, 28, 24, 34, 0.7, ORANGE[3]);
            c.line(24, 21, 26, 19, LEAF[2]);
            c.set(20, 25, WHITE);
        }
        c.outline4(INK);
        return c;
    }

    // ---- Sunturnip: radiant plump golden turnip root with lush leafy crown ----
    private static PixelCanvas48 sunturnip() {
        PixelCanvas48 c = create();
        // Lush ruffled leafy greens on top
        PixelCanvas48 leaves = create();
        drawLeaf(leaves, 17, 13, -0.85, 7.5, 4.0, LEAF);
        drawLeaf(leaves, 31, 13, 0.85, 7.5, 4.0, LEAF);
        drawLeaf(leaves, 24, 10, -1.57, 7.5, 4.4, LEAF);
        leaves.outline4(INK);
        c.blit(leaves);

        // Plump golden turnip bulb tapering to a curved taproot
        PixelCanvas48 bulb = create();
        for (int y = 17; y <= 41; y++) {
            double t = (y - 17.0) / 24.0;
            double halfW;
            if (t < 0.65) {
                double u = (t - 0.34) / 0.34;
                halfW = 14.5 * Math.sqrt(Math.max(0.0, 1.0 - u * u * 0.75));
            } else {
                double u = (t - 0.65) / 0.35;
                halfW = 12.2 * Math.pow(1.0 - u, 1.55);
            }
            if (halfW < 0.5) continue;
            double cx = 24.0 + (t > 0.78 ? (t - 0.78) * 9.0 : 0.0);
            for (int x = (int) Math.round(cx - halfW); x <= (int) Math.round(cx + halfW); x++) {
                double nx = (x - cx) / Math.max(1.0, halfW);
                double ny = (t - 0.38) * 1.4;
                double nz = Math.sqrt(Math.max(0.0, 1.0 - Math.min(1.0, nx * nx * 0.75 + ny * ny * 0.45)));
                double lit = 0.46 + 0.52 * (-0.60 * nx - 0.50 * ny + 0.45 * nz);
                int[] ramp = (t < 0.32) ? ORANGE : GOLD;
                bulb.set(x, y, quantize(lit, ramp, x, y, true));
            }
        }
        // Subtle horizontal root rings & bright specular gleam
        bulb.quadCurve(15, 25, 22, 27, 29, 25, 0.6, GOLD[3]);
        bulb.quadCurve(17, 31, 24, 33, 30, 31, 0.6, GOLD[3]);
        bulb.fillEllipse(17, 22, 2.8, 1.9, WHITE);
        bulb.set(14, 25, GOLD[0]);
        bulb.outline4(INK);
        c.blit(bulb);
        return c;
    }

    // ---- Golden Melon: royal ribbed netted melon with vine tendril & leaf ----
    private static PixelCanvas48 goldenMelon() {
        PixelCanvas48 c = create();
        // Curled green vine & leaf
        PixelCanvas48 vine = create();
        vine.shadeCapsule(24, 13, 25, 7, 1.8, LEAF, false);
        vine.quadCurve(25, 9, 32, 5, 34, 11, 1.0, LEAF[2]);
        drawLeaf(vine, 17, 10, -0.45, 6.8, 3.6, LEAF);
        vine.outline4(INK);
        c.blit(vine);

        // Ribbed golden globe
        PixelCanvas48 globe = create();
        globe.shadeEllipsoid(24, 27, 15.5, 14.0, GOLD, true);
        // Sculpted melon ribs curving top-to-bottom
        for (int rib = -2; rib <= 2; rib++) {
            double offset = rib * 5.2;
            for (int y = 14; y <= 40; y++) {
                double ny = (y - 27.0) / 14.0;
                double arc = Math.sqrt(Math.max(0.0, 1.0 - ny * ny));
                int rx = (int) Math.round(24.0 + offset * arc);
                if (globe.isOpaque(rx, y)) {
                    globe.set(rx, y, rib > 0 ? ORANGE[3] : GOLD[3]);
                    if (globe.isOpaque(rx - 1, y) && rib <= 0) {
                        globe.set(rx - 1, y, GOLD[0]);
                    }
                }
            }
        }
        // Subtle diamond netting & juicy specular gleam
        globe.fillEllipse(17, 21, 3.0, 2.0, GOLD[0]);
        globe.set(16, 20, WHITE);
        globe.set(17, 20, WHITE);
        globe.sparkle(31, 18, 2, GOLD[0]);
        globe.outline4(INK);
        c.blit(globe);
        return c;
    }

    // ---- Fertilizer Burlap Sack cinched with twine & glowing magic emblem ----
    private static PixelCanvas48 fertilizerSack(int[] magic, String emblem) {
        PixelCanvas48 c = create();
        // Ruffled open sack collar overflowing with glowing granules
        PixelCanvas48 collar = create();
        collar.fillPoly(new int[]{15, 20, 24, 28, 33, 30, 18}, new int[]{10, 7, 10, 7, 10, 16, 16}, PARCHMENT[2]);
        collar.shadePoly(new int[]{15, 20, 24, 28, 33, 30, 18}, new int[]{10, 7, 10, 7, 10, 16, 16}, PARCHMENT, -0.6, -0.7, false);
        // Glowing granules peeking over the lip
        for (int x = 18; x <= 30; x += 3) {
            collar.fillCircle(x, 10 + (x % 2), 1.8, magic[1]);
            collar.set(x, 9 + (x % 2), magic[0]);
        }
        collar.outline4(INK);
        c.blit(collar);

        // Plump cinched burlap sack body
        PixelCanvas48 body = create();
        for (int y = 15; y <= 41; y++) {
            double t = (y - 15.0) / 26.0;
            double halfW = (t < 0.22)
                    ? (7.5 + 8.0 * (t / 0.22))
                    : (15.5 * Math.sin(Math.acos(Math.max(-1, Math.min(1, (t - 0.45) * 1.15)))));
            halfW = Math.max(6.0, halfW);
            for (int x = (int) Math.round(24 - halfW); x <= (int) Math.round(24 + halfW); x++) {
                double nx = (x - 24.0) / halfW;
                double ny = (t - 0.42) * 1.3;
                double nz = Math.sqrt(Math.max(0.0, 1.0 - Math.min(1.0, nx * nx * 0.7 + ny * ny * 0.4)));
                double lit = 0.42 + 0.46 * (-0.65 * nx - 0.45 * ny + 0.45 * nz);
                int col = quantize(lit, CORK, x, y, true);
                // Woven burlap texture
                if ((x % 4 == 0 && y % 4 == 0) && t > 0.22) col = CORK[3];
                body.set(x, y, col);
            }
        }
        // Colored patch label on front of sack
        body.fillRoundRect(16, 22, 16, 13, 3, magic[3]);
        body.fillRoundRect(17, 23, 14, 11, 2, magic[2]);
        // Emblem inside patch
        if ("star".equals(emblem)) {
            body.sparkle(24, 28, 4, magic[0]);
            body.fillCircle(24, 28, 2.0, WHITE);
        } else if ("bolt".equals(emblem)) {
            body.fillPoly(new int[]{25, 20, 24, 23, 28, 24}, new int[]{24, 29, 29, 33, 28, 28}, WHITE);
        } else {
            body.fillPoly(new int[]{24, 20, 24, 28}, new int[]{24, 30, 33, 30}, magic[0]);
            body.set(23, 28, WHITE);
        }
        // Rope tie at sack neck
        body.fillRect(16, 15, 16, 3, LEATHER[2]);
        body.hline(16, 31, 15, LEATHER[0]);
        body.hline(16, 31, 17, LEATHER[4]);
        body.outline4(INK);
        c.blit(body);

        c.sparkle(15, 12, 2, magic[0]);
        return c;
    }

    // ---- Craggy Ore Matrix with embedded jagged gleaming metal crystal veins ----
    private static PixelCanvas48 oreNode(int[] rock, int[] metal) {
        PixelCanvas48 c = rockChunk(rock, false);
        // Embedded jagged crystalline metallic seams (recessed crevice shadow + bright metallic facets)
        int[][][] shards = {
                {{12, 17, 23, 20, 14}, {17, 10, 13, 21, 21}},
                {{27, 35, 40, 34, 26}, {18, 13, 19, 25, 23}},
                {{16, 24, 30, 25, 17}, {30, 26, 31, 37, 35}},
                {{22, 27, 26, 21}, {18, 17, 23, 22}}
        };
        PixelCanvas48 veins = create();
        for (int[][] s : shards) {
            veins.shadePoly(s[0], s[1], metal, -0.7, -0.7, false);
            veins.line(s[0][0] + 1, s[1][0], s[0][1], s[1][1] + 1, WHITE);
        }
        // Subtle crevice outline in deep rock tone so veins sit naturally embedded in rock
        veins.outline4(rock[4]);
        c.blit(veins);
        c.outline4(INK);
        c.sparkle(17, 11, 2, metal[0]);
        c.sparkle(36, 14, 2, metal[0]);
        return c;
    }

    // ---- Heavy 3D Isometric Smelted Metal Ingot Bar ----
    private static PixelCanvas48 metalBar(int[] metal) {
        PixelCanvas48 c = create();
        // Beveled 3D trapezoidal ingot seen in crisp 3/4 view
        // Top flat gleaming face
        int[] topX = {14, 34, 38, 18};
        int[] topY = {15, 13, 21, 24};
        c.shadePoly(topX, topY, metal, -0.7, -0.7, true);
        // Left sloped bevel face (bright catchlight)
        int[] leftX = {8, 14, 18, 10};
        int[] leftY = {26, 15, 24, 34};
        c.shadePoly(leftX, leftY, metal, -0.8, -0.5, false);
        // Front long sloped face (mid-shadow)
        int[] frontX = {10, 18, 38, 41};
        int[] frontY = {34, 24, 21, 30};
        c.shadePoly(frontX, frontY, metal, -0.2, -0.9, true);
        // Bottom dark base strip
        int[] botX = {10, 41, 39, 12};
        int[] botY = {34, 30, 34, 37};
        c.fillPoly(botX, botY, metal[4]);

        // Crisp bevel ridge highlights
        c.line(14, 15, 34, 13, WHITE);
        c.line(14, 15, 18, 24, WHITE);
        c.line(18, 24, 38, 21, metal[0]);
        c.line(10, 34, 18, 24, metal[3]);
        // Foundry diamond stamp on top face
        c.fillPoly(new int[]{23, 26, 29, 26}, new int[]{18, 16, 18, 20}, metal[3]);
        c.line(23, 18, 26, 16, metal[4]);
        c.line(26, 20, 29, 18, metal[0]);
        // Diagonal metallic specular sheen across top face
        c.line(19, 16, 23, 22, WHITE);
        c.line(20, 16, 24, 22, metal[0]);

        c.outline4(INK);
        c.sparkle(15, 15, 3, metal[0]);
        return c;
    }
}
