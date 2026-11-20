package tiles;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import javax.imageio.ImageIO;
import my2dgame.Gamepanel;

/**
 * Tile map loader + atlas renderer.
 *
 * The original 11k setup() calls are replaced by a generated manifest:
 *   /tiles/atlas/tiles-atlas.txt
 *   /tiles/atlas/tiles-0.png, tiles-1.png ...
 *
 * Numeric tile IDs in the map files are unchanged, so the data pipeline
 * (and the future web port) can keep using the same maps.
 */
public class tilemanager {
    Gamepanel gp;
    public Tiles[] tile;

    public int mapTileNum[][][];

    private BufferedImage[] atlasPages;
    public int atlasPageCount;
    public int registeredTileCount;
    public int lastDrawnTiles;

    private Tiles fallbackTile;

    public tilemanager(Gamepanel gp) {
        this.gp = gp;

        tile = new Tiles[16000];
        mapTileNum = new int[gp.maxMap][gp.maxWorldCol][gp.maxWorldRow];

        createFallbackTile();
        loadTileAtlas();

        loadMap("/maps/map01_1.txt", 0);
        loadMap("/maps/interior01.txt", 1);
        loadMap("/maps/way.txt", 2);
        loadMap("/maps/BHinterior.txt", 3);
        loadMap("/maps/merchantinterior.txt", 4);
        loadMap("/maps/characterTent.txt", 5);
        loadMap("/maps/forest.txt", 6);
        loadMap("/maps/maps_winter.txt", 7);
        loadMap("/maps/cave.txt", 8);
        loadMap("/maps/caveint.txt", 16);
        loadMap("/maps/cliff.txt", 9);
        loadMap("/maps/desert_maps.txt", 10);
        loadMap("/maps/forestInterior.txt", 11);
        loadMap("/maps/winter_interior.txt", 12);
        loadMap("/maps/winter_boss_interior.txt", 13);
        loadMap("/maps/CIBoss.txt", 14);
        loadMap("/maps/CINTcliff.txt", 15);
        loadMap("/maps/desert_interior.txt", 19);
        loadMap("/maps/desert_boss_interior.txt", 17);
        loadMap("/maps/BforestInt.txt", 18);
    }

