package entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;

/**
 * Native 24x24 4-layer pixel-art sprite compositor for Brain Quest Adventures' 4 heroes:
 *   Layer 1: Base Body (24x24, 4 directions x 4 walk frames)
 *   Layer 2: Armor / Robe (24x24, 4 directions x 4 walk frames)
 *   Layer 3: Headgear / Hair (24x24, 4 directions, synced with walk bobY)
 *   Layer 4: Weapon / Bow / Wand / Dual Blades (idle + attack pose, front/behind depth-ordered)
 *
 * Always renders with exact integer nearest-neighbor scaling (zero anti-aliasing blur).
 */
public final class HeroSpriteRenderer {
    public static final int NATIVE_SIZE = 24;
    public static final int COMPOSITE_PAD_X = 4;
    public static final int COMPOSITE_PAD_Y = 2;
    public static final int COMPOSITE_NATIVE_W = 32;
    public static final int COMPOSITE_NATIVE_H = 28;

    public enum CombatPose {
        IDLE,
        WINDUP,
        STRIKE,
        FOLLOW,
        OVERHEAD,
        GUARD,
        PARRY,
        SPIN,
        BOW_DRAW,
        BOW_RELEASE,
        BOW_SKY,
        WAND_CHANNEL,
        WAND_RELEASE,
        WAND_SKY,
        WAND_WARD,
        DAGGER_SLASH_L,
        DAGGER_SLASH_R,
        DAGGER_CROSS,
        DAGGER_SPIN,
        DAGGER_LUNGE,
        DAGGER_VEIL
    }

    public enum ToolKind {
        NONE,
        HOE,
        WATERING_CAN,
        PICKAXE,
        AXE,
        FISHING_ROD
    }

    public enum ToolPose {
        IDLE,
        WINDUP,
        STRIKE,
        FOLLOW,
        POUR,
        CHARGE,
        WAIT,
        TUG,
        REEL_LO,
        REEL_HI
    }

