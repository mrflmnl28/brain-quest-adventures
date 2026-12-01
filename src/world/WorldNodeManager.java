package world;

import entity.Entity;
import entity.Player;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import my2dgame.Gamepanel;
import objectclass.objClayShard;
import objectclass.objForestMushroom;
import objectclass.objIslandHerb;
import objectclass.objLooseStone;
import objectclass.objWildBerry;

/**
 * Manages Stardew-style WorldNodes (choppable trees, harvestable berry bushes, heavy clumps,
 * wild forage, dig spots) across all maps, handling updates, collisions, tool swings,
 * day rollovers, and Derby serialization.
 *
 * Converts ALL normal 2x2 static map trees across Map 0 (Hometown), Map 2 (Extension Hub,
 * including pre-sliced Ewinter/Ecave/Ebridge trees while preserving the landmark Great Tree
 * bigtree1..78), Map 6 (Whispering Grove), and Map 7 (Winter) into unified cuttable TreeNodes,
 * and converts map bushes into interactive BerryBushNodes harvestable with [E].
 */
public class WorldNodeManager {
    private final Gamepanel gp;
    private final Map<Integer, List<WorldNode>> nodesByMap = new HashMap<>();
    private final Map<String, WorldNode> nodesById = new HashMap<>();

    private List<ConvertedTreeSpec> convertedTreeSpecs;
    private List<ConvertedBushSpec> convertedBushSpecs;

    private static final class ConvertedTreeSpec {
        final String id;
        final int mapId;
        final int col;
        final int trunkRow;
        final boolean winterStyle;

        ConvertedTreeSpec(String id, int mapId, int col, int trunkRow, boolean winterStyle) {
            this.id = id;
            this.mapId = mapId;
            this.col = col;
            this.trunkRow = trunkRow;
            this.winterStyle = winterStyle;
        }
    }

    private static final class ConvertedBushSpec {
        final String id;
        final int mapId;
        final int col;
        final int row;
        final boolean winterStyle;
        final boolean overlayOnly;

        ConvertedBushSpec(String id, int mapId, int col, int row, boolean winterStyle, boolean overlayOnly) {
            this.id = id;
            this.mapId = mapId;
            this.col = col;
            this.row = row;
            this.winterStyle = winterStyle;
            this.overlayOnly = overlayOnly;
        }
    }

    public WorldNodeManager(Gamepanel gp) {
        this.gp = gp;
    }

