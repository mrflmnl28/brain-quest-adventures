package objectclass;

import java.awt.image.BufferedImage;

/**
 * Native 48x48 pixel-art farming assets:
 * - Organic 4-bit auto-tiling tilled soil (dry & watered, 16 seamless neighbor masks each)
 *   with hand-dug clod borders, 3D undulating furrows, loam/pebble micro-texture, and zero harsh black outlines
 * - Delicate native 48x48 fertilizer granules (Quality Soil, Swift Mulch, Moisture Gel)
 * - Detailed native 48x48 crop growth stages (seed, sprout, mid, bush, withered, ripe Sunturnip / Dewberry / Golden Melon)
 *   using thin 1px color-harmonized botanical outlines
 * - Detailed native 48x48 carved cobblestone farm water trough
 */
final class PixelFarmSprites {
    // Organic dry loam soil ramp (lightest crest -> deepest furrow, NO harsh black)
    private static final int DRY_CREST  = 0xFFD69F68;
    private static final int DRY_LIGHT  = 0xFFC28750;
    private static final int DRY_MID    = 0xFFA76E3D;
    private static final int DRY_SHADE  = 0xFF8C572F;
    private static final int DRY_FURROW = 0xFF724323;
    private static final int DRY_DEEP   = 0xFF5D351C;
    private static final int DRY_RIM_LT = 0xFF9E693B;
    private static final int DRY_RIM_DK = 0xFF57331C;
    private static final int DRY_PEBBLE = 0xFFD9C09A;

    // Rich dark moist watered loam ramp
    private static final int WET_CREST  = 0xFF7B4E35;
    private static final int WET_LIGHT  = 0xFF69402A;
    private static final int WET_MID    = 0xFF563220;
    private static final int WET_SHADE  = 0xFF452618;
    private static final int WET_FURROW = 0xFF361C12;
    private static final int WET_DEEP   = 0xFF2B150E;
    private static final int WET_RIM_LT = 0xFF5A3724;
    private static final int WET_RIM_DK = 0xFF2E1810;
    private static final int WET_SHEEN  = 0xFF9A7D6D;

    // Color-harmonized thin botanical/fruit/stone outlines (softer & richer than pure black)
    private static final int LEAF_OUT   = 0xFF1A3E24;
    private static final int STEM_OUT   = 0xFF284824;
    private static final int WARM_OUT   = 0xFF4B2816;
    private static final int BERRY_OUT  = 0xFF192B56;
    private static final int STONE_OUT  = 0xFF2C3344;

    private static final int[] LEAF = {0xFFCFF282, 0xFF8CD452, 0xFF4FA642, 0xFF2D7637, 0xFF1D4F2D};
    private static final int[] SUN  = {0xFFFFF7B8, 0xFFFCD964, 0xFFF2AB2C, 0xFFD27718, 0xFF964A12};
    private static final int[] DEW  = {0xFFC8F3FF, 0xFF69C6FF, 0xFF3388E6, 0xFF2255B2, 0xFF19357A};
    private static final int[] MELON = {0xFFFFF6B6, 0xFFFFD85E, 0xFFF0A629, 0xFFC7741A, 0xFF8C4914};
    private static final int[] DRIED = {0xFFD8B57C, 0xFFB0844E, 0xFF825934, 0xFF583922, 0xFF3A2416};
    private static final int[] STONE = {0xFFE1E8F0, 0xFFB4C0CF, 0xFF828FA3, 0xFF596378, 0xFF3D4456};
    private static final int[] WATER = {0xFFC8F4FF, 0xFF72C9FF, 0xFF3B95EA, 0xFF2469BE, 0xFF1A498E};

    private PixelFarmSprites() {}

