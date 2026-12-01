package world;

import entity.Entity;
import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import my2dgame.Gamepanel;
import objectclass.objSap;
import objectclass.objTimber;
import objectclass.objTreeSeed;
import systems.SkillSystem;

/**
 * Multi-stage choppable tree modeled on StardewValley.TerrainFeatures.Tree
 * (REA ref: ev_9b461579... seedStage..treeStage, health, stump, shake, dayUpdate).
 * Supports both single-tile planted trees and 2x2 map-converted biome trees.
 */
public class TreeNode extends WorldNode {
    public static final int STAGE_SEED = 0;
    public static final int STAGE_SPROUT = 1;
    public static final int STAGE_SAPLING = 2;
    public static final int STAGE_BUSH = 3;
    public static final int STAGE_MATURE = 4;

    public static final int TRUNK_MAX_HP = 10;
    public static final int STUMP_MAX_HP = 4;

    public int growthStage;
    public int health;
    public int maxHealth;
    public boolean stump;
    public boolean shakenToday;
    public boolean hasTapper = false;
    public int tapperDaysLeft = 0;
    public boolean tapperReady = false;
    public int fallTicks = 0;
    public int fallDir = 1;

    /** True when converted from a 2x2 static map tree quad (col..col+1, row-1..row). */
    public final boolean quadAligned;
    /** True for frosted winter pine trees (Map 7). */
    public final boolean winterStyle;
    /** True for map-converted trees (only serialized when modified from default state). */
    public final boolean convertedFromMap;
    private final int initialStage;