    private void createFallbackTile() {
        fallbackTile = new Tiles();
        BufferedImage img = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(new Color(255, 0, 255));
        g2.fillRect(0, 0, 48, 48);
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, 24, 24);
        g2.fillRect(24, 24, 24, 24);
        g2.dispose();
        fallbackTile.image = img;
        fallbackTile.collision = false;
    }

    /**
     * Reads the generated tile manifest and creates one shared sub-image per
     * tile ID. Sub-images share the page raster, so the whole tileset is only
     * two BufferedImages in memory.
     */
    public void loadTileAtlas() {
        long start = System.nanoTime();
        ImageIO.setUseCache(false); // stream reads: no temp-file cache (5-7x faster here)
        try (InputStream is = getClass().getResourceAsStream("/tiles/atlas/tiles-atlas.txt")) {
            if (is == null) {
                System.err.println("[tilemanager] tiles-atlas.txt not found on classpath");
                return;
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            int pages = 0;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] p = line.split("\t");
                switch (p[0]) {
                    case "pages":
                        pages = Integer.parseInt(p[1]);
                        atlasPages = new BufferedImage[pages];
                        break;
                    case "page": {
                        int idx = Integer.parseInt(p[1]);
                        String file = p[2];
                        BufferedImage page = ImageIO.read(
                                getClass().getResourceAsStream("/tiles/atlas/" + file));
                        if (page == null) {
                            System.err.println("[tilemanager] missing atlas page " + file);
                        } else {
                            atlasPages[idx] = page;
                        }
                        break;
                    }
                    case "tiles": {
                        int count = Integer.parseInt(p[1]);
                        for (int i = 0; i < count; i++) {
                            String row = br.readLine();
                            if (row == null) {
                                break;
                            }
                            String[] t = row.split("\t");
                            int id = Integer.parseInt(t[0]);
                            int page = Integer.parseInt(t[1]);
                            int x = Integer.parseInt(t[2]);
                            int y = Integer.parseInt(t[3]);
                            int w = Integer.parseInt(t[4]);
                            int h = Integer.parseInt(t[5]);
                            boolean collision = "1".equals(t[6]);
                            boolean opaque = t.length < 9 || !"0".equals(t[8]);
                            String tileName = t.length > 7 ? t[7] : "";

                            Tiles tileObj = new Tiles();
                            tileObj.collision = collision;
                            tileObj.opaque = opaque;
                            if (page >= 0 && page < atlasPages.length
                                    && atlasPages[page] != null) {
                                tileObj.image = atlasPages[page].getSubimage(x, y, w, h);
                            } else {
                                tileObj.image = fallbackTile.image;
                            }
                            if (tileName.startsWith("water")) {
                                tileObj.animation = waterFrames(tileObj.image);
                            } else if (tileName.startsWith("road")) {
                                tileObj.variants = brightnessVariants(tileObj.image);
                            }
                            if (id >= 0 && id < tile.length) {
                                tile[id] = tileObj;
                                registeredTileCount++;
                            }
                        }
                        break;
                    }
                    default:
                        // Unknown header line; ignore for forward compatibility.
                        break;
                }
            }
            atlasPageCount = pages;
            System.out.printf(
                    "[tilemanager] atlas loaded: %d pages, %d tile ids, %.1f ms%n",
                    pages, registeredTileCount, (System.nanoTime() - start) / 1_000_000.0);
        } catch (Exception e) {
            System.err.println("[tilemanager] Failed to load tile atlas");
            e.printStackTrace();
        }
    }

    /**
     * Reads a 50x50 space-separated map file. The original split the same row
     * inside the column loop and silently swallowed every error; this version
     * parses once per row and reports bad data instead of hiding it.
     */
    public void loadMap(String filePath, int map) {
        try (InputStream is = getClass().getResourceAsStream(filePath)) {
            if (is == null) {
                System.err.println("[tilemanager] missing map " + filePath);
                return;
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            for (int row = 0; row < gp.maxWorldRow; row++) {
                String line = br.readLine();
                if (line == null) {
                    break;
                }
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] numbers = line.split("\\s+");
                int limit = Math.min(gp.maxWorldCol, numbers.length);
                for (int col = 0; col < limit; col++) {
                    try {
                        mapTileNum[map][col][row] = Integer.parseInt(numbers[col]);
                    } catch (NumberFormatException e) {
                        System.err.printf(
                                "[tilemanager] %s row %d col %d: bad tile '%s'%n",
                                filePath, row, col, numbers[col]);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[tilemanager] failed to load map " + filePath);
            e.printStackTrace();
        }
    }

    /**
     * Four vertical rolls of a water tile. The renderer picks a different
     * phase per map cell, so a large lake shimmers instead of looking like
     * one repeating stamp.
     */
    private BufferedImage[] waterFrames(BufferedImage source) {
        if (source == null) {
            return null;
        }
        int width = source.getWidth();
        int height = source.getHeight();
        BufferedImage[] frames = new BufferedImage[4];
        frames[0] = source;
        for (int frame = 1; frame < frames.length; frame++) {
            int shift = frame * 4;
            BufferedImage copy = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < height; y++) {
                int sourceY = Math.floorMod(y - shift, height);
                int[] row = source.getRGB(0, sourceY, width, 1, null, 0, width);
                copy.setRGB(0, y, width, 1, row, 0, width);
            }
            frames[frame] = copy;
        }
        return frames;
    }

    /**
     * Four pre-scaled copies of an opaque tile. The renderer hashes the map
     * cell and picks one, which breaks the visible 48px wallpaper repeat of
     * long roads without touching the map data or costing per-frame work.
     */
    private BufferedImage[] brightnessVariants(BufferedImage source) {
        if (source == null) {
            return null;
        }
        float[] factors = {1.0f, 0.955f, 1.035f, 0.98f};
        BufferedImage[] out = new BufferedImage[factors.length];
        out[0] = source;
        int width = source.getWidth();
        int height = source.getHeight();

        for (int variant = 1; variant < factors.length; variant++) {
            int[] lut = new int[256];
            for (int channel = 0; channel < 256; channel++) {
                lut[channel] = Math.max(0, Math.min(255, Math.round(channel * factors[variant])));
            }
            BufferedImage copy = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int argb = source.getRGB(x, y);
                    int a = (argb >>> 24) & 0xFF;
                    int r = lut[(argb >>> 16) & 0xFF];
                    int g = lut[(argb >>> 8) & 0xFF];
                    int b = lut[argb & 0xFF];
                    copy.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
                }
            }
            out[variant] = copy;
        }
        return out;
    }

    /**
     * Draws only the tiles inside the camera window. On a 960x768 screen this
     * is ~21x17 cells instead of scanning all 2,500 world cells every frame.
     */
    public void draw(Graphics2D g2) {
        double viewLeft;
        double viewTop;

        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            viewLeft = gp.player.worldx - gp.player.screenX;
            viewTop = gp.player.worldy - gp.player.screenY;
        } else {
            viewLeft = gp.cameraFocusTarget.worldx - gp.screenWidth / 2.0 + gp.PlayerTileSize / 2.0;
            viewTop = gp.cameraFocusTarget.worldy - gp.screenHeight / 2.0 + gp.PlayerTileSize / 2.0;
        }

        drawView(g2, gp.currentMap, viewLeft, viewTop,
                gp.screenWidth, gp.screenHeight, (int) gp.frameCount);
    }

    /**
     * Camera-free variant used by the title screen: renders any loaded map at
     * any world offset without touching gp.currentMap or the player camera.
     *
     * @param tick animation clock; pass gp.frameCount in gameplay and a
     *             time-based counter on screens that do not run update().
     */
    public void drawView(Graphics2D g2, int map, double viewLeft, double viewTop,
                         int viewWidth, int viewHeight, int tick) {
        int tileSize = gp.PlayerTileSize;
        int mapIndex = (map >= 0 && map < mapTileNum.length) ? map : gp.currentMap;
        int startCol = Math.max(0, (int) (viewLeft / tileSize) - 1);
        int endCol = Math.min(gp.maxWorldCol, (int) ((viewLeft + viewWidth) / tileSize) + 2);
        int startRow = Math.max(0, (int) (viewTop / tileSize) - 1);
        int endRow = Math.min(gp.maxWorldRow, (int) ((viewTop + viewHeight) / tileSize) + 2);

        int drawn = 0;
        java.awt.Composite originalComposite = g2.getComposite();
        boolean copyMode = false;
        for (int row = startRow; row < endRow; row++) {
            for (int col = startCol; col < endCol; col++) {
                int tileNum = mapTileNum[mapIndex][col][row];
                Tiles t = (tileNum >= 0 && tileNum < tile.length) ? tile[tileNum] : null;
                if (t == null || t.image == null) {
                    t = fallbackTile;
                }

                // Opaque tiles are copied instead of blended: same pixels,
                // roughly half the cost on a software backbuffer.
                if (t.opaque) {
                    if (!copyMode) {
                        g2.setComposite(AlphaComposite.Src);
                        copyMode = true;
                    }
                } else if (copyMode) {
                    g2.setComposite(AlphaComposite.SrcOver);
                    copyMode = false;
                }

                int worldX = col * tileSize;
                int worldY = row * tileSize;
                int screenX = (int) (worldX - viewLeft);
                int screenY = (int) (worldY - viewTop);

                BufferedImage tileImage = t.image;
                if (t.animation != null) {
                    int phase = (int) ((tick / 12 + col * 2 + row * 3)
                            & (t.animation.length - 1));
                    tileImage = t.animation[phase];
                } else if (t.variants != null) {
                    int pick = ((col * 73856093) ^ (row * 19349663)) & (t.variants.length - 1);
                    tileImage = t.variants[pick];
                }

                if (tileImage.getWidth() == tileSize && tileImage.getHeight() == tileSize) {
                    g2.drawImage(tileImage, screenX, screenY, null);
                } else {
                    g2.drawImage(tileImage, screenX, screenY, tileSize, tileSize, null);
                }
                drawn++;
            }
        }
        g2.setComposite(originalComposite);
        lastDrawnTiles = drawn;
    }
}
