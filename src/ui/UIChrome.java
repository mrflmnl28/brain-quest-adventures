package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/** Shared pixel chrome used by every screen. */
public final class UIChrome {
    private UIChrome() {
    }

    public static void panel(Graphics2D g, UITheme t, int x, int y, int w, int h) {
        g.setColor(t.alpha(t.shadow, 90));
        g.fillRect(x + 6, y + 6, w, h);
        UI9Slice.draw(g, UISprites.theme(t.key, "panel"), x, y, w, h);
    }

    public static void darkPanel(Graphics2D g, UITheme t, int x, int y, int w, int h) {
        g.setColor(t.alpha(t.shadow, 110));
        g.fillRect(x + 6, y + 6, w, h);
        UI9Slice.draw(g, UISprites.theme(t.key, "slot"), x, y, w, h);
    }

    public static void slot(Graphics2D g, UITheme t, int x, int y, int size, boolean selected) {
        UI9Slice.draw(g, UISprites.theme(t.key, "slot"), x, y, size, size);
        if (selected) {
            g.setColor(t.accent);
            g.setStroke(new BasicStroke(3));
            g.drawRect(x + 4, y + 4, size - 8, size - 8);
        }
    }

    public static void slotRect(Graphics2D g, UITheme t, int x, int y, int w, int h) {
        UI9Slice.draw(g, UISprites.theme(t.key, "slot"), x, y, w, h);
    }

    public static void raisedRect(Graphics2D g, UITheme t, int x, int y, int w, int h) {
        UI9Slice.draw(g, UISprites.theme(t.key, "button"), x, y, w, h);
    }

    private static final Map<String, BufferedImage> BUTTON_CACHE = new HashMap<>();

    public static void button(Graphics2D g, UITheme t, int x, int y, int w, int h,
                              String label, boolean selected, boolean enabled) {
        button(g, t, x, y, w, h, label, selected, enabled, 0);
    }

    /**
     * @param arrowSway horizontal offset for the selection arrow, so callers
     *                  can give it a small idle drift or a press kick.
     */
    public static void button(Graphics2D g, UITheme t, int x, int y, int w, int h,
                              String label, boolean selected, boolean enabled,
                              int arrowSway) {
        String key = t.key + '|' + label + '|' + selected + '|' + enabled
                + '|' + w + 'x' + h;
        BufferedImage cached = BUTTON_CACHE.get(key);
        if (cached == null) {
            cached = renderButton(t, w, h, label, selected, enabled);
            if (BUTTON_CACHE.size() > 96) {
                BUTTON_CACHE.clear();
            }
            BUTTON_CACHE.put(key, cached);
        }
        g.drawImage(cached, x, y, null);
        if (selected) {
            drawIcon(g, "arrow_right", x + 10 + arrowSway, y + (h - 24) / 2, 24);
        }
    }

    /**
     * Chrome only, no label. The title menu draws its selected label live so
     * the glyphs can wave, and rides a separate focus frame between rows.
     */
    public static void buttonBody(Graphics2D g, UITheme t, int x, int y, int w, int h,
                                  boolean hover, boolean outline) {
        String key = "body|" + t.key + '|' + hover + '|' + outline + '|' + w + 'x' + h;
        BufferedImage cached = BUTTON_CACHE.get(key);
        if (cached == null) {
            cached = renderButtonBody(t, w, h, hover, outline);
            if (BUTTON_CACHE.size() > 96) {
                BUTTON_CACHE.clear();
            }
            BUTTON_CACHE.put(key, cached);
        }
        g.drawImage(cached, x, y, null);
    }

    public static Font buttonFont(Graphics2D g, String label, int w) {
        return UIFont.fit(g, label, w - 60, 24f, 16f, true);
    }

    public static int buttonBaseline(Graphics2D g, int h) {
        return (h + g.getFontMetrics().getAscent() - g.getFontMetrics().getDescent()) / 2;
    }

    /** Text origin used by the cached label, so live labels line up exactly. */
    public static int buttonTextX(Graphics2D g, String label, int w, boolean selected) {
        int x = (w - g.getFontMetrics().stringWidth(label)) / 2;
        return selected ? x + 10 : x;
    }

    /** Rasterise the 9-slice, border and outlined label once per size/state. */
    private static BufferedImage renderButton(UITheme t, int w, int h, String label,
                                              boolean selected, boolean enabled) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        renderButtonBodyInto(g, t, w, h, selected, selected);

