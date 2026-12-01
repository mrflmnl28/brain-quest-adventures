package my2dgame;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Random;

import tiles.Tiles;
import ui.UIFont;
import ui.UIMotion;
import ui.UITheme;
import ui.UIThemeMap;

/**
 * Title backdrop: a slow tour of the real game maps. Every pixel comes from
 * /maps and /tiles; the camera pans, ambient particles drift, and biomes hand
 * over through a rolling fog reveal.
 */
public final class TitleScene {
    private static final int DESIGN_W = 960;
    private static final int DESIGN_H = 768;
    private static final int TILE = 48;
    private static final int PAD = 100;
    private static final int STRIP_W = DESIGN_W + PAD * 2;
    private static final int PAN_AMP = 70;
    private static final long HOLD_MS = 6_000L;
    private static final long TRANSITION_MS = 1_000L;
    private static final long SCENE_MS = HOLD_MS + TRANSITION_MS;
    private static final long CAPTION_MS = 4_000L;
    private static final long LOGO_INTRO_MS = 850L;

    private static final Color INK = new Color(0x2A1206);
    private static final Color DEEP = new Color(0x3A140A);
    private static final Color CREAM = new Color(0xFFF1C9);
    private static final Color GOLD = new Color(0xF5D34A);
    private static final Color GOLD_HI = new Color(0xFFE282);
    private static final Color GOLD_DARK = new Color(0x965E1C);
    private static final Color GRIP = new Color(0x7A382C);
    private static final Color WRAP = new Color(0x56241E);
    private static final Color STEEL = new Color(0xAABCCC);
    private static final Color STEEL_HI = new Color(0xECF6FC);
    private static final Color STEEL_LO = new Color(0x708496);

    private static final String[] BRAIN = {
            "....######....",
            "..##bbbbbb##..",
            ".#bbbbbbbbbb#.",
            "#bbhhbbbbhhbb#",
            "#bhhhhbbhhhhb#",
            "#bbhhbbbbhhbb#",
            "#bbbbbbbbbbbb#",
            "#bbffbbbbffbb#",
            "#bffffbbffffb#",
            "#bbffbbbbffbb#",
            ".#bbbbbbbbbb#.",
            "..##bbbbbb##..",
    };

    private enum Ambience { FOREST, WINTER, DESERT, CLIFF, CAVE }

    private static final class Mote {
        float x;
        float y;
        float speed;
        float drift;
        float phase;
        float size;
    }

    private static final class Scene {
        final int map;
        final int viewX;
        final int viewY;
        final String label;
        final String subtitle;
        final Ambience ambience;
        final Color tint;
        BufferedImage strip;
        Mote[] motes;

        Scene(int map, int viewX, int viewY, String label, String subtitle,
              Ambience ambience, Color tint) {
            this.map = map;
            this.viewX = viewX;
            this.viewY = viewY;
            this.label = label;
            this.subtitle = subtitle;
            this.ambience = ambience;
            this.tint = tint;
        }
    }

    private final Gamepanel gp;
    private final Scene[] scenes;
    private final BufferedImage scrimLayer;
    private final BufferedImage logoLayer;
    private final BufferedImage crestGlow;
    private final BufferedImage fogLayer;
    private final long born;
    private long introStart;

    private int current;
    private int previous = -1;
    private int previousOffset;
    private long sceneStart;
    private long transitionStart;
    /** Previous scene baked once per transition; blitting it is far cheaper
     *  than redrawing a full map, water and grade every frame. */
    private BufferedImage previousFrame;

    private Font titleFont;
    private Font subFont;

    public TitleScene(Gamepanel gp) {
        this.gp = gp;
        scenes = new Scene[]{
                new Scene(6, 480, 480, "DEEP FOREST", "Ancient river crossing",
                        Ambience.FOREST, new Color(60, 130, 50, 16)),
                new Scene(7, 120, 60, "FROSTPEAK", "The icebound pass",
                        Ambience.WINTER, new Color(130, 175, 220, 26)),
                new Scene(10, 300, 0, "SUNSCORCH DESERT", "The sunken ruins",
                        Ambience.DESERT, new Color(235, 170, 80, 26)),
                new Scene(9, 120, 0, "WINDWARD CLIFF", "The rope bridges",
                        Ambience.CLIFF, new Color(120, 105, 75, 20)),
                new Scene(8, 560, 1040, "EMBER CAVERN", "Below the roots",
                        Ambience.CAVE, new Color(150, 55, 18, 36)),
        };
        born = UIMotion.millis();
        introStart = born;
        sceneStart = born;
        for (Scene scene : scenes) {
            buildScene(scene);
        }
        scrimLayer = buildScrimLayer();
        fogLayer = buildFogLayer();
        loadFonts();
        logoLayer = buildLogoLayer();
        crestGlow = buildCrestGlow();
    }

    // ---------------------------------------------------------------- setup

