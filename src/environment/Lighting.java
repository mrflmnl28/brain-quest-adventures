package environment;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import my2dgame.Gamepanel;


public class Lighting {
    Gamepanel gp;
    BufferedImage darknessFilter;
    private BufferedImage dynamicFilter;
    private final List<int[]> worldLightsScratch = new ArrayList<>();
    private static final float[] CUTOUT_FRACTIONS = {0.0f, 0.32f, 0.66f, 1.0f};
    private static final Color[] CUTOUT_COLORS = {
            new Color(0, 0, 0, 242),
            new Color(0, 0, 0, 186),
            new Color(0, 0, 0, 86),
            new Color(0, 0, 0, 0)
    };
    private static final float[] BLOOM_FRACTIONS = {0.0f, 0.24f, 0.62f, 1.0f};
    public int dayCounter;
    public float filterAlpha = 0f;
    
    public final int day = 0;
    public final int dusk = 1;
    public final int night = 2;
    public final int dawn = 3;
    public int dayState;

    /** Phase lengths in fixed-update ticks (60 per second). */
    public static final int DAY_LENGTH = 36000;
    public static final int DUSK_LENGTH = 1200;
    public static final int NIGHT_LENGTH = 6000;
    public static final int DAWN_LENGTH = 1200;
    public static final int CYCLE_LENGTH = DAY_LENGTH + DUSK_LENGTH + NIGHT_LENGTH + DAWN_LENGTH;

    // Cache key for the expensive radial-gradient image.
    private int lastCenterX = Integer.MIN_VALUE;
    private int lastCenterY = Integer.MIN_VALUE;
    private int lastRadius = Integer.MIN_VALUE;
    private int lastTileSize = Integer.MIN_VALUE;
    private int lastWidth = Integer.MIN_VALUE;
    private int lastHeight = Integer.MIN_VALUE;

    public Lighting(Gamepanel gp){
        this.gp = gp;
        setLightSource();
    }
    