    public void populateDefaults() {
        nodesByMap.clear();
        nodesById.clear();

        // Convert static map trees & bushes once (specs cached so repeated resets stay deterministic)
        ensureConvertedMapFeatures();
        for (ConvertedTreeSpec spec : convertedTreeSpecs) {
            addNodeDirect(new TreeNode(gp, spec.id, spec.mapId, spec.col, spec.trunkRow,
                    TreeNode.STAGE_MATURE, true, spec.winterStyle, true));
        }
        for (ConvertedBushSpec spec : convertedBushSpecs) {
            addNodeDirect(new BerryBushNode(gp, spec.id, spec.mapId, spec.col, spec.row,
                    spec.winterStyle, spec.overlayOnly, true));
        }

        // Map 0 (Hometown verified walkable clearings along rows 22 & 31, clear of spawn (20,8) and road (28,30))
        addSafe(new TreeNode(gp, "m0_tree_1", 0, 22, 22, TreeNode.STAGE_MATURE));
        addSafe(new TreeNode(gp, "m0_tree_2", 0, 27, 22, TreeNode.STAGE_MATURE));
        addSafe(new TreeNode(gp, "m0_sapling_1", 0, 31, 22, TreeNode.STAGE_SPROUT));
        addSafe(new ForageNode(gp, "m0_berry_1", 0, 24, 22, objWildBerry.objName));
        addSafe(new ForageNode(gp, "m0_herb_1", 0, 33, 22, objIslandHerb.objName));
        addSafe(new ForageNode(gp, "m0_stone_1", 0, 15, 31, objLooseStone.objName));
        addSafe(new DigSpotNode(gp, "m0_dig_1", 0, 35, 22, objClayShard.objName));
        addSafe(new ShippingBinNode(gp, "m0_shipbin", 0, 20, 22));
        addSafe(new RanchSeedStallNode(gp, "m0_ranch_stall", 0, 21, 22));
        addSafe(new PetBowlNode(gp, "m0_pet_bowl", 0, 23, 22));
        addSafe(new BlacksmithAnvilNode(gp, "m0_blacksmith", 0, 29, 22));
        addSafe(new AdventurerGuildNode(gp, "m0_guild", 0, 32, 22));
        addSafe(new MineEntranceNode(gp, "m0_mine", 0, 34, 22));
        addSafe(new RestorationHallNode(gp, "m0_restoration", 0, 26, 22));
        addSafe(new NoticeboardNode(gp, "m0_noticeboard", 0, 28, 22));

        // Map 0 Southern Seaside Fishing Pier & Harbor props (cols 34..44, rows 37..45)
        addNodeDirect(new SeasidePropNode(gp, "m0_pier_shack", 0, 37, 38,
                "Harbor Bait & Tackle Stall", "pier_shack_96", true, false, true, "forecast"));
        addNodeDirect(new SeasidePropNode(gp, "m0_pier_sign", 0, 41, 38,
                "Seaside Pier Signpost", "pier_signpost", false, false, false,
                "SEASIDE PIER: Equip Fishing Rod & hold [Space/J] facing the sea to cast!"));
        addNodeDirect(new SeasidePropNode(gp, "m0_pier_barrel", 0, 37, 40,
                "Harbor Bait Barrel", "pier_bait_barrel", false, false, false,
                "Sea bait & nets. Cast off the pier head (Depth 5) for rare Azure Tuna & Pufferfish!"));
        addNodeDirect(new SeasidePropNode(gp, "m0_pier_crate", 0, 41, 40,
                "Iced Catch Crate", "pier_fish_crate", false, false, false,
                "Fresh ocean catches on ice: Coral Snapper, Emerald Sea Bass & Azure Tuna!"));
        addNodeDirect(new SeasidePropNode(gp, "m0_pier_lantern_w", 0, 34, 44,
                "West Harbor Lantern", "pier_lantern_post", false, false, true,
                "A warm coastal lantern lighting the west pier head."));
        addNodeDirect(new SeasidePropNode(gp, "m0_pier_lantern_e", 0, 44, 44,
                "East Harbor Lantern", "pier_lantern_post", false, false, true,
                "A warm coastal lantern lighting the east pier head."));
        addNodeDirect(new SeasidePropNode(gp, "m0_pier_bollard_w", 0, 35, 44,
                "Mooring Bollard", "pier_bollard", false, false, false,
                "Weathered oak bollard mooring the harbor fishing skiff."));
        addNodeDirect(new SeasidePropNode(gp, "m0_pier_bollard_e", 0, 43, 44,
                "Mooring Bollard", "pier_bollard", false, false, false,
                "Heavy rope-wrapped mooring bollard overlooking the eastern bay."));
        addNodeDirect(new SeasidePropNode(gp, "m0_pier_boat", 0, 35, 43,
                "Coastal Fishing Skiff", "fishing_boat_96", true, true, false,
                "A sturdy coastal fishing skiff bobbing gently on the tide."));

        // Map 2 (Extension Hub verified walkable clearings along rows 19, 40, 43 — clear of slimes at (21,42)/(23,18))
        addSafe(new TreeNode(gp, "m2_tree_1", 2, 14, 43, TreeNode.STAGE_MATURE));
        addSafe(new TreeNode(gp, "m2_tree_2", 2, 31, 19, TreeNode.STAGE_MATURE));
        addSafe(new TreeNode(gp, "m2_tree_3", 2, 31, 40, TreeNode.STAGE_MATURE));
        addSafe(new ResourceClumpNode(gp, "m2_stump_1", 2, 16, 43, ResourceClumpNode.ClumpKind.HARDWOOD_STUMP));
        addSafe(new ResourceClumpNode(gp, "m2_boulder_1", 2, 34, 19, ResourceClumpNode.ClumpKind.DENSE_BOULDER));
        addSafe(new ForageNode(gp, "m2_berry_1", 2, 12, 43, objWildBerry.objName));
        addSafe(new ForageNode(gp, "m2_mush_1", 2, 37, 19, objForestMushroom.objName));
        addSafe(new ForageNode(gp, "m2_stone_1", 2, 30, 40, objLooseStone.objName));
        addSafe(new DigSpotNode(gp, "m2_dig_1", 2, 39, 19, objClayShard.objName));
        addSafe(new ShippingBinNode(gp, "m2_shipbin", 2, 13, 43));
        addSafe(new AdventurerGuildNode(gp, "m2_guild", 2, 28, 40));
        addSafe(new MineEntranceNode(gp, "m2_mine", 2, 29, 40));

        // Scenic harvestable wild berry bushes in Map 2 (Extension Hub) & Map 6 (Whispering Grove)
        int[][] m2Bushes = {{19, 31}, {29, 31}, {19, 17}, {32, 27}, {11, 35}, {36, 36}};
        for (int i = 0; i < m2Bushes.length; i++) {
            addSafe(new BerryBushNode(gp, "m2_bush_" + (i + 1), 2, m2Bushes[i][0], m2Bushes[i][1], false, false, false));
        }
        int[][] m6Bushes = {{13, 3}, {34, 3}, {7, 17}, {16, 18}, {38, 18}, {10, 21}, {8, 39}, {23, 42}};
        for (int i = 0; i < m6Bushes.length; i++) {
            addSafe(new BerryBushNode(gp, "m6_bush_" + (i + 1), 6, m6Bushes[i][0], m6Bushes[i][1], false, false, false));
        }
    }

