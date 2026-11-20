package ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Draws a 16x16 Kenney tile as a 9-slice at 3x. Corners stay 15px, edges and
 * centre stretch with nearest-neighbour sampling, so no blur and no half pixels.
 */
public final class UI9Slice {
    public static final int SCALE = 3;
    public static final int INSET = 5;

    private UI9Slice() {
    }

    public static void draw(Graphics2D g, BufferedImage img, int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) {
            return;
        }
        if (img == null) {
            g.setColor(new Color(34, 28, 24, 235));
            g.fillRect(x, y, w, h);
            g.setColor(new Color(110, 86, 60));
            g.setStroke(new BasicStroke(3));
            g.drawRect(x + 1, y + 1, w - 2, h - 2);
            return;
        }

        int sw = img.getWidth();
        int sh = img.getHeight();
        int i = Math.min(INSET, Math.min(sw, sh) / 3);
        int c = i * SCALE;
        c = Math.min(c, Math.min(w, h) / 2);
        int srcB = sw - i;
        int srcR = sh - i;

        Object old = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        blit(g, img, x, y, c, c, 0, 0, i, i);
        blit(g, img, x + w - c, y, c, c, srcB, 0, i, i);
        blit(g, img, x, y + h - c, c, c, 0, srcR, i, i);
        blit(g, img, x + w - c, y + h - c, c, c, srcB, srcR, i, i);

        if (w > 2 * c) {
            blit(g, img, x + c, y, w - 2 * c, c, i, 0, sw - 2 * i, i);
            blit(g, img, x + c, y + h - c, w - 2 * c, c, i, srcR, sw - 2 * i, i);
        }
        if (h > 2 * c) {
            blit(g, img, x, y + c, c, h - 2 * c, 0, i, i, sh - 2 * i);
            blit(g, img, x + w - c, y + c, c, h - 2 * c, srcB, i, i, sh - 2 * i);
        }
        if (w > 2 * c && h > 2 * c) {
            blit(g, img, x + c, y + c, w - 2 * c, h - 2 * c, i, i, sw - 2 * i, sh - 2 * i);
        }

        if (old != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, old);
        }
    }

    private static void blit(Graphics2D g, BufferedImage img,
                             int dx, int dy, int dw, int dh,
                             int sx, int sy, int sw, int sh) {
        if (dw <= 0 || dh <= 0 || sw <= 0 || sh <= 0) {
            return;
        }
        g.drawImage(img, dx, dy, dx + dw, dy + dh, sx, sy, sx + sw, sy + sh, null);
    }
}
