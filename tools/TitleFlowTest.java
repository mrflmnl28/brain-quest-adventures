import java.awt.event.KeyEvent;

import my2dgame.Gamepanel;

/**
 * Verifies the title screen still drives the real game flow after the
 * TitleScene rewrite: navigation wraps, all four menu rows map to the same
 * target states as before, the quit dialog cancels, and the title frame stays
 * inside the frame budget.
 */
public class TitleFlowTest {
    private static int checks;

    public static void main(String[] args) {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.setupgame();

        gp.gameState = gp.titleState;
        gp.ui.titleScreenState = 0;

        // Navigation wraps.
        gp.ui.commandNum = 0;
        gp.ui.titleState(KeyEvent.VK_W);
        expect(gp.ui.commandNum == 3, "W wraps to Quit");
        gp.ui.titleState(KeyEvent.VK_S);
        expect(gp.ui.commandNum == 0, "S wraps to New Game");
        gp.ui.titleState(KeyEvent.VK_UP);
        expect(gp.ui.commandNum == 3, "UP wraps to Quit");
        gp.ui.titleState(KeyEvent.VK_DOWN);
        expect(gp.ui.commandNum == 0, "DOWN wraps to New Game");

        // Menu rows keep their original transition targets.
        int[] expected = {0, 3, 6, -1};
        for (int i = 0; i < 4; i++) {
            reset(gp);
            gp.ui.commandNum = i;
            gp.ui.titleState(KeyEvent.VK_ENTER);
            if (i == 3) {
                expect(gp.ui.exit, "Quit opens the confirm dialog");
            } else {
                expect(gp.ui.targetState == expected[i],
                        "row " + i + " targets state " + expected[i]);
                expect(gp.ui.fade && !gp.ui.fadeIn, "row " + i + " starts a fade");
            }
        }

        // Quit dialog cancel returns to the same title menu.
        reset(gp);
        gp.ui.commandNum = 3;
        gp.ui.titleState(KeyEvent.VK_ENTER);
        gp.ui.exitNum = 1;
        gp.ui.titleState(KeyEvent.VK_ENTER);
        expect(!gp.ui.exit, "cancel closes the quit dialog");
        expect(gp.ui.titleScreenState == 0, "cancel stays on the title menu");

        // Hero select returns to the title menu on ESC.
        reset(gp);
        gp.ui.titleScreenState = 1;
        gp.ui.titleState(KeyEvent.VK_ESCAPE);
        expect(gp.ui.targetState == 1, "hero-select ESC targets the title menu");

        // Title frame budget, including the live water overlay.
        reset(gp);
        gp.gameState = gp.titleState;
        gp.ui.titleScreenState = 0;
        gp.ui.commandNum = 0;
        for (int i = 0; i < 60; i++) {
            gp.drawToTempScreen();
        }
        long t0 = System.nanoTime();
        int frames = 120;
        for (int i = 0; i < frames; i++) {
            gp.drawToTempScreen();
        }
        double ms = (System.nanoTime() - t0) / 1_000_000.0 / frames;
        System.out.printf("title draw avg=%.2f ms (%.1f fps)%n", ms, 1000.0 / ms);
        expect(ms < 20.0, "title draws under 20 ms/frame");

        System.out.println("PASS title-flow checks=" + checks);
    }

    private static void reset(Gamepanel gp) {
        gp.ui.exit = false;
        gp.ui.exitNum = 0;
        gp.ui.fade = false;
        gp.ui.fadeIn = false;
        gp.ui.alpha = 0f;
        gp.ui.targetState = -1;
        gp.ui.titleScreenState = 0;
        gp.gameState = gp.titleState;
    }

    private static void expect(boolean ok, String what) {
        checks++;
        if (!ok) {
            throw new AssertionError("FAIL: " + what);
        }
    }
}
