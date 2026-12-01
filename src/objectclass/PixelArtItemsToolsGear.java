package objectclass;

import static objectclass.PixelCanvas48.*;

/**
 * Native 48x48 pixel-art painters for all 16 tools, weapons, shields,
 * adventure gear, boots, lantern, tent, and coin (27 items).
 */
final class PixelArtItemsToolsGear {
    private PixelArtItemsToolsGear() {}

    // Rustic hammered dark-iron / forged steel ramp for Tier 0 starter tools (distinct from bright Iron Tier 2)
    private static final int[] FORGED = {0xFFE8EEF6, 0xFFB8C2D2, 0xFF7B859A, 0xFF4F576A, 0xFF2F3446};

    static PixelCanvas48 render(String key) {
        switch (key) {
            case "hoe": return hoe(FORGED, 0);
            case "copper_hoe": return hoe(COPPER, 1);
            case "iron_hoe": return hoe(IRON, 2);
            case "gold_hoe": return hoe(GOLD, 3);

            case "axe_starter": return axe(FORGED, 0);
            case "copper_axe": return axe(COPPER, 1);
            case "iron_axe": return axe(IRON, 2);
            case "gold_axe": return axe(GOLD, 3);

            case "pickaxe_starter": return pickaxe(FORGED, 0);
            case "pickaxe_copper": return pickaxe(COPPER, 1);
            case "pickaxe_iron": return pickaxe(IRON, 2);
            case "pickaxe_gold": return pickaxe(GOLD, 3);

            case "watering_can": return wateringCan(STONE, 0);
            case "copper_watering_can": return wateringCan(COPPER, 1);
            case "iron_watering_can": return wateringCan(IRON, 2);
            case "gold_watering_can": return wateringCan(GOLD, 3);

            case "sword_normal": return swordNormal();
            case "steel_cutlass": return steelCutlass();
            case "emberblade": return emberblade();

            case "shield_wood": return shieldWood();
            case "shield_blue": return shieldRoyal();
            case "frost_shield": return frostShield();

            case "boots": return boots();
            case "lantern": return lantern();
            case "tent": return tent();
            case "coin_bronze": return coinBronze();
            default: return null;
        }
    }

    // ---- Shared detailed diagonal wooden tool handle with leather grip & pommel (used by Pickaxe) ----
    private static PixelCanvas48 toolHandle(int x0, int y0, int x1, int y1, int tier) {
        PixelCanvas48 h = create();
        h.shadeCapsule(x0, y0, x1, y1, 2.2, WOOD, false);
        double dx = x1 - x0, dy = y1 - y0;
        for (double t = 0.08; t <= 0.30; t += 0.07) {
            double gx = x0 + t * dx, gy = y0 + t * dy;
            h.thickLine(gx - 1.4, gy - 1.4, gx + 1.4, gy + 1.4, 1.2, LEATHER[2]);
            h.set((int) Math.round(gx - 1), (int) Math.round(gy - 1), LEATHER[0]);
        }
        int[] cap = tier >= 3 ? GOLD : (tier == 2 ? IRON : (tier == 1 ? COPPER : FORGED));
        h.shadeEllipsoid(x0, y0, 2.5, 2.5, cap, false);
        h.outline4(INK);
        return h;
    }