        Color ink = enabled ? (selected ? t.accentLight : t.text) : t.textDim;
        Font font = UIFont.fit(g, label, w - 60, 24f, 16f, true);
        g.setFont(font);
        int baseline = buttonBaseline(g, h);
        int textX = buttonTextX(g, label, w, selected);
        UIFont.draw(g, label, textX, baseline, ink, t.shadow);
        g.dispose();
        return img;
    }

    private static BufferedImage renderButtonBody(UITheme t, int w, int h,
                                                  boolean hover, boolean outline) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        renderButtonBodyInto(g, t, w, h, hover, outline);
        g.dispose();
        return img;
    }

    private static void renderButtonBodyInto(Graphics2D g, UITheme t, int w, int h,
                                             boolean hover, boolean outline) {
        BufferedImage chrome = UISprites.theme(t.key, hover ? "button_hover" : "button");
        UI9Slice.draw(g, chrome, 0, 0, w, h);

        if (outline) {
            g.setColor(t.accent);
            g.setStroke(new BasicStroke(3));
            g.drawRect(2, 2, w - 4, h - 4);
        }
    }

    /** Answer row with an A/B/C badge. */
    public static void answer(Graphics2D g, UITheme t, int x, int y, int w, int h,
                              char badge, String label, boolean selected) {
        BufferedImage img = UISprites.theme(t.key, selected ? "button_hover" : "button");
        UI9Slice.draw(g, img, x, y, w, h);
        if (selected) {
            g.setColor(t.accent);
            g.setStroke(new BasicStroke(3));
            g.drawRect(x + 2, y + 2, w - 4, h - 4);
        }

        int badgeSize = h - 12;
        slot(g, t, x + 8, y + 6, badgeSize, selected);
        g.setFont(UIFont.bold(20f));
        UIFont.drawCentered(g, String.valueOf(badge), x + 8 + badgeSize / 2,
                y + 6 + badgeSize / 2 + 8, selected ? t.accent : t.text, t.shadow);

        int textX = x + badgeSize + 24;
        int max = w - badgeSize - 44;
        Font f = UIFont.fit(g, label, max, 22f, 14f, false);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics(f);
        int baseline = y + (h + fm.getAscent() - fm.getDescent()) / 2;
        UIFont.draw(g, label, textX, baseline, selected ? t.accentLight : t.text, t.shadow);
    }

    public static void bar(Graphics2D g, UITheme t, int x, int y, int w, int h, float ratio) {
        ratio = Math.max(0f, Math.min(1f, ratio));
        g.setColor(t.hpBack);
        g.fillRect(x, y, w, h);
        g.setColor(t.edge);
        g.setStroke(new BasicStroke(3));
        g.drawRect(x, y, w, h);

        int innerW = w - 6;
        int fill = Math.round(innerW * ratio);
        if (fill > 0) {
            g.setColor(t.hp);
            g.fillRect(x + 3, y + 3, fill, h - 6);
            g.setColor(t.alpha(t.hp.brighter(), 220));
            g.fillRect(x + 3, y + 3, fill, 3);
        }
        g.setColor(t.alpha(t.shadow, 90));
        for (int i = 1; i < 4; i++) {
            int nx = x + 3 + innerW * i / 4;
            g.fillRect(nx, y + 3, 2, h - 6);
        }
    }

    public static void iconCentered(Graphics2D g, String icon, int x, int y, int size) {
        BufferedImage img = UISprites.icon(icon, size);
        if (img == null) {
            g.setColor(new Color(200, 180, 140));
            g.fillRect(x + size / 4, y + size / 4, size / 2, size / 2);
            return;
        }
        g.drawImage(img, x, y, null);
    }

    public static void drawIcon(Graphics2D g, String icon, int x, int y, int size) {
        iconCentered(g, icon, x, y, size);
    }

    /** Same icon mirrored vertically, so one arrow asset serves up and down. */
    public static void iconFlippedY(Graphics2D g, String icon, int x, int y, int size) {
        BufferedImage img = UISprites.icon(icon, size);
        if (img == null) {
            iconCentered(g, icon, x, y, size);
            return;
        }
        g.drawImage(img, x, y + size, size, -size, null);
    }

    public static void keycap(Graphics2D g, UITheme t, int x, int y, String label) {
        int w = Math.max(34, 8 + label.length() * 10);
        UI9Slice.draw(g, UISprites.theme(t.key, "slot"), x, y, w, 32);
        g.setFont(UIFont.bold(16f));
        UIFont.drawCentered(g, label, x + w / 2, y + 23, t.text, t.shadow);
    }

    /**
     * Slow highlight band sweeping across a selected row. The caller clips to
     * the row so the band never spills over the panel.
     */
    public static void shimmer(Graphics2D g, int x, int y, int w, int h,
                               long nowMillis, int phaseOffset) {
        double phase = ((nowMillis % 4200L) / 4200.0 + phaseOffset * 0.17) % 1.0;
        int bandW = 63;
        int bx = x - bandW + (int) Math.round(phase * (w + bandW * 2));

        java.awt.Shape oldClip = g.getClip();
        g.clipRect(x + 2, y + 2, w - 4, h - 4);
        int slices = 7;
        int sliceW = 9;
        int total = slices * sliceW;
        for (int s = 0; s < slices; s++) {
            double fall = 1.0 - Math.abs(s - (slices - 1) / 2.0) / ((slices - 1) / 2.0);
            int a = (int) Math.round(5 + 20 * fall);
            g.setColor(new Color(255, 244, 200, a));
            g.fillRect(bx + s * sliceW, y, sliceW, h);
        }
        g.setColor(new Color(255, 248, 220, 40));
        g.fillRect(bx + total / 2 - 4, y, 8, h);
        g.setClip(oldClip);
    }

    public static void divider(Graphics2D g, UITheme t, int x, int y, int w) {
        g.setColor(t.alpha(t.shadow, 160));
        g.fillRect(x, y + 2, w, 2);
        g.setColor(t.alpha(t.edgeLight, 150));
        g.fillRect(x, y, w, 2);
    }

    public static void dim(Graphics2D g, int w, int h, int alpha) {
        g.setColor(new Color(0, 0, 0, alpha));
        g.fillRect(0, 0, w, h);
    }
}
