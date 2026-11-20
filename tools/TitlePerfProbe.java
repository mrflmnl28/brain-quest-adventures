import my2dgame.Gamepanel;
import my2dgame.TitleScene;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Splits the title frame cost between the scene, logo and menu chrome. */
public class TitlePerfProbe {
    public static void main(String[] args) throws Exception {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.setupgame();
        gp.gameState = gp.titleState;
        gp.ui.titleScreenState = 0;

        BufferedImage img = new BufferedImage(960, 768, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        for (int i = 0; i < 90; i++) {
            gp.drawToTempScreen();
        }
        time("full frame", 120, () -> gp.drawToTempScreen());
        time("ui.draw", 120, () -> gp.ui.draw(g));

        Field sceneField = gp.ui.getClass().getDeclaredField("titleScene");
        sceneField.setAccessible(true);
        TitleScene scene = (TitleScene) sceneField.get(gp.ui);
        time("scene only", 120, () -> scene.draw(g, 960, 768, System.currentTimeMillis()));
        time("logo only", 120, () -> scene.drawLogo(g, 960, System.currentTimeMillis()));

        Method menu = gp.ui.getClass().getDeclaredMethod("drawTitleScreen");
        menu.setAccessible(true);
        time("menu only", 120, () -> {
            try {
                menu.invoke(gp.ui);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
        g.dispose();
    }

    private static void time(String label, int frames, Runnable r) {
        long t0 = System.nanoTime();
        for (int i = 0; i < frames; i++) {
            r.run();
        }
        double ms = (System.nanoTime() - t0) / 1_000_000.0 / frames;
        System.out.printf("%s: %.2f ms (%.1f fps)%n", label, ms, 1000.0 / ms);
    }
}
