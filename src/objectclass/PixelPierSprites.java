package objectclass;

import java.awt.image.BufferedImage;

/**
 * Brand-new native 48x48 and 96x96 coastal pixel-art assets for the Seaside Fishing Pier & Harbor:
 * - Weathered oak pier deck tiles (mid, left/right rail edges, south piling edge, corners, pilings-in-water)
 * - Mooring bollard with coiled rope, glowing nautical pier lantern post, iced fish crate, bait barrel, signpost
 * - 96x96 Seaside Bait & Tackle Stall (striped awning + fresh catch counter)
 * - 96x96 Wooden Coastal Fishing Boat (planked skiff with bench thwarts, oars & folded net)
 */
final class PixelPierSprites {
    private static final int INK = PixelCanvas48.INK;
    private static final int WHITE = PixelCanvas48.WHITE;

    // Warm sun-bleached driftwood / dock oak ramp
    private static final int[] DOCK = {0xFFE8C496, 0xFFCFA06B, 0xFFA47244, 0xFF73492D, 0xFF472A1E};
    private static final int[] PILING = {0xFFC89E72, 0xFF9F7148, 0xFF724B30, 0xFF4D2F22, 0xFF2F1C18};
    private static final int[] SEA = {0xFFB4ECFF, 0xFF66B9F2, 0xFF3A88D6, 0xFF245CA6, 0xFF173A72};
    private static final int[] FOAM = {0xFFFFFFFF, 0xFFE6FAFF, 0xFFB8EAFC, 0xFF7AC6EC, 0xFF4A92C8};
    private static final int[] ROPE = {0xFFF6E2B0, 0xFFD9B674, 0xFFB2884A, 0xFF7F5A32, 0xFF523722};
    private static final int[] AWNING_BLUE = {0xFFAEE2FF, 0xFF56A8E8, 0xFF2E6EC2, 0xFF1E488A, 0xFF142D5C};
    private static final int[] AWNING_CREAM = {0xFFFFFDF0, 0xFFF5EBD0, 0xFFD8C6A0, 0xFFA6906C, 0xFF6E5C46};
    private static final int[] IRON = PixelCanvas48.IRON;
    private static final int[] GOLD = PixelCanvas48.GOLD;
    private static final int[] ORANGE = PixelCanvas48.ORANGE;
    private static final int[] RED = PixelCanvas48.RED;
    private static final int[] TEAL = PixelCanvas48.TEAL;

    private PixelPierSprites() {}