    private static final Map<String, BufferedImage> LAYER_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, BufferedImage> ICON_CACHE = new ConcurrentHashMap<>();
    private static final BufferedImage MISSING_SENTINEL = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);

    // Fighter hand anchor tables: [hx, hy, behind(0/1), flip(0/1)]
    private static final int[][][] FIGHTER_ANCHORS = {
            // 0 = down
            {{7, 16, 0, 0}, {7, 16, 0, 0}, {7, 16, 0, 0}, {7, 17, 0, 0}},
            // 1 = left
            {{9, 16, 0, 0}, {9, 17, 0, 0}, {9, 16, 0, 0}, {8, 16, 0, 0}},
            // 2 = right
            {{14, 16, 1, 1}, {15, 17, 1, 1}, {14, 16, 1, 1}, {15, 16, 1, 1}},
            // 3 = up
            {{16, 16, 1, 1}, {16, 17, 1, 1}, {16, 16, 1, 1}, {16, 16, 1, 1}}
    };

    private static final int[][] FIGHTER_STRIKE_ANCHORS = {
            {7, 15, 0, 0},   // down
            {8, 15, 0, 0},   // left
            {15, 15, 0, 1},  // right
            {16, 15, 1, 1}   // up
    };

    private HeroSpriteRenderer() {}

    public static BufferedImage loadLayer(HeroClass hero, String filename) {
        if (hero == null || filename == null || filename.isBlank()) {
            return null;
        }
        String path = "/playerpic/heroes/" + hero.assetFolder + "/" + filename;
        BufferedImage cached = LAYER_CACHE.get(path);
        if (cached != null) {
            return cached == MISSING_SENTINEL ? null : cached;
        }
        try (InputStream in = HeroSpriteRenderer.class.getResourceAsStream(path)) {
            if (in == null) {
                LAYER_CACHE.put(path, MISSING_SENTINEL);
                return null;
            }
            BufferedImage img = ImageIO.read(in);
            LAYER_CACHE.put(path, img != null ? img : MISSING_SENTINEL);
            return img;
        } catch (Exception e) {
            LAYER_CACHE.put(path, MISSING_SENTINEL);
            return null;
        }
    }

    public static boolean hasAsset(HeroClass hero, String filename) {
        return loadLayer(hero, filename) != null;
    }

    public static BufferedImage loadSharedTool(String filename) {
        if (filename == null || filename.isBlank()) {
            return null;
        }
        String path = "/playerpic/heroes/tools/" + filename;
        BufferedImage cached = LAYER_CACHE.get(path);
        if (cached != null) {
            return cached == MISSING_SENTINEL ? null : cached;
        }
        try (InputStream in = HeroSpriteRenderer.class.getResourceAsStream(path)) {
            if (in == null) {
                LAYER_CACHE.put(path, MISSING_SENTINEL);
                return null;
            }
            BufferedImage img = ImageIO.read(in);
            LAYER_CACHE.put(path, img != null ? img : MISSING_SENTINEL);
            return img;
        } catch (Exception e) {
            LAYER_CACHE.put(path, MISSING_SENTINEL);
            return null;
        }
    }

    public static boolean hasSharedTool(String filename) {
        return loadSharedTool(filename) != null;
    }

    /** Resolves active visual weapon ID for a player (null hides combat weapon while holding gathering tools). */
    public static String resolveWeaponLayer(HeroClass hero, Entity currentWeapon) {
        if (hero == null) hero = HeroClass.FIGHTER;
        if (currentWeapon == null) {
            return hero.starterWeaponLayer;
        }
        if (currentWeapon.type != currentWeapon.type_sword) {
            return null; // Holding Pickaxe, Axe, Hoe, Watering Can, Fishing Rod -> don't draw combat blade/bow/wand
        }
        if (currentWeapon.visualLayerId != null && !currentWeapon.visualLayerId.isBlank()
                && (currentWeapon.heroClassId == null || currentWeapon.heroClassId.isBlank()
                || hero.name().equalsIgnoreCase(currentWeapon.heroClassId))) {
            return currentWeapon.visualLayerId;
        }
        return hero.visualWeaponForMilestone(currentWeapon.name);
    }

    public static String resolveArmorLayer(HeroClass hero, Entity currentArmor) {
        if (hero == null) hero = HeroClass.FIGHTER;
        if (currentArmor != null && currentArmor.visualLayerId != null && !currentArmor.visualLayerId.isBlank()
                && (currentArmor.heroClassId == null || currentArmor.heroClassId.isBlank()
                || hero.name().equalsIgnoreCase(currentArmor.heroClassId))) {
            return currentArmor.visualLayerId;
        }
        return hero.starterArmorLayer;
    }

    public static String resolveHeadLayer(HeroClass hero, Entity currentHeadgear) {
        if (hero == null) hero = HeroClass.FIGHTER;
        if (currentHeadgear != null && currentHeadgear.visualLayerId != null && !currentHeadgear.visualLayerId.isBlank()
                && (currentHeadgear.heroClassId == null || currentHeadgear.heroClassId.isBlank()
                || hero.name().equalsIgnoreCase(currentHeadgear.heroClassId))) {
            return currentHeadgear.visualLayerId;
        }
        return hero.starterHeadLayer;
    }

    /** Resolves visible 5th off-hand/back layer ID: Fighter Shields or Ranger Back Quivers. */
    public static String resolveShieldLayer(HeroClass hero, Entity currentShield) {
        if (hero == HeroClass.FIGHTER) {
            if (currentShield == null) return null;
            if (currentShield.visualLayerId != null && !currentShield.visualLayerId.isBlank()
                    && !currentShield.visualLayerId.startsWith("quiver_")) {
                return currentShield.visualLayerId;
            }
            String name = currentShield.name != null ? currentShield.name.toLowerCase() : "";
            if (name.contains("sovereign")) return "sovereign";
            if (name.contains("frost")) return "frost";
            if (name.contains("iron")) return "iron";
            return "wood";
        }
        if (hero == HeroClass.RANGER) {
            if (currentShield == null) return "quiver_leather";
            if (currentShield.visualLayerId != null && currentShield.visualLayerId.startsWith("quiver_")) {
                return currentShield.visualLayerId;
            }
            String name = currentShield.name != null ? currentShield.name.toLowerCase() : "";
            if (name.contains("royal")) return "quiver_royal";
            if (name.contains("valkyrie") || name.contains("frost")) return "quiver_valkyrie";
            if (name.contains("ember")) return "quiver_ember";
            return "quiver_leather";
        }
        if (hero == HeroClass.SCHOLAR) {
            if (currentShield == null) return "tome_novice";
            if (currentShield.visualLayerId != null && currentShield.visualLayerId.startsWith("tome_")) {
                return currentShield.visualLayerId;
            }
            String name = currentShield.name != null ? currentShield.name.toLowerCase() : "";
            if (name.contains("astral")) return "tome_astral";
            if (name.contains("ember")) return "tome_ember";
            if (name.contains("frost")) return "tome_frost";
            return "tome_novice";
        }
        if (hero == HeroClass.WANDERER) {
            if (currentShield == null) return "cloak_drifter";
            if (currentShield.visualLayerId != null && currentShield.visualLayerId.startsWith("cloak_")) {
                return currentShield.visualLayerId;
            }
            String name = currentShield.name != null ? currentShield.name.toLowerCase() : "";
            if (name.contains("eclipse")) return "cloak_eclipse";
            if (name.contains("phantom") || name.contains("ember")) return "cloak_phantom";
            if (name.contains("nightblade") || name.contains("frost")) return "cloak_nightblade";
            return "cloak_drifter";
        }
        return null;
    }

    /**
     * Draws a 4-layer hero onto {@code g2} with the 24x24 body anchored at {@code (tileX, tileY)}
     * and upscaled by an exact integer factor {@code scale} (2 => 48x48 world tile).
     */
    public static void drawHero(Graphics2D g2,
                                HeroClass hero,
                                String direction,
                                int frameIdx0to3,
                                String armorId,
                                String headId,
                                String weaponId,
                                boolean isAttacking,
                                int tileX,
                                int tileY,
                                int scale) {
        drawHero(g2, hero, direction, frameIdx0to3, armorId, headId, weaponId, null,
                isAttacking ? CombatPose.STRIKE : CombatPose.IDLE, tileX, tileY, scale);
    }

    /**
     * Full 5-layer hero compositor supporting Fighter heavy combat poses (windup, strike, follow-through,
     * overhead hoist, whirlwind spin, guard, parry) and visible 5th-layer Shields with zero distortion.
     */
    public static void drawHero(Graphics2D g2,
                                HeroClass hero,
                                String direction,
                                int frameIdx0to3,
                                String armorId,
                                String headId,
                                String weaponId,
                                String shieldId,
                                CombatPose pose,
                                int tileX,
                                int tileY,
                                int scale) {
        drawHero(g2, hero, direction, frameIdx0to3, armorId, headId, weaponId, shieldId,
                pose, ToolKind.NONE, 0, ToolPose.IDLE, tileX, tileY, scale);
    }

    /**
     * Full 5-layer hero compositor supporting class combat poses, visible 5th-layer offhands,
     * AND in-hand multi-tier life-skill tools (Hoe, Watering Can, Pickaxe, Axe, Fishing Rod)
     * with strict integer nearest-neighbor scaling and zero face/hat occlusion.
     */
    public static void drawHero(Graphics2D g2,
                                HeroClass hero,
                                String direction,
                                int frameIdx0to3,
                                String armorId,
                                String headId,
                                String weaponId,
                                String shieldId,
                                CombatPose pose,
                                ToolKind toolKind,
                                int toolTier,
                                ToolPose toolPose,
                                int tileX,
                                int tileY,
                                int scale) {
        if (g2 == null) return;
        if (hero == null) hero = HeroClass.FIGHTER;
        CombatPose activePose = pose == null ? CombatPose.IDLE : pose;
        ToolKind activeTool = toolKind == null ? ToolKind.NONE : toolKind;
        ToolPose activeToolPose = toolPose == null ? ToolPose.IDLE : toolPose;
        boolean isAttacking = (activePose == CombatPose.STRIKE || activePose == CombatPose.WINDUP
                || activePose == CombatPose.FOLLOW || activePose == CombatPose.OVERHEAD || activePose == CombatPose.SPIN
                || activePose == CombatPose.BOW_DRAW || activePose == CombatPose.BOW_RELEASE || activePose == CombatPose.BOW_SKY
                || activePose == CombatPose.WAND_CHANNEL || activePose == CombatPose.WAND_RELEASE || activePose == CombatPose.WAND_SKY
                || activePose == CombatPose.DAGGER_SLASH_L || activePose == CombatPose.DAGGER_SLASH_R
                || activePose == CombatPose.DAGGER_CROSS || activePose == CombatPose.DAGGER_SPIN || activePose == CombatPose.DAGGER_LUNGE);
        String dir = normalizeDir(direction);
        int frameIdx = Math.floorMod(frameIdx0to3, 4);
        int frameNum = frameIdx + 1;
        int bobY = (activePose == CombatPose.GUARD || activePose == CombatPose.PARRY
                || activePose == CombatPose.BOW_DRAW || activePose == CombatPose.WAND_WARD
                || activePose == CombatPose.DAGGER_VEIL
                || (activeTool != ToolKind.NONE && activeToolPose != ToolPose.IDLE)) ? 0
                : ((frameIdx == 1 || frameIdx == 3) ? 1 : 0);
        int s = Math.max(1, scale);

        String resolvedArmor = (armorId == null || armorId.isBlank()) ? hero.starterArmorLayer : armorId;
        String resolvedHead = (headId == null || headId.isBlank()) ? hero.starterHeadLayer : headId;

        BufferedImage bodyImg = loadLayer(hero, "body_" + dir + "_" + frameNum + ".png");
        if (bodyImg == null) return;
        BufferedImage armorImg = "none".equals(resolvedArmor) ? null
                : loadLayer(hero, "armor_" + resolvedArmor + "_" + dir + "_" + frameNum + ".png");
        BufferedImage headImg = "none".equals(resolvedHead) ? null
                : loadLayer(hero, "head_" + resolvedHead + "_" + dir + ".png");

        Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        try {
            // 1. Behind-body weapon, life-skill tool & offhand/cloak passes
            if (hero == HeroClass.WANDERER && shieldId != null && !shieldId.isBlank() && !"none".equals(shieldId)) {
                drawWandererCloakPass(g2, dir, bobY, shieldId, activePose, tileX, tileY, s, true);
            }
            if (activeTool != ToolKind.NONE) {
                drawLifeToolPass(g2, dir, bobY, activeTool, toolTier, activeToolPose, tileX, tileY, s, true);
            } else if (hero == HeroClass.FIGHTER && activePose != CombatPose.IDLE && activePose != CombatPose.GUARD && activePose != CombatPose.PARRY) {
                drawFighterWeaponPose(g2, dir, weaponId, activePose, tileX, tileY, s, true);
            } else if (hero == HeroClass.RANGER && activePose != CombatPose.IDLE) {
                drawRangerWeaponPose(g2, dir, bobY, weaponId, activePose, tileX, tileY, s, true);
            } else if (hero == HeroClass.SCHOLAR && activePose != CombatPose.IDLE && activePose != CombatPose.WAND_WARD) {
                drawScholarWeaponPose(g2, dir, bobY, weaponId, activePose, tileX, tileY, s, true);
            } else if (hero == HeroClass.WANDERER && activePose != CombatPose.IDLE) {
                drawWandererWeaponPose(g2, dir, bobY, weaponId, activePose, tileX, tileY, s, true);
            } else {
                drawWeaponPass(g2, hero, dir, frameIdx, bobY, weaponId, isAttacking, tileX, tileY, s, true);
            }
            if (hero == HeroClass.FIGHTER && shieldId != null && !shieldId.isBlank() && !"none".equals(shieldId)) {
                drawFighterShieldPass(g2, dir, bobY, shieldId, activePose, tileX, tileY, s, true);
            } else if (hero == HeroClass.RANGER && shieldId != null && !shieldId.isBlank() && !"none".equals(shieldId)) {
                drawRangerQuiverPass(g2, dir, bobY, shieldId, tileX, tileY, s, true);
            } else if (hero == HeroClass.SCHOLAR && shieldId != null && !shieldId.isBlank() && !"none".equals(shieldId)) {
                drawScholarGrimoirePass(g2, dir, bobY, shieldId, activePose, tileX, tileY, s, true);
            }

            // 2. Base body (24x24)
            g2.drawImage(bodyImg, tileX, tileY, NATIVE_SIZE * s, NATIVE_SIZE * s, null);

            // 3. Armor / Robe (24x24)
            if (armorImg != null) {
                g2.drawImage(armorImg, tileX, tileY, NATIVE_SIZE * s, NATIVE_SIZE * s, null);
            }

            // 4. Headgear / Hair (24x24, follows bobY)
            if (headImg != null) {
                g2.drawImage(headImg, tileX, tileY + bobY * s, NATIVE_SIZE * s, NATIVE_SIZE * s, null);
            }

            // 5. Front-of-body weapon, life-skill tool & offhand/cloak passes
            if (hero == HeroClass.WANDERER && shieldId != null && !shieldId.isBlank() && !"none".equals(shieldId)) {
                drawWandererCloakPass(g2, dir, bobY, shieldId, activePose, tileX, tileY, s, false);
            }
            if (activeTool != ToolKind.NONE) {
                drawLifeToolPass(g2, dir, bobY, activeTool, toolTier, activeToolPose, tileX, tileY, s, false);
            } else if (hero == HeroClass.FIGHTER && activePose != CombatPose.IDLE && activePose != CombatPose.GUARD && activePose != CombatPose.PARRY) {
                drawFighterWeaponPose(g2, dir, weaponId, activePose, tileX, tileY, s, false);
            } else if (hero == HeroClass.RANGER && activePose != CombatPose.IDLE) {
                drawRangerWeaponPose(g2, dir, bobY, weaponId, activePose, tileX, tileY, s, false);
            } else if (hero == HeroClass.SCHOLAR && activePose != CombatPose.IDLE && activePose != CombatPose.WAND_WARD) {
                drawScholarWeaponPose(g2, dir, bobY, weaponId, activePose, tileX, tileY, s, false);
            } else if (hero == HeroClass.WANDERER && activePose != CombatPose.IDLE) {
                drawWandererWeaponPose(g2, dir, bobY, weaponId, activePose, tileX, tileY, s, false);
            } else {
                drawWeaponPass(g2, hero, dir, frameIdx, bobY, weaponId, isAttacking, tileX, tileY, s, false);
            }
            if (hero == HeroClass.FIGHTER && shieldId != null && !shieldId.isBlank() && !"none".equals(shieldId)) {
                drawFighterShieldPass(g2, dir, bobY, shieldId, activePose, tileX, tileY, s, false);
            } else if (hero == HeroClass.RANGER && shieldId != null && !shieldId.isBlank() && !"none".equals(shieldId)) {
                drawRangerQuiverPass(g2, dir, bobY, shieldId, tileX, tileY, s, false);
            } else if (hero == HeroClass.SCHOLAR && shieldId != null && !shieldId.isBlank() && !"none".equals(shieldId)) {
                drawScholarGrimoirePass(g2, dir, bobY, shieldId, activePose, tileX, tileY, s, false);
            }
        } finally {
            if (oldInterp != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
            }
        }
    }

    private static void drawLifeToolPass(Graphics2D g2, String dir, int bobY, ToolKind kind,
                                         int tier, ToolPose pose, int tileX, int tileY,
                                         int scale, boolean behindPass) {
        int clampedTier = Math.max(0, Math.min(3, tier));
        boolean flip = "left".equals(dir);
        boolean behind;
        int tx, ty;
        String file;

        if (kind == ToolKind.FISHING_ROD) {
            String p;
            switch (pose) {
                case CHARGE: p = "charge"; break;
                case WAIT: p = "wait"; break;
                case TUG: p = "tug"; break;
                case REEL_LO: p = "reel_lo"; break;
                case REEL_HI: p = "reel_hi"; break;
                default: p = "idle"; break;
            }
            if ("charge".equals(p)) {
                behind = !"up".equals(dir);
                if ("left".equals(dir)) { tx = 10; ty = -1; }
                else if ("right".equals(dir)) { tx = -6; ty = -1; }
                else if ("up".equals(dir)) { tx = -4; ty = 0; }
                else { tx = -5; ty = -2; }
            } else if ("tug".equals(p)) {
                behind = "up".equals(dir);
                if ("left".equals(dir)) { tx = -9; ty = 0; }
                else if ("right".equals(dir)) { tx = 13; ty = 0; }
                else if ("up".equals(dir)) { tx = 11; ty = -4; }
                else { tx = 11; ty = 2; }
            } else if ("reel_lo".equals(p)) {
                behind = "up".equals(dir);
                if ("left".equals(dir)) { tx = -10; ty = 2; }
                else if ("right".equals(dir)) { tx = 14; ty = 2; }
                else if ("up".equals(dir)) { tx = 11; ty = -2; }
                else { tx = 11; ty = 5; }
            } else if ("reel_hi".equals(p)) {
                behind = "up".equals(dir);
                if ("left".equals(dir)) { tx = -9; ty = 0; }
                else if ("right".equals(dir)) { tx = 13; ty = 0; }
                else if ("up".equals(dir)) { tx = 11; ty = -3; }
                else { tx = 11; ty = 3; }
            } else if ("wait".equals(p)) {
                behind = "up".equals(dir);
                if ("left".equals(dir)) { tx = -10; ty = 2; }
                else if ("right".equals(dir)) { tx = 14; ty = 2; }
                else if ("up".equals(dir)) { tx = 11; ty = -2; }
                else { tx = 11; ty = 5; }
            } else {
                behind = "up".equals(dir);
                if ("left".equals(dir)) { tx = -9; ty = 1 + bobY; }
                else if ("right".equals(dir)) { tx = 13; ty = 1 + bobY; }
                else if ("up".equals(dir)) { tx = 12; ty = 0 + bobY; }
                else { tx = 12; ty = 1 + bobY; }
            }
            file = "rod_" + p + (flip ? "_flip.png" : ".png");
        } else if (kind == ToolKind.WATERING_CAN) {
            boolean pour = (pose == ToolPose.POUR || pose == ToolPose.STRIKE);
            behind = "up".equals(dir);
            if (pour) {
                if ("left".equals(dir)) {
                    tx = -6; ty = 7;
                    file = "can_t" + clampedTier + "_pour_flip.png";
                } else if ("right".equals(dir)) {
                    tx = 14; ty = 7;
                    file = "can_t" + clampedTier + "_pour.png";
                } else if ("up".equals(dir)) {
                    tx = 6; ty = 2;
                    file = "can_t" + clampedTier + "_pour_up.png";
                } else {
                    tx = 6; ty = 13;
                    file = "can_t" + clampedTier + "_pour_down.png";
                }
            } else {
                if ("left".equals(dir)) { tx = -4; ty = 9 + bobY; }
                else if ("right".equals(dir)) { tx = 12; ty = 9 + bobY; }
                else if ("up".equals(dir)) { tx = 12; ty = 8 + bobY; }
                else { tx = 12; ty = 9 + bobY; }
                file = "can_t" + clampedTier + "_idle" + (flip ? "_flip.png" : ".png");
            }
        } else {
            String family = (kind == ToolKind.HOE) ? "hoe"
                    : (kind == ToolKind.PICKAXE ? "pick" : "axe");
            String p;
            if (pose == ToolPose.WINDUP) {
                p = "windup";
                behind = true;
                if ("left".equals(dir)) { tx = 13; ty = 0; }
                else if ("right".equals(dir)) { tx = -5; ty = 0; }
                else if ("up".equals(dir)) { tx = 12; ty = -2; }
                else { tx = 13; ty = -2; }
            } else if (pose == ToolPose.STRIKE) {
                p = "strike";
                behind = "up".equals(dir);
                if ("left".equals(dir)) { tx = -6; ty = 8; }
                else if ("right".equals(dir)) { tx = 14; ty = 8; }
                else if ("up".equals(dir)) { tx = 12; ty = 2; }
                else { tx = 10; ty = 11; }
            } else if (pose == ToolPose.FOLLOW) {
                p = "follow";
                behind = "up".equals(dir);
                if ("left".equals(dir)) { tx = -5; ty = 11; }
                else if ("right".equals(dir)) { tx = 13; ty = 11; }
                else if ("up".equals(dir)) { tx = 12; ty = 5; }
                else { tx = 9; ty = 13; }
            } else {
                p = "idle";
                behind = "up".equals(dir);
                if ("left".equals(dir)) { tx = -5; ty = 7 + bobY; }
                else if ("right".equals(dir)) { tx = 13; ty = 7 + bobY; }
                else if ("up".equals(dir)) { tx = 13; ty = 6 + bobY; }
                else { tx = 13; ty = 7 + bobY; }
            }
            file = family + "_t" + clampedTier + "_" + p + (flip ? "_flip.png" : ".png");
        }

        if (behind != behindPass) return;
        BufferedImage img = loadSharedTool(file);
        if (img != null) {
            drawScaled(g2, img, tileX + tx * scale, tileY + ty * scale, scale);
        }
    }

    /**
     * Returns exact {dx, dy} screen-pixel offsets from hero tile origin (tileX, tileY)
     * to the bamboo Fishing Rod's eyelet tip so the pixel-stepped fishing line attaches seamlessly.
     */
    public static int[] getFishingRodTipOffset(String direction, ToolPose pose, int scale) {
        String dir = normalizeDir(direction);
        ToolPose p = pose == null ? ToolPose.WAIT : pose;
        int s = Math.max(1, scale);
        int nx, ny;
        if (p == ToolPose.TUG) {
            if ("left".equals(dir)) { nx = -5; ny = 2; }
            else if ("right".equals(dir)) { nx = 28; ny = 2; }
            else if ("up".equals(dir)) { nx = 26; ny = -2; }
            else { nx = 26; ny = 4; }
        } else if (p == ToolPose.REEL_LO) {
            if ("left".equals(dir)) { nx = -9; ny = 12; }
            else if ("right".equals(dir)) { nx = 32; ny = 12; }
            else if ("up".equals(dir)) { nx = 29; ny = 8; }
            else { nx = 29; ny = 15; }
        } else if (p == ToolPose.REEL_HI) {
            if ("left".equals(dir)) { nx = -7; ny = 7; }
            else if ("right".equals(dir)) { nx = 30; ny = 7; }
            else if ("up".equals(dir)) { nx = 28; ny = 4; }
            else { nx = 28; ny = 10; }
        } else if (p == ToolPose.CHARGE) {
            if ("left".equals(dir)) { nx = 25; ny = 1; }
            else if ("right".equals(dir)) { nx = -2; ny = 1; }
            else if ("up".equals(dir)) { nx = 0; ny = 2; }
            else { nx = -1; ny = 0; }
        } else { // WAIT / IDLE
            if ("left".equals(dir)) { nx = -9; ny = 7; }
            else if ("right".equals(dir)) { nx = 32; ny = 7; }
            else if ("up".equals(dir)) { nx = 29; ny = 3; }
            else { nx = 29; ny = 10; }
        }
        return new int[]{nx * s, ny * s};
    }

    private static void drawFighterWeaponPose(Graphics2D g2, String dir, String weaponId, CombatPose pose,
                                              int tileX, int tileY, int scale, boolean behindPass) {
        if (weaponId == null || weaponId.isBlank() || "none".equals(weaponId)) return;
        String p;
        switch (pose) {
            case WINDUP: p = "windup"; break;
            case FOLLOW:
            case SPIN: p = "follow"; break;
            case OVERHEAD: p = "overhead"; break;
            default: p = "strike"; break;
        }

        int hx, hy;
        boolean behind, flip;
        if ("overhead".equals(p)) {
            if ("right".equals(dir)) { hx = 14; hy = 4; behind = false; flip = false; }
            else if ("left".equals(dir)) { hx = 9; hy = 4; behind = false; flip = false; }
            else if ("up".equals(dir)) { hx = 12; hy = 4; behind = true; flip = false; }
            else { hx = 8; hy = 4; behind = false; flip = false; }
        } else if ("windup".equals(p)) {
            if ("right".equals(dir)) { hx = 10; hy = 14; behind = true; flip = true; }
            else if ("left".equals(dir)) { hx = 13; hy = 14; behind = false; flip = false; }
            else if ("down".equals(dir)) { hx = 7; hy = 13; behind = true; flip = true; }
            else { hx = 16; hy = 13; behind = true; flip = false; }
        } else if ("follow".equals(p)) {
            if ("right".equals(dir)) { hx = 16; hy = 16; behind = false; flip = true; }
            else if ("left".equals(dir)) { hx = 7; hy = 16; behind = false; flip = false; }
            else if ("down".equals(dir)) { hx = 9; hy = 17; behind = false; flip = false; }
            else { hx = 14; hy = 14; behind = true; flip = true; }
        } else { // strike
            if ("right".equals(dir)) { hx = 15; hy = 15; behind = false; flip = true; }
            else if ("left".equals(dir)) { hx = 8; hy = 15; behind = false; flip = false; }
            else if ("down".equals(dir)) { hx = 7; hy = 15; behind = false; flip = false; }
            else { hx = 16; hy = 15; behind = true; flip = true; }
        }

        if (behind != behindPass) return;

        String suffix = flip ? (p + "_flip") : p;
        BufferedImage wpn = loadLayer(HeroClass.FIGHTER, "wpn_" + weaponId + "_" + suffix + ".png");
        if (wpn == null) {
            wpn = loadLayer(HeroClass.FIGHTER, "wpn_" + weaponId + "_" + (flip ? "strike_flip" : "strike") + ".png");
            if (wpn == null) return;
            p = "strike";
        }

        int gx, gy;
        if ("windup".equals(p)) { gx = flip ? 10 : 3; gy = 9; }
        else if ("follow".equals(p)) { gx = flip ? 2 : 11; gy = 6; }
        else if ("overhead".equals(p)) { gx = 7; gy = 11; }
        else { gx = flip ? 3 : 8; gy = 8; }

        drawScaled(g2, wpn, tileX + (hx - gx) * scale, tileY + (hy - gy) * scale, scale);
    }

    private static void drawFighterShieldPass(Graphics2D g2, String dir, int bobY, String shieldId,
                                              CombatPose pose, int tileX, int tileY, int scale, boolean behindPass) {
        boolean guarding = (pose == CombatPose.GUARD || pose == CombatPose.PARRY);
        int parryThrust = (pose == CombatPose.PARRY) ? 2 : 0;
        boolean behind;
        int sx, sy;
        String file;
        if (guarding) {
            behind = "up".equals(dir);
            if ("left".equals(dir)) {
                sx = 2 - parryThrust; sy = 10; file = "shield_" + shieldId + "_guard.png";
            } else if ("right".equals(dir)) {
                sx = 10 + parryThrust; sy = 10; file = "shield_" + shieldId + "_guard.png";
            } else if ("up".equals(dir)) {
                sx = 6; sy = 8 - parryThrust; file = "shield_" + shieldId + "_up.png";
            } else {
                sx = 6; sy = 11 + parryThrust; file = "shield_" + shieldId + "_guard.png";
            }
        } else {
            switch (dir) {
                case "left":  behind = true;  sx = 10; sy = 11 + bobY; file = "shield_" + shieldId + "_left.png"; break;
                case "right": behind = false; sx = 4;  sy = 11 + bobY; file = "shield_" + shieldId + "_right.png"; break;
                case "up":    behind = true;  sx = 1;  sy = 11 + bobY; file = "shield_" + shieldId + "_up.png"; break;
                default:      behind = false; sx = 12; sy = 11 + bobY; file = "shield_" + shieldId + "_down.png"; break;
            }
        }
        if (behind != behindPass) return;
        BufferedImage sh = loadLayer(HeroClass.FIGHTER, file);
        if (sh != null) {
            drawScaled(g2, sh, tileX + sx * scale, tileY + sy * scale, scale);
        }
    }

    private static void drawRangerWeaponPose(Graphics2D g2, String dir, int bobY, String weaponId, CombatPose pose,
                                             int tileX, int tileY, int scale, boolean behindPass) {
        if (weaponId == null || weaponId.isBlank() || "none".equals(weaponId)) return;
        boolean behind = "up".equals(dir);
        if (behind != behindPass) return;

        String suffix;
        int wx, wy;
        boolean flip = "left".equals(dir);
        if (pose == CombatPose.BOW_SKY || pose == CombatPose.OVERHEAD) {
            suffix = flip ? "sky_flip" : "sky";
            if ("left".equals(dir)) { wx = -3; wy = 1; }
            else if ("right".equals(dir)) { wx = 11; wy = 1; }
            else if ("up".equals(dir)) { wx = 10; wy = 0; }
            else { wx = 12; wy = 1; }
        } else if (pose == CombatPose.BOW_DRAW || pose == CombatPose.WINDUP) {
            suffix = flip ? "draw_flip" : "draw";
            if ("left".equals(dir)) { wx = -1; wy = 8 + bobY; }
            else if ("right".equals(dir)) { wx = 9; wy = 8 + bobY; }
            else if ("up".equals(dir)) { wx = 9; wy = 6 + bobY; }
            else { wx = 10; wy = 8 + bobY; }
        } else if (pose == CombatPose.BOW_RELEASE || pose == CombatPose.FOLLOW) {
            suffix = flip ? "release_flip" : "release";
            if ("left".equals(dir)) { wx = -3; wy = 8 + bobY; }
            else if ("right".equals(dir)) { wx = 11; wy = 8 + bobY; }
            else if ("up".equals(dir)) { wx = 10; wy = 5 + bobY; }
            else { wx = 12; wy = 8 + bobY; }
        } else {
            suffix = flip ? "aim_flip" : "aim";
            if ("left".equals(dir)) { wx = -2; wy = 8 + bobY; }
            else if ("right".equals(dir)) { wx = 10; wy = 8 + bobY; }
            else if ("up".equals(dir)) { wx = 10; wy = 6 + bobY; }
            else { wx = 11; wy = 8 + bobY; }
        }

        BufferedImage bow = loadLayer(HeroClass.RANGER, "bow_" + weaponId + "_" + suffix + ".png");
        if (bow == null) {
            bow = loadLayer(HeroClass.RANGER, "bow_" + weaponId + "_" + (flip ? "aim_flip" : "aim") + ".png");
        }
        if (bow != null) {
            drawScaled(g2, bow, tileX + wx * scale, tileY + wy * scale, scale);
        }
    }

    private static void drawRangerQuiverPass(Graphics2D g2, String dir, int bobY, String quiverId,
                                             int tileX, int tileY, int scale, boolean behindPass) {
        boolean behind;
        int sx, sy;
        String file;
        switch (dir) {
            case "up":
                behind = false;
                sx = 6; sy = 9 + bobY;
                file = "shield_" + quiverId + "_up.png";
                break;
            case "left":
                behind = false;
                sx = 11; sy = 8 + bobY;
                file = "shield_" + quiverId + "_left.png";
                break;
            case "right":
                behind = false;
                sx = 1; sy = 8 + bobY;
                file = "shield_" + quiverId + "_right.png";
                break;
            default:
                behind = true;
                sx = 12; sy = 7 + bobY;
                file = "shield_" + quiverId + "_down.png";
                break;
        }
        if (behind != behindPass) return;
        BufferedImage q = loadLayer(HeroClass.RANGER, file);
        if (q != null) {
            drawScaled(g2, q, tileX + sx * scale, tileY + sy * scale, scale);
        }
    }

    private static void drawScholarWeaponPose(Graphics2D g2, String dir, int bobY, String weaponId, CombatPose pose,
                                              int tileX, int tileY, int scale, boolean behindPass) {
        if (weaponId == null || weaponId.isBlank() || "none".equals(weaponId)) return;
        boolean behind = "up".equals(dir);
        if (behind != behindPass) return;

        boolean flip = "left".equals(dir) || "down".equals(dir);
        String suffix;
        int wx, wy;
        if (pose == CombatPose.WAND_SKY || pose == CombatPose.OVERHEAD) {
            suffix = flip ? "sky_flip" : "sky";
            if ("left".equals(dir)) { wx = -3; wy = 0; }
            else if ("right".equals(dir)) { wx = 11; wy = 0; }
            else if ("up".equals(dir)) { wx = 11; wy = -1; }
            else { wx = -3; wy = 0; }
        } else if (pose == CombatPose.WAND_CHANNEL || pose == CombatPose.WINDUP) {
            suffix = flip ? "channel_flip" : "channel";
            if ("left".equals(dir)) { wx = -4; wy = 4 + bobY; }
            else if ("right".equals(dir)) { wx = 12; wy = 4 + bobY; }
            else if ("up".equals(dir)) { wx = 11; wy = 2 + bobY; }
            else { wx = -4; wy = 4 + bobY; }
        } else if (pose == CombatPose.WAND_RELEASE || pose == CombatPose.FOLLOW) {
            suffix = flip ? "release_flip" : "release";
            if ("left".equals(dir)) { wx = -6; wy = 7 + bobY; }
            else if ("right".equals(dir)) { wx = 14; wy = 7 + bobY; }
            else if ("up".equals(dir)) { wx = 12; wy = 5 + bobY; }
            else { wx = -5; wy = 8 + bobY; }
        } else {
            suffix = flip ? "cast_flip" : "cast";
            if ("left".equals(dir)) { wx = -3; wy = 5 + bobY; }
            else if ("right".equals(dir)) { wx = 10; wy = 5 + bobY; }
            else if ("up".equals(dir)) { wx = 10; wy = 3 + bobY; }
            else { wx = -4; wy = 5 + bobY; }
        }

        BufferedImage wand = loadLayer(HeroClass.SCHOLAR, "wand_" + weaponId + "_" + suffix + ".png");
        if (wand == null) {
            wand = loadLayer(HeroClass.SCHOLAR, "wand_" + weaponId + "_" + (flip ? "cast_flip" : "cast") + ".png");
        }
        if (wand != null) {
            drawScaled(g2, wand, tileX + wx * scale, tileY + wy * scale, scale);
        }
    }

    private static void drawScholarGrimoirePass(Graphics2D g2, String dir, int bobY, String tomeId,
                                                CombatPose pose, int tileX, int tileY, int scale, boolean behindPass) {
        boolean openBook = (pose == CombatPose.WAND_WARD || pose == CombatPose.WAND_CHANNEL
                || pose == CombatPose.WAND_SKY || pose == CombatPose.PARRY);
        int floatOff = (bobY == 0) ? -1 : 0; // gentle magical levitation counter-bob!
        boolean behind;
        int sx, sy;
        String file;
        if (openBook) {
            behind = "up".equals(dir);
            if ("left".equals(dir)) {
                sx = 14; sy = 8 + floatOff; file = "shield_" + tomeId + "_guard.png";
            } else if ("right".equals(dir)) {
                sx = -2; sy = 8 + floatOff; file = "shield_" + tomeId + "_guard.png";
            } else if ("up".equals(dir)) {
                sx = -3; sy = 8 + floatOff; file = "shield_" + tomeId + "_guard.png";
            } else {
                sx = 14; sy = 8 + floatOff; file = "shield_" + tomeId + "_guard.png";
            }
        } else {
            switch (dir) {
                case "left":
                    behind = true; sx = 14; sy = 8 + floatOff; file = "shield_" + tomeId + "_left.png";
                    break;
                case "right":
                    behind = true; sx = -2; sy = 8 + floatOff; file = "shield_" + tomeId + "_right.png";
                    break;
                case "up":
                    behind = false; sx = -2; sy = 9 + floatOff; file = "shield_" + tomeId + "_up.png";
                    break;
                default:
                    behind = false; sx = 14; sy = 9 + floatOff; file = "shield_" + tomeId + "_down.png";
                    break;
            }
        }
        if (behind != behindPass) return;
        BufferedImage tome = loadLayer(HeroClass.SCHOLAR, file);
        if (tome != null) {
            drawScaled(g2, tome, tileX + sx * scale, tileY + sy * scale, scale);
        }
    }

    private static void drawWandererWeaponPose(Graphics2D g2, String dir, int bobY, String weaponId,
                                               CombatPose pose, int tileX, int tileY, int scale, boolean behindPass) {
        if (weaponId == null || weaponId.isBlank() || "none".equals(weaponId)) return;
        BufferedImage idleL = loadLayer(HeroClass.WANDERER, "wpn_" + weaponId + "_idle.png");
        BufferedImage idleR = loadLayer(HeroClass.WANDERER, "wpn_" + weaponId + "_idle_flip.png");
        BufferedImage slashL = loadLayer(HeroClass.WANDERER, "wpn_" + weaponId + "_slash.png");
        BufferedImage slashR = loadLayer(HeroClass.WANDERER, "wpn_" + weaponId + "_slash_flip.png");
        BufferedImage crossL = loadLayer(HeroClass.WANDERER, "wpn_" + weaponId + "_cross.png");
        BufferedImage crossR = loadLayer(HeroClass.WANDERER, "wpn_" + weaponId + "_cross_flip.png");
        BufferedImage spinL = loadLayer(HeroClass.WANDERER, "wpn_" + weaponId + "_spin.png");
        BufferedImage spinR = loadLayer(HeroClass.WANDERER, "wpn_" + weaponId + "_spin_flip.png");
        BufferedImage lungeR = loadLayer(HeroClass.WANDERER, "wpn_" + weaponId + "_lunge.png");
        BufferedImage lungeL = loadLayer(HeroClass.WANDERER, "wpn_" + weaponId + "_lunge_flip.png");
        if (idleL == null) return;
        if (crossL == null) crossL = slashL;
        if (crossR == null) crossR = slashR;
        if (spinL == null) spinL = slashL;
        if (spinR == null) spinR = slashR;
        if (lungeR == null) lungeR = slashR;
        if (lungeL == null) lungeL = slashL;

        if (pose == CombatPose.DAGGER_VEIL) {
            if (behindPass) {
                if ("left".equals(dir)) drawScaled(g2, idleR, tileX + 12 * scale, tileY + 14 * scale, scale);
                else if ("right".equals(dir)) drawScaled(g2, idleL, tileX + 2 * scale, tileY + 14 * scale, scale);
                else if ("up".equals(dir)) {
                    drawScaled(g2, idleL, tileX + 2 * scale, tileY + 13 * scale, scale);
                    drawScaled(g2, idleR, tileX + 13 * scale, tileY + 13 * scale, scale);
                }
            } else {
                if ("down".equals(dir)) {
                    drawScaled(g2, idleL, tileX + 2 * scale, tileY + 14 * scale, scale);
                    drawScaled(g2, idleR, tileX + 13 * scale, tileY + 14 * scale, scale);
                } else if ("left".equals(dir)) drawScaled(g2, idleL, tileX + 2 * scale, tileY + 14 * scale, scale);
                else if ("right".equals(dir)) drawScaled(g2, idleR, tileX + 12 * scale, tileY + 14 * scale, scale);
            }
            return;
        }

        if (pose == CombatPose.DAGGER_SPIN || pose == CombatPose.SPIN) {
            boolean behind = "up".equals(dir);
            if (behind != behindPass) return;
            drawScaled(g2, spinL, tileX - 4 * scale, tileY + (10 + bobY) * scale, scale);
            drawScaled(g2, spinR, tileX + 16 * scale, tileY + (10 + bobY) * scale, scale);
            return;
        }

        if (pose == CombatPose.DAGGER_CROSS) {
            if (behindPass) {
                if ("up".equals(dir)) {
                    drawScaled(g2, crossL, tileX - 2 * scale, tileY + (8 + bobY) * scale, scale);
                    drawScaled(g2, crossR, tileX + 14 * scale, tileY + (8 + bobY) * scale, scale);
                } else if ("left".equals(dir)) {
                    drawScaled(g2, crossR, tileX + 13 * scale, tileY + (11 + bobY) * scale, scale);
                } else if ("right".equals(dir)) {
                    drawScaled(g2, crossL, tileX - 1 * scale, tileY + (11 + bobY) * scale, scale);
                }
            } else {
                if ("down".equals(dir)) {
                    drawScaled(g2, crossL, tileX - 2 * scale, tileY + (10 + bobY) * scale, scale);
                    drawScaled(g2, crossR, tileX + 14 * scale, tileY + (10 + bobY) * scale, scale);
                } else if ("left".equals(dir)) {
                    drawScaled(g2, crossL, tileX - 2 * scale, tileY + (10 + bobY) * scale, scale);
                } else if ("right".equals(dir)) {
                    drawScaled(g2, crossR, tileX + 14 * scale, tileY + (10 + bobY) * scale, scale);
                }
            }
            return;
        }

        if (pose == CombatPose.DAGGER_LUNGE) {
            if (behindPass) {
                if ("up".equals(dir)) {
                    drawScaled(g2, crossL, tileX - 1 * scale, tileY + (7 + bobY) * scale, scale);
                    drawScaled(g2, crossR, tileX + 13 * scale, tileY + (7 + bobY) * scale, scale);
                } else if ("left".equals(dir)) {
                    drawScaled(g2, idleR, tileX + 13 * scale, tileY + (14 + bobY) * scale, scale);
                } else if ("right".equals(dir)) {
                    drawScaled(g2, idleL, tileX + 1 * scale, tileY + (14 + bobY) * scale, scale);
                }
            } else {
                if ("left".equals(dir)) {
                    drawScaled(g2, lungeL, tileX - 5 * scale, tileY + (11 + bobY) * scale, scale);
                } else if ("right".equals(dir)) {
                    drawScaled(g2, lungeR, tileX + 17 * scale, tileY + (11 + bobY) * scale, scale);
                } else if ("down".equals(dir)) {
                    drawScaled(g2, lungeL, tileX - 3 * scale, tileY + (12 + bobY) * scale, scale);
                    drawScaled(g2, lungeR, tileX + 15 * scale, tileY + (12 + bobY) * scale, scale);
                }
            }
            return;
        }

        // DAGGER_SLASH_L / DAGGER_SLASH_R alternating rapid dual-blade strikes
        boolean leftLead = (pose == CombatPose.DAGGER_SLASH_L);
        if (behindPass) {
            if ("up".equals(dir)) {
                drawScaled(g2, leftLead ? slashL : idleL, tileX + (leftLead ? -1 : 1) * scale, tileY + (leftLead ? 8 : 13) * scale, scale);
                drawScaled(g2, leftLead ? idleR : slashR, tileX + (leftLead ? 13 : 14) * scale, tileY + (leftLead ? 13 : 8) * scale, scale);
            } else if ("left".equals(dir)) {
                drawScaled(g2, leftLead ? idleR : crossR, tileX + 12 * scale, tileY + (13 + bobY) * scale, scale);
            } else if ("right".equals(dir)) {
                drawScaled(g2, leftLead ? crossL : idleL, tileX + 1 * scale, tileY + (13 + bobY) * scale, scale);
            }
        } else {
            if ("down".equals(dir)) {
                drawScaled(g2, leftLead ? slashL : idleL, tileX + (leftLead ? -1 : 1) * scale, tileY + (leftLead ? 10 : 14) * scale, scale);
                drawScaled(g2, leftLead ? idleR : slashR, tileX + (leftLead ? 13 : 14) * scale, tileY + (leftLead ? 14 : 10) * scale, scale);
            } else if ("left".equals(dir)) {
                drawScaled(g2, leftLead ? slashL : lungeL, tileX + (leftLead ? 0 : -4) * scale, tileY + (10 + bobY) * scale, scale);
            } else if ("right".equals(dir)) {
                drawScaled(g2, leftLead ? lungeR : slashR, tileX + (leftLead ? 16 : 12) * scale, tileY + (10 + bobY) * scale, scale);
            }
        }
    }

    private static void drawWandererCloakPass(Graphics2D g2, String dir, int bobY, String cloakId,
                                              CombatPose pose, int tileX, int tileY, int scale, boolean behindPass) {
        boolean veiled = (pose == CombatPose.DAGGER_VEIL || pose == CombatPose.PARRY);
        boolean behind;
        int sx, sy;
        String file;
        switch (dir) {
            case "up":
                behind = false;
                sx = 6;
                sy = 12 + bobY;
                file = "shield_" + cloakId + (veiled ? "_guard.png" : "_up.png");
                break;
            case "left":
                behind = true;
                sx = 13;
                sy = (veiled ? 11 : 12) + bobY;
                file = "shield_" + cloakId + "_left.png";
                break;
            case "right":
                behind = true;
                sx = -1;
                sy = (veiled ? 11 : 12) + bobY;
                file = "shield_" + cloakId + "_right.png";
                break;
            default:
                behind = true;
                sx = 6;
                sy = 12 + bobY;
                file = "shield_" + cloakId + (veiled ? "_guard.png" : "_down.png");
                break;
        }
        if (behind != behindPass) return;
        BufferedImage cloak = loadLayer(HeroClass.WANDERER, file);
        if (cloak != null) {
            drawScaled(g2, cloak, tileX + sx * scale, tileY + sy * scale, scale);
        }
    }

    private static void drawWeaponPass(Graphics2D g2,
                                       HeroClass hero,
                                       String dir,
                                       int frameIdx,
                                       int bobY,
                                       String weaponId,
                                       boolean isAttacking,
                                       int tileX,
                                       int tileY,
                                       int scale,
                                       boolean behindPass) {
        if (weaponId == null || weaponId.isBlank() || "none".equals(weaponId)) {
            return;
        }
        switch (hero) {
            case FIGHTER: {
                int dirIdx = dirIndex(dir);
                int[] anchor = isAttacking ? FIGHTER_STRIKE_ANCHORS[dirIdx] : FIGHTER_ANCHORS[dirIdx][frameIdx];
                boolean behind = anchor[2] == 1;
                if (behind != behindPass) return;
                boolean flip = anchor[3] == 1;
                String pose = isAttacking ? (flip ? "strike_flip" : "strike") : (flip ? "idle_flip" : "idle");
                BufferedImage wpn = loadLayer(hero, "wpn_" + weaponId + "_" + pose + ".png");
                if (wpn == null) return;
                int gx = flip ? 3 : 8;
                int gy = isAttacking ? 8 : 3;
                int wx = anchor[0] - gx;
                int wy = anchor[1] - gy;
                drawScaled(g2, wpn, tileX + wx * scale, tileY + wy * scale, scale);
                break;
            }
            case RANGER: {
                boolean behind = "up".equals(dir);
                if (behind != behindPass) return;
                BufferedImage bow;
                int wx;
                int wy;
                if (!isAttacking) {
                    if ("down".equals(dir)) {
                        bow = loadLayer(hero, "bow_" + weaponId + "_idle.png");
                        wx = 6; wy = 11 + bobY;
                    } else if ("left".equals(dir)) {
                        bow = loadLayer(hero, "bow_" + weaponId + "_idle_flip.png");
                        wx = -1; wy = 11 + bobY;
                    } else if ("right".equals(dir)) {
                        bow = loadLayer(hero, "bow_" + weaponId + "_idle.png");
                        wx = 7; wy = 11 + bobY;
                    } else {
                        bow = loadLayer(hero, "bow_" + weaponId + "_idle.png");
                        wx = 6; wy = 11 + bobY;
                    }
                } else {
                    if ("down".equals(dir)) {
                        bow = loadLayer(hero, "bow_" + weaponId + "_aim.png");
                        wx = 11; wy = 8 + bobY;
                    } else if ("left".equals(dir)) {
                        bow = loadLayer(hero, "bow_" + weaponId + "_aim_flip.png");
                        wx = -2; wy = 8 + bobY;
                    } else if ("right".equals(dir)) {
                        bow = loadLayer(hero, "bow_" + weaponId + "_aim.png");
                        wx = 10; wy = 8 + bobY;
                    } else {
                        bow = loadLayer(hero, "bow_" + weaponId + "_aim.png");
                        wx = 10; wy = 6 + bobY;
                    }
                }
                if (bow != null) {
                    drawScaled(g2, bow, tileX + wx * scale, tileY + wy * scale, scale);
                }
                break;
            }
            case SCHOLAR: {
                boolean behind = "up".equals(dir);
                if (behind != behindPass) return;
                BufferedImage wand;
                int wx;
                int wy;
                if (!isAttacking) {
                    if ("down".equals(dir)) {
                        wand = loadLayer(hero, "wand_" + weaponId + "_idle.png");
                        wx = -1; wy = 3 + bobY;
                    } else if ("left".equals(dir)) {
                        wand = loadLayer(hero, "wand_" + weaponId + "_idle.png");
                        wx = 1; wy = 3 + bobY;
                    } else if ("right".equals(dir)) {
                        wand = loadLayer(hero, "wand_" + weaponId + "_idle_flip.png");
                        wx = 12; wy = 3 + bobY;
                    } else {
                        wand = loadLayer(hero, "wand_" + weaponId + "_idle_flip.png");
                        wx = 14; wy = 3 + bobY;
                    }
                } else {
                    if ("down".equals(dir)) {
                        wand = loadLayer(hero, "wand_" + weaponId + "_cast_flip.png");
                        wx = -4; wy = 5 + bobY;
                    } else if ("left".equals(dir)) {
                        wand = loadLayer(hero, "wand_" + weaponId + "_cast_flip.png");
                        wx = -3; wy = 5 + bobY;
                    } else if ("right".equals(dir)) {
                        wand = loadLayer(hero, "wand_" + weaponId + "_cast.png");
                        wx = 10; wy = 5 + bobY;
                    } else {
                        wand = loadLayer(hero, "wand_" + weaponId + "_cast.png");
                        wx = 10; wy = 3 + bobY;
                    }
                }
                if (wand != null) {
                    drawScaled(g2, wand, tileX + wx * scale, tileY + wy * scale, scale);
                }
                break;
            }
            case WANDERER: {
                BufferedImage idleL = loadLayer(hero, "wpn_" + weaponId + "_idle.png");
                BufferedImage idleR = loadLayer(hero, "wpn_" + weaponId + "_idle_flip.png");
                BufferedImage slashL = loadLayer(hero, "wpn_" + weaponId + "_slash.png");
                BufferedImage slashR = loadLayer(hero, "wpn_" + weaponId + "_slash_flip.png");
                if (idleL == null) return;
                if (behindPass) {
                    if (!isAttacking) {
                        if ("left".equals(dir)) drawScaled(g2, idleR, tileX + 12 * scale, tileY + (14 + bobY) * scale, scale);
                        else if ("right".equals(dir)) drawScaled(g2, idleL, tileX + 2 * scale, tileY + (14 + bobY) * scale, scale);
                        else if ("up".equals(dir)) {
                            drawScaled(g2, idleL, tileX + 1 * scale, tileY + (13 + bobY) * scale, scale);
                            drawScaled(g2, idleR, tileX + 13 * scale, tileY + (13 + bobY) * scale, scale);
                        }
                    } else {
                        if ("left".equals(dir)) drawScaled(g2, idleR, tileX + 12 * scale, tileY + (14 + bobY) * scale, scale);
                        else if ("right".equals(dir)) drawScaled(g2, idleL, tileX + 2 * scale, tileY + (14 + bobY) * scale, scale);
                        else if ("up".equals(dir)) {
                            drawScaled(g2, slashL, tileX + 0 * scale, tileY + (9 + bobY) * scale, scale);
                            drawScaled(g2, slashR, tileX + 13 * scale, tileY + (9 + bobY) * scale, scale);
                        }
                    }
                } else {
                    if (!isAttacking) {
                        if ("down".equals(dir)) {
                            drawScaled(g2, idleL, tileX + 1 * scale, tileY + (14 + bobY) * scale, scale);
                            drawScaled(g2, idleR, tileX + 13 * scale, tileY + (14 + bobY) * scale, scale);
                        } else if ("left".equals(dir)) {
                            drawScaled(g2, idleL, tileX + 3 * scale, tileY + (14 + bobY) * scale, scale);
                        } else if ("right".equals(dir)) {
                            drawScaled(g2, idleR, tileX + 11 * scale, tileY + (14 + bobY) * scale, scale);
                        }
                    } else {
                        if ("down".equals(dir)) {
                            drawScaled(g2, slashL, tileX + 0 * scale, tileY + (10 + bobY) * scale, scale);
                            drawScaled(g2, slashR, tileX + 13 * scale, tileY + (10 + bobY) * scale, scale);
                        } else if ("left".equals(dir)) {
                            drawScaled(g2, slashL, tileX + 2 * scale, tileY + (10 + bobY) * scale, scale);
                        } else if ("right".equals(dir)) {
                            drawScaled(g2, slashR, tileX + 11 * scale, tileY + (10 + bobY) * scale, scale);
                        }
                    }
                }
                break;
            }
        }
    }

    private static void drawScaled(Graphics2D g2, BufferedImage img, int x, int y, int scale) {
        if (img == null) return;
        g2.drawImage(img, x, y, img.getWidth() * scale, img.getHeight() * scale, null);
    }

    /**
     * Renders a padded 32*scale x 28*scale composite image (zero weapon clipping) for offline previews/tests.
     */
    public static BufferedImage renderPaddedComposite(HeroClass hero,
                                                      String dir,
                                                      int frameIdx,
                                                      String armorId,
                                                      String headId,
                                                      String weaponId,
                                                      boolean isAttacking,
                                                      int scale) {
        int s = Math.max(1, scale);
        BufferedImage out = new BufferedImage(COMPOSITE_NATIVE_W * s, COMPOSITE_NATIVE_H * s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        drawHero(g2, hero, dir, frameIdx, armorId, headId, weaponId, isAttacking,
                COMPOSITE_PAD_X * s, COMPOSITE_PAD_Y * s, s);
        g2.dispose();
        return out;
    }

    /**
     * Renders a crisp 24*scale x 24*scale sprite (e.g. 48x48 for Player.down1..4 legacy slots).
     */
    public static BufferedImage renderTileComposite(HeroClass hero,
                                                    String dir,
                                                    int frameIdx,
                                                    String armorId,
                                                    String headId,
                                                    String weaponId,
                                                    boolean isAttacking,
                                                    int scale) {
        int s = Math.max(1, scale);
        BufferedImage out = new BufferedImage(NATIVE_SIZE * s, NATIVE_SIZE * s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        drawHero(g2, hero, dir, frameIdx, armorId, headId, weaponId, isAttacking, 0, 0, s);
        g2.dispose();
        return out;
    }

    /**
     * Draws a hero neatly centered inside any UI frame (HUD portrait, Character Screen, Hero Select card)
     * using exact integer pixel scaling (no blurry fractional resampling).
     */
    public static void drawHeroCentered(Graphics2D g2,
                                        HeroClass hero,
                                        String dir,
                                        int frameIdx,
                                        String armorId,
                                        String headId,
                                        String weaponId,
                                        boolean isAttacking,
                                        int boxX,
                                        int boxY,
                                        int boxW,
                                        int boxH,
                                        boolean withGroundShadow) {
        String defaultOffhand = hero == HeroClass.FIGHTER ? "wood"
                : (hero == HeroClass.RANGER ? "quiver_leather"
                : (hero == HeroClass.SCHOLAR ? "tome_novice"
                : (hero == HeroClass.WANDERER ? "cloak_drifter" : null)));
        drawHeroCentered(g2, hero, dir, frameIdx, armorId, headId, weaponId,
                defaultOffhand,
                isAttacking ? CombatPose.STRIKE : CombatPose.IDLE,
                boxX, boxY, boxW, boxH, withGroundShadow);
    }

    public static void drawHeroCentered(Graphics2D g2,
                                        HeroClass hero,
                                        String dir,
                                        int frameIdx,
                                        String armorId,
                                        String headId,
                                        String weaponId,
                                        String shieldId,
                                        CombatPose pose,
                                        int boxX,
                                        int boxY,
                                        int boxW,
                                        int boxH,
                                        boolean withGroundShadow) {
        if (g2 == null) return;
        int scale = Math.min(5, Math.max(1, Math.min(boxW / 28, boxH / 26)));
        int tileX = boxX + (boxW - NATIVE_SIZE * scale) / 2;
        int tileY = boxY + (boxH - NATIVE_SIZE * scale) / 2;
        if (withGroundShadow) {
            g2.setColor(new Color(18, 22, 16, 85));
            int sw = Math.round(13f * scale);
            int sh = Math.round(4f * scale);
            g2.fillOval(tileX + (NATIVE_SIZE * scale - sw) / 2, tileY + 20 * scale, sw, sh);
        }
        drawHero(g2, hero, dir, frameIdx, armorId, headId, weaponId, shieldId, pose, tileX, tileY, scale);
    }

    /**
     * Creates a crisp nearest-neighbor inventory/shop/blacksmith icon directly from the native layer PNG.
     * Crops to the non-transparent pixel bounding box and scales by the largest clean integer factor.
     */
    public static BufferedImage createGearIcon(HeroClass hero, String layerKind, String layerId, int size) {
        if (hero == null) hero = HeroClass.FIGHTER;
        int targetSize = Math.max(16, size);
        String key = hero.name() + "|" + layerKind + "|" + layerId + "|" + targetSize;
        BufferedImage cached = ICON_CACHE.get(key);
        if (cached != null) return cached;

        String filename;
        if ("armor".equals(layerKind)) {
            filename = "armor_" + layerId + "_down_1.png";
        } else if ("head".equals(layerKind)) {
            filename = "head_" + layerId + "_down.png";
        } else if ("shield".equals(layerKind)) {
            filename = "shield_" + layerId + "_guard.png";
        } else {
            filename = hero.weaponPrefix + "_" + layerId + "_idle.png";
        }
        BufferedImage raw = loadLayer(hero, filename);
        BufferedImage icon = new BufferedImage(targetSize, targetSize, BufferedImage.TYPE_INT_ARGB);
        if (raw == null) {
            ICON_CACHE.put(key, icon);
            return icon;
        }

        // Find tight non-transparent bounding box
        int minX = raw.getWidth(), minY = raw.getHeight(), maxX = -1, maxY = -1;
        for (int y = 0; y < raw.getHeight(); y++) {
            for (int x = 0; x < raw.getWidth(); x++) {
                if (((raw.getRGB(x, y) >>> 24) & 0xFF) > 10) {
                    if (x < minX) minX = x;
                    if (y < minY) minY = y;
                    if (x > maxX) maxX = x;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (maxX < minX || maxY < minY) {
            ICON_CACHE.put(key, icon);
            return icon;
        }
        int cw = maxX - minX + 1;
        int ch = maxY - minY + 1;
        BufferedImage crop = raw.getSubimage(minX, minY, cw, ch);

        Graphics2D g2 = icon.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        int inner = targetSize - 4;

        // Wanderer dual weapons show BOTH blades crossed/paired in the icon!
        if (hero == HeroClass.WANDERER && "weapon".equals(layerKind)) {
            BufferedImage flip = loadLayer(hero, "wpn_" + layerId + "_idle_flip.png");
            int pairW = cw * 2 + 2;
            int scale = Math.max(1, Math.min(inner / Math.max(1, pairW), inner / Math.max(1, ch)));
            int drawW = cw * scale;
            int drawH = ch * scale;
            int totalW = drawW * 2 + 2 * scale;
            int ox = (targetSize - totalW) / 2;
            int oy = (targetSize - drawH) / 2;
            g2.drawImage(crop, ox, oy, drawW, drawH, null);
            if (flip != null) {
                BufferedImage cropR = flip.getSubimage(
                        Math.max(0, flip.getWidth() - 1 - maxX), minY,
                        Math.min(cw, flip.getWidth() - Math.max(0, flip.getWidth() - 1 - maxX)), ch);
                g2.drawImage(cropR, ox + drawW + 2 * scale, oy, drawW, drawH, null);
            }
        } else {
            int scale = Math.max(1, Math.min(inner / Math.max(1, cw), inner / Math.max(1, ch)));
            int drawW = cw * scale;
            int drawH = ch * scale;
            int ox = (targetSize - drawW) / 2;
            int oy = (targetSize - drawH) / 2;
            g2.drawImage(crop, ox, oy, drawW, drawH, null);
        }
        g2.dispose();

        ICON_CACHE.put(key, icon);
        return icon;
    }

    private static String normalizeDir(String dir) {
        if (dir == null) return "down";
        switch (dir.toLowerCase()) {
            case "up": return "up";
            case "left": return "left";
            case "right": return "right";
            default: return "down";
        }
    }

    private static int dirIndex(String dir) {
        switch (dir) {
            case "left": return 1;
            case "right": return 2;
            case "up": return 3;
            default: return 0;
        }
    }
}