    private void buildScene(Scene scene) {
        BufferedImage strip = new BufferedImage(STRIP_W, DESIGN_H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = strip.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        try {
            gp.tileM.drawView(g, scene.map, scene.viewX - PAD, scene.viewY,
                    STRIP_W, DESIGN_H, 0);
            if (gp.worldNodes != null) {
                gp.worldNodes.drawTreesForView(g, scene.map, scene.viewX - PAD, scene.viewY,
                        STRIP_W, DESIGN_H);
            }
            // Bake tint and vignette once across the whole pannable strip. A
            // 960px plate left interior borders that slid into view while the
            // camera panned; grading the full 1160px means no seams.
            g.drawImage(buildGrade(scene), 0, 0, null);
        } finally {
            g.dispose();
        }
        scene.strip = strip;
        scene.motes = buildMotes(scene);
    }

    private BufferedImage buildGrade(Scene scene) {
        BufferedImage img = new BufferedImage(STRIP_W, DESIGN_H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(scene.tint);
        g.fillRect(0, 0, STRIP_W, DESIGN_H);

        // Centre the falloff on the strip, not the viewport, and let the fade
        // reach zero off-strip. The pan then moves through a smooth field
        // instead of dragging a baked rectangle edge on screen.
        int vignette = scene.ambience == Ambience.CAVE ? 112 : 78;
        Color shade = new Color(28, 18, 12, vignette);
        RadialGradientPaint edge = new RadialGradientPaint(
                new Point2D.Float(STRIP_W / 2f, DESIGN_H / 2f), 1000f,
                new float[]{0.45f, 1f},
                new Color[]{new Color(28, 18, 12, 0), shade});
        g.setPaint(edge);
        g.fillRect(0, 0, STRIP_W, DESIGN_H);
        g.dispose();
        return img;
    }

    private Mote[] buildMotes(Scene scene) {
        Random rnd = new Random(700 + scene.map * 31L);
        int count = switch (scene.ambience) {
            case FOREST -> 26;
            case WINTER -> 84;
            case DESERT -> 56;
            case CLIFF -> 38;
            case CAVE -> 46;
        };
        Mote[] motes = new Mote[count];
        for (int i = 0; i < count; i++) {
            Mote m = new Mote();
            m.x = rnd.nextFloat() * (DESIGN_W + 160) - 80;
            m.y = rnd.nextFloat() * (DESIGN_H + 80) - 40;
            m.phase = rnd.nextFloat() * 6.283f;
            switch (scene.ambience) {
                case FOREST -> {
                    m.speed = 8f + rnd.nextFloat() * 16f;
                    m.drift = 6f + rnd.nextFloat() * 8f;
                    m.size = 2f;
                }
                case WINTER -> {
                    m.speed = 24f + rnd.nextFloat() * 48f;
                    m.drift = 4f + rnd.nextFloat() * 14f;
                    m.size = 1f + rnd.nextInt(3);
                }
                case DESERT -> {
                    m.speed = 90f + rnd.nextFloat() * 140f;
                    m.drift = 3f + rnd.nextFloat() * 5f;
                    m.size = 4f + rnd.nextFloat() * 9f;
                }
                case CLIFF -> {
                    m.speed = 110f + rnd.nextFloat() * 160f;
                    m.drift = 2f + rnd.nextFloat() * 4f;
                    m.size = 5f + rnd.nextFloat() * 9f;
                }
                case CAVE -> {
                    m.speed = 16f + rnd.nextFloat() * 28f;
                    m.drift = 3f + rnd.nextFloat() * 6f;
                    m.size = 1f + rnd.nextInt(2);
                }
            }
            motes[i] = m;
        }
        return motes;
    }

    private void loadFonts() {
        try (InputStream in = getClass().getResourceAsStream("/Font/PirataOne-Regular.ttf")) {
            if (in == null) {
                throw new IllegalStateException("font missing");
            }
            Font base = Font.createFont(Font.TRUETYPE_FONT, in);
            titleFont = base.deriveFont(Font.PLAIN, 120f);
            subFont = base.deriveFont(Font.PLAIN, 46f);
        } catch (Exception ex) {
            System.err.println("[TitleScene] display font fallback: " + ex.getMessage());
            titleFont = UIFont.at(96f);
            subFont = UIFont.at(40f);
        }
    }

    // ---------------------------------------------------------------- draw

    public void draw(Graphics2D g2, int screenW, int screenH, long now) {
        Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        advance(now);

        double sx = screenW / (double) DESIGN_W;
        double sy = screenH / (double) DESIGN_H;
        AffineTransform old = g2.getTransform();
        g2.scale(sx, sy);

        if (previous >= 0) {
            double p = UIMotion.clamp01((now - transitionStart) / (double) TRANSITION_MS);
            if (p >= 1.0) {
                previous = -1;
                previousFrame = null;
                drawSceneFull(g2, scenes[current], offsetFor(current, now - sceneStart), now, true);
            } else {
                drawSceneFullCached(g2, scenes[previous], previousOffset, now);
                drawReveal(g2, scenes[current], offsetFor(current, now - sceneStart), p, now);
            }
        } else {
            drawSceneFull(g2, scenes[current], offsetFor(current, now - sceneStart), now, true);
        }

        if (scrimLayer != null) {
            g2.drawImage(scrimLayer, 0, 470, null);
        }
        g2.setTransform(old);

        if (oldInterp != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
        }
    }

    private void advance(long now) {
        while (now - sceneStart >= SCENE_MS) {
            previous = current;
            previousFrame = null;
            previousOffset = offsetFor(previous, HOLD_MS);
            current = (current + 1) % scenes.length;
            sceneStart += SCENE_MS;
            transitionStart = sceneStart;
        }
    }

    private int offsetFor(int index, long elapsed) {
        // One full slow cycle per 10.5s hold: right, centre, left, centre.
        // Clamped so the camera rests on its start pose during hand-over.
        double seconds = Math.min(Math.max(0, elapsed), HOLD_MS) / 1000.0;
        double wave = Math.sin(seconds * (Math.PI * 2 / (HOLD_MS / 1000.0)) + index * 1.9);
        return PAD + (int) Math.round(wave * PAN_AMP);
    }

    public static long holdMillis() {
        return HOLD_MS;
    }

    public static long transitionMillis() {
        return TRANSITION_MS;
    }

    public static long sceneMillis() {
        return SCENE_MS;
    }

    public static long captionMillis() {
        return CAPTION_MS;
    }

    /** Test hook: camera offset for a scene at an elapsed time in its hold. */
    public int panOffset(int index, long elapsed) {
        return offsetFor(index, elapsed);
    }

    /** Replay the wordmark settle when the player returns to the menu. */
    public void replayIntro(long now) {
        introStart = now;
    }

    /**
     * Test hook: blit one baked strip at an explicit pan offset so captures can
     * cover both extremes without waiting through a whole tour cycle.
     */
    public void drawPanFrame(Graphics2D g2, int index, int offset, long now) {
        g2.drawImage(scenes[index].strip, -offset, 0, null);
        drawWater(g2, scenes[index], offset, now);
    }

    private void drawSceneFull(Graphics2D g2, Scene scene, int offset, long now, boolean alive) {
        int left = offset;
        g2.drawImage(scene.strip, -left, 0, null);
        drawWater(g2, scene, left, now);
        if (alive) {
            drawAmbience(g2, scene, now);
        }
    }

    /** Bake the outgoing scene once, then blit the finished frame each tick. */
    private void drawSceneFullCached(Graphics2D g2, Scene scene, int offset, long now) {
        if (previousFrame == null) {
            previousFrame = new BufferedImage(DESIGN_W, DESIGN_H, BufferedImage.TYPE_INT_RGB);
            Graphics2D pg = previousFrame.createGraphics();
            try {
                drawSceneFull(pg, scene, offset, now, false);
            } finally {
                pg.dispose();
            }
        }
        g2.drawImage(previousFrame, 0, 0, null);
    }

    /** Fog-curtain reveal: one clipped scene draw plus a jagged pixel fringe. */
    private void drawReveal(Graphics2D g2, Scene scene, int offset, double progress, long now) {
        int revealH = (int) Math.round(DESIGN_H * UIMotion.easeInOutSine(progress));
        int columns = 60;
        int colW = DESIGN_W / columns;

        Shape oldClip = g2.getClip();
        g2.clipRect(0, 0, DESIGN_W, revealH);
        g2.drawImage(scene.strip, -offset, 0, null);
        drawWater(g2, scene, offset, now);
        g2.setClip(oldClip);

        // Jagged fringe just below the curtain line, then fog to soften it.
        for (int i = 0; i < columns; i++) {
            int jitter = (((i * 37) % 11) - 5) * 3;
            int h = 16 + jitter;
            if (h <= 0) {
                continue;
            }
            int sx = offset + i * colW;
            int dx = i * colW;
            g2.drawImage(scene.strip, dx, revealH, dx + colW, revealH + h,
                    sx, revealH, sx + colW, revealH + h, null);
        }

        // No extra screen-wide additive pass: the revealed area already carries
        // the full grade, and the fog band hides the seam. Skipping it keeps
        // transition frames inside the 16 ms budget.

        if (fogLayer != null) {
            int fy = revealH - 70;
            int drift = (int) Math.round(Math.sin(now / 480.0) * 18);
            g2.drawImage(fogLayer, drift - 30, fy, DESIGN_W + 60, fogLayer.getHeight(), null);
        }
    }

    /** Location chip; UI draws this after the logo so it stays readable. */
    public void drawCaption(Graphics2D g2, int screenW, int screenH, long now) {
        if (previous >= 0) {
            return;
        }
        long age = now - (sceneStart + TRANSITION_MS);
        if (age < 0 || age > CAPTION_MS) {
            return;
        }

        double alpha = Math.min(UIMotion.clamp01(age / 420.0),
                UIMotion.clamp01((CAPTION_MS - age) / 900.0));
        Scene scene = scenes[current];
        UITheme t = UIThemeMap.forMap(scene.map);
        int slide = (int) Math.round(-6 * (1 - UIMotion.easeOutCubic(age / 420.0)));

        Composite old = g2.getComposite();
        g2.setComposite(AlphaComposite.SrcOver.derive((float) alpha));

        int x = 26 + slide;
        int y = 30;
        UITheme gold = UIThemeMap.TOWN;
        g2.setColor(gold.alpha(gold.accent, 210));
        g2.fillRect(x, y, 3, 42);
        g2.setFont(UIFont.bold(11f));
        UIFont.draw(g2, "NOW ENTERING", x + 12, y + 11, gold.accentLight, gold.shadow);
        g2.setFont(UIFont.bold(23f));
        // Barely-there per-glyph drift so the biome name breathes with the
        // scene without hurting readability.
        drawWaveText(g2, scene.label, x + 12, y + 33, gold.accentLight, gold.shadow,
                now / 1000.0, 0.4, 0.22);
        g2.setFont(UIFont.at(12f));
        UIFont.draw(g2, scene.subtitle, x + 12, y + 50, t.textDim, t.shadow);

        g2.setComposite(old);
    }

    private void drawWater(Graphics2D g2, Scene scene, int offset, long now) {
        if (gp.tileM == null || gp.tileM.mapTileNum == null
                || scene.map < 0 || scene.map >= gp.tileM.mapTileNum.length) {
            return;
        }
        int worldLeft = scene.viewX - PAD + offset;
        int worldTop = scene.viewY;
        int startCol = Math.max(0, (worldLeft / TILE) - 1);
        int startRow = Math.max(0, (worldTop / TILE) - 1);
        int cols = DESIGN_W / TILE + 3;
        int rows = DESIGN_H / TILE + 3;
        int tick = (int) ((now - born) / 16);

        for (int r = 0; r < rows; r++) {
            int row = startRow + r;
            if (row < 0 || row >= gp.tileM.mapTileNum[scene.map].length) {
                continue;
            }
            for (int c = 0; c < cols; c++) {
                int col = startCol + c;
                if (col < 0 || col >= gp.tileM.mapTileNum[scene.map][row].length) {
                    continue;
                }
                int id = gp.tileM.mapTileNum[scene.map][col][row];
                if (id < 0 || id >= gp.tileM.tile.length) {
                    continue;
                }
                Tiles tile = gp.tileM.tile[id];
                if (tile == null || tile.animation == null || tile.animation.length == 0) {
                    continue;
                }
                BufferedImage frame = tile.animation[(tick / 12 + col * 2 + row * 3)
                        & (tile.animation.length - 1)];
                int x = col * TILE - worldLeft;
                int y = row * TILE - worldTop;
                g2.drawImage(frame, x, y, TILE, TILE, null);

                int hash = (col * 73856093) ^ (row * 19349663);
                if (((hash + tick / 26) & 63) == 0) {
                    g2.setColor(new Color(235, 252, 255, 190));
                    g2.fillRect(x + 14, y + 16, 3, 3);
                }
            }
        }
    }

    // ------------------------------------------------------------- ambience

    private void drawAmbience(Graphics2D g2, Scene scene, long now) {
        double t = (now - born) / 1000.0;
        switch (scene.ambience) {
            case FOREST -> drawForest(g2, scene.motes, t);
            case WINTER -> drawWinter(g2, scene.motes, t);
            case DESERT -> drawDesert(g2, scene.motes, t);
            case CLIFF -> drawCliff(g2, scene.motes, t);
            case CAVE -> drawCave(g2, scene.motes, t);
        }
    }

    private void drawForest(Graphics2D g2, Mote[] motes, double t) {
        // Soft light shafts through the canopy.
        int shaft = (int) (10 + 6 * UIMotion.breathe(t, 7.5));
        g2.setColor(new Color(255, 244, 190, shaft));
        g2.fillPolygon(new int[]{120, 210, 350, 265},
                new int[]{70, 70, 560, 560}, 4);
        g2.setColor(new Color(255, 244, 190, Math.max(4, shaft - 4)));
        g2.fillPolygon(new int[]{590, 660, 760, 690},
                new int[]{90, 90, 470, 470}, 4);

        for (int i = 0; i < motes.length; i++) {
            Mote m = motes[i];
            if (i < 18) {
                float x = (float) ((m.x - t * m.speed) % (DESIGN_W + 120));
                if (x < -60) {
                    x += DESIGN_W + 120;
                }
                float y = (float) (m.y + Math.sin(t * 0.8 + m.phase) * 9);
                int a = 80 + (int) (60 * (0.5 + 0.5 * Math.sin(t * 1.4 + m.phase)));
                g2.setColor(new Color(178, 218, 88, a));
                g2.fillRect((int) x, (int) y, (int) m.size, 2);
            } else {
                float x = (float) (m.x + Math.sin(t * 0.55 + m.phase) * 10);
                float y = (float) (m.y + Math.cos(t * 0.42 + m.phase) * 7);
                int a = (int) (40 + 140 * UIMotion.breathe(t + m.phase, 3.2));
                g2.setColor(new Color(250, 238, 150, a));
                g2.fillRect((int) x, (int) y, 2, 2);
            }
        }
    }

    private void drawWinter(Graphics2D g2, Mote[] motes, double t) {
        // Slow fog banks.
        for (int i = 0; i < 2; i++) {
            int fx = (int) (((t * (7 + i * 4)) + i * 420) % (DESIGN_W + 520)) - 260;
            g2.setColor(new Color(225, 240, 250, 12));
            g2.fillOval(fx, 300 + i * 170, 520, 130);
        }

        for (Mote m : motes) {
            float y = (float) ((m.y + t * m.speed) % (DESIGN_H + 40));
            float x = (float) (m.x + Math.sin(t * 0.7 + m.phase) * m.drift);
            int alpha = 90 + (int) (m.size * 45);
            g2.setColor(new Color(245, 252, 255, Math.min(230, alpha)));
            int size = (int) m.size;
            g2.fillRect((int) x, (int) y, size, size);
        }
    }

    private void drawDesert(Graphics2D g2, Mote[] motes, double t) {
        for (Mote m : motes) {
            float x = (float) ((m.x - t * m.speed) % (DESIGN_W + 140));
            if (x < -70) {
                x += DESIGN_W + 140;
            }
            float y = (float) (m.y + Math.sin(t * 0.9 + m.phase) * 5);
            int alpha = 40 + (int) (45 * (0.5 + 0.5 * Math.sin(t * 1.6 + m.phase)));
            g2.setColor(new Color(245, 220, 160, alpha));
            g2.fillRect((int) x, (int) y, (int) m.size, 1);
        }

        // A lone bird crossing the dunes now and then.
        double cycle = (t % 19.0) / 19.0;
        if (cycle < 0.55) {
            int bx = (int) (-80 + cycle / 0.55 * (DESIGN_W + 160));
            int by = 140 + (int) (Math.sin(t * 0.3) * 12);
            g2.setColor(new Color(70, 50, 30, 120));
            g2.drawLine(bx, by, bx + 7, by + 4);
            g2.drawLine(bx + 7, by + 4, bx + 14, by);
        }
    }

    private void drawCliff(Graphics2D g2, Mote[] motes, double t) {
        for (int i = 0; i < 2; i++) {
            int cx = (int) (((t * (12 + i * 6)) + i * 500) % (DESIGN_W + 700)) - 350;
            g2.setColor(new Color(30, 24, 16, 16));
            g2.fillOval(cx, 190 + i * 260, 620, 210);
        }

        for (Mote m : motes) {
            float x = (float) ((m.x + t * m.speed) % (DESIGN_W + 140)) - 70;
            float y = (float) (m.y + Math.sin(t * 0.5 + m.phase) * 4);
            int alpha = 28 + (int) (40 * (0.5 + 0.5 * Math.sin(t * 1.1 + m.phase)));
            g2.setColor(new Color(245, 238, 210, alpha));
            g2.fillRect((int) x, (int) y, (int) m.size, 1);
        }

        double cycle = (t % 15.0) / 15.0;
        if (cycle < 0.6) {
            int bx = (int) (-60 + cycle / 0.6 * (DESIGN_W + 120));
            int by = 120 + (int) (Math.sin(t * 0.5) * 16);
            int flap = (int) (Math.sin(t * 5.0) * 3);
            g2.setColor(new Color(40, 30, 20, 150));
            g2.drawLine(bx, by, bx + 8, by + flap);
            g2.drawLine(bx + 8, by + flap, bx + 16, by);
        }
    }

    private void drawCave(Graphics2D g2, Mote[] motes, double t) {
        // Warm pulses from off-screen lava.
        for (int i = 0; i < 2; i++) {
            int a = (int) (10 + 8 * UIMotion.breathe(t + i * 1.3, 4.4 + i));
            g2.setColor(new Color(255, 120, 40, a));
            g2.fillOval(i == 0 ? 60 : 650, 420, 300, 180);
        }

        for (Mote m : motes) {
            float y = (float) ((m.y - t * m.speed) % (DESIGN_H + 60));
            if (y < -30) {
                y += DESIGN_H + 60;
            }
            float x = (float) (m.x + Math.sin(t * 0.8 + m.phase) * m.drift);
            int alpha = (int) (70 + 120 * UIMotion.breathe(t + m.phase, 1.9));
            g2.setColor(new Color(255, 150 + (int) (m.size * 20), 60, alpha));
            g2.fillRect((int) x, (int) y, (int) m.size, (int) m.size + 1);
        }

        // Drips catching the torchlight.
        for (int i = 0; i < 3; i++) {
            double cycle = ((t * 0.55 + i * 0.31) % 1.0);
            if (cycle < 0.06) {
                int dx = 220 + i * 250;
                int dy = 240 + i * 110;
                g2.setColor(new Color(180, 225, 235, 150));
                g2.fillRect(dx, dy, 2, 4);
                g2.fillRect(dx - 2, dy + 5, 6, 1);
            }
        }
    }

    // ---------------------------------------------------------------- logo

    /** Hand-built wordmark: sword + brain badge + extruded lettering. */
    public void drawLogo(Graphics2D g2, int screenW, long now) {
        if (logoLayer == null) {
            return;
        }
        double t = (now - born) / 1000.0;
        double sx = screenW / (double) DESIGN_W;
        double breath = 1.0 + 0.004 * Math.sin(t * Math.PI * 2 / 8.5);
        int bob = (int) Math.round(Math.sin(t * Math.PI * 2 / 11.0) * 2);
        int drift = (int) Math.round(Math.sin(t * Math.PI * 2 / 19.0) * 3);

        // Settle-in on every return to the title: 1.03x + 10px rise + fade.
        long introAge = Math.max(0, now - introStart);
        double introP = UIMotion.clamp01(introAge / (double) LOGO_INTRO_MS);
        double introEase = UIMotion.easeOutCubic(introP);
        double introScale = 1.03 - 0.03 * introEase;
        double introRise = 10 * (1 - introEase);
        float introAlpha = (float) UIMotion.clamp01(introP * 1.4);

        Composite oldComposite = g2.getComposite();
        if (introAlpha < 1f) {
            g2.setComposite(AlphaComposite.SrcOver.derive(introAlpha));
        }

        AffineTransform old = g2.getTransform();
        g2.translate(screenW / 2.0 + drift, bob - introRise);
        g2.scale(sx * breath * introScale, sx * breath * introScale);
        g2.translate(-DESIGN_W / 2.0, 0);
        g2.drawImage(logoLayer, 0, 0, null);

        // Wordmark sheen, timed separately from the sword glint.
        double sheenP = (t % 9.0) / 1.1;
        if (sheenP <= 1.0) {
            Shape oldClip = g2.getClip();
            g2.clipRect(40, 128, DESIGN_W - 80, 190);
            int bx = (int) Math.round(-180 + sheenP * (DESIGN_W + 360));
            for (int k = 0; k < 3; k++) {
                int x0 = bx + k * 10;
                g2.setColor(new Color(255, 246, 205, k == 1 ? 26 : 12));
                g2.fillPolygon(new int[]{x0, x0 + 34, x0 + 16, x0 - 18},
                        new int[]{130, 138, 312, 304}, 4);
            }
            g2.setClip(oldClip);
        }
        g2.setTransform(old);

        // Crest glow pulse, popping in just after the wordmark starts.
        if (crestGlow != null) {
            double crestP = UIMotion.clamp01((introAge - 110) / 420.0);
            double crestScale = 0.55 + 0.45 * UIMotion.easeOutBack(crestP);
            int crestX = (int) Math.round(screenW / 2.0 + drift);
            int crestY = (int) Math.round((62 * sx * breath * introScale)
                    + bob - introRise);
            float a = (float) ((0.35 + 0.3 * UIMotion.breathe(t, 4.5))
                    * UIMotion.clamp01((introAge - 80) / 240.0));
            g2.setComposite(AlphaComposite.SrcOver.derive(a));
            int size = (int) Math.round(190 * sx * crestScale);
            g2.drawImage(crestGlow, crestX - size / 2, crestY - size / 2, size, size, null);
        }
        g2.setComposite(oldComposite);

        // Sword glint every 7.5 s.
        double glintPhase = (t % 7.5) / 0.9;
        if (glintPhase <= 1.0) {
            int y = (int) Math.round((176 - 26) * sx * breath + bob);
            int h = (int) Math.round(52 * sx);
            int gx = (int) Math.round(-160 + glintPhase * (screenW + 320));
            Shape oldClip = g2.getClip();
            g2.clipRect(0, y, screenW, h);
            for (int k = 0; k < 3; k++) {
                int x0 = gx + k * 9;
                g2.setColor(new Color(255, 252, 235, k == 1 ? 42 : 20));
                g2.fillPolygon(new int[]{x0, x0 + 30, x0 + 14, x0 - 16},
                        new int[]{y, y + 8, y + h, y + h - 8}, 4);
            }
            g2.setClip(oldClip);
        }
    }

    public int sceneCount() {
        return scenes.length;
    }

    public String sceneLabel() {
        return scenes[current].label;
    }

    public double transitionProgress(long now) {
        if (previous < 0) {
            return 1.0;
        }
        return UIMotion.clamp01((now - transitionStart) / (double) TRANSITION_MS);
    }

    /**
     * The logo is static, so it is rendered once. Drawing the radial halo and
     * 50+ extruded text passes directly every frame cost ~30 ms on the game's
     * software backbuffer.
     */
    private BufferedImage buildLogoLayer() {
        BufferedImage img = new BufferedImage(DESIGN_W, 400, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int cx = DESIGN_W / 2;

        g.setPaint(new GradientPaint(0, 0, new Color(4, 8, 6, 150),
                0, 310, new Color(4, 8, 6, 0)));
        g.fillRect(0, 0, DESIGN_W, 310);

        // Keep the halo entirely inside the 960x400 layer: centre (480,140),
        // radius 260 reaches y=400 at alpha 0. The old 430-radius glow was
        // clipped at y=400 while still ~57 alpha, showing a black band.
        RadialGradientPaint glow = new RadialGradientPaint(
                new Point2D.Float(cx, 140), 260f,
                new float[]{0f, 0.6f, 1f},
                new Color[]{new Color(12, 10, 8, 120), new Color(12, 10, 8, 48),
                        new Color(12, 10, 8, 0)});
        g.setPaint(glow);
        g.fillRect(cx - 260, 0, 520, 400);

        drawSword(g, cx, 176);
        drawCrest(g, cx, 62, 44);
        drawChunky(g, "BRAIN QUEST", cx, 222, titleFont, CREAM, 8);
        drawChunky(g, "ADVENTURE", cx, 282, subFont, GOLD, 5);
        g.dispose();
        return img;
    }

    private BufferedImage buildCrestGlow() {
        BufferedImage img = new BufferedImage(190, 190, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        RadialGradientPaint glow = new RadialGradientPaint(
                new Point2D.Float(95f, 95f), 95f,
                new float[]{0f, 0.55f, 1f},
                new Color[]{new Color(255, 228, 150, 150), new Color(255, 214, 110, 55),
                        new Color(255, 210, 100, 0)});
        g.setPaint(glow);
        g.fillRect(0, 0, 190, 190);
        g.dispose();
        return img;
    }

    private BufferedImage buildFogLayer() {
        int h = 160;
        BufferedImage img = new BufferedImage(DESIGN_W, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setPaint(new GradientPaint(0, 0, new Color(232, 238, 232, 0),
                0, h / 2, new Color(236, 242, 236, 132)));
        g.fillRect(0, 0, DESIGN_W, h / 2);
        g.setPaint(new GradientPaint(0, h / 2, new Color(236, 242, 236, 132),
                0, h, new Color(232, 238, 232, 0)));
        g.fillRect(0, h / 2, DESIGN_W, h - h / 2);

        Random rnd = new Random(42);
        for (int i = 0; i < 90; i++) {
            int x = rnd.nextInt(DESIGN_W);
            int y = h / 3 + rnd.nextInt(h / 3);
            g.setColor(new Color(250, 252, 246, 20 + rnd.nextInt(40)));
            g.fillRect(x, y, 2 + rnd.nextInt(5), 2);
        }
        g.dispose();
        return img;
    }

    /** One-time scrim bake: gradients are expensive to rasterise per frame. */
    private BufferedImage buildScrimLayer() {
        int h = DESIGN_H - 470;
        BufferedImage img = new BufferedImage(DESIGN_W, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setPaint(new GradientPaint(0, 0, new Color(4, 8, 6, 0),
                0, h, new Color(4, 8, 6, 140)));
        g.fillRect(0, 0, DESIGN_W, h);
        g.dispose();
        return img;
    }

    private void drawSword(Graphics2D g2, int cx, int y) {
        int x0 = cx - 280;
        int x1 = cx + 300;

        // grip and wraps
        g2.setColor(INK);
        g2.fillRect(x0 - 132, y - 10, 94, 20);
        g2.setColor(GRIP);
        g2.fillRect(x0 - 127, y - 6, 84, 12);
        for (int gx = x0 - 122; gx < x0 - 45; gx += 13) {
            g2.setColor(WRAP);
            g2.fillRect(gx, y - 6, 7, 12);
            g2.setColor(new Color(0x964A36));
            g2.fillRect(gx, y - 6, 7, 3);
        }

        // pommel
        g2.setColor(INK);
        g2.fillOval(x0 - 172, y - 20, 40, 40);
        g2.setColor(GOLD);
        g2.fillOval(x0 - 167, y - 15, 30, 30);
        g2.setColor(GOLD_HI);
        g2.fillOval(x0 - 159, y - 9, 14, 14);
        g2.setColor(new Color(255, 250, 220));
        g2.fillOval(x0 - 155, y - 5, 6, 6);

        // crossguard
        int gx0 = x0 - 36;
        g2.setColor(INK);
        g2.fillPolygon(new int[]{gx0 - 8, gx0 + 16, gx0 + 16, gx0 - 8, gx0 - 14, gx0 - 14},
                new int[]{y - 46, y - 40, y + 40, y + 46, y + 22, y - 22}, 6);
        g2.setColor(GOLD);
        g2.fillPolygon(new int[]{gx0 - 3, gx0 + 10, gx0 + 10, gx0 - 3, gx0 - 8, gx0 - 8},
                new int[]{y - 38, y - 33, y + 33, y + 38, y + 18, y - 18}, 6);
        g2.setColor(GOLD_HI);
        g2.fillPolygon(new int[]{gx0 - 3, gx0 + 2, gx0 + 2, gx0 - 3, gx0 - 7, gx0 - 7},
                new int[]{y - 38, y - 34, y + 34, y + 38, y + 16, y - 16}, 6);
        g2.setColor(INK);
        g2.fillOval(gx0 - 8, y - 7, 16, 14);
        g2.setColor(new Color(0xB42028));
        g2.fillOval(gx0 - 5, y - 4, 10, 8);

        // blade
        // The blade starts inside the crossguard instead of 20 px to its
        // right, so the hilt and blade read as one object.
        int bladeX = gx0 + 4;
        g2.setColor(INK);
        g2.fillRect(bladeX, y - 14, x1 - bladeX, 28);
        g2.setColor(STEEL);
        g2.fillRect(bladeX, y - 10, x1 - bladeX, 20);
        g2.setColor(STEEL_HI);
        g2.fillRect(bladeX + 4, y - 8, x1 - bladeX - 16, 6);
        g2.setColor(STEEL_LO);
        g2.fillRect(bladeX + 4, y + 4, x1 - bladeX - 16, 4);

        // Steel collar with gold bands, sitting over the guard/blade seam.
        g2.setColor(INK);
        g2.fillRect(gx0 + 8, y - 18, 16, 36);
        g2.setColor(STEEL_LO);
        g2.fillRect(gx0 + 10, y - 14, 12, 28);
        g2.setColor(STEEL_HI);
        g2.fillRect(gx0 + 10, y - 14, 12, 4);
        g2.setColor(GOLD);
        g2.fillRect(gx0 + 10, y - 10, 3, 20);
        g2.fillRect(gx0 + 19, y - 10, 3, 20);

        g2.setColor(STEEL);
        g2.fillPolygon(new int[]{x1, x1 + 52, x1},
                new int[]{y - 14, y, y + 14}, 3);
        g2.setColor(INK);
        g2.drawPolygon(new int[]{x1, x1 + 52, x1},
                new int[]{y - 14, y, y + 14}, 3);
        g2.setColor(STEEL_HI);
        g2.fillPolygon(new int[]{x1 + 2, x1 + 36, x1 + 2},
                new int[]{y - 8, y, y + 1}, 3);
    }

    private void drawCrest(Graphics2D g2, int cx, int cy, int r) {
        g2.setColor(new Color(0, 0, 0, 120));
        g2.fillOval(cx - r - 8, cy - r - 4, (r + 8) * 2 + 2, (r + 4) * 2 + 10);

        g2.setColor(INK);
        g2.fillOval(cx - r - 6, cy - r - 6, (r + 6) * 2, (r + 6) * 2);
        g2.setColor(GOLD_DARK);
        g2.fillOval(cx - r, cy - r, r * 2, r * 2);
        g2.setColor(GOLD);
        g2.fillOval(cx - r + 4, cy - r + 4, (r - 4) * 2, (r - 4) * 2);
        g2.setColor(GOLD_HI);
        g2.setStroke(new BasicStroke(3f));
        g2.drawArc(cx - r + 5, cy - r + 5, (r - 5) * 2, (r - 5) * 2, 190, 130);

        g2.setColor(new Color(0x482222));
        g2.fillOval(cx - r + 11, cy - r + 11, (r - 11) * 2, (r - 11) * 2);
        g2.setColor(new Color(0x622A32));
        g2.fillOval(cx - r + 14, cy - r + 14, (r - 14) * 2, (r - 14) * 2);

        int px = 4;
        int bw = 14 * px;
        int bh = 12 * px;
        int ox = cx - bw / 2;
        int oy = cy - bh / 2;
        for (int row = 0; row < BRAIN.length; row++) {
            String line = BRAIN[row];
            for (int col = 0; col < line.length(); col++) {
                Color color = switch (line.charAt(col)) {
                    case '#' -> new Color(0x7A2E44);
                    case 'b' -> new Color(0xF2A0B4);
                    case 'f' -> new Color(0xD9708C);
                    case 'h' -> new Color(0xFFD0DC);
                    default -> null;
                };
                if (color == null) {
                    continue;
                }
                g2.setColor(color);
                g2.fillRect(ox + col * px, oy + row * px, px, px);
            }
        }
    }

    /** Left-aligned text with a sub-pixel vertical wave per glyph. */
    private void drawWaveText(Graphics2D g2, String text, int x, int y,
                              Color fill, Color outline, double seconds,
                              double amplitude, double phaseStep) {
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < text.length(); i++) {
            int dy = (int) Math.round(Math.sin(seconds * 1.35 + i * phaseStep) * amplitude);
            UIFont.draw(g2, String.valueOf(text.charAt(i)), x, y + dy, fill, outline);
            x += fm.charWidth(text.charAt(i));
        }
    }

    private void drawChunky(Graphics2D g2, String text, int cx, int baseline,
                            Font font, Color fill, int depth) {
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        int x = cx - fm.stringWidth(text) / 2;

        g2.setColor(new Color(0, 0, 0, 160));
        g2.drawString(text, x + 12, baseline + 13);

        g2.setColor(DEEP);
        for (int k = depth; k >= 1; k--) {
            g2.drawString(text, x + k, baseline + k);
        }

        g2.setColor(INK);
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                if (dx != 0 || dy != 0) {
                    g2.drawString(text, x + dx, baseline + dy);
                }
            }
        }

        g2.setColor(fill);
        g2.drawString(text, x, baseline);
    }
}
