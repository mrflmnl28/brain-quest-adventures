package objectclass;

import static objectclass.PixelCanvas48.*;

/**
 * Native 48x48 pixel-art icons for Mining Bombs (3 tiers) and Passive Rings (8 iconic bands).
 * Strictly integer pixel rasters with 5-step hue-shifted ramps & unified #1C1626 ink outline.
 */
final class PixelArtItemsGuild {
    private PixelArtItemsGuild() {}

    static PixelCanvas48 render(String key) {
        if (key == null) return null;
        switch (key) {
            case "bomb_cherry":    return cherryBomb();
            case "bomb_black":     return blackBomb();
            case "bomb_mega":      return megaBomb();
            case "ring_glow":      return ringGlow();
            case "ring_magnet":    return ringMagnet();
            case "ring_ruby":      return ringRuby();
            case "ring_crabshell": return ringCrabshell();
            case "ring_vampire":   return ringVampire();
            case "ring_savage":    return ringSavage();
            case "ring_burglar":   return ringBurglar();
            case "ring_iridium":   return ringIridium();
            default:               return null;
        }
    }

    // ==================== MINING BOMBS ====================

    private static PixelCanvas48 cherryBomb() {
        PixelCanvas48 c = create();
        // Compact glossy crimson sphere bomb
        PixelCanvas48 body = create();
        body.shadeEllipsoid(23, 29, 11.5, 11.2, RED, true);
        body.fillCircle(18, 24, 2.2, WHITE);
        body.set(21, 22, RED[0]);
        // Iron collar cap
        body.shadeCylinderV(19, 15, 9, 4, COAL, false);
        body.hline(19, 27, 15, IRON[1]);
        body.outline4(INK);
        c.blit(body);

        // Curving hemp fuse + glowing ember spark
        PixelCanvas48 fuse = create();
        fuse.quadCurve(23, 15, 25, 8, 34, 9, 1.3, CORK[2]);
        fuse.quadCurve(23, 14, 25, 7, 33, 8, 0.5, CORK[0]);
        fuse.outline4(INK);
        c.blit(fuse);

        drawFuseSpark(c, 35, 9, 4);
        return c;
    }

    private static PixelCanvas48 blackBomb() {
        PixelCanvas48 c = create();
        // Heavy cast-iron demolition sphere with copper reinforcement belt & rivets
        PixelCanvas48 body = create();
        body.shadeEllipsoid(22, 29, 13.8, 13.4, COAL, true);
        // Copper horizontal band
        for (int y = 27; y <= 31; y++) {
            for (int x = 8; x <= 36; x++) {
                if (!body.isOpaque(x, y)) continue;
                double nx = (x - 22.0) / 14.0;
                double lit = 0.54 - 0.36 * nx - (y - 29) * 0.14;
                body.set(x, y, quantize(lit, COPPER, x, y, false));
            }
        }
        // Rivets along copper band
        for (int rx : new int[]{13, 19, 25, 31}) {
            body.fillCircle(rx, 29, 1.2, COPPER[4]);
            body.set(rx, 28, COPPER[0]);
        }
        // Glossy metallic specular highlight
        body.fillEllipse(16, 22, 3.0, 2.2, STEEL[0]);
        body.set(15, 21, WHITE);
        // Heavy riveted fuse neck
        body.shadeCylinderV(17, 13, 10, 5, STEEL, false);
        body.hline(17, 26, 13, WHITE);
        body.outline4(INK);
        c.blit(body);

        // Coiled sizzling fuse
        PixelCanvas48 fuse = create();
        fuse.quadCurve(22, 13, 27, 5, 36, 8, 1.5, CORK[2]);
        fuse.quadCurve(22, 12, 27, 4, 35, 7, 0.5, CORK[0]);
        fuse.outline4(INK);
        c.blit(fuse);

        drawFuseSpark(c, 37, 9, 5);
        return c;
    }