    /**
     * Native 48x48 organic tilled soil tile with 4-bit neighbor auto-tiling:
     * mask bits: 1=North, 2=East, 4=South, 8=West.
     */
    static BufferedImage hoeDirt48(boolean watered, int mask) {
        PixelCanvas48 c = PixelCanvas48.create();
        boolean connN = (mask & 1) != 0;
        boolean connE = (mask & 2) != 0;
        boolean connS = (mask & 4) != 0;
        boolean connW = (mask & 8) != 0;

        int crest  = watered ? WET_CREST  : DRY_CREST;
        int light  = watered ? WET_LIGHT  : DRY_LIGHT;
        int mid    = watered ? WET_MID    : DRY_MID;
        int shade  = watered ? WET_SHADE  : DRY_SHADE;
        int furrow = watered ? WET_FURROW : DRY_FURROW;
        int deep   = watered ? WET_DEEP   : DRY_DEEP;
        int rimLt  = watered ? WET_RIM_LT : DRY_RIM_LT;
        int rimDk  = watered ? WET_RIM_DK : DRY_RIM_DK;

        for (int y = 0; y < 48; y++) {
            for (int x = 0; x < 48; x++) {
                double dist = signedInsideDistance(x, y, connN, connE, connS, connW);

                if (dist < 0.0) {
                    // Subtle soft grass-contact shadow under bottom/right raised soil lip
                    if (dist >= -1.6 && ((y > 24 && !connS) || (x > 24 && !connE))) {
                        int alpha = (dist >= -0.85) ? 0x46 : 0x26;
                        c.set(x, y, (alpha << 24) | 0x1A3014);
                    } else if (dist >= -3.6 && dist <= -1.4) {
                        // Sparse tiny freshly-dug loose dirt crumbs scattered on grass edge
                        int h = hash2(x, y);
                        if ((h & 31) == 0) {
                            c.set(x, y, ((h & 64) != 0) ? mid : shade);
                        } else if ((h & 63) == 17) {
                            c.set(x, y, rimDk);
                        }
                    }
                    continue;
                }

                // Soft 1px organic earthen edge (no heavy black outline!)
                if (dist < 1.15) {
                    boolean sunlitEdge = (!connN && y < 12) || (!connW && x < 12);
                    boolean shadedEdge = (!connS && y > 35) || (!connE && x > 35);
                    if (shadedEdge) {
                        c.set(x, y, rimDk);
                    } else if (sunlitEdge) {
                        c.set(x, y, rimLt);
                    } else {
                        c.set(x, y, ((hash2(x, y) & 1) == 0) ? furrow : rimLt);
                    }
                    continue;
                }

                // 4 gently undulating horizontal plowed soil furrows per 48px tile (periodic across 48px!)
                double theta = x * (Math.PI * 2.0 / 48.0);
                double wobble = Math.sin(theta * 2.0 + 0.5) * 0.85 + Math.cos(theta * 3.0 - 0.3) * 0.35;
                double fy = ((y + wobble) % 12.0 + 12.0) % 12.0;

                int h = hash2(x, y);
                int clodNoise = (h & 7) - 3; // subtle organic bumpiness
                double fAdj = fy + clodNoise * 0.16;

                int col;
                if (fAdj < 1.5) {
                    col = deep;
                } else if (fAdj < 3.0) {
                    col = furrow;
                } else if (fAdj < 4.5) {
                    col = ((h & 12) == 0) ? crest : light;
                } else if (fAdj < 6.4) {
                    col = ((h & 15) == 0) ? light : (((h & 7) == 1) ? crest : light);
                } else if (fAdj < 9.3) {
                    col = mid;
                } else if (fAdj < 10.9) {
                    col = shade;
                } else {
                    col = furrow;
                }

                // Gentle pillowed rounding near unconnected borders so the tilled bed feels softly mounded
                if (dist < 3.2) {
                    boolean topLeftRim = (!connN && y < 12) || (!connW && x < 12);
                    boolean botRightRim = (!connS && y > 35) || (!connE && x > 35);
                    if (botRightRim && col != deep) {
                        col = (col == crest || col == light) ? mid : shade;
                    } else if (topLeftRim && col == mid && (h & 3) == 0) {
                        col = light;
                    }
                }

                // Fine 1-2px organic loam micro-texture, humus pits & tiny pebbles/moisture glints
                int tex = hash2(x * 3 + 11, y * 5 + 7) & 63;
                if (tex == 1 && dist > 3.5 && fAdj >= 3.8 && fAdj <= 8.5) {
                    // Tiny garden pebble (dry) or moist sheen highlight (watered)
                    col = watered ? WET_SHEEN : DRY_PEBBLE;
                } else if (tex == 2 || tex == 3) {
                    col = (col == deep) ? deep : furrow;
                } else if (tex == 4 || tex == 5) {
                    col = (col == deep || col == furrow) ? shade : light;
                } else if (watered && tex == 6 && fAdj >= 4.2 && fAdj <= 6.2) {
                    col = WET_SHEEN;
                }

                c.set(x, y, col);
            }
        }
        return c.toImage();
    }

