package my2dgame;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Random;

public class LeafWindEffect {
    private Gamepanel gp;
    private ArrayList<LeafParticle> leafParticles;
    private Random random;
    private final int MAX_PARTICLES = 40; // Less dense than sandstorm
    private final int TOWN_MAP_ID = 0; // Change this to your actual town map ID

    public LeafWindEffect(Gamepanel gp) {
        this.gp = gp;
        this.random = new Random();
        this.leafParticles = new ArrayList<>();
        initializeParticles();
    }

    private void initializeParticles() {
        for (int i = 0; i < MAX_PARTICLES; i++) {
            leafParticles.add(createParticle(true));
        }
    }

    private LeafParticle createParticle(boolean initial) {
        int x = random.nextInt(gp.screenWidth);
        int y = initial ? random.nextInt(gp.screenHeight) : -random.nextInt(100); // Spawn from top
        int size = random.nextInt(6) + 4; // Bigger than sand
        float alpha = (random.nextInt(30) + 70) / 100f;

        double speedX = 0; // Controlled by oscillation
        double speedY = 0.5 + random.nextDouble() * 1.5;
        double windOffset = random.nextDouble() * 10; // For sine wave timing

        // Autumn-like colors (adjust for green/spring as needed)
        int r = 80 + random.nextInt(100);
        int g = 100 + random.nextInt(80);
        int b = 20 + random.nextInt(40);
        Color color = new Color(r, g, b, (int)(alpha * 255));

        return new LeafParticle(x, y, size, alpha, speedX, speedY, windOffset, color);
    }

    public void update() {
        if (gp.currentMap != TOWN_MAP_ID) {
            return;
        }

        long time = System.currentTimeMillis();

        for (int i = 0; i < leafParticles.size(); i++) {
            LeafParticle p = leafParticles.get(i);
            p.y += p.speedY;
            p.x += Math.sin(time * 0.002 + p.windOffset) * 1.5;

            if (p.y > gp.screenHeight || p.x < -20 || p.x > gp.screenWidth + 20) {
                leafParticles.set(i, createParticle(false));
            }
        }
    }

    public void draw(Graphics2D g2) {
        if (gp.currentMap != TOWN_MAP_ID) {
            return;
        }

        Color originalColor = g2.getColor();

        for (LeafParticle p : leafParticles) {
            // Simulated blur background for softness
            int blurSize = p.size * 2;
            g2.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), (int)(p.alpha * 255 * 0.3)));
            g2.fillOval((int) p.x - blurSize / 2, (int) p.y - blurSize / 2, blurSize, blurSize);

            // Main leaf body
            g2.setColor(p.color);
            g2.fillOval((int) p.x - p.size / 2, (int) p.y - p.size / 2, p.size, p.size);
        }

        g2.setColor(originalColor);
    }

    private class LeafParticle {
        double x, y;
        int size;
        float alpha;
        double speedX, speedY;
        double windOffset;
        Color color;

        public LeafParticle(double x, double y, int size, float alpha, double speedX, double speedY, double windOffset, Color color) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.alpha = alpha;
            this.speedX = speedX;
            this.speedY = speedY;
            this.windOffset = windOffset;
            this.color = color;
        }
    }
}
