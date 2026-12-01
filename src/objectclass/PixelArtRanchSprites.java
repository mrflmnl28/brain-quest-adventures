package objectclass;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Map;

/**
 * Hand-crafted native 24x24 pixel-art sprites (scaled 2x nearest-neighbor -> 48x48)
 * and native 48x48 -> 96x96 Coop & Barn buildings for Pillar 3.
 *
 * Uses Stardew-style colored selective outlines (sel-out), expressive 2px eyes with catchlights,
 * cohesive tucked anatomy, and soft UN-OUTLINED ground shadows!
 */
final class PixelArtRanchSprites {
    private static final int SHAD = 0x54182210;

    private PixelArtRanchSprites() {}

    static PixelCanvas48 render(String key) {
        if (key == null) return null;
        switch (key) {
            case "egg_white":    return eggWhite();
            case "egg_large":    return eggLargeBrown();
            case "milk_bottle":  return milkBottle();
            case "milk_large":   return milkJugLarge();
            case "mayonnaise":   return mayoJar();
            case "cheese":       return cheeseWedge();
            case "hay_bundle":   return hayBundle();
            case "milk_pail":    return milkPail();
            case "mayo_machine": return mayoMachine(false);
            case "cheese_press": return cheesePress(false);
            case "pet_dog_icon": return petDog(2);
            case "pet_cat_icon": return petCat(2);
            case "chicken_icon":       return chicken(false, 0);
            case "chicken_brown_icon": return chicken(true, 0);
            case "cow_icon":           return cow(false, 0);
            case "cow_brown_icon":     return cow(true, 0);
            case "coop_icon":          return miniCoop();
            case "barn_icon":          return miniBarn();
            default: return null;
        }
    }

    static BufferedImage renderWorld(String key) {
        if (key == null) return null;
        switch (key) {
            case "chicken_white_1":    return chicken(false, 0).toImage();
            case "chicken_white_2":    return chicken(false, 1).toImage();
            case "chicken_brown_1":    return chicken(true, 0).toImage();
            case "chicken_brown_2":    return chicken(true, 1).toImage();
            case "cow_white_1":        return cow(false, 0).toImage();
            case "cow_white_2":        return cow(false, 1).toImage();
            case "cow_brown_1":        return cow(true, 0).toImage();
            case "cow_brown_2":        return cow(true, 1).toImage();
            case "pet_dog_1":          return petDog(0).toImage();
            case "pet_dog_2":          return petDog(1).toImage();
            case "pet_dog_sit":        return petDog(2).toImage();
            case "pet_cat_1":          return petCat(0).toImage();
            case "pet_cat_2":          return petCat(1).toImage();
            case "pet_cat_sit":        return petCat(2).toImage();
            case "pet_bowl_dry":       return petBowl(false).toImage();
            case "pet_bowl_wet":       return petBowl(true).toImage();
            case "mayo_machine_world": return mayoMachine(true).toImage();
            case "cheese_press_world": return cheesePress(true).toImage();
            case "coop_96":            return building96(true);
            case "barn_96":            return building96(false);
            case "vfx_heart_48":       return heartBadge().toImage();
            default: return null;
        }
    }

    // ==================== FARM ANIMALS (24x24 -> 48x48, UN-OUTLINED SHADOW!) ====================

