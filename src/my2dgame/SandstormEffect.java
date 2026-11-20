package my2dgame;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Random;

public class SandstormEffect {
    private Gamepanel gp;
    private ArrayList<SandParticle> sandParticles;
    private Random random;
    private final int MAX_PARTICLES = 200; 
    private final int DESERT_MAP_ID = 10; 

    public SandstormEffect(Gamepanel gp) {
        this.gp = gp;
        this.random = new Random();
        this.sandParticles = new ArrayList<>();
        initializeParticles();
    }

    private void initializeParticles() {
        for (int i = 0; i < MAX_PARTICLES; i++) {
            sandParticles.add(createParticle(true));
        }
    }

    private SandParticle createParticle(boolean initial) {
        int x = random.nextInt(gp.screenWidth);
        int y = initial ? random.nextInt(gp.screenHeight) : random.nextInt(gp.screenHeight);
        int size = random.nextInt(4) + 2; 
        float alpha = (random.nextInt(30) + 70) / 100f; 
        double speedX = 1.5 + random.nextDouble() * 2.5; 
        double speedY = random.nextDouble() * 0.5; 
        double windOffset = random.nextDouble() * 0.3 - 0.15; 

        int r = 180 + random.nextInt(20); 
        int g = 140 + random.nextInt(20); 
        int b = 80 + random.nextInt(20);  
        Color color = new Color(r, g, b, (int)(alpha * 255));

        return new SandParticle(x, y, size, alpha, speedX, speedY, windOffset, color);
    }

    public void update() {
        if (gp.currentMap != DESERT_MAP_ID) {
            return;
        }

        for (int i = 0; i < sandParticles.size(); i++) {
            SandParticle particle = sandParticles.get(i);
            particle.x += particle.speedX + particle.windOffset;
            particle.y += particle.speedY;

            if (particle.x > gp.screenWidth || particle.y > gp.screenHeight || particle.x < -10) {
                sandParticles.set(i, createParticle(false));
            }
        }
    }

    public void draw(Graphics2D g2) {
        if (gp.currentMap != DESERT_MAP_ID) {
            return;
        }

        Color originalColor = g2.getColor();
        for (SandParticle particle : sandParticles) {

            int blurSize = particle.size * 2;
            g2.setColor(new Color(particle.color.getRed(), particle.color.getGreen(), particle.color.getBlue(), (int)(particle.alpha * 255 * 0.3)));
            g2.fillOval((int) particle.x - blurSize / 2, (int) particle.y - blurSize / 2, blurSize, blurSize);
            g2.setColor(particle.color);
            g2.fillOval((int) particle.x - particle.size / 2, (int) particle.y - particle.size / 2, particle.size, particle.size);
        }
        g2.setColor(originalColor);
    }

    private class SandParticle {
        double x, y;
        int size;
        float alpha;
        double speedX, speedY;
        double windOffset;
        Color color;

        public SandParticle(double x, double y, int size, float alpha, double speedX, double speedY, double windOffset, Color color) {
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