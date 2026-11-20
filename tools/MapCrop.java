import my2dgame.Gamepanel;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;

/** Renders one 960x768 native-scale map crop, for tuning title-scene views. */
public class MapCrop {
    public static void main(String[] args) throws Exception {
        int map = Integer.parseInt(args[0]);
        int viewX = Integer.parseInt(args[1]);
        int viewY = Integer.parseInt(args[2]);
        String out = args[3];

        Gamepanel gp = new Gamepanel();
        gp.setupgame();
        BufferedImage img = new BufferedImage(960, 768, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        gp.tileM.drawView(g, map, viewX, viewY, 960, 768, 0);
        g.dispose();
        ImageIO.write(img, "png", new File(out));
        System.out.println("wrote " + out);
    }
}