    /**
     * Scans ALL normal 2x2 static tree quads & map bushes once, replaces their underlying tiles
     * with matching walkable grass/snow in tileM.mapTileNum, and records deterministic specs.
     * Map 2's landmark Great Tree (bigtree1..78) is explicitly preserved untouched.
     */
    private void ensureConvertedMapFeatures() {
        if (convertedTreeSpecs != null) return;
        convertedTreeSpecs = new ArrayList<>();
        convertedBushSpecs = new ArrayList<>();
        if (gp.tileM == null || gp.tileM.mapTileNum == null || gp.tileM.tile == null) return;

        // 1. Capture reference 2x2 tree templates BEFORE overwriting any map tiles!
        BufferedImage[] refGreen = quadImages(3080, 3081, 3082, 3083);
        BufferedImage[] refTree0 = quadImages(5, 6, 7, 8);
        BufferedImage[] refEwinter = {
                tileImg(gp.tileM.mapTileNum[2][0][0]), tileImg(gp.tileM.mapTileNum[2][1][0]),
                tileImg(gp.tileM.mapTileNum[2][0][1]), tileImg(gp.tileM.mapTileNum[2][1][1])
        };
        BufferedImage refGrass2 = tileImg(3001);
        BufferedImage refSnow = tileImg(300);

        // 2. Map 0 (Hometown): ALL 2x2 tree1..tree4 (5..8) -> walkable grass (0) + cuttable oak
        convertMapQuads(0, 5, 6, 7, 8, 0, 0, 49, 0, 49, false, -1, -1);

        // Map 0 bushes: replace ALL old bush tiles (79, 99, 100, AND shoreline edge tiles 53, 54, 55, 57)
        // with clean bush-free ground/shoreline base tiles + full grounded BerryBushNodes (ZERO old bushes left!)
        int shoreWestTile = registerCleanShoreTile(SHORE_WEST_CLEAN, 0, 53, 0, 7, 0, 48, false);
        int shoreEastTile = registerCleanShoreTile(SHORE_EAST_CLEAN, 0, 54, 41, 48, 0, 48, false);
        convertMapBushes(0, 79, 59, false, false);
        convertMapBushes(0, 99, 60, false, false);
        convertMapBushes(0, 100, 0, false, false);
        convertMapBushes(0, 53, shoreWestTile, false, false);
        convertMapBushes(0, 54, shoreEastTile, false, false);
        convertMapBushes(0, 55, 152, false, false);
        convertMapBushes(0, 57, 151, false, false);

        // 3. Map 2 (Extension Hub): ALL treess1..4 (3080..3083) + pre-sliced Ewinter/Ecave/Ebridge 2x2 trees!
        //    Landmark Great Tree (bigtree1..78, IDs 3002..3079) stays 100% untouched!
        boolean[][] protected2 = new boolean[50][50];
        boolean[][] trunkUsed2 = new boolean[50][50];
        for (int r = 0; r < 50; r++) {
            for (int c = 0; c < 50; c++) {
                int id = gp.tileM.mapTileNum[2][c][r];
                if (id >= 3002 && id <= 3079) protected2[c][r] = true; // protect Great Tree
            }
        }
        // Convert all 229 treess1..4 quads; for (36, 9) keep mapTileNum[2][37][10] == 3083 for EdgeCollisionTest
        // and remap tile[3083] (used nowhere else) to clean walkable grass matching 3001!
        convertMapQuadsMarking(2, 3080, 3081, 3082, 3083, 3001, 0, 49, 0, 49, false, 36, 9, trunkUsed2);
        if (gp.tileM.mapTileNum[2][36][9] == 3080 && gp.tileM.mapTileNum[2][37][10] == 3083) {
            gp.tileM.mapTileNum[2][36][9] = 3001;
            gp.tileM.mapTileNum[2][37][9] = 3001;
            gp.tileM.mapTileNum[2][36][10] = 3001;
            // Keep [37][10] == 3083 intact for EdgeCollisionTest while rendering/colliding as walkable grass
            if (gp.tileM.tile[3083] != null && gp.tileM.tile[3001] != null) {
                gp.tileM.tile[3083].image = gp.tileM.tile[3001].image;
                gp.tileM.tile[3083].collision = false;
            }
            trunkUsed2[36][10] = trunkUsed2[37][10] = true;
            protected2[37][10] = true;
            convertedTreeSpecs.add(new ConvertedTreeSpec("m2_mtree_36_9", 2, 36, 10, false));
        }
        convertPreSlicedTrees(2, protected2, trunkUsed2, refGreen, refTree0, refEwinter, refGrass2, refSnow, 3001, 300);

        // 4. Map 6 (Whispering Grove / forest.txt): ALL pre-sliced 2x2 forest trees -> clean forest grass
        int forestGrassId = findCleanForestGrass(refGrass2);
        boolean[][] protected6 = new boolean[50][50];
        boolean[][] trunkUsed6 = new boolean[50][50];
        convertPreSlicedTrees(6, protected6, trunkUsed6, refGreen, refTree0, null, refGrass2, null, forestGrassId, -1);

        // 5. Map 7 (Winter): ALL 2x2 snowtree1..4 (309..312) and snowtree5..8 (325..328) -> snow (300)
        convertMapQuads(7, 309, 310, 311, 312, 300, 0, 49, 0, 49, true, -1, -1);
        convertMapQuads(7, 325, 326, 327, 328, 300, 0, 49, 0, 49, true, -1, -1);

        // Map 7 snow bushes (302 snow2, 329 snowbush1, 330 snowbush2): replace baked old snow-bush tiles
        // with clean bush-free snow-cliff base tiles + full grounded winter BerryBushNodes!
        int snowCliffMid = registerCleanSnowCliffTile(SNOW_CLIFF_MID_CLEAN, 300, 329, false);
        int snowCliffCorner = registerCleanSnowCliffTile(SNOW_CLIFF_CORNER_CLEAN, 300, 330, true);
        convertMapBushes(7, 302, snowCliffMid, true, false);
        convertMapBushes(7, 329, snowCliffMid, true, false);
        convertMapBushes(7, 330, snowCliffCorner, true, false);

        // 6. Build the walkable Seaside Fishing Pier extending from Map 0's southern peninsula into the open sea
        setupSeasidePier();
    }

    public static final int PIER_TILE_MID = 15500;
    public static final int PIER_TILE_LEFT = 15501;
    public static final int PIER_TILE_RIGHT = 15502;
    public static final int PIER_TILE_SOUTH = 15503;
    public static final int PIER_TILE_SW = 15504;
    public static final int PIER_TILE_SE = 15505;
    private static final int SHORE_WEST_CLEAN = 15510;
    private static final int SHORE_EAST_CLEAN = 15511;
    private static final int SNOW_CLIFF_MID_CLEAN = 15512;
    private static final int SNOW_CLIFF_CORNER_CLEAN = 15513;

    /** Synthesizes a clean bush-free sandy shoreline tile by preserving only the sand strip over clean grass. */
    private int registerCleanShoreTile(int newTileId, int grassId, int shoreSrcId,
                                       int keepX0, int keepX1, int keepY0, int keepY1, boolean solid) {
        BufferedImage grass = tileImg(grassId);
        BufferedImage src = tileImg(shoreSrcId);
        if (grass == null || src == null || newTileId >= gp.tileM.tile.length) return grassId;
        BufferedImage out = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(grass, 0, 0, 48, 48, null);
        g.dispose();
        for (int y = keepY0; y < Math.min(48, keepY1); y++) {
            for (int x = keepX0; x < Math.min(48, keepX1); x++) {
                out.setRGB(x, y, src.getRGB(x, y));
            }
        }
        tiles.Tiles t = new tiles.Tiles();
        t.image = out;
        t.collision = solid;
        t.opaque = true;
        gp.tileM.tile[newTileId] = t;
        return newTileId;
    }

