package ui;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

/** Loads and caches the 16px UI kit from /uiassets. */
public final class UISprites {
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();
    private static final Map<String, BufferedImage> SCALED = new HashMap<>();
    private static boolean warned;

    private UISprites() {
    }

    public static BufferedImage theme(String themeKey, String part) {
        return load("theme:" + themeKey + ":" + part,
                "/uiassets/themes/" + themeKey + "_" + part + ".png");
    }

    public static BufferedImage icon(String name) {
        return load("icon:" + name, "/uiassets/icons/" + name + ".png");
    }

    /** Nearest-neighbour scaled icon, cached per size. */
    public static BufferedImage icon(String name, int size) {
        String key = name + "@" + size;
        BufferedImage cached = SCALED.get(key);
        if (cached != null) {
            return cached;
        }
        BufferedImage src = icon(name);
        if (src == null) {
            return null;
        }
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        var g = out.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(src, 0, 0, size, size, null);
        g.dispose();
        SCALED.put(key, out);
        return out;
    }

    private static BufferedImage load(String key, String path) {
        BufferedImage cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        try (InputStream in = UISprites.class.getResourceAsStream(path)) {
            if (in == null) {
                if (!warned) {
                    warned = true;
                    System.err.println("UISprites: missing " + path
                            + " (run tools/ui_kit.py and tools/build.ps1)");
                }
                CACHE.put(key, null);
                return null;
            }
            BufferedImage img = ImageIO.read(in);
            CACHE.put(key, img);
            return img;
        } catch (Exception ex) {
            System.err.println("UISprites: failed to load " + path + ": " + ex.getMessage());
            CACHE.put(key, null);
            return null;
        }
    }
}
