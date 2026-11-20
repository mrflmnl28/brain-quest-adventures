package my2dgame;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import ui.UIChrome;
import ui.UIFont;
import ui.UITheme;
import ui.UIThemeMap;

/**
 * Top-centre location banner. Uses the same 9-slice chrome as the rest of the
 * HUD, so it matches every biome instead of keeping its own colour table.
 */
public class LocationPopUp {
    private static final int IN_FRAMES = 18;
    private static final int HOLD_FRAMES = 150;
    private static final int OUT_FRAMES = 16;
    private static final int TOTAL_FRAMES = IN_FRAMES + HOLD_FRAMES + OUT_FRAMES;

    private static final int HEIGHT = 88;
    private static final int TOP = 28;

    Gamepanel gp;
    public boolean showing = false;
    String locationName = "";

    private int frame;

    public LocationPopUp(Gamepanel gp) {
        this.gp = gp;
    }

    public void show(String name) {
        locationName = name == null ? "" : name;
        frame = 0;
        showing = true;
    }

    public void update() {
        if (!showing) {
            return;
        }
        frame++;
        if (frame >= TOTAL_FRAMES) {
            showing = false;
            frame = 0;
        }
    }

    public void draw(Graphics2D g2) {
        if (!showing || locationName.isEmpty()) {
            return;
        }

        UITheme t = UIThemeMap.forMap(gp.currentMap);

        g2.setFont(UIFont.bold(26f));
        FontMetrics titleMetrics = g2.getFontMetrics();
        int textW = titleMetrics.stringWidth(locationName);
        int iconSize = 28;
        int iconGap = 14;
        int w = Math.min(560, Math.max(320, textW + iconSize + iconGap + 96));

        // Entry: rise from above with an ease-out curve. Exit: fade and keep lifting.
        float in = clamp01(frame / (float) IN_FRAMES);
        float ease = 1f - (float) Math.pow(1f - in, 3);
        float out = clamp01((frame - IN_FRAMES - HOLD_FRAMES) / (float) OUT_FRAMES);

        int y = Math.round(-HEIGHT + (TOP + HEIGHT) * ease - TOP * out);
        float alpha = Math.min(ease, 1f - out);

        int x = (gp.screenWidth - w) / 2;

        Composite oldComposite = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, clamp01(alpha)));
        try {
            UIChrome.panel(g2, t, x, y, w, HEIGHT);

            int groupW = iconSize + iconGap + textW;
            int gx = x + (w - groupW) / 2;
            int iconY = y + (HEIGHT - iconSize) / 2;
            UIChrome.iconCentered(g2, t.motif, gx, iconY, iconSize);

            g2.setFont(UIFont.bold(26f));
            FontMetrics fm = g2.getFontMetrics();
            int baseline = y + (HEIGHT + fm.getAscent() - fm.getDescent()) / 2;
            UIFont.draw(g2, locationName, gx + iconSize + iconGap, baseline, t.text, t.shadow);
        } finally {
            g2.setComposite(oldComposite);
        }
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }
}