    private static PixelCanvas48 megaBomb() {
        PixelCanvas48 c = create();
        // Enormous banded obsidian & gilded demolition mega-bomb with crimson blast core
        PixelCanvas48 body = create();
        body.shadeEllipsoid(22, 29, 15.6, 14.8, OBSIDIAN, true);
        // Upper & lower gilded iron reinforcement hoops
        for (int y = 24; y <= 34; y++) {
            for (int x = 6; x <= 38; x++) {
                if (!body.isOpaque(x, y)) continue;
                boolean rim = (y == 24 || y == 25 || y == 33 || y == 34);
                double nx = (x - 22.0) / 16.0;
                if (rim) {
                    body.set(x, y, quantize(0.58 - 0.35 * nx, GOLD, x, y, false));
                } else {
                    // Crimson & gold hazard chevron band!
                    boolean stripe = ((x + y) / 4) % 2 == 0;
                    int[] r = stripe ? RED : GOLD;
                    body.set(x, y, quantize(0.52 - 0.32 * nx, r, x, y, false));
                }
            }
        }
        // Glowing magma warning core plate on upper-front
        body.shadeEllipsoid(20, 20, 4.2, 3.4, ORANGE, false);
        body.fillCircle(19, 19, 1.6, WHITE);
        // Wide brass crown collar
        body.shadeCylinderV(15, 11, 14, 5, GOLD, false);
        body.hline(15, 28, 11, WHITE);
        body.outline4(INK);
        c.blit(body);

        // Thick blazing fuse cord
        PixelCanvas48 fuse = create();
        fuse.quadCurve(22, 11, 29, 4, 38, 7, 1.8, CORK[2]);
        fuse.quadCurve(22, 10, 29, 3, 37, 6, 0.7, GOLD[0]);
        fuse.outline4(INK);
        c.blit(fuse);

        drawFuseSpark(c, 39, 8, 6);
        c.set(34, 4, ORANGE[0]);
        c.set(42, 13, RED[1]);
        return c;
    }

    private static void drawFuseSpark(PixelCanvas48 c, int sx, int sy, int arm) {
        PixelCanvas48 sp = create();
        sp.fillCircle(sx, sy, 2.5, ORANGE[1]);
        sp.sparkle(sx, sy, arm, ORANGE[0]);
        sp.set(sx - 2, sy - 2, RED[1]);
        sp.set(sx + 2, sy + 2, GOLD[0]);
        sp.set(sx + 2, sy - 2, WHITE);
        sp.outline4(INK);
        c.blit(sp);
    }

    // ==================== PASSIVE RINGS (3/4 ISOMETRIC BANDS) ====================

    private static PixelCanvas48 drawBandBase(int[] metal, boolean faceted) {
        PixelCanvas48 b = create();
        double cx = 24.0, cy = 27.5;
        double outerRx = 14.2, outerRy = 12.2;
        double innerRx = 8.4, innerRy = 6.8;
        // Back/bottom thickness depth lip (+3px Y)
        for (int y = 10; y <= 44; y++) {
            for (int x = 6; x <= 42; x++) {
                double ox = (x - cx) / outerRx, oy = (y - (cy + 2.4)) / outerRy;
                double ix = (x - cx) / innerRx, iy = (y - (cy + 1.0)) / innerRy;
                if (ox * ox + oy * oy <= 1.0 && ix * ix + iy * iy >= 1.0) {
                    double lit = 0.28 - 0.22 * ox;
                    b.set(x, y, quantize(lit, metal, x, y, false));
                }
            }
        }
        // Main top bevelled torus face
        for (int y = 10; y <= 43; y++) {
            for (int x = 6; x <= 42; x++) {
                double ox = (x - cx) / outerRx, oy = (y - cy) / outerRy;
                double ix = (x - cx) / innerRx, iy = (y - (cy + 0.6)) / innerRy;
                double ro = ox * ox + oy * oy;
                double ri = ix * ix + iy * iy;
                if (ro <= 1.0 && ri >= 1.0) {
                    double ringPos = Math.abs(Math.sqrt(ro) - 0.80);
                    double ridge = Math.max(0.0, 1.0 - ringPos * 4.5);
                    double lit = 0.42 - 0.34 * ox - 0.32 * oy + 0.24 * ridge;
                    if (faceted && ((x + y) % 5 == 0)) lit += 0.14;
                    b.set(x, y, quantize(lit, metal, x, y, true));
                }
            }
        }
        // Bright specular streak on upper-left band curve
        b.quadCurve(13, 21, 16, 17, 21, 16, 0.7, WHITE);
        return b;
    }