    /** Computes smooth organic distance inside the tile for any 4-bit neighbor connection bitmask. */
    private static double signedInsideDistance(int x, int y, boolean connN, boolean connE, boolean connS, boolean connW) {
        // Periodic hand-dug clod ripple (exact multiples of 2*PI/48 so connected N/S/E/W seams align with zero jump!)
        double tx = x * (Math.PI * 2.0 / 48.0);
        double ty = y * (Math.PI * 2.0 / 48.0);
        double waveH = Math.sin(tx * 3.0 + 0.7) * 0.75 + Math.cos(tx * 5.0) * 0.45;
        double waveV = Math.sin(ty * 3.0 + 1.1) * 0.75 + Math.cos(ty * 5.0) * 0.45;

        double left   = connW ? -10.0 : (3.6 + waveV);
        double right  = connE ?  57.0 : (43.4 - waveV);
        double top    = connN ? -10.0 : (3.6 + waveH);
        double bottom = connS ?  57.0 : (43.4 - waveH);

        double dL = x - left;
        double dR = right - x;
        double dT = y - top;
        double dB = bottom - y;

        // Round outer corners smoothly wherever two adjacent sides are unconnected
        double cornerR = 6.2;
        if (!connN && !connW && dL < cornerR && dT < cornerR) {
            return cornerR - Math.hypot(cornerR - dL, cornerR - dT);
        }
        if (!connN && !connE && dR < cornerR && dT < cornerR) {
            return cornerR - Math.hypot(cornerR - dR, cornerR - dT);
        }
        if (!connS && !connW && dL < cornerR && dB < cornerR) {
            return cornerR - Math.hypot(cornerR - dL, cornerR - dB);
        }
        if (!connS && !connE && dR < cornerR && dB < cornerR) {
            return cornerR - Math.hypot(cornerR - dR, cornerR - dB);
        }
        return Math.min(Math.min(dL, dR), Math.min(dT, dB));
    }

    /** Delicate scattered native 48x48 fertilizer granules (kind: 1=Quality, 2=Swift, 3=Moisture). */
    static BufferedImage fertilizerOverlay48(int kind) {
        PixelCanvas48 c = PixelCanvas48.create();
        int hi, mid, sh;
        if (kind == 1) {
            hi = 0xFFFFF2A6; mid = 0xFFF0BC36; sh = 0xFF9C6B18; // Golden compost flecks
        } else if (kind == 2) {
            hi = 0xFFFFC6DA; mid = 0xFFE86694; sh = 0xFF922C54; // Rose blossom mulch
        } else {
            hi = 0xFFD8F7FF; mid = 0xFF5DC4FF; sh = 0xFF286AA8; // Translucent moisture gel droplets
        }
        int[][] spots = {
                {11, 10}, {33, 12}, {21, 18}, {38, 24},
                {10, 27}, {28, 32}, {16, 37}, {35, 38}
        };
        for (int i = 0; i < spots.length; i++) {
            int sx = spots[i][0];
            int sy = spots[i][1];
            // Soft tiny earth shadow under granule
            c.set(sx, sy + 2, 0x55221208);
            c.set(sx + 1, sy + 2, 0x55221208);
            c.set(sx, sy, hi);
            c.set(sx + 1, sy, mid);
            c.set(sx, sy + 1, mid);
            c.set(sx + 1, sy + 1, sh);
            if ((i & 1) == 0) {
                c.set(sx + 2, sy + 1, sh);
            }
        }
        return c.toImage();
    }

