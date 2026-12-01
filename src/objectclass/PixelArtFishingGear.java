package objectclass;

import java.awt.image.BufferedImage;
import java.util.Map;

/**
 * Hand-crafted native 24x24 pixel-art sprites (scaled 2x nearest-neighbor -> 48x48) for Pillar 4.
 *
 * Every fishing rod, worm bait, tackle lure, crab pot, driftwood branch, and shellfish is drawn
 * pixel-by-pixel with colored selective outlines (sel-out), zero detached parts, open curved
 * crustacean pincers, delicate 1px fishing lines, and soft UN-OUTLINED water ripples!
 */
final class PixelArtFishingGear {
    private static final int WATER_SHAD = 0x5A2060B0;

    private PixelArtFishingGear() {}

    static PixelCanvas48 render(String key) {
        if (key == null) return null;
        switch (key) {
            case "fishing_rod_fiberglass": return fishingRod(false);
            case "fishing_rod_iridium":    return fishingRod(true);
            case "bait_basic":             return baitBasic();
            case "bait_wild":              return baitWild();
            case "tackle_trap_bobber":     return trapBobber();
            case "tackle_cork_bobber":     return corkBobber();
            case "tackle_spinner":         return spinnerLure();
            case "tackle_treasure":        return treasureTackle();
            case "crab_pot":               return crabPot(0, false);
            case "shell_lobster":          return lobster();
            case "shell_crab":             return crab();
            case "shell_shrimp":           return shrimp();
            case "shell_oyster":           return oyster();
            case "shell_clam":             return clam();
            case "shell_crayfish":         return crayfish();
            case "shell_snail":            return snail();
            case "shell_periwinkle":       return periwinkle();
            case "fish_driftwood":         return driftwood();
            default: return null;
        }
    }

    static BufferedImage renderWorld(String key) {
        if (key == null) return null;
        switch (key) {
            case "crab_pot_empty":  return crabPot(0, true).toImage();
            case "crab_pot_baited": return crabPot(1, true).toImage();
            case "crab_pot_ready":  return crabPot(2, true).toImage();
            default: return null;
        }
    }

    // ==================== FISHING RODS (24x24 -> 48x48) ====================