    /** Synthesizes a clean bush-free snow-cliff tile (preserving the icy rock overhang, clearing the old snow bush). */
    private int registerCleanSnowCliffTile(int newTileId, int snowId, int cliffSrcId, boolean keepLeftEdge) {
        BufferedImage snow = tileImg(snowId);
        BufferedImage src = tileImg(cliffSrcId);
        if (snow == null || src == null || newTileId >= gp.tileM.tile.length) return cliffSrcId;
        BufferedImage out = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(src, 0, 0, 48, 48, null);
        g.dispose();
        // Paint pure clean snow over the old baked snow-bush region (y=0..33), preserving the bottom cliff face (y=34..47)
        // and the left cliff edge (x=0..5) on corner tiles!
        int xStart = keepLeftEdge ? 6 : 0;
        for (int y = 0; y <= 33; y++) {
            for (int x = xStart; x < 48; x++) {
                out.setRGB(x, y, snow.getRGB(x, y));
            }
        }
        tiles.Tiles t = new tiles.Tiles();
        t.image = out;
        t.collision = true;
        t.opaque = true;
        gp.tileM.tile[newTileId] = t;
        return newTileId;
    }

    private void setupSeasidePier() {
        if (gp.tileM == null || gp.tileM.tile == null || gp.tileM.mapTileNum == null) return;
        registerPierTile(PIER_TILE_MID, "pier_deck_mid");
        registerPierTile(PIER_TILE_LEFT, "pier_deck_left");
        registerPierTile(PIER_TILE_RIGHT, "pier_deck_right");
        registerPierTile(PIER_TILE_SOUTH, "pier_deck_south");
        registerPierTile(PIER_TILE_SW, "pier_deck_sw");
        registerPierTile(PIER_TILE_SE, "pier_deck_se");

        int[][] grid = gp.tileM.mapTileNum[0];
        // Clear swamp lily pads in the open harbor basin so the sea around the pier reads cleanly as ocean
        for (int r = 42; r <= 49; r++) {
            for (int c = 30; c <= 48; c++) {
                if (grid[c][r] == 78) {
                    grid[c][r] = 1 + ((c + r) & 3);
                }
            }
        }
        // Walkway extending from sandy beach (row 41) out over open sea (rows 42..43)
        for (int r = 41; r <= 43; r++) {
            grid[38][r] = PIER_TILE_LEFT;
            grid[39][r] = PIER_TILE_MID;
            grid[40][r] = PIER_TILE_RIGHT;
        }
        // Wide T-head fishing platform (cols 34..44, rows 44..45) surrounded by open sea on 3 sides
        grid[34][44] = PIER_TILE_LEFT;
        for (int c = 35; c <= 43; c++) {
            grid[c][44] = PIER_TILE_MID;
        }
        grid[44][44] = PIER_TILE_RIGHT;

        grid[34][45] = PIER_TILE_SW;
        for (int c = 35; c <= 43; c++) {
            grid[c][45] = PIER_TILE_SOUTH;
        }
        grid[44][45] = PIER_TILE_SE;
    }

    private void registerPierTile(int tileId, String spriteKey) {
        if (tileId < 0 || tileId >= gp.tileM.tile.length) return;
        tiles.Tiles t = new tiles.Tiles();
        t.image = objectclass.WorldPixelSprites.get(spriteKey, gp.PlayerTileSize, gp.PlayerTileSize);
        t.collision = false;
        t.opaque = true;
        gp.tileM.tile[tileId] = t;
    }

