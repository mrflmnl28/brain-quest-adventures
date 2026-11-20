import my2dgame.Gamepanel;
import my2dgame.TitleScene;
import ui.UIMotion;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;

/**
 * Deterministic checks for the five-biome title tour. The clock is frozen via
 * UIMotion so scene cycling, transitions and captures are reproducible.
 */
public class TitleSceneTest {
    private static final long BASE = 1_700_000_000_000L;
    private static final long HOLD = 6_000L;
    private static final long TRANSITION = 1_000L;
    private static final long SCENE = HOLD + TRANSITION;
    private static final int W = 960;
    private static final int H = 768;

    private static int checks;
    private static int failures;

    public static void main(String[] args) throws Exception {
        String outDir = args.length > 0 ? args[0] : "tools/title-scenes";
        new File(outDir).mkdirs();

        UIMotion.setTimeOverride(BASE);
        Gamepanel gp = new Gamepanel();
        gp.setupgame();
        TitleScene scene = new TitleScene(gp);

        String[] expected = {"DEEP FOREST", "FROSTPEAK", "SUNSCORCH DESERT",
                "WINDWARD CLIFF", "EMBER CAVERN"};
        check("scene count", scene.sceneCount() == 5);
        check("starts on forest", "DEEP FOREST".equals(scene.sceneLabel()));
        check("snappier hold", TitleScene.holdMillis() == HOLD);
        check("snappier transition", TitleScene.transitionMillis() == TRANSITION);
        check("scene duration", TitleScene.sceneMillis() == SCENE);
        check("caption window", TitleScene.captionMillis() == 4_000L);

        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();

        for (int i = 0; i < expected.length; i++) {
            long now = BASE + i * SCENE + TRANSITION + 400;
            scene.draw(g, W, H, now);
            check("biome " + i + " label", expected[i].equals(scene.sceneLabel()));
            check("biome " + i + " settled", scene.transitionProgress(now) == 1.0);
            save(img, outDir, "biome-" + (i + 1) + "-" + slug(expected[i]) + ".png");
        }

        // Pan extremes for winter and desert: the grade must be baked across
        // the whole 1160px strip so no plate border slides into frame.
        int[][] panScenes = {{1, 0}, {2, 0}};
        String[] panNames = {"winter", "desert"};
        for (int p = 0; p < panScenes.length; p++) {
            int idx = panScenes[p][0];
            int min = Integer.MAX_VALUE;
            int max = Integer.MIN_VALUE;
            for (long e = 0; e <= HOLD; e += 16) {
                int off = scene.panOffset(idx, e);
                min = Math.min(min, off);
                max = Math.max(max, off);
            }
            check(panNames[p] + " pans both ways", max - min >= 120);
            scene.drawPanFrame(g, idx, min, BASE);
            save(img, outDir, "pan-" + panNames[p] + "-left.png");
            scene.drawPanFrame(g, idx, max, BASE);
            save(img, outDir, "pan-" + panNames[p] + "-right.png");
        }

        // Halfway through the wrap from cave back to forest.
        long mid = BASE + 5 * SCENE + TRANSITION / 2;
        scene.draw(g, W, H, mid);
        check("wraps to forest", "DEEP FOREST".equals(scene.sceneLabel()));
        check("mid transition", Math.abs(scene.transitionProgress(mid) - 0.5) < 0.01);
        save(img, outDir, "transition-mid.png");

        // Entering winter, early in the curtain reveal.
        long early = BASE + 6 * SCENE + 250;
        scene.draw(g, W, H, early);
        check("winter reveal started", "FROSTPEAK".equals(scene.sceneLabel()));
        check("reveal not finished", scene.transitionProgress(early) < 0.5);
        save(img, outDir, "transition-early.png");

        // Frame budget across the tour, including transitions.
        long[] times = new long[300];
        long now = early;
        for (int i = 0; i < times.length; i++) {
            now += 16;
            UIMotion.setTimeOverride(now);
            long t0 = System.nanoTime();
            scene.draw(g, W, H, now);
            times[i] = (System.nanoTime() - t0) / 1_000_000;
        }
        Arrays.sort(times);
        long p50 = times[times.length / 2];
        long p95 = times[(int) (times.length * 0.95)];
        long max = times[times.length - 1];
        System.out.println("title scene draw ms: p50=" + p50 + " p95=" + p95 + " max=" + max);
        check("p95 under 16 ms", p95 < 16);

        g.dispose();
        UIMotion.clearTimeOverride();
        System.out.println(checks + " checks, " + failures + " failures");
        System.out.println("captures written to " + outDir);
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static void save(BufferedImage img, String dir, String name) throws Exception {
        ImageIO.write(img, "png", new File(dir, name));
    }

    private static String slug(String label) {
        return label.toLowerCase().replace(' ', '-');
    }

    private static void check(String name, boolean ok) {
        checks++;
        if (!ok) {
            failures++;
            System.out.println("FAIL: " + name);
        }
    }
}
