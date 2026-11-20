 //(modified by warren)

package my2dgame;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Random;

public class SnowEffect {
    private Gamepanel gp;
    private ArrayList<Snowflake> snowflakes;
    private Random random;
    private final int MAX_SNOWFLAKES = 150;
    private final int WINTER_MAP_ID = 7; // map ID
    
    public SnowEffect(Gamepanel gp) {
        this.gp = gp;
        this.random = new Random();
        this.snowflakes = new ArrayList<>();
        initializeSnowflakes();
    }
    
    private void initializeSnowflakes() {
        for (int i = 0; i < MAX_SNOWFLAKES; i++) {
            snowflakes.add(createSnowflake(true));
        }
    }
    
    private Snowflake createSnowflake(boolean initial) {
        int x = random.nextInt(gp.screenWidth);
        int y = initial ? random.nextInt(gp.screenHeight) : -10;
        int size = random.nextInt(6) + 1;
        float alpha = (random.nextInt(40) + 60) / 100f;
        double speed = 0.5 + random.nextDouble() * 1.0;
        double windOffset = random.nextDouble() * 0.3 - 0.15;

        //visible color
        int shade = 160 + random.nextInt(61); //light gray
        Color color = new Color(shade, shade, shade);

        return new Snowflake(x, y, size, alpha, speed, windOffset, color);
    }

    
    public void update() {
        if (gp.currentMap != WINTER_MAP_ID) {
            return;
        }
        
        for (int i = 0; i < snowflakes.size(); i++) {
            Snowflake flake = snowflakes.get(i);
            flake.y += flake.speed;
            flake.x += flake.windOffset;
            
            if (flake.y > gp.screenHeight) {
                snowflakes.set(i, createSnowflake(false));
            }
            if (flake.x < -10 || flake.x > gp.screenWidth + 10) {
                snowflakes.set(i, createSnowflake(false));
            }
        }
    }
    
    public void draw(Graphics2D g2) {
        if (gp.currentMap != WINTER_MAP_ID) {
            return;
        }

        Color originalColor = g2.getColor();
        for (Snowflake flake : snowflakes) {
            int glowSize = flake.size * 2;
            int glowX = (int) flake.x - flake.size / 2;
            int glowY = (int) flake.y - flake.size / 2;

            int glowShade = 220;
            g2.setColor(new Color(glowShade, glowShade, glowShade, 100));
            g2.fillOval(glowX, glowY, glowSize, glowSize);

            g2.setColor(flake.color);
            g2.fillOval((int) flake.x, (int) flake.y, flake.size, flake.size);
        }
        g2.setColor(originalColor);
    }
    
    private class Snowflake {
        double x, y;
        int size;
        float alpha;
        double speed;
        double windOffset;
        Color color;
        
         public Snowflake(double x, double y, int size, float alpha, double speed, double windOffset, Color color) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.alpha = alpha;
        this.speed = speed;
        this.windOffset = windOffset;
        this.color = color;
    }
    }
}