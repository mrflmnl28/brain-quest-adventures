package objectclass;

import java.awt.image.BufferedImage;

/**
 * Unified native 96x96 (2x2 tile at 48x48 pixel density) and 48x48 pixel-art
 * foliage sprites:
 * - Single cohesive lush RPG oak silhouette (green on grass, snow-dusted in winter)
 *   with smooth organic leaf-edge clusters (zero embossed circle artifacts).
 * - Matching 48x48 felled stumps, saplings, and harvestable berry bushes (with & without berries).
 */
final class PixelTreeSprites {
    private static final int INK = PixelCanvas48.INK;
    private static final int WHITE = PixelCanvas48.WHITE;

    // Cohesive painterly forest greens that harmonize with the game's grass maps
    private static final int[] OAK_LEAF = {0xFFD2F07C, 0xFF96D454, 0xFF53A13F, 0xFF2F6F3A, 0xFF1D4631};
    private static final int[] OAK_BARK = {0xFFD89A5C, 0xFFB06D37, 0xFF7F4526, 0xFF542A1E, 0xFF331818};
    private static final int[] SNOW = {0xFFFFFFFF, 0xFFE6F8FF, 0xFFBCE4F8, 0xFF84B6DC, 0xFF547EA8};
    private static final int[] RING = {0xFFFFF4D2, 0xFFF0C98E, 0xFFD09D5E, 0xFFA26D3C, 0xFF6B3E24};
    private static final int[] BUSH_LEAF = {0xFFC8EC76, 0xFF88CB4D, 0xFF49953B, 0xFF2A6436, 0xFF1A3E2C};

    private static final int[][] BAYER2 = {{0, 2}, {3, 1}};

    private PixelTreeSprites() {}

    /** Unified native 96x96 lush RPG oak tree (clean organic foliage, zero embossed circles). */
    static BufferedImage matureOak96() {
        return buildUnifiedTree96(false);
    }

    /** Unified native 96x96 snow-dusted winter oak tree (same silhouette & craft as green oak). */
    static BufferedImage matureWinter96() {
        return buildUnifiedTree96(true);
    }