    /** Stage 0: Scattered freshly-sown organic seeds nestled in tiny soil dimples (48x48). */
    static BufferedImage cropSeed48() {
        PixelCanvas48 c = PixelCanvas48.create();
        int[][] seeds = {{15, 20}, {24, 16}, {32, 22}, {19, 30}, {29, 31}};
        for (int[] s : seeds) {
            int x = s[0], y = s[1];
            // Tiny soil dimple shadow
            c.fillEllipse(x, y + 1.5, 3.0, 1.5, 0x662B160A);
            // Plump tiny golden-tan seed
            c.set(x - 1, y, 0xFFF3D598);
            c.set(x, y - 1, 0xFFFFECC2);
            c.set(x, y, 0xFFD2A45E);
            c.set(x + 1, y, 0xFF9C6D34);
            c.set(x, y + 1, 0xFF7D5224);
        }
        return c.toImage();
    }

    /** Stage 1: Tender twin-leaf emerald seedling emerging from a small soil mound (48x48). */
    static BufferedImage cropSprout48() {
        PixelCanvas48 c = PixelCanvas48.create();
        c.fillEllipse(24, 34, 7.5, 2.8, 0x55201008);

        PixelCanvas48 p = PixelCanvas48.create();
        // Slender curved stem
        p.fillRect(23, 24, 3, 10, LEAF[3]);
        p.vline(23, 24, 33, LEAF[2]);
        // Left tender cotyledon leaf
        p.shadeEllipsoid(18.5, 22.5, 5.8, 3.4, LEAF, false);
        p.hline(16, 21, 22, LEAF[0]);
        // Right tender cotyledon leaf
        p.shadeEllipsoid(29.5, 21.8, 5.8, 3.4, LEAF, false);
        p.hline(27, 32, 21, LEAF[0]);
        // Tiny central unfurling bud
        p.fillEllipse(24, 21.5, 2.2, 2.6, LEAF[1]);
        p.set(23, 20, LEAF[0]);
        p.outline4(LEAF_OUT);
        c.blit(p);
        return c.toImage();
    }

    /** Stage 2: Young leafy rosette with layered overlapping leaves (48x48). */
    static BufferedImage cropMid48() {
        PixelCanvas48 c = PixelCanvas48.create();
        c.fillEllipse(24, 36, 11.0, 3.8, 0x581C1008);

        PixelCanvas48 p = PixelCanvas48.create();
        // Back side leaves
        p.shadeEllipsoid(15.5, 27.5, 6.8, 4.2, LEAF, false);
        p.shadeEllipsoid(32.5, 27.5, 6.8, 4.2, LEAF, false);
        // Central stem + upright leaves
        p.fillRect(22, 24, 4, 11, LEAF[4]);
        p.shadeEllipsoid(20.0, 21.5, 6.2, 5.2, LEAF, false);
        p.shadeEllipsoid(28.5, 22.0, 6.2, 5.0, LEAF, false);
        // Front foreground bright leaf
        p.shadeEllipsoid(24.0, 29.5, 7.0, 4.5, LEAF, false);
        // Crisp sunlit leaf midribs
        p.line(18, 20, 22, 24, LEAF[0]);
        p.line(29, 20, 25, 24, LEAF[0]);
        p.hline(21, 26, 28, LEAF[0]);
        p.outline4(LEAF_OUT);
        c.blit(p);
        return c.toImage();
    }

