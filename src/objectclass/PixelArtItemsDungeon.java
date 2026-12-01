package objectclass;

import static objectclass.PixelCanvas48.*;

/**
 * Native 48x48 pixel-art painters for potions, faceted gems, ancient relic,
 * all 6 biome-themed dungeon keys, and all 5 biome-themed travel tickets (20 items).
 */
final class PixelArtItemsDungeon {
    private PixelArtItemsDungeon() {}

    static PixelCanvas48 render(String key) {
        switch (key) {
            case "potion_red": return potion(RED, "heart");
            case "potion_blue": return potion(BLUE, "star");
            case "potion_orange": return potion(ORANGE, "flame");
            case "potion_purple": return potion(PURPLE, "moon");

            case "gem_quartz": return quartzCluster();
            case "gem_amethyst": return facetedGem(PURPLE, true);
            case "gem_frost": return facetedGem(ICE, false);
            case "gem_ruby": return facetedGem(RED, true);
            case "ancient_relic": return ancientRelic();

            case "key_gold": return dungeonKey(GOLD, null, "classic");
            case "key_forest": return dungeonKey(COPPER, LEAF, "forest");
            case "key_winter": return dungeonKey(ICE, null, "winter");
            case "key_cave": return dungeonKey(STONE, PURPLE, "cave");
            case "key_cliff": return dungeonKey(IRON, RED, "cliff");
            case "key_desert": return dungeonKey(GOLD, TEAL, "desert");

            case "ticket_forest": return ticket(PARCHMENT, LEAF, "leaf");
            case "ticket_winter": return ticket(ICE, BLUE, "snow");
            case "ticket_cave": return ticket(STONE, PURPLE, "gem");
            case "ticket_cliff": return ticket(IRON, RED, "crown");
            case "ticket_desert": return ticket(GOLD, TEAL, "sun");
            default: return null;
        }
    }

    // ---- Classic Alchemist's Round Glass Potion Flask with cork, glowing elixir & bubbles ----
    private static PixelCanvas48 potion(int[] liquid, String charm) {
        PixelCanvas48 c = create();
        // Tapered wooden cork stopper
        PixelCanvas48 cork = create();
        cork.shadePoly(new int[]{20, 28, 27, 21}, new int[]{5, 5, 13, 13}, CORK, -0.7, -0.6, false);
        cork.set(22, 8, CORK[4]);
        cork.set(25, 10, CORK[3]);
        cork.outline4(INK);
        c.blit(cork);

        // Glass flask silhouette (flanged lip, slender neck, bulbous round belly)
        PixelCanvas48 flask = create();
        flask.shadeCylinderV(18, 11, 12, 3, GLASS, false);
        flask.shadeCylinderV(20, 14, 8, 6, GLASS, false);
        flask.shadeEllipsoid(24, 30, 13.5, 12.2, GLASS, false);

        // Glowing swirling elixir filling lower 80% of bulb (y >= 22) with rich vibrant color
        for (int y = 22; y <= 41; y++) {
            for (int x = 11; x <= 37; x++) {
                double dx = (x - 24.0) / 11.8, dy = (y - 30.0) / 10.6;
                if (dx * dx + dy * dy <= 1.0) {
                    double nz = Math.sqrt(Math.max(0.0, 1.0 - dx * dx - dy * dy));
                    double lit = 0.36 + 0.44 * (-0.55 * dx - 0.48 * dy + 0.42 * nz);
                    // Subtle warm/bright caustic pool near lower-right of elixir
                    if (dy > 0.35 && dx > -0.10 && dx < 0.50) lit = Math.max(lit, 0.62);
                    flask.set(x, y, quantize(lit, liquid, x, y, true));
                }
            }
        }
        // Curved bright meniscus surface line on top of liquid
        flask.fillEllipse(24, 22, 8.8, 1.8, liquid[1]);
        flask.fillEllipse(23, 22, 5.4, 1.0, liquid[0]);

        // Rising elixir bubbles inside liquid
        flask.fillCircle(28, 32, 1.8, liquid[0]);
        flask.set(27, 31, WHITE);
        flask.fillCircle(21, 35, 1.3, liquid[0]);
        flask.fillCircle(25, 27, 1.2, WHITE);

        // Bold curved glass specular reflection arc along upper-left shoulder
        flask.quadCurve(15, 24, 13, 30, 16, 36, 1.2, WHITE);
        flask.quadCurve(16, 25, 14, 30, 17, 35, 0.6, GLASS[0]);
        flask.vline(21, 14, 18, WHITE);
        // Subtle right-edge glass rim reflection
        flask.quadCurve(34, 26, 35, 31, 33, 35, 0.6, GLASS[0]);

        // Decorative cord/ribbon collar tied around bottle neck
        flask.fillRect(19, 17, 10, 3, GOLD[2]);
        flask.hline(19, 28, 17, GOLD[0]);
        flask.fillCircle(24, 19, 1.8, liquid[1]);
        flask.set(24, 18, WHITE);

        flask.outline4(INK);
        c.blit(flask);
        c.sparkle(14, 21, 2, WHITE);
        return c;
    }

