package my2dgame;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public class Utilitytool {

    /**
     * Pixel-art scaler.
     *
     * Returning the original when the target size already matches avoids the
     * old 48x48 -> new 48x48 copy for every tile and sprite. Scaled copies are
     * ARGB so indexed source images are not remapped through a default palette.
     */
    public BufferedImage scaleImage(BufferedImage original, int width, int height) {
        if (original == null) {
            return null;
        }
        if (width <= 0 || height <= 0) {
            return original;
        }
        if (original.getWidth() == width && original.getHeight() == height) {
            return original;
        }
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(original, 0, 0, width, height, null);
        g2.dispose();
        return scaled;
    }
}