    private static PixelCanvas48 chicken(boolean brown, int frame) {
        Map<Character, Integer> pal = brown
                ? PixelGrid.pal(
                        'o', 0xFF422216, // dark warm umber sel-out
                        'h', 0xFFF7D4A8, // highlight warm feather
                        'm', 0xFFD99860, // mid golden-brown feather
                        's', 0xFFA46336, // shadow chestnut
                        'd', 0xFF703E22, // deep wing/belly shadow
                        'r', 0xFFE33A3A, // bright red comb/wattle
                        'R', 0xFF9C1C28, // dark red comb shade
                        'y', 0xFFFFCA42, // bright beak/feet
                        'Y', 0xFFC8781C, // dark beak/feet
                        'e', 0xFF1A1624, // crisp dark eye
                        'w', 0xFFFFFDF6  // eye glint
                )
                : PixelGrid.pal(
                        'o', 0xFF3E465C, // cool slate sel-out (NEVER harsh black!)
                        'h', 0xFFFFFFFF, // snow highlight
                        'm', 0xFFF4F1EA, // warm cream-white body
                        's', 0xFFD2CEC8, // soft cool wing shadow
                        'd', 0xFFA09CA6, // deeper belly shadow
                        'r', 0xFFE6383E, // crimson comb/wattle
                        'R', 0xFF9C1A28, // comb shadow
                        'y', 0xFFFFC840, // golden beak/feet
                        'Y', 0xFFC9781C, // shaded feet
                        'e', 0xFF1A1624, // crisp dark eye
                        'w', 0xFFFFFDF6  // eye glint
                );

        String[] f0 = {
                "........................",
                "........................",
                "........................",
                ".......oo.o.............",
                "......orroro............",
                "......oRRRRo............",
                ".....oohhhmoo...........",
                "....oohwehmmo......oo...",
                "...oyyhhmmmoo.....ohho..",
                "...oYYohmmooo....ohhmo..",
                "....oormmhmmmoooohhmso..",
                ".....orhhmmhhhhmmmsso...",
                ".....oohmmhssssmmsdo....",
                "......ohmmssddssmsdo....",
                "......ohmmsddddmmso.....",
                ".......ommmssssmdo......",
                "........oddddddoo.......",
                ".........oYooYo.........",
                ".........oy..oy.........",
                "........oYYo.oYYo.......",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] f1 = {
                "........................",
                "........................",
                ".......oo.o.............",
                "......orroro............",
                "......oRRRRo............",
                ".....oohhhmoo...........",
                "....oohwehmmo.......oo..",
                "...oyyhhmmmoo......ohho.",
                "...oYYohmmooo.....ohhmo.",
                "....oormmhmmmoooohhmso..",
                ".....orhhmmhhhhmmmsso...",
                ".....oohmmhssssmmsdo....",
                "......ohmmssddssmsdo....",
                "......ohmmsddddmmso.....",
                ".......ommmssssmdo......",
                "........oddddddoo.......",
                "........oYo..oYo........",
                ".......oy.....oy........",
                "......oYYo....oYYo......",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24Shadow(frame == 1 ? f1 : f0, pal, 12.0, 19.5, 6.5, 2.2, SHAD);
    }

    private static PixelCanvas48 cow(boolean brown, int frame) {
        Map<Character, Integer> pal = brown
                ? PixelGrid.pal(
                        'o', 0xFF3E2216, // rich umber sel-out
                        'h', 0xFFF2C698, // warm sunlit tan
                        'm', 0xFFC88854, // mid Jersey brown
                        's', 0xFF945832, // shaded flank
                        'd', 0xFF663820, // deep belly/far leg
                        'p', 0xFFFFF4DE, // cream patches & horns
                        'P', 0xFFD9C4A0, // shaded patch/horn
                        'n', 0xFFFFC4CE, // soft pink muzzle/udder
                        'N', 0xFFDF8EA0, // muzzle shadow
                        'x', 0xFF7A384A, // cute nostrils
                        'k', 0xFF2E2630, // hooves
                        'e', 0xFF1A1624, // eye pupil
                        'w', 0xFFFFFFFF  // eye sparkle
                )
                : PixelGrid.pal(
                        'o', 0xFF363D4E, // slate-ink sel-out
                        'h', 0xFFFFFFFF, // crisp white highlight
                        'm', 0xFFECEAE6, // dairy white midtone
                        's', 0xFFC8C6CC, // shaded white
                        'd', 0xFF9294A2, // far leg & underbelly
                        'p', 0xFF424656, // Holstein charcoal spot
                        'P', 0xFF282B38, // deep spot shade
                        'c', 0xFFFFF0C8, // ivory horn highlight
                        'C', 0xFFD4B888, // horn shade
                        'n', 0xFFFFC4CE, // rosy muzzle & udder
                        'N', 0xFFDF8EA0, // shaded muzzle
                        'x', 0xFF7A384A, // nostrils
                        'k', 0xFF262632, // dark hooves
                        'e', 0xFF1A1624, // dark eye
                        'w', 0xFFFFFFFF  // eye glint
                );
        // Ensure horn key 'c'/'C' exists in brown palette too
        if (brown) {
            pal.put('c', 0xFFFFF2CE);
            pal.put('C', 0xFFD4BA8A);
        }

        String[] f0 = {
                "........................",
                "........................",
                "........................",
                "....oo....oo............",
                "...ocCo..oCco...........",
                "..oohhhmhhmhoo..........",
                ".oomhhhhhhhmmooooooooo..",
                ".ooohwehhwehmhhhhhppmmo.",
                "...ohhmhhmhmhhmmhppPmmmo",
                "..oonnnnnnnhmmmmmppmmsoo",
                "..onxnnnxxnmmmssmmmsso.o",
                "..oNNnnnnNNmmssppmsso..o",
                "...ooooooooossppPssdo..o",
                "......ooommssssssddo..op",
                "......odommddnndddoo..oP",
                "......odommddNNddoo....o",
                "......odomo..omdomo.....",
                "......okomo..oddomo.....",
                "......oooko..ok.oko.....",
                "........ooo..oo.ooo.....",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] f1 = {
                "........................",
                "........................",
                "....oo....oo............",
                "...ocCo..oCco...........",
                "..oohhhmhhmhoo..........",
                ".oomhhhhhhhmmooooooooo..",
                ".ooohwehhwehmhhhhhppmmo.",
                "...ohhmhhmhmhhmmhppPmmmo",
                "..oonnnnnnnhmmmmmppmmsoo",
                "..onxnnnxxnmmmssmmmsso.o",
                "..oNNnnnnNNmmssppmsso..o",
                "...ooooooooossppPssdo..o",
                "......ooommssssssddo..op",
                "......odommddnndddoo..oP",
                "......odommddNNddoo....o",
                ".....od.omo..omd.omo....",
                ".....ok.omo..odd.omo....",
                ".....oo.oko..ok..oko....",
                "........ooo..oo..ooo....",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24Shadow(frame == 1 ? f1 : f0, pal, 12.5, 19.5, 9.5, 2.5, SHAD);
    }

    // ==================== LOYAL PETS: GOLDEN DOG & ORANGE TABBY CAT (24x24 -> 48x48) ====================

    private static PixelCanvas48 petDog(int mode) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF422416, // warm brown sel-out
                'h', 0xFFFFEBA8, // bright golden highlight
                'm', 0xFFF0BE5E, // warm golden coat
                's', 0xFFC98A36, // shaded gold
                'd', 0xFF8C5222, // floppy ear & far legs
                'D', 0xFF633618, // deep ear shadow
                'c', 0xFFFFF7E0, // soft cream muzzle/chest/paws
                'C', 0xFFDFCFA8, // cream shadow
                'r', 0xFFE33A3E, // red collar
                'R', 0xFF9C1E28, // collar shadow
                'g', 0xFFFFDF58, // brass collar tag
                'n', 0xFF241B26, // nose
                't', 0xFFFF829C, // happy pink tongue
                'e', 0xFF1A1624, // eye
                'w', 0xFFFFFFFF  // eye glint
        );

        String[] walk0 = {
                "........................",
                "........................",
                "........................",
                "..................oo....",
                ".....ooooo.......ohho...",
                "....ohhhhhmo.....ohmo...",
                "...ohwehhmmdo....omso...",
                "..oohhhhhmddo...omsso...",
                ".onchhhhmddmoooohmsso...",
                ".occchhmmdmhhhhhmmso....",
                "..oooommrrrmhhhhmmso....",
                ".....oomrgmmmmssmsso....",
                "......ooommsssssdo......",
                "......oddmssssdddo......",
                "......oddmssddomdo......",
                "......odomo..odomo......",
                "......ocomo..odomo......",
                "......oooco..ococo......",
                "........ooo..ooooo......",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] walk1 = {
                "........................",
                "........................",
                "...................oo...",
                ".....ooooo........ohho..",
                "....ohhhhhmo......ohmo..",
                "...ohwehhmmdo....omsso..",
                "..oohhhhhmddo...omsso...",
                ".onchhhhmddmoooohmsso...",
                ".occchhmmdmhhhhhmmso....",
                "..oooommrrrmhhhhmmso....",
                ".....oomrgmmmmssmsso....",
                "......ooommsssssdo......",
                "......oddmssssdddo......",
                "......od.mssd.omdo......",
                ".....odo.mo..od.mo......",
                ".....oco.mo..oc.co......",
                ".....ooo.co..oo.oo......",
                ".........oo.............",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] sit = {
                "........................",
                "........................",
                "........................",
                "........oooooo..........",
                "......oohhhhhhoo........",
                ".....odohhhhhhodo.......",
                "....odDohwehewDddo......",
                "....odDohhccchDddo......",
                "....odDohcnncchDdo......",
                ".....ooohcctcchoo...oo..",
                ".......oorrrrroo...ohho.",
                "......oohmrgrmhoo..ohmo.",
                ".....ohhmmccmmmsso.omso.",
                ".....ohmmccccmmsssoomso.",
                ".....ohmmccccmmssssmso..",
                ".....osmmhccchmmssmso...",
                "......osmhcmchmssmso....",
                "......oomhmomhmssdo.....",
                ".......ocmo.omcdoo......",
                ".......oooo.ooooo.......",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] grid = (mode == 2) ? sit : (mode == 1 ? walk1 : walk0);
        return PixelGrid.from24Shadow(grid, pal, 12.0, mode == 2 ? 19.5 : 18.8, mode == 2 ? 6.8 : 7.5, 2.2, SHAD);
    }