    // ---- Tall Hexagonal Crystal Quartz Cluster ----
    private static PixelCanvas48 quartzCluster() {
        PixelCanvas48 c = create();
        // Left angled crystal spire
        PixelCanvas48 left = create();
        left.shadePoly(new int[]{10, 14, 21, 21, 14}, new int[]{18, 13, 23, 38, 37}, ICE, -0.8, -0.6, false);
        left.line(14, 14, 17, 36, WHITE);
        left.outline4(INK);
        c.blit(left);

        // Right angled crystal spire
        PixelCanvas48 right = create();
        right.shadePoly(new int[]{38, 34, 27, 27, 34}, new int[]{20, 15, 24, 38, 37}, IRON, -0.4, -0.6, false);
        right.line(34, 16, 30, 36, ICE[0]);
        right.outline4(INK);
        c.blit(right);

        // Tall central hexagonal quartz crystal
        PixelCanvas48 main = create();
        // Left lit facet
        main.fillPoly(new int[]{24, 17, 18, 24}, new int[]{6, 15, 39, 40}, WHITE);
        // Center luminous ice facet
        main.fillPoly(new int[]{24, 21, 22, 27, 27}, new int[]{6, 16, 39, 39, 16}, ICE[1]);
        // Right cool shadow facet
        main.fillPoly(new int[]{24, 31, 30, 27}, new int[]{6, 15, 39, 39}, ICE[3]);
        // Crisp internal facet ridges
        main.line(24, 7, 21, 16, WHITE);
        main.line(21, 16, 22, 38, WHITE);
        main.line(24, 7, 27, 16, ICE[2]);
        main.line(27, 16, 27, 38, ICE[4]);
        main.outline4(INK);
        c.blit(main);

        c.sparkle(24, 8, 3, WHITE);
        c.sparkle(13, 16, 2, ICE[0]);
        return c;
    }

