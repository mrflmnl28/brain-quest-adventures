package objectclass;

import java.util.Map;

/**
 * Hand-crafted native 24x24 pixel-art sprites (scaled 2x nearest-neighbor -> 48x48) for Pillar 5:
 * - Cosmic glowing amethyst Stardrop with petite emerald top stem
 * - 5 Daily Luck Spirit Icons (Radiant Star, 4-Leaf Clover, Balanced Golden Scales, Storm Cloud, Omen Skull)
 * - 5 Gilded Heraldic Skill Crests (Wheat Sheaf, Oak Leaf, Pickaxe, Jumping Fish, Crossguarded Broadsword)
 */
final class PixelArtMastery {
    private PixelArtMastery() {}

    static PixelCanvas48 render(String key) {
        if (key == null) return null;
        switch (key) {
            case "stardrop":        return stardrop();
            case "luck_very_happy": return luckVeryHappy();
            case "luck_good":       return luckGoodClover();
            case "luck_neutral":    return luckNeutralScales();
            case "luck_perturbed":  return luckPerturbedCloud();
            case "luck_displeased": return luckDispleasedOmen();
            case "prof_farming":    return crestFarming();
            case "prof_foraging":   return crestForaging();
            case "prof_mining":     return crestMining();
            case "prof_fishing":    return crestFishing();
            case "prof_combat":     return crestCombat();
            default: return null;
        }
    }

