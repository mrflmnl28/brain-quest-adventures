import my2dgame.Gamepanel;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/** Renders full biome maps at 1:4 for picking title-screen crops. */
public class MapPreview {
    public static void main(String[] args) throws Exception {
        String outDir = args.length > 0 ? args[0] : "tools/map-preview";
        new File(outDir).mkdirs();

        Gamepanel gp = new Gamepanel();
        gp.setupgame();
        int tile = gp.PlayerTileSize;
        int w = gp.maxWorldCol * tile;
        int h = gp.maxWorldRow * tile;

        int[] maps = {6, 7, 10, 9, 8};
        String[] names = {"forest", "winter", "desert", "cliff", "cave"};
        for (int i = 0; i < maps.length; i++) {
            BufferedImage full = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = full.createGraphics();
            gp.tileM.drawView(g, maps[i], 0, 0, w, h, 0);
            g.dispose();

            BufferedImage small = new BufferedImage(w / 4, h / 4, BufferedImage.TYPE_INT_RGB);
            Graphics2D sg = small.createGraphics();
            sg.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            sg.drawImage(full, 0, 0, small.getWidth(), small.getHeight(), null);
            sg.dispose();
            ImageIO.write(small, "png", new File(outDir, names[i] + "-map.png"));
            System.out.println(names[i] + " -> " + maps[i]);
        }
    }
}
