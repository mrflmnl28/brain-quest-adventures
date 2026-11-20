package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Pixel font helpers: MaruMonica at fixed sizes, outlined text, and wrapping. */
public final class UIFont {
    private static final Map<Float, Font> CACHE = new HashMap<>();
    private static Font base;

    static {
        try (InputStream in = UIFont.class.getResourceAsStream("/Font/x12y16pxMaruMonica.ttf")) {
            if (in == null) {
                throw new IllegalStateException("font not found");
            }
            base = Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (Exception ex) {
            base = new Font(Font.SANS_SERIF, Font.PLAIN, 16);
            System.err.println("UIFont: falling back to SansSerif (" + ex.getMessage() + ")");
        }
    }

    private UIFont() {
    }

    public static Font at(float size) {
        return CACHE.computeIfAbsent(size, s -> base.deriveFont(Font.PLAIN, s));
    }

    public static Font bold(float size) {
        return CACHE.computeIfAbsent(-size, s -> base.deriveFont(Font.BOLD, size));
    }

    public static void draw(Graphics2D g, String text, int x, int y, Color fill, Color outline) {
        if (text == null || text.isEmpty()) {
            return;
        }
        // Small pixel glyphs need a 1px halo; a 2px halo swallows the fill.
        int r = g.getFont().getSize2D() >= 30f ? 2 : 1;
        g.setColor(outline);
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                if (dx != 0 || dy != 0) {
                    g.drawString(text, x + dx, y + dy);
                }
            }
        }
        g.setColor(fill);
        g.drawString(text, x, y);
    }

    public static void draw(Graphics2D g, String text, int x, int y, Color fill) {
        draw(g, text, x, y, fill, new Color(10, 8, 12, 230));
    }

    public static void drawCentered(Graphics2D g, String text, int centerX, int y,
                                    Color fill, Color outline) {
        FontMetrics fm = g.getFontMetrics();
        draw(g, text, centerX - fm.stringWidth(text) / 2, y, fill, outline);
    }

    /**
     * Centred text with a slow per-glyph vertical wave. Used sparingly on
     * screen headers so the type feels alive without hurting readability.
     */
    public static void drawCenteredWave(Graphics2D g, String text, int centerX, int y,
                                        Color fill, Color outline, double seconds,
                                        double amplitude, double phaseStep) {
        drawCenteredWave(g, text, centerX, y, fill, outline, seconds, amplitude,
                phaseStep, 0f);
    }

    /**
     * Wave plus per-glyph tracking. Tracking is added between glyphs only, so
     * the group stays optically centred.
     */
    public static void drawCenteredWave(Graphics2D g, String text, int centerX, int y,
                                        Color fill, Color outline, double seconds,
                                        double amplitude, double phaseStep,
                                        float tracking) {
        if (text == null || text.isEmpty()) {
            return;
        }
        FontMetrics fm = g.getFontMetrics();
        float total = fm.stringWidth(text) + tracking * (text.length() - 1);
        float x = centerX - total / 2f;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int dy = (int) Math.round(Math.sin(seconds * 1.35 + i * phaseStep) * amplitude);
            draw(g, String.valueOf(c), Math.round(x), y + dy, fill, outline);
            x += fm.charWidth(c) + tracking;
        }
    }

    /** Shrink until the text fits, but never below 16px. */
    public static Font fit(Graphics2D g, String text, int maxWidth, float preferred, float minimum,
                           boolean bold) {
        float size = preferred;
        while (size > minimum) {
            Font f = bold ? bold(size) : at(size);
            if (g.getFontMetrics(f).stringWidth(text) <= maxWidth) {
                return f;
            }
            size -= 2f;
        }
        return bold ? bold(minimum) : at(minimum);
    }

    public static List<String> wrap(Graphics2D g, String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return lines;
        }
        FontMetrics fm = g.getFontMetrics();
        for (String paragraph : text.split("\n")) {
            if (paragraph.isEmpty()) {
                lines.add("");
                continue;
            }
            StringBuilder line = new StringBuilder();
            for (String word : paragraph.split(" ")) {
                String candidate = line.length() == 0 ? word : line + " " + word;
                if (fm.stringWidth(candidate) <= maxWidth) {
                    line.setLength(0);
                    line.append(candidate);
                } else if (line.length() > 0) {
                    lines.add(line.toString());
                    line.setLength(0);
                    line.append(word);
                } else {
                    // A single word wider than the box: split it by characters.
                    StringBuilder chunk = new StringBuilder();
                    for (char c : word.toCharArray()) {
                        if (fm.stringWidth(chunk.toString() + c) > maxWidth && chunk.length() > 0) {
                            lines.add(chunk.toString());
                            chunk.setLength(0);
                        }
                        chunk.append(c);
                    }
                    line.append(chunk);
                }
            }
            if (line.length() > 0) {
                lines.add(line.toString());
            }
        }
        return lines;
    }
}