    public void setLightSource(){
        if (gp.screenWidth <= 0 || gp.screenHeight <= 0) {
            return;
        }
        darknessFilter = new BufferedImage(gp.screenWidth, gp.screenHeight, BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g2 = (Graphics2D)darknessFilter.getGraphics();
        
        int radius = gp.player != null ? gp.player.getEffectiveLightRadius() : -1;
        int centerX = lightCenterX();
        int centerY = lightCenterY();

        if (radius <= 0) {
            g2.setColor(new Color(0,0,0.1f,0.98f));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        } else {
            Color color[] = new Color[12];
            float fraction[] = new float[12];
            
            color[0] = new Color(0,0,0.1f,0.1f);
            color[1] = new Color(0,0,0.1f,0.42f);
            color[2] = new Color(0,0,0.1f,0.52f);
            color[3] = new Color(0,0,0.1f,0.61f);
            color[4] = new Color(0,0,0.1f,0.69f);
            color[5] = new Color(0,0,0.1f,0.76f);
            color[6] = new Color(0,0,0.1f,0.82f);
            color[7] = new Color(0,0,0.1f,0.87f);
            color[8] = new Color(0,0,0.1f,0.91f);
            color[9] = new Color(0,0,0.1f,0.94f);
            color[10] = new Color(0,0,0.1f,0.96f);
            color[11] = new Color(0,0,0.1f,0.98f);
            
            fraction[0] = 0.1f;
            fraction[1] = 0.4f;
            fraction[2] = 0.5f;
            fraction[3] = 0.6f;
            fraction[4] = 0.65f;
            fraction[5] = 0.7f;
            fraction[6] = 0.75f;
            fraction[7] = 0.8f;
            fraction[8] = 0.85f;
            fraction[9] = 0.9f;
            fraction[10] = 0.95f;
            fraction[11] = 1f;
            
            RadialGradientPaint gPaint = new RadialGradientPaint(centerX, centerY, radius, fraction, color);
            
            g2.setPaint(gPaint);
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        }
        
        g2.dispose();

        lastCenterX = centerX;
        lastCenterY = centerY;
        lastRadius = radius;
        lastTileSize = gp.PlayerTileSize;
        lastWidth = gp.screenWidth;
        lastHeight = gp.screenHeight;
        gp.player.lightUpdated = false;
    }

    private int lightCenterX() {
        return (int) (gp.player.screenX + gp.PlayerTileSize / 2.0);
    }

    private int lightCenterY() {
        return (int) (gp.player.screenY + gp.PlayerTileSize / 2.0);
    }

    private boolean lightSourceNeedsRebuild() {
        if (darknessFilter == null
                || darknessFilter.getWidth() != gp.screenWidth
                || darknessFilter.getHeight() != gp.screenHeight) {
            return true;
        }
        if (gp.player.lightUpdated) {
            return true;
        }
        int radius = gp.player != null ? gp.player.getEffectiveLightRadius() : -1;
        return radius != lastRadius
                || lightCenterX() != lastCenterX
                || lightCenterY() != lastCenterY
                || gp.PlayerTileSize != lastTileSize;
    }

    /** Derives phase and tint from {@link #dayCounter} (total cycle ticks). */
    public void recalculateDayStateFromCounter() {
        int totalTicks = Math.floorMod(dayCounter, CYCLE_LENGTH);

        if (totalTicks < DAY_LENGTH) {
            dayState = day;
            filterAlpha = 0f;
        } else if (totalTicks < DAY_LENGTH + DUSK_LENGTH) {
            dayState = dusk;
            filterAlpha = (totalTicks - DAY_LENGTH) / (float) DUSK_LENGTH;
        } else if (totalTicks < DAY_LENGTH + DUSK_LENGTH + NIGHT_LENGTH) {
            dayState = night;
            filterAlpha = 1f;
        } else {
            dayState = dawn;
            filterAlpha = 1f - (totalTicks - DAY_LENGTH - DUSK_LENGTH - NIGHT_LENGTH) / (float) DAWN_LENGTH;
        }
        filterAlpha = Math.max(0f, Math.min(1f, filterAlpha));
    }

    private void ensureDynamicFilter() {
        if (dynamicFilter == null
                || dynamicFilter.getWidth() != gp.screenWidth
                || dynamicFilter.getHeight() != gp.screenHeight) {
            dynamicFilter = new BufferedImage(gp.screenWidth, gp.screenHeight, BufferedImage.TYPE_INT_ARGB_PRE);
        }
    }

    /** Collects visible world light sources in screen space: {screenX, screenY, radiusPx, style}. */
    private List<int[]> collectVisibleWorldLights() {
        worldLightsScratch.clear();
        if (gp.player == null) return worldLightsScratch;

        List<int[]> raw = new ArrayList<>();
        if (gp.worldNodes != null) {
            gp.worldNodes.collectWorldLights(gp.currentMap, raw);
        }
        if (gp.placeables != null) {
            gp.placeables.collectWorldLights(gp.currentMap, raw);
        }
        if (gp.bombs != null) {
            gp.bombs.collectOverworldLights(gp.currentMap, raw);
        }
        if (raw.isEmpty()) return worldLightsScratch;

        double camX = (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null)
                ? gp.player.worldx - gp.player.screenX
                : gp.cameraFocusTarget.worldx - gp.screenWidth / 2.0 + gp.PlayerTileSize / 2.0;
        double camY = (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null)
                ? gp.player.worldy - gp.player.screenY
                : gp.cameraFocusTarget.worldy - gp.screenHeight / 2.0 + gp.PlayerTileSize / 2.0;

        for (int[] w : raw) {
            int sx = (int) Math.round(w[0] - camX);
            int sy = (int) Math.round(w[1] - camY);
            int baseRad = w[2];
            // Subtle warm organic lantern/fire shimmer
            int flicker = (int) Math.round(Math.sin(gp.frameCount * 0.09 + w[0] * 0.05) * (w[3] == 1 ? 7.0 : 3.5));
            int rad = Math.max(48, baseRad + flicker);
            if (sx + rad < 0 || sx - rad > gp.screenWidth || sy + rad < 0 || sy - rad > gp.screenHeight) {
                continue;
            }
            worldLightsScratch.add(new int[]{sx, sy, rad, w[3]});
        }
        return worldLightsScratch;
    }

    public void update(){
        if (lightSourceNeedsRebuild()) {
            setLightSource();
        }

        dayCounter = Math.floorMod(dayCounter + 1, CYCLE_LENGTH);
        recalculateDayStateFromCounter();
    }
    
    public void draw(Graphics2D g2){
        boolean outdoor = gp.currentArea == gp.outside || gp.currentArea == gp.lobby;
        float effectiveAlpha = 0f;
        if (outdoor) {
            // Broad daylight has nothing to composite.
            if (filterAlpha > 0.001f && darknessFilter != null) {
                effectiveAlpha = filterAlpha;
            }
        } else if (gp.currentArea == gp.dungeon && darknessFilter != null) {
            effectiveAlpha = 1f;
        }

        if (effectiveAlpha > 0.001f && darknessFilter != null) {
            List<int[]> visibleLights = collectVisibleWorldLights();
            if (visibleLights.isEmpty()) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, effectiveAlpha));
                g2.drawImage(darknessFilter, 0, 0, null);
            } else {
                ensureDynamicFilter();
                Graphics2D dg = dynamicFilter.createGraphics();
                dg.setComposite(AlphaComposite.Src);
                dg.drawImage(darknessFilter, 0, 0, null);
                // Punch smooth additive/multiplicative radial cutouts for each harbor lantern, campfire & furnace
                dg.setComposite(AlphaComposite.DstOut);
                for (int[] light : visibleLights) {
                    int lx = light[0];
                    int ly = light[1];
                    float rad = light[2];
                    dg.setPaint(new RadialGradientPaint(lx, ly, rad, CUTOUT_FRACTIONS, CUTOUT_COLORS));
                    dg.fillOval((int) (lx - rad), (int) (ly - rad), (int) (rad * 2), (int) (rad * 2));
                }
                dg.dispose();

                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, effectiveAlpha));
                g2.drawImage(dynamicFilter, 0, 0, null);

                // Warm golden harbor lantern / firelight ambient bloom over the night scene
                g2.setComposite(AlphaComposite.SrcOver);
                for (int[] light : visibleLights) {
                    int lx = light[0];
                    int ly = light[1];
                    float rad = light[2] * 0.72f;
                    boolean fire = light[3] == 1;
                    int aCore = Math.min(255, (int) Math.round((fire ? 96 : 82) * effectiveAlpha));
                    int aMid  = Math.min(255, (int) Math.round((fire ? 46 : 38) * effectiveAlpha));
                    int aSoft = Math.min(255, (int) Math.round((fire ? 16 : 14) * effectiveAlpha));
                    Color[] bloomColors = fire
                            ? new Color[]{new Color(255, 198, 96, aCore), new Color(255, 148, 48, aMid), new Color(235, 102, 28, aSoft), new Color(235, 102, 28, 0)}
                            : new Color[]{new Color(255, 240, 170, aCore), new Color(255, 206, 98, aMid), new Color(245, 172, 64, aSoft), new Color(245, 172, 64, 0)};
                    g2.setPaint(new RadialGradientPaint(lx, ly, rad, BLOOM_FRACTIONS, bloomColors));
                    g2.fillOval((int) (lx - rad), (int) (ly - rad), (int) (rad * 2), (int) (rad * 2));
                }
            }
        }

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        // Debug-only day-phase label. It used to be drawn on every frame in
        // production at (850, 750), on top of the game.
        if (Gamepanel.DEBUG) {
            String situation = "";
            switch(dayState){
                case day: situation = "Day"; break;
                case dusk: situation = "Dusk"; break;
                case night: situation = "Night"; break;
                case dawn: situation = "Dawn"; break;
            }

            int textX = 850;
            int textY = 750;
            g2.setFont(g2.getFont().deriveFont(50f));
            g2.setColor(Color.BLACK);
            g2.drawString(situation, textX - 1, textY);
            g2.drawString(situation, textX + 1, textY);
            g2.drawString(situation, textX, textY - 1);
            g2.drawString(situation, textX, textY + 1);
            g2.setColor(Color.white);
            g2.drawString(situation, textX, textY);
        }
    }
}