    private static PixelCanvas48 stardrop() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF341068, // deep violet sel-out
                'k', 0xFF1B4A2A, // leaf sel-out
                'g', 0xFFAEE85E, // bright leaf
                'G', 0xFF4CA840, // emerald stem/leaf
                'w', 0xFFFFFFFF, // star shine
                'h', 0xFFF0BEFF, // bright lavender
                'm', 0xFFB854F6, // vivid cosmic purple
                's', 0xFF7828C2, // deep amethyst
                'y', 0xFFFFEE88  // gold magic sparkle
        );
        String[] g = {
                "........................",
                "...........kkk..........",
                "........kkkgGgk.........",
                ".......kggGkGggk........",
                "........kkkGkkk...y.....",
                "..........oGo....ywy....",
                "...w.....oohmo....y.....",
                "..whw...ohhmmmo.........",
                "...w....ohhmmmo.........",
                "..oooooohwhmmmmoooooo...",
                ".ohhhhwhhhmmmmmmmmmsoo..",
                "..ohhhhhmmmmmmmmmmssso..",
                "...ohhhmmmmmmmmmmssso...",
                "....ohmmmmmmmmmmssso....",
                ".....ommmmmmmmmssso.....",
                ".....ohmmmmmmmmssso.....",
                "....ohhhmmmmmmssssso....",
                "....ohmmmooooomsssso....",
                "...ohmmoo.....oosssso...",
                "...omoo....y....oosso...",
                "...oo.....ywy.....oo....",
                "...........y............",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 luckVeryHappy() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF6B3610,
                'w', 0xFFFFFFFF,
                'h', 0xFFFFF8A8,
                'm', 0xFFFFCA38,
                's', 0xFFD98618
        );
        String[] g = {
                "........................",
                "........................",
                "...h.......oo...........",
                "..hwh.....ohmo..........",
                "...h.....ohhmmo.........",
                ".........ohhmmo.........",
                "........ohwhmmmo........",
                "..oooooohwhmmmmoooooo...",
                ".ohhhhwhhhmmmmmmmmmsso..",
                "..ohhhhhmmmmmmmmmmssso..",
                "...ohhhmmmmmmmmmmssso...",
                "....ohmmmmmmmmmmssso....",
                ".....ommmmmmmmmssso.....",
                ".....ohmmmmmmmmssso.....",
                "....ohhhmmmmmmssssso....",
                "....ohmmmooooomsssso....",
                "...ohmmoo.....oosssso...",
                "...omoo.........oosso...",
                "...oo......h......oo....",
                "..........hwh...........",
                "...........h............",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 luckGoodClover() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF194228,
                'w', 0xFFE8FFBA,
                'h', 0xFFB0EB64,
                'm', 0xFF56B442,
                's', 0xFF2C7A3A,
                'y', 0xFFFFE66E
        );
        String[] g = {
                "........................",
                "........................",
                "........oo..oo..........",
                ".......ohhoohho.........",
                "......ohwhhhhmmo........",
                "......ohhhmmmmso........",
                "...oo..ohmmmmso..oo.....",
                "..ohho..ommmso..ohho....",
                ".ohwhmo..oyyo..ohmmmo...",
                ".ohhhmmooyyyyoohmmmmso..",
                ".ohmmmsooyyyyoohmmmmso..",
                "..ommmso..yy..ommmmso...",
                "...oo..ohmmmmso..oo.....",
                "......ohhhmmmmso........",
                "......ohmmmmmmso........",
                ".......oomoomoo.........",
                "........o.omso..........",
                "..........omso..........",
                "...........omso.........",
                "............omso........",
                ".............ooo........",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 luckNeutralScales() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF472A14,
                'w', 0xFFFFFCD0,
                'h', 0xFFFFE67A,
                'm', 0xFFE6A826,
                's', 0xFFA66616,
                'i', 0xFFE2EEFA,
                'I', 0xFF8EA2BC,
                'd', 0xFF52627C
        );
        String[] g = {
                "........................",
                "........................",
                "..........oooo..........",
                ".........owhhmo.........",
                "..........omso..........",
                "...oooooooooooooooooo...",
                "..ohhhhhhhhhhhhhhhhhmo..",
                "...ooiooooomsooooiooo...",
                "....o.i....omso...i.o...",
                "...o...i...omso..i...o..",
                "..o....i...omso.i....o..",
                ".oooooooo..omso.oooooooo",
                ".oiiiiIIo..omso.oiiiiIIo",
                "..oIIddo...omso..oIIddo.",
                "...oooo....omso...oooo..",
                "...........omso.........",
                "..........ohmmso........",
                "........oohhhhmmso......",
                ".......ohhhmmmmmsso.....",
                ".......osssssssssso.....",
                "........oooooooooo......",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 luckPerturbedCloud() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF2B3146,
                'h', 0xFFE0E8F2,
                'm', 0xFFA6B4C8,
                's', 0xFF6B7892,
                'd', 0xFF4A546E,
                'w', 0xFFFFFCD0,
                'y', 0xFFFFDE48,
                'Y', 0xFFE09618
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                ".........oooooo.........",
                ".......oohhhhhhoo.......",
                "......ohhhhhhhmmmo......",
                "....ooohhhhhhhmmmoo.....",
                "...ohhhhhhhmmmmmmmmo....",
                "..ohhhhhmmmmmmmmmmmsso..",
                "..ohhhmmmmmmmmmmmmmssso.",
                "..ommmmmmmmmmmmmmmsssso.",
                "...ossssssssssssssssso..",
                "....ooodddowydodddooo...",
                "..........owyyo.........",
                ".........owyyYo.........",
                "........owyyyyYo........",
                "........ooodyyYo........",
                "...........oyYo.........",
                "..........oyYo..........",
                ".........oyYo...........",
                ".........ooo............",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 luckDispleasedOmen() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF420D1A,
                'h', 0xFFFFA89A,
                'm', 0xFFE3464A,
                's', 0xFFA62030,
                'd', 0xFF6B1224,
                'k', 0xFF1A1424,
                'y', 0xFFFFE254
        );
        String[] g = {
                "........................",
                "........................",
                ".......oooooooooo.......",
                ".....oohhhhhhhhhhoo.....",
                "....ohhhhhmmmmmmmmmo....",
                "...ohhhhmmmmmmmmmmmso...",
                "...ohhhmmmmmmmmmmmssso..",
                "..ohhhmmmmmmmmmmmmmssso.",
                "..ohhhmmkkkmmmkkkmmssso.",
                "..ohhhmkyykmkmkyykmssso.",
                "..ommmmkkkmmmmkkkmmssso.",
                "...ommmmmmmkkmmmmmmssso.",
                "...ommmmmmkkkkmmmmssso..",
                "....osmmmmmmmmmmmssso...",
                ".....osmmkmmkmmkmmso....",
                ".....osmmkmmkmmkmmso....",
                ".....osddkddkddkddso....",
                "......ooooooooooooo.....",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    // ==================== 5 GILDED HERALDIC SKILL CRESTS (24x24 -> 48x48) ====================

    private static PixelCanvas48 crestFarming() {
        // Emerald & Gold Heraldic Shield with Golden Wheat Sheaf!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF282032,
                'g', 0xFFFFEC84, // gold trim & wheat highlight
                'G', 0xFFE29E20, // gold mid
                'd', 0xFF9E5A14, // gold shade
                'h', 0xFF7CD452, // emerald field highlight
                'm', 0xFF42983C, // emerald field mid
                's', 0xFF266632, // emerald field shadow
                'w', 0xFFFFFDF0  // wheat sparkle
        );
        String[] g = {
                "........................",
                "........................",
                "...oooooooooooooooooo...",
                "..oggggggggggggggggGdo..",
                "..oghhhhhhhhhhhhhmmsdo..",
                "..oghhhhhhhhhwwhhmmsdo..",
                "..oghhhhhhhggGghhmmsdo..",
                "..oghhhhhggGgggGhmmsdo..",
                "..oghhhhgGghhggGmmmsdo..",
                "..oghhhhhhggGgGhmmmsdo..",
                "..oghhhhgGghggGmmmmsdo..",
                "..oghhhhhhgGghmmmmmsdo..",
                "..oghhhhhgGghmmmmmmsdo..",
                "...oghhhGgmmmmmmmmsdo...",
                "...oghhGmmmmmmmmmmsdo...",
                "....ogmmmmmmmmmmmsdo....",
                ".....ogmmmmmmmmmsdo.....",
                "......ogmmmmmmmsdo......",
                ".......ogmmmmmsdo.......",
                "........ogmmmsdo........",
                ".........ogmsdo.........",
                "..........ogdo..........",
                "...........oo...........",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 crestForaging() {
        // Woodland Moss & Cedar Shield with Bold Notched Oak Leaf!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF2A1D18,
                'g', 0xFFEBAC6E, // warm oak trim highlight
                'G', 0xFFB87038, // oak trim mid
                'd', 0xFF743C20, // oak trim shade
                'h', 0xFF669E4A, // moss field highlight
                'm', 0xFF3F7238, // moss field mid
                's', 0xFF264E2C, // moss field shade
                'l', 0xFFC8F678, // bright oak leaf highlight
                'L', 0xFF6EC84A, // oak leaf mid
                'y', 0xFFFFEE88  // golden central leaf vein
        );
        String[] g = {
                "........................",
                "........................",
                "...oooooooooooooooooo...",
                "..oggggggggggggggggGdo..",
                "..oghhhhhhhhhhhhhmmsdo..",
                "..oghhhhhhhhllhhhmmsdo..",
                "..oghhhhhhllLLlhhmmsdo..",
                "..oghhhhhllLylLhhmmsdo..",
                "..oghhhhllLyLLlhhmmsdo..",
                "..oghhhhllLyLLhhmmmsdo..",
                "..oghhhllLyLLlhhmmmsdo..",
                "..oghhhhLLyLLhhhmmmsdo..",
                "..oghhhhhyLLhhhhmmmsdo..",
                "...oghhhyyhhhhmmmmsdo...",
                "...oghhhyhhhhhhhhmsdo...",
                "....ogmmmmmmmmmmmsdo....",
                ".....ogmmmmmmmmmsdo.....",
                "......ogmmmmmmmsdo......",
                ".......ogmmmmmsdo.......",
                "........ogmmmsdo........",
                ".........ogmsdo.........",
                "..........ogdo..........",
                "...........oo...........",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 crestMining() {
        // Copper & Iron Shield with Gleaming Curved Steel Pickaxe!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF282030,
                'g', 0xFFDCE6F4, // steel trim highlight
                'G', 0xFF8C9EB6, // steel trim mid
                'd', 0xFF54627A, // steel trim shade
                'h', 0xFFE88C4C, // copper field highlight
                'm', 0xFFBC5A30, // copper field mid
                's', 0xFF7D3224, // copper field shadow
                'w', 0xFFFFFFFF, // gleaming pickaxe head
                'i', 0xFFC2D4E8, // pickaxe steel
                'b', 0xFFEBAC6E, // oak pickaxe handle
                'B', 0xFF944C28  // handle shade
        );
        String[] g = {
                "........................",
                "........................",
                "...oooooooooooooooooo...",
                "..oggggggggggggggggGdo..",
                "..oghhhhhhhhhhhhhmmsdo..",
                "..oghhhhhwwwwwhhhmmsdo..",
                "..oghhhwwiiiiwwhhmmsdo..",
                "..oghhwiiihhbiwihmmsdo..",
                "..oghhhhhhhbbhiiwmmsdo..",
                "..oghhhhhhbBhhhiwmmsdo..",
                "..oghhhhhbBhhhhhimmsdo..",
                "..oghhhhbBhhhhhhmmmsdo..",
                "..oghhhbBhhhhhhhmmmsdo..",
                "...oghhbBmmmmmmmmmsdo...",
                "...oghbBmmmmmmmmmmsdo...",
                "....ogmmmmmmmmmmmsdo....",
                ".....ogmmmmmmmmmsdo.....",
                "......ogmmmmmmmsdo......",
                ".......ogmmmmmsdo.......",
                "........ogmmmsdo........",
                ".........ogmsdo.........",
                "..........ogdo..........",
                "...........oo...........",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 crestFishing() {
        // Azure & Aqua Shield with Leaping Silver-Cyan Fish!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF1A284E,
                'g', 0xFF9EFBE8, // aqua trim highlight
                'G', 0xFF36B8B0, // aqua trim mid
                'd', 0xFF1D6E78, // aqua trim shade
                'h', 0xFF5AAEF5, // ocean blue field highlight
                'm', 0xFF3276CE, // ocean field mid
                's', 0xFF1F4B94, // ocean field shadow
                'w', 0xFFFFFFFF, // bright fish shine
                'i', 0xFFBCEEFF, // silver-cyan fish body
                'I', 0xFF6CC0EA, // fish shade
                'e', 0xFF181A2C  // fish eye
        );
        String[] g = {
                "........................",
                "........................",
                "...oooooooooooooooooo...",
                "..oggggggggggggggggGdo..",
                "..oghhhhhhhhhhhhhmmsdo..",
                "..oghhhhhhhhhhhhhmmsdo..",
                "..oghhhhhwwiihhhhmmsdo..",
                "..oghhhwwiiiiihhhmmsdo..",
                "..oghhwieiiiiiihimmsdo..",
                "..oghhwiiiiiiiIIimmsdo..",
                "..oghhhiiIIIIiIIimmsdo..",
                "..oghhhhhIIiihhhimmsdo..",
                "..oghhhhhhhhhhhhmmmsdo..",
                "...oghhhmmmmmmmmmmsdo...",
                "...oghhmmmmmmmmmmmsdo...",
                "....ogmmmmmmmmmmmsdo....",
                ".....ogmmmmmmmmmsdo.....",
                "......ogmmmmmmmsdo......",
                ".......ogmmmmmsdo.......",
                "........ogmmmsdo........",
                ".........ogmsdo.........",
                "..........ogdo..........",
                "...........oo...........",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 crestCombat() {
        // Crimson & Gold Shield with Gleaming Steel Broadsword!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF361220,
                'g', 0xFFFFEE84, // gold trim & crossguard
                'G', 0xFFDF961E, // gold shade
                'd', 0xFF985214, // deep gold
                'h', 0xFFEB5452, // crimson field highlight
                'm', 0xFFC22A36, // crimson field mid
                's', 0xFF821828, // crimson field shadow
                'w', 0xFFFFFFFF, // sword blade highlight
                'i', 0xFFC2D4E8, // sword blade shadow
                'b', 0xFFA45830, // leather sword grip highlight
                'B', 0xFF6B321E  // leather sword grip shadow
        );
        String[] g = {
                "........................",
                "........................",
                "...oooooooooooooooooo...",
                "..oggggggggggggggggGdo..",
                "..oghhhhhhhwhhhhhmmsdo..",
                "..oghhhhhhwwihhhhmmsdo..",
                "..oghhhhhhwwihhhhmmsdo..",
                "..oghhhhhhwwihhhhmmsdo..",
                "..oghhhhhhwwihhhhmmsdo..",
                "..oghhhhhhwwihhhhmmsdo..",
                "..oghhhhhhwwihhhhmmsdo..",
                "..oghhhhgggggGhhmmmsdo..",
                "..oghhhhGggggGhhmmmsdo..",
                "...oghhhhhbBhhhhmmsdo...",
                "...oghhhhhbBhhhhmmsdo...",
                "....oghhhggGhhhmsdo.....",
                ".....ogmmmmmmmmmsdo.....",
                "......ogmmmmmmmsdo......",
                ".......ogmmmmmsdo.......",
                "........ogmmmsdo........",
                ".........ogmsdo.........",
                "..........ogdo..........",
                "...........oo...........",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }
}
