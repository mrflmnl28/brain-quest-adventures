package objectclass;

import java.awt.image.BufferedImage;

/**
 * Pure integer 48x48 pixel-art raster canvas with hue-shifted 5-step color ramps,
 * ordered 2x2 Bayer dithering, directional 45-degree top-left lighting shaders,
 * and crisp pixel-exact outline passes (zero anti-aliasing, zero mixels).
 */
final class PixelCanvas48 {
    static final int SIZE = 48;

    static final int INK = 0xFF1C1626;
    static final int WHITE = 0xFFFFFDF2;

    // 5-step hue-shifted ramps: [0]=bright specular, [1]=highlight, [2]=midtone, [3]=shadow, [4]=deep shadow
    static final int[] WOOD = {0xFFF5D08E, 0xFFE4AA62, 0xFFB87438, 0xFF7D4324, 0xFF4C241B};
    static final int[] HARDWOOD = {0xFFEBAC6E, 0xFFD08346, 0xFF944729, 0xFF602721, 0xFF3A151A};
    static final int[] CORK = {0xFFF7E2B8, 0xFFDFB880, 0xFFB28450, 0xFF7C5534, 0xFF4F3323};
    static final int[] LEATHER = {0xFFD69A64, 0xFFA8663B, 0xFF784028, 0xFF4F2620, 0xFF301619};
    static final int[] STONE = {0xFFE6EDF5, 0xFFC5D0DE, 0xFF8B97AD, 0xFF59637A, 0xFF363C52};
    static final int[] COAL = {0xFFA2ABC0, 0xFF757D92, 0xFF484C5E, 0xFF2B2D3C, 0xFF1A1B26};
    static final int[] OBSIDIAN = {0xFF8B7EA0, 0xFF5D5073, 0xFF3B304D, 0xFF241B33, 0xFF151021};
    static final int[] COPPER = {0xFFFFDBA6, 0xFFFFB86B, 0xFFE37838, 0xFFA44328, 0xFF632322};
    static final int[] IRON = {0xFFFFFFFF, 0xFFE4EEF8, 0xFFB0C2D8, 0xFF6E809E, 0xFF414C69};
    static final int[] STEEL = {0xFFFFFFFF, 0xFFDCEBF8, 0xFF9EB4CE, 0xFF5D7294, 0xFF364261};
    static final int[] GOLD = {0xFFFFFBC8, 0xFFFFEE88, 0xFFF2B629, 0xFFBE7417, 0xFF783F16};
    static final int[] LEAF = {0xFFDDF78E, 0xFFAEE25E, 0xFF55AE42, 0xFF2C753C, 0xFF194631};
    static final int[] MOSS = {0xFFC0E488, 0xFF85BD52, 0xFF4A853E, 0xFF2B5934, 0xFF1A3629};
    static final int[] BERRY = {0xFFFFC8DF, 0xFFFF90BC, 0xFFDB3878, 0xFF911D59, 0xFF53123E};
    static final int[] BLUE = {0xFFD4F5FF, 0xFF8EDFFF, 0xFF3D9CF2, 0xFF235DB5, 0xFF183576};
    static final int[] ICE = {0xFFFFFFFF, 0xFFD4F7FF, 0xFF8ADBF8, 0xFF499DD4, 0xFF285F96};
    static final int[] RED = {0xFFFFC9B4, 0xFFFF8F70, 0xFFDC3B3B, 0xFF941E32, 0xFF571225};
    static final int[] PURPLE = {0xFFF3D9FF, 0xFFDCAAFF, 0xFFA254E3, 0xFF652BA6, 0xFF3B196B};
    static final int[] CLAY = {0xFFFFD3AE, 0xFFECAA7B, 0xFFC06942, 0xFF843B2A, 0xFF4E1F1D};
    static final int[] CREAM = {0xFFFFFDF0, 0xFFFFF4D2, 0xFFE2CCA0, 0xFFB09468, 0xFF765C43};
    static final int[] PARCHMENT = {0xFFFFFBE6, 0xFFF5E3BA, 0xFFD6B984, 0xFFA68556, 0xFF6E5338};
    static final int[] ORANGE = {0xFFFFF1B0, 0xFFFFD670, 0xFFF28326, 0xFFBE4D1A, 0xFF762817};
    static final int[] TEAL = {0xFFD4FFF6, 0xFF98FBE6, 0xFF31C2B2, 0xFF1C7A80, 0xFF134757};
    static final int[] GLASS = {0xFFFFFFFF, 0xFFE4F6FF, 0xFFB4DAEE, 0xFF7BA4C2, 0xFF4E7090};

