package objectclass;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Map;

/**
 * Hand-crafted native 24x24 pixel-art sprites (scaled 2x nearest-neighbor -> 48x48)
 * and 48x48 -> 144x144 Giant Crops for Pillar 2.
 *
 * Every harvested crop, world ripe crop, seed packet, artisan bottle, machine, market stall,
 * flapping crow, and giant crop is crafted pixel-by-pixel with organic 3/4 botanical volume,
 * colored selective outlines (sel-out), and soft UN-OUTLINED ground shadows!
 */
final class PixelArtCropsArtisan {
    private static final int SHAD = 0x54182210;

    private PixelArtCropsArtisan() {}

    static PixelCanvas48 render(String key) {
        if (key == null) return null;
        switch (key) {
            case "crop_kale":        return iconKale();
            case "crop_strawberry":  return iconStrawberry();
            case "crop_cauliflower": return iconCauliflower();
            case "crop_hot_pepper":  return iconHotPepper();
            case "crop_corn":        return iconCorn();
            case "crop_starfruit":   return iconStarfruit();
            case "crop_cranberry":   return iconCranberry();
            case "crop_pumpkin":     return iconPumpkin();
            case "crop_sweet_gem":   return iconSweetGem();

            case "seed_kale":        return seedPacket("kale", 0xFF3EA854);
            case "seed_strawberry":  return seedPacket("strawberry", 0xFFE6384E);
            case "seed_cauliflower": return seedPacket("cauliflower", 0xFF62BA62);
            case "seed_hot_pepper":  return seedPacket("hot_pepper", 0xFFE83A28);
            case "seed_corn":        return seedPacket("corn", 0xFFF2BE2C);
            case "seed_starfruit":   return seedPacket("starfruit", 0xFFFFD63A);
            case "seed_cranberry":   return seedPacket("cranberry", 0xFFC8244A);
            case "seed_pumpkin":     return seedPacket("pumpkin", 0xFFEB7C24);
            case "seed_sweet_gem":   return seedPacket("sweet_gem", 0xFFDC2E88);

            case "artisan_wine_red":     return wineBottle(0xFFFFB2C8, 0xFFD9264C, 0xFF8C1434, 0xFF4A0A20);
            case "artisan_wine_gold":    return wineBottle(0xFFFFF8B4, 0xFFF2BE2E, 0xFFBA7818, 0xFF6E3E12);
            case "artisan_wine_blue":    return wineBottle(0xFFC8F0FF, 0xFF3E94EA, 0xFF2254A8, 0xFF162D66);
            case "artisan_juice_green":  return juiceCarafe(0xFFD2FA96, 0xFF56BA46, 0xFF2C7838, 0xFF19462A);
            case "artisan_juice_orange": return juiceCarafe(0xFFFFE29E, 0xFFEB7E24, 0xFFB04A16, 0xFF662412);
            case "artisan_juice_gold":   return juiceCarafe(0xFFFFF6B4, 0xFFF2C232, 0xFFC07E18, 0xFF724212);
            case "artisan_ale":          return forestAle();
            case "oak_resin":            return resinJar(true);
            case "pine_tar":             return resinJar(false);

            case "keg":        return keg(false);
            case "tapper":     return tapper(false, false);
            case "seed_maker": return seedMaker(false);
            default: return null;
        }
    }

    static BufferedImage renderWorld(String key) {
        if (key == null) return null;
        switch (key) {
            case "crop_ripe_kale":        return worldKale().toImage();
            case "crop_ripe_strawberry":  return worldStrawberry().toImage();
            case "crop_ripe_cauliflower": return worldCauliflower().toImage();
            case "crop_ripe_hot_pepper":  return worldHotPepper().toImage();
            case "crop_ripe_corn":        return worldCorn().toImage();
            case "crop_ripe_starfruit":   return worldStarfruit().toImage();
            case "crop_ripe_cranberry":   return worldCranberry().toImage();
            case "crop_ripe_pumpkin":     return worldPumpkin().toImage();
            case "crop_ripe_sweet_gem":   return worldSweetGem().toImage();

            case "keg_world":              return keg(true).toImage();
            case "tapper_world":           return tapper(true, false).toImage();
            case "tapper_ready":           return tapper(true, true).toImage();
            case "seed_maker_world":       return seedMaker(true).toImage();
            case "ranch_seed_stall_world": return ranchSeedStall().toImage();
            case "crow_fly_1":             return crow(0).toImage();
            case "crow_fly_2":             return crow(1).toImage();

            case "giant_cauliflower_144":  return giantCrop144(0);
            case "giant_golden_melon_144": return giantCrop144(1);
            case "giant_pumpkin_144":      return giantCrop144(2);
            default: return null;
        }
    }

    // ==================== 9 HARVESTED CROP ICONS (24x24 -> 48x48) ====================

