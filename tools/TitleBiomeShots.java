import my2dgame.Gamepanel;
import ui.UIMotion;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Renders the full title screen (panorama, logo, caption, menu) for each of
 * the five biomes. Dev-only helper: the game does not depend on this file.
 *
 * Usage: java -cp "tools/classes;bin;lib/*" TitleBiomeShots docs/screenshots
 */
public class TitleBiomeShots {
    private static final long BASE = 1_700_300_000_000L;
    private static final long SCENE = 7_000L;
    private static final int W = 960;
    private static final int H = 768;

    public static void main(String[] args) throws Exception {
        String outDir = args.length > 0 ? args[0] : "docs/screenshots";
        new File(outDir).mkdirs();

        String[] slugs = {"deep-forest", "frostpeak", "sunscorch-desert",
                "windward-cliff", "ember-cavern"};

        UIMotion.setTimeOverride(BASE);
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.ui.setAvatar("FIGHTER");
        gp.setupgame();
        gp.currentMap = 6;
        gp.gameState = gp.titleState;
        gp.ui.titleScreenState = 0;
        gp.ui.commandNum = 0;

        // First draw constructs TitleScene with sceneStart = BASE.
        gp.drawToTempScreen();

        for (int i = 0; i < slugs.length; i++) {
            // +2000ms: logo intro finished, caption still on screen,
            // transition to the biome complete.
            UIMotion.setTimeOverride(BASE + i * SCENE + 2_000);
            gp.drawToTempScreen();
            BufferedImage frame = gp.captureFrame();
            ImageIO.write(frame, "png", new File(outDir, slugs[i] + ".png"));
            System.out.println("saved " + slugs[i] + ".png");
        }
        System.exit(0);
    }
}