    /** Walkable wooden pier deck tile: mode 0=mid, 1=leftRail, 2=rightRail, 3=southEdge, 4=cornerSW, 5=cornerSE. */
    static BufferedImage pierDeckTile(int mode) {
        PixelCanvas48 c = PixelCanvas48.create();
        c.fillRect(0, 0, 48, 48, DOCK[4]);

        boolean leftEdge = (mode == 1 || mode == 4);
        boolean rightEdge = (mode == 2 || mode == 5);
        boolean southEdge = (mode == 3 || mode == 4 || mode == 5);

        int xStart = 0;
        int xEnd = 47;
        int plankBottom = southEdge ? 38 : 47;

        // Horizontal weathered oak planks (6px tall boards with staggered joints & wood grain)
        for (int row = 0; row < 8; row++) {
            int y0 = row * 6;
            if (y0 > plankBottom) break;
            int y1 = Math.min(plankBottom, y0 + 4);
            int jointX = ((row * 19 + 11) % 34) + 7;
            for (int y = y0; y <= y1; y++) {
                int tone = (y == y0) ? DOCK[1] : (y == y1 ? DOCK[3] : DOCK[2]);
                if (row % 3 == 0 && y == y0 + 1) tone = DOCK[0];
                for (int x = xStart; x <= xEnd; x++) {
                    int pxCol = tone;
                    if (x == jointX) pxCol = DOCK[4];
                    else if (x == jointX + 1 && y > y0) pxCol = DOCK[1];
                    else if (((x * 7 + row * 13) & 15) == 0 && y == y0 + 2) pxCol = DOCK[3];
                    c.set(x, y, pxCol);
                }
            }
            // Plank gap seam
            if (y1 + 1 <= plankBottom) {
                for (int x = xStart; x <= xEnd; x++) {
                    c.set(x, y1 + 1, (x % 6 == 0) ? INK : DOCK[4]);
                }
            }
            // Recessed bronze nail heads near plank joints
            if (y0 + 2 <= plankBottom) {
                if (jointX - 2 >= xStart) c.set(jointX - 2, y0 + 2, DOCK[4]);
                if (jointX + 2 <= xEnd) c.set(jointX + 2, y0 + 2, DOCK[4]);
            }
        }

        // Flush heavy side edge curbing beams (zero fake water baked in so edges blend with both sand & sea)
        if (leftEdge) {
            c.fillRect(0, 0, 5, plankBottom + 1, DOCK[2]);
            c.vline(0, 0, plankBottom, INK);
            c.vline(1, 0, plankBottom, DOCK[0]);
            c.vline(4, 0, plankBottom, DOCK[4]);
            // Sturdy bolted curb posts
            c.fillRect(0, 6, 6, 6, PILING[2]);
            c.fillRect(1, 7, 4, 2, PILING[0]);
            c.drawRect(0, 6, 6, 6, INK);
            c.fillRect(0, 24, 6, 6, PILING[2]);
            c.fillRect(1, 25, 4, 2, PILING[0]);
            c.drawRect(0, 24, 6, 6, INK);
        }
        if (rightEdge) {
            c.fillRect(43, 0, 5, plankBottom + 1, DOCK[2]);
            c.vline(43, 0, plankBottom, DOCK[4]);
            c.vline(46, 0, plankBottom, DOCK[0]);
            c.vline(47, 0, plankBottom, INK);
            c.fillRect(42, 6, 6, 6, PILING[2]);
            c.fillRect(43, 7, 4, 2, PILING[0]);
            c.drawRect(42, 6, 6, 6, INK);
            c.fillRect(42, 24, 6, 6, PILING[2]);
            c.fillRect(43, 25, 4, 2, PILING[0]);
            c.drawRect(42, 24, 6, 6, INK);
        }

        // South overhang front timber fascia beam (cleanly connects to transparent submerged pilings on the row below)
        if (southEdge) {
            c.fillRect(0, 39, 48, 9, PILING[2]);
            c.hline(0, 47, 39, DOCK[0]);
            c.hline(0, 47, 40, PILING[1]);
            c.hline(0, 47, 44, PILING[3]);
            c.hline(0, 47, 45, PILING[4]);
            c.hline(0, 47, 46, PILING[4]);
            c.hline(0, 47, 47, INK);
            if (leftEdge) c.vline(0, 39, 47, INK);
            if (rightEdge) c.vline(47, 39, 47, INK);
            // Forged iron strap bracket centered above the timber piling below
            c.fillRect(21, 40, 6, 6, IRON[2]);
            c.fillRect(22, 41, 4, 2, IRON[0]);
            c.drawRect(21, 40, 6, 6, INK);
            c.set(23, 43, IRON[4]);
        }
        return c.toImage();
    }

    /** Transparent submerged heavy pier piling, cast overhang shadow & lapping sea foam drawn over real ocean water. */
    static BufferedImage pierPilingsWater48() {
        PixelCanvas48 c = PixelCanvas48.create();
        // Soft translucent navy cast shadow beneath the pier deck overhang
        for (int y = 0; y < 6; y++) {
            int alpha = (6 - y) * 14;
            int col = (alpha << 24) | 0x0E2B54;
            for (int x = 0; x < 48; x++) {
                c.set(x, y, col);
            }
        }
        // Single sturdy 10px-wide vertical oak dock piling centered per 48px pier span
        int px = 19;
        int pw = 10;
        // Soft underwater piling shadow reflection beneath waterline
        for (int y = 21; y < 29; y++) {
            int alpha = Math.max(0, 74 - (y - 21) * 9);
            int col = (alpha << 24) | 0x0C264A;
            for (int x = px; x < px + pw; x++) {
                c.set(x, y, col);
            }
        }
        c.shadeCylinderV(px, 0, pw, 20, PILING, false);
        // Vertical timber wood-grain crevices
        c.vline(px + 2, 1, 15, PILING[3]);
        c.vline(px + 6, 3, 14, PILING[4]);
        // Crisp ink side edges
        c.vline(px - 1, 0, 19, INK);
        c.vline(px + pw, 0, 19, INK);
        // Sea-moss & damp barnacle tide line
        c.hline(px, px + pw - 1, 15, PixelCanvas48.MOSS[2]);
        c.hline(px, px + pw - 1, 16, PixelCanvas48.MOSS[3]);
        c.hline(px, px + pw - 1, 17, PILING[4]);
        // Crisp white ocean sea-foam collar lapping around the piling base
        c.hline(px - 3, px + pw + 2, 18, FOAM[1]);
        c.hline(px - 2, px + pw + 1, 19, WHITE);
        c.hline(px - 4, px + pw + 3, 20, FOAM[2]);
        c.hline(px - 2, px + pw + 1, 21, FOAM[3]);
        return c.toImage();
    }