    // ---- Brilliant Faceted Gemstone (Amethyst, Frost Diamond, Ruby) ----
    private static PixelCanvas48 facetedGem(int[] ramp, boolean octagonal) {
        PixelCanvas48 c = create();
        if (octagonal) {
            // Classic cushion/emerald-cut RPG jewel with sharp geometric facet planes
            int[] outerX = {16, 32, 40, 40, 32, 16, 8, 8};
            int[] outerY = {8, 8, 16, 32, 40, 40, 32, 16};
            c.fillPoly(outerX, outerY, ramp[2]);
            // Top-left bright bevel facets
            c.fillPoly(new int[]{16, 32, 29, 19}, new int[]{8, 8, 15, 15}, ramp[0]);
            c.fillPoly(new int[]{8, 16, 19, 15}, new int[]{16, 8, 15, 19}, WHITE);
            c.fillPoly(new int[]{8, 15, 15, 8}, new int[]{16, 19, 29, 32}, ramp[1]);
            // Bottom-right deep shadow bevel facets
            c.fillPoly(new int[]{32, 40, 33, 29}, new int[]{8, 16, 19, 15}, ramp[2]);
            c.fillPoly(new int[]{40, 40, 33, 33}, new int[]{16, 32, 29, 19}, ramp[3]);
            c.fillPoly(new int[]{40, 32, 29, 33}, new int[]{32, 40, 33, 29}, ramp[4]);
            c.fillPoly(new int[]{32, 16, 19, 29}, new int[]{40, 40, 33, 33}, ramp[4]);
            c.fillPoly(new int[]{16, 8, 15, 19}, new int[]{40, 32, 29, 33}, ramp[3]);
            // Flat central table facet with crisp inner refraction
            c.shadePoly(new int[]{19, 29, 33, 33, 29, 19, 15, 15},
                    new int[]{15, 15, 19, 29, 33, 33, 29, 19}, ramp, -0.7, -0.7, false);
            // Crisp diagonal sheen across table
            c.line(18, 22, 24, 16, WHITE);
            c.line(19, 24, 26, 17, ramp[0]);
            // Inner facet edge accents
            c.line(19, 15, 29, 15, WHITE);
            c.line(15, 19, 19, 15, WHITE);
            c.line(33, 29, 29, 33, ramp[1]); // bottom-right bounce flash
        } else {
            // Sharp diamond-cut glacial frost gem
            c.fillPoly(new int[]{24, 10, 24, 38}, new int[]{6, 22, 42, 22}, ramp[2]);
            // 4 crisp quadrant facets
            c.fillPoly(new int[]{24, 10, 24}, new int[]{6, 22, 22}, ramp[0]);
            c.fillPoly(new int[]{24, 38, 24}, new int[]{6, 22, 22}, ramp[1]);
            c.fillPoly(new int[]{10, 24, 24}, new int[]{22, 42, 22}, ramp[2]);
            c.fillPoly(new int[]{38, 24, 24}, new int[]{22, 42, 22}, ramp[4]);
            // Inner kite table facet
            c.fillPoly(new int[]{24, 16, 24, 32}, new int[]{13, 22, 33, 22}, ramp[1]);
            c.fillPoly(new int[]{24, 16, 24}, new int[]{13, 22, 22}, WHITE);
            c.fillPoly(new int[]{32, 24, 24}, new int[]{22, 33, 22}, ramp[3]);
            c.vline(24, 7, 41, ramp[3]);
            c.vline(23, 7, 22, WHITE);
        }
        c.outline4(INK);
        c.sparkle(14, 13, 3, WHITE);
        c.sparkle(34, 33, 2, ramp[0]);
        return c;
    }

    // ---- Ornate Golden Ancient Sun-Tablet / Relic with glowing sapphire core ----
    private static PixelCanvas48 ancientRelic() {
        PixelCanvas48 c = create();
        // Stepped ancient golden sun-medallion frame
        c.shadePoly(new int[]{15, 33, 40, 40, 33, 15, 8, 8},
                new int[]{7, 7, 14, 34, 41, 41, 34, 14}, GOLD, -0.7, -0.7, true);
        // Carved inner recess & ancient rune markings
        c.fillRoundRect(12, 11, 24, 26, 4, GOLD[3]);
        c.fillRoundRect(14, 13, 20, 22, 3, GOLD[2]);
        // Sunburst corner rays carved into tablet
        c.line(15, 14, 20, 19, GOLD[0]);
        c.line(33, 14, 28, 19, GOLD[0]);
        c.line(15, 34, 20, 29, GOLD[4]);
        c.line(33, 34, 28, 29, GOLD[4]);
        // Carved rune dashes top & bottom
        c.hline(19, 29, 15, GOLD[4]);
        c.hline(19, 29, 33, GOLD[4]);
        c.hline(19, 29, 16, GOLD[0]);
        // Glowing faceted sapphire core inset in center
        PixelCanvas48 gem = create();
        gem.fillPoly(new int[]{24, 18, 24, 30}, new int[]{18, 24, 30, 24}, BLUE[2]);
        gem.fillPoly(new int[]{24, 18, 24}, new int[]{18, 24, 24}, BLUE[0]);
        gem.fillPoly(new int[]{30, 24, 24}, new int[]{24, 30, 24}, BLUE[4]);
        gem.set(22, 22, WHITE);
        gem.outline4(INK);
        c.outline4(INK);
        c.blit(gem);
        c.sparkle(22, 21, 3, WHITE);
        return c;
    }