    private static BufferedImage buildUnifiedTree96(boolean snowDusted) {
        Canvas c = new Canvas(96, 96);

        // 1. Sturdy naturally tapered oak trunk with flared roots (y=56..90)
        Canvas trunk = new Canvas(96, 96);
        for (int y = 55; y <= 89; y++) {
            double t = (y - 55.0) / 34.0;
            double halfW = 9.5 + (t > 0.62 ? Math.pow((t - 0.62) / 0.38, 1.45) * 10.5 : t * 2.0);
            for (int x = (int) Math.round(48 - halfW); x <= (int) Math.round(48 + halfW); x++) {
                double nx = (x - 48.0) / Math.max(1.0, halfW);
                double lit = 0.44 - 0.40 * nx;
                if (y < 66) lit -= 0.36 * (66 - y) / 11.0; // cast shadow under canopy
                int groove = Math.abs((x - 48) % 5);
                if (groove == 2 && y > 60 && y < 86) lit -= 0.16;
                else if (groove == 1 && nx < 0.15 && y > 64) lit += 0.08;
                trunk.set(x, y, quantize(lit, OAK_BARK, x, y, true));
            }
        }
        // Subtle root notches along bottom base
        trunk.fillEllipse(48, 91, 4.0, 2.8, 0);
        trunk.fillEllipse(34, 91, 2.8, 2.0, 0);
        trunk.fillEllipse(62, 91, 2.8, 2.0, 0);
        if (snowDusted) {
            // Soft dusting of snow on root shoulders
            trunk.fillEllipse(36, 86, 4.5, 2.0, SNOW[1]);
            trunk.fillEllipse(58, 86, 4.2, 1.8, SNOW[2]);
        }
        trunk.outline4(INK);
        c.blit(trunk);

        // 2. Unified organic foliage crown (smooth sculpted canopy silhouette, ZERO embossed circles!)
        Canvas canopy = new Canvas(96, 96);
        // Sculpt a natural slightly-peaked deciduous crown silhouette via implicit metaball/lobe field
        double[][] lobes = {
                {48, 18, 17, 13},   // top crown
                {33, 27, 18, 14},   // upper-left bough
                {63, 28, 18, 14},   // upper-right bough
                {24, 42, 16, 15},   // mid-left overhang
                {72, 42, 16, 15},   // mid-right overhang
                {48, 39, 25, 20},   // full central body
                {34, 52, 18, 12},   // lower-left bough
                {62, 52, 18, 12},   // lower-right bough
                {48, 54, 21, 12}    // lower-center skirt
        };
        for (int y = 4; y <= 68; y++) {
            for (int x = 6; x <= 90; x++) {
                // Organic fine leaf-edge scallop wobble along silhouette
                double edgeWobble = 0.06 * Math.sin(x * 0.42 + y * 0.18)
                        + 0.05 * Math.cos(y * 0.48 - x * 0.22);
                double field = 0.0;
                for (double[] l : lobes) {
                    double dx = (x - l[0]) / l[2];
                    double dy = (y - l[1]) / l[3];
                    double d2 = dx * dx + dy * dy;
                    if (d2 < 1.35) {
                        double v = 1.0 - d2 / 1.35;
                        field += v * v;
                    }
                }
                if (field + edgeWobble < 0.26) continue;

                // Continuous directional 45-degree sunlight across the whole unified crown
                double nx = (x - 48.0) / 38.0;
                double ny = (y - 34.0) / 30.0;
                double nz = Math.sqrt(Math.max(0.0, 1.0 - Math.min(1.0, nx * nx * 0.65 + ny * ny * 0.65)));

                // Subtle organic pixel-art leaf-tier ripple (feathered foliage edges, NOT circular blobs!)
                double leafWave = 0.09 * Math.sin(x * 0.28 + Math.sin(y * 0.22) * 1.4)
                        + 0.07 * Math.cos(y * 0.36 + x * 0.14);
                double lit = 0.44 + 0.54 * (-0.52 * nx - 0.66 * ny + 0.44 * nz) + leafWave;

                // Gentle cool shadow lip along the bottom canopy skirt
                if (y > 53) {
                    lit -= 0.26 * (y - 53.0) / 14.0;
                }

                // Crisp scattered pixel leaf flecks (1-2px organic leaf tips, never circles)
                int hash = ((x * 73856093) ^ (y * 19349663)) & 31;
                if (hash == 0 && lit > 0.55) lit += 0.10;
                else if (hash == 1 && lit < 0.48) lit -= 0.10;

                if (snowDusted) {
                    // Natural snow blanket draped over upper crown & upper bough shelves
                    double snowThreshold = 0.58 + 0.08 * Math.sin(x * 0.24) - 0.08 * nx;
                    boolean onUpperShelf = (y < 36 && lit > snowThreshold - 0.10)
                            || (y < 48 && lit > snowThreshold + 0.06);
                    if (onUpperShelf) {
                        double sLit = 0.66 - 0.28 * nx - 0.24 * ny + leafWave * 0.6;
                        canopy.set(x, y, quantize(sLit, SNOW, x, y, true));
                    } else {
                        // Slightly cooler spruce-oak winter foliage underneath the snow
                        canopy.set(x, y, quantize(lit - 0.10, OAK_LEAF, x, y, true));
                    }
                } else {
                    canopy.set(x, y, quantize(lit, OAK_LEAF, x, y, true));
                }
            }
        }
        canopy.outline4(INK);
        c.blit(canopy);
        return c.toImage();
    }

    /** Native 48x48 felled tree stump with concentric heartwood growth rings & flared roots. */
    static BufferedImage stump48(boolean winter) {
        PixelCanvas48 c = PixelCanvas48.create();
        for (int y = 19; y <= 41; y++) {
            double t = (y - 19.0) / 22.0;
            double halfW = 12.5 + (t > 0.55 ? Math.pow((t - 0.55) / 0.45, 1.35) * 6.5 : t * 1.2);
            for (int x = (int) Math.round(24 - halfW); x <= (int) Math.round(24 + halfW); x++) {
                double nx = (x - 24.0) / Math.max(1.0, halfW);
                double lit = 0.48 - 0.44 * nx - 0.10 * t;
                if (Math.abs((x - 24) % 4) == 2 && y > 22 && y < 39) lit -= 0.18;
                c.set(x, y, PixelCanvas48.quantize(lit, OAK_BARK, x, y, true));
            }
        }
        c.fillEllipse(24, 42, 3.2, 2.0, 0);
        c.fillEllipse(12, 42, 2.2, 1.5, 0);
        c.fillEllipse(36, 42, 2.2, 1.5, 0);

        for (int y = 12; y <= 26; y++) {
            for (int x = 10; x <= 38; x++) {
                double dx = (x - 24.0) / 13.5, dy = (y - 19.0) / 5.8;
                double d2 = dx * dx + dy * dy;
                if (d2 <= 1.0) {
                    double d = Math.sqrt(d2);
                    int col;
                    if (d > 0.84) col = OAK_BARK[3];
                    else if ((d > 0.62 && d < 0.72) || (d > 0.30 && d < 0.40) || d < 0.14) col = RING[3];
                    else col = (dx + dy < 0.15) ? RING[0] : RING[1];
                    c.set(x, y, col);
                }
            }
        }
        if (winter) {
            c.shadeEllipsoid(16, 17, 5.0, 2.2, SNOW, false);
            c.set(14, 16, WHITE);
        } else {
            c.shadeEllipsoid(13, 36, 3.6, 2.2, OAK_LEAF, false);
            c.set(12, 35, OAK_LEAF[0]);
        }
        c.outline4(INK);
        return c.toImage();
    }