    /** Heavy wooden mooring bollard with iron cap & coiled hemp rope (48x48). */
    static BufferedImage pierBollard48() {
        PixelCanvas48 c = PixelCanvas48.create();
        // Coiled hemp rope lying at base
        PixelCanvas48 rope = PixelCanvas48.create();
        rope.shadeEllipsoid(24, 37, 13.0, 5.5, ROPE, false);
        rope.shadeEllipsoid(24, 35, 10.5, 4.2, ROPE, false);
        rope.fillEllipse(24, 35, 6.2, 2.4, ROPE[4]);
        rope.outline4(INK);
        c.blit(rope);

        // Thick weathered mooring post
        PixelCanvas48 post = PixelCanvas48.create();
        post.shadeCylinderV(17, 15, 14, 21, PILING, true);
        // Rope turns wrapped tightly around middle of post
        for (int y : new int[]{24, 27, 30}) {
            post.shadeCylinderH(16, y, 16, 3, ROPE, false);
            post.hline(16, 31, y + 2, ROPE[4]);
        }
        // Domed forged iron cap + side cleats
        post.shadeCylinderH(13, 17, 22, 4, IRON, false);
        post.shadeEllipsoid(24, 15, 8.2, 3.6, IRON, false);
        post.set(21, 13, WHITE);
        post.outline4(INK);
        c.blit(post);
        return c.toImage();
    }

    /** Nautical wooden pier lantern post with glowing amber harbor lamp (48x48). */
    static BufferedImage pierLanternPost48() {
        PixelCanvas48 c = PixelCanvas48.create();
        // Timber post + hanging bracket arm
        PixelCanvas48 post = PixelCanvas48.create();
        post.shadeCylinderV(19, 10, 8, 33, PILING, true);
        post.shadeEllipsoid(23, 42, 7.2, 2.8, PILING, false);
        post.shadeCylinderH(17, 10, 19, 4, PILING, false);
        post.outline4(INK);
        c.blit(post);

        // Hanging glowing nautical brass/iron lantern
        PixelCanvas48 lamp = PixelCanvas48.create();
        lamp.shadePoly(new int[]{27, 37, 39, 25}, new int[]{14, 14, 18, 18}, IRON, -0.7, -0.7, false);
        lamp.fillRect(27, 18, 10, 11, ORANGE[1]);
        lamp.fillRect(29, 19, 6, 9, GOLD[0]);
        lamp.fillRect(31, 21, 2, 5, WHITE);
        lamp.vline(27, 18, 28, IRON[3]);
        lamp.vline(36, 18, 28, IRON[4]);
        lamp.fillRect(26, 29, 12, 3, IRON[3]);
        lamp.outline4(INK);
        c.blit(lamp);
        c.sparkle(32, 22, 2, GOLD[0]);
        return c.toImage();
    }

    /** Slatted wooden harbor crate packed with sparkling ice & fresh sea fish (48x48). */
    static BufferedImage pierFishCrate48() {
        PixelCanvas48 c = PixelCanvas48.create();
        // Slatted wooden crate body
        PixelCanvas48 box = PixelCanvas48.create();
        box.shadeCylinderV(7, 18, 34, 24, DOCK, true);
        box.hline(7, 40, 25, DOCK[4]);
        box.hline(7, 40, 33, DOCK[4]);
        box.vline(11, 18, 41, DOCK[3]);
        box.vline(36, 18, 41, DOCK[4]);
        // Crushed sparkling ice bed inside top of crate
        box.fillRect(9, 14, 30, 8, FOAM[1]);
        box.hline(9, 38, 14, WHITE);
        box.outline4(INK);
        c.blit(box);

        // 3 fresh gleaming sea fish peeking out of the ice
        PixelCanvas48 fish = PixelCanvas48.create();
        fish.shadeEllipsoid(16, 14, 6.2, 3.8, PixelCanvas48.BLUE, false);
        fish.set(13, 13, WHITE);
        fish.shadeEllipsoid(26, 13, 6.5, 4.0, RED, false);
        fish.set(23, 12, WHITE);
        fish.shadeEllipsoid(33, 16, 5.2, 3.2, IRON, false);
        fish.set(31, 15, WHITE);
        fish.outline4(INK);
        c.blit(fish);
        return c.toImage();
    }

