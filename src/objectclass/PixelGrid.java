package objectclass;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Hand-crafted pixel-grid sprite builder for crisp, zero-mixel Stardew-grade pixel art.
 *
 * All Pillar 2-5 icons & tile sprites are authored pixel-by-pixel on native 24x24 grids
 * and scaled cleanly 2x nearest-neighbor to exact 48x48 (matching HeroSpriteRenderer's
 * 24x24 -> 48px pixel density!). Ground shadows are drawn on a SEPARATE translucent layer
 * underneath so outlines NEVER ring the shadow!
 */
final class PixelGrid {
    private PixelGrid() {}

    static Map<Character, Integer> pal(Object... kv) {
        Map<Character, Integer> m = new HashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            char key = (Character) kv[i];
            int argb = ((Number) kv[i + 1]).intValue();
            if ((argb & 0xFF000000) == 0) {
                argb |= 0xFF000000;
            }
            m.put(key, argb);
        }
        return m;
    }

    /**
     * Converts a hand-crafted 24x24 ASCII pixel grid into an exact 48x48 PixelCanvas48 (2x nearest-neighbor).
     */
    static PixelCanvas48 from24(String[] rows, Map<Character, Integer> palette) {
        return from24Shadow(rows, palette, 0, 0, 0, 0, 0);
    }

    /**
     * Converts a hand-crafted 24x24 ASCII pixel grid into a 48x48 PixelCanvas48 with an UN-OUTLINED
     * translucent pixel ground shadow underneath (in 24x24 native coordinates, matching pixel scale!).
     */
    static PixelCanvas48 from24Shadow(String[] rows, Map<Character, Integer> palette,
                                      double shCx, double shCy, double shRx, double shRy, int shArgb) {
        PixelCanvas48 c = PixelCanvas48.create();
        // 1. Soft un-outlined translucent shadow first (strictly on the 24x24 pixel grid -> 2x2 blocks)
        if (shRx > 0 && shRy > 0 && shArgb != 0) {
            for (int gy = 0; gy < 24; gy++) {
                for (int gx = 0; gx < 24; gx++) {
                    double nx = (gx + 0.5 - shCx) / shRx;
                    double ny = (gy + 0.5 - shCy) / shRy;
                    if (nx * nx + ny * ny <= 1.0) {
                        plot2x(c, gx, gy, shArgb);
                    }
                }
            }
        }
        // 2. Crisp hand-crafted sprite pixels composited cleanly on top
        int h = Math.min(24, rows.length);
        for (int gy = 0; gy < h; gy++) {
            String row = rows[gy];
            int w = Math.min(24, row.length());
            for (int gx = 0; gx < w; gx++) {
                char ch = row.charAt(gx);
                if (ch == '.' || ch == ' ') continue;
                Integer argb = palette.get(ch);
                if (argb != null) {
                    plot2x(c, gx, gy, argb);
                }
            }
        }
        return c;
    }

    /**
     * Converts a hand-crafted 16x16 ASCII pixel grid into an exact 48x48 PixelCanvas48 (3x nearest-neighbor).
     */
    static PixelCanvas48 from16(String[] rows, Map<Character, Integer> palette) {
        PixelCanvas48 c = PixelCanvas48.create();
        int h = Math.min(16, rows.length);
        for (int gy = 0; gy < h; gy++) {
            String row = rows[gy];
            int w = Math.min(16, row.length());
            for (int gx = 0; gx < w; gx++) {
                char ch = row.charAt(gx);
                if (ch == '.' || ch == ' ') continue;
                Integer argb = palette.get(ch);
                if (argb != null) {
                    c.fillRect(gx * 3, gy * 3, 3, 3, argb);
                }
            }
        }
        return c;
    }

    /**
     * Converts an arbitrary WxH pixel grid (e.g., 48x48 Coop/Barn or 48x48 Giant Crop) scaled cleanly
     * by an integer scale factor into a BufferedImage, with optional un-outlined translucent shadow.
     */
    static BufferedImage fromGridScaled(String[] rows, Map<Character, Integer> palette, int scale,
                                        double shCx, double shCy, double shRx, double shRy, int shArgb) {
        int h = rows.length;
        int w = rows[0].length();
        BufferedImage low = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        if (shRx > 0 && shRy > 0 && shArgb != 0) {
            for (int gy = 0; gy < h; gy++) {
                for (int gx = 0; gx < w; gx++) {
                    double nx = (gx + 0.5 - shCx) / shRx;
                    double ny = (gy + 0.5 - shCy) / shRy;
                    if (nx * nx + ny * ny <= 1.0) {
                        low.setRGB(gx, gy, shArgb);
                    }
                }
            }
        }
        for (int gy = 0; gy < h; gy++) {
            String row = rows[gy];
            for (int gx = 0; gx < Math.min(w, row.length()); gx++) {
                char ch = row.charAt(gx);
                if (ch == '.' || ch == ' ') continue;
                Integer argb = palette.get(ch);
                if (argb != null) {
                    low.setRGB(gx, gy, argb);
                }
            }
        }
        if (scale <= 1) return low;
        BufferedImage out = new BufferedImage(w * scale, h * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.drawImage(low, 0, 0, w * scale, h * scale, null);
        g.dispose();
        return out;
    }

    /**
     * Helper to composite a 48x48 sprite layer (with its own clean outlines) onto a soft un-outlined shadow.
     */
    static PixelCanvas48 withSoftShadow48(PixelCanvas48 sprite, double cx, double cy, double rx, double ry) {
        PixelCanvas48 out = PixelCanvas48.create();
        out.fillEllipse(cx, cy, rx, ry, 0x52181C10);
        out.blit(sprite);
        return out;
    }

    private static void plot2x(PixelCanvas48 c, int gx, int gy, int argb) {
        int px = gx * 2;
        int py = gy * 2;
        c.set(px, py, argb);
        c.set(px + 1, py, argb);
        c.set(px, py + 1, argb);
        c.set(px + 1, py + 1, argb);
    }
}
