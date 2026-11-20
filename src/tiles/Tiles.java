package tiles;

import java.awt.image.BufferedImage;

/**
 * One logical tile. The image is a sub-image of a shared atlas page, so
 * thousands of tile IDs point into the same two BufferedImages.
 */
public class Tiles {
    public BufferedImage image;
    public boolean collision = false;
    /** True when every pixel is alpha=255; lets the renderer use a copy blit. */
    public boolean opaque = true;
    /** Optional looping frames (water shimmer), chosen per map cell. */
    public BufferedImage[] animation;
    /** Optional static brightness variants (road), chosen per map cell. */
    public BufferedImage[] variants;
}