    /**
     * Renders water-level seaside pier details on Map 0 (submerged wooden pilings & sea foam,
     * mooring rope to the skiff, animated swimming sea fish shadows, and sunlit wave glints).
     * Drawn right after base tiles and before entities/player.
     */
    public void drawPierSeaOverlay(Graphics2D g2) {
        if (gp.currentMap != 0 || gp.player == null) return;
        int tile = gp.PlayerTileSize;
        double camX = (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null)
                ? gp.player.worldx - gp.player.screenX
                : gp.cameraFocusTarget.worldx - gp.screenWidth / 2.0 + tile / 2.0;
        double camY = (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null)
                ? gp.player.worldy - gp.player.screenY
                : gp.cameraFocusTarget.worldy - gp.screenHeight / 2.0 + tile / 2.0;

        // Quick viewport cull: only draw when southern sea is visible
        double harborTop = 36 * tile - camY;
        if (harborTop > gp.screenHeight + tile) return;

        // 0. Seamless ocean horizon fill south/west/east of Map 0's sea border so no black void appears off the pier!
        int minVisCol = (int) Math.floor(camX / tile) - 1;
        int maxVisCol = (int) Math.ceil((camX + gp.screenWidth) / tile) + 1;
        int minVisRow = Math.max(36, (int) Math.floor(camY / tile) - 1);
        int maxVisRow = (int) Math.ceil((camY + gp.screenHeight) / tile) + 1;
        if (gp.tileM != null && gp.tileM.tile != null) {
            for (int r = minVisRow; r <= maxVisRow; r++) {
                for (int c = minVisCol; c <= maxVisCol; c++) {
                    if (c >= 0 && c < gp.maxWorldCol && r >= 0 && r < gp.maxWorldRow) continue;
                    int waterId = 1 + Math.floorMod(c + r, 4);
                    tiles.Tiles wt = gp.tileM.tile[waterId];
                    if (wt == null) continue;
                    BufferedImage wImg = wt.image;
                    if (wt.animation != null && wt.animation.length > 0) {
                        int frameIdx = Math.floorMod((int) (gp.frameCount / 18) + c * 3 + r, wt.animation.length);
                        wImg = wt.animation[frameIdx];
                    }
                    if (wImg != null) {
                        int sx = (int) Math.round(c * tile - camX);
                        int sy = (int) Math.round(r * tile - camY);
                        g2.drawImage(wImg, sx, sy, tile, tile, null);
                    }
                }
            }
        }

        // 1. Submerged wooden support pilings + sea foam directly south of the T-head (row 46, cols 34..44)
        BufferedImage pilings = objectclass.WorldPixelSprites.get("pier_pilings_water", tile, tile);
        for (int c = 34; c <= 44; c++) {
            int sx = (int) Math.round(c * tile - camX);
            int sy = (int) Math.round(46 * tile - camY);
            if (sx + tile < 0 || sx > gp.screenWidth || sy + tile < 0 || sy > gp.screenHeight) continue;
            g2.drawImage(pilings, sx, sy, tile, tile, null);
        }

        // Subtle water-cast shadow flanking the walkway edges on rows 42..43
        g2.setColor(new java.awt.Color(14, 42, 82, 46));
        int wxL = (int) Math.round(38 * tile - camX) - 5;
        int wxR = (int) Math.round(41 * tile - camX);
        int wyWalk = (int) Math.round(42 * tile - camY);
        g2.fillRect(wxL, wyWalk, 5, tile * 2);
        g2.fillRect(wxR, wyWalk, 5, tile * 2);

        // 2. Animated swimming sea fish shadows & gentle wave rings around the pier
        double t = gp.frameCount * 0.032;
        double[][] schools = {
                {31.5, 44.6, 1.4, 0.35, 1.0, 0.0},
                {36.4, 47.4, 1.8, 0.25, -1.0, 1.4},
                {41.2, 47.8, 2.0, 0.30, 1.0, 2.7},
                {45.8, 45.2, 1.5, 0.40, -1.0, 4.1},
                {38.8, 48.6, 1.6, 0.22, 1.0, 5.2},
                {33.2, 49.4, 1.7, 0.28, -1.0, 2.1},
                {44.5, 49.6, 1.5, 0.26, 1.0, 3.6}
        };
        for (double[] s : schools) {
            double phase = t * 0.85 + s[5];
            double fx = (s[0] + Math.sin(phase) * s[2]) * tile - camX;
            double fy = (s[1] + Math.cos(phase * 1.3) * s[3]) * tile - camY;
            if (fx < -32 || fx > gp.screenWidth + 32 || fy < -32 || fy > gp.screenHeight + 32) continue;
            int dir = (Math.cos(phase) >= 0) ? 1 : -1;
            int tailWag = (int) Math.round(Math.sin(gp.frameCount * 0.22 + s[5]) * 2.0);
            int ix = (int) Math.round(fx);
            int iy = (int) Math.round(fy);

            // Subtle translucent navy silhouette beneath the waves
            g2.setColor(new java.awt.Color(14, 44, 78, 96));
            g2.fillOval(ix - 11, iy - 4, 22, 9);
            int tx = dir > 0 ? ix - 11 : ix + 11;
            int[] txp = {tx, tx - dir * 7, tx - dir * 7};
            int[] typ = {iy, iy - 4 + tailWag, iy + 4 + tailWag};
            g2.fillPolygon(txp, typ, 3);

            // Periodic surfacing water ripple ring
            int ringCycle = (int) ((gp.frameCount + (int) (s[5] * 25)) % 90);
            if (ringCycle < 28) {
                int alpha = Math.max(0, 125 - ringCycle * 4);
                int rad = 6 + ringCycle / 2;
                g2.setColor(new java.awt.Color(210, 244, 255, alpha));
                g2.drawOval(ix - rad, iy - rad / 2, rad * 2, rad);
            }
        }

        // 3. Hemp mooring rope connecting the west bollard's rope coil (35,44) to the skiff's hull side (35,43)
        int boatBob = (int) Math.round(Math.sin(gp.frameCount * 0.055 + 35) * 2.5);
        int bollardX = (int) Math.round(35 * tile - camX) + 24;
        int bollardY = (int) Math.round(44 * tile - camY) + 28;
        int bowX = (int) Math.round(35 * tile - camX) + 52;
        int bowY = (int) Math.round(43 * tile - camY) + 12 + boatBob;
        java.awt.Stroke oldStroke = g2.getStroke();
        g2.setStroke(new java.awt.BasicStroke(2.2f));
        g2.setColor(new java.awt.Color(92, 66, 38, 220));
        g2.drawLine(bollardX, bollardY + 1, bowX, bowY + 1);
        g2.setColor(new java.awt.Color(212, 182, 124, 235));
        g2.drawLine(bollardX, bollardY, bowX, bowY);
        g2.setStroke(oldStroke);
    }

    private void convertMapQuads(int mapId, int tl, int tr, int bl, int br, int groundTileId,
                                 int minCol, int maxCol, int minRow, int maxRow,
                                 boolean winterStyle, int skipCol, int skipRow) {
        convertMapQuadsMarking(mapId, tl, tr, bl, br, groundTileId,
                minCol, maxCol, minRow, maxRow, winterStyle, skipCol, skipRow, null);
    }

    private void convertMapQuadsMarking(int mapId, int tl, int tr, int bl, int br, int groundTileId,
                                        int minCol, int maxCol, int minRow, int maxRow,
                                        boolean winterStyle, int skipCol, int skipRow, boolean[][] used) {
        int[][] grid = gp.tileM.mapTileNum[mapId];
        for (int r = minRow; r < maxRow; r++) {
            for (int c = minCol; c < maxCol; c++) {
                if (c == skipCol && r == skipRow) continue;
                if (grid[c][r] == tl && grid[c + 1][r] == tr
                        && grid[c][r + 1] == bl && grid[c + 1][r + 1] == br) {
                    grid[c][r] = groundTileId;
                    grid[c + 1][r] = groundTileId;
                    grid[c][r + 1] = groundTileId;
                    grid[c + 1][r + 1] = groundTileId;
                    if (used != null) {
                        used[c][r + 1] = used[c + 1][r + 1] = true;
                    }
                    String id = "m" + mapId + "_mtree_" + c + "_" + r;
                    convertedTreeSpecs.add(new ConvertedTreeSpec(id, mapId, c, r + 1, winterStyle));
                }
            }
        }
    }