    /** Lush folded & ruffled leafy emerald Kale bunch with organic curved leaf ribs (NOT broccoli!). */
    private static PixelCanvas48 iconKale() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF133626, // deep forest-teal sel-out
                'v', 0xFFC8F2A2, // soft organic pale-green leaf midrib/veins
                'h', 0xFF72D66A, // sunlit ruffled leaf crest
                'm', 0xFF2E9A54, // rich blue-green kale leaf
                's', 0xFF1A6844, // shaded leaf fold
                'd', 0xFF124634  // deep inner fold shadow
        );
        String[] g = {
                "........................",
                "........................",
                "......ooo....ooo........",
                "....oohhhmoohhhmoo......",
                "...ohhmhmhohhmhmhmo.....",
                "..ohmhmhsmhmhmhmhmho....",
                "..ohmhsvmmhmhmvsmhmo....",
                ".oomsmhvmmhvmhvmmhmo....",
                ".ohmhmhvmmsvmhvmmsmoo...",
                ".ohmhsmvmmsvmhvmmsmho...",
                "..omshmvmmsvmmvmmshmo...",
                "..ooshmmvmmsvmmvmshmo...",
                "...oosmmvmmvvmvmssdo....",
                "....osmmvvmmvvmssdo.....",
                ".....osmmvvvvmssdo......",
                "......osmvvvvssdo.......",
                ".......osvvvssdo........",
                "........ovvvddo.........",
                "........ovvvdo..........",
                ".........ovdo...........",
                "..........oo............",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    /** Glossy heart-shaped ruby Strawberry with golden seed dimples & starry emerald calyx! */
    private static PixelCanvas48 iconStrawberry() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF561022, // deep crimson sel-out
                'k', 0xFF1A4226, // leaf sel-out
                'g', 0xFFA2E85E, // bright calyx leaf
                'G', 0xFF4CA840, // calyx mid
                'l', 0xFF286E34, // calyx shade
                'w', 0xFFFFE0E4, // glossy specular dot
                'h', 0xFFFF7A88, // sunlit berry highlight
                'm', 0xFFE63046, // vivid ruby berry
                's', 0xFFA81832, // berry shadow
                'y', 0xFFFFEC84  // golden strawberry seeds
        );
        String[] g = {
                "........................",
                "...........kk...........",
                "..........kgGk..........",
                ".......kkkkgGkkkk.......",
                ".....kkggGGggGGglkk.....",
                "....kgglGggllggGllgk....",
                "....kooollGllGllloook...",
                "...ohwhhmkGkkGkmhmmmso..",
                "..ohwwhhmhkkkkhmhymmmso.",
                "..ohwhhymhhmmhhmhhmmmso.",
                "..ohhhmmmmhymhmmhmmmmso.",
                "..ohhhmmyhmmmmmhymmmmso.",
                "...ohmmmmmmhymmmmmmmso..",
                "...omhymmmmmmmmmhymmso..",
                "....ommmmmhymmmmmmmso...",
                "....ommmyhmmmmmymmsso...",
                ".....ommmmmhymmmmsso....",
                "......ommmmyhmmmsso.....",
                ".......ommmmmmssso......",
                "........oosssssso.......",
                "..........ooooo.........",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    /** Organic multi-curd creamy Cauliflower nestled snugly inside layered scalloped emerald leaves! */
    private static PixelCanvas48 iconCauliflower() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF1A402A, // leaf sel-out
                'k', 0xFF585046, // soft warm curd sel-out
                'w', 0xFFFFFFFF, // snow-white floret top
                'h', 0xFFFFF8E8, // creamy curd highlight
                'm', 0xFFE8DFC8, // curd midtone
                's', 0xFFC4B89E, // floret crevice shadow
                'g', 0xFF9AE264, // sunlit wrapper leaf
                'G', 0xFF46A64E, // mid wrapper leaf
                'd', 0xFF246C3E, // deep leaf cup
                'x', 0xFF164A32  // deepest leaf shade
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........kkkkkkkk........",
                "......kkwwhhwwhhkk......",
                "....ookwwhhhhhhwhkoo....",
                "...oggkhhshwhhshhmggo...",
                "..ogGkwwhhwhhhwhhmGGgo..",
                "..ogGkwhhhshhshhhmGGdo..",
                ".oogGkmhhhwhhhwhhsmGdoo.",
                ".ogGGkhmshhhshhhmsGGddo.",
                ".ogGdkmhhhmmshhhmsGdddo.",
                "..ogdksmmmhhmmmsmsdddo..",
                "..ogGdksmsmmssmsksdddo..",
                "..oogGdkksssssskkGddoo..",
                "...ogGGddkkkkkkddGddo...",
                "....ogGGddddddddGGdo....",
                ".....oogGdxxxxdGdoo.....",
                ".......ooodxxxdoo.......",
                "..........ooooo.........",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    /** Glossy curved scarlet Hot Chili Pepper tapering cleanly to a sharp bent tip with curving stem! */
    private static PixelCanvas48 iconHotPepper() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF5A101A, // crimson sel-out
                'k', 0xFF1B4424, // stem sel-out
                'g', 0xFF9CE45E, // bright stem
                'G', 0xFF48A43E, // calyx green
                'l', 0xFF286C32, // shaded calyx
                'w', 0xFFFFE2C8, // glossy specular streak
                'h', 0xFFFF7C48, // fiery orange-red highlight
                'm', 0xFFE62E24, // vivid chili crimson
                's', 0xFFA4161E  // deep red underside
        );
        String[] g = {
                "........................",
                "........................",
                "...............kkk......",
                "..............kggGk.....",
                "..............kGlkk.....",
                ".............kkGkk......",
                "...........kkggGllk.....",
                "..........kggGGlllGk....",
                ".........okklGGllkkmo...",
                "........ohwhmkGkkmmms...",
                "........ohwhmmmmmmmsso..",
                ".......ohwhhmmmmmmmso...",
                ".......ohwhmmmmmmmso....",
                "......ohwhmmmmmmmso.....",
                "......ohhhmmmmmmso......",
                ".....ohhhmmmmmmso.......",
                "....ohhhmmmmmmso........",
                "...ohhhmmmmmsoo.........",
                "..ohmmsmmsssoo..........",
                "..oomsssssoo............",
                "....oooooo..............",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    /** Diagonal golden Sweet Corn cob with staggered kernels, golden silk tuft & peeling emerald husks! */
    private static PixelCanvas48 iconCorn() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF5E3610, // warm cob sel-out
                'k', 0xFF1A4224, // husk sel-out
                'w', 0xFFFFFCD0, // pearly kernel shine
                'h', 0xFFFFEA66, // bright yellow kernel
                'm', 0xFFF2B628, // golden kernel mid
                's', 0xFFC27814, // amber kernel crevice
                't', 0xFFD99438, // wispy corn silk
                'g', 0xFFA4E860, // bright husk highlight
                'G', 0xFF4EA842, // lush green husk
                'd', 0xFF2B6E34  // shaded husk underside
        );
        String[] g = {
                "........................",
                "........................",
                "....oo..................",
                "...otso.oo..............",
                "....otstotso............",
                ".....ootsoooo...........",
                "......oohwhmmo..........",
                "......ohmswhmmo.........",
                "......omswhsmmmo........",
                ".......owhsmwhmmo...kk..",
                "......kkhsmwhsmmmo.kdGk.",
                ".....kdGkswhsmwhmmkGddk.",
                "......kdGkhsmwhsmmkGdk..",
                ".......kdGkswhsmwhkGgk..",
                "....kkkkdGkkhsmwhskGgk..",
                "...kdddddGGkkswhsmkGgk..",
                "....kkkkdGGGkkhsmmkGgk..",
                "........kkGGGGkksmGGgk..",
                "..........kkGGGGGgggGk..",
                "............kkGGGGGGkk..",
                "..............kkkGdGkk..",
                ".................kkkk...",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    /** Fleshy 3D faceted golden Starfruit with honey recesses & tropical pale-green tips! */
    private static PixelCanvas48 iconStarfruit() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF6B3A10,
                'w', 0xFFFFFFFF,
                'h', 0xFFFFF69E,
                'm', 0xFFFFC834,
                's', 0xFFD68618,
                'g', 0xFF9CE05E // delicate tropical green edge tips
        );
        String[] g = {
                "........................",
                "...........oo...........",
                "..........oggo..........",
                "..........ohmo..........",
                ".........ohhmmo....h....",
                ".........ohwhmo...hwh...",
                "........ohwhmmmo...h....",
                "..oooooohwhmmmmoooooo...",
                ".oghhhhwhhhmmmmmmmmggo..",
                "..ohhhhhmmmmmmmmmmssso..",
                "...ohhhmmmmmmssmmssso...",
                "....ohmmmmmmssmmssso....",
                ".....ommmmmmsmmssso.....",
                ".....ohmmmmmmmmssso.....",
                "....ohhhmmmmmmssssso....",
                "....ohmmmooooomsssso....",
                "...ohmmoo.....oosssso...",
                "...ogoo...h.....oosgo...",
                "...oo....hwh......oo....",
                "..........h.............",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    /** Glossy cluster of 4 ruby bog Cranberries beneath a woody sprig & tiny dark-emerald bog leaves! */
    private static PixelCanvas48 iconCranberry() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF4C0A1E, // crimson berry sel-out
                'k', 0xFF1A3C24, // bog leaf sel-out
                'b', 0xFF8C522E, // woody cranberry twig
                'g', 0xFF7CD056, // glossy bog leaf highlight
                'G', 0xFF3A823C, // bog leaf mid
                'd', 0xFF225430, // bog leaf shadow
                'w', 0xFFFFE4EC, // glossy berry highlight
                'h', 0xFFF66688, // bright ruby
                'm', 0xFFCE2046, // vivid cranberry crimson
                's', 0xFF881230  // rich berry shade
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "..........kkk...........",
                "....kkk..kgGGk..........",
                "...kgGGk.kGGdk..kkk.....",
                "...kGGdkkbbbbbkkggGk....",
                "....kkkbbkkkbbbkgGdk....",
                ".....kbbkooookbbkkk.....",
                "....oookowhhmkoook......",
                "...owhhmowhmmmowhhmo....",
                "..owwhmmohmmmmowwhmmo...",
                "..ohhmmmoommmsoohmmmso..",
                "..ohmmmsoooooosohmmmso..",
                "...ommmsoowhhmooommso...",
                "...oosssoowwhmmooosso...",
                "....ooooohhhmmsooooo....",
                "........ohmmmmso........",
                ".........ommmso.........",
                "..........oooo..........",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    /** Plump 3/4-view 5-lobed Harvest Pumpkin with sunken gnarled green stem & curly tendril! */
    private static PixelCanvas48 iconPumpkin() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF562010, // warm umber-orange sel-out
                'k', 0xFF1D4224, // woody stem sel-out
                'g', 0xFF94DC5C, // bright stem/tendril
                'G', 0xFF4A923A, // woody stem green
                'l', 0xFF2A5E2C, // stem shadow
                'w', 0xFFFFECA6, // bright cheek highlight
                'h', 0xFFFFB64A, // warm golden-orange highlight
                'm', 0xFFEB7822, // vivid pumpkin orange
                's', 0xFFBC4A16, // deep rib crease & belly
                'd', 0xFF842C12  // underside shadow
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "...........kkk..........",
                "..........kggGk.kk......",
                "..........kGGlkk.gk.....",
                "......ooookGllkkooo.....",
                "....oohhhmkGGlkmhhhoo...",
                "...ohwhhmmskllsmhhmmso..",
                "..ohwhhmmshwhhhsmmmmsso.",
                "..ohhhmmshwwhhhhsmmmsso.",
                "..ohhhmmshwhhhhmmsmmssdo",
                "..ohhhmmshhhhhmmmsmmssdo",
                "..omhhmmshhhmmmmmsmmssdo",
                "..ommmmmshmmmmmmmsmmssdo",
                "..ommmmmshmmmmmmmsmmssdo",
                "..osmmmmsmmmmmmmmsmssddo",
                "...osddmsmmssssmmssdddo.",
                "....oosdsssssssssdddoo..",
                "......oooddddddddooo....",
                ".........oooooooo.......",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    /** Legendary faceted ruby-magenta Sweet Gem Berry with lush hugging emerald crown leaves! */
    private static PixelCanvas48 iconSweetGem() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF4E0A38, // deep ruby-plum sel-out
                'k', 0xFF184226, // crown sel-out
                'g', 0xFFA2EA62, // bright leaf
                'G', 0xFF48A842, // leaf mid
                'l', 0xFF266E36, // leaf shadow
                'w', 0xFFFFFFFF, // diamond facet shine
                'p', 0xFFFFCCFA, // bright pink facet
                'h', 0xFFFF76D2, // vivid magenta highlight
                'm', 0xFFDC2884, // ruby-magenta mid
                's', 0xFF94145C, // deep gem facet
                'y', 0xFFFFEE84  // sparkle
        );
        String[] g = {
                "........................",
                "...........kk...........",
                "..........kgGk.....y....",
                "......kkkkkgGkkkk.ywy...",
                ".....kggGGgGGggGlk.y....",
                "....kgglGggllggGllk.....",
                "....kooooollllkoook.....",
                "...ooppphhkkkkhmmsoo....",
                "..opwwpphhhmmhhmmmsso...",
                "..oppphhwpphhhmmmmssso..",
                "..ophhhwppphhhmmmmssso..",
                "...ohhhppphhhmmmmmsso...",
                "...ohhhhphhhmmmmmmso....",
                "....ohhhhhmmmmmmmso.....",
                "....omhhhhmmmmmmso......",
                ".....omhhmmmmmmso.......",
                "..y...ommmmmmmso........",
                ".ywy...ommmmmso.........",
                "..y.....ommmso..........",
                ".........omso...........",
                "..........oo............",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    // ==================== 9 WORLD RIPE CROPS (24x24 -> 48x48, UN-OUTLINED SHADOWS!) ====================

    private static PixelCanvas48 worldKale() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF133626,
                'v', 0xFFC8F2A2,
                'h', 0xFF72D66A,
                'm', 0xFF2E9A54,
                's', 0xFF1A6844,
                'd', 0xFF124634
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "......ooo....ooo........",
                "....oohhhmoohhhmoo......",
                "...ohhmhmhohhmhmhmo.....",
                "..ohmhmvmmhmhmvmmhmo....",
                "..omsmhvmmhvmhvmmhmo....",
                ".oomhmhvmmsvmhvmmsmho...",
                ".ohmhsmvmmsvmmvmmshmo...",
                "..omsmmvmmvvmvmssshmo...",
                "..oossmmvvmmvvmsssdo....",
                "...oodsmmvvvvmmssdo.....",
                ".....ooddsvvssddoo......",
                ".......oodddddoo........",
                ".........ooooo..........",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24Shadow(g, pal, 12.0, 17.5, 7.6, 2.2, SHAD);
    }

    private static PixelCanvas48 worldStrawberry() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF1A4226,
                'k', 0xFF561022,
                'g', 0xFF9EE460,
                'G', 0xFF4AA442,
                'd', 0xFF286E34,
                'w', 0xFFFFE6EA,
                'r', 0xFFEB3248,
                'R', 0xFFA41832,
                'y', 0xFFFFEC84
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........oooooooo........",
                "......oogggGGgggoo......",
                "....oogggGGGGGGddgoo....",
                "...oggGGkkkGGkkkGGddo...",
                "..oggGGkwrrkGkwrrkGddo..",
                "..ogGGkkrryrGkrryrkddo..",
                "..oGGkkGkrrkkGkrrkdddo..",
                ".oogkwrrkGGkwrrkGGdddoo.",
                ".ogGkrryrGGkrryrGGddddo.",
                "..oGGkrrkGGGkrrkGGdddo..",
                "...ooGGkkGGGGkkGGGddo...",
                ".....oodddddddddddoo....",
                "........ooooooooo.......",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24Shadow(g, pal, 12.0, 17.8, 8.2, 2.2, SHAD);
    }

    private static PixelCanvas48 worldCauliflower() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF1A402A,
                'k', 0xFF585046,
                'w', 0xFFFFFFFF,
                'h', 0xFFFFF8E8,
                'm', 0xFFE8DFC8,
                's', 0xFFC4B89E,
                'g', 0xFF9AE264,
                'G', 0xFF46A64E,
                'd', 0xFF246C3E
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........kkkkkkkk........",
                "......kkwwhhwwhhkk......",
                "....ookwwhhhhhhwhkoo....",
                "...oggkhhshwhhshhmggo...",
                "..ogGkwwhhwhhhwhhmGGdo..",
                ".oogGkmhhhshhshhhsmGdoo.",
                ".ogGGkhmshhhshhhmsGGddo.",
                ".ogGdkmhhhmmshhhmsGdddo.",
                "..ogGdksmsmmssmsksdddo..",
                "..oogGdkksssssskkGddoo..",
                "...ogGGddkkkkkkddGddo...",
                ".....oogGddddddGdoo.....",
                "........oooooooo........",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24Shadow(g, pal, 12.0, 17.8, 8.5, 2.3, SHAD);
    }

    /** Full leafy Hot Pepper bush with 4 small glossy curved chilies hanging organically in the canopy! */
    private static PixelCanvas48 worldHotPepper() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF1A4226,
                'k', 0xFF56101A,
                'g', 0xFF9CE45E,
                'G', 0xFF4AA442,
                'd', 0xFF286E34,
                'b', 0xFF8C522E,
                'w', 0xFFFFD8B4,
                'r', 0xFFEB3226,
                'R', 0xFFA2161E
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........oooooooo........",
                "......oogggGGgggoo......",
                "....oogggGGGGGGddgoo....",
                "...oggGGGGGkGGGGGdddo...",
                "..oggGGkGGkwrGkkGGdddo..",
                "..ogGGkwrGkRrkkwrGdddo..",
                "..oGGkwrRkGrkGkrRkdGdo..",
                "..oGGkrRkkGGGkGRkkdddo..",
                "...oGGkGGkwrGGGkGGddo...",
                "...ooGGGkwrRGGGGdddoo...",
                ".....ooGGkrRGGdddoo.....",
                ".......ooobbddooo.......",
                ".........obbo...........",
                ".........obbo...........",
                "..........oo............",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24Shadow(g, pal, 12.0, 17.6, 7.6, 2.2, SHAD);
    }

    /** Tall golden-tasseled Cornstalk with two husked golden ears tucked tightly UPWARD along stalk! */
    private static PixelCanvas48 worldCorn() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF1A4224,
                'k', 0xFF663A12,
                't', 0xFFFFE66E, // golden crown tassel
                'T', 0xFFD4921E,
                'g', 0xFFA2E860, // bright stalk & leaves
                'G', 0xFF4CA842, // corn leaf mid
                'd', 0xFF2B6E34, // shaded leaf
                'w', 0xFFFFFCD0, // kernel highlight
                'y', 0xFFFFDF4C, // golden corn ear
                'Y', 0xFFD9901A  // kernel shadow
        );
        String[] g = {
                "........................",
                "..........k.k...........",
                ".........ktTtk..........",
                "..........kTk...........",
                "..........oGo...........",
                "......ooo.oGo.ooo.......",
                ".....oggGooGooGggo......",
                "....ogGddooGooGddGo.....",
                "....oo...ogGgo...oo.....",
                "........kogGok..........",
                ".......kwyGokwyk........",
                ".......kyYGokyYk........",
                "....oo.kGyGokGykooo.....",
                "...oggGoGGGoGGGoGggo....",
                "..ogGddooGGGoGooGddGo...",
                "..oo.....oGGgo....oo....",
                ".........oGGdo..........",
                ".........oGGdo..........",
                "..........ooo...........",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24Shadow(g, pal, 12.0, 18.4, 6.8, 2.0, SHAD);
    }

    private static PixelCanvas48 worldStarfruit() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF1A4224,
                'k', 0xFF6B3A10,
                'g', 0xFF9AE25E,
                'G', 0xFF4CA842,
                'd', 0xFF286E34,
                'w', 0xFFFFFFFF,
                'h', 0xFFFFF69E,
                'm', 0xFFFFC834,
                's', 0xFFD68618
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                "...........kk...........",
                "..........khmk..........",
                ".........khwhmk.........",
                "....kkkkkhwhmmkkkkk.....",
                "...khhhhwhhhmmmmmmmk....",
                "....khhhhmmmmmmmmssk....",
                "....okhhmmmmmmmmssko....",
                "..oogGkhmmmmmmmsskGgoo..",
                ".ogGGdkhhmmkkmmsskdGGdo.",
                ".ogGddkhmkGddGksskdGddo.",
                "..ogGddkkGGddGGkkdGddo..",
                "...ooGGddddddddddGdoo...",
                ".....ooddddddddddoo.....",
                "........oooooooo........",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24Shadow(g, pal, 12.0, 17.8, 8.2, 2.2, SHAD);
    }

    private static PixelCanvas48 worldCranberry() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF183A24,
                'k', 0xFF4C0A1E,
                'g', 0xFF7CD056,
                'G', 0xFF3E843C,
                'd', 0xFF225430,
                'w', 0xFFFFE4EC,
                'r', 0xFFD42048,
                'R', 0xFF8C1230
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........oooooooo........",
                "......oogggGGgggoo......",
                "....oogGGkwrGGGddgoo....",
                "...ogGGkkkrRGGkwrGddo...",
                "..ogGkwrGkkGGkkrRGdddo..",
                "..oGGkrRGGkwrGGkkGdddo..",
                "..oGGGkkGGkrRGkwrGdddo..",
                ".oogGkwrGGkkGGkrRGdddoo.",
                ".ogGGkrRGGGGGGkkGGddddo.",
                "..oGGGkkGGGGGGGGGddddd..",
                "...ooGGddddddddddGGdoo..",
                ".....oodddddddddddoo....",
                "........ooooooooo.......",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24Shadow(g, pal, 12.0, 17.8, 8.2, 2.2, SHAD);
    }

    private static PixelCanvas48 worldPumpkin() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF562010,
                'k', 0xFF1D4224,
                'g', 0xFF94DC5C,
                'G', 0xFF4A923A,
                'd', 0xFF286430,
                'w', 0xFFFFECA6,
                'h', 0xFFFFB64A,
                'm', 0xFFEB7822,
                's', 0xFFBC4A16,
                'x', 0xFF842C12
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                "...........kkk..........",
                "..........kggGk.........",
                "......ooookGddkkooo.....",
                "....oohhhmkGGdkmhhhoo...",
                "...ohwhhmmskddsmhhmmso..",
                "..ohwhhmmshwhhhsmmmmsso.",
                ".koghhmmshwwhhhhsmmmskok",
                "kgGohmhmshwhhhhmmsmmkGgk",
                "kGdommmmshhhhhmmmsmmkdGk",
                ".kddosmmshmmmmmmmsmmkddk",
                "..kkkosdsmmssssmmssdkkk.",
                ".....oosdssssssssddoo...",
                ".......oooddddddooo.....",
                ".........oooooooo.......",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24Shadow(g, pal, 12.0, 17.8, 8.8, 2.3, SHAD);
    }

    private static PixelCanvas48 worldSweetGem() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF184226,
                'k', 0xFF4E0A38,
                'g', 0xFFA2EA62,
                'G', 0xFF48A842,
                'd', 0xFF266E36,
                'w', 0xFFFFFFFF,
                'p', 0xFFFFCCFA,
                'h', 0xFFFF76D2,
                'm', 0xFFDC2884,
                's', 0xFF94145C
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                ".........oooooo.........",
                ".......ooggGGggoo.......",
                "......oookkkkkkooo......",
                ".....kkppphhhmmsskk.....",
                "....kpwwpphhhmmmsssk....",
                "...okppphhphhmmmmssko...",
                "..ogkphhhppphmmmmssGgo..",
                ".ogGdkhhhphhmmmmsskdGdo.",
                ".ogGddkhhhhmmmmsskdGddo.",
                "..ogGddkhhmmmmsskdGddo..",
                "...ogGddkmmmmsskdGddo...",
                "....ooGGdkksskkdGdoo....",
                "......oodddkkdddoo......",
                "........oooooooo........",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24Shadow(g, pal, 12.0, 17.8, 8.2, 2.2, SHAD);
    }

    // ==================== 9 CRISP SEED PACKETS (24x24 -> 48x48) ====================

    private static PixelCanvas48 seedPacket(String kind, int bandColor) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF4A3624, // warm kraft paper sel-out
                'p', 0xFFFFF8E2, // bright top seal / frame cream
                'P', 0xFFECD8AC, // parchment body
                's', 0xFFC8AD7A, // folded side shadow
                'd', 0xFF9A7D50, // crimp tooth / frame border
                'b', bandColor,  // seasonal color header
                'w', 0xFFFFFFFF, // crisp highlight
                // Mini crop emblem colors
                'g', 0xFF8CE062,
                'G', 0xFF429E44,
                'l', 0xFF226836,
                'r', 0xFFFF6E78,
                'R', 0xFFE22C40,
                'c', 0xFFFFF8E8,
                'h', 0xFFF2EBD8, // warm curd highlight for cauliflower seed emblem
                'C', 0xFFD2C6AE,
                'y', 0xFFFFEC6E,
                'Y', 0xFFF2B628,
                'a', 0xFFFFA844,
                'A', 0xFFE66E1E,
                'm', 0xFFFF88DA,
                'M', 0xFFDC2884
        );
        // 10x10 inner botanical emblem (x=7..16, y=9..18) tailored distinctly for each of the 9 crops!
        String[] emblem;
        switch (kind) {
            case "kale":
                emblem = new String[]{
                        "....gg....",
                        "..ggGGgg..",
                        ".gGgGGgGg.",
                        ".gGGggGGg.",
                        "..lGggGl..",
                        "..lgGGgl..",
                        "...lGGl...",
                        "....gg....",
                        "....Gl....",
                        ".........."
                };
                break;
            case "strawberry":
                emblem = new String[]{
                        "....GG....",
                        "..ggGGgg..",
                        "..rrRRrr..",
                        ".rwyRRyRr.",
                        ".rRRRRRRr.",
                        "..RRyRRR..",
                        "..RRRyRR..",
                        "...RRRR...",
                        "....RR....",
                        ".........."
                };
                break;
            case "cauliflower":
                emblem = new String[]{
                        "..........",
                        "...cccc...",
                        "..cwwwwc..",
                        ".GcchhccG.",
                        ".GchCChCG.",
                        ".GGcCCcGG.",
                        "..GllllG..",
                        "...llll...",
                        "..........",
                        ".........."
                };
                break;
            case "hot_pepper":
                emblem = new String[]{
                        "......gg..",
                        ".....gGG..",
                        "....grrG..",
                        "....rRR...",
                        "...rwRR...",
                        "...rRR....",
                        "..rRR.....",
                        ".rRR......",
                        ".RR.......",
                        ".........."
                };
                break;
            case "corn":
                emblem = new String[]{
                        "....yy....",
                        "...ywYy...",
                        "...yYyY...",
                        "..GyYyYG..",
                        "..GyYyYG..",
                        "..GGyYGG..",
                        "..lGGGGg..",
                        "...lGGg...",
                        "....ll....",
                        ".........."
                };
                break;
            case "starfruit":
                emblem = new String[]{
                        "....yy....",
                        "....yY....",
                        ".yyywYyyy.",
                        "..yyYYYY..",
                        "...yYYY...",
                        "..yyYYyy..",
                        "..yY..Yy..",
                        ".yY....Yy.",
                        "..........",
                        ".........."
                };
                break;
            case "cranberry":
                emblem = new String[]{
                        "..........",
                        ".gg..gg...",
                        "..lGGlG...",
                        "..rr..rr..",
                        ".rRrr.rRr.",
                        ".RRRR.RRR.",
                        "...rrRr...",
                        "...RRRR...",
                        "....RR....",
                        ".........."
                };
                break;
            case "pumpkin":
                emblem = new String[]{
                        "....GG....",
                        "....Gl....",
                        "..aaAAaa..",
                        ".aAaAAaAa.",
                        ".aAaAAaAa.",
                        ".aAaAAaAa.",
                        ".AAAaaAAA.",
                        "..AAAAAA..",
                        "..........",
                        ".........."
                };
                break;
            default: // sweet_gem
                emblem = new String[]{
                        "....GG....",
                        "..ggGGgg..",
                        "..mmMMmm..",
                        ".mwmMMMmm.",
                        ".mmMMMMMm.",
                        "..mMMMMm..",
                        "...mMMm...",
                        "....MM....",
                        "..........",
                        ".........."
                };
                break;
        }

        String[] g = new String[24];
        g[0]  = "........................";
        g[1]  = "........................";
        g[2]  = "....oooooooooooooooo....";
        g[3]  = "...opdpdpdpdpdpdpdpso...";
        g[4]  = "...opppppppppppppppso...";
        g[5]  = "...oddddddddddddddddo...";
        g[6]  = "...oPbbbbbbbbbbbbbbso...";
        g[7]  = "...oPbbbbbbbbbbbbbbso...";
        g[8]  = "...oPddddddddddddddso...";
        for (int i = 0; i < 10; i++) {
            g[9 + i] = "...oPd" + emblem[i].replace('.', 'p') + "dso...";
        }
        g[19] = "...oPddddddddddddddso...";
        g[20] = "...oPPPPPPPPPPPPPPssso..".substring(0, 24);
        g[20] = "...oPPPPPPPPPPPPPPPso...";
        g[21] = "...osssssssssssssssso...";
        g[22] = "....oooooooooooooooo....";
        g[23] = "........................";
        return PixelGrid.from24(g, pal);
    }

    // ==================== ARTISAN DRINKS & TREE RESINS (24x24 -> 48x48) ====================

    private static PixelCanvas48 wineBottle(int hi, int mid, int sha, int out) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', out,
                'c', 0xFFE4BA82, // cork
                'C', 0xFFB07C48,
                'g', 0xFFFFE67A, // gold neck foil
                'G', 0xFFD28E20,
                'w', 0xFFFFFFFF,
                'h', hi,
                'm', mid,
                's', sha,
                'p', 0xFFFFF8E2, // cream label
                'P', 0xFFD6C094
        );
        String[] g = {
                "........................",
                "..........oooo..........",
                ".........occCco.........",
                ".........oCCCCo.........",
                ".........ogggGo.........",
                ".........oggGGo.........",
                ".........ogGGGo.........",
                "........oohhhmmo........",
                ".......oohwhmmmoo.......",
                "......oohwhmmmmsoo......",
                "......ohwhmmmmmsso......",
                "......ohhhmmmmmsso......",
                "......owpppppppPso......",
                "......owpGGGGGpPso......",
                "......owpppmmppPso......",
                "......owpppmmppPso......",
                "......owpPPPPPpPso......",
                "......owpppppppPso......",
                "......ohhhmmmmmsso......",
                "......ommmmmmmmsso......",
                ".......osssssssso.......",
                "........oooooooo........",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 juiceCarafe(int hi, int mid, int sha, int out) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', out,
                'c', 0xFFE4BA82, // cork
                'C', 0xFFB07C48,
                'k', 0xFF8C522E, // neck twine
                'g', 0xFFD8F0FF, // glass neck
                'G', 0xFF9AC0DC,
                'w', 0xFFFFFFFF,
                'h', hi,
                'm', mid,
                's', sha,
                'p', 0xFFFFF8E4,
                'P', 0xFFD6C094
        );
        String[] g = {
                "........................",
                "........................",
                ".........oooooo.........",
                "........occccCCo........",
                "........ogggggGo........",
                "........okkkkkko........",
                "........oghhmmGo........",
                "......oohwhhhmmsoo......",
                ".....ohwwhhhhmmmsso.....",
                "....ohwhhhhhmmmmmsso....",
                "....ohhhhhmmmmmmmsso....",
                "....ohhppppppppPPmso....",
                "....ohhpPPmmmPPpPmso....",
                "....ohhpPmmhmmPpPmso....",
                "....ohhpPPmmmPPpPmso....",
                "....ohhppppppppPPmso....",
                "....ohhhmmmmmmmmmsso....",
                ".....ommmmmmmmmmssso....",
                "......ommmmmmmmssso.....",
                ".......oosssssssso......",
                ".........ooooooo........",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 forestAle() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF3E2016,
                'w', 0xFFFFFFFF, // foam highlight
                'f', 0xFFFFF5D4, // creamy foam
                'F', 0xFFDFCFA6, // foam shadow
                'h', 0xFFE6AC6A, // oak stave highlight
                'm', 0xFFBC763A, // oak stave mid
                's', 0xFF844624, // oak stave shade
                'i', 0xFFD4E0EE, // iron hoop highlight
                'I', 0xFF72829A  // iron hoop dark
        );
        String[] g = {
                "........................",
                "........................",
                "........oooooo..........",
                "......oowwffffoo........",
                "....oowwfffffffFoo......",
                "....owfffffffffFFo......",
                "....oFFfffffFFFFFo......",
                "....ohhwfmmmfmmsho......",
                "....oiiwfIIIfIIIdoooo...",
                "....ohhwfmmmhmmshohmo...",
                "....ohhmfmmmhmmsho.omo..",
                "....ohhmFmmmhmmsho.omo..",
                "....ohhmmmmmhmmsho.omo..",
                "....ohhmmmmmhmmsho.oso..",
                "....ohhmmmmmhmmsho.oso..",
                "....ohhmmmmmhmmshoomso..",
                "....oiiiiiiiiIIIdoooo...",
                "....ohhmmmmmhmmsho......",
                "....osssssssssssso......",
                ".....oooooooooooo.......",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        pal.put('d', 0xFF4A546C);
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 resinJar(boolean oak) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', oak ? 0xFF56280E : 0xFF142C32,
                'c', 0xFFE4BA82,
                'C', 0xFFB07C48,
                'g', 0xFFD8F0FF,
                'w', 0xFFFFFFFF,
                'h', oak ? 0xFFFFEC84 : 0xFF9EE4DC,
                'm', oak ? 0xFFE69624 : 0xFF42968E,
                's', oak ? 0xFFA45214 : 0xFF245A5C,
                'p', 0xFFFFF8E4,
                'P', 0xFFD2BA8E,
                'l', 0xFF66C24A, // leaf / pine emblem
                'L', 0xFF2B6E34,
                'b', 0xFF8C522E  // pine trunk
        );
        String[] oakG = {
                "........................",
                "........................",
                "........oooooooo........",
                ".......occccccCCo.......",
                ".......oggggggggo.......",
                "........oohhhhoo........",
                "......oohwhhhhmmho......",
                ".....ohwwhhhhmmmsmo.....",
                "....ohwhhhhhmmmmhsmo....",
                "....ohhhppppppPPmsmo....",
                "....ohhppplllppPmhmo....",
                "....ohhppllLllpPmsso....",
                "....ohhpplLLllpPmsso....",
                "....ohhppppLpppPmsso....",
                "....ohhhppppppPPmsso....",
                "....ohhhmmmmmmmmmsso....",
                ".....ommmmmmmmmmssso....",
                "......ommmmmmmmssso.....",
                ".......oosssssssso......",
                ".........ooooooo........",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] pineG = {
                "........................",
                "........................",
                "........oooooooo........",
                ".......occccccCCo.......",
                ".......oggggggggo.......",
                "........oohhhhoo........",
                "......oohwhhhhmmho......",
                ".....ohwwhhhhmmmsmo.....",
                "....ohwhhhhhmmmmhsmo....",
                "....ohhhppppppPPmsmo....",
                "....ohhpppplpppPmhmo....",
                "....ohhppplLlppPmsso....",
                "....ohhpplLLLlPPmsso....",
                "....ohhppppbpPPpmsso....",
                "....ohhhppppppPPmsso....",
                "....ohhhmmmmmmmmmsso....",
                ".....ommmmmmmmmmssso....",
                "......ommmmmmmmssso.....",
                ".......oosssssssso......",
                ".........ooooooo........",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(oak ? oakG : pineG, pal);
    }

    // ==================== PILLAR 2 MACHINES, STALL & CROW (24x24 -> 48x48) ====================

    private static PixelCanvas48 keg(boolean grounded) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF3E2016,
                'h', 0xFFE8B26E, // sunlit oak stave
                'm', 0xFFBC763A, // oak stave mid
                's', 0xFF844624, // oak stave shadow
                'd', 0xFF5A2A1A, // recessed lid shadow
                'i', 0xFFD6E2F0, // iron band highlight
                'I', 0xFF72829A, // iron band dark
                'g', 0xFFFFE67A, // brass spigot highlight
                'G', 0xFFC6801C  // brass spigot dark
        );
        String[] g = {
                "........................",
                "........................",
                ".......oooooooooo.......",
                ".....oohhhddddmmmoo.....",
                "....ohhhddddddddmmso....",
                "....ohhhhmmmmmmmmssso...",
                "...oiiiiiiiiiiiiiIIIdo..",
                "...oIiiiiiiiiiiiiIIIdo..",
                "...ohhmshhhmshhhmsssho..",
                "...ohhmshhhmshhhmsssho..",
                "...ohhmshhoggohhmsssho..",
                "...ohhmshogGGgohmsssho..",
                "...ohhmshhooGgohmsssho..",
                "...ohhmshhhoGgohmsssho..",
                "...ohhmshhhoooohmsssho..",
                "...oiiiiiiiiiiiiiIIIdo..",
                "...oIiiiiiiiiiiiiIIIdo..",
                "....ohhmshhhmshhhmsso...",
                "....ossssssssssssssso...",
                ".....ooooooooooooooo....",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return grounded
                ? PixelGrid.from24Shadow(g, pal, 12.0, 19.6, 8.2, 2.0, SHAD)
                : PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 tapper(boolean worldMount, boolean ready) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF3E2216,
                'b', 0xFF9C5E36, // bark mount edge
                'B', 0xFF663620,
                'g', 0xFFFFEA7C, // brass spile highlight
                'G', 0xFFD28A1E, // brass spile mid
                'y', ready ? 0xFFFFF494 : 0xFFE8A428, // golden resin drop / sap
                'Y', ready ? 0xFFF2BE2E : 0xFFB06218,
                'w', 0xFFFFFFFF, // sparkle
                'i', 0xFFDCE8F6, // steel hanger & hoops
                'I', 0xFF7888A0,
                'h', 0xFFE6B06E, // cedar sap bucket
                'm', 0xFFBA763A,
                's', 0xFF824424
        );
        String[] icon = {
                "........................",
                "........................",
                "........................",
                "...oooo.................",
                "..obBBbo................",
                "..obBBboooooooo.........",
                "..obBBbgggggGGGo........",
                "..obBBbGGGGGgGGGo.......",
                "..obBBboooiiooGyo.......",
                "..obBBbo..oi..oyo.......",
                "...oooo..oiiiioyo.......",
                "........oi....iio.......",
                ".......oohyyyyyhoo......",
                ".......ohhyYYYYyho......",
                ".......ohhhmmmmmsso.....",
                ".......oiiiiiiiiiIo.....",
                ".......ohhhmmmmmsso.....",
                "........ohhhmmmmsso.....",
                "........oiiiiiiiiIo.....",
                "........ohhhmmmmsso.....",
                ".........ossssssso......",
                "..........ooooooo.......",
                "........................",
                "........................"
        };
        String[] world = {
                "........................",
                "........................",
                "........................",
                "..................y.....",
                ".................ywy....",
                ".......oooooooo...y.....",
                "......ogggggGGGo........",
                "......oGGGGGgGGGo.......",
                ".......oooiiooGyo.......",
                "..........oi..oyo.......",
                ".........oiiiioyo.......",
                "........oi....iio.......",
                ".......oohyyyyyhoo......",
                ".......ohhyYYYYyho......",
                ".......ohhhmmmmmsso.....",
                ".......oiiiiiiiiiIo.....",
                ".......ohhhmmmmmsso.....",
                "........ohhhmmmmsso.....",
                "........oiiiiiiiiIo.....",
                "........ohhhmmmmsso.....",
                ".........ossssssso......",
                "..........ooooooo.......",
                "........................",
                "........................"
        };
        if (!ready && worldMount) {
            world[3] = "........................";
            world[4] = "........................";
            world[5] = ".......oooooooo.........";
        }
        return PixelGrid.from24(worldMount ? world : icon, pal);
    }

    private static PixelCanvas48 seedMaker(boolean grounded) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF321E18,
                'h', 0xFFEBBA74, // funnel wood highlight
                'm', 0xFFB87038, // timber cabinet mid
                's', 0xFF7D4024, // cabinet shade
                'd', 0xFF4C221A, // recessed hopper dark
                'i', 0xFFD8E4F2, // steel corner iron & gear
                'I', 0xFF7A8BA4,
                'y', 0xFFFFE66E, // golden seeds in hopper
                'k', 0xFF221C2C, // dispenser shadow
                'p', 0xFFFFF8E2, // seed packet dispensed
                'g', 0xFF56B846, // seed packet sprout
                'b', 0xFFA45A2E  // wooden crank handle
        );
        String[] g = {
                "........................",
                "........................",
                "....oooooooooooooooo....",
                "...ohdddydddydddyddho...",
                "...ohddddddddddddddho...",
                "....ohhhmmmmmmmmssho....",
                ".....ohhhmmmmmmssho.....",
                "......oooooooooooo......",
                ".....oiiiiiiiiiiiiIo.oo.",
                ".....oihhhmmmmmmmsIoobbo",
                ".....oihmkkkkkkkmmIoobbo",
                ".....oihmkppggppkmIoiIbo",
                ".....oihmkppGGppkmIoIIio",
                ".....oihmkppggppkmIoiIIo",
                ".....oihmkppppppkmIo.oo.",
                ".....oihmkkkkkkkkmIo....",
                ".....oihhhmmmmmmmsIo....",
                ".....oiiiiiiiiiiiiIo....",
                ".....ooddddddddddddo....",
                "......oIo.......oIo.....",
                "......ooo.......ooo.....",
                "........................",
                "........................",
                "........................"
        };
        pal.put('G', 0xFF9CE45E);
        return grounded
                ? PixelGrid.from24Shadow(g, pal, 12.0, 20.6, 8.2, 2.0, SHAD)
                : PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 ranchSeedStall() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF361F18,
                'g', 0xFF66C24E, // green awning stripe
                'G', 0xFF347C38, // awning shadow
                'w', 0xFFFFF8E4, // cream awning stripe & seed packets
                'W', 0xFFDCCCAE, // cream awning shade
                'h', 0xFFEBBA74, // counter top wood
                'm', 0xFFC07A3E, // stall body wood
                's', 0xFF844624, // timber post / shade
                'd', 0xFF4A261A, // interior shadow
                'r', 0xFFE6384A, // berry / red seed pack
                'y', 0xFFFFDF52, // hay bale / gold seed pack
                'a', 0xFFEB7C24, // pumpkin in crate
                'k', 0xFF281C28
        );
        String[] g = {
                "........................",
                "........................",
                "...oooooooooooooooooo...",
                "..oggwwwggwwwggwwwggwo..",
                "..oggwwwggwwwggwwwggwo..",
                ".oggwwwggwwwggwwwggwwgo.",
                ".oGGWWWGGWWWGGWWWGGWWGo.",
                ".oGGWWWGGWWWGGWWWGGWWGo.",
                "..oooooooooooooooooooo..",
                "...osddwrdwydwadwgdso...",
                "...osddwwwdwwwdwwwdso...",
                "...osddddddddddddddso...",
                "..ohhhhhhhhhhhhhhhhhho..",
                "..ommmmmmmmmmmmmmmmmso..",
                "...osmmmmmmmmmmmmmmso...",
                "...osyyyyymsdaaraadso...",
                "...osyryrymsdmmmmmmsso..",
                "...osyyyyymsdsssssssso..",
                "...osmmmmmmmmmmmmmmso...",
                "...ossssoooooooosssso...",
                "....oooo........oooo....",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24Shadow(g, pal, 12.0, 20.6, 9.6, 2.2, SHAD);
    }

    private static PixelCanvas48 crow(int frame) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF141522,
                'h', 0xFF7B87B0, // iridescent slate feather highlight
                'm', 0xFF424866, // crow plumage mid
                's', 0xFF262A40, // crow shadow
                'b', 0xFFB8C2D2, // crisp grey crow beak highlight
                'B', 0xFF6E778C, // beak shade
                'y', 0xFFFFDF52, // bright golden crow eye
                'w', 0xFFFFFFFF  // eye glint
        );
        String[] up = {
                "........................",
                "........................",
                ".........oo.oo..........",
                "........ohmohmo.........",
                "........ohmhhmo.........",
                ".........ohmmhmo........",
                ".........ohmhmhmo.......",
                "..........ohmmmhmo......",
                ".....oooo..ohmmmmo......",
                "....ohmmmo.ohmmmmo......",
                "..oohwymmmoohmmmmo..oo..",
                ".obbBmmmmmmhmmmmmoohmo..",
                "..oBBoommmmmmmmmmohmmo..",
                ".......ohmmmmmmmmmmso...",
                "........osmmmmmmmssso...",
                ".........oosssssssooo...",
                "...........ooooooo......",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] down = {
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                ".....oooo...............",
                "....ohmmmo..............",
                "..oohwymmmoooooooo..oo..",
                ".obbBmmmmmmhmmmmmoohmo..",
                "..oBBoommmmmmmmmmohmmo..",
                ".......ohmmmmmmmmmmso...",
                "........ohmmmmmmmmsso...",
                "........ohmmmhmmssso....",
                ".........ohmmhmmsoo.....",
                ".........ohmmhhmo.......",
                "..........ohmhmmo.......",
                "..........ohmohmo.......",
                "...........oo.oo........",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(frame == 1 ? down : up, pal);
    }

    // ==================== NATIVE 144x144 GIANT CROPS (48x48 -> 3x NEAREST, UN-OUTLINED SHADOW!) ====================

    private static BufferedImage giantCrop144(int kind) {
        // Build cleanly on a 48x48 PixelCanvas48 with colored sel-out + UN-OUTLINED meadow shadow -> 3x = 144x144!
        PixelCanvas48 sprite = PixelCanvas48.create();
        int[] KALE_LEAF = {0xFFC2F5A8, 0xFF6CD06E, 0xFF2B9158, 0xFF176046, 0xFF0E3A32};
        int[] CAULI     = {0xFFFFFFFF, 0xFFFFF8E8, 0xFFE8DEC6, 0xFFC4B69C, 0xFF8E806A};
        int[] MELON     = {0xFFFFFEE0, 0xFFFFF084, 0xFFF8C62E, 0xFFD48818, 0xFF8C4B12};
        int[] PUMPKIN   = {0xFFFFE4A8, 0xFFFFB254, 0xFFEB7622, 0xFFB84816, 0xFF722512};
        int LEAF_OUT    = 0xFF183D24;
        int WARM_OUT    = 0xFF522412;
        int CREAM_OUT   = 0xFF5A5044;

        if (kind == 0) {
            // GIANT CAULIFLOWER
            PixelCanvas48 leaves = PixelCanvas48.create();
            leaves.shadePoly(new int[]{3, 14, 21, 7}, new int[]{28, 13, 27, 40}, KALE_LEAF, -0.7, -0.6, false);
            leaves.shadePoly(new int[]{45, 34, 27, 41}, new int[]{28, 13, 27, 40}, KALE_LEAF, -0.7, -0.6, false);
            leaves.shadeEllipsoid(24, 37, 18.0, 7.5, KALE_LEAF, false);
            leaves.outline4(LEAF_OUT);
            sprite.blit(leaves);

            PixelCanvas48 head = PixelCanvas48.create();
            head.shadeEllipsoid(24, 24, 15.0, 13.0, CAULI, false);
            head.shadeEllipsoid(16, 17, 7.5, 6.5, CAULI, false);
            head.shadeEllipsoid(32, 17, 7.5, 6.5, CAULI, false);
            head.shadeEllipsoid(24, 13, 8.2, 6.4, CAULI, false);
            head.shadeEllipsoid(17, 29, 7.0, 5.8, CAULI, false);
            head.shadeEllipsoid(31, 29, 7.0, 5.8, CAULI, false);
            head.fillEllipse(19, 13, 3.0, 2.0, CAULI[0]);
            head.set(22, 22, CAULI[3]);
            head.set(27, 23, CAULI[3]);
            head.outline4(CREAM_OUT);
            sprite.blit(head);

            PixelCanvas48 frontL = PixelCanvas48.create();
            frontL.shadePoly(new int[]{4, 14, 23, 19, 8}, new int[]{29, 32, 39, 43, 40}, PixelCanvas48.LEAF, -0.6, -0.7, false);
            frontL.shadePoly(new int[]{44, 34, 25, 29, 40}, new int[]{29, 32, 39, 43, 40}, KALE_LEAF, -0.6, -0.7, false);
            frontL.outline4(LEAF_OUT);
            sprite.blit(frontL);
        } else if (kind == 1) {
            // GIANT GOLDEN MELON
            PixelCanvas48 vine = PixelCanvas48.create();
            vine.shadeEllipsoid(8, 35, 8.0, 5.4, PixelCanvas48.LEAF, false);
            vine.shadeEllipsoid(40, 35, 8.0, 5.4, PixelCanvas48.LEAF, false);
            vine.shadeEllipsoid(15, 13, 6.5, 4.0, PixelCanvas48.LEAF, false);
            vine.shadeEllipsoid(33, 13, 6.5, 4.0, PixelCanvas48.LEAF, false);
            vine.outline4(LEAF_OUT);
            sprite.blit(vine);

            PixelCanvas48 melon = PixelCanvas48.create();
            melon.shadeEllipsoid(24, 26, 16.5, 14.5, MELON, false);
            for (int y = 14; y <= 38; y++) {
                double dy = (y - 26.0) / 14.5;
                double cv = Math.sqrt(Math.max(0.0, 1.0 - dy * dy));
                for (double frac : new double[]{0.34, 0.68}) {
                    int xL = (int) Math.round(24 - cv * 15.5 * frac);
                    int xR = (int) Math.round(24 + cv * 15.5 * frac);
                    melon.set(xL, y, MELON[3]);
                    melon.set(xL + 1, y, MELON[1]);
                    melon.set(xR, y, MELON[3]);
                    melon.set(xR - 1, y, MELON[1]);
                }
            }
            melon.fillEllipse(18, 19, 4.0, 2.5, MELON[0]);
            melon.set(16, 18, PixelCanvas48.WHITE);
            melon.fillRect(22, 8, 4, 5, PixelCanvas48.LEAF[2]);
            melon.fillRect(25, 6, 4, 3, PixelCanvas48.LEAF[1]);
            melon.outline4(WARM_OUT);
            sprite.blit(melon);
        } else {
            // GIANT HARVEST PUMPKIN
            PixelCanvas48 vine = PixelCanvas48.create();
            vine.shadeEllipsoid(7, 36, 7.6, 5.2, PixelCanvas48.LEAF, false);
            vine.shadeEllipsoid(41, 36, 7.6, 5.2, PixelCanvas48.LEAF, false);
            vine.quadCurve(26, 13, 35, 9, 38, 15, 1.0, PixelCanvas48.LEAF[2]);
            vine.outline4(LEAF_OUT);
            sprite.blit(vine);

            PixelCanvas48 pump = PixelCanvas48.create();
            pump.shadeEllipsoid(11, 28, 8.8, 12.6, PUMPKIN, false);
            pump.shadeEllipsoid(37, 28, 8.8, 12.6, PUMPKIN, false);
            pump.shadeEllipsoid(17, 28, 9.4, 13.8, PUMPKIN, false);
            pump.shadeEllipsoid(31, 28, 9.4, 13.8, PUMPKIN, false);
            pump.shadeEllipsoid(24, 28, 9.2, 14.4, PUMPKIN, false);
            for (int y = 15; y <= 40; y++) {
                double dy = (y - 28.0) / 14.0;
                double cv = Math.sqrt(Math.max(0.0, 1.0 - dy * dy));
                pump.set((int) Math.round(24 - cv * 7.5), y, PUMPKIN[4]);
                pump.set((int) Math.round(24 + cv * 7.5), y, PUMPKIN[4]);
            }
            pump.fillEllipse(19, 21, 3.4, 2.2, PUMPKIN[0]);
            pump.set(18, 20, PixelCanvas48.WHITE);
            pump.fillRect(22, 7, 4, 8, PixelCanvas48.LEAF[2]);
            pump.fillRect(25, 6, 4, 3, PixelCanvas48.LEAF[1]);
            pump.outline4(WARM_OUT);
            sprite.blit(pump);
        }

        sprite.sparkle(7, 9, 2, MELON[0]);
        sprite.sparkle(41, 9, 2, MELON[0]);

        // Composite onto a soft UN-OUTLINED ground shadow!
        PixelCanvas48 composed = PixelGrid.withSoftShadow48(sprite, 24.0, 41.0, 21.0, 5.2);
        BufferedImage low = composed.toImage();
        BufferedImage out = new BufferedImage(144, 144, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.drawImage(low, 0, 0, 144, 144, null);
        g.dispose();
        return out;
    }
}
