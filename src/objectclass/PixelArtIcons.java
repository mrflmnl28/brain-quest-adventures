package objectclass;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Native 48x48 pixel-art item icon library (1:1 exact match to the game's 48x48 tile & slot grid):
 * - Every item icon is crafted natively on an integer 48x48 pixel buffer (zero mixels, zero AA blur).
 * - Consistent crisp dark purple-ink outline (#1c1626) matching the game's world & characters.
 * - Directional 45-degree top-left lighting with 5-step hue-shifted ramps (warm highlights, cool shadows).
 */
public final class PixelArtIcons {
    private static final Map<String, BufferedImage> NATIVE_CACHE = new HashMap<>();
    private static final Map<String, BufferedImage> SCALED_CACHE = new HashMap<>();

    // Unified dark ink outline shared across all icons & world sprites
    public static final Color INK = new Color(0x1C1626);
    public static final Color WHITE = new Color(0xFFFDF2);

    private PixelArtIcons() {}

    public static BufferedImage get(String key, int size) {
        String safeKey = (key == null || key.isEmpty()) ? "stone" : key;
        if (size == PixelCanvas48.SIZE) {
            return getNative48(safeKey);
        }
        String cacheKey = safeKey + ":" + size;
        BufferedImage cached = SCALED_CACHE.get(cacheKey);
        if (cached != null) return cached;

        BufferedImage native48 = getNative48(safeKey);
        BufferedImage out;
        if (size == 24 || (size > 0 && size % 24 == 0)) {
            out = scaleNearest(native48, size, size);
        } else {
            out = scaleCrisp(native48, size, size);
        }
        SCALED_CACHE.put(cacheKey, out);
        return out;
    }

    private static BufferedImage getNative48(String key) {
        BufferedImage cached = NATIVE_CACHE.get(key);
        if (cached != null) return cached;

        PixelCanvas48 canvas = PixelArtItemsResources.render(key);
        if (canvas == null) canvas = PixelArtItemsToolsGear.render(key);
        if (canvas == null) canvas = PixelArtItemsCraftFood.render(key);
        if (canvas == null) canvas = PixelArtItemsDungeon.render(key);
        if (canvas == null) canvas = PixelArtItemsGuild.render(key);
        if (canvas == null) canvas = PixelArtCropsArtisan.render(key);
        if (canvas == null) canvas = PixelArtRanchSprites.render(key);
        if (canvas == null) canvas = PixelArtFishingGear.render(key);
        if (canvas == null) canvas = PixelArtMastery.render(key);
        if (canvas == null) canvas = PixelArtItemsResources.render("stone");

        BufferedImage img = canvas.toImage();
        NATIVE_CACHE.put(key, img);
        return img;
    }

    /** Crisp integer nearest-neighbor upscale (never anti-aliased or blurred). */
    public static BufferedImage scaleNearest(BufferedImage src, int width, int height) {
        if (src.getWidth() == width && src.getHeight() == height) return src;
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.drawImage(src, 0, 0, width, height, null);
        g.dispose();
        return out;
    }

    /** Clean resampling when a UI slot requests a non-48 size (e.g., 32px list icon or 64px preview). */
    private static BufferedImage scaleCrisp(BufferedImage src, int width, int height) {
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, width, height, null);
        g.dispose();
        return out;
    }

    /** Renders an explicit character pixel grid (WxH) into an exact native BufferedImage. */
    public static BufferedImage fromGrid(String[] rows, Map<Character, Color> pal) {
        int h = rows.length;
        int w = rows[0].length();
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            String row = rows[y];
            for (int x = 0; x < Math.min(w, row.length()); x++) {
                char ch = row.charAt(x);
                if (ch == '.' || ch == ' ') continue;
                Color c = pal.get(ch);
                if (c != null) {
                    img.setRGB(x, y, c.getRGB());
                }
            }
        }
        return img;
    }
}