    private static PixelCanvas48 ringGlow() {
        PixelCanvas48 c = create();
        PixelCanvas48 band = drawBandBase(GOLD, false);
        band.outline4(INK);
        c.blit(band);

        // Radiant sunlit amber cabochon + warm golden rays
        PixelCanvas48 gem = create();
        gem.shadeEllipsoid(24, 15, 6.2, 5.4, GOLD, false);
        gem.shadeEllipsoid(24, 15, 4.6, 4.0, ORANGE, false);
        gem.fillCircle(23, 14, 2.2, GOLD[0]);
        gem.set(22, 13, WHITE);
        gem.outline4(INK);
        c.blit(gem);

        c.sparkle(24, 6, 3, GOLD[0]);
        c.sparkle(36, 14, 2, ORANGE[0]);
        c.sparkle(12, 14, 2, GOLD[0]);
        return c;
    }

    private static PixelCanvas48 ringMagnet() {
        PixelCanvas48 c = create();
        PixelCanvas48 band = drawBandBase(STEEL, false);
        band.outline4(INK);
        c.blit(band);

        // Iconic horseshoe magnet crest with red/blue magnetic poles & cyan pull sparks
        PixelCanvas48 mag = create();
        mag.shadeCylinderV(17, 10, 4, 8, RED, false);
        mag.shadeCylinderV(27, 10, 4, 8, BLUE, false);
        mag.fillRect(17, 15, 14, 4, STEEL[2]);
        mag.hline(18, 30, 15, STEEL[0]);
        mag.fillRect(17, 9, 4, 2, WHITE);
        mag.fillRect(27, 9, 4, 2, WHITE);
        mag.outline4(INK);
        c.blit(mag);

        c.sparkle(24, 7, 3, ICE[1]);
        c.set(13, 9, ICE[0]);
        c.set(35, 9, ICE[0]);
        return c;
    }

    private static PixelCanvas48 ringRuby() {
        PixelCanvas48 c = create();
        PixelCanvas48 band = drawBandBase(GOLD, false);
        band.outline4(INK);
        c.blit(band);

        // Prong-set faceted diamond-cut crimson ruby
        PixelCanvas48 gem = create();
        int[] rx = {24, 30, 28, 20, 18};
        int[] ry = {9, 14, 20, 20, 14};
        gem.shadePoly(rx, ry, RED, -0.65, -0.70, false);
        gem.line(20, 14, 28, 14, RED[0]);
        gem.line(24, 10, 21, 14, WHITE);
        gem.set(22, 12, WHITE);
        // 4 gold bezel prongs
        gem.fillRect(18, 13, 2, 2, GOLD[0]);
        gem.fillRect(29, 13, 2, 2, GOLD[1]);
        gem.fillRect(19, 19, 2, 2, GOLD[2]);
        gem.fillRect(28, 19, 2, 2, GOLD[3]);
        gem.outline4(INK);
        c.blit(gem);

        c.sparkle(31, 9, 2, RED[0]);
        return c;
    }

    private static PixelCanvas48 ringCrabshell() {
        PixelCanvas48 c = create();
        // Heavy armoured coral-bronze ridged shell band
        PixelCanvas48 band = drawBandBase(COPPER, true);
        // Carved carapace ridge notches
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3.0;
            int rx = (int) Math.round(24 + Math.cos(a) * 11.5);
            int ry = (int) Math.round(27.5 + Math.sin(a) * 9.5);
            band.set(rx, ry, COPPER[4]);
            band.set(rx, ry - 1, COPPER[0]);
        }
        band.outline4(INK);
        c.blit(band);

