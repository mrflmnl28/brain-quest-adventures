package my2dgame;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Shared sprite atlas.
 *
 * The generated manifest maps the exact resource path used by
 * {@code Entity.setup(...)} to a region in one atlas page, e.g.
 *   playerpic/FRONT/FIGHTER FRONT1
 *   monsterpics/Orc BACK1
 *
 * Returning a sub-image keeps the sheet raster shared instead of copying
 * every frame for every entity instance.
 */
public final class SpriteAtlas {
    private static final Map<String, int[]> REGIONS = new HashMap<>();
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();
    private static BufferedImage[] pages;
    private static boolean loaded;
    private static int spriteCount;

    private SpriteAtlas() {
    }

    public static synchronized BufferedImage get(String path) {
        ensureLoaded();
        if (pages == null || path == null) {
            return null;
        }
        BufferedImage cached = CACHE.get(path);
        if (cached != null) {
            return cached;
        }
        int[] region = REGIONS.get(path);
        if (region == null) {
            return null;
        }
        BufferedImage image = pages[region[0]].getSubimage(
                region[1], region[2], region[3], region[4]);
        CACHE.put(path, image);
        return image;
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        long start = System.nanoTime();
        ImageIO.setUseCache(false); // stream reads: no temp-file cache
        try (InputStream is = SpriteAtlas.class.getResourceAsStream(
                "/sprites/atlas/sprites-atlas.txt")) {
            if (is == null) {
                System.err.println("[SpriteAtlas] sprites-atlas.txt not found; file fallback will be used");
                return;
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            int pageCount = 0;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] p = line.split("\t");
                if (p[0].equals("pages")) {
                    pageCount = Integer.parseInt(p[1]);
                    pages = new BufferedImage[pageCount];
                } else if (p[0].equals("page")) {
                    int idx = Integer.parseInt(p[1]);
                    String file = p[2];
                    BufferedImage page = ImageIO.read(
                            SpriteAtlas.class.getResourceAsStream("/sprites/atlas/" + file));
                    if (page == null) {
                        System.err.println("[SpriteAtlas] missing page " + file);
                    } else {
                        pages[idx] = page;
                    }
                } else if (p[0].equals("sprites")) {
                    int count = Integer.parseInt(p[1]);
                    for (int i = 0; i < count; i++) {
                        String row = br.readLine();
                        if (row == null) {
                            break;
                        }
                        String[] s = row.split("\t");
                        if (s.length < 6) {
                            continue;
                        }
                        REGIONS.put(s[0], new int[]{
                                Integer.parseInt(s[1]),
                                Integer.parseInt(s[2]),
                                Integer.parseInt(s[3]),
                                Integer.parseInt(s[4]),
                                Integer.parseInt(s[5])
                        });
                        spriteCount++;
                    }
                }
            }
            System.out.printf(
                    "[SpriteAtlas] %d sprites in %d page(s), %.1f ms%n",
                    spriteCount, pageCount, (System.nanoTime() - start) / 1_000_000.0);
        } catch (Exception e) {
            System.err.println("[SpriteAtlas] failed to load sprite atlas");
            e.printStackTrace();
        }
    }

    public static int getPageCount() {
        ensureLoaded();
        return pages == null ? 0 : pages.length;
    }

    public static int getSpriteCount() {
        ensureLoaded();
        return spriteCount;
    }
}