    private static PixelCanvas48 fishingRod(boolean iridium) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', iridium ? 0xFF34185A : 0xFF561830,
                'h', iridium ? 0xFFE6B6FF : 0xFFFFB2C2,
                'm', iridium ? 0xFFA44EF2 : 0xFFEB4A72,
                's', iridium ? 0xFF6624B2 : 0xFFA62248,
                'c', 0xFFEBBE84, // cork handle highlight
                'C', 0xFFB87F48, // cork handle shade
                'k', 0xFF4A2B18, // cork sel-out
                'g', 0xFFFFE674, // brass reel highlight
                'G', 0xFFD48A1E, // brass reel shade
                'i', 0xFFD8E6F4, // steel guides / spool
                'l', 0xFFD8ECFF, // delicate 1px taut line (NOT outlined!)
                'r', iridium ? 0xFFB862FF : 0xFFE63A3E, // bobber top
                'R', iridium ? 0xFF6C24B8 : 0xFFA21E2A, // bobber shade
                'w', 0xFFFFFFFF, // bobber white / sparkle
                'y', 0xFFFFF094  // iridium star sparkle
        );
        String[] fib = {
                "........................",
                "........................",
                ".................oo.....",
                "................ohmo....",
                "...............ohmool...",
                "..............ohmo..l...",
                ".............ohmo...l...",
                "............oiho....l...",
                "...........ohmo.....l...",
                "..........ohmo......l...",
                ".........oiho.......l...",
                "........ohmo........l...",
                ".......ohmo........ooo..",
                "......kkmo........orwro.",
                ".....kcCkooo......orrRo.",
                "....kcCkoggGo.....owwwo.",
                "...kcCkoogiGo.....oRRRo.",
                "..kcCkk.oGGGo......ooo..",
                "..kCCk...ooo............",
                "...kk...................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] irid = {
                "........................",
                "........................",
                ".................oo.....",
                "................ohmo....",
                "...............ohmool...",
                "..............ohmo..l...",
                ".......y.....ohmo...l...",
                "......ywy...oiho....l...",
                ".......y...ohmo.....l...",
                "..........ohmo......l...",
                ".........oiho.......l...",
                "........ohmo........l...",
                ".......ohmo........ooo..",
                "......kkmo........orwro.",
                ".....kcCkooo......orrRo.",
                "....kcCkoggGo.....owwwo.",
                "...kcCkoogiGo.....oRRRo.",
                "..kcCkk.oGGGo......ooo..",
                "..kCCk...ooo............",
                "...kk...................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(iridium ? irid : fib, pal);
    }

    // ==================== BAIT & TACKLES (24x24 -> 48x48) ====================

    private static PixelCanvas48 baitBasic() {
        // Cohesive coiled rosy earthworm knot (zero floating detached pieces!)
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF5A1C32,
                'w', 0xFFFFDCE6,
                'h', 0xFFFF98B0,
                'm', 0xFFE6567A,
                's', 0xFFB02C52,
                'd', 0xFF7D1B3B
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                ".......oooooooo.........",
                ".....oohwhhmmmsoo.......",
                "....ohwhmmddmmmsso......",
                "...ohhmmoooooohmsso.....",
                "...ohmsoohwhmmoomsso....",
                "...ohmsowhmdmmsoomso....",
                "...omssommsddmmoomso....",
                "....omsooosssmmohmmo....",
                "....ohmoohwhmmmdmmso....",
                "...ohwhmwhmmddmmmsso....",
                "...ohmmdmmmmmmmmmso.....",
                "....ommmsssdddssso......",
                ".....oossddddddoo.......",
                ".......oooooooo.........",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 baitWild() {
        // Cozy river-moss nest cradling glowing amethyst nightcrawler + teal dew sparkles!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF1F3B28, // deep moss sel-out
                'k', 0xFF3E1864, // nightcrawler sel-out
                'g', 0xFF9EE464, // bright moss highlight
                'G', 0xFF4CA444, // moss mid
                'd', 0xFF2B6834, // moss shadow
                'w', 0xFFFCEBFF, // glowing worm glint
                'h', 0xFFDCA0FF, // lavender highlight
                'm', 0xFFA24EEB, // vivid purple worm
                's', 0xFF6B24B4, // worm shadow
                't', 0xFF7CF8E8, // wild magic sparkle
                'y', 0xFFFFEC7C  // firefly pollen dot
        );
        String[] g = {
                "........................",
                "........................",
                "..................t.....",
                ".................twt....",
                "..................t.....",
                "........kkkkkk..........",
                "......kkwhhhmmkk........",
                ".....kwhmmssmmmsk.......",
                "....kohmkkookkmmk.......",
                "...ooggGmkwwhmkGgo......",
                "..oggGGkkhmmsmkGGdo.....",
                "..ogGGGkmmssmmkGGddo....",
                "..ogGGkkhwhmmmkGGddo....",
                "..oGGdkhmmsmmmkGdddo....",
                "..oGGdkkssssskkddddo....",
                "...oGGdkkkkkkGGdddo.....",
                "...oGGyGGGGGGddtddo.....",
                "....ooGGddddddddoo......",
                "......oooooooooo........",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 trapBobber() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF3E1C28,
                'g', 0xFFFFE87A,
                'G', 0xFFD48E1E,
                'r', 0xFFFF7A68,
                'R', 0xFFE0343A,
                'd', 0xFF961826,
                'w', 0xFFFFFFFF,
                'c', 0xFFFFF8E6,
                'C', 0xFFD6C8AE
        );
        String[] g = {
                "........................",
                "........................",
                "..........oooo..........",
                ".........og..go.........",
                ".........ogGggo.........",
                "........oooooooo........",
                ".......orwrRRRddo.......",
                "......orwRRRRRRddo......",
                "......orRRRRRRRddo......",
                ".......oRRRRRRddo.......",
                "........oggggGGo........",
                "........oGGGGddo........",
                ".......oowcccCCoo.......",
                "......owwcccccCCCo......",
                "......owccccccCCCo......",
                "......oRRRRRRRRddo......",
                "......owccccccCCCo......",
                ".......occcccCCCo.......",
                "........oCCCCCCo........",
                ".........oooooo.........",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 corkBobber() {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF472B1C,
                'r', 0xFFFF6E60,
                'R', 0xFFDF3238,
                'd', 0xFF941824,
                'h', 0xFFF7E0B2,
                'm', 0xFFD9AE74,
                's', 0xFFA67444,
                'p', 0xFF7A4D2A, // cork grain pores
                'i', 0xFFDCE8F4,
                'I', 0xFF7D90AA
        );
        String[] g = {
                "........................",
                "........................",
                "...........oo...........",
                "..........orRo..........",
                "..........orRo..........",
                "..........oRdo..........",
                "........oooooooo........",
                ".......ohhhmmmmso.......",
                "......ohhhpmmmmpso......",
                ".....ohhhhmmmmmmpso.....",
                ".....ohhhmmmmmmmsso.....",
                ".....orRRRRRRRRRddo.....",
                ".....orRRRRRRRRRddo.....",
                ".....ohmpmmmmmmmpso.....",
                ".....ommmmmpmmmmsso.....",
                "......ommmmmmmssso......",
                ".......osssssssso.......",
                "........oooooooo........",
                "..........oiIo..........",
                "..........oiIo..........",
                "..........oIIo..........",
                "...........oo...........",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 spinnerLure() {
        // Inline Spinner Lure: swivel eyelet, diagonal steel wire, hammered-gold willow leaf blade,
        // red/gold shaft beads, red hackle feather & crisp silver fishhook!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF342E42,
                'i', 0xFFF0F6FC, // bright steel
                'I', 0xFF98ACC4, // shaded steel
                'd', 0xFF56647C, // deep steel
                'w', 0xFFFFFFFF, // sparkle/glint
                'y', 0xFFFFF494, // gold blade highlight
                'g', 0xFFF2BE2E, // gold blade mid
                'G', 0xFFC27A16, // gold blade shade
                'r', 0xFFFF6864, // red bead/feather highlight
                'R', 0xFFDC2E38, // crimson bead/feather
                'k', 0xFF8C1824  // crimson shade
        );
        String[] g = {
                "........................",
                "........................",
                "....oooo............y...",
                "...oi..io..........ywy..",
                "...oiooio....ooooo..y...",
                "....ooiIoo.ooyygggGo....",
                ".....ooiIoooywggggGo....",
                "......ooiIoyyggggGGo....",
                ".......ooiIoggggGGoo....",
                "........ooiIooooooo.....",
                "........oorRro..........",
                "........ooRRkoo.........",
                ".........ooiIoo.........",
                ".........oogGgoo........",
                ".........ooGGGooo.......",
                "..........ooiIrroo......",
                "..........oorrrRRoo.....",
                "..........oirrRRkIio....",
                "..........ooookkooiIo...",
                "..............ooo.oiIo..",
                "..............oio.oiIo..",
                "..............ooIiiIoo..",
                "...............oooooo...",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 treasureTackle() {
        // Miniature wooden & gold Treasure Chest bobber charm with brass eyelet & silver hook underneath!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF3E2018,
                'g', 0xFFFFEC7A,
                'G', 0xFFD9941E,
                'y', 0xFF9C5E14,
                'h', 0xFFD98B4C,
                'm', 0xFFA2522C,
                's', 0xFF6B2D1E,
                't', 0xFF68F4EA, // bright turquoise gem lock
                'T', 0xFF1F9A9E,
                'i', 0xFFE6F2FC, // silver hook
                'I', 0xFF8498B2,
                'w', 0xFFFFFFFF
        );
        String[] g = {
                "........................",
                "..........oooo..........",
                ".........og..go.........",
                ".........ogGggo...g.....",
                "......oooooooooo.gwg....",
                ".....ohgghhhhggho.g.....",
                "....ohhgghhhhgghmo......",
                "....ogggggggggggGo......",
                "....oGGGGGggGGGGyo......",
                "....ommgGgtwGgmmso......",
                "....ommgGgTTGgmmso......",
                "....ommgGGggGGmmso......",
                "....ommgGmmmmGmmso......",
                "....ossgGssssGssso......",
                "....oGGGGGGGGGGGyo......",
                ".....oooooooooooo.......",
                "...........oiIo.........",
                "...........oiIo..oo.....",
                "...........oiIo.oiIo....",
                "...........oiIooiIo.....",
                "............oiiiiIo.....",
                ".............ooooo......",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    // ==================== CRAB POT (EMPTY / BAITED / READY) (24x24 -> 48x48) ====================

    private static PixelCanvas48 crabPot(int state, boolean floating) {
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF422518, // warm cedar sel-out
                'h', 0xFFEBBA74, // sunlit cedar slats
                'm', 0xFFC28042, // wood frame mid
                's', 0xFF8C4E28, // wood shade
                'k', 0xFF282234, // dark trap interior
                'r', 0xFFFF6A5E, // red buoy top / ready crab highlight
                'R', 0xFFDF2E32, // crimson buoy / crab shell
                'd', 0xFF941822, // crimson shade
                'w', 0xFFFFFFFF, // buoy white band / eyes / sparkle
                't', 0xFFDAB078, // natural hemp rope tether (un-outlined!)
                'p', 0xFFFF82A4, // worm bait inside
                'P', 0xFFD93E68, // bait shade
                'y', 0xFFFFEC76, // gold ready sparkle
                'b', 0xFF9EE8FF  // crisp water ripple glint
        );
        String[] empty = {
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "....ooooooooooo.........",
                "...ohhhhhhhhhhmo........",
                "...ohmkmkmkmkmso...ooo..",
                "..ohmkkkkkkkkkmso.orwro.",
                "..ohmhmmmmmmmhmso.orRRo.",
                "..ohmkmkmkmkmkmso.owwwo.",
                "..ohmkkkkkkkkkmso.oRRRo.",
                "..ohmhmmmmmmmhmso..ooo..",
                "..ohmkmkmkmkmkmso.t.t...",
                "..ossssssssssssso..t....",
                "..ooooooooooooooo.......",
                "...bbb.......bbbb.......",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] baited = {
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "....ooooooooooo.........",
                "...ohhhhhhhhhhmo........",
                "...ohmkmkmkmkmso...ooo..",
                "..ohmkkkpppkkkmso.orwro.",
                "..ohmhmpPPPpmhmso.orRRo.",
                "..ohmkmkpppkmkmso.owwwo.",
                "..ohmkkkkkkkkkmso.oRRRo.",
                "..ohmhmmmmmmmhmso..ooo..",
                "..ohmkmkmkmkmkmso.t.t...",
                "..ossssssssssssso..t....",
                "..ooooooooooooooo.......",
                "...bbb.......bbbb.......",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] ready = {
                "........................",
                ".........y..............",
                "........ywy.............",
                "....oo...y...oo.........",
                "...orRo.....orRo........",
                "...oRdooooooodRo........",
                "....oorwRRRwrro.........",
                ".....orRRRRRRdo.........",
                "....ooRRRRRRRdoo........",
                "...ohhhhhhhhhhmo........",
                "...ohmkmkmkmkmso...ooo..",
                "..ohmkkkkkkkkkmso.orwro.",
                "..ohmhmmmmmmmhmso.orRRo.",
                "..ohmkmkmkmkmkmso.owwwo.",
                "..ohmkkkkkkkkkmso.oRRRo.",
                "..ohmhmmmmmmmhmso..ooo..",
                "..ohmkmkmkmkmkmso.t.t...",
                "..ossssssssssssso..t....",
                "..ooooooooooooooo.......",
                "...bbb.......bbbb.......",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        String[] g = (state == 2) ? ready : (state == 1 ? baited : empty);
        if (floating) {
            return PixelGrid.from24Shadow(g, pal, 11.5, 18.8, 9.8, 2.6, WATER_SHAD);
        }
        // Icon variant without floating grass-water ripple line
        String[] iconG = g.clone();
        iconG[19] = "........................";
        return PixelGrid.from24(iconG, pal);
    }

    // ==================== 8 SHELLFISH + DRIFTWOOD (24x24 -> 48x48) ====================

    private static PixelCanvas48 lobster() {
        // Regal Scarlet Lobster with CONNECTED claw arms + open curved V-pincers + tail fan + antennae!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF52101A,
                'w', 0xFFFFC8B4, // glossy highlight
                'h', 0xFFFF7A58, // bright scarlet
                'm', 0xFFDE2E2E, // vivid lobster red
                's', 0xFF9C1822, // shell crease shadow
                'a', 0xFFE66A4E, // delicate sweeping antennae (un-outlined!)
                'e', 0xFF1A1624  // glossy black eyes
        );
        String[] g = {
                "........................",
                "...a................a...",
                "....aa............aa....",
                ".....aoo........ooa.....",
                "...o.orRo.a..a.oRro.o...",
                "..ohoohmo..aa..omhooho..",
                "..ohmohmo.oooo.omhomho..",
                "..ohmshmoohmmhoomhsmho..",
                "..ohmmmoohemmehooommho..",
                "...oosmmohwmmmhommsoo...",
                ".....oooommmmmmoooo.....",
                "......ooommmmmmooo......",
                ".....osoommmmmmooso.....",
                "....os..osssssso..so....",
                ".....osoommmmmmooso.....",
                "....os..osssssso..so....",
                ".....os.ommmmmmo.so.....",
                "........osssssso........",
                ".......oommmmmmoo.......",
                "......ohmmssmmssho......",
                ".....ohmmsooomsmmho.....",
                "......oooo....oooo......",
                "........................",
                "........................"
        };
        // Note: 'r' and 'R' in row 4 map cleanly to highlight/mid:
        pal.put('r', 0xFFFF7A58);
        pal.put('R', 0xFFDE2E2E);
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 crab() {
        // Crisp Red Crab with raised open V-pincers, stalked eyes & 6 jointed legs!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF54121C,
                'w', 0xFFFFFFFF,
                'h', 0xFFFF8664,
                'm', 0xFFE33632,
                's', 0xFFA21A24,
                'e', 0xFF1A1624
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "....oo............oo....",
                "...oho..oo....oo..oho...",
                "..ohmo.oho....oho.omho..",
                "..ohmoohmo....omhoomho..",
                "..ohmmhmmo....ommhmmho..",
                "...oohmmoo.oo.oommhoo...",
                "....oommooweewoommoo....",
                ".....ooommwoowmmooo.....",
                "....ooohhhmmmmmmhooo....",
                "...ohhhhhhmmmmmmmmsho...",
                "..ohhhmmmmmmmmmmmmssho..",
                ".osoommmmmmmmmmmmmmooso.",
                "os..ommmmmmmmmmmmmmo..so",
                ".os.osmmmmmmmmmmmmso.so.",
                "os...oossssssssssoo...so",
                "..os..ooossssssooo..so..",
                "...os..oo......oo..so...",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 shrimp() {
        // Graceful C-curved rosy Shrimp with overlapping coral plates, eye, whiskers & tail fan!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF632024,
                'w', 0xFFFFEFE6,
                'h', 0xFFFFB48E,
                'm', 0xFFF2745A,
                's', 0xFFC2463A,
                'e', 0xFF1A1624,
                'a', 0xFFFF9A78 // delicate sweeping whiskers
        );
        String[] g = {
                "........................",
                "........................",
                ".................aa.....",
                "...............aa..aa...",
                "..........ooooa.........",
                "........oohhhhooaa......",
                ".......ohwhhhemo..aa....",
                "......ohwhhmmmsmo.......",
                ".....ohhhmmsoooos.......",
                "....ohhhmmso..os........",
                "....ohhmmsso.os.........",
                "....ohhmssso..os........",
                "....ohhhmmso.os.........",
                "....ohhmmsso..os........",
                ".....ohhmssso...........",
                "......ohhhmmsooo........",
                ".......ohmmssohmo.......",
                "........ooossommho......",
                "..........oohmmssho.....",
                "...........ooosssho.....",
                "..............oooo......",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 oyster() {
        // Gaping ribbed blue-grey Oyster shell revealing a gleaming creamy Pearl inside!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF343C54,
                'w', 0xFFFFFFFF,
                'h', 0xFFE6F0FA,
                'm', 0xFFB0C2DA,
                's', 0xFF7284A2,
                'd', 0xFF383652, // dark velvety oyster interior
                'p', 0xFFFFF6DE, // luminous pearl
                'P', 0xFFD9CBA8  // pearl shadow
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                ".......ooooooooo........",
                ".....oohhhhhhhmmoo......",
                "....ohhhshhhshhmmmo.....",
                "...ohhmshhhshhhmmmmo....",
                "...ohmmshmmshmmmmmso....",
                "....ooosssssssssssoo....",
                "....ooddddwppddddsoo....",
                "...ohdddwpPPPpddddhho...",
                "..ohhhdddppppddddhhmmo..",
                "..ohhhmddddddddddhmmso..",
                "..ohhhmmmmmmmmmmmmmsso..",
                "...ommmmmshmmshmmmssso..",
                "....ommmmshmmshmmssso...",
                ".....oosssssssssssso....",
                ".......ooooooooooo......",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 clam() {
        // Scalloped lavender fan Sea Clam with crisp radial flutes & compact rounded hinge!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF42205A,
                'w', 0xFFFFF2FC,
                'h', 0xFFEDC2F4,
                'm', 0xFFBE76D2,
                's', 0xFF82429E,
                'd', 0xFF5A2A76
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........oooooooo........",
                ".....ooohhhmhhhmhoo.....",
                "....ohwhhhmhwhhhmmmo....",
                "...ohwhhshmhwhhshmmsmo..",
                "..ohhhhmshmhwhhshmmmsso.",
                "..ohhhmmshmhhmhshmmmsso.",
                "..ohhhmmsmmhhmhsmmmmsso.",
                "...ohhhmsmmhhmhsmmmmsso.",
                "...ohhmmsmmhhmhsmmmmso..",
                "....ohhmssmhmmssmmmso...",
                ".....ohmmsmhmmssmmso....",
                "......ommsmhmmssmso.....",
                ".......omsmhmmsmso......",
                ".......oohmmmmsoo.......",
                "........oosddsoo........",
                ".........oooooo.........",
                "........................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 crayfish() {
        // Diagonal freshwater terracotta Crayfish: open V-pincers, tapered carapace, segmented tail & antennae!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF4A1F18,
                'h', 0xFFF5B888,
                'm', 0xFFC97044,
                's', 0xFF8F4028,
                'e', 0xFF1A1624,
                'a', 0xFFE29666
        );
        String[] g = {
                "........................",
                "........oo..............",
                "...a...ohmo.............",
                "....a..ohmmo.oo.........",
                ".....a..ohmmooho........",
                "......a..ohmmmho........",
                "..oo...a..oomhoo........",
                ".ohmo..oohmmmo..........",
                ".ohmmoohehmmmmo.os......",
                "..oohmohhmmmmmoo.os.....",
                "..ooohommmmmmmso..s.....",
                ".ohmmmoommmmmmso.os.....",
                "..oooo.osoommmsoo.s.....",
                "......os..osmmmsso......",
                ".....os..osoommmsso.....",
                "........os..osmmmso.....",
                "............oommmsoo....",
                "...........ohmmsmmhho...",
                "...........ohmmssmmho...",
                "............ooosssho....",
                "...............oooo.....",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 snail() {
        // Gentle Garden Snail with smooth inward caramel spiral shell & slender 1px eyestalks!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF4C2818, // warm shell sel-out
                'k', 0xFF6B5640, // soft slug sel-out
                'c', 0xFFFFF6DE, // cream slug body
                'C', 0xFFD9C49E, // slug belly shade
                'e', 0xFF1A1624, // tiny eyes
                'w', 0xFFFFF4CC, // shell glossy shine
                'h', 0xFFEEC076, // shell highlight
                'm', 0xFFC07E3E, // shell mid
                's', 0xFF844A24  // shell spiral crease
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                "........................",
                "...........oooooo.......",
                ".........oohhhhhhoo.....",
                "........ohwwhhhhmmmo....",
                ".......ohhhsssshhmmo....",
                ".......ohhsommmshmmo....",
                "......ohhsomsshshmmo....",
                "..e.e.ohhsomsoshhmso....",
                "...c.cohhsomssshmmso....",
                "...c.c.ohhsommmmsso.....",
                "...kkc..oomssssssso.....",
                "..kccck..ooooooooo......",
                "..kcccckkcccccckko......",
                "..kccccccccccccCCk......",
                "...kCCCCCCCCCCCCk.......",
                "....kkkkkkkkkkkk........",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 periwinkle() {
        // Pointed conical turquoise-cobalt Periwinkle sea-snail shell with crisp spiral whorls!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF1A2F62,
                'w', 0xFFD8F8FF,
                'h', 0xFF7CE2F8,
                'm', 0xFF3E9CE8,
                's', 0xFF2662B4,
                'd', 0xFF1B4080
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "................oo......",
                "...............ohmo.....",
                "..............ohmso.....",
                ".............odddo......",
                "...........oohhhmmso....",
                "..........ohwhhhmmsoo...",
                ".........ohhhmmmmssso...",
                "........oddddddddssso...",
                ".......oohwhhhmmmmsoo...",
                "......ohwhhhmmmmmmssso..",
                ".....ohhhhmmmmmmmmssso..",
                ".....odddddddddddsssso..",
                "....oohwhhhmmmmmmmmsoo..",
                "....ohhhmmmmmmmmmmssso..",
                "....ommmmmmmmmmmmssso...",
                ".....ommmmmmmmmmssso....",
                "......oosssssssssso.....",
                "........ooooooooo.......",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }

    private static PixelCanvas48 driftwood() {
        // Organic curved sea-bleached Driftwood branch with broken forked twig & tuft of sea-moss!
        Map<Character, Integer> pal = PixelGrid.pal(
                'o', 0xFF473324,
                'h', 0xFFEEDCC0,
                'm', 0xFFC4A278,
                's', 0xFF8E6B48,
                'd', 0xFF634630,
                'g', 0xFF8CD05E,
                'G', 0xFF488A3E
        );
        String[] g = {
                "........................",
                "........................",
                "........................",
                "........................",
                ".............oo.........",
                "............ohmo........",
                "...........ohmmo...ooo..",
                "..........ohmsso..ohhmo.",
                "..........omssso.ohhmso.",
                ".........ogGmssoohhmso..",
                "........oggGmmmoohmsso..",
                ".......oGGhhmmmmmmssoo..",
                "......ohhhmmmdmmmmmssho.",
                ".....ohhmmmdmmmmssssmmo.",
                "....ohhmmdmmmmssssooooo.",
                "...ohhmmmdmmsssoo.......",
                "..ohhmmdmmsssoo.........",
                "..ohmdmsssoo............",
                "...ossssoo..............",
                "....oooo................",
                "........................",
                "........................",
                "........................",
                "........................"
        };
        return PixelGrid.from24(g, pal);
    }
}