    /** Stage 3: Lush mature leafy garden plant ready to fruit (48x48). */
    static BufferedImage cropBush48() {
        PixelCanvas48 c = PixelCanvas48.create();
        c.fillEllipse(24, 38, 14.5, 4.6, 0x601A1008);

        PixelCanvas48 p = PixelCanvas48.create();
        // Lower spreading foliage base
        p.shadeEllipsoid(15.0, 30.0, 8.2, 5.5, LEAF, false);
        p.shadeEllipsoid(33.0, 30.0, 8.2, 5.5, LEAF, false);
        p.shadeEllipsoid(24.0, 32.0, 10.5, 5.8, LEAF, false);
        // Upper leafy crown tufts
        p.shadeEllipsoid(17.5, 21.5, 7.6, 6.2, LEAF, false);
        p.shadeEllipsoid(30.5, 21.5, 7.6, 6.2, LEAF, false);
        p.shadeEllipsoid(24.0, 17.5, 8.0, 6.2, LEAF, false);
        // Sunlit top leaf highlights & small pale blossom buds
        p.fillEllipse(21.5, 15.0, 3.6, 2.0, LEAF[0]);
        p.fillEllipse(15.5, 19.5, 2.8, 1.6, LEAF[0]);
        p.set(17, 25, 0xFFFFF4C2);
        p.set(18, 25, 0xFFFFE078);
        p.set(30, 23, 0xFFFFF4C2);
        p.set(31, 23, 0xFFFFE078);
        p.outline4(LEAF_OUT);
        c.blit(p);
        return c.toImage();
    }

    /** Ripe Sunturnip: plump golden-amber root peeking out of the earth beneath vibrant leafy tops (48x48). */
    static BufferedImage cropRipeSunturnip48() {
        PixelCanvas48 c = PixelCanvas48.create();
        c.fillEllipse(24, 38.5, 13.5, 4.2, 0x621A1008);

        // Leafy green tops fanning behind/above the bulb
        PixelCanvas48 leaves = PixelCanvas48.create();
        leaves.shadeEllipsoid(16.0, 19.0, 7.4, 4.6, LEAF, false);
        leaves.shadeEllipsoid(32.0, 19.0, 7.4, 4.6, LEAF, false);
        leaves.shadeEllipsoid(24.0, 14.5, 6.5, 5.6, LEAF, false);
        leaves.fillEllipse(22.0, 12.2, 3.0, 1.8, LEAF[0]);
        leaves.fillEllipse(14.5, 17.5, 2.8, 1.5, LEAF[0]);
        leaves.outline4(LEAF_OUT);
        c.blit(leaves);

        // Plump glowing golden Sunturnip root nestled in the soil
        PixelCanvas48 bulb = PixelCanvas48.create();
        bulb.shadeEllipsoid(24.0, 29.5, 10.2, 8.8, SUN, false);
        // Warm creamy root base & sunlit cheek glint
        bulb.fillEllipse(20.5, 25.5, 3.6, 2.4, SUN[0]);
        bulb.set(19, 24, 0xFFFFFFFF);
        bulb.hline(20, 28, 36, 0xFFFFEFC4);
        // Delicate green collar where stems meet root
        bulb.fillEllipse(24.0, 21.5, 5.0, 2.0, LEAF[2]);
        bulb.hline(21, 26, 21, LEAF[0]);
        bulb.outline4(WARM_OUT);
        c.blit(bulb);
        return c.toImage();
    }