    /** Coopered wooden bait barrel with draped fishing net & resting angling rod (48x48). */
    static BufferedImage pierBaitBarrel48() {
        PixelCanvas48 c = PixelCanvas48.create();
        PixelCanvas48 barrel = PixelCanvas48.create();
        barrel.shadeCylinderV(10, 15, 24, 26, DOCK, true);
        for (int sx : new int[]{15, 20, 25, 30}) barrel.vline(sx, 16, 40, DOCK[4]);
        barrel.shadeCylinderH(10, 21, 24, 3, IRON, false);
        barrel.shadeCylinderH(10, 33, 24, 3, IRON, false);
        barrel.shadeEllipsoid(22, 15, 12.0, 3.8, DOCK, false);
        barrel.fillEllipse(22, 15, 9.5, 2.2, SEA[3]);
        barrel.fillEllipse(21, 15, 6.0, 1.2, SEA[1]);
        // Draped teal fishing net corner on left
        barrel.shadePoly(new int[]{10, 20, 16, 8}, new int[]{17, 18, 30, 27}, TEAL, -0.7, -0.7, false);
        barrel.outline4(INK);
        c.blit(barrel);

        // Slender bamboo fishing rod leaning against right side of barrel
        PixelCanvas48 rod = PixelCanvas48.create();
        rod.shadeCapsule(33, 41, 41, 6, 1.4, ROPE, false);
        rod.vline(41, 8, 22, IRON[0]);
        rod.fillCircle(41, 24, 2.4, RED[2]);
        rod.set(40, 23, WHITE);
        rod.outline4(INK);
        c.blit(rod);
        return c.toImage();
    }

    /** Coastal weathered harbor signpost with painted turquoise & gold fish emblem (48x48). */
    static BufferedImage pierSignpost48() {
        PixelCanvas48 c = PixelCanvas48.create();
        PixelCanvas48 post = PixelCanvas48.create();
        post.shadeCylinderV(21, 8, 6, 35, PILING, false);
        post.shadeEllipsoid(24, 42, 6.2, 2.2, PILING, false);
        post.outline4(INK);
        c.blit(post);

        // Wide painted harbor signboard
        PixelCanvas48 board = PixelCanvas48.create();
        board.shadeCylinderV(7, 11, 34, 18, DOCK, true);
        board.drawRect(9, 13, 30, 14, DOCK[4]);
        board.fillRect(10, 14, 28, 12, SEA[4]);
        // Crisp painted turquoise/gold fish silhouette on sign
        board.fillPoly(new int[]{15, 19, 15}, new int[]{17, 20, 23}, TEAL[1]);
        board.shadeEllipsoid(26, 20, 7.5, 4.2, TEAL, false);
        board.fillCircle(30, 19, 1.3, WHITE);
        board.set(30, 19, INK);
        board.outline4(INK);
        c.blit(board);
        return c.toImage();
    }