    private static PixelCanvas48 petCat(int mode) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF472116, // warm burnt-umber sel-out
                'h', 0xFFFFE2A0, // bright ginger highlight
                'm', 0xFFFFA84C, // vivid orange tabby mid
                's', 0xFFD96E24, // tabby stripe / shadow
                'd', 0xFF964018, // deep stripe & far leg
                'c', 0xFFFFF8E8, // cream bib & white socks
                'C', 0xFFE2D4BA, // shaded cream
                'p', 0xFFFFA4B6, // pink inner ear & nose
                't', 0xFF28B8AA, // teal collar
                'T', 0xFF187678, // collar shade
                'g', 0xFFFFDF58, // tiny gold collar bell
                'e', 0xFF1A1624, // pupil
                'G', 0xFF5CD65C, // bright emerald cat eye
                'w', 0xFFFFFFFF  // glint
        );

        String[] walk0 = {
                "........................",
                "........................",
                "........................",
                "................oo......",
                "....oo..oo.....ohmo.....",
                "...opmoompo....omso.....",
                "...ohmsmhho.....omso....",
                "...ohGehmho.....omso....",
                "..opmhhhmmo.....omsso...",
                "...ooccmmoooooooohmsso..",
                ".....ootmhhsmsmhhsmsso..",
                "......oTmmhhmmhhmmsso...",
                "......oohmmmmmmmmssdo...",
                ".......ommmssssmmssdo...",
                ".......odmooooooodmo....",
                ".......odmo.....odmo....",
                ".......ocmo.....ocmo....",
                ".......ocoo.....ocoo....",
                ".......ooo......ooo.....",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] walk1 = {
                "........................",
                "........................",
                ".................oo.....",
                "....oo..oo......ohmo....",
                "...opmoompo.....omso....",
                "...ohmsmhho.....omso....",
                "...ohGehmho.....omso....",
                "..opmhhhmmo.....omsso...",
                "...ooccmmoooooooohmsso..",
                ".....ootmhhsmsmhhsmsso..",
                "......oTmmhhmmhhmmsso...",
                "......oohmmmmmmmmssdo...",
                ".......ommmssssmmssdo...",
                "......od.moooooood.mo...",
                "......od.mo.....od.mo...",
                "......oc.mo.....oc.mo...",
                "......oo.co.....oo.co...",
                ".........oo........oo...",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] sit = {
                "........................",
                "........................",
                ".......oo....oo.........",
                "......ompo..opmo........",
                "......ommooommmo........",
                ".....ohmsmsmsmhho.......",
                ".....ohmGehmGemho.......",
                ".....ohmmcppcmhho.......",
                "......oohmccmhoo...oo...",
                ".......oottttoo...ohmo..",
                "......oohmtgmhoo..omso..",
                ".....ohhmccccmmho.omso..",
                ".....osmmccccmmso.omso..",
                ".....ohmmccccmmsssomso..",
                ".....osmmmccmmssssmso...",
                "......osmmccmmssmmso....",
                "......oommCCmmssddo.....",
                ".......occo.occooo......",
                ".......oooo.ooooo.......",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] grid = (mode == 2) ? sit : (mode == 1 ? walk1 : walk0);
        return PixelGrid.from24Shadow(grid, pal, 12.0, mode == 2 ? 19.0 : 17.5, 6.2, 2.0, SHAD);
    }

    // ==================== PET BOWL & ANIMAL PRODUCTS (24x24 -> 48x48) ====================

    private static PixelCanvas48 petBowl(boolean wet) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF34384C, // cool slate sel-out
                'h', 0xFFE4ECF6, // stone rim highlight
                'm', 0xFFAAB6C8, // ceramic bowl body
                's', 0xFF727E94, // bowl shadow
                'd', 0xFF4A5268, // deep shade / dry basin
                'b', 0xFFFFFDF4, // cute white bone emblem
                'w', wet ? 0xFF44A4F6 : 0xFF565E72, // water or dry interior
                'W', wet ? 0xFFB0EEFF : 0xFF42485A, // water shimmer
                'k', wet ? 0xFF286AC2 : 0xFF3A3F52  // deep water
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                ".......oooooooooo.......",
                ".....oohhhhhhhhhhoo.....",
                "....ohhkkwwwwWWkkhho....",
                "....ohkwwwwwwwwwkkho....",
                "....omhkkkkkkkkkkhmo....",
                "....ommmhhhhhhhhmmso....",
                "...ommmmmmmmmmmmmssso...",
                "...ommmmbmmmmmbmmssso...",
                "...ommmbbbbbbbbbmmssso..",
                "...ommmmbmmmmmbmmssso...",
                "....ommmmmmmmmmmssso....",
                ".....ooddddddddsdoo.....",
                ".......oooooooooo.......",
                "........................",
                "........................"
        };
        return PixelGrid.from24Shadow(g, pal, 12.0, 20.8, 9.0, 2.2, SHAD);
    }

    private static PixelCanvas48 eggWhite() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF4A4E62,
                'w', 0xFFFFFFFF,
                'h', 0xFFFFFCF2,
                'm', 0xFFECE6D8,
                's', 0xFFC8C0B2,
                'd', 0xFF968E84
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "..........oooo..........",
                "........oohhhhoo........",
                ".......ohhhhhhmmo.......",
                "......ohwwhhhhmmmo......",
                "......ohwhhhhhmmso......",
                ".....ohwhhhhhmmmsso.....",
                ".....ohhhhhhhmmmsso.....",
                ".....ohhhhhhmmmmsdo.....",
                ".....ohhhhhmmmmssdo.....",
                ".....ohhhhmmmmmssdo.....",
                ".....omhhmmmmmmssdo.....",
                ".....ommmmmmmmsssdo.....",
                "......ommmmmmsssdo......",
                "......ommmmmssssdo......",
                ".......osssssdddo.......",
                "........oodddddo........",
                "..........oooo..........",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 eggLargeBrown() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF4A2618,
                'w', 0xFFFFF4DC,
                'h', 0xFFF2C89C,
                'm', 0xFFD49662,
                's', 0xFFA4663A,
                'd', 0xFF723F24,
                'g', 0xFFFFF088,
                'G', 0xFFFFFFFF
        );
        String[] g = {
                "........................",
                "...................g....",
                ".........oooooo...gGg...",
                ".......oohhhhhhoo..g....",
                "......ohhhhhhhmmmo......",
                ".....ohwwhhhhhmmmmo.....",
                ".....ohwhhhhhmmmmso.....",
                "....ohwhhhhhhmmmmsso....",
                "....ohhhhhhhmmmmmsso....",
                "....ohhhhhhhmmmmmssdo...",
                "....ohhhhhhmmmmmmssdo...",
                "....ohhhhhmmmmmmmssdo...",
                "....omhhhmmmmmmmsssdo...",
                "....ommmmmmmmmmmsssdo...",
                "....ommmmmmmmmmssssdo...",
                ".....ommmmmmmmssssdo....",
                ".....ommmmmmmssssddo....",
                "......ossssssssdddo.....",
                ".......oosssddddoo......",
                ".........ooooooo........",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 milkBottle() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF3A3E54,
                'r', 0xFFE63E42,
                'R', 0xFFA2202C,
                'g', 0xFFD8F0FF,
                'G', 0xFF9AC0DC,
                'w', 0xFFFFFFFF,
                'h', 0xFFFFFDF4,
                'm', 0xFFE8E4DC,
                's', 0xFFBEB8B4,
                'b', 0xFF4898EC,
                'B', 0xFF2860B0
        );
        String[] g = {
                "........................",
                "........................",
                ".........oooooo.........",
                "........orrrrrRo........",
                "........oRRRRRRo........",
                "........ogggggGo........",
                ".........oghhGo.........",
                ".........ohhmGo.........",
                "........owhhmmso........",
                ".......owhhhmmmso.......",
                ".......owhhhmmmso.......",
                ".......owhhhmmmso.......",
                ".......owhhhmmmso.......",
                ".......obbbbbbBBo.......",
                ".......obwwwwbBBo.......",
                ".......obbbbbBBBo.......",
                ".......owhhhmmmso.......",
                ".......owhhmmmmso.......",
                ".......owhhmmmsso.......",
                "........ommmmssso.......",
                ".........ooooooo........",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 milkJugLarge() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF3A3E54,
                'r', 0xFFE63E42,
                'R', 0xFFA2202C,
                'w', 0xFFFFFFFF,
                'h', 0xFFFFFDF4,
                'm', 0xFFE8E4DC,
                's', 0xFFBEB8B4,
                'b', 0xFF4898EC,
                'B', 0xFF2860B0,
                'y', 0xFFFFE46E,
                'Y', 0xFFD4961E
        );
        String[] g = {
                "........................",
                "...................y....",
                "........ooooooo...ywy...",
                ".......orrrrrrRo...y....",
                ".......oRRRRRRRo........",
                "........ohhhmmso........",
                ".......owhhhmmmsooo.....",
                "......owhhhhmmmsohho....",
                ".....owhhhhhmmmso.oho...",
                ".....owhhhhhmmmso.omo...",
                ".....owhhhhhmmmso.omo...",
                ".....owhhhhhmmmso.oso...",
                ".....oyyyyyyyyyYooso....",
                ".....oybbbbbbBByooo.....",
                ".....oybwwwwbBBy........",
                ".....oybbbbbbBBy........",
                ".....oyYYYYYYYYY........",
                ".....owhhhmmmmso........",
                ".....owhhmmmmmso........",
                "......ommmmmmssso.......",
                ".......ooooooooo........",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 mayoJar() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF42362C,
                'g', 0xFFFFEE84,
                'G', 0xFFD99824,
                'd', 0xFF945E18,
                'w', 0xFFFFFFFF,
                'h', 0xFFFFFCE6,
                'm', 0xFFF2E6BE,
                's', 0xFFD2C08E,
                'r', 0xFFE03A3E,
                'R', 0xFFA2202A,
                'p', 0xFFFFF8E4,
                'y', 0xFFF4B82E
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                ".......oooooooooo.......",
                "......oggggggggGGo......",
                "......oGGGGGGGGddo......",
                ".......oohhhhhhoo.......",
                "......owhhhhhhhhmo......",
                ".....owhhhhhhhhmmso.....",
                ".....owhhhhhhhhmmso.....",
                ".....owrrrrrrrrRRso.....",
                ".....owppppppppppso.....",
                ".....owpppyyyppppso.....",
                ".....owpppywyppppso.....",
                ".....owpppyyyppppso.....",
                ".....owppppppppppso.....",
                ".....owrrrrrrrrRRso.....",
                ".....owhhhhmmmmmsso.....",
                "......ommmmmmmssso......",
                ".......oooooooooo.......",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 cheeseWedge() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF5A3014,
                'w', 0xFFFFFCD0,
                'h', 0xFFFFEC76,
                'm', 0xFFF5BE2E,
                's', 0xFFD48818,
                'd', 0xFF9E5612,
                'r', 0xFFE0761C
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                "............oooo........",
                "..........oohhhhoo......",
                "........oohwwhhhhhro....",
                "......oohhhddhhhhhrrro..",
                "....oohhhhhhhhhhhhrrro..",
                "...oohhhhhhhhddhhhhhro..",
                "..oohhhhhhhhhhhhhhhhmro.",
                "..ommmmmmmmmmmmmmmmmrro.",
                "..ommmddmmmmmmmmmddmroo.",
                "..ommmddmmmmmmmmmddmso..",
                "..ommmmmmmmddmmmmmmmso..",
                "..ommmmmmmmddmmddmmmso..",
                "..ommmmmmmmmmmmmmmssso..",
                "..ossssssssssssssssso...",
                "...ooooooooooooooooo....",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 hayBundle() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF4F3216,
                'h', 0xFFFFF49E,
                'm', 0xFFEBCA52,
                's', 0xFFC29228,
                'd', 0xFF8C5F1C,
                'r', 0xFFDC363A,
                'R', 0xFF961B26
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                ".....oooooooooooooo.....",
                "...oohhhhrhhhhhrhhhoo...",
                "..ohhhmmmrhhmmmrhhmmho..",
                "...ommsssrhmsssrhmssmo..",
                "..ohhhmmmrhhmmmrhhmmho..",
                "...ommsssrhmsssrhmssmo..",
                "..ommmhhhrhmhhhrhmhhmo..",
                "...osssmmrsmssmrsmssso..",
                "..osssdddrssdddrssddso..",
                "...ooddddRdddddRddddo...",
                ".....oooooooooooooo.....",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 milkPail() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF323A4E,
                'w', 0xFFFFFFFF,
                'c', 0xFFFFF8E6,
                'h', 0xFFE2EEF8,
                'm', 0xFFAABBD2,
                's', 0xFF70829E,
                'd', 0xFF4A5872
        );
        String[] g = {
                "........................",
                "........................",
                ".........oooooo.........",
                ".......oohhhhhhoo.......",
                "......oho......oho......",
                ".....oho........oho.....",
                ".....oo..........oo.....",
                "....oohhhhhhhhhhhhoo....",
                "...ohhhwwwwwwwwwwhhho...",
                "...ohwwccccccccccwwho...",
                "...oohhhhhhhhhhhhhhoo...",
                "....ohhhmmmmmmmmmssso...",
                "....ohhhmmmmmmmmmssso...",
                "....ooddddddddddddddo...",
                ".....ohhhmmmmmmmssso....",
                ".....ohhhmmmmmmmssso....",
                ".....ohhhmmmmmmmssso....",
                ".....ooddddddddddddo....",
                "......ohhhmmmmmssso.....",
                "......ooddddddddddo.....",
                ".......ooooooooooo......",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    // ==================== RANCH ARTISAN MACHINES (24x24 -> 48x48) ====================

    private static PixelCanvas48 mayoMachine(boolean grounded) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF322220,
                'g', 0xFFFFE67A,
                'G', 0xFFD28E20,
                'i', 0xFFDCE8F4,
                'I', 0xFF8C9EB6,
                'd', 0xFF56647C,
                'h', 0xFFFFC484,
                'm', 0xFFE68442,
                's', 0xFFB04E28,
                'c', 0xFFFFFCE6,
                'y', 0xFFF5BE34,
                'w', 0xFFFFFFFF,
                'b', 0xFF9C5E32
        );
        String[] g = {
                "........................",
                "........................",
                "........oooooooo........",
                ".......oggggggGGo.......",
                "......ooiiiiiiiiio......",
                ".....oiiiiiiiiIIIdo.....",
                ".....oddddddddddddo.....",
                "......ohhhmmmmmmso......",
                "......oiiiiiiiiido..oo..",
                "......ohhhmmmmmmso.obbo.",
                "......ohmmdiiidmmo.obbo.",
                "......ohmdwcccdmmoooIIo.",
                "......ohmdcyycdmmoIIIdo.",
                "......ohmdcyycdmmoooIIo.",
                "......ohmmdccdmmsso.oo..",
                "......ohmmddddmmsso.....",
                "......oiiiiiiiiido......",
                "......ohhhmmmmmsso......",
                "......ooddddddddoo......",
                ".......oIdo..oIdo.......",
                ".......oooo..oooo.......",
                "........................",
                "........................",
                "........................"
        };
        return grounded
                ? PixelGrid.from24Shadow(g, pal, 12.0, 20.6, 7.6, 2.0, SHAD)
                : PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 cheesePress(boolean grounded) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF3E2218,
                'h', 0xFFEBAC6E,
                'm', 0xFFC27A40,
                's', 0xFF8C4828,
                'd', 0xFF5E2B1E,
                'g', 0xFFFFE472,
                'G', 0xFFD48E1E,
                'i', 0xFFDCE8F6,
                'I', 0xFF8C9EB6,
                'y', 0xFFFFEA6E,
                'Y', 0xFFF2B628,
                'c', 0xFFC67A18
        );
        String[] g = {
                "........................",
                "........................",
                ".......oooooooooo.......",
                "......oggggggggGGo......",
                "..........oiiIo.........",
                "....oooooooooooooooo....",
                "...ohhhhhhhhhhhhhhmmo...",
                "...ommmmmmmmmmmmmssso...",
                "....oohmoooiiIoomhoo....",
                ".....ohmo..oiIo.omso....",
                ".....ohmoooiiIooomso....",
                ".....ohmohhhhhhhhmso....",
                ".....ohmoyyyyyYYcmso....",
                ".....ohmoyyyyyYYcmso....",
                ".....ohmoiIIIIIIImso....",
                ".....ohmoyyyyyYYcmso....",
                ".....ohmoyyyyyYYcmso....",
                ".....ohmoYYYYYcccmso....",
                ".....ohmooooooooooso....",
                ".....osdo........osdo...",
                ".....oooo........oooo...",
                "........................",
                "........................",
                "........................"
        };
        return grounded
                ? PixelGrid.from24Shadow(g, pal, 12.0, 20.8, 8.2, 2.0, SHAD)
                : PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 heartBadge() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF5C1228,
                'w', 0xFFFFFFFF,
                'h', 0xFFFFA8C2,
                'm', 0xFFEF3C6E,
                's', 0xFFB81C4A
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                ".....ooooo..ooooo.......",
                "....ohhhhhmohhhhmo......",
                "...ohwwhhhmhhmmmmso.....",
                "...ohwhhhmmmmmmmmso.....",
                "...ohhhmmmmmmmmmmso.....",
                "...ohmmmmmmmmmmmmso.....",
                "....ommmmmmmmmmmso......",
                ".....ommmmmmmmmso.......",
                "......ommmmmmmso........",
                ".......ommmmmso.........",
                "........ommmso..........",
                ".........omso...........",
                "..........oo............",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 miniCoop() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF3E2218,
                'r', 0xFFE6544E,
                'R', 0xFFB82E34,
                'h', 0xFFE8B06E,
                'm', 0xFFC07C42,
                's', 0xFF8A4B28,
                'w', 0xFFFFF8E6,
                'k', 0xFF2A2432,
                'y', 0xFFFFE472
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "...........oo...........",
                ".........oorroo.........",
                ".......oorrrrrroo.......",
                ".....oorrrRRRRrrroo.....",
                "....orrRRRRRRRRRRrro....",
                "...oooooooooooooooooo...",
                "....ohhhhhhhhhhhhhso....",
                "....ohwwwmhhhyyyhmso....",
                "....ohwswmhhhyyyhmso....",
                "....ohwswmhhhhhhhmso....",
                "....ohwswmhhkkkkkmso....",
                "....ohwswmhhkkkkkmso....",
                "....ohwswmhhkkkkkmso....",
                "....ommmmmmmhhhhmmso....",
                "....osssssssssssssso....",
                "....oooooooooooooooo....",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 miniBarn() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF3E1820,
                'h', 0xFFC27A48,
                's', 0xFF824228,
                'r', 0xFFDC3E40,
                'R', 0xFFA2202C,
                'w', 0xFFFFF8E8,
                'k', 0xFF282030,
                'y', 0xFFF4CE54
        );
        String[] g = {
                "........................",
                "........................",
                "..........oooo..........",
                ".......oohhhhhhoo.......",
                ".....oohhhsssshhhoo.....",
                "....owhsssssssssshwo....",
                "...owwossskkkksssoWwo...".replace('W', 'w'),
                "...oooorrrkyykrrroooo...",
                "....orrrrrkkkkrrrrRo....",
                "....orrrwwwwwwwwrrRo....",
                "....orrrwRrwRrwRrrRo....",
                "....orrrwRRwRRwRrrRo....",
                "....orrrwRrwRrwRrrRo....",
                "....orrrwRRwRRwRrrRo....",
                "....orrrwRrwRrwRrrRo....",
                "....orrrwwwwwwwwrrRo....",
                "....oRRRRRRRRRRRRRRo....",
                "....oooooooooooooooo....",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    // ==================== NATIVE 96x96 COOP & BARN (48x48 -> 2x NEAREST, UN-OUTLINED SHADOW!) ====================

    private static BufferedImage building96(boolean isCoop) {
        // Build cleanly on a separate sprite layer so the soft ground shadow NEVER gets an outline!
        PixelCanvas48 sprite = PixelCanvas48.create();
        int[] BARN_RED = {0xFFFFA89E, 0xFFE85A52, 0xFFC23034, 0xFF861A26, 0xFF4E101C};
        int[] HAY      = {0xFFFFF8B8, 0xFFF4DC6E, 0xFFD4A838, 0xFF9A6E20, 0xFF5E3F14};
        int WARM_INK   = 0xFF3A1E1A;

        if (isCoop) {
            // Warm cedar plank walls + stone foundation
            sprite.fillRect(6, 22, 34, 19, PixelCanvas48.WOOD[2]);
            sprite.fillRect(7, 22, 32, 2, PixelCanvas48.WOOD[3]); // eaves shadow
            for (int y = 25; y <= 38; y += 3) {
                sprite.hline(7, 38, y, PixelCanvas48.WOOD[3]);
                sprite.hline(7, 38, y - 1, PixelCanvas48.WOOD[1]);
            }
            // Side wooden nesting box with shingled mini-roof
            sprite.fillRect(39, 29, 6, 11, PixelCanvas48.WOOD[1]);
            sprite.hline(40, 44, 33, PixelCanvas48.WOOD[3]);
            sprite.hline(40, 44, 37, PixelCanvas48.WOOD[3]);
            sprite.fillRect(39, 26, 7, 3, BARN_RED[2]);
            sprite.hline(39, 45, 26, BARN_RED[0]);
            // Cobblestone foundation base
            sprite.fillRect(5, 39, 36, 4, PixelCanvas48.STONE[3]);
            for (int sx = 7; sx <= 37; sx += 5) sprite.fillRect(sx, 40, 3, 2, PixelCanvas48.STONE[2]);
            // Shingled red gable roof + crisp timber ridge beam
            sprite.shadePoly(new int[]{2, 11, 35, 44, 42, 4}, new int[]{22, 11, 11, 22, 24, 24}, BARN_RED, -0.5, -0.7, false);
            sprite.hline(11, 35, 11, PixelCanvas48.CREAM[0]);
            for (int ry = 14; ry <= 21; ry += 3) {
                sprite.hline(5, 41, ry, BARN_RED[3]);
                for (int sx = 7 + (ry % 2) * 2; sx <= 39; sx += 4) sprite.set(sx, ry - 1, BARN_RED[4]);
            }
            // Keeper door with cream frame + brass handle
            sprite.fillRect(9, 26, 9, 14, PixelCanvas48.HARDWOOD[2]);
            sprite.drawRect(9, 26, 9, 14, PixelCanvas48.CREAM[1]);
            sprite.vline(13, 27, 39, PixelCanvas48.HARDWOOD[3]);
            sprite.set(16, 33, PixelCanvas48.GOLD[0]);
            // Dark hen hatch + stepped wooden ramp leading down to meadow
            sprite.fillRect(22, 32, 11, 8, PixelCanvas48.COAL[4]);
            sprite.drawRect(22, 32, 11, 8, PixelCanvas48.WOOD[0]);
            sprite.fillRect(21, 39, 13, 4, PixelCanvas48.WOOD[1]);
            sprite.hline(22, 32, 41, PixelCanvas48.WOOD[3]);
            // Glowing sunlit coop window with cross-mullion
            sprite.fillRect(24, 25, 8, 5, PixelCanvas48.GOLD[1]);
            sprite.fillRect(25, 26, 3, 2, PixelCanvas48.GOLD[0]);
            sprite.drawRect(24, 25, 8, 5, PixelCanvas48.CREAM[0]);
            sprite.vline(28, 25, 29, PixelCanvas48.CREAM[0]);
        } else {
            // Iconic Crimson Gambrel-Roof Dairy Barn
            sprite.fillRect(4, 21, 40, 21, BARN_RED[2]);
            sprite.fillRect(5, 21, 38, 2, BARN_RED[3]); // eaves shadow
            for (int x = 8; x <= 40; x += 4) sprite.vline(x, 22, 40, BARN_RED[3]);
            // Stone foundation
            sprite.fillRect(4, 39, 40, 4, PixelCanvas48.STONE[3]);
            for (int sx = 6; sx <= 40; sx += 5) sprite.fillRect(sx, 40, 3, 2, PixelCanvas48.STONE[2]);
            // Gambrel cedar shingle roof + crisp cream fascia eaves
            int[] rx = {2, 9, 24, 39, 46, 44, 4};
            int[] ry = {22, 11, 4, 11, 22, 24, 24};
            sprite.shadePoly(rx, ry, PixelCanvas48.HARDWOOD, -0.5, -0.7, false);
            for (int sy = 9; sy <= 20; sy += 3) {
                for (int sx = 6; sx <= 42; sx++) {
                    if (sprite.isOpaque(sx, sy)) sprite.set(sx, sy, PixelCanvas48.HARDWOOD[3]);
                }
            }
            sprite.line(3, 22, 9, 11, PixelCanvas48.CREAM[0]);
            sprite.line(9, 11, 24, 4, PixelCanvas48.CREAM[0]);
            sprite.line(24, 4, 39, 11, PixelCanvas48.CREAM[0]);
            sprite.line(39, 11, 45, 22, PixelCanvas48.CREAM[0]);
            // Overhanging hay hoist beam, rope & dark hayloft with golden hay bales inside!
            sprite.fillRect(22, 6, 4, 4, PixelCanvas48.WOOD[1]);
            sprite.vline(24, 10, 14, PixelCanvas48.CORK[0]);
            sprite.fillRect(19, 13, 10, 8, PixelCanvas48.COAL[4]);
            sprite.fillRect(20, 17, 4, 3, HAY[2]);
            sprite.fillRect(25, 18, 3, 2, HAY[1]);
            sprite.set(21, 16, HAY[0]);
            sprite.set(26, 17, HAY[0]);
            sprite.drawRect(19, 13, 10, 8, PixelCanvas48.CREAM[0]);
            // Wide double X-braced white-trimmed barn doors
            sprite.fillRect(14, 26, 20, 14, BARN_RED[3]);
            sprite.drawRect(14, 26, 20, 14, PixelCanvas48.CREAM[0]);
            sprite.vline(24, 26, 39, PixelCanvas48.CREAM[0]);
            sprite.line(15, 27, 23, 39, PixelCanvas48.CREAM[1]);
            sprite.line(23, 27, 15, 39, PixelCanvas48.CREAM[1]);
            sprite.line(25, 27, 33, 39, PixelCanvas48.CREAM[1]);
            sprite.line(33, 27, 25, 39, PixelCanvas48.CREAM[1]);
        }
        sprite.outline4(WARM_INK);

        // Composite onto a soft UN-OUTLINED meadow shadow!
        PixelCanvas48 composed = PixelGrid.withSoftShadow48(sprite, 24.0, 43.0, 22.0, 3.8);
        BufferedImage low = composed.toImage();
        BufferedImage out = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.drawImage(low, 0, 0, 96, 96, null);
        g.dispose();
        return out;
    }
}