    /** Ripe Dewberry: lush berry bush dotted with glistening sapphire Dewberries (48x48). */
    static BufferedImage cropRipeDewberry48() {
        PixelCanvas48 c = PixelCanvas48.create();
        c.fillEllipse(24, 38.5, 14.5, 4.5, 0x621A1008);

        PixelCanvas48 bush = PixelCanvas48.create();
        bush.shadeEllipsoid(14.5, 29.5, 8.4, 5.6, LEAF, false);
        bush.shadeEllipsoid(33.5, 29.5, 8.4, 5.6, LEAF, false);
        bush.shadeEllipsoid(24.0, 31.5, 10.8, 6.0, LEAF, false);
        bush.shadeEllipsoid(17.5, 21.0, 7.8, 6.2, LEAF, false);
        bush.shadeEllipsoid(30.5, 21.0, 7.8, 6.2, LEAF, false);
        bush.shadeEllipsoid(24.0, 17.0, 8.2, 6.0, LEAF, false);
        bush.fillEllipse(21.5, 14.5, 3.6, 1.8, LEAF[0]);
        bush.outline4(LEAF_OUT);
        c.blit(bush);

        // Plump glistening sapphire Dewberry clusters
        int[][] berries = {{16, 24}, {24, 20}, {32, 24}, {20, 31}, {29, 30}};
        for (int[] b : berries) {
            PixelCanvas48 berry = PixelCanvas48.create();
            berry.shadeEllipsoid(b[0], b[1], 3.8, 3.6, DEW, false);
            berry.set(b[0] - 1, b[1] - 1, 0xFFFFFFFF);
            berry.set(b[0] - 2, b[1] - 1, DEW[0]);
            berry.outline4(BERRY_OUT);
            c.blit(berry);
        }
        return c.toImage();
    }

    /** Ripe Golden Melon: big ribbed honey-gold melon resting on sprawling leafy vines (48x48). */
    static BufferedImage cropRipeGoldenMelon48() {
        PixelCanvas48 c = PixelCanvas48.create();
        c.fillEllipse(24, 38.5, 15.5, 4.8, 0x621A1008);

        // Sprawling curled melon vine leaves behind & around the melon
        PixelCanvas48 vine = PixelCanvas48.create();
        vine.shadeEllipsoid(12.5, 30.5, 6.8, 4.8, LEAF, false);
        vine.shadeEllipsoid(35.5, 30.0, 6.8, 4.8, LEAF, false);
        vine.shadeEllipsoid(18.0, 17.5, 6.2, 4.2, LEAF, false);
        vine.shadeEllipsoid(31.0, 17.8, 5.8, 4.0, LEAF, false);
        // Curled vine tendril
        vine.line(34, 18, 39, 15, LEAF[2]);
        vine.set(40, 16, LEAF[1]);
        vine.set(39, 17, LEAF[2]);
        vine.outline4(LEAF_OUT);
        c.blit(vine);

        // Big glossy ribbed Golden Melon
        PixelCanvas48 melon = PixelCanvas48.create();
        melon.shadeEllipsoid(24.0, 27.5, 11.8, 10.6, MELON, false);
        // Subtle vertical melon ribs
        for (int y = 19; y <= 35; y++) {
            double dy = (y - 27.5) / 10.6;
            double curve = Math.sqrt(Math.max(0.0, 1.0 - dy * dy));
            int rxL = (int) Math.round(24.0 - curve * 5.6);
            int rxR = (int) Math.round(24.0 + curve * 5.6);
            melon.set(rxL, y, MELON[3]);
            melon.set(rxL + 1, y, MELON[1]);
            melon.set(rxR, y, MELON[3]);
        }
        // Bright honey-gold sunlit highlight + short curly green stem cap
        melon.fillEllipse(19.5, 22.5, 3.6, 2.2, MELON[0]);
        melon.set(18, 21, 0xFFFFFFFF);
        melon.fillRect(23, 15, 3, 4, LEAF[3]);
        melon.set(23, 15, LEAF[1]);
        melon.set(25, 14, LEAF[2]);
        melon.outline4(WARM_OUT);
        c.blit(melon);
        return c.toImage();
    }

