package ui;

import java.awt.Color;

/** One biome's UI palette. All colours are flat pixel-art ramps, not gradients. */
public final class UITheme {
    public final String key;
    public final String label;
    public final String motif;
    public final Color edge;
    public final Color fill;
    public final Color edgeLight;
    public final Color accent;
    public final Color accentLight;
    public final Color text;
    public final Color textDim;
    public final Color shadow;
    public final Color hp;
    public final Color hpBack;
    public final Color slot;

    public UITheme(String key, String label, String motif,
                   String edge, String fill, String edgeLight,
                   String accent, String accentLight, String text, String textDim) {
        this.key = key;
        this.label = label;
        this.motif = motif;
        this.edge = Color.decode(edge);
        this.fill = Color.decode(fill);
        this.edgeLight = Color.decode(edgeLight);
        this.accent = Color.decode(accent);
        this.accentLight = Color.decode(accentLight);
        this.text = Color.decode(text);
        this.textDim = Color.decode(textDim);
        this.shadow = Color.decode("#0a080c");
        this.hp = Color.decode("#c94b3f");
        this.hpBack = Color.decode("#24100e");
        this.slot = Color.decode("#241a14");
    }

    public Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }
}
