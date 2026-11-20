package my2dgame;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

public class BossDefeatEffect {
    private boolean active = false;
    private int duration = 120; // frames (2 seconds at 60 FPS)
    private int frameCount = 0;
    private final Random random = new Random();

    // Boss position and size
    private final int bossX, bossY, bossWidth, bossHeight;

    public BossDefeatEffect(int bossX, int bossY, int bossWidth, int bossHeight) {
        this.bossX = bossX;
        this.bossY = bossY;
        this.bossWidth = bossWidth;
        this.bossHeight = bossHeight;
    }

    public void start() {
        active = true;
        frameCount = 0;
    }

    public void update() {
        if (active) {
            frameCount++;
            if (frameCount > duration) {
                active = false;
            }
        }
    }

    public void draw(Graphics2D g2, int screenWidth, int screenHeight) {
        if (!active) return;

        // 1. Draw Sparkles on Boss
        g2.setColor(Color.YELLOW);
        for (int i = 0; i < 20; i++) {
            int x = bossX + random.nextInt(bossWidth);
            int y = bossY + random.nextInt(bossHeight);
            g2.fillOval(x, y, 3, 3); // sparkle dots
        }

        // 2. Blinking Screen (every 10 frames on/off)
        if ((frameCount / 10) % 2 == 0) {
            g2.setColor(new Color(255, 255, 255, 128)); // semi-transparent white
            g2.fillRect(0, 0, screenWidth, screenHeight);
        }
    }

    public boolean isActive() {
        return active;
    }
}