    /** Withered out-of-season crop: dried curled autumn twigs and fallen brittle leaves (48x48). */
    static BufferedImage cropWithered48() {
        PixelCanvas48 c = PixelCanvas48.create();
        c.fillEllipse(24, 36.5, 10.5, 3.4, 0x521C1008);

        PixelCanvas48 w = PixelCanvas48.create();
        // Drooping dried stems
        w.line(23, 35, 21, 24, DRIED[2]);
        w.line(24, 35, 26, 22, DRIED[3]);
        w.line(21, 24, 15, 27, DRIED[1]);
        w.line(26, 22, 33, 25, DRIED[2]);
        w.line(25, 26, 30, 32, DRIED[3]);
        // Drooping dry leaf curls
        w.shadeEllipsoid(15.0, 28.5, 3.8, 2.2, DRIED, false);
        w.shadeEllipsoid(33.0, 26.5, 3.8, 2.2, DRIED, false);
        w.shadeEllipsoid(23.5, 21.5, 3.2, 2.0, DRIED, false);
        w.outline4(WARM_OUT);
        c.blit(w);
        return c.toImage();
    }

    /** Detailed native 48x48 carved cobblestone farm water trough (replacing chunky 16x16 black-lined box). */
    static BufferedImage waterTrough48() {
        PixelCanvas48 c = PixelCanvas48.create();
        // Soft grounded grass shadow
        c.fillEllipse(24, 40, 21.5, 5.2, 0x55162412);

        PixelCanvas48 t = PixelCanvas48.create();
        // Outer carved stone basin walls (rounded stone blocks)
        t.fillRect(5, 11, 38, 29, STONE[2]);
        // Front vertical stone face with beveled courses
        t.fillRect(5, 29, 38, 11, STONE[3]);
        t.hline(6, 41, 29, STONE[4]);
        t.hline(6, 41, 34, STONE[4]);
        t.hline(6, 41, 39, STONE[4]);
        // Masonry vertical joints
        for (int jx : new int[]{14, 24, 34}) {
            t.vline(jx, 29, 34, STONE[4]);
            t.vline(jx + 1, 30, 33, STONE[2]);
        }
        for (int jx : new int[]{10, 20, 30, 38}) {
            t.vline(jx, 35, 39, STONE[4]);
        }
        // Sunlit top stone rim bevel
        t.fillRect(5, 11, 38, 5, STONE[1]);
        t.hline(6, 41, 11, STONE[0]);
        t.hline(6, 41, 12, STONE[0]);
        t.fillRect(5, 11, 5, 19, STONE[1]);
        t.vline(6, 12, 28, STONE[0]);
        t.fillRect(38, 11, 5, 19, STONE[3]);
        t.fillRect(5, 25, 38, 4, STONE[2]);
        t.hline(9, 38, 25, STONE[0]);

        // Clear sparkling aqua water interior (x=10..37, y=15..25)
        t.fillRect(10, 15, 28, 10, WATER[2]);
        t.hline(10, 37, 15, WATER[4]); // top inner lip shadow
        t.hline(10, 37, 16, WATER[3]);
        t.vline(10, 15, 24, WATER[3]);
        t.hline(10, 37, 24, WATER[1]); // bright front reflection
        // Shimmering sunlit water ripples
        t.hline(13, 19, 18, WATER[0]);
        t.hline(23, 32, 20, WATER[0]);
        t.hline(16, 22, 22, WATER[1]);
        t.set(14, 18, 0xFFFFFFFF);
        t.set(27, 20, 0xFFFFFFFF);

        // Subtle mossy corner accent
        t.set(7, 36, LEAF[3]);
        t.set(8, 37, LEAF[2]);
        t.set(9, 38, LEAF[3]);
        t.set(39, 31, LEAF[3]);
        t.set(40, 32, LEAF[2]);

        t.outline4(STONE_OUT);
        c.blit(t);
        return c.toImage();
    }

    private static int hash2(int x, int y) {
        int h = x * 374761393 + y * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return h ^ (h >>> 16);
    }
}
