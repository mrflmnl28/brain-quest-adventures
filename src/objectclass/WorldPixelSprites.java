package objectclass;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Native 16x16 and 32x32 pixel-art world props, farm plots, crops, trees, heavy clumps,
 * and town stations — integer nearest-neighbor scaled to match the tilemap's 3x (48px) pixel grid.
 */
public final class WorldPixelSprites {
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private static final Color INK = PixelArtIcons.INK;
    private static final Color WHITE = PixelArtIcons.WHITE;

    private static final Color SOIL_DRY_H = new Color(0xC98D50);
    private static final Color SOIL_DRY_M = new Color(0xA46A39);
    private static final Color SOIL_DRY_S = new Color(0x7A4928);

    private static final Color SOIL_WET_H = new Color(0x78482B);
    private static final Color SOIL_WET_M = new Color(0x5B331E);
    private static final Color SOIL_WET_S = new Color(0x3D2014);

    private static final Color LEAF_H = new Color(0xB8E96C);
    private static final Color LEAF_M = new Color(0x5BB347);
    private static final Color LEAF_S = new Color(0x2F7A3E);
    private static final Color LEAF_D = new Color(0x1C4B33);

    private static final Color BARK_H = new Color(0xC47E44);
    private static final Color BARK_M = new Color(0x8E512B);
    private static final Color BARK_S = new Color(0x5D301F);
    private static final Color RING_H = new Color(0xF0C98E);
    private static final Color RING_M = new Color(0xCFA063);

    private static final Color STONE_H = new Color(0xCFD8E3);
    private static final Color STONE_M = new Color(0x8D99AE);
    private static final Color STONE_S = new Color(0x5B647A);
    private static final Color STONE_D = new Color(0x393E52);

    private static final Color WATER_H = new Color(0xA6E8FF);
    private static final Color WATER_M = new Color(0x45A2F5);
    private static final Color WATER_S = new Color(0x2762B8);

    private static final Color GOLD_H = new Color(0xFFF3A1);
    private static final Color GOLD_M = new Color(0xF5BE32);
    private static final Color GOLD_S = new Color(0xC27B1A);

    private WorldPixelSprites() {}

    public static BufferedImage get(String key, int targetW, int targetH) {
        String cacheKey = key + ":" + targetW + "x" + targetH;
        BufferedImage cached = CACHE.get(cacheKey);
        if (cached != null) return cached;

        BufferedImage nativeImg = renderNative(key);
        BufferedImage scaled = PixelArtIcons.scaleNearest(nativeImg, targetW, targetH);
        CACHE.put(cacheKey, scaled);
        return scaled;
    }