    /** Native 48x48 crisp young sapling tree (clean organic crown, no embossed circles). */
    static BufferedImage sapling48() {
        PixelCanvas48 c = PixelCanvas48.create();
        PixelCanvas48 stem = PixelCanvas48.create();
        stem.shadeCapsule(24, 41, 24, 24, 2.3, OAK_BARK, false);
        stem.shadeEllipsoid(24, 41, 4.2, 1.8, OAK_BARK, false);
        stem.outline4(INK);
        c.blit(stem);

        PixelCanvas48 crown = PixelCanvas48.create();
        for (int y = 7; y <= 31; y++) {
            for (int x = 9; x <= 39; x++) {
                double dx = (x - 24.0) / 13.5;
                double dy = (y - 20.0) / 10.5;
                double wobble = 0.08 * Math.sin(x * 0.55 + y * 0.35);
                if (dx * dx + dy * dy + wobble <= 1.0) {
                    double nz = Math.sqrt(Math.max(0.0, 1.0 - Math.min(1.0, dx * dx * 0.7 + dy * dy * 0.7)));
                    double lit = 0.45 + 0.50 * (-0.55 * dx - 0.62 * dy + 0.45 * nz);
                    crown.set(x, y, PixelCanvas48.quantize(lit, OAK_LEAF, x, y, true));
                }
            }
        }
        crown.outline4(INK);
        c.blit(crown);
        return c.toImage();
    }