    public TreeNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow, int initialStage) {
        this(gp, nodeId, mapId, tileCol, tileRow, initialStage, false, mapId == 7, false);
    }

    public TreeNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow,
                    int initialStage, boolean quadAligned, boolean winterStyle, boolean convertedFromMap) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.quadAligned = quadAligned;
        this.winterStyle = winterStyle;
        this.convertedFromMap = convertedFromMap;
        this.name = winterStyle ? "Snow Pine" : "Island Tree";
        this.growthStage = Math.max(STAGE_SEED, Math.min(STAGE_MATURE, initialStage));
        this.initialStage = this.growthStage;
        this.stump = false;
        this.shakenToday = false;
        this.maxHealth = (growthStage == STAGE_MATURE) ? TRUNK_MAX_HP : 4;
        this.health = this.maxHealth;
        this.collision = (growthStage >= STAGE_BUSH);
        updateSolidBox();
    }

    private void updateSolidBox() {
        int tile = gp.PlayerTileSize;
        if (quadAligned) {
            if (stump) {
                this.solidArea = new Rectangle(tile / 2 + 8, 12, tile - 16, tile - 14);
            } else {
                // Centered tightly around the 96px tree's trunk base so player can walk & chop cleanly
                this.solidArea = new Rectangle(tile / 2, 12, tile, tile - 14);
            }
        } else {
            this.solidArea = new Rectangle(8, 12, tile - 16, tile - 14);
        }
        this.solidAreaDefaultX = solidArea.x;
        this.solidAreaDefaultY = solidArea.y;
        this.solidAreax = solidArea.x;
        this.solidAreay = solidArea.y;
    }

    public boolean isModifiedFromDefault() {
        return !alive || stump || shakenToday || hasTapper || growthStage != initialStage || health != maxHealth;
    }

    public int tapperCycleDays() {
        return (gp.professions != null && gp.professions.has("tapper")) ? 2 : 3;
    }

    /** Attaches a Tapper onto this mature, non-stump tree (returns true if mounted cleanly). */
    public boolean attachTapper(Player player) {
        if (!alive || stump || growthStage < STAGE_MATURE) {
            if (gp.ui != null) {
                gp.ui.addMessage("Tappers can only be mounted on mature trees.", new Color(255, 198, 112));
            }
            return false;
        }
        if (hasTapper) {
            if (gp.ui != null) {
                gp.ui.addMessage("This tree already has a Tapper attached!", new Color(246, 218, 128));
            }
            return false;
        }
        hasTapper = true;
        tapperReady = false;
        tapperDaysLeft = tapperCycleDays();
        shakeTimer = 10;
        gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
        if (gp.ui != null) {
            String prod = winterStyle ? objectclass.objTreeResin.PINE_TAR : objectclass.objTreeResin.OAK_RESIN;
            gp.ui.addMessage("Mounted Tapper! Collecting " + prod + " in " + tapperDaysLeft + " days.",
                    new Color(255, 224, 112));
        }
        return true;
    }

    @Override
    public void update() {
        super.update();
        if (fallTicks > 0) {
            fallTicks--;
        }
    }

    @Override
    public boolean onInteract(Player player) {
        if (!alive || stump || growthStage < STAGE_MATURE) {
            return false;
        }
        // 1. Collect ready Oak Resin / Pine Tar from attached Tapper!
        if (hasTapper) {
            if (tapperReady) {
                String prodName = winterStyle ? objectclass.objTreeResin.PINE_TAR : objectclass.objTreeResin.OAK_RESIN;
                Entity out = gp.eGenerator.getObject(prodName);
                if (out != null && player.canObtainItem(out)) {
                    tapperReady = false;
                    tapperDaysLeft = tapperCycleDays();
                    player.gainSkillXp(SkillSystem.FORAGING, 10);
                    player.fieldJournal.recordMachineProcessed();
                    gp.playSE(Sounclass.Sounds.SFX_FANFARE);
                    gp.ui.addMessage("Harvested " + prodName + " from Tapper! (+10 Foraging XP)",
                            new Color(255, 224, 96));
                } else {
                    gp.ui.addMessage("Backpack full! Free a slot to collect from Tapper.", new Color(255, 178, 102));
                }
                return true;
            }
            gp.ui.addMessage("Tapper is collecting resin (" + tapperDaysLeft + " day(s) left).",
                    new Color(246, 218, 128));
            shakeTimer = 6;
            return true;
        }
        // 2. If player holds a Tapper on the hotbar, mount it directly via [Enter]!
        Entity held = player.getActiveHotbarItem();
        if (held != null && objectclass.objPlaceableItem.KIND_TAPPER.equals(held.placeableKind)) {
            if (attachTapper(player)) {
                if (held.amount > 1) {
                    held.amount--;
                } else {
                    player.inventory.remove(player.hotbarIndex);
                }
            }
            return true;
        }
        if (shakenToday) {
            shakeTimer = 8;
            gp.ui.addMessage("Nothing else falls from this tree today.", new Color(210, 210, 210));
            return true;
        }
        shakenToday = true;
        shakeTimer = 14;
        int dropOx = quadAligned ? gp.PlayerTileSize / 2 : 0;
        spawnGroundDrop(new objTreeSeed(gp), 1, dropOx, gp.PlayerTileSize - 8);
        player.gainSkillXp(SkillSystem.FORAGING, 2);
        gp.ui.addMessage("Shook loose a Tree Seed!", new Color(184, 240, 148));
        return true;
    }

    @Override
    public boolean onToolHit(Player player, Entity tool) {
        if (!alive || tool == null) {
            return false;
        }
        if (tool.type != type_axe) {
            shakeTimer = 6;
            gp.ui.addMessage("Equip an Axe to chop trees.", new Color(255, 212, 110));
            return true;
        }

        // Stardew safety: first Axe swing pops an attached Tapper cleanly back into inventory!
        if (hasTapper) {
            Entity tapItem = objectclass.objPlaceableItem.forName(gp, objectclass.objPlaceableItem.TAPPER);
            if (tapItem != null && !player.canObtainItem(tapItem)) {
                player.dropItem(tapItem);
            }
            hasTapper = false;
            tapperReady = false;
            tapperDaysLeft = 0;
            shakeTimer = 10;
            gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
            gp.ui.addMessage("Detached Tapper from tree!", new Color(255, 224, 128));
            return true;
        }

        int damage = 2 + (tool.toolTier * 2);
        health = Math.max(0, health - damage);
        shakeTimer = 12;
        gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);

        int centerOx = quadAligned ? gp.PlayerTileSize / 2 : 0;
        double fxX = worldx + centerOx + gp.PlayerTileSize * 0.5;
        double fxY = worldy + gp.PlayerTileSize * 0.45;
        if (gp.lifeVfx != null) {
            gp.lifeVfx.spawnTreeChopHit(fxX, fxY, winterStyle);
        }

        if (growthStage < STAGE_MATURE) {
            if (health <= 0) {
                alive = false;
                collision = false;
                spawnGroundDrop(new objTimber(gp), 1, centerOx, 8);
                player.gainSkillXp(SkillSystem.FORAGING, 4);
                gp.ui.addMessage("Cleared young sapling (+1 Timber)", new Color(190, 240, 150));
            }
            return true;
        }

        if (!stump) {
            if (health <= 0) {
                // Trunk felled -> transitions cleanly into stump with one-time trunk drops.
                stump = true;
                maxHealth = STUMP_MAX_HP;
                health = STUMP_MAX_HP;
                updateSolidBox();
                double trunkCenterX = worldx + centerOx;
                fallDir = (player.worldx <= trunkCenterX) ? 1 : -1;
                fallTicks = 24;
                if (gp.lifeVfx != null) {
                    gp.lifeVfx.spawnTreeFellBurst(fxX, fxY, fallDir, winterStyle);
                }

                int timberCount = 4 + player.skills.bonusDropCount(SkillSystem.FORAGING);
                if (gp.professions != null && gp.professions.has("forester")) {
                    timberCount += Math.max(1, timberCount / 4);
                }
                spawnGroundDrop(new objTimber(gp), timberCount, centerOx + fallDir * 28, 6);
                spawnGroundDrop(new objSap(gp), 2, centerOx + fallDir * 14, 18);
                if (gp.professions != null && gp.professions.has("lumberjack")) {
                    spawnGroundDrop(new objectclass.objHardwood(gp), 1, centerOx - fallDir * 22, 18);
                }
                if (!shakenToday) {
                    spawnGroundDrop(new objTreeSeed(gp), 1, centerOx - fallDir * 14, 14);
                    shakenToday = true;
                }
                player.gainSkillXp(SkillSystem.FORAGING, 12);
                player.fieldJournal.recordTreeChopped();
                gp.ui.addMessage("Tree felled! (+" + timberCount + " Timber, +2 Sap)", new Color(165, 248, 140));
            }
        } else {
            if (health <= 0) {
                alive = false;
                collision = false;
                spawnGroundDrop(new objTimber(gp), 2, centerOx, 8);
                player.gainSkillXp(SkillSystem.FORAGING, 4);
                player.fieldJournal.recordStumpCleared();
                gp.ui.addMessage("Stump cleared! (+2 Timber)", new Color(165, 248, 140));
            }
        }
        return true;
    }

    @Override
    public void onNewDay() {
        shakenToday = false;
        if (!alive) {
            return;
        }
        if (!stump && growthStage < STAGE_MATURE) {
            growthStage++;
            if (growthStage >= STAGE_BUSH) {
                collision = true;
            }
            if (growthStage == STAGE_MATURE) {
                maxHealth = TRUNK_MAX_HP;
                health = TRUNK_MAX_HP;
            }
            updateSolidBox();
        }
        if (hasTapper && !stump && growthStage == STAGE_MATURE && !tapperReady) {
            tapperDaysLeft = Math.max(0, tapperDaysLeft - 1);
            if (tapperDaysLeft <= 0) {
                tapperReady = true;
            }
        }
    }

    @Override
    public String serializeState() {
        String base = (alive ? "1" : "0") + "," + growthStage + "," + health + "," + (stump ? "1" : "0") + "," + (shakenToday ? "1" : "0");
        if (hasTapper) {
            return base + ",1," + tapperDaysLeft + "," + (tapperReady ? "1" : "0");
        }
        return base;
    }

    @Override
    public void applySerializedState(String state) {
        if (state == null || state.isBlank()) return;
        String[] p = state.split(",");
        if (p.length >= 5) {
            alive = "1".equals(p[0]);
            growthStage = Integer.parseInt(p[1]);
            health = Integer.parseInt(p[2]);
            stump = "1".equals(p[3]);
            shakenToday = "1".equals(p[4]);
            if (p.length >= 8) {
                hasTapper = "1".equals(p[5]);
                tapperDaysLeft = Math.max(0, Integer.parseInt(p[6]));
                tapperReady = "1".equals(p[7]);
            } else {
                hasTapper = false;
                tapperDaysLeft = 0;
                tapperReady = false;
            }
            maxHealth = stump ? STUMP_MAX_HP : (growthStage == STAGE_MATURE ? TRUNK_MAX_HP : 4);
            collision = alive && (stump || growthStage >= STAGE_BUSH);
            updateSolidBox();
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!alive) return;
        double sx = computeScreenX();
        double sy = computeScreenY();
        int tile = gp.PlayerTileSize;
        if (!isOnScreen(sx, sy, tile * 3)) return;

        int x = (int) Math.round(sx) + shakeDx();
        int y = (int) Math.round(sy);
        drawAt(g2, x, y, true);
    }

    /** Renders the tree at a given screen-space anchor (shared with TitleScene panoramas). */
    public void drawAt(Graphics2D g2, int x, int y, boolean showHudCues) {
        if (!alive) return;
        int tile = gp.PlayerTileSize;
        int centerOx = quadAligned ? tile / 2 : 0;

        // Ground shadow
        g2.setColor(new Color(28, 22, 38, 72));
        if (quadAligned && growthStage == STAGE_MATURE && !stump) {
            g2.fillOval(x + 12, y + tile - 14, tile * 2 - 24, 14);
        } else {
            g2.fillOval(x + centerOx + 4, y + tile - 12, tile - 8, 12);
        }

        if (stump) {
            String stumpKey = winterStyle ? "tree_stump_winter" : "tree_stump";
            g2.drawImage(objectclass.WorldPixelSprites.get(stumpKey, tile, tile),
                    x + centerOx, y, tile, tile, null);

            // Brief falling canopy effect right after felling
            if (fallTicks > 0) {
                float p = 1f - (fallTicks / 24f);
                int fx = x + centerOx + 12 + (int) (fallDir * p * 46);
                int fy = y + 8 + (int) (p * 18);
                Color canopyCol = winterStyle
                        ? new Color(188, 230, 250, Math.max(40, (int) (210 * (1f - p))))
                        : new Color(47, 122, 62, Math.max(40, (int) (210 * (1f - p))));
                g2.setColor(canopyCol);
                g2.fillRect(fx - 18, fy - 18, 42, 30);
            }
            if (showHudCues) {
                drawMiniHpBar(g2, x + centerOx + 6, y + 4, tile - 12, health, maxHealth);
            }
            return;
        }

        if (growthStage == STAGE_SEED) {
            g2.drawImage(objectclass.PixelArtIcons.get("tree_seed", tile), x + centerOx, y, tile, tile, null);
        } else if (growthStage == STAGE_SPROUT) {
            g2.drawImage(objectclass.WorldPixelSprites.get("crop_sprout", tile, tile), x + centerOx, y, tile, tile, null);
        } else if (growthStage == STAGE_SAPLING || growthStage == STAGE_BUSH) {
            g2.drawImage(objectclass.WorldPixelSprites.get("tree_sapling", tile, tile), x + centerOx, y, tile, tile, null);
        } else {
            // Native 96x96 pixel-art Island Oak or Winter Snow Pine
            int drawX = quadAligned ? x : (x - tile / 2);
            int drawY = y - tile;
            String spriteKey = winterStyle ? "tree_mature_winter_96" : "tree_mature_oak_96";
            g2.drawImage(objectclass.WorldPixelSprites.get(spriteKey, tile * 2, tile * 2),
                    drawX, drawY, tile * 2, tile * 2, null);

            if (hasTapper) {
                int tx = drawX + tile / 2;
                int ty = drawY + tile + 2;
                String tapKey = tapperReady ? "tapper_ready" : "tapper_world";
                g2.drawImage(objectclass.WorldPixelSprites.get(tapKey, tile, tile), tx, ty, tile, tile, null);
                if (tapperReady && showHudCues) {
                    int bob = (int) Math.round(Math.sin(gp.frameCount * 0.14) * 3.0);
                    int bx = tx + tile / 2 - 12;
                    int by = ty - 20 + bob;
                    g2.setColor(new Color(252, 246, 224, 240));
                    g2.fillRoundRect(bx, by, 24, 24, 6, 6);
                    g2.setColor(objectclass.PixelArtIcons.INK);
                    g2.drawRoundRect(bx, by, 24, 24, 6, 6);
                    String iconKey = winterStyle ? "pine_tar" : "oak_resin";
                    g2.drawImage(objectclass.PixelArtIcons.get(iconKey, 16), bx + 4, by + 4, 16, 16, null);
                }
            }

            if (showHudCues) {
                // Only show the mini HP bar once damaged (keeps whole groves clean & uncluttered!)
                drawMiniHpBar(g2, drawX + tile / 2 + 4, drawY - 6, tile - 8, health, maxHealth);
            }
        }
    }
}
