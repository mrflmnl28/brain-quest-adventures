package combat;

import entity.Entity;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;

/**
 * Cached pixel-perfect asset loader for Fighter Combat VFX sheets (/vfx/fighter/)
 * and 16x16 HUD skill icons (/uiassets/skills/).
 * Always renders with strict integer nearest-neighbor scaling (zero distortion).
 */
public final class CombatSpriteBank {
    public static final String[] TIER_IDS = {
            "t1_wood", "t2_iron", "t3_steel", "t4_gold", "t5_sovereign"
    };

    public static final String[] RANGER_TIER_IDS = {
            "r1_twig", "r2_shortbow", "r3_recurve", "r4_emberbow", "r5_valkyrie", "r6_royal"
    };

    public static final String[] SCHOLAR_TIER_IDS = {
            "s1_wood", "s2_sapphire", "s3_amethyst", "s4_verdant", "s5_frost", "s6_ember", "s7_starlight"
    };

    public static final String[] WANDERER_TIER_IDS = {
            "w1_sticks", "w2_iron", "w3_steel", "w4_kukri", "w5_venom", "w6_ruby", "w7_eclipse"
    };

    private static final Map<String, BufferedImage> CACHE = new ConcurrentHashMap<>();
    private static final BufferedImage MISSING = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);

    private CombatSpriteBank() {}

    public static BufferedImage loadVfx(String name) {
        return loadVfx("fighter", name);
    }

    public static BufferedImage loadRangerVfx(String name) {
        return loadVfx("ranger", name);
    }

    public static BufferedImage loadScholarVfx(String name) {
        return loadVfx("scholar", name);
    }

    public static BufferedImage loadWandererVfx(String name) {
        return loadVfx("wanderer", name);
    }

    public static BufferedImage loadLifeVfx(String name) {
        return loadVfx("life", name);
    }

    public static BufferedImage loadBombVfx(String name) {
        return loadVfx("bombs", name);
    }

    public static BufferedImage loadVfx(String folder, String name) {
        String dir = (folder == null || folder.isBlank()) ? "fighter" : folder;
        return loadPath("/vfx/" + dir + "/" + name + ".png");
    }

    public static BufferedImage loadSkillIcon(String name) {
        return loadPath("/uiassets/skills/" + name + ".png");
    }

    private static BufferedImage loadPath(String path) {
        BufferedImage cached = CACHE.get(path);
        if (cached != null) {
            return cached == MISSING ? null : cached;
        }
        try (InputStream in = CombatSpriteBank.class.getResourceAsStream(path)) {
            if (in == null) {
                CACHE.put(path, MISSING);
                return null;
            }
            BufferedImage img = ImageIO.read(in);
            CACHE.put(path, img != null ? img : MISSING);
            return img;
        } catch (Exception e) {
            CACHE.put(path, MISSING);
            return null;
        }
    }

    /** Resolves gear-evolving VFX tier index (0..4) from the active Fighter weapon. */
    public static int resolveWeaponTierIndex(Entity weapon) {
        if (weapon == null) return 0;
        String layer = weapon.visualLayerId != null ? weapon.visualLayerId.toLowerCase() : "";
        String name = weapon.name != null ? weapon.name.toLowerCase() : "";
        if (layer.contains("sovereign") || name.contains("sovereign")) return 4;
        if (layer.contains("gold") || name.contains("gold") || name.contains("emberblade")) return 3;
        if (layer.contains("steel") || name.contains("steel") || name.contains("cutlass")) return 2;
        if (layer.contains("iron") || name.contains("iron")) return 1;
        if (weapon.gearTier >= 1 && weapon.gearTier <= 5) {
            return weapon.gearTier - 1;
        }
        return 0;
    }

    public static String tierId(int tierIndex) {
        return TIER_IDS[Math.max(0, Math.min(TIER_IDS.length - 1, tierIndex))];
    }

    /** Resolves gear-evolving VFX tier index (0..5) from the active Ranger Bow. */
    public static int resolveRangerWeaponTierIndex(Entity weapon) {
        if (weapon == null) return 0;
        String layer = weapon.visualLayerId != null ? weapon.visualLayerId.toLowerCase() : "";
        String name = weapon.name != null ? weapon.name.toLowerCase() : "";
        if (layer.contains("royal") || name.contains("royal")) return 5;
        if (layer.contains("valkyrie") || name.contains("valkyrie")) return 4;
        if (layer.contains("ember") || name.contains("ember")) return 3;
        if (layer.contains("recurve") || name.contains("recurve") || name.contains("cutlass")) return 2;
        if (layer.contains("shortbow") || name.contains("shortbow")) return 1;
        if (layer.contains("twig") || name.contains("twig")) return 0;
        if (weapon.gearTier >= 1 && weapon.gearTier <= 6) {
            return weapon.gearTier - 1;
        }
        return 0;
    }

    public static String rangerTierId(int tierIndex) {
        return RANGER_TIER_IDS[Math.max(0, Math.min(RANGER_TIER_IDS.length - 1, tierIndex))];
    }

    /** Resolves gear-evolving VFX tier index (0..6) from the active Scholar Wand. */
    public static int resolveScholarWeaponTierIndex(Entity weapon) {
        if (weapon == null) return 0;
        String layer = weapon.visualLayerId != null ? weapon.visualLayerId.toLowerCase() : "";
        String name = weapon.name != null ? weapon.name.toLowerCase() : "";
        if (layer.contains("starlight") || name.contains("starlight")) return 6;
        if (layer.contains("ember") || name.contains("ember")) return 5;
        if (layer.contains("frost") || name.contains("frost")) return 4;
        if (layer.contains("verdant") || name.contains("verdant")) return 3;
        if (layer.contains("amethyst") || name.contains("amethyst") || name.contains("cutlass")) return 2;
        if (layer.contains("sapphire") || name.contains("sapphire")) return 1;
        if (layer.contains("wood") || name.contains("wood")) return 0;
        if (weapon.gearTier >= 1 && weapon.gearTier <= 7) {
            return weapon.gearTier - 1;
        }
        return 0;
    }

    public static String scholarTierId(int tierIndex) {
        return SCHOLAR_TIER_IDS[Math.max(0, Math.min(SCHOLAR_TIER_IDS.length - 1, tierIndex))];
    }

    /** Resolves gear-evolving VFX tier index (0..6) from the active Wanderer Dual Blades. */
    public static int resolveWandererWeaponTierIndex(Entity weapon) {
        if (weapon == null) return 0;
        String layer = weapon.visualLayerId != null ? weapon.visualLayerId.toLowerCase() : "";
        String name = weapon.name != null ? weapon.name.toLowerCase() : "";
        if (layer.contains("eclipse") || name.contains("eclipse")) return 6;
        if (layer.contains("ruby") || name.contains("ruby") || name.contains("emberblade")) return 5;
        if (layer.contains("venom") || name.contains("venom")) return 4;
        if (layer.contains("kukri") || name.contains("kukri")) return 3;
        if (layer.contains("steel") || name.contains("steel") || name.contains("dirk") || name.contains("cutlass")) return 2;
        if (layer.contains("iron") || name.contains("iron") || name.contains("shiv")) return 1;
        if (layer.contains("stick") || name.contains("stick")) return 0;
        if (weapon.gearTier >= 1 && weapon.gearTier <= 7) {
            return weapon.gearTier - 1;
        }
        return 0;
    }

    public static String wandererTierId(int tierIndex) {
        return WANDERER_TIER_IDS[Math.max(0, Math.min(WANDERER_TIER_IDS.length - 1, tierIndex))];
    }

    public static String normalizeDir(String dir) {
        if (dir == null) return "down";
        switch (dir.toLowerCase()) {
            case "up": return "up";
            case "left": return "left";
            case "right": return "right";
            default: return "down";
        }
    }

    /** Draws a native pixel sprite centered at (centerX, centerY) with exact integer scale. */
    public static void drawCenteredNearest(Graphics2D g2, BufferedImage img, int centerX, int centerY, int scale) {
        if (g2 == null || img == null) return;
        int s = Math.max(1, scale);
        int dw = img.getWidth() * s;
        int dh = img.getHeight() * s;
        Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        try {
            g2.drawImage(img, centerX - dw / 2, centerY - dh / 2, dw, dh, null);
        } finally {
            if (oldInterp != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
            }
        }
    }
}