    /** Native 96x96 Seaside Bait & Tackle Stall (striped blue/cream awning, tackle counter & catch). */
    static BufferedImage pierShack96() {
        Canvas c = new Canvas(96, 96);

        // Wooden counter base & back posts
        Canvas base = new Canvas(96, 96);
        // Back wall interior shadow
        base.fillRect(12, 34, 72, 32, 0xFF282032);
        // Side timber support pillars
        base.shadeRectV(10, 32, 8, 56, PILING);
        base.shadeRectV(78, 32, 8, 56, PILING);
        // Front weathered timber shop counter (y=58..88)
        base.shadeRectV(10, 58, 76, 30, DOCK);
        for (int y : new int[]{66, 74, 82}) base.hline(12, 83, y, DOCK[4]);
        // Countertop overhang shelf
        base.shadeRectV(8, 54, 80, 6, DOCK);
        base.hline(8, 87, 54, DOCK[0]);
        base.hline(8, 87, 59, INK);
        // Hanging glass nautical buoy floats under awning
        base.fillCircle(26, 42, 4, TEAL[1]); base.set(25, 40, WHITE);
        base.fillCircle(40, 40, 4, ORANGE[1]); base.set(39, 38, WHITE);
        // Fresh fish platter & bait jar displayed on counter!
        base.fillEllipse(34, 53, 12, 4, IRON[1]);
        base.fillEllipse(32, 52, 6, 3, RED[2]);
        base.fillEllipse(38, 52, 5, 3, PixelCanvas48.BLUE[2]);
        base.fillRect(58, 46, 12, 9, GOLD[2]);
        base.hline(58, 69, 46, GOLD[0]);
        // Painted harbor fish plaque centered on counter front
        base.fillRect(36, 65, 24, 15, SEA[4]);
        base.drawRect(36, 65, 24, 15, GOLD[2]);
        base.fillEllipse(49, 72, 6, 3, TEAL[1]);
        base.fillRect(41, 71, 3, 3, TEAL[1]);
        base.set(52, 71, WHITE);
        base.outline4(INK);
        c.blit(base);

        // Classic blue-and-cream striped scalloped nautical canvas awning (y=10..38)
        Canvas awning = new Canvas(96, 96);
        int stripes = 8;
        for (int y = 10; y <= 37; y++) {
            double t = (y - 10.0) / 27.0;
            int x0 = (int) Math.round(12 - t * 6);
            int x1 = (int) Math.round(84 + t * 6);
            for (int x = x0; x <= x1; x++) {
                int sIdx = ((x - 6) * stripes) / 84;
                int[] ramp = (sIdx % 2 == 0) ? AWNING_BLUE : AWNING_CREAM;
                // Scalloped hanging awning trim along bottom
                if (y >= 33) {
                    int localX = ((x - 6) * stripes) % 84;
                    double dx = (localX - 42.0) / 42.0;
                    if (y > 37 - Math.round(dx * dx * 4.0)) continue;
                }
                double lit = 0.72 - 0.36 * t - 0.14 * ((x - 48.0) / 44.0);
                awning.set(x, y, quantize(lit, ramp, x, y));
            }
        }
        // Wooden roof ridge cap
        awning.shadeRectV(12, 8, 72, 4, PILING);
        awning.outline4(INK);
        c.blit(awning);
        return c.toImage();
    }

    /** Native 96x96 wooden coastal fishing boat (planked skiff with thwarts, oars & folded net). */
    static BufferedImage fishingBoat96() {
        Canvas c = new Canvas(96, 96);

        // Soft animated-look white water wake ring around hull
        c.fillEllipse(48, 56, 41, 19, FOAM[2]);
        c.fillEllipse(48, 55, 38, 16, FOAM[0]);

        // Curved wooden skiff hull (horizontal side-3/4 view pointing west-left)
        Canvas boat = new Canvas(96, 96);
        for (int y = 28; y <= 70; y++) {
            double ny = (y - 49.0) / 20.0;
            double halfW = 38.0 * Math.sqrt(Math.max(0.0, 1.0 - ny * ny * 0.85));
            if (y < 42) halfW *= 0.96;
            for (int x = (int) Math.round(48 - halfW); x <= (int) Math.round(48 + halfW); x++) {
                double nx = (x - 48.0) / Math.max(1.0, halfW);
                // Hollow dark interior vs outer planked hull sides
                double inX = (x - 48.0) / 31.0;
                double inY = (y - 43.0) / 11.5;
                if (inX * inX + inY * inY <= 1.0 && y < 56) {
                    int col = (y % 4 == 0) ? PILING[4] : PILING[3];
                    boat.set(x, y, col);
                } else {
                    double lit = 0.56 - 0.34 * ny - 0.20 * nx;
                    if (y % 5 == 0) lit -= 0.15; // horizontal hull planking seams
                    boat.set(x, y, quantize(lit, DOCK, x, y));
                }
            }
        }
        // Gunwale wooden rim highlight along upper bow/stern
        for (int x = 14; x <= 82; x++) {
            double nx = (x - 48.0) / 36.0;
            int ry = (int) Math.round(53 + Math.sqrt(Math.max(0.0, 1.0 - nx * nx)) * 5.0);
            boat.set(x, ry, DOCK[0]);
            boat.set(x, ry + 1, DOCK[4]);
        }
        // 3 wooden seating bench thwarts across interior
        for (int bx : new int[]{30, 48, 66}) {
            boat.shadeRectV(bx - 3, 35, 7, 17, DOCK);
            boat.vline(bx - 4, 35, 51, INK);
            boat.vline(bx + 4, 35, 51, INK);
        }
        // Folded turquoise fishing net & coil of rope in bow
        boat.fillEllipse(24, 44, 6, 4, TEAL[2]);
        boat.fillEllipse(23, 43, 4, 2, TEAL[0]);
        boat.fillEllipse(73, 44, 4, 3, ROPE[1]);
        // Crossed wooden oars resting inside boat
        for (int i = 0; i <= 36; i++) {
            int ox = 28 + i;
            int oy = 47 - i / 6;
            boat.set(ox, oy, ROPE[0]);
            boat.set(ox, oy + 1, ROPE[3]);
        }
        boat.fillEllipse(65, 41, 6, 3, DOCK[1]);
        boat.outline4(INK);
        c.blit(boat);
        return c.toImage();
    }