    private static final int[][] BAYER2 = {
            {0, 2},
            {3, 1}
    };

    private final int[] px = new int[SIZE * SIZE];

    PixelCanvas48() {}

    static PixelCanvas48 create() {
        return new PixelCanvas48();
    }

    boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < SIZE && y < SIZE;
    }

    void set(int x, int y, int argb) {
        if (x >= 0 && y >= 0 && x < SIZE && y < SIZE) {
            px[y * SIZE + x] = argb;
        }
    }

    int get(int x, int y) {
        if (x >= 0 && y >= 0 && x < SIZE && y < SIZE) {
            return px[y * SIZE + x];
        }
        return 0;
    }

    boolean isOpaque(int x, int y) {
        return (get(x, y) >>> 24) != 0;
    }

    void clear(int x, int y) {
        set(x, y, 0);
    }

    void blit(PixelCanvas48 src) {
        for (int i = 0; i < px.length; i++) {
            int c = src.px[i];
            if ((c >>> 24) != 0) {
                px[i] = c;
            }
        }
    }

    void blitOffset(PixelCanvas48 src, int dx, int dy) {
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int c = src.get(x, y);
                if ((c >>> 24) != 0) {
                    set(x + dx, y + dy, c);
                }
            }
        }
    }

    void blitMasked(PixelCanvas48 src, PixelCanvas48 mask) {
        for (int i = 0; i < px.length; i++) {
            if ((mask.px[i] >>> 24) != 0 && (src.px[i] >>> 24) != 0) {
                px[i] = src.px[i];
            }
        }
    }

    /** Blend a pixel with alpha (0..255) over existing opaque pixel (for glass sheen/tint only). */
    void blendOver(int x, int y, int rgb, int alpha) {
        if (!inBounds(x, y)) return;
        int dst = px[y * SIZE + x];
        if ((dst >>> 24) == 0) {
            px[y * SIZE + x] = (alpha << 24) | (rgb & 0x00FFFFFF);
            return;
        }
        int sr = (rgb >> 16) & 0xFF, sg = (rgb >> 8) & 0xFF, sb = rgb & 0xFF;
        int dr = (dst >> 16) & 0xFF, dg = (dst >> 8) & 0xFF, db = dst & 0xFF;
        int inv = 255 - alpha;
        int r = (sr * alpha + dr * inv) / 255;
        int g = (sg * alpha + dg * inv) / 255;
        int b = (sb * alpha + db * inv) / 255;
        px[y * SIZE + x] = 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /** Quantize a continuous 0..1 brightness to our discrete 5-step ramp (4=dark, 0=bright). */
    static int quantize(double lit, int[] ramp, int x, int y, boolean dither) {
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
        if (idx < 0) idx = 0;
        if (idx >= ramp.length) idx = ramp.length - 1;
        return ramp[idx];
    }

    void hline(int x0, int x1, int y, int color) {
        if (x0 > x1) { int t = x0; x0 = x1; x1 = t; }
        for (int x = x0; x <= x1; x++) set(x, y, color);
    }

    void vline(int x, int y0, int y1, int color) {
        if (y0 > y1) { int t = y0; y0 = y1; y1 = t; }
        for (int y = y0; y <= y1; y++) set(x, y, color);
    }

    void fillRect(int x, int y, int w, int h, int color) {
        for (int yy = y; yy < y + h; yy++) {
            for (int xx = x; xx < x + w; xx++) {
                set(xx, yy, color);
            }
        }
    }

    void drawRect(int x, int y, int w, int h, int color) {
        hline(x, x + w - 1, y, color);
        hline(x, x + w - 1, y + h - 1, color);
        vline(x, y, y + h - 1, color);
        vline(x + w - 1, y, y + h - 1, color);
    }

    void fillRoundRect(int x, int y, int w, int h, int r, int color) {
        for (int yy = y; yy < y + h; yy++) {
            for (int xx = x; xx < x + w; xx++) {
                if (insideRoundRect(xx, yy, x, y, w, h, r)) {
                    set(xx, yy, color);
                }
            }
        }
    }

    static boolean insideRoundRect(int px, int py, int x, int y, int w, int h, int r) {
        if (px < x || py < y || px >= x + w || py >= y + h) return false;
        if (r <= 0) return true;
        int x1 = x + r;
        int x2 = x + w - 1 - r;
        int y1 = y + r;
        int y2 = y + h - 1 - r;
        int dx = 0, dy = 0;
        if (px < x1) dx = x1 - px;
        else if (px > x2) dx = px - x2;
        if (py < y1) dy = y1 - py;
        else if (py > y2) dy = py - y2;
        return dx * dx + dy * dy <= r * r + r / 2;
    }

    void line(int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0), sx = x0 < x1 ? 1 : -1;
        int dy = -Math.abs(y1 - y0), sy = y0 < y1 ? 1 : -1;
        int err = dx + dy;
        while (true) {
            set(x0, y0, color);
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 >= dy) { err += dy; x0 += sx; }
            if (e2 <= dx) { err += dx; y0 += sy; }
        }
    }

    void thickLine(double x0, double y0, double x1, double y1, double radius, int color) {
        double minX = Math.min(x0, x1) - radius - 1;
        double maxX = Math.max(x0, x1) + radius + 1;
        double minY = Math.min(y0, y1) - radius - 1;
        double maxY = Math.max(y0, y1) + radius + 1;
        double dx = x1 - x0, dy = y1 - y0;
        double len2 = dx * dx + dy * dy;
        for (int y = Math.max(0, (int) Math.floor(minY)); y <= Math.min(SIZE - 1, (int) Math.ceil(maxY)); y++) {
            for (int x = Math.max(0, (int) Math.floor(minX)); x <= Math.min(SIZE - 1, (int) Math.ceil(maxX)); x++) {
                double t = len2 < 1e-6 ? 0.0 : Math.max(0.0, Math.min(1.0, ((x - x0) * dx + (y - y0) * dy) / len2));
                double px0 = x0 + t * dx;
                double py0 = y0 + t * dy;
                double dist = Math.hypot(x - px0, y - py0);
                if (dist <= radius) {
                    set(x, y, color);
                }
            }
        }
    }

    /** Shaded cylindrical capsule (handles, rods, shafts, stems) lit from top-left 45 degrees. */
    void shadeCapsule(double x0, double y0, double x1, double y1, double radius, int[] ramp, boolean dither) {
        double minX = Math.min(x0, x1) - radius - 1;
        double maxX = Math.max(x0, x1) + radius + 1;
        double minY = Math.min(y0, y1) - radius - 1;
        double maxY = Math.max(y0, y1) + radius + 1;
        double dx = x1 - x0, dy = y1 - y0;
        double len2 = dx * dx + dy * dy;
        double len = Math.sqrt(Math.max(1e-6, len2));
        // Perpendicular pointing generally toward top-left
        double nx = -dy / len, ny = dx / len;
        if (nx * (-0.7) + ny * (-0.7) < 0) { nx = -nx; ny = -ny; }

        for (int y = Math.max(0, (int) Math.floor(minY)); y <= Math.min(SIZE - 1, (int) Math.ceil(maxY)); y++) {
            for (int x = Math.max(0, (int) Math.floor(minX)); x <= Math.min(SIZE - 1, (int) Math.ceil(maxX)); x++) {
                double t = len2 < 1e-6 ? 0.0 : Math.max(0.0, Math.min(1.0, ((x - x0) * dx + (y - y0) * dy) / len2));
                double cx = x0 + t * dx;
                double cy = y0 + t * dy;
                double rx = x - cx, ry = y - cy;
                double dist = Math.hypot(rx, ry);
                if (dist <= radius) {
                    double side = (rx * nx + ry * ny) / Math.max(0.5, radius); // +1 on lit side, -1 on shadow side
                    double lit = 0.50 + 0.42 * side + 0.08 * (1.0 - t);
                    set(x, y, quantize(lit, ramp, x, y, dither));
                }
            }
        }
    }

    void fillCircle(double cx, double cy, double r, int color) {
        fillEllipse(cx, cy, r, r, color);
    }

    void fillEllipse(double cx, double cy, double rx, double ry, int color) {
        int x0 = Math.max(0, (int) Math.floor(cx - rx - 1));
        int x1 = Math.min(SIZE - 1, (int) Math.ceil(cx + rx + 1));
        int y0 = Math.max(0, (int) Math.floor(cy - ry - 1));
        int y1 = Math.min(SIZE - 1, (int) Math.ceil(cy + ry + 1));
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                double nx = (x - cx) / rx;
                double ny = (y - cy) / ry;
                if (nx * nx + ny * ny <= 1.0) {
                    set(x, y, color);
                }
            }
        }
    }

    /** 3D ellipsoid with crisp 45-degree top-left directional lighting + subtle bounce rim. */
    void shadeEllipsoid(double cx, double cy, double rx, double ry, int[] ramp, boolean dither) {
        int x0 = Math.max(0, (int) Math.floor(cx - rx - 1));
        int x1 = Math.min(SIZE - 1, (int) Math.ceil(cx + rx + 1));
        int y0 = Math.max(0, (int) Math.floor(cy - ry - 1));
        int y1 = Math.min(SIZE - 1, (int) Math.ceil(cy + ry + 1));
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                double nx = (x - cx) / rx;
                double ny = (y - cy) / ry;
                double r2 = nx * nx + ny * ny;
                if (r2 <= 1.0) {
                    double nz = Math.sqrt(Math.max(0.0, 1.0 - r2));
                    // Light from top-left (-0.64, -0.66, 0.40)
                    double ndotl = nx * (-0.64) + ny * (-0.66) + nz * 0.40;
                    double lit = 0.44 + 0.56 * ndotl;
                    // Subtle warm bounce on far lower-right rim
                    if (r2 > 0.72 && nx > 0.2 && ny > 0.2) {
                        lit = Math.max(lit, 0.22);
                    }
                    set(x, y, quantize(lit, ramp, x, y, dither));
                }
            }
        }
    }

    /** Vertical rounded cylinder (jars, barrels, cans, chests) lit from top-left. */
    void shadeCylinderV(int x0, int y0, int w, int h, int[] ramp, boolean dither) {
        double cx = x0 + (w - 1) * 0.5;
        double halfW = Math.max(1.0, w * 0.5);
        for (int y = y0; y < y0 + h; y++) {
            double vFrac = (double) (y - y0) / Math.max(1, h - 1);
            for (int x = x0; x < x0 + w; x++) {
                double nx = (x - cx) / halfW;
                double nz = Math.sqrt(Math.max(0.0, 1.0 - Math.min(1.0, nx * nx)));
                double lit = 0.36 + 0.50 * (-0.72 * nx + 0.68 * nz) - 0.16 * vFrac;
                set(x, y, quantize(lit, ramp, x, y, dither));
            }
        }
    }

    /** Horizontal rounded cylinder (logs, bars, handles) lit from top-left. */
    void shadeCylinderH(int x0, int y0, int w, int h, int[] ramp, boolean dither) {
        double cy = y0 + (h - 1) * 0.5;
        double halfH = Math.max(1.0, h * 0.5);
        for (int y = y0; y < y0 + h; y++) {
            double ny = (y - cy) / halfH;
            double nz = Math.sqrt(Math.max(0.0, 1.0 - Math.min(1.0, ny * ny)));
            for (int x = x0; x < x0 + w; x++) {
                double hFrac = (double) (x - x0) / Math.max(1, w - 1);
                double lit = 0.36 + 0.52 * (-0.74 * ny + 0.66 * nz) - 0.14 * hFrac;
                set(x, y, quantize(lit, ramp, x, y, dither));
            }
        }
    }

    /** Scanline-fill arbitrary polygon (exact non-AA integer pixels). */
    void fillPoly(int[] xs, int[] ys, int color) {
        int n = xs.length;
        if (n < 3) return;
        int minY = SIZE, maxY = -1;
        for (int y : ys) {
            if (y < minY) minY = y;
            if (y > maxY) maxY = y;
        }
        minY = Math.max(0, minY);
        maxY = Math.min(SIZE - 1, maxY);
        double[] nodes = new double[n];
        for (int y = minY; y <= maxY; y++) {
            double sy = y + 0.5;
            int count = 0;
            for (int i = 0, j = n - 1; i < n; j = i++) {
                double yi = ys[i], yj = ys[j];
                if ((yi < sy && yj >= sy) || (yj < sy && yi >= sy)) {
                    nodes[count++] = xs[i] + (sy - yi) / (yj - yi) * (xs[j] - xs[i]);
                }
            }
            for (int i = 1; i < count; i++) {
                double v = nodes[i];
                int k = i - 1;
                while (k >= 0 && nodes[k] > v) { nodes[k + 1] = nodes[k]; k--; }
                nodes[k + 1] = v;
            }
            for (int i = 0; i + 1 < count; i += 2) {
                int xStart = Math.max(0, (int) Math.ceil(nodes[i] - 0.5));
                int xEnd = Math.min(SIZE - 1, (int) Math.floor(nodes[i + 1] - 0.5));
                for (int x = xStart; x <= xEnd; x++) {
                    set(x, y, color);
                }
            }
        }
    }

    /** Fill polygon with directional ramp shading along (dirX, dirY) across polygon bounds. */
    void shadePoly(int[] xs, int[] ys, int[] ramp, double dirX, double dirY, boolean dither) {
        int n = xs.length;
        if (n < 3) return;
        double minP = Double.MAX_VALUE, maxP = -Double.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            double p = xs[i] * dirX + ys[i] * dirY;
            if (p < minP) minP = p;
            if (p > maxP) maxP = p;
        }
        double span = Math.max(1.0, maxP - minP);

        PixelCanvas48 mask = create();
        mask.fillPoly(xs, ys, 0xFFFFFFFF);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (mask.isOpaque(x, y)) {
                    double t = (x * dirX + y * dirY - minP) / span; // 0 = dark end, 1 = light end
                    set(x, y, quantize(0.10 + 0.85 * t, ramp, x, y, dither));
                }
            }
        }
    }

    /** Draw a crisp quadratic Bezier curve with thickness. */
    void quadCurve(double x0, double y0, double cx, double cy, double x1, double y1, double radius, int color) {
        int steps = 40;
        double px0 = x0, py0 = y0;
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / steps;
            double u = 1.0 - t;
            double x = u * u * x0 + 2 * u * t * cx + t * t * x1;
            double y = u * u * y0 + 2 * u * t * cy + t * t * y1;
            if (radius <= 0.6) {
                line((int) Math.round(px0), (int) Math.round(py0), (int) Math.round(x), (int) Math.round(y), color);
            } else {
                thickLine(px0, py0, x, y, radius, color);
            }
            px0 = x;
            py0 = y;
        }
    }

    /** Draw a crisp 4-point pixel-art sparkle star. */
    void sparkle(int cx, int cy, int arm, int color) {
        set(cx, cy, WHITE);
        for (int d = 1; d <= arm; d++) {
            int c = (d == 1) ? WHITE : color;
            set(cx - d, cy, c);
            set(cx + d, cy, c);
            set(cx, cy - d, c);
            set(cx, cy + d, c);
        }
    }

    /** Crisp 1px 4-connected outer silhouette outline (classic pixel art, no bloated corners). */
    void outline4(int inkColor) {
        boolean[] mark = new boolean[SIZE * SIZE];
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (!isOpaque(x, y)) {
                    if (isOpaque(x - 1, y) || isOpaque(x + 1, y) || isOpaque(x, y - 1) || isOpaque(x, y + 1)) {
                        mark[y * SIZE + x] = true;
                    }
                }
            }
        }
        for (int i = 0; i < mark.length; i++) {
            if (mark[i]) px[i] = inkColor;
        }
    }

    /** Crisp 1px 8-connected outer silhouette outline (for slender diagonal tools/weapons). */
    void outline8(int inkColor) {
        boolean[] mark = new boolean[SIZE * SIZE];
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (!isOpaque(x, y)) {
                    boolean adj = false;
                    for (int dy = -1; dy <= 1 && !adj; dy++) {
                        for (int dx = -1; dx <= 1; dx++) {
                            if ((dx != 0 || dy != 0) && isOpaque(x + dx, y + dy)) {
                                adj = true;
                                break;
                            }
                        }
                    }
                    if (adj) mark[y * SIZE + x] = true;
                }
            }
        }
        for (int i = 0; i < mark.length; i++) {
            if (mark[i]) px[i] = inkColor;
        }
    }

    /** Add a 1px bottom-right shadow bevel inside an opaque silhouette for crisp readability. */
    void innerRimLight(int highlightColor, int shadowColor) {
        int[] copy = px.clone();
        for (int y = 1; y < SIZE - 1; y++) {
            for (int x = 1; x < SIZE - 1; x++) {
                int c = copy[y * SIZE + x];
                if ((c >>> 24) == 0 || c == INK) continue;
                boolean topOpen = (copy[(y - 1) * SIZE + x] >>> 24) == 0 || copy[(y - 1) * SIZE + x] == INK;
                boolean leftOpen = (copy[y * SIZE + (x - 1)] >>> 24) == 0 || copy[y * SIZE + (x - 1)] == INK;
                boolean botOpen = (copy[(y + 1) * SIZE + x] >>> 24) == 0 || copy[(y + 1) * SIZE + x] == INK;
                boolean rightOpen = (copy[y * SIZE + (x + 1)] >>> 24) == 0 || copy[y * SIZE + (x + 1)] == INK;
                if ((topOpen || leftOpen) && highlightColor != 0) {
                    px[y * SIZE + x] = highlightColor;
                } else if ((botOpen || rightOpen) && shadowColor != 0) {
                    px[y * SIZE + x] = shadowColor;
                }
            }
        }
    }

    /** Export exact 48x48 TYPE_INT_ARGB BufferedImage. */
    BufferedImage toImage() {
        BufferedImage img = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 0, SIZE, SIZE, px, 0, SIZE);
        return img;
    }
}