    // ---- 6 Unique Biome-Themed Ornate Dungeon Skeleton Keys ----
    private static PixelCanvas48 dungeonKey(int[] metal, int[] accent, String theme) {
        PixelCanvas48 c = create();
        // Turned key shaft (vertical center x=22, y=19..41) + warded bit teeth jutting right
        PixelCanvas48 shaft = create();
        shaft.shadeCylinderV(20, 19, 5, 22, metal, false);
        // Turned decorative collars along shaft
        shaft.shadeCylinderV(18, 21, 9, 3, metal, false);
        shaft.shadeCylinderV(19, 38, 7, 3, metal, false);
        // Warded key bit teeth on lower-right
        shaft.shadePoly(new int[]{24, 34, 34, 30, 30, 28, 28, 33, 33, 24},
                new int[]{28, 28, 32, 32, 34, 34, 36, 36, 40, 40}, metal, -0.7, -0.7, false);
        shaft.hline(25, 33, 28, metal[0]);
        shaft.hline(25, 32, 36, metal[0]);
        // Accent inlay dot on key bit
        if (accent != null) {
            shaft.fillRect(28, 29, 3, 2, accent[1]);
        }
        shaft.outline4(INK);
        c.blit(shaft);

        // Unique sculpted key bow (top handle) per dungeon biome!
        PixelCanvas48 bow = create();
        switch (theme) {
            case "classic": {
                // Ornate trefoil / filigree golden bow
                bow.shadeEllipsoid(22, 13, 9.5, 7.5, metal, false);
                bow.fillEllipse(22, 13, 5.2, 3.6, 0);
                bow.shadeEllipsoid(22, 7, 3.6, 3.2, metal, false);
                bow.set(21, 6, WHITE);
                break;
            }
            case "forest": {
                // Woodland twin oak leaves & braided wood-bronze bow
                bow.shadeEllipsoid(22, 14, 8.2, 6.2, metal, false);
                bow.fillEllipse(22, 14, 4.2, 2.8, 0);
                bow.shadeEllipsoid(14, 11, 6.2, 3.8, accent, false);
                bow.shadeEllipsoid(30, 11, 6.2, 3.8, accent, false);
                bow.line(11, 10, 18, 12, accent[0]);
                bow.line(33, 10, 26, 12, accent[0]);
                break;
            }
            case "winter": {
                // Six-pointed frosted ice crystal snowflake bow
                bow.shadeEllipsoid(22, 13, 8.5, 8.0, metal, false);
                bow.fillCircle(22, 13, 3.6, BLUE[2]);
                bow.vline(22, 4, 22, WHITE);
                bow.hline(12, 32, 13, WHITE);
                bow.line(15, 6, 29, 20, ICE[0]);
                bow.line(29, 6, 15, 20, ICE[0]);
                bow.fillCircle(22, 13, 2.2, WHITE);
                break;
            }
            case "cave": {
                // Bat-wing dark stone bow cradling a glowing amethyst crystal
                bow.shadePoly(new int[]{8, 14, 22, 30, 36, 31, 22, 13},
                        new int[]{9, 18, 19, 18, 9, 12, 13, 12}, metal, -0.7, -0.7, false);
                bow.fillPoly(new int[]{22, 17, 22, 27}, new int[]{7, 14, 20, 14}, accent[2]);
                bow.fillPoly(new int[]{22, 17, 22}, new int[]{7, 14, 14}, accent[0]);
                bow.set(21, 11, WHITE);
                break;
            }
            case "cliff": {
                // Regal crenellated fortress crown bow with crimson ruby center
                bow.shadePoly(new int[]{12, 12, 16, 19, 22, 25, 28, 32, 32, 29, 15},
                        new int[]{19, 8, 12, 7, 12, 7, 12, 8, 19, 21, 21}, GOLD, -0.7, -0.7, false);
                bow.fillPoly(new int[]{22, 18, 22, 26}, new int[]{11, 15, 19, 15}, accent[2]);
                bow.set(21, 14, WHITE);
                break;
            }
            default: {
                // Desert solar ankh / scarab bow with glowing turquoise enamel
                bow.shadeEllipsoid(22, 12, 9.0, 7.2, metal, false);
                bow.fillEllipse(22, 12, 5.2, 4.0, accent[2]);
                bow.fillEllipse(21, 11, 3.0, 2.2, accent[0]);
                bow.set(20, 10, WHITE);
                // Horizontal solar wings bar below oval
                bow.shadeCylinderH(12, 19, 20, 4, metal, false);
                bow.hline(13, 31, 19, metal[0]);
                break;
            }
        }
        bow.outline4(INK);
        c.blit(bow);
        c.sparkle(16, 9, 2, WHITE);
        return c;
    }