    private static int quantize(double lit, int[] ramp, int x, int y) {
        double clamped = Math.max(0.0, Math.min(1.0, lit));
        int idx = (int) Math.round((1.0 - clamped) * (ramp.length - 1));
        return ramp[Math.max(0, Math.min(ramp.length - 1, idx))];
    }

    private static final class Canvas {
        final int w, h;
        final int[] px;

        Canvas(int w, int h) { this.w = w; this.h = h; this.px = new int[w * h]; }
        void set(int x, int y, int c) { if (x >= 0 && y >= 0 && x < w && y < h) px[y * w + x] = c; }
        boolean isOpaque(int x, int y) { return x >= 0 && y >= 0 && x < w && y < h && (px[y * w + x] >>> 24) != 0; }
        void blit(Canvas s) { for (int i = 0; i < px.length; i++) if ((s.px[i] >>> 24) != 0) px[i] = s.px[i]; }
        void hline(int x0, int x1, int y, int c) { for (int x = x0; x <= x1; x++) set(x, y, c); }
        void vline(int x, int y0, int y1, int c) { for (int y = y0; y <= y1; y++) set(x, y, c); }
        void fillRect(int x, int y, int rw, int rh, int c) {
            for (int yy = y; yy < y + rh; yy++) for (int xx = x; xx < x + rw; xx++) set(xx, yy, c);
        }
        void drawRect(int x, int y, int rw, int rh, int c) {
            hline(x, x + rw - 1, y, c); hline(x, x + rw - 1, y + rh - 1, c);
            vline(x, y, y + rh - 1, c); vline(x + rw - 1, y, y + rh - 1, c);
        }
        void shadeRectV(int x0, int y0, int rw, int rh, int[] ramp) {
            for (int y = y0; y < y0 + rh; y++) {
                double vf = (double) (y - y0) / Math.max(1, rh - 1);
                for (int x = x0; x < x0 + rw; x++) {
                    double hf = (double) (x - x0) / Math.max(1, rw - 1);
                    set(x, y, quantize(0.72 - 0.34 * hf - 0.24 * vf, ramp, x, y));
                }
            }
        }
        void fillCircle(int cx, int cy, int r, int c) { fillEllipse(cx, cy, r, r, c); }
        void fillEllipse(double cx, double cy, double rx, double ry, int c) {
            for (int y = Math.max(0, (int) Math.floor(cy - ry - 1)); y <= Math.min(h - 1, (int) Math.ceil(cy + ry + 1)); y++)
                for (int x = Math.max(0, (int) Math.floor(cx - rx - 1)); x <= Math.min(w - 1, (int) Math.ceil(cx + rx + 1)); x++) {
                    double dx = (x - cx) / rx, dy = (y - cy) / ry;
                    if (dx * dx + dy * dy <= 1.0) set(x, y, c);
                }
        }
        void outline4(int ink) {
            boolean[] mark = new boolean[w * h];
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++)
                if (!isOpaque(x, y) && (isOpaque(x - 1, y) || isOpaque(x + 1, y) || isOpaque(x, y - 1) || isOpaque(x, y + 1)))
                    mark[y * w + x] = true;
            for (int i = 0; i < mark.length; i++) if (mark[i]) px[i] = ink;
        }
        BufferedImage toImage() {
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            img.setRGB(0, 0, w, h, px, 0, w);
            return img;
        }
    }
}