    /**
     * Native 48x48 lush, grounded, botanically detailed Berry Bush (green meadow or snow-draped winter).
     * Grounded low into the soil (y=12..44) with sculpted overlapping leaf clusters, twiggy base,
     * tight 1-2px contact occlusion directly beneath the bottom leaf skirt (zero floating shadow gap!),
     * and delicate multi-berry sprigs nestled inside foliage pockets.
     */
    static BufferedImage bush48(boolean hasBerries, boolean winter) {
        PixelCanvas48 c = PixelCanvas48.create();
        int[] leafRamp = winter
                ? new int[]{0xFF8CD6B0, 0xFF53A480, 0xFF2D7258, 0xFF1B4B3E, 0xFF11312C}
                : new int[]{0xFFCFEF74, 0xFF90D44E, 0xFF4C9E3D, 0xFF296635, 0xFF17402A};
        int foliageOutline = winter ? 0xFF142A2C : 0xFF153120;

        // 1. Tight grounded grass-contact occlusion hugging DIRECTLY under the bottom leaf skirt (y=39..44)
        //    No gap underneath -> shrub sits firmly rooted in the grass/snow!
        for (int y = 39; y <= 44; y++) {
            for (int x = 6; x <= 42; x++) {
                double dx = (x - 24.0) / 18.2;
                double dy = (y - 41.5) / 2.6;
                double d2 = dx * dx + dy * dy;
                if (d2 <= 1.0) {
                    int alpha = (d2 < 0.58) ? 0x4C : 0x26;
                    c.set(x, y, (alpha << 24) | 0x102412);
                }
            }
        }

        // 2. Sculpted multi-cluster botanical foliage silhouette (solid full body, lower & wider y=12..42)
        PixelCanvas48 bush = PixelCanvas48.create();
        // 8 layered leaf clusters including full central heart so zero hollow gaps appear
        double[][] clusters = {
                {13.0, 34.0,  9.2, 7.2, -0.14}, // lower-left grounded skirt
                {35.0, 34.0,  9.2, 7.2, -0.16}, // lower-right grounded skirt
                {24.0, 35.0, 13.0, 6.8, -0.10}, // center grounded skirt
                {24.0, 27.5, 14.0, 9.8,  0.00}, // lush solid central body
                {11.5, 25.5,  8.4, 7.4,  0.04}, // mid-left bough
                {36.5, 25.5,  8.4, 7.4, -0.04}, // mid-right bough
                {19.5, 19.5,  9.2, 7.6,  0.14}, // upper-left sunlit crown
                {29.5, 20.5,  9.0, 7.2,  0.06}  // upper-right crown
        };

        for (int y = 10; y <= 44; y++) {
            for (int x = 3; x <= 45; x++) {
                // Crisp scalloped leaf-tip perimeter wobble (organic leaf notches, never a smooth rubber oval)
                double edgeNotch = 0.09 * Math.sin(x * 0.72 + y * 0.34)
                        + 0.07 * Math.cos(y * 0.68 - x * 0.41);

                double field = 0.0;
                double bestClusterVal = -1.0;
                double bestClusterLit = 0.0;
                double bestDx = 0.0, bestDy = 0.0;

                for (double[] cl : clusters) {
                    double dx = (x - cl[0]) / cl[2];
                    double dy = (y - cl[1]) / cl[3];
                    double d2 = dx * dx + dy * dy;
                    if (d2 < 1.25) {
                        double v = 1.0 - d2 / 1.25;
                        double w = v * v;
                        field += w;
                        // Upper/front clusters gently layer over lower clusters for authentic pixel-art leaf shelves
                        double score = w + cl[4] * 0.35;
                        if (score > bestClusterVal) {
                            bestClusterVal = score;
                            bestDx = dx;
                            bestDy = dy;
                            bestClusterLit = cl[4];
                        }
                    }
                }
                if (field + edgeNotch < 0.27) continue;

                // Blend global top-left sunlight with local leaf-cluster pillowing so leaf tufts read crisply
                double gnx = (x - 24.0) / 19.0;
                double gny = (y - 26.0) / 16.0;
                double localLit = -0.42 * bestDx - 0.56 * bestDy;
                double globalLit = -0.46 * gnx - 0.50 * gny;
                double leafTexture = 0.09 * Math.sin(x * 0.62 + Math.sin(y * 0.45) * 1.6)
                        + 0.06 * Math.cos(y * 0.78 + x * 0.28);
                double lit = 0.48 + 0.34 * globalLit + 0.28 * localLit + bestClusterLit * 0.55 + leafTexture;

                // Subtle leaf-shelf shadow pocket right below upper crown tufts (y=26..30)
                if (y >= 26 && y <= 31 && bestClusterLit < 0.0 && Math.abs(x - 24) < 13) {
                    lit -= 0.14;
                }
                // Grounded dark foliage base where bush sits directly in the soil/grass
                if (y >= 38) {
                    lit -= 0.28 * (y - 37.5) / 6.0;
                }

                // Crisp 1px scattered sunlit leaf-tip flecks & shaded undergrowth pores
                int h = ((x * 73856093) ^ (y * 19349663)) & 31;
                if (h == 0 && lit > 0.54) lit += 0.14;
                else if (h == 1 && lit < 0.46) lit -= 0.12;

                if (winter) {
                    // Sculpted fresh snow cap draped naturally across the upper leafy tufts
                    double snowLine = 22.5 + 3.2 * Math.sin(x * 0.32 + 0.6) + 1.4 * Math.cos(x * 0.75);
                    if (y < snowLine && lit > 0.42) {
                        double sLit = 0.68 - 0.30 * gnx - 0.32 * bestDy + leafTexture * 0.5;
                        bush.set(x, y, PixelCanvas48.quantize(sLit, SNOW, x, y, true));
                    } else {
                        bush.set(x, y, PixelCanvas48.quantize(lit - 0.04, leafRamp, x, y, true));
                    }
                } else {
                    bush.set(x, y, PixelCanvas48.quantize(lit, leafRamp, x, y, true));
                }
            }
        }

        // 3. Soft continuous leaf-bottom outline (no protruding twig "feet" below the shrub!)
        bush.outline4(foliageOutline);
        c.blit(bush);

        // 4. Delicate natural berry sprigs nestled gently into foliage pockets (soft berry outline, zero giant black balls!)
        if (hasBerries) {
            int[] berryRamp = winter
                    ? new int[]{0xFFD6F7FF, 0xFF7AD2FF, 0xFF398AE6, 0xFF2152A8, 0xFF16346E}
                    : new int[]{0xFFFFCBD8, 0xFFFF7A9E, 0xFFE03468, 0xFF9C1B4C, 0xFF5A1132};
            int berryShadow = winter ? 0xFF14305E : 0xFF4F102C;
            // 4 natural paired/triplet berry sprigs tucked among leaves
            int[][] berries = {
                    {13, 24}, {16, 26},         // left sprig
                    {23, 19}, {26, 21}, {24, 22}, // upper-center triplet
                    {34, 25}, {31, 27},         // right sprig
                    {19, 34}, {22, 35}, {30, 34}  // lower sprigs
            };
            for (int[] b : berries) {
                int bx = b[0], by = b[1];
                // Subtle soft leaf-pocket occlusion pixel below each tiny berry
                c.set(bx, by + 2, berryShadow);
                c.set(bx + 1, by + 2, berryShadow);
                // Plump 3x3 / 4x4 small berry with warm highlight & crisp white glint
                c.set(bx - 1, by, berryRamp[2]);
                c.set(bx, by - 1, berryRamp[1]);
                c.set(bx + 1, by - 1, berryRamp[2]);
                c.set(bx, by, berryRamp[1]);
                c.set(bx + 1, by, berryRamp[3]);
                c.set(bx - 1, by + 1, berryRamp[3]);
                c.set(bx, by + 1, berryRamp[3]);
                c.set(bx + 1, by + 1, berryRamp[4]);
                c.set(bx - 1, by - 1, WHITE);
            }
        }
        return c.toImage();
    }