    private static Map<Character, Color> pal(Object... pairs) {
        Map<Character, Color> map = new HashMap<>();
        map.put('#', INK);
        map.put('W', WHITE);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            map.put((Character) pairs[i], (Color) pairs[i + 1]);
        }
        return map;
    }

    private static BufferedImage renderNative(String key) {
        if (key != null && key.startsWith("hoe_dirt_dry_")) {
            int mask = Integer.parseInt(key.substring("hoe_dirt_dry_".length()));
            return PixelFarmSprites.hoeDirt48(false, mask);
        }
        if (key != null && key.startsWith("hoe_dirt_wet_")) {
            int mask = Integer.parseInt(key.substring("hoe_dirt_wet_".length()));
            return PixelFarmSprites.hoeDirt48(true, mask);
        }
        BufferedImage pillar2World = PixelArtCropsArtisan.renderWorld(key);
        if (pillar2World != null) {
            return pillar2World;
        }
        BufferedImage pillar3World = PixelArtRanchSprites.renderWorld(key);
        if (pillar3World != null) {
            return pillar3World;
        }
        BufferedImage pillar4World = PixelArtFishingGear.renderWorld(key);
        if (pillar4World != null) {
            return pillar4World;
        }
        switch (key) {
            case "hoe_dirt_dry":
                return PixelFarmSprites.hoeDirt48(false, 0);
            case "hoe_dirt_wet":
                return PixelFarmSprites.hoeDirt48(true, 0);
            case "fert_quality":
                return PixelFarmSprites.fertilizerOverlay48(1);
            case "fert_swift":
                return PixelFarmSprites.fertilizerOverlay48(2);
            case "fert_moisture":
                return PixelFarmSprites.fertilizerOverlay48(3);
            case "water_trough":
                return PixelFarmSprites.waterTrough48();
            case "crop_seed":
                return PixelFarmSprites.cropSeed48();
            case "crop_sprout":
                return PixelFarmSprites.cropSprout48();
            case "crop_mid":
                return PixelFarmSprites.cropMid48();
            case "crop_bush":
                return PixelFarmSprites.cropBush48();
            case "crop_ripe_sunturnip":
                return PixelFarmSprites.cropRipeSunturnip48();
            case "crop_ripe_dewberry":
                return PixelFarmSprites.cropRipeDewberry48();
            case "crop_ripe_golden_melon":
                return PixelFarmSprites.cropRipeGoldenMelon48();
            case "crop_withered":
                return PixelFarmSprites.cropWithered48();

            case "shipping_bin_closed":
                return PixelArtIcons.fromGrid(GRID_SHIPPING_BIN_CLOSED, pal('h', BARK_H, 'm', BARK_M, 's', BARK_S, 'i', STONE_S, 'g', GOLD_M, 'a', GOLD_H));
            case "shipping_bin_open":
                return PixelArtIcons.fromGrid(GRID_SHIPPING_BIN_OPEN, pal('h', BARK_H, 'm', BARK_M, 's', BARK_S, 'i', STONE_S, 'g', GOLD_M, 'a', GOLD_H, 'd', INK));
            case "chest_closed":
                return PixelArtIcons.fromGrid(GRID_CHEST_CLOSED, pal('h', BARK_H, 'm', BARK_M, 's', BARK_S, 'i', STONE_S, 'g', GOLD_M, 'a', GOLD_H));
            case "chest_open":
                return PixelArtIcons.fromGrid(GRID_CHEST_OPEN, pal('h', BARK_H, 'm', BARK_M, 's', BARK_S, 'i', STONE_S, 'g', GOLD_M, 'a', GOLD_H, 'd', new Color(0x281D2B)));

            case "chest_forest_closed":
                return PixelArtIcons.fromGrid(GRID_CHEST_FOREST_CLOSED, pal('h', BARK_H, 'm', BARK_M, 's', BARK_S, 'i', LEAF_S, 'l', LEAF_H, 'v', LEAF_M, 'g', GOLD_M, 'a', GOLD_H));
            case "chest_forest_open":
                return PixelArtIcons.fromGrid(GRID_CHEST_FOREST_OPEN, pal('h', BARK_H, 'm', BARK_M, 's', BARK_S, 'i', LEAF_S, 'l', LEAF_H, 'v', LEAF_M, 'g', GOLD_M, 'a', GOLD_H, 'd', new Color(0x1E261E)));
            case "chest_winter_closed":
                return PixelArtIcons.fromGrid(GRID_CHEST_CLOSED, pal('h', WATER_H, 'm', new Color(0x5B7AA6), 's', new Color(0x394E75), 'i', STONE_H, 'g', WATER_M, 'a', WHITE));
            case "chest_winter_open":
                return PixelArtIcons.fromGrid(GRID_CHEST_OPEN, pal('h', WATER_H, 'm', new Color(0x5B7AA6), 's', new Color(0x394E75), 'i', STONE_H, 'g', WATER_M, 'a', WHITE, 'd', new Color(0x1E263D)));
            case "chest_cave_closed":
                return PixelArtIcons.fromGrid(GRID_CHEST_CLOSED, pal('h', STONE_M, 'm', STONE_S, 's', STONE_D, 'i', new Color(0xCFD8E3), 'g', new Color(0xA65CE6), 'a', new Color(0xE2B5FF)));
            case "chest_cave_open":
                return PixelArtIcons.fromGrid(GRID_CHEST_OPEN, pal('h', STONE_M, 'm', STONE_S, 's', STONE_D, 'i', new Color(0xCFD8E3), 'g', new Color(0xA65CE6), 'a', new Color(0xE2B5FF), 'd', new Color(0x1F182B)));
            case "chest_cliff_closed":
                return PixelArtIcons.fromGrid(GRID_CHEST_CLOSED, pal('h', new Color(0xFF9C7E), 'm', new Color(0xC93A42), 's', new Color(0x822030), 'i', GOLD_M, 'g', GOLD_H, 'a', WHITE));
            case "chest_cliff_open":
                return PixelArtIcons.fromGrid(GRID_CHEST_OPEN, pal('h', new Color(0xFF9C7E), 'm', new Color(0xC93A42), 's', new Color(0x822030), 'i', GOLD_M, 'g', GOLD_H, 'a', WHITE, 'd', new Color(0x2E141E)));
            case "chest_desert_closed":
                return PixelArtIcons.fromGrid(GRID_CHEST_CLOSED, pal('h', RING_H, 'm', new Color(0xD9A95B), 's', new Color(0x9E6F36), 'i', GOLD_H, 'g', new Color(0x38C6B6), 'a', new Color(0xA8FFEE)));
            case "chest_desert_open":
                return PixelArtIcons.fromGrid(GRID_CHEST_OPEN, pal('h', RING_H, 'm', new Color(0xD9A95B), 's', new Color(0x9E6F36), 'i', GOLD_H, 'g', new Color(0x38C6B6), 'a', new Color(0xA8FFEE), 'd', new Color(0x2E2216)));

            case "door_wood":
                return PixelArtIcons.fromGrid(GRID_DOOR_WOOD, pal('h', BARK_H, 'm', BARK_M, 's', BARK_S, 'd', new Color(0x3D1E16), 'i', STONE_M, 'k', STONE_D, 'g', GOLD_H));
            case "door_iron":
                return PixelArtIcons.fromGrid(GRID_DOOR_IRON, pal('h', STONE_H, 'm', STONE_M, 's', STONE_S, 'd', STONE_D, 'a', WHITE, 'g', GOLD_M));
            case "puzzle_boulder":
                return PixelArtIcons.fromGrid(GRID_PUZZLE_BOULDER, pal('h', STONE_H, 'm', STONE_M, 's', STONE_S, 'd', STONE_D, 'a', WHITE));

            case "furnace_idle":
                return PixelArtIcons.fromGrid(GRID_FURNACE_WORLD, pal('h', STONE_H, 'm', STONE_M, 's', STONE_S, 'd', STONE_D, 'f', new Color(0x2A2226), 'o', new Color(0x3D2E32), 'y', new Color(0x4E3A3E)));
            case "furnace_lit_1":
                return PixelArtIcons.fromGrid(GRID_FURNACE_WORLD, pal('h', STONE_H, 'm', STONE_M, 's', STONE_S, 'd', STONE_D, 'f', new Color(0xDF4242), 'o', new Color(0xF58A32), 'y', GOLD_H));
            case "furnace_lit_2":
                return PixelArtIcons.fromGrid(GRID_FURNACE_WORLD, pal('h', STONE_H, 'm', STONE_M, 's', STONE_S, 'd', STONE_D, 'f', new Color(0xF58A32), 'o', GOLD_M, 'y', WHITE));
            case "preserve_jar_world":
                return PixelArtIcons.get("preserve_jar", 48);
            case "sprinkler_basic_world":
                return PixelArtIcons.get("sprinkler_basic", 48);
            case "sprinkler_quality_world":
                return PixelArtIcons.get("sprinkler_quality", 48);
            case "campfire_1":
                return PixelArtIcons.get("campfire", 48);
            case "campfire_2":
                return PixelArtIcons.get("campfire_alt", 48);
            case "scarecrow_world":
                return PixelArtIcons.get("scarecrow", 48);

            case "anvil_world":
                return PixelArtIcons.fromGrid(GRID_ANVIL, pal('h', STONE_H, 'm', STONE_M, 's', STONE_S, 'd', STONE_D, 'b', BARK_M, 'k', BARK_S, 'y', GOLD_H, 'o', new Color(0xF58A32)));
            case "mine_entrance_world":
                return PixelArtIcons.fromGrid(GRID_MINE_ENTRANCE, pal('h', STONE_H, 'm', STONE_M, 's', STONE_S, 'd', STONE_D, 'b', BARK_H, 'k', BARK_M, 'y', GOLD_H, 'o', GOLD_M));
            case "restoration_hall_world":
                return PixelArtIcons.fromGrid(GRID_RESTORATION_HALL, pal('h', STONE_H, 'm', STONE_M, 's', STONE_S, 'g', GOLD_M, 'a', GOLD_H, 'b', WATER_M));
            case "noticeboard_world":
                return PixelArtIcons.fromGrid(GRID_NOTICEBOARD, pal('h', BARK_H, 'm', BARK_M, 's', BARK_S, 'p', RING_H, 'c', WHITE, 'r', new Color(0xDF4242)));
            case "guild_outpost_world":
                return PixelArtItemsGuild.guildOutpost48();
            case "dig_spot_1":
                return PixelArtIcons.fromGrid(GRID_DIG_SPOT_1, pal('h', SOIL_DRY_H, 'm', SOIL_DRY_M, 's', SOIL_DRY_S));
            case "dig_spot_2":
                return PixelArtIcons.fromGrid(GRID_DIG_SPOT_2, pal('h', SOIL_DRY_H, 'm', SOIL_DRY_M, 's', SOIL_DRY_S));

            case "tree_stump":
                return PixelTreeSprites.stump48(false);
            case "tree_stump_winter":
                return PixelTreeSprites.stump48(true);
            case "tree_sapling":
                return PixelTreeSprites.sapling48();
            case "tree_mature_32":
            case "tree_mature_oak_96":
                return PixelTreeSprites.matureOak96();
            case "tree_mature_winter_96":
                return PixelTreeSprites.matureWinter96();
            case "bush_berries":
                return PixelTreeSprites.bush48(true, false);
            case "bush_empty":
                return PixelTreeSprites.bush48(false, false);
            case "bush_winter_berries":
                return PixelTreeSprites.bush48(true, true);
            case "bush_winter_empty":
                return PixelTreeSprites.bush48(false, true);
            case "bush_berries_overlay":
                return PixelTreeSprites.bushBerriesOverlay48(false);
            case "bush_winter_berries_overlay":
                return PixelTreeSprites.bushBerriesOverlay48(true);

            case "pier_deck_mid":
                return PixelPierSprites.pierDeckTile(0);
            case "pier_deck_left":
                return PixelPierSprites.pierDeckTile(1);
            case "pier_deck_right":
                return PixelPierSprites.pierDeckTile(2);
            case "pier_deck_south":
                return PixelPierSprites.pierDeckTile(3);
            case "pier_deck_sw":
                return PixelPierSprites.pierDeckTile(4);
            case "pier_deck_se":
                return PixelPierSprites.pierDeckTile(5);
            case "pier_pilings_water":
                return PixelPierSprites.pierPilingsWater48();
            case "pier_bollard":
                return PixelPierSprites.pierBollard48();
            case "pier_lantern_post":
                return PixelPierSprites.pierLanternPost48();
            case "pier_fish_crate":
                return PixelPierSprites.pierFishCrate48();
            case "pier_bait_barrel":
                return PixelPierSprites.pierBaitBarrel48();
            case "pier_signpost":
                return PixelPierSprites.pierSignpost48();
            case "pier_shack_96":
                return PixelPierSprites.pierShack96();
            case "fishing_boat_96":
                return PixelPierSprites.fishingBoat96();
            case "clump_stump_32":
                return renderHardwoodClump32();
            case "clump_boulder_32":
                return renderDenseBoulder32();

            case "mine_ladder_up":
                return PixelArtIcons.fromGrid(GRID_MINE_LADDER_UP, pal('h', BARK_H, 'm', BARK_M, 's', BARK_S, 'd', STONE_D));
            case "mine_ladder_down":
                return PixelArtIcons.fromGrid(GRID_MINE_LADDER_DOWN, pal('h', BARK_H, 'm', BARK_M, 's', BARK_S, 'd', new Color(0x16121C)));
            case "mine_crate":
                return PixelArtIcons.fromGrid(GRID_MINE_CRATE, pal('h', BARK_H, 'm', BARK_M, 's', BARK_S, 'g', GOLD_M));
            case "mine_rock":
                return PixelArtIcons.fromGrid(GRID_MINE_ROCK, pal('h', STONE_H, 'm', STONE_M, 's', STONE_S, 'd', STONE_D, 'v', STONE_M, 'a', STONE_H));
            case "mine_copper_vein":
                return PixelArtIcons.fromGrid(GRID_MINE_ROCK, pal('h', STONE_H, 'm', STONE_M, 's', STONE_S, 'd', STONE_D, 'v', new Color(0xE8823A), 'a', new Color(0xFFC178)));
            case "mine_iron_vein":
                return PixelArtIcons.fromGrid(GRID_MINE_ROCK, pal('h', STONE_M, 'm', STONE_S, 's', STONE_D, 'd', INK, 'v', new Color(0xB8C8DC), 'a', WHITE));
            case "mine_gold_vein":
                return PixelArtIcons.fromGrid(GRID_MINE_ROCK, pal('h', STONE_H, 'm', STONE_M, 's', STONE_S, 'd', STONE_D, 'v', GOLD_M, 'a', GOLD_H));
            case "mine_gem_node":
                return PixelArtIcons.fromGrid(GRID_MINE_ROCK, pal('h', STONE_M, 'm', STONE_S, 's', STONE_D, 'd', INK, 'v', new Color(0xB85CE8), 'a', new Color(0xF5B8FF)));
            case "mine_dense_boulder":
                return PixelArtIcons.fromGrid(GRID_MINE_BOULDER, pal('h', STONE_M, 'm', STONE_S, 's', STONE_D, 'v', STONE_H, 'a', WHITE));
            case "mine_volcanic_boulder":
                return PixelArtIcons.fromGrid(GRID_MINE_BOULDER, pal('h', new Color(0x524554), 'm', new Color(0x3B2F3D), 's', new Color(0x281D2B), 'v', new Color(0xE6482E), 'a', GOLD_H));
            case "mine_slime_green":
                return PixelArtIcons.fromGrid(GRID_MINE_SLIME, pal('h', LEAF_H, 'm', LEAF_M, 's', LEAF_S, 'e', INK));
            case "mine_slime_frost":
                return PixelArtIcons.fromGrid(GRID_MINE_SLIME, pal('h', WATER_H, 'm', WATER_M, 's', WATER_S, 'e', INK));
            case "mine_slime_ember":
                return PixelArtIcons.fromGrid(GRID_MINE_SLIME, pal('h', new Color(0xFFAE42), 'm', new Color(0xE6482E), 's', new Color(0x9E2434), 'e', INK));
            case "mine_slime_hurt":
                return PixelArtIcons.fromGrid(GRID_MINE_SLIME, pal('h', WHITE, 'm', WHITE, 's', new Color(0xCFD8E3), 'e', INK));

            default:
                return PixelArtIcons.get("stone", 48);
        }
    }

    // ==================== 16x16 MINE SPRITE MATRICES ====================

    private static final String[] GRID_MINE_LADDER_UP = {
            "................",
            "...##########...",
            "..#ddhddddhdd#..",
            "..#ddhmhhmhdd#..",
            "..#ddhmmmmhdd#..",
            "..#ddhddddhdd#..",
            "..#ddhmhhmhdd#..",
            "..#ddhmmmmhdd#..",
            "..#ddhddddhdd#..",
            "..#ddhmhhmhdd#..",
            "..#ddhmmmmhdd#..",
            "..#ddhddddhdd#..",
            "..#ddsmsssdsd#..",
            "..#ddssddssdd#..",
            "...##########...",
            "................"
    };

    private static final String[] GRID_MINE_LADDER_DOWN = {
            "................",
            "..############..",
            ".#dddddddddddd#.",
            ".#dd#hm##mh#dd#.",
            ".#dd#hmhhmh#dd#.",
            ".#dd#hmssmh#dd#.",
            ".#dd#hm##mh#dd#.",
            ".#dd#hmhhmh#dd#.",
            ".#dd#hmssmh#dd#.",
            ".#dd#hm##mh#dd#.",
            ".#dd#hmhhmh#dd#.",
            ".#dd#hmssmh#dd#.",
            ".#dd#sm##ms#dd#.",
            ".#dddddddddddd#.",
            "..############..",
            "................"
    };

    private static final String[] GRID_MINE_CRATE = {
            "................",
            "..############..",
            ".#hhhhhhhhhhhh#.",
            ".#h#mmmmmmmm#s#.",
            ".#h#mhmmmmmm#s#.",
            ".#h#mmhmmmmg#s#.",
            ".#h#mmmhmmmm#s#.",
            ".#h#mmmmhmmm#s#.",
            ".#h#mmmmmhmm#s#.",
            ".#h#mmmmmmhm#s#.",
            ".#h#gmmmmmmh#s#.",
            ".#h#ssssssss#s#.",
            ".#ssssssssssss#.",
            "..############..",
            "................",
            "................"
    };

    private static final String[] GRID_MINE_ROCK = {
            "................",
            "................",
            ".....######.....",
            "...##hhhhmm##...",
            "..#hhavhhmmmm#..",
            ".#hhavvhmmmmms#.",
            ".#hhvvmmmmmmms#.",
            ".#hmmmmmmavmms#.",
            ".#mmmmmmavvmms#.",
            ".#mmmmmmvvmmss#.",
            ".#smmmmmmmmsss#.",
            "..#smmmssssdd#..",
            "...##ssssdd##...",
            ".....######.....",
            "................",
            "................"
    };

    private static final String[] GRID_MINE_BOULDER = {
            "................",
            "....########....",
            "..##hhhhhhhh##..",
            ".#hhavvhhhmmmm#.",
            ".#hhvvmmmmmmms#.",
            "#hhmmmmmmavmmms#",
            "#hmmmmmmavvmmms#",
            "#mmmmmmmmvmmmss#",
            "#mmmavmmmmmmsss#",
            "#mmmvvmmmmmssss#",
            ".#smmmmmmmssss#.",
            ".#ssmmsssssssd#.",
            "..#ssssssssdd#..",
            "...##########...",
            "................",
            "................"
    };

    private static final String[] GRID_MINE_SLIME = {
            "................",
            "................",
            "................",
            ".....######.....",
            "...##hhhhhh##...",
            "..#hhWWmmhhhh#..",
            ".#hhWmmmmmmmmm#.",
            ".#hmmmmmmmmmmm#.",
            ".#mmWemmmmWemm#.",
            ".#mmeemmmmeemm#.",
            ".#mmmmmmmmmmms#.",
            ".#smmmmmmmmmss#.",
            "..#ssssssssss#..",
            "...##########...",
            "................",
            "................"
    };

    // ==================== 16x16 WORLD PROP MATRICES ====================

    private static final String[] GRID_HOE_DIRT = {
            "................",
            ".##############.",
            "#hhhhhhhhhhhhhm#",
            "#hmmmmmmmmmmmms#",
            "#mssssssssssssm#",
            "#hmmmmmmmmmmmms#",
            "#hhhhhhhhhhhhms#",
            "#mssssssssssssm#",
            "#hmmmmmmmmmmmms#",
            "#hmmmmmmmmmmmms#",
            "#mssssssssssssm#",
            "#hmmmmmmmmmmmms#",
            "#hmmmmmmmmmmmms#",
            "#msssssssssssss#",
            ".##############.",
            "................"
    };

    private static final String[] GRID_WATER_TROUGH = {
            "................",
            "................",
            ".##############.",
            "#hhhhhhhhhhhhhm#",
            "#h############m#",
            "#h#aaawwwwwwb#m#",
            "#h#awwwwwwwwb#s#",
            "#h#wwwaaawwwb#s#",
            "#h#wwwwwwwwwb#s#",
            "#h#bbbbbbbbbb#s#",
            "#m############s#",
            "#mssssssssssssd#",
            "#dddddddddddddd#",
            ".##############.",
            "................",
            "................"
    };

    private static final String[] GRID_CROP_SEED = {
            "................",
            "................",
            "................",
            "................",
            "................",
            "................",
            ".....##.........",
            "....#cs#........",
            ".....##...##....",
            ".........#cs#...",
            "..........##....",
            "................",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_CROP_SPROUT = {
            "................",
            "................",
            "................",
            "................",
            "....###..###....",
            "...#hhm##hhm#...",
            "...#mm####mm#...",
            "....###ms###....",
            "......#ms#......",
            "......#ms#......",
            ".......##.......",
            "................",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_CROP_MID = {
            "................",
            "................",
            ".....######.....",
            "...##hhmmmm##...",
            "..#hhmm##mmms#..",
            "..#mmms##msss#..",
            "...###hmms###...",
            "....#hhmmss#....",
            "....#mmssdd#....",
            ".....#ssdd#.....",
            "......####......",
            "................",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_CROP_BUSH = {
            "................",
            "....########....",
            "..##hhmmmmmm##..",
            ".#hhmmmmmmmmms#.",
            ".#hmmmmmmmmsss#.",
            ".#mmmmmmmmsssd#.",
            ".#mmmssssssddd#.",
            "..#ssssssssdd#..",
            "...#ssdddddd#...",
            "....########....",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_CROP_RIPE = {
            "................",
            "....########....",
            "..##hhmmmmmm##..",
            ".#hhm###mm###s#.",
            ".#hm#aaf##aaf#s#",
            ".#hm#aff##aff#s#",
            ".#ms#ffd##ffd#d#",
            "..#ss###ss###d#.",
            "...#ssdddddd#...",
            "....########....",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_CROP_RIPE_MELON = {
            "................",
            ".....######.....",
            "...##hhmmms##...",
            "..#hm######ms#..",
            ".#hm#aaffff#ms#.",
            ".#hm#afffff#ms#.",
            ".#ms#ffffdd#sd#.",
            "..#s#fffddd#d#..",
            "...########d#...",
            ".....######.....",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_CROP_WITHERED = {
            "................",
            "................",
            "................",
            "....##....##....",
            ".....#m..#m.....",
            ".....#ms#m......",
            "......#ms#......",
            ".....#ms#s#.....",
            ".....#s..#s.....",
            "......#..#......",
            "................",
            "................",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_SHIPPING_BIN_CLOSED = {
            "................",
            ".##############.",
            "#hhhhhhhhhhhhhm#",
            "#hmmmmmmmmmmmms#",
            "################",
            "#mi#mmmmggmm#im#",
            "#mi#mmmmaamm#im#",
            "#mi#mmmmmmmm#im#",
            "#mi#mmssssmm#im#",
            "#si#ssssssss#is#",
            "#si#ssssssss#is#",
            "#si##########is#",
            ".##############.",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_SHIPPING_BIN_OPEN = {
            ".##############.",
            "#hhhhhhhhhhhhhm#",
            "################",
            "#dddddddddddddd#",
            "################",
            "#mi#mmmmggmm#im#",
            "#mi#mmmmaamm#im#",
            "#mi#mmmmmmmm#im#",
            "#mi#mmssssmm#im#",
            "#si#ssssssss#is#",
            "#si#ssssssss#is#",
            "#si##########is#",
            ".##############.",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_CHEST_CLOSED = {
            "................",
            "................",
            ".##############.",
            "#hi#hhhhhhhh#ih#",
            "#mi#mmmmmmmm#im#",
            "################",
            "#mi#mmmaammm#im#",
            "#mi#mmmggmmm#im#",
            "#si#mmmmmmmm#is#",
            "#si#ssssssss#is#",
            "#si#ssssssss#is#",
            ".##############.",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_CHEST_OPEN = {
            ".##############.",
            "#hi#hhhhhhhh#ih#",
            "#mi#ssssssss#im#",
            "################",
            "#dddddddddddddd#",
            "#dddd#aagg#dddd#",
            "################",
            "#mi#mmmaammm#im#",
            "#si#mmmmmmmm#is#",
            "#si#ssssssss#is#",
            "#si#ssssssss#is#",
            ".##############.",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_CHEST_FOREST_CLOSED = {
            "................",
            "..###......##...",
            ".#llv######vl##.",
            "#hi#lvhhhhvl#ih#",
            "#mi#mmvvmmvm#im#",
            "################",
            "#mi#mmmaammm#im#",
            "#mi#vmmggmmm#im#",
            "#si#mmmmmmvm#is#",
            "#si#ssssssss#is#",
            "#si#ssssssss#is#",
            ".##############.",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_CHEST_FOREST_OPEN = {
            ".#llv######vl##.",
            "#hi#lvhhhhvl#ih#",
            "#mi#ssvvssvs#im#",
            "################",
            "#dddddddddddddd#",
            "#dddd#aagg#dddd#",
            "################",
            "#mi#vmmggmmm#im#",
            "#si#mmmmmmvm#is#",
            "#si#ssssssss#is#",
            "#si#ssssssss#is#",
            ".##############.",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_DOOR_WOOD = {
            "................",
            ".##############.",
            "#hhhhhhhhhhhhhm#",
            "#hm#mm#mm#mm#ms#",
            "#iiiii#mm#iiiii#",
            "#kk#kk#mm#kk#kk#",
            "#hm#mm#mm#mm#ms#",
            "#hm#mm#mm#mg#ms#",
            "#hm#mm#mm#mm#ms#",
            "#hs#ss#ss#ss#sd#",
            "#iiiii#ss#iiiii#",
            "#kk#kk#ss#kk#kk#",
            "#hs#ss#ss#ss#sd#",
            "#dddddddddddddd#",
            ".##############.",
            "................"
    };

    private static final String[] GRID_DOOR_IRON = {
            "................",
            ".##############.",
            "#hhhhhhhhhhhhhm#",
            "#h#a########a#s#",
            "#h#hhmmmmmmms#s#",
            "#h#hmmmmmmmms#s#",
            "#h#h########s#s#",
            "#h#hmmmmgmmms#s#",
            "#h#hmmmmgmmms#s#",
            "#h#h########s#s#",
            "#h#hmmmmmmsss#s#",
            "#h#msssssssdd#s#",
            "#h#a########a#s#",
            "#sdddddddddddds#",
            ".##############.",
            "................"
    };

    private static final String[] GRID_PUZZLE_BOULDER = {
            "................",
            "....########....",
            "..##hhhhhhhh##..",
            ".#hhaahhhmmmmm#.",
            ".#hhahmmmmmmms#.",
            "#hhmmmmmm#mmmms#",
            "#hmmmmmmm#mmmms#",
            "#mmmmmmmm#mmmss#",
            "#mmmmmmmmm##sss#",
            "#mmmmmmmmmmssss#",
            ".#smmmmmmmssss#.",
            ".#ssmmsssssssd#.",
            "..#ssssssssdd#..",
            "...##########...",
            "................",
            "................"
    };

    private static final String[] GRID_FURNACE_WORLD = {
            ".....######.....",
            "....#hhmmms#....",
            "....#hmmmss#....",
            "..###mmmmss###..",
            ".#hhmmmmmmmmss#.",
            ".#hmmmmmmmmsss#.",
            ".#mm########ss#.",
            ".#mm#ffooff#ss#.",
            ".#ms#foyyof#sd#.",
            ".#ms#foyyof#sd#.",
            ".#ss#ffffff#dd#.",
            ".#ss########dd#.",
            ".#sddddddddddd#.",
            "..############..",
            "................",
            "................"
    };

    private static final String[] GRID_CAMPFIRE_2 = {
            "......##........",
            ".....#rr#.......",
            "....#roor#......",
            "...#rroyor#.....",
            "...#royyyor#....",
            "...#rooyyor#....",
            "....#rroor#.....",
            "..####mmmm####..",
            ".#k#mmssssmm#k#.",
            ".#kk#ssssss#kk#.",
            "..############..",
            "................",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_ANVIL = {
            "................",
            "................",
            "..........##....",
            ".........#yo#...",
            ".############...",
            "#hhhhhhhhhhhm#..",
            "#mmmmmmmmmmms#..",
            ".####mmms####...",
            "....#mmss#......",
            "...#bbkkkb#.....",
            "...#bbkkkk#.....",
            "...#bkkkkk#.....",
            "....######......",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_MINE_ENTRANCE = {
            "..############..",
            ".#hhmmmmmmmmss#.",
            "#h#bbbbbbbbbb#s#",
            "#h#b########b#s#",
            "#m#b###yo###b#s#",
            "#m#b##....##b#s#",
            "#m#b#......#b#s#",
            "#m#k#......#k#d#",
            "#s#k#......#k#d#",
            "#s#k#......#k#d#",
            "#s#k#......#k#d#",
            "#d#k#......#k#d#",
            "#####......#####",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_RESTORATION_HALL = {
            "...##########...",
            "..#gggggggggg#..",
            ".#gaaaaaaaaaag#.",
            ".#gggggggggggg#.",
            "..############..",
            "..#hhmmmmmmss#..",
            "..#hm#bbbb#ss#..",
            "..#hm#bWWb#ss#..",
            "..#hm#bbbb#ss#..",
            "..#msmmmmmmss#..",
            "..#ssssssssss#..",
            ".##############.",
            ".#dddddddddddd#.",
            "..############..",
            "................",
            "................"
    };

    private static final String[] GRID_NOTICEBOARD = {
            "................",
            ".##############.",
            "#hhhhhhhhhhhhhm#",
            "#h#pprp#ccrc#m#.",
            "#h#pppp#cccc#s#.",
            "#h#pppp#cccc#s#.",
            "#h#pppp#mmms#s#.",
            "#m#mmmmmmmmmm#s#",
            ".##############.",
            "...#ms#..#ms#...",
            "...#ms#..#ms#...",
            "...#ms#..#ms#...",
            "...###....###...",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_DIG_SPOT_1 = {
            "................",
            "................",
            "................",
            "................",
            "................",
            "....##..........",
            "...#h#..##......",
            "....#m.#h#..##..",
            "....#s..#m.#h#..",
            "...#####ms##s#..",
            "..#hhhmmmmmmss#.",
            "...###########..",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_DIG_SPOT_2 = {
            "................",
            "................",
            "................",
            "................",
            "................",
            ".....##.........",
            ".....#h#.###....",
            "....#m...#h#.##.",
            "....#s..#m...#h#",
            "...#####ms###s#.",
            "..#hhhmmmmmmss#.",
            "...###########..",
            "................",
            "................",
            "................",
            "................"
    };

    private static final String[] GRID_TREE_STUMP = {
            "................",
            "................",
            "................",
            "....########....",
            "..##rrrrrrrr##..",
            ".#rrccccccccrr#.",
            ".#rrcrrrrrrcrr#.",
            ".#rrccccccccrr#.",
            ".##############.",
            ".#hhmmmmmmmmss#.",
            ".#hhmmmmmmmmss#.",
            ".#hmmmmmmmmsss#.",
            "#hhmmmmmmmmssss#",
            ".##############.",
            "................",
            "................"
    };

    private static final String[] GRID_TREE_SAPLING = {
            "................",
            ".....######.....",
            "...##hhmmmm##...",
            "..#hhmmmmmmms#..",
            "..#hmmmmmmmss#..",
            "..#mmmmmmmssd#..",
            "...#mmssssdd#...",
            "....###bk###....",
            "......#bk#......",
            "......#bk#......",
            ".....#bbkk#.....",
            "......####......",
            "................",
            "................",
            "................",
            "................"
    };

    // ==================== 32x32 PROCEDURAL PIXEL-GRID LARGE PROPS ====================

    /** 32x32 crisp pixel-art Mature Island Oak with directional top-left leaf clusters & 1px ink outline. */
    private static BufferedImage renderMatureTree32() {
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        int[][] mask = new int[32][32]; // 0=empty, 1=barkD, 2=barkM, 3=barkH, 4=leafD, 5=leafS, 6=leafM, 7=leafH

        // Trunk (x: 12..19, y: 18..29) + roots
        for (int y = 18; y <= 29; y++) {
            int spread = (y >= 27) ? (y - 26) : 0;
            for (int x = 12 - spread; x <= 19 + spread; x++) {
                mask[y][x] = (x <= 14) ? 3 : (x <= 17 ? 2 : 1);
            }
        }
        // Layered rounded leaf canopy puffs (overlapping circles on the 32x32 grid)
        fillCircle(mask, 16, 13, 10, 5);
        fillCircle(mask, 10, 14, 7, 5);
        fillCircle(mask, 22, 14, 7, 4);
        fillCircle(mask, 16, 9, 8, 6);
        fillCircle(mask, 12, 10, 6, 6);
        fillCircle(mask, 11, 8, 4, 7);
        fillCircle(mask, 17, 7, 4, 7);
        // Bottom-right canopy shadow under-lip
        for (int y = 17; y <= 21; y++) {
            for (int x = 6; x <= 26; x++) {
                if (mask[y][x] >= 5) mask[y][x] = 4;
            }
        }

        Color[] lut = {null, BARK_S, BARK_M, BARK_H, LEAF_D, LEAF_S, LEAF_M, LEAF_H};
        return renderOutlinedMask(mask, lut);
    }

    /** 32x32 crisp pixel-art 2x2 Hardwood Stump with concentric top wood rings & moss tufts. */
    private static BufferedImage renderHardwoodClump32() {
        int[][] mask = new int[32][32];
        // Wide gnarled trunk base (y: 12..27, x: 5..26)
        for (int y = 12; y <= 27; y++) {
            int flare = (y >= 22) ? (y - 21) / 2 : 0;
            for (int x = 6 - flare; x <= 25 + flare; x++) {
                mask[y][x] = (x <= 11) ? 3 : (x <= 20 ? 2 : 1);
            }
        }
        // Cut top oval (cx=15.5, cy=12, rx=10, ry=4)
        for (int y = 7; y <= 16; y++) {
            for (int x = 5; x <= 26; x++) {
                double dx = (x - 15.5) / 10.2;
                double dy = (y - 11.5) / 4.2;
                double d = dx * dx + dy * dy;
                if (d <= 1.0) {
                    mask[y][x] = (d > 0.72 || (d > 0.22 && d < 0.40)) ? 5 : 4;
                }
            }
        }
        // Small moss tuft on bottom-left root
        fillCircle(mask, 8, 25, 2, 6);
        fillCircle(mask, 23, 24, 2, 6);

        Color[] lut = {
                null,
                new Color(0x4A1D1B), new Color(0x823A26), new Color(0xB8663B),
                RING_H, RING_M, LEAF_M
        };
        return renderOutlinedMask(mask, lut);
    }

    /** 32x32 crisp pixel-art 2x2 Dense Island Boulder with chiseled mineral facets. */
    private static BufferedImage renderDenseBoulder32() {
        int[][] mask = new int[32][32];
        fillCircle(mask, 16, 17, 11, 2);
        fillCircle(mask, 11, 19, 7, 2);
        fillCircle(mask, 22, 19, 7, 1);
        fillCircle(mask, 14, 12, 7, 3);
        fillCircle(mask, 12, 11, 4, 4);
        // Faceted dark bottom-right shelf
        for (int y = 21; y <= 28; y++) {
            for (int x = 8; x <= 27; x++) {
                if (mask[y][x] > 0) mask[y][x] = 1;
            }
        }
        // Mineral crack accents
        mask[15][17] = 1; mask[16][18] = 1; mask[17][18] = 1; mask[18][19] = 1;
        Color[] lut = {null, STONE_D, STONE_S, STONE_M, STONE_H};
        return renderOutlinedMask(mask, lut);
    }

    private static void fillCircle(int[][] mask, int cx, int cy, int r, int val) {
        int h = mask.length, w = mask[0].length;
        for (int y = Math.max(1, cy - r); y <= Math.min(h - 2, cy + r); y++) {
            for (int x = Math.max(1, cx - r); x <= Math.min(w - 2, cx + r); x++) {
                int dx = x - cx, dy = y - cy;
                if (dx * dx + dy * dy <= r * r) {
                    mask[y][x] = val;
                }
            }
        }
    }

    /** Renders a pixel mask and automatically adds a crisp 1px native dark ink outline around every filled shape. */
    private static BufferedImage renderOutlinedMask(int[][] mask, Color[] lut) {
        int h = mask.length, w = mask[0].length;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (mask[y][x] > 0) {
                    img.setRGB(x, y, lut[mask[y][x]].getRGB());
                } else {
                    boolean touches = (x > 0 && mask[y][x - 1] > 0)
                            || (x + 1 < w && mask[y][x + 1] > 0)
                            || (y > 0 && mask[y - 1][x] > 0)
                            || (y + 1 < h && mask[y + 1][x] > 0);
                    if (touches) {
                        img.setRGB(x, y, INK.getRGB());
                    }
                }
            }
        }
        return img;
    }
}