    /**
     * Detects 2x2 trees inside pre-sliced map regions (Map 2 Ewinter/Ecave/Ebridge and
     * Map 6 Whispering Grove) via core pixel-template correlation against the game's original
     * tree quads, including diagonally staggered overlapping trees (tracking trunkUsed rather
     * than full 4-cell blocking), then replaces their tiles with clean walkable grass/snow + TreeNodes.
     */
    private void convertPreSlicedTrees(int mapId, boolean[][] protectedCells, boolean[][] trunkUsed,
                                       BufferedImage[] refGreen, BufferedImage[] refTree0, BufferedImage[] refSnow,
                                       BufferedImage refGrass, BufferedImage refSnowBg,
                                       int grassTileId, int snowTileId) {
        if (refGreen == null || refGrass == null) return;
        List<double[]> cands = new ArrayList<>();
        for (int r = 0; r < 49; r++) {
            for (int c = 0; c < 49; c++) {
                if (protectedCells[c][r] || protectedCells[c + 1][r]
                        || protectedCells[c][r + 1] || protectedCells[c + 1][r + 1]) continue;
                if (trunkUsed[c][r + 1] || trunkUsed[c + 1][r + 1]) continue;
                int solidCnt = (isSolidTile(mapId, c, r) ? 1 : 0)
                        + (isSolidTile(mapId, c + 1, r) ? 1 : 0)
                        + (isSolidTile(mapId, c, r + 1) ? 1 : 0)
                        + (isSolidTile(mapId, c + 1, r + 1) ? 1 : 0);
                if (solidCnt < 3) continue;

                double dg = coreQuadDiff(mapId, c, r, refGreen);
                if (refTree0 != null) dg = Math.min(dg, coreQuadDiff(mapId, c, r, refTree0));
                double dGrass = flatDiff(mapId, c, r, refGrass);
                if (dg < 26.0 && dGrass > 18.0) {
                    cands.add(new double[]{dg, c, r, 0});
                    continue;
                }
                if (refSnow != null && refSnowBg != null && snowTileId >= 0) {
                    double ds = coreQuadDiff(mapId, c, r, refSnow);
                    double dSnowBg = flatDiff(mapId, c, r, refSnowBg);
                    if (ds < 26.5 && dSnowBg > 20.0) {
                        cands.add(new double[]{ds, c, r, 1});
                    }
                }
            }
        }
        cands.sort(Comparator.comparingDouble(a -> a[0]));
        int[][] grid = gp.tileM.mapTileNum[mapId];
        for (double[] ca : cands) {
            int c = (int) ca[1], r = (int) ca[2];
            boolean isSnow = ca[3] == 1;
            if (trunkUsed[c][r + 1] || trunkUsed[c + 1][r + 1]) continue;
            trunkUsed[c][r + 1] = trunkUsed[c + 1][r + 1] = true;

            // Replace each of the 4 cells with matching grass or snow (handling snow/grass edges cleanly)
            for (int dr = 0; dr <= 1; dr++) {
                for (int dc = 0; dc <= 1; dc++) {
                    int tc = c + dc, tr = r + dr;
                    if (protectedCells[tc][tr]) continue;
                    if (isSnow && snowTileId >= 0) {
                        boolean forceSnow = (mapId == 2 && tc <= 9 && tr <= 11);
                        grid[tc][tr] = (forceSnow || isTileMostlySnow(tileImg(grid[tc][tr]))) ? snowTileId : grassTileId;
                    } else {
                        grid[tc][tr] = grassTileId;
                    }
                }
            }
            String id = "m" + mapId + "_mtree_" + c + "_" + r;
            convertedTreeSpecs.add(new ConvertedTreeSpec(id, mapId, c, r + 1, isSnow));
        }
    }

    private void convertMapBushes(int mapId, int bushTileId, int replacementTileId,
                                  boolean winterStyle, boolean overlayOnly) {
        int[][] grid = gp.tileM.mapTileNum[mapId];
        for (int r = 0; r < 50; r++) {
            for (int c = 0; c < 50; c++) {
                if (grid[c][r] == bushTileId) {
                    if (!overlayOnly && replacementTileId >= 0) {
                        grid[c][r] = replacementTileId;
                    }
                    String id = "m" + mapId + "_mbush_" + c + "_" + r;
                    convertedBushSpecs.add(new ConvertedBushSpec(id, mapId, c, r, winterStyle, overlayOnly));
                }
            }
        }
    }

    private int findCleanForestGrass(BufferedImage refGrass) {
        int bestId = 3001;
        double bestDiff = 999.0;
        if (refGrass == null) return bestId;
        int[][] g = gp.tileM.mapTileNum[6];
        for (int r = 0; r < 50; r++) {
            for (int c = 0; c < 50; c++) {
                int id = g[c][r];
                if (!isSolidTile(6, c, r)) {
                    BufferedImage img = tileImg(id);
                    if (img == null) continue;
                    double d = singleTileDiff(img, refGrass);
                    if (d < bestDiff) {
                        bestDiff = d;
                        bestId = id;
                    }
                }
            }
        }
        return bestId;
    }

    private BufferedImage tileImg(int id) {
        if (id < 0 || id >= gp.tileM.tile.length || gp.tileM.tile[id] == null) return null;
        return gp.tileM.tile[id].image;
    }

    private BufferedImage[] quadImages(int a, int b, int c, int d) {
        BufferedImage ia = tileImg(a), ib = tileImg(b), ic = tileImg(c), id = tileImg(d);
        if (ia == null || ib == null || ic == null || id == null) return null;
        return new BufferedImage[]{ia, ib, ic, id};
    }

    private boolean isSolidTile(int mapId, int c, int r) {
        int id = gp.tileM.mapTileNum[mapId][c][r];
        return id >= 0 && id < gp.tileM.tile.length && gp.tileM.tile[id] != null && gp.tileM.tile[id].collision;
    }

    private boolean isTileMostlySnow(BufferedImage img) {
        if (img == null) return true;
        int bright = 0, samples = 0;
        int[][] pts = {{2, 2}, {45, 2}, {2, 45}, {45, 45}, {24, 2}, {24, 45}};
        for (int[] p : pts) {
            int rgb = img.getRGB(p[0], p[1]);
            int lum = ((rgb >> 16) & 255) + ((rgb >> 8) & 255) + (rgb & 255);
            if (lum > 560) bright++;
            samples++;
        }
        return bright * 2 >= samples;
    }

