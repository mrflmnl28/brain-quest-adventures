package environment;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;
import my2dgame.Gamepanel;


public class Lighting {
    Gamepanel gp;
    BufferedImage darknessFilter;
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
        
        int radius = gp.player.currentLight == null ? -1 : gp.player.currentLight.lightRadius;
        int centerX = lightCenterX();
        int centerY = lightCenterY();

        if(gp.player.currentLight == null){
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
        int radius = gp.player.currentLight == null ? -1 : gp.player.currentLight.lightRadius;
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

    public void update(){
        if (lightSourceNeedsRebuild()) {
            setLightSource();
        }

        dayCounter = Math.floorMod(dayCounter + 1, CYCLE_LENGTH);
        recalculateDayStateFromCounter();
    }
    
    public void draw(Graphics2D g2){
        boolean outdoor = gp.currentArea == gp.outside || gp.currentArea == gp.lobby;
        if (outdoor) {
            // Broad daylight has nothing to composite. This used to blit a
            // full-screen transparent image every frame.
            if (filterAlpha > 0.001f && darknessFilter != null) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, filterAlpha));
                g2.drawImage(darknessFilter, 0, 0, null);
            }
        } else if (gp.currentArea == gp.dungeon && darknessFilter != null) {
            g2.drawImage(darknessFilter, 0, 0, null);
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