    // ---- 5 Unique Biome Travel Tickets with notched stubs, perforation & emblem ----
    private static PixelCanvas48 ticket(int[] paper, int[] accent, String emblem) {
        PixelCanvas48 c = create();
        // Ticket body (x=5..42, y=12..36) with semicircular side notches & perforated tear stub
        for (int y = 12; y <= 36; y++) {
            for (int x = 5; x <= 42; x++) {
                // Semicircular notches on left (x=5, y=24) and right (x=42, y=24)
                if (Math.hypot(x - 4.5, y - 24.0) < 4.2) continue;
                if (Math.hypot(x - 42.5, y - 24.0) < 4.2) continue;
                double lit = 0.72 - 0.24 * (x - 5.0) / 37.0 - 0.18 * (y - 12.0) / 24.0;
                c.set(x, y, quantize(lit, paper, x, y, false));
            }
        }
        // Colored trim frame top & bottom
        c.hline(6, 41, 13, accent[1]);
        c.hline(6, 41, 14, accent[2]);
        c.hline(6, 41, 34, accent[2]);
        c.hline(6, 41, 35, accent[3]);

        // Perforated vertical tear line separating main pass from right stub (x=33)
        for (int y = 14; y <= 34; y += 3) {
            c.set(33, y, paper[4]);
            c.set(33, y + 1, paper[4]);
        }
        // Decorative stub barcode lines on right stub
        for (int y = 18; y <= 30; y += 3) {
            c.hline(36, 39, y, accent[3]);
        }

        // Inset emblem medallion centered at (19, 24)
        c.fillRoundRect(10, 16, 20, 16, 3, paper[4]);
        c.fillRoundRect(11, 17, 18, 14, 2, paper[0]);

        switch (emblem) {
            case "leaf":
                c.shadeEllipsoid(20, 24, 6.2, 4.2, LEAF, false);
                c.line(14, 27, 25, 21, LEAF[3]);
                c.line(16, 23, 23, 21, LEAF[0]);
                break;
            case "snow":
                c.vline(20, 18, 30, BLUE[2]);
                c.hline(14, 26, 24, BLUE[2]);
                c.line(16, 20, 24, 28, BLUE[1]);
                c.line(24, 20, 16, 28, BLUE[1]);
                c.fillCircle(20, 24, 1.8, WHITE);
                break;
            case "gem": {
                PixelCanvas48 gem = create();
                gem.fillPoly(new int[]{20, 14, 20, 26}, new int[]{18, 24, 30, 24}, PURPLE[2]);
                gem.fillPoly(new int[]{20, 14, 20}, new int[]{18, 24, 24}, PURPLE[1]);
                gem.fillPoly(new int[]{26, 20, 20}, new int[]{24, 30, 24}, PURPLE[4]);
                gem.set(18, 22, WHITE);
                gem.outline4(INK);
                c.blit(gem);
                break;
            }
            case "crown":
                c.fillPoly(new int[]{13, 14, 17, 20, 23, 26, 27, 26, 14},
                        new int[]{28, 20, 24, 19, 24, 20, 28, 29, 29}, GOLD[2]);
                c.hline(14, 26, 28, GOLD[3]);
                c.fillCircle(20, 25, 1.6, RED[2]);
                c.set(20, 24, WHITE);
                break;
            default: // sun & oasis turquoise
                c.fillCircle(20, 24, 4.5, ORANGE[2]);
                c.fillCircle(19, 23, 2.8, GOLD[0]);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4.0;
                    c.line((int) Math.round(20 + Math.cos(a) * 5.0), (int) Math.round(24 + Math.sin(a) * 5.0),
                            (int) Math.round(20 + Math.cos(a) * 6.6), (int) Math.round(24 + Math.sin(a) * 6.6), TEAL[2]);
                }
                break;
        }

        c.outline4(INK);
        return c;
    }
}