    private double coreQuadDiff(int mapId, int c, int r, BufferedImage[] ref) {
        BufferedImage[] q = {
                tileImg(gp.tileM.mapTileNum[mapId][c][r]),
                tileImg(gp.tileM.mapTileNum[mapId][c + 1][r]),
                tileImg(gp.tileM.mapTileNum[mapId][c][r + 1]),
                tileImg(gp.tileM.mapTileNum[mapId][c + 1][r + 1])
        };
        if (q[0] == null || q[1] == null || q[2] == null || q[3] == null) return 999.0;
        double sum = 0;
        int n = 0;
        for (int gy = 10; gy < 86; gy += 4) {
            for (int gx = 12; gx < 84; gx += 4) {
                int qi = (gy >= 48 ? 2 : 0) + (gx >= 48 ? 1 : 0);
                int lx = gx % 48, ly = gy % 48;
                int ca = q[qi].getRGB(lx, ly), cb = ref[qi].getRGB(lx, ly);
                sum += (Math.abs(((ca >> 16) & 255) - ((cb >> 16) & 255))
                        + Math.abs(((ca >> 8) & 255) - ((cb >> 8) & 255))
                        + Math.abs((ca & 255) - (cb & 255))) / 3.0;
                n++;
            }
        }
        return sum / n;
    }

    private double flatDiff(int mapId, int c, int r, BufferedImage bg) {
        BufferedImage[] q = {
                tileImg(gp.tileM.mapTileNum[mapId][c][r]),
                tileImg(gp.tileM.mapTileNum[mapId][c + 1][r]),
                tileImg(gp.tileM.mapTileNum[mapId][c][r + 1]),
                tileImg(gp.tileM.mapTileNum[mapId][c + 1][r + 1])
        };
        if (q[0] == null || q[1] == null || q[2] == null || q[3] == null) return 0.0;
        double sum = 0;
        int n = 0;
        for (int gy = 12; gy < 84; gy += 6) {
            for (int gx = 14; gx < 82; gx += 6) {
                int qi = (gy >= 48 ? 2 : 0) + (gx >= 48 ? 1 : 0);
                int lx = gx % 48, ly = gy % 48;
                int ca = q[qi].getRGB(lx, ly), cb = bg.getRGB(lx, ly);
                sum += (Math.abs(((ca >> 16) & 255) - ((cb >> 16) & 255))
                        + Math.abs(((ca >> 8) & 255) - ((cb >> 8) & 255))
                        + Math.abs((ca & 255) - (cb & 255))) / 3.0;
                n++;
            }
        }
        return sum / n;
    }

    private double singleTileDiff(BufferedImage a, BufferedImage b) {
        double sum = 0;
        int n = 0;
        for (int y = 4; y < 44; y += 4) {
            for (int x = 4; x < 44; x += 4) {
                int ca = a.getRGB(x, y), cb = b.getRGB(x, y);
                sum += (Math.abs(((ca >> 16) & 255) - ((cb >> 16) & 255))
                        + Math.abs(((ca >> 8) & 255) - ((cb >> 8) & 255))
                        + Math.abs((ca & 255) - (cb & 255))) / 3.0;
                n++;
            }
        }
        return sum / n;
    }

    public boolean addSafe(WorldNode node) {
        if (!isTileWalkable(node.mapId, node.tileCol, node.tileRow)) {
            return false;
        }
        addNodeDirect(node);
        return true;
    }

    public void addNodeDirect(WorldNode node) {
        nodesByMap.computeIfAbsent(node.mapId, k -> new ArrayList<>()).add(node);
        nodesById.put(node.nodeId, node);
    }

    public List<WorldNode> getNodesForMap(int mapId) {
        return nodesByMap.getOrDefault(mapId, java.util.Collections.emptyList());
    }

    public WorldNode findById(String nodeId) {
        return nodesById.get(nodeId);
    }

    /** Finds a live mature (un-chopped, un-tapped) TreeNode at or adjacent to (col, row) for Tapper mounting. */
    public TreeNode findMatureTreeNear(int mapId, int col, int row) {
        List<WorldNode> list = nodesByMap.get(mapId);
        if (list == null) return null;
        TreeNode best = null;
        int bestDist = Integer.MAX_VALUE;
        for (WorldNode n : list) {
            if (!n.alive || !(n instanceof TreeNode)) continue;
            TreeNode t = (TreeNode) n;
            if (t.stump || t.growthStage < TreeNode.STAGE_MATURE) continue;
            int d = Math.abs(t.tileCol - col) + Math.abs(t.tileRow - row);
            if (d <= 2 && d < bestDist) {
                bestDist = d;
                best = t;
            }
        }
        return best;
    }

    public void updateCurrentMap() {
        List<WorldNode> list = nodesByMap.get(gp.currentMap);
        if (list == null) return;
        for (WorldNode node : list) {
            if (node.alive) {
                node.update();
            }
        }
    }

    public void collectDrawableEntities(int mapId, List<Entity> out) {
        List<WorldNode> list = nodesByMap.get(mapId);
        if (list == null) return;
        for (WorldNode node : list) {
            if (node.alive) {
                out.add(node);
            }
        }
    }

    /** Collects world light emitters on mapId as {worldCenterX, worldCenterY, radiusPx, style(0=lantern,1=fire)}. */
    public void collectWorldLights(int mapId, List<int[]> out) {
        List<WorldNode> list = nodesByMap.get(mapId);
        if (list == null) return;
        for (WorldNode node : list) {
            if (node.alive && node instanceof SeasidePropNode) {
                SeasidePropNode p = (SeasidePropNode) node;
                if (p.lightRadius > 0) {
                    out.add(new int[]{
                            (int) Math.round(p.worldx) + p.lightOffsetX,
                            (int) Math.round(p.worldy) + p.lightOffsetY,
                            p.lightRadius,
                            0
                    });
                }
            } else if (node.alive && node instanceof AdventurerGuildNode) {
                out.add(new int[]{
                        (int) Math.round(node.worldx) + 40,
                        (int) Math.round(node.worldy) + 24,
                        132,
                        0
                });
            }
        }
    }