    /** Transparent berry-only overlay kept only as fallback (all map bushes now use full bush48 sprites). */
    static BufferedImage bushBerriesOverlay48(boolean winter) {
        PixelCanvas48 c = PixelCanvas48.create();
        int[] ramp = winter ? PixelCanvas48.BLUE : PixelCanvas48.BERRY;
        int[][] berries = {{15, 22}, {18, 24}, {25, 19}, {28, 21}, {33, 25}, {21, 31}};
        for (int[] b : berries) {
            c.set(b[0], b[1] - 1, ramp[1]);
            c.set(b[0] - 1, b[1], ramp[2]);
            c.set(b[0], b[1], ramp[1]);
            c.set(b[0] + 1, b[1], ramp[3]);
            c.set(b[0], b[1] + 1, ramp[4]);
            c.set(b[0] - 1, b[1] - 1, WHITE);
        }
        return c.toImage();
    }

    private static int quantize(double lit, int[] ramp, int x, int y, boolean dither) {
        double clamped = Math.max(0.0, Math.min(1.0, lit));
        double pos = (1.0 - clamped) * (ramp.length - 1);
        int idx;
        if (dither) {
            int base = (int) Math.floor(pos);
            double frac = pos - base;
            double thresh = (BAYER2[y & 1][x & 1] + 0.5) / 4.0;
            idx = base + (frac > thresh ? 1 : 0);
        } else {
            idx = (int) Math.round(pos);
        }
        return ramp[Math.max(0, Math.min(ramp.length - 1, idx))];
    }

    /** Minimal arbitrary-size integer pixel canvas for 96x96 sprites. */
    private static final class Canvas {
        final int w, h;
        final int[] px;

        Canvas(int w, int h) {
            this.w = w;
            this.h = h;
            this.px = new int[w * h];
        }

        void set(int x, int y, int argb) {
            if (x >= 0 && y >= 0 && x < w && y < h) px[y * w + x] = argb;
        }

        boolean isOpaque(int x, int y) {
            return x >= 0 && y >= 0 && x < w && y < h && (px[y * w + x] >>> 24) != 0;
        }

        void blit(Canvas src) {
            for (int i = 0; i < px.length; i++) {
                int c = src.px[i];
                if ((c >>> 24) != 0) px[i] = c;
            }
        }

        void fillEllipse(double cx, double cy, double rx, double ry, int col) {
            for (int y = Math.max(0, (int) Math.floor(cy - ry - 1)); y <= Math.min(h - 1, (int) Math.ceil(cy + ry + 1)); y++) {
                for (int x = Math.max(0, (int) Math.floor(cx - rx - 1)); x <= Math.min(w - 1, (int) Math.ceil(cx + rx + 1)); x++) {
                    double dx = (x - cx) / rx, dy = (y - cy) / ry;
                    if (dx * dx + dy * dy <= 1.0) set(x, y, col);
                }
            }
        }

        void outline4(int ink) {
            boolean[] mark = new boolean[w * h];
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    if (!isOpaque(x, y)) {
                        if (isOpaque(x - 1, y) || isOpaque(x + 1, y) || isOpaque(x, y - 1) || isOpaque(x, y + 1)) {
                            mark[y * w + x] = true;
                        }
                    }
                }
            }
            for (int i = 0; i < mark.length; i++) {
                if (mark[i]) px[i] = ink;
            }
        }

        BufferedImage toImage() {
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            img.setRGB(0, 0, w, h, px, 0, w);
            return img;
        }
    }
}