    // Helper: paints flush diagonal leather grip stripes strictly inside an existing wooden handle silhouette
    private static void paintFlushGripWrap(PixelCanvas48 haft, int x0, int y0, int x1, int y1) {
        double dx = x1 - x0, dy = y1 - y0;
        double len = Math.hypot(dx, dy);
        if (len < 1.0) return;
        double ux = dx / len, uy = dy / len;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (!haft.isOpaque(x, y)) continue;
                double proj = (x - x0) * ux + (y - y0) * uy;
                if (proj < 0.0 || proj > len) continue;
                double perp = -(x - x0) * uy + (y - y0) * ux; // >0 upper-left lit side, <0 lower-right shade side
                int band = ((int) Math.floor(proj)) % 3;
                int col;
                if (band == 0) {
                    col = (perp > 0.3) ? LEATHER[3] : LEATHER[4]; // recessed wrap seam
                } else {
                    col = (perp > 0.6) ? LEATHER[0] : (perp > -0.3 ? LEATHER[1] : LEATHER[2]);
                }
                haft.set(x, y, col);
            }
        }
    }

    // ---- Authentic Real-World Farm / Garden Hoe (4 tiers: Forged Starter, Copper, Iron, Gold) ----
    // Long straight ash handle -> forged eye collar -> open-throat 90-degree arm -> flat squared downward digging blade
    private static PixelCanvas48 hoe(int[] metal, int tier) {
        PixelCanvas48 c = create();

        // 1. Long straight slender ash-wood pole rising cleanly from bottom-left to upper-center
        PixelCanvas48 pole = create();
        pole.shadeCapsule(7, 42, 24, 15, 1.85, WOOD, false);
        pole.line(7, 40, 23, 15, WOOD[0]);
        pole.shadeEllipsoid(7, 42, 2.0, 2.0, WOOD, false);
        if (tier >= 1) {
            paintFlushGripWrap(pole, 9, 39, 15, 29);
        }
        pole.outline4(INK);
        c.blit(pole);

        // 2. Exposed wooden shaft top peeking cleanly out of the forged hoe eye collar
        PixelCanvas48 topStub = create();
        int[] sx = {23, 26, 28, 25};
        int[] sy = {12, 9, 11, 14};
        topStub.shadePoly(sx, sy, WOOD, -0.7, -0.7, false);
        topStub.line(24, 11, 26, 10, WOOD[0]);
        topStub.outline4(INK);
        c.blit(topStub);

        // 3. Forged Farm Hoe Head: socket eye -> sturdy angled shoulder neck -> wide flat squared downward tilling blade
        //    Creates an unmistakable open-throat L-silhouette (clearly distinct from curved Axe & twin-pointed Pickaxe!)
        PixelCanvas48 head = create();

        // Forged eye collar wrapping the wooden shaft cleanly at (24, 15) + short rear reinforcement lug
        int[] eyeX = {19, 22, 29, 26};
        int[] eyeY = {15, 11, 14, 19};
        head.shadePoly(eyeX, eyeY, metal, -0.65, -0.75, false);
        head.line(20, 15, 22, 12, metal[0]);

        // Open-throat upper arm bridging rightward from the eye to the 90-degree bent digging blade
        int[] armX = {24, 34, 41, 35, 27};
        int[] armY = {12, 11, 15, 19, 17};
        head.shadePoly(armX, armY, metal, -0.6, -0.8, false);
        head.line(25, 12, 34, 11, WHITE);
        head.line(34, 11, 40, 15, metal[0]);

        // Crisp flat squared-off rectangular tilling blade angling cleanly DOWNWARD in 3/4 perspective!
        // Wide open daylight gap between wooden pole (x~18..23) and inner blade edge (x~32..34)!
        // Top shoulder: (34, 16) -> (41, 15), Bottom razor-straight horizontal-ish chopping edge: (32, 30) -> (42, 28)
        int[] bx = {34, 41, 42, 32};
        int[] by = {16, 15, 28, 30};
        head.shadePoly(bx, by, metal, -0.5, -0.7, false);

        // Subtle 3D thickness edge along left inner side of the flat metal plate (reads as real forged plate, not blob!)
        head.line(34, 17, 32, 29, metal[4]);
        head.line(35, 17, 33, 29, metal[3]);
        // Central forged strengthening spine running down upper half of the flat blade
        head.line(37, 16, 37, 23, metal[1]);
        head.line(38, 16, 38, 23, metal[3]);

        // Razor-honed straight dirt-chopping bevel strictly clipped inside bottom edge of blade (smooth outline!)
        double ex0 = 32.0, ey0 = 30.0, ex1 = 42.0, ey1 = 28.0;
        double elen = Math.hypot(ex1 - ex0, ey1 - ey0);
        double inx = (ey1 - ey0) / elen;  // slight left tilt
        double iny = -(ex1 - ex0) / elen; // upward into blade
        for (int y = 22; y <= 31; y++) {
            for (int x = 31; x <= 43; x++) {
                if (!head.isOpaque(x, y)) continue;
                double dEdge = (x - ex0) * inx + (y - ey0) * iny;
                if (dEdge < -0.2 || dEdge > 5.0) continue;
                if (dEdge < 1.35) {
                    head.set(x, y, WHITE);       // gleaming razor-straight bottom digging edge
                } else if (dEdge < 3.1) {
                    head.set(x, y, metal[0]);    // polished ground chopping bevel
                } else if (dEdge < 4.0) {
                    head.set(x, y, metal[3]);    // crisp bevel shoulder line
                }
            }
        }

        // Rivet / tier accent on the forged eye collar
        if (tier >= 1) {
            head.set(25, 15, tier == 3 ? BLUE[1] : WHITE);
        }

        head.outline4(INK);
        c.blit(head);
        if (tier >= 2) c.sparkle(41, 28, 2, metal[0]);
        return c;
    }

    // ---- Authentic Real-World Hammer-Poll Woodcutter's Axe (4 tiers: Forged, Copper, Iron, Gold) ----
    // True real-world proportions: straight rustic wooden haft -> protruding wood eye top ->
    // distinct cylindrical forged eye collar -> square rear hammer poll -> long slender concave neck ->
    // wide swept-out flared cutting bit (tall sharp upper toe & lower beard heel).
    private static PixelCanvas48 axe(int[] metal, int tier) {
        PixelCanvas48 c = create();
        // Darker authentic forged charcoal-iron body for Tier 0 Woodcutter's Axe with bright worn steel edges
        int[] headRamp = (tier == 0)
                ? new int[]{0xFFE6ECF5, 0xFFB0BAC9, 0xFF646C7E, 0xFF3E4454, 0xFF232734}
                : metal;

        // 1. Long straight rustic wooden handle (slight 14-degree tilt so full head spans x=7..43 cleanly!)
        PixelCanvas48 haft = create();
        // Gently tapering straight wooden haft: slightly slimmer near eye (20,17), fuller toward butt (13,44)
        for (int y = 15; y <= 44; y++) {
            double t = (y - 15.0) / 29.0; // 0 at eye, 1 at butt
            double cx = 19.6 - t * 6.4;
            double halfW = 2.0 + t * 0.75;
            for (int x = (int) Math.floor(cx - halfW - 1); x <= (int) Math.ceil(cx + halfW + 1); x++) {
                double dx = (x - cx) / halfW;
                if (Math.abs(dx) > 1.0) continue;
                // Directional top-left wood cylinder lighting + subtle vertical wood-grain streaks
                double lit = 0.50 - 0.42 * dx - 0.14 * t;
                int grain = ((x * 5 + y) % 7);
                if (grain == 0) lit -= 0.12;
                else if (grain == 2 && dx < 0.0) lit += 0.08;
                haft.set(x, y, quantize(lit, WOOD, x, y, true));
            }
        }
        // Slight rounded chamfer at handle butt (13, 44)
        haft.set(11, 44, WOOD[3]);
        haft.set(16, 44, WOOD[4]);
        // Flush stitched leather hand-grip on Copper/Iron/Gold upgrades (Tier 0 stays pure rustic wood)
        if (tier >= 1) {
            paintFlushGripWrap(haft, 13, 41, 16, 31);
        }
        haft.outline4(INK);
        c.blit(haft);

        // 2. Flat-topped wooden handle stub protruding ~3px cleanly out the top of the forged eye
        PixelCanvas48 topStub = create();
        for (int y = 8; y <= 11; y++) {
            for (int x = 18; x <= 23; x++) {
                double dx = (x - 20.5) / 2.6;
                double lit = (y == 8) ? 0.68 - 0.25 * dx : 0.44 - 0.35 * dx;
                topStub.set(x, y, quantize(lit, WOOD, x, y, false));
            }
        }
        topStub.outline4(INK);
        c.blit(topStub);

        // 3. Authentic Forged Axe Head: rear hammer poll + cylindrical eye collar + long concave neck + wide flared bit
        PixelCanvas48 head = create();

        // 3a. Rear square hammer poll sticking cleanly to the left of the eye (x=8..16, y=10..15)
        int[] pollX = {8, 16, 16, 8};
        int[] pollY = {10, 11, 16, 15};
        head.shadePoly(pollX, pollY, headRamp, -0.55, -0.75, true);
        // Bright hammered steel highlight on striking face & top ridge of poll
        head.vline(8, 10, 14, headRamp[0]);
        head.vline(9, 10, 14, headRamp[1]);
        head.hline(9, 15, 11, headRamp[1]);

        // 3b. Long concave-swept neck flaring dramatically into a tall wide cutting blade (x=22..43, y=10..33)!
        // Top curve dips gently through neck (23,12)->(31,13) then sweeps UP to sharp upper toe (42,9)!
        // Bottom curve sweeps deeply concave from lower eye (23,18)->(30,21)->(35,26) down to sharp heel (39,33)!
        for (int x = 22; x <= 43; x++) {
            double u = (x - 22.0) / 21.0; // 0 at eye collar, 1 at cutting edge
            // Smooth authentic axe-blade top profile (subtle concave dip then upward sweep to toe)
            double topY = 12.2 + 0.8 * Math.sin(u * Math.PI) - 2.6 * Math.pow(u, 2.2);
            // Smooth deep concave beard bottom profile (slender neck -> dramatic downward flare to heel)
            double botY = 17.6 + 15.8 * Math.pow(u, 1.55);
            // Gentle convex cutting edge rounding on the far right (u > 0.88)
            double midY = (topY + botY) * 0.5;
            double halfSpan = (botY - topY) * 0.5;
            double maxXAtY = 43.0;
            for (int y = (int) Math.floor(topY); y <= (int) Math.ceil(botY); y++) {
                double ny = (y - midY) / Math.max(1.0, halfSpan); // -1 top toe, +1 bottom heel
                // Slight convex curve along the cutting arc: center bulges out to x=43, toe at x=42, heel at x=39.5
                double edgeX = 43.0 - 1.2 * ny * ny - (ny > 0 ? 2.2 * ny * ny : 0.0);
                if (x > edgeX) continue;
                double distFromEdge = edgeX - x;

                int col;
                if (distFromEdge < 1.15) {
                    col = WHITE;           // razor-sharp honed cutting arc
                } else if (distFromEdge < 3.2) {
                    col = headRamp[0];     // crisp ground bevel strip along full tall edge
                } else if (distFromEdge < 4.2) {
                    col = headRamp[3];     // subtle grind shoulder transition
                } else {
                    // Forged matte iron/copper blade cheek with subtle hammered patina & top-left light
                    double lit = 0.44 - 0.24 * ny - 0.14 * u;
                    if (y - topY < 1.5) lit += 0.20; // sunlit upper blade spine
                    int patina = ((x * 37 + y * 53) ^ (x * 11)) & 15;
                    if (patina == 0 && tier == 0) lit += 0.22; // authentic scuffed steel glint like real iron!
                    else if (patina == 1) lit -= 0.10;
                    col = quantize(lit, headRamp, x, y, true);
                }
                head.set(x, y, col);
            }
        }

        // 3c. Distinct thick cylindrical forged eye collar wrapping the wooden shaft (x=16..23, y=10..19)
        for (int y = 10; y <= 19; y++) {
            double ty = (y - 10.0) / 9.0;
            double cx = 20.0 - ty * 0.6;
            for (int x = (int) Math.round(cx - 3.6); x <= (int) Math.round(cx + 3.6); x++) {
                double dx = (x - cx) / 3.6;
                double lit = 0.56 - 0.36 * dx - 0.18 * ty;
                if (y == 10 || y == 11) lit += 0.16; // top collar rim highlight
                if (y == 18 || y == 19) lit -= 0.16; // bottom collar rim lip
                // Crisp metallic specular streak down front-left of cylindrical eye collar
                if (Math.abs(dx + 0.35) < 0.22 && y >= 11 && y <= 17) lit += 0.26;
                head.set(x, y, quantize(lit, headRamp, x, y, true));
            }
        }
        // Subtle seam line separating collar from blade neck & hammer poll
        head.vline(16, 11, 16, headRamp[4]);
        head.vline(23, 12, 18, headRamp[4]);

        if (tier >= 2) {
            head.set(20, 14, tier == 3 ? RED[1] : WHITE);
        }
        head.outline4(INK);
        c.blit(head);
        if (tier >= 2) c.sparkle(42, 11, 2, headRamp[0]);
        return c;
    }

    // ---- Miner's Balanced Pickaxe (4 tiers) ----
    private static PixelCanvas48 pickaxe(int[] metal, int tier) {
        PixelCanvas48 c = create();
        c.blit(toolHandle(8, 40, 29, 16, tier));

        PixelCanvas48 head = create();
        // Sharply tapered twin-tine miner's pickaxe arc
        int[] px = {10, 18, 28, 36, 41, 39, 33, 27, 20, 14};
        int[] py = {12, 7, 9, 16, 30, 35, 23, 16, 12, 13};
        head.shadePoly(px, py, metal, -0.7, -0.7, true);
        // Central forged socket collar
        head.shadeEllipsoid(28, 14, 3.8, 3.8, metal, false);
        // Sharp metallic spine highlight running from tip to tip
        head.quadCurve(11, 11, 27, 8, 40, 28, 0.8, WHITE);
        head.quadCurve(15, 12, 26, 13, 37, 31, 0.7, metal[3]);
        if (tier >= 1) {
            head.fillCircle(28, 14, 1.4, tier == 3 ? PURPLE[1] : WHITE);
        }
        head.outline4(INK);
        c.blit(head);
        if (tier >= 2) c.sparkle(40, 31, 2, metal[0]);
        return c;
    }

    // ---- Classic Gardener's Watering Can with rose nozzle & sparkling droplets (4 tiers) ----
    private static PixelCanvas48 wateringCan(int[] metal, int tier) {
        PixelCanvas48 c = create();
        // Rear curved carry handle
        PixelCanvas48 handle = create();
        handle.quadCurve(29, 17, 43, 13, 41, 29, 2.0, metal[2]);
        handle.quadCurve(29, 16, 42, 12, 40, 28, 0.8, metal[0]);
        handle.quadCurve(39, 29, 37, 35, 31, 35, 1.8, metal[3]);
        // Top arched handle
        handle.quadCurve(19, 18, 25, 9, 33, 15, 1.8, metal[1]);
        handle.quadCurve(19, 17, 25, 8, 33, 14, 0.7, WHITE);
        handle.outline4(INK);
        c.blit(handle);

        // Long angled spout + perforated watering rose on the left
        PixelCanvas48 spout = create();
        spout.shadePoly(new int[]{18, 19, 10, 7}, new int[]{28, 35, 22, 19}, metal, -0.7, -0.7, false);
        spout.line(18, 28, 8, 19, WHITE);
        // Perforated rose nozzle head
        spout.shadeEllipsoid(8, 18, 4.2, 5.2, tier == 3 ? GOLD : COPPER, false);
        spout.set(6, 16, INK);
        spout.set(7, 19, INK);
        spout.set(9, 17, INK);
        spout.outline4(INK);
        c.blit(spout);

        // Cylindrical main tank body
        PixelCanvas48 body = create();
        body.shadeCylinderV(17, 18, 19, 20, metal, true);
        // Rounded bottom & top collar
        body.shadeEllipsoid(26, 38, 9.5, 2.6, metal, false);
        body.shadeEllipsoid(26, 18, 9.5, 3.0, metal, false);
        // Open water fill opening on top
        body.fillEllipse(26, 18, 6.8, 1.9, BLUE[2]);
        body.fillEllipse(25, 18, 4.5, 1.2, BLUE[0]);
        // Embossed horizontal reinforcement bands
        body.hline(17, 35, 24, metal[3]);
        body.hline(17, 35, 25, metal[0]);
        body.hline(17, 35, 33, metal[3]);
        // Vertical crisp glass-like specular shine on left tank side
        body.vline(20, 21, 35, WHITE);
        body.vline(21, 21, 35, metal[0]);
        body.outline4(INK);
        c.blit(body);

        // Sparkling water droplets emerging from nozzle
        PixelCanvas48 drops = create();
        drops.fillCircle(5, 25, 1.6, BLUE[1]);
        drops.set(4, 24, WHITE);
        drops.fillCircle(9, 29, 1.4, BLUE[1]);
        drops.set(8, 28, WHITE);
        drops.outline4(INK);
        c.blit(drops);
        return c;
    }

    // ---- Heroic Knight's Broadsword (sword_normal) ----
    private static PixelCanvas48 swordNormal() {
        PixelCanvas48 c = create();
        // Leather-wrapped diagonal grip & sapphire pommel
        PixelCanvas48 hilt = create();
        hilt.shadeCapsule(9, 39, 19, 29, 2.3, LEATHER, false);
        for (int i = 0; i < 4; i++) {
            int gx = 11 + i * 2, gy = 37 - i * 2;
            hilt.line(gx - 2, gy - 1, gx + 1, gy + 2, LEATHER[4]);
        }
        // Golden pommel housing with inset sapphire gem
        hilt.shadeEllipsoid(8, 40, 4.0, 4.0, GOLD, false);
        hilt.shadeEllipsoid(8, 40, 2.2, 2.2, BLUE, false);
        hilt.set(7, 39, WHITE);
        hilt.outline4(INK);
        c.blit(hilt);

        // Double-edged gleaming steel broadsword blade
        PixelCanvas48 blade = create();
        // Upper-left bright bevel facet
        blade.shadePoly(new int[]{18, 37, 42, 21}, new int[]{25, 6, 6, 28}, STEEL, -0.7, -0.7, false);
        // Lower-right cool shaded bevel facet
        blade.shadePoly(new int[]{21, 42, 42, 23}, new int[]{28, 6, 11, 30}, STEEL, 0.4, 0.6, false);
        // Central fuller groove & razor specular edge
        blade.line(21, 27, 38, 10, STEEL[3]);
        blade.line(22, 27, 38, 11, STEEL[4]);
        blade.line(19, 25, 37, 7, WHITE);
        blade.line(37, 7, 41, 6, WHITE);
        blade.outline4(INK);
        c.blit(blade);

        // Sweeping golden crossguard
        PixelCanvas48 guard = create();
        guard.shadePoly(new int[]{12, 16, 27, 30, 26, 14}, new int[]{22, 20, 31, 36, 37, 26}, GOLD, -0.7, -0.7, false);
        guard.fillCircle(13, 23, 2.4, GOLD[1]);
        guard.fillCircle(28, 35, 2.4, GOLD[2]);
        guard.shadeEllipsoid(20, 28, 3.2, 3.2, GOLD, false);
        guard.set(19, 27, WHITE);
        guard.outline4(INK);
        c.blit(guard);

        c.sparkle(36, 10, 3, STEEL[0]);
        return c;
    }

    // ---- Sweeping Curved Steel Cutlass with brass basket knuckle-guard ----
    private static PixelCanvas48 steelCutlass() {
        PixelCanvas48 c = create();
        // Grip + sweeping brass D-guard basket hilt
        PixelCanvas48 hilt = create();
        hilt.shadeCapsule(7, 40, 15, 32, 2.0, LEATHER, false);
        // Curved brass knuckle bow protecting hand
        hilt.quadCurve(9, 42, 20, 42, 24, 34, 1.4, GOLD[2]);
        hilt.quadCurve(9, 41, 19, 41, 23, 34, 0.6, GOLD[0]);
        hilt.shadeEllipsoid(7, 41, 2.8, 2.8, GOLD, false);
        hilt.outline4(INK);
        c.blit(hilt);

        // Long sweeping curved saber/cutlass blade reaching top-right
        PixelCanvas48 blade = create();
        int[] bx = {15, 22, 31, 39, 43, 42, 37, 29, 21, 18};
        int[] by = {29, 20, 12, 6, 5, 11, 18, 26, 32, 33};
        blade.shadePoly(bx, by, IRON, -0.7, -0.7, true);
        // Curved razor outer edge in gleaming white
        blade.quadCurve(20, 32, 35, 22, 43, 6, 1.0, WHITE);
        // Dark spine & curved fuller groove
        blade.quadCurve(17, 27, 27, 16, 40, 7, 0.8, STEEL[3]);
        blade.outline4(INK);
        c.blit(blade);

        // Swept brass crossguard shell
        PixelCanvas48 guard = create();
        guard.shadePoly(new int[]{10, 14, 24, 22}, new int[]{26, 24, 34, 37}, GOLD, -0.7, -0.7, false);
        guard.line(11, 26, 23, 35, GOLD[0]);
        guard.outline4(INK);
        c.blit(guard);

        c.sparkle(40, 9, 3, WHITE);
        return c;
    }

    // ---- Volcanic Emberblade: broad heroic blade with obsidian fuller & molten flame edge ----
    private static PixelCanvas48 emberblade() {
        PixelCanvas48 c = create();
        // Charred iron grip + glowing ember pommel
        PixelCanvas48 hilt = create();
        hilt.shadeCapsule(8, 40, 17, 31, 2.3, OBSIDIAN, false);
        hilt.shadeEllipsoid(7, 41, 3.8, 3.8, GOLD, false);
        hilt.fillCircle(7, 41, 2.0, ORANGE[0]);
        hilt.set(6, 40, WHITE);
        hilt.outline4(INK);
        c.blit(hilt);

        // Broad heroic flame-edged greatsword blade
        PixelCanvas48 blade = create();
        int[] fx = {15, 23, 25, 33, 35, 43, 42, 38, 36, 29, 27, 21};
        int[] fy = {26, 17, 18, 9, 10, 5, 13, 18, 17, 25, 24, 32};
        blade.shadePoly(fx, fy, RED, -0.6, -0.6, false);
        // Inner bright molten orange-gold flame layer
        int[] ox = {17, 36, 42, 40, 21};
        int[] oy = {26, 7, 6, 13, 30};
        blade.shadePoly(ox, oy, ORANGE, -0.7, -0.7, false);
        // Dark volcanic obsidian central spine
        blade.thickLine(20, 27, 36, 11, 1.8, OBSIDIAN[3]);
        // Glowing white-gold magma core vein running down fuller
        blade.line(20, 27, 37, 10, GOLD[0]);
        blade.line(21, 26, 36, 11, WHITE);
        // Razor flame highlights on serrations
        blade.line(17, 24, 23, 17, GOLD[0]);
        blade.line(27, 16, 33, 9, GOLD[0]);
        blade.line(36, 9, 42, 5, WHITE);
        blade.outline4(INK);
        c.blit(blade);

        // Flame-winged gilded crossguard with ruby core
        PixelCanvas48 guard = create();
        guard.shadePoly(new int[]{9, 14, 21, 28, 32, 26, 19, 12}, new int[]{22, 20, 26, 32, 37, 39, 32, 27}, GOLD, -0.7, -0.7, false);
        guard.shadeEllipsoid(19, 29, 3.2, 3.2, RED, false);
        guard.set(18, 28, WHITE);
        guard.outline4(INK);
        c.blit(guard);

        c.sparkle(41, 7, 3, GOLD[0]);
        c.set(29, 7, ORANGE[0]);
        c.set(42, 18, RED[1]);
        return c;
    }

    // ---- Wooden Round Buckler Shield (oak planks, iron riveted rim, domed steel boss) ----
    private static PixelCanvas48 shieldWood() {
        PixelCanvas48 c = create();
        // Outer iron rim ring
        c.shadeEllipsoid(24, 24, 18.0, 18.0, IRON, true);
        // Inner oak wood disk
        PixelCanvas48 wood = create();
        wood.shadeEllipsoid(24, 24, 14.2, 14.2, WOOD, true);
        // Vertical oak plank seams + wood grain highlights
        for (int px : new int[]{16, 21, 27, 32}) {
            for (int y = 10; y <= 38; y++) {
                if (wood.isOpaque(px, y)) {
                    wood.set(px, y, WOOD[4]);
                    if (wood.isOpaque(px + 1, y)) wood.set(px + 1, y, WOOD[1]);
                }
            }
        }
        wood.outline4(INK);
        c.blit(wood);

        // 8 forged iron rivets around rim
        for (int i = 0; i < 8; i++) {
            double ang = i * Math.PI / 4.0;
            int rx = (int) Math.round(24 + Math.cos(ang) * 16.0);
            int ry = (int) Math.round(24 + Math.sin(ang) * 16.0);
            c.fillCircle(rx, ry, 1.3, IRON[4]);
            c.set(rx, ry, IRON[0]);
        }

        // Domed central forged iron boss
        PixelCanvas48 boss = create();
        boss.shadeEllipsoid(24, 24, 5.8, 5.8, IRON, false);
        boss.fillCircle(22, 22, 1.5, WHITE);
        boss.outline4(INK);
        c.blit(boss);

        c.outline4(INK);
        return c;
    }

    // ---- Royal Blue Kite Shield with steel trim & golden heraldic crest ----
    private static PixelCanvas48 shieldRoyal() {
        PixelCanvas48 c = create();
        // Outer steel heater/kite silhouette
        drawHeaterMask(c, 18.0, 19.5, IRON, true);
        // Inner cobalt enamel field
        PixelCanvas48 inner = create();
        drawHeaterMask(inner, 14.2, 15.8, BLUE, true);
        // Heraldic quarter shading glint
        inner.line(14, 12, 34, 12, BLUE[0]);
        inner.outline4(INK);
        c.blit(inner);

        // Ornate golden crown/starburst crest in center
        PixelCanvas48 crest = create();
        crest.shadePoly(new int[]{24, 27, 33, 28, 30, 24, 18, 20, 15, 21},
                new int[]{13, 19, 20, 24, 31, 27, 31, 24, 20, 19}, GOLD, -0.7, -0.7, false);
        crest.fillCircle(24, 22, 2.2, GOLD[0]);
        crest.set(23, 21, WHITE);
        crest.outline4(INK);
        c.blit(crest);

        // Corner steel rivets
        c.set(11, 10, WHITE);
        c.set(37, 10, IRON[0]);
        c.set(24, 41, IRON[3]);
        c.outline4(INK);
        c.sparkle(13, 11, 2, WHITE);
        return c;
    }

    // ---- Glacial Frost Shield with frosted steel spikes & snowflake crest ----
    private static PixelCanvas48 frostShield() {
        PixelCanvas48 c = create();
        // Outer silver-ice rim
        drawHeaterMask(c, 18.0, 19.5, ICE, true);
        // Inner deep glacier field
        PixelCanvas48 inner = create();
        drawHeaterMask(inner, 14.0, 15.5, BLUE, true);
        inner.outline4(INK);
        c.blit(inner);

        // 6-branch crystalline snowflake emblem
        PixelCanvas48 flake = create();
        flake.vline(24, 13, 33, WHITE);
        flake.hline(15, 33, 23, WHITE);
        flake.line(17, 16, 31, 30, ICE[0]);
        flake.line(31, 16, 17, 30, ICE[0]);
        // Branch chevrons
        flake.line(22, 16, 24, 18, ICE[1]); flake.line(26, 16, 24, 18, ICE[1]);
        flake.line(22, 30, 24, 28, ICE[1]); flake.line(26, 30, 24, 28, ICE[1]);
        flake.line(18, 21, 20, 23, ICE[1]); flake.line(18, 25, 20, 23, ICE[1]);
        flake.line(30, 21, 28, 23, ICE[1]); flake.line(30, 25, 28, 23, ICE[1]);
        flake.fillCircle(24, 23, 2.5, WHITE);
        flake.outline4(INK);
        c.blit(flake);

        c.outline4(INK);
        c.sparkle(33, 11, 2, WHITE);
        return c;
    }

    private static void drawHeaterMask(PixelCanvas48 g, double halfW, double halfH, int[] ramp, boolean dither) {
        double topY = 24 - halfH + 2;
        double botY = 24 + halfH + 1;
        for (int y = (int) Math.floor(topY); y <= (int) Math.ceil(botY); y++) {
            double t = (y - topY) / (botY - topY); // 0 top, 1 pointed tip
            if (t < 0 || t > 1) continue;
            double w;
            if (t < 0.38) {
                w = halfW;
            } else {
                double u = (t - 0.38) / 0.62;
                w = halfW * Math.pow(Math.max(0.0, 1.0 - u * u), 0.72);
            }
            for (int x = (int) Math.round(24 - w); x <= (int) Math.round(24 + w); x++) {
                double nx = (x - 24.0) / Math.max(1.0, halfW);
                double ny = (t - 0.4) * 1.4;
                double lit = 0.56 - 0.36 * nx - 0.24 * ny;
                g.set(x, y, quantize(lit, ramp, x, y, dither));
            }
        }
    }

    // ---- Adventurer's Speed Boots (cuffed cobalt leather with golden wing trim & heavy sole) ----
    private static PixelCanvas48 boots() {
        PixelCanvas48 c = create();
        // Background boot (slightly offset up-left for depth)
        PixelCanvas48 back = create();
        drawSingleBoot(back, -4, -3, true);
        back.outline4(INK);
        c.blit(back);

        // Foreground boot (prominent, crisp golden wing emblem)
        PixelCanvas48 front = create();
        drawSingleBoot(front, 3, 2, false);
        front.outline4(INK);
        c.blit(front);
        return c;
    }

    private static void drawSingleBoot(PixelCanvas48 b, int ox, int oy, boolean darker) {
        int[] mainRamp = darker ? new int[]{BLUE[1], BLUE[2], BLUE[3], BLUE[4], BLUE[4]} : BLUE;
        // Upright boot shaft
        b.shadeCylinderV(17 + ox, 11 + oy, 13, 20, mainRamp, true);
        // Rounded toe vamp jutting left
        b.shadeEllipsoid(16 + ox, 31 + oy, 9.5, 5.6, mainRamp, true);
        b.fillRect(16 + ox, 26 + oy, 14, 9, mainRamp[2]);
        // Re-shade vamp highlight
        b.shadeEllipsoid(13 + ox, 30 + oy, 5.5, 3.4, mainRamp, false);
        b.set(11 + ox, 28 + oy, darker ? BLUE[1] : WHITE);
        // Folded golden cuff at top
        b.shadeCylinderV(16 + ox, 10 + oy, 15, 5, GOLD, false);
        b.hline(16 + ox, 30 + ox, 15 + oy, GOLD[4]);
        // Rugged stitched leather sole + heel
        b.fillRoundRect(7 + ox, 34 + oy, 24, 4, 1, LEATHER[3]);
        b.hline(8 + ox, 29 + ox, 34 + oy, LEATHER[1]);
        b.fillRect(23 + ox, 36 + oy, 8, 3, COAL[3]);
        b.hline(8 + ox, 29 + ox, 37 + oy, COAL[4]);
        // Golden speed-wing motif on foreground boot ankle
        if (!darker) {
            b.fillPoly(new int[]{23 + ox, 33 + ox, 31 + ox, 26 + ox}, new int[]{24 + oy, 18 + oy, 23 + oy, 27 + oy}, GOLD[1]);
            b.line(24 + ox, 24 + oy, 32 + ox, 19 + oy, WHITE);
            b.line(25 + ox, 26 + oy, 31 + ox, 22 + oy, GOLD[3]);
        }
    }

    // ---- Wrought-Iron Adventurer's Oil Lantern with glowing candle flame ----
    private static PixelCanvas48 lantern() {
        PixelCanvas48 c = create();
        // Top iron carry ring
        PixelCanvas48 ring = create();
        ring.fillCircle(24, 8, 4.4, COAL[1]);
        ring.fillCircle(24, 8, 2.2, 0);
        ring.set(22, 5, WHITE);
        ring.outline4(INK);
        c.blit(ring);

        // Glowing glass chamber behind iron struts
        PixelCanvas48 glow = create();
        for (int y = 17; y <= 34; y++) {
            for (int x = 15; x <= 33; x++) {
                double dx = (x - 24.0) / 9.0, dy = (y - 26.0) / 8.5;
                double d = Math.hypot(dx, dy);
                int col;
                if (d < 0.28) col = WHITE;
                else if (d < 0.55) col = GOLD[0];
                else if (d < 0.80) col = ORANGE[1];
                else col = ORANGE[2];
                glow.set(x, y, col);
            }
        }
        // Sculpted teardrop candle flame in center
        glow.fillPoly(new int[]{24, 21, 24, 27}, new int[]{20, 27, 30, 27}, WHITE);
        glow.fillRect(23, 30, 3, 4, CREAM[1]);
        // Glass specular reflections
        glow.vline(17, 19, 32, WHITE);
        glow.outline4(INK);
        c.blit(glow);

        // Wrought-iron stepped hood, corner cage bars & heavy base
        PixelCanvas48 frame = create();
        // Hood dome + wide eaves
        frame.shadePoly(new int[]{18, 30, 35, 13}, new int[]{11, 11, 17, 17}, COAL, -0.7, -0.7, false);
        frame.fillRect(12, 16, 24, 3, COAL[2]);
        frame.hline(12, 35, 16, COAL[0]);
        // Corner & side cage struts
        frame.fillRect(14, 18, 3, 17, COAL[2]);
        frame.vline(14, 18, 34, COAL[0]);
        frame.fillRect(31, 18, 3, 17, COAL[3]);
        // Heavy oil reservoir base
        frame.fillRect(12, 34, 24, 3, COAL[2]);
        frame.hline(12, 35, 34, COAL[0]);
        frame.shadePoly(new int[]{13, 35, 37, 11}, new int[]{37, 37, 41, 41}, COAL, -0.7, -0.7, false);
        frame.outline4(INK);
        c.blit(frame);

        c.sparkle(24, 23, 2, GOLD[0]);
        return c;
    }

    // ---- Cozy Expedition A-Frame Tent ----
    private static PixelCanvas48 tent() {
        PixelCanvas48 c = create();
        // Ground shadow/base mat
        c.fillRect(6, 37, 36, 4, WOOD[3]);
        c.hline(6, 41, 37, WOOD[1]);

        // Left & right sloped cobalt canvas walls
        int[] leftWallX = {24, 6, 15, 24};
        int[] leftWallY = {10, 37, 37, 22};
        int[] rightWallX = {24, 42, 33, 24};
        int[] rightWallY = {10, 37, 37, 22};
        c.shadePoly(leftWallX, leftWallY, BLUE, -0.8, -0.6, true);
        c.shadePoly(rightWallX, rightWallY, BLUE, -0.3, -0.7, true);
        // Top canvas roof triangle
        c.shadePoly(new int[]{24, 14, 34}, new int[]{10, 26, 26}, BLUE, -0.7, -0.7, true);

        // Dark sheltered interior doorway
        c.fillPoly(new int[]{24, 15, 33}, new int[]{21, 37, 37}, OBSIDIAN[4]);
        c.fillPoly(new int[]{24, 18, 30}, new int[]{24, 37, 37}, OBSIDIAN[3]);

        // Rolled-back cream-lined tent flaps framing the entrance
        c.thickLine(24, 21, 15, 37, 1.8, BLUE[0]);
        c.thickLine(24, 21, 33, 37, 1.8, BLUE[3]);
        c.line(23, 21, 14, 36, CREAM[0]);
        c.line(25, 21, 34, 36, CREAM[2]);

        // Canvas seam ribs
        c.line(24, 11, 11, 36, BLUE[0]);
        c.line(24, 11, 37, 36, BLUE[4]);

        // Wooden ridge pole & crossed top apex + guy stakes
        PixelCanvas48 wood = create();
        wood.shadeCapsule(21, 7, 27, 13, 1.4, WOOD, false);
        wood.shadeCapsule(27, 7, 21, 13, 1.4, WOOD, false);
        wood.fillRect(4, 36, 3, 5, WOOD[2]);
        wood.fillRect(41, 36, 3, 5, WOOD[3]);
        wood.outline4(INK);
        c.outline4(INK);
        c.blit(wood);
        return c;
    }

    // ---- Embossed Antique Bronze Coin in slight 3/4 relief ----
    private static PixelCanvas48 coinBronze() {
        PixelCanvas48 c = create();
        // Thick milled coin edge offset down-right for 3D depth
        c.shadeEllipsoid(26, 25, 16.0, 17.5, COPPER, false);
        // Main front face
        PixelCanvas48 face = create();
        face.shadeEllipsoid(23, 24, 15.5, 17.0, COPPER, true);
        // Recessed inner ring
        for (int y = 6; y <= 42; y++) {
            for (int x = 6; x <= 42; x++) {
                double dx = (x - 23.0) / 12.2, dy = (y - 24.0) / 13.5;
                double d = Math.hypot(dx, dy);
                if (d > 0.90 && d <= 1.04) {
                    face.set(x, y, (dx + dy < 0) ? COPPER[3] : COPPER[0]);
                }
            }
        }
        // Embossed royal star / crest motif in the center
        int[] sx = {23, 25, 31, 26, 28, 23, 18, 20, 15, 21};
        int[] sy = {14, 20, 21, 25, 32, 28, 32, 25, 21, 20};
        face.fillPoly(sx, sy, GOLD[1]);
        face.line(23, 14, 21, 20, WHITE);
        face.line(15, 21, 21, 20, GOLD[0]);
        face.line(26, 25, 28, 32, COPPER[3]);

        // Diagonal specular sheen stripe
        face.line(14, 14, 20, 10, WHITE);
        face.line(13, 17, 23, 10, COPPER[0]);
        face.outline4(INK);
        c.blit(face);
        c.outline4(INK);
        c.sparkle(14, 13, 3, GOLD[0]);
        return c;
    }
}