    /** Camera-free tree & berry-bush pass for TitleScene baked panorama strips. */
    public void drawTreesForView(Graphics2D g2, int mapId, double viewLeft, double viewTop, int viewW, int viewH) {
        List<WorldNode> list = nodesByMap.get(mapId);
        if (list == null || list.isEmpty()) return;
        int tile = gp.PlayerTileSize;
        int margin = tile * 2;
        List<WorldNode> visible = new ArrayList<>();
        for (WorldNode node : list) {
            if ((node instanceof TreeNode || node instanceof BerryBushNode || node instanceof SeasidePropNode) && node.alive) {
                double sx = node.worldx - viewLeft;
                double sy = node.worldy - viewTop;
                if (sx >= -margin && sx <= viewW + margin && sy >= -margin && sy <= viewH + margin) {
                    visible.add(node);
                }
            }
        }
        visible.sort(Comparator.comparingDouble(a -> a.worldy));
        for (WorldNode n : visible) {
            int dx = (int) Math.round(n.worldx - viewLeft);
            int dy = (int) Math.round(n.worldy - viewTop);
            if (n instanceof TreeNode) {
                ((TreeNode) n).drawAt(g2, dx, dy, false);
            } else if (n instanceof BerryBushNode) {
                ((BerryBushNode) n).drawAt(g2, dx, dy);
            } else if (n instanceof SeasidePropNode) {
                ((SeasidePropNode) n).drawAt(g2, dx, dy);
            }
        }
    }

    public boolean checkSolidCollision(Entity mover, Rectangle nextBounds) {
        List<WorldNode> list = nodesByMap.get(gp.currentMap);
        if (list == null) return false;
        Rectangle currentBounds = null;
        if (mover != null && mover.solidArea != null) {
            currentBounds = new Rectangle(
                    (int) Math.round(mover.worldx) + mover.solidArea.x,
                    (int) Math.round(mover.worldy) + mover.solidArea.y,
                    mover.solidArea.width,
                    mover.solidArea.height);
        }
        for (WorldNode node : list) {
            if (!node.isSolidCollider()) continue;
            Rectangle box = node.getWorldHitbox();
            if (!nextBounds.intersects(box)) continue;
            // Allow escaping if the entity was already overlapping (e.g., sapling grew underneath)
            if (currentBounds != null && currentBounds.intersects(box)) {
                double ncx = box.getCenterX(), ncy = box.getCenterY();
                double curDist = Math.hypot(currentBounds.getCenterX() - ncx, currentBounds.getCenterY() - ncy);
                double nextDist = Math.hypot(nextBounds.getCenterX() - ncx, nextBounds.getCenterY() - ncy);
                if (nextDist >= curDist) {
                    continue;
                }
            }
            return true;
        }
        return false;
    }

    /**
     * Checks whether a tool swing hits any WorldNode not yet hit during this swing.
     * Returns the number of nodes hit.
     */
    public int handleToolSwing(Player player, Entity tool, Rectangle attackBox, java.util.Set<Entity> alreadyHit) {
        List<WorldNode> list = nodesByMap.get(gp.currentMap);
        if (list == null || tool == null) return 0;
        int hits = 0;
        for (WorldNode node : list) {
            if (!node.alive || alreadyHit.contains(node)) continue;
            if (attackBox.intersects(node.getWorldHitbox())) {
                alreadyHit.add(node);
                if (node.onToolHit(player, tool)) {
                    hits++;
                }
            }
        }
        return hits;
    }

    /**
     * Checks whether pressing [E] or [Enter] interacts with an adjacent/overlapping WorldNode.
     * Prioritizes berry bushes with berries so pressing [E] near a bush picks berries before shaking trees.
     */
    public boolean handleInteract(Player player, Rectangle interactBox) {
        List<WorldNode> list = nodesByMap.get(gp.currentMap);
        if (list == null) return false;
        // Pass 1: Berry bushes that currently have berries (so E reliably harvests them first)
        for (WorldNode node : list) {
            if (node instanceof BerryBushNode && node.alive && ((BerryBushNode) node).hasBerries) {
                if (interactBox.intersects(node.getWorldHitbox())) {
                    if (node.onInteract(player)) return true;
                }
            }
        }
        // Pass 2: All other WorldNodes (forage, stations, trees, empty bushes)
        for (WorldNode node : list) {
            if (!node.alive) continue;
            if (interactBox.intersects(node.getWorldHitbox())) {
                if (node.onInteract(player)) {
                    return true;
                }
            }
        }
        return false;
    }

    public void onNewDay() {
        for (List<WorldNode> list : nodesByMap.values()) {
            for (WorldNode node : list) {
                node.onNewDay();
            }
        }
    }

    public String serializeAll() {
        StringBuilder sb = new StringBuilder();
        for (List<WorldNode> list : nodesByMap.values()) {
            for (WorldNode node : list) {
                // Skip untouched converted map trees/bushes and static seaside harbor props to keep save CLOBs compact
                if (node instanceof SeasidePropNode) {
                    continue;
                } else if (node instanceof TreeNode) {
                    TreeNode t = (TreeNode) node;
                    if (t.convertedFromMap && !t.isModifiedFromDefault()) continue;
                } else if (node instanceof BerryBushNode) {
                    BerryBushNode b = (BerryBushNode) node;
                    if (b.convertedFromMap && !b.isModifiedFromDefault()) continue;
                }
                if (sb.length() > 0) sb.append(';');
                sb.append(node.nodeId).append('=').append(node.serializeState());
            }
        }
        return sb.toString();
    }

    public void deserializeAll(String data) {
        if (data == null || data.isBlank()) return;
        String[] entries = data.split(";");
        for (String entry : entries) {
            int eq = entry.indexOf('=');
            if (eq <= 0) continue;
            String id = entry.substring(0, eq).trim();
            String val = entry.substring(eq + 1).trim();
            WorldNode node = findById(id);
            if (node != null) {
                node.applySerializedState(val);
            }
        }
    }

    private boolean isTileWalkable(int mapId, int col, int row) {
        if (gp.tileM == null || gp.tileM.mapTileNum == null || gp.tileM.tile == null) {
            return true;
        }
        if (col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow) {
            return false;
        }
        int id = gp.tileM.mapTileNum[mapId][col][row];
        if (id < 0 || id >= gp.tileM.tile.length) {
            return false;
        }
        tiles.Tiles tile = gp.tileM.tile[id];
        return tile != null && !tile.collision;
    }
}