        // Shielded coral-shell dome crest
        PixelCanvas48 shell = create();
        shell.shadeEllipsoid(24, 15, 7.2, 5.2, CLAY, true);
        shell.line(20, 12, 20, 19, CLAY[4]);
        shell.line(24, 10, 24, 19, CLAY[4]);
        shell.line(28, 12, 28, 19, CLAY[4]);
        shell.set(22, 12, WHITE);
        shell.outline4(INK);
        c.blit(shell);
        return c;
    }

    private static PixelCanvas48 ringVampire() {
        PixelCanvas48 c = create();
        // Gothic dark obsidian silver-edged band
        PixelCanvas48 band = drawBandBase(OBSIDIAN, false);
        band.outline4(INK);
        c.blit(band);

        // Twin silver fangs clasping a glowing blood-garnet teardrop
        PixelCanvas48 crest = create();
        int[] gx = {24, 29, 24, 19};
        int[] gy = {8, 15, 22, 15};
        crest.shadePoly(gx, gy, RED, -0.7, -0.6, false);
        crest.set(23, 12, WHITE);
        crest.set(22, 14, BERRY[0]);
        // Twin fangs flanking left & right
        crest.fillPoly(new int[]{16, 20, 19}, new int[]{11, 14, 19}, IRON[1]);
        crest.fillPoly(new int[]{32, 28, 29}, new int[]{11, 14, 19}, IRON[2]);
        crest.set(17, 12, WHITE);
        crest.outline4(INK);
        c.blit(crest);

        c.sparkle(24, 7, 2, RED[0]);
        return c;
    }

    private static PixelCanvas48 ringSavage() {
        PixelCanvas48 c = create();
        // Burnished bronze band with twin swept emerald speed-wings!
        PixelCanvas48 band = drawBandBase(GOLD, false);
        band.outline4(INK);
        c.blit(band);

        PixelCanvas48 wings = create();
        // Left & right swept aerodynamic wings
        wings.shadePoly(new int[]{23, 14, 8, 13, 21}, new int[]{14, 10, 7, 16, 19}, LEAF, -0.7, -0.7, false);
        wings.shadePoly(new int[]{25, 34, 40, 35, 27}, new int[]{14, 10, 7, 16, 19}, LEAF, -0.5, -0.7, false);
        wings.line(10, 9, 21, 15, WHITE);
        wings.line(38, 9, 27, 15, LEAF[0]);
        // Central emerald stone
        wings.shadeEllipsoid(24, 16, 3.6, 3.6, LEAF, false);
        wings.set(23, 15, WHITE);
        wings.outline4(INK);
        c.blit(wings);
        return c;
    }

    private static PixelCanvas48 ringBurglar() {
        PixelCanvas48 c = create();
        // Ornate gilded signet ring with faceted sapphire jewel & star gleam
        PixelCanvas48 band = drawBandBase(GOLD, true);
        band.outline4(INK);
        c.blit(band);

        PixelCanvas48 signet = create();
        // Broad octagram gold signet bezel
        int[] bx = {18, 30, 32, 29, 19, 16};
        int[] by = {10, 10, 15, 20, 20, 15};
        signet.shadePoly(bx, by, GOLD, -0.7, -0.7, false);
        // Deep sapphire eye inset
        signet.shadeEllipsoid(24, 15, 4.6, 3.6, BLUE, false);
        signet.set(22, 14, WHITE);
        signet.set(25, 16, ICE[0]);
        signet.outline4(INK);
        c.blit(signet);

        c.sparkle(33, 9, 3, GOLD[0]);
        c.sparkle(14, 10, 2, ICE[0]);
        return c;
    }

    private static PixelCanvas48 ringIridium() {
        PixelCanvas48 c = create();
        // Legendary iridescent violet-iridium twin-rim band with radiant golden star crest!
        PixelCanvas48 band = drawBandBase(PURPLE, true);
        // Subtle iridescent cyan specular glint curving cleanly along bottom outer rim
        band.quadCurve(15, 36, 24, 39, 33, 36, 0.6, ICE[1]);
        band.outline4(INK);
        c.blit(band);

        // Radiant star-crowned iridium emblem
        PixelCanvas48 crest = create();
        int[] sx = {24, 27, 34, 28, 30, 24, 18, 20, 14, 21};
        int[] sy = {6, 12, 13, 17, 23, 19, 23, 17, 13, 12};
        crest.shadePoly(sx, sy, GOLD, -0.7, -0.7, false);
        crest.shadeEllipsoid(24, 15, 3.6, 3.4, PURPLE, false);
        crest.fillCircle(23, 14, 1.5, WHITE);
        crest.outline4(INK);
        c.blit(crest);

        c.sparkle(11, 11, 3, PURPLE[0]);
        c.sparkle(37, 11, 3, GOLD[0]);
        c.sparkle(24, 4, 2, WHITE);
        return c;
    }

    // ==================== WORLD STATION: 48x48 ADVENTURER'S GUILD BOUNTY HALL ====================

    /**
     * Native 48x48 pixel-art Adventurer's Guild Bounty Board & War Crest:
     * - Shingled crimson-slate canopy roof crowned with crossed steel swords & a golden shield crest
     * - Sturdy timber posts in stone footings with a pinned Slime Wanted poster & crimson Guild scroll
     * - Warm glowing brass lantern hanging under the right eave
     */
    static java.awt.image.BufferedImage guildOutpost48() {
        PixelCanvas48 c = create();

        // Subtle grounded contact shadow beneath timber posts
        c.fillEllipse(24, 43, 18, 3.2, 0x661C1626);

        // 1. Stone post footings + heavy vertical timber support legs (y: 22..44)
        PixelCanvas48 posts = create();
        posts.shadeCylinderV(7, 20, 5, 22, WOOD, false);
        posts.shadeCylinderV(36, 20, 5, 22, WOOD, false);
        // Stone plinth bases anchoring the posts
        posts.fillRoundRect(5, 39, 9, 5, 1, STONE[2]);
        posts.hline(6, 12, 39, STONE[0]);
        posts.hline(6, 12, 43, STONE[4]);
        posts.fillRoundRect(34, 39, 9, 5, 1, STONE[2]);
        posts.hline(35, 41, 39, STONE[0]);
        posts.hline(35, 41, 43, STONE[4]);
        // Lower timber crossbeam shelf
        posts.shadeCylinderH(11, 34, 26, 4, HARDWOOD, false);
        posts.outline4(INK);
        c.blit(posts);

        // 2. Framed dark oak Bounty Board backing (x: 10..37, y: 17..35)
        PixelCanvas48 board = create();
        board.fillRect(10, 17, 28, 18, HARDWOOD[3]);
        board.drawRect(10, 17, 28, 18, WOOD[2]);
        board.hline(11, 36, 18, WOOD[0]);
        board.hline(11, 36, 33, HARDWOOD[4]);
        // Cork/plank recessed posting surface
        for (int y = 19; y <= 32; y++) {
            int rowCol = (y % 4 == 0) ? HARDWOOD[4] : HARDWOOD[2];
            board.hline(12, 35, y, rowCol);
        }

        // Left: Cream "WANTED: SLIME" parchment poster with red pin & tiny green slime icon!
        board.fillRect(14, 20, 10, 11, PARCHMENT[1]);
        board.hline(14, 23, 20, PARCHMENT[0]);
        board.hline(14, 23, 30, PARCHMENT[3]);
        board.vline(23, 20, 30, PARCHMENT[3]);
        board.fillRect(18, 19, 2, 2, RED[2]); // red wax thumbtack
        board.set(18, 19, RED[0]);
        // Tiny green slime silhouette drawn on wanted poster
        board.fillRect(16, 24, 6, 4, LEAF[2]);
        board.hline(17, 20, 23, LEAF[1]);
        board.set(17, 25, INK);
        board.set(20, 25, INK);
        board.hline(15, 22, 29, HARDWOOD[3]); // text line

        // Right: Crimson Guild Bounty Seal scroll with gold ribbon & sword mark
        board.fillRect(26, 20, 8, 11, PARCHMENT[0]);
        board.hline(26, 33, 30, PARCHMENT[3]);
        board.vline(33, 20, 30, PARCHMENT[3]);
        board.fillRect(29, 19, 2, 2, GOLD[1]); // gold pin
        board.hline(27, 32, 23, HARDWOOD[3]);
        board.hline(27, 31, 25, HARDWOOD[3]);
        board.hline(27, 32, 27, HARDWOOD[3]);
        board.fillCircle(31, 29, 1.5, RED[2]); // scarlet wax seal
        board.set(30, 28, RED[0]);
        board.outline4(INK);
        c.blit(board);

        // 3. Pitched shingled crimson-wood canopy roof overhanging the board (y: 8..18)
        PixelCanvas48 roof = create();
        int[] rx = {24, 44, 42, 6, 4};
        int[] ry = {7, 15, 19, 19, 15};
        roof.shadePoly(rx, ry, RED, -0.5, -0.8, true);
        // Horizontal shingle courses + staggered tile seams
        for (int row = 0; row < 3; row++) {
            int sy = 11 + row * 3;
            for (int x = 6; x <= 41; x++) {
                if (!roof.isOpaque(x, sy)) continue;
                roof.set(x, sy, RED[4]);
                if (roof.isOpaque(x, sy - 1) && ((x + row * 3) % 5 == 0)) {
                    roof.set(x, sy - 1, RED[3]);
                }
            }
        }
        // Timber fascia beam trim along bottom eave of roof
        roof.fillRect(5, 17, 38, 3, WOOD[2]);
        roof.hline(6, 41, 17, GOLD[1]);
        roof.hline(6, 41, 19, HARDWOOD[4]);
        roof.outline4(INK);
        c.blit(roof);

        // 4. Guild Emblem on Roof Peak: Crossed Steel Broadswords + Golden Crest Shield!
        PixelCanvas48 crest = create();
        // Crossed diagonal broadswords behind shield
        crest.thickLine(15, 3, 33, 15, 1.2, STEEL[1]);
        crest.line(15, 3, 32, 14, WHITE);
        crest.thickLine(33, 3, 15, 15, 1.2, STEEL[2]);
        crest.line(32, 3, 16, 14, STEEL[0]);
        // Gold hilts at bottom corners
        crest.fillRect(14, 13, 3, 3, GOLD[1]);
        crest.fillRect(31, 13, 3, 3, GOLD[2]);
        // Central golden heraldic shield plaque
        int[] sx = {19, 29, 29, 24, 19};
        int[] sy = {5, 5, 12, 16, 12};
        crest.shadePoly(sx, sy, GOLD, -0.6, -0.7, false);
        // Crimson inner chevron on crest shield
        crest.fillPoly(new int[]{21, 27, 24}, new int[]{7, 7, 13}, RED[2]);
        crest.set(23, 8, WHITE);
        crest.outline4(INK);
        c.blit(crest);

        // 5. Small warm glowing iron lantern hanging beneath the right eave
        PixelCanvas48 lantern = create();
        lantern.vline(40, 19, 21, COAL[2]);
        lantern.fillRect(38, 21, 5, 6, ORANGE[1]);
        lantern.fillRect(39, 22, 3, 4, GOLD[0]);
        lantern.set(40, 23, WHITE);
        lantern.hline(38, 42, 21, COAL[1]);
        lantern.hline(38, 42, 26, COAL[3]);
        lantern.outline4(INK);
        c.blit(lantern);

        return c.toImage();
    }
}
