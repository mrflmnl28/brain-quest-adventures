package my2dgame;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.Random;

public class ForestWindEffect {
    private Gamepanel gp;
    private ArrayList<Particle> particles;
    private Random random;
    private final int MAX_PARTICLES = 300;
    private final int FOREST_MAP_ID = 6; // Your forest map ID
    private final int PARTICLE_LIFESPAN = 7000;
    private final double WIND_SPEED = 1.2;
    private long frameCounter = 0;

    public ForestWindEffect(Gamepanel gp) {
        this.gp = gp;
        this.random = new Random();
        this.particles = new ArrayList<>();
    }

    public void update() {
        if (gp.currentMap != FOREST_MAP_ID) return;

        frameCounter++;

        // Update existing particles
        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle p = particles.get(i);

            // Base motion
            p.y += p.speedY;
            p.x += Math.sin(frameCounter * p.swaySpeed + p.phase) * p.swayAmplitude;

            // Optional rotation for leaf particles
            if (p.isLeaf) {
                p.rotation += p.rotationSpeed;
            }

            // Fade out
            p.alpha -= 1.0f / PARTICLE_LIFESPAN;
            if (p.alpha < 0) p.alpha = 0;

            p.lifespan--;

            if (p.y > gp.screenHeight || p.lifespan <= 0) {
                particles.remove(i);
            }
        }

        // Spawn new particles
        if (random.nextInt(100) < 20) {
            spawnParticle();
        }
    }

    public void draw(Graphics2D g2) {
        if (gp.currentMap != FOREST_MAP_ID) return;

        for (Particle p : particles) {
            Composite originalComposite = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, p.alpha));

            if (p.isLeaf) {
                AffineTransform old = g2.getTransform();
                g2.translate(p.x + p.width / 2.0, p.y + p.height / 2.0);
                g2.rotate(p.rotation);
                g2.setColor(p.color);
                g2.fillOval(-p.width / 2, -p.height / 2, p.width, p.height);
                g2.setTransform(old);
            } else {
                g2.setColor(p.color);
                g2.fillRect((int) p.x, (int) p.y, p.width, p.height);
            }

            g2.setComposite(originalComposite);
        }
    }

    private void spawnParticle() {
        boolean isLeaf = random.nextBoolean(); // Half leaf, half wind

        double x = random.nextInt(gp.screenWidth);
        double y = -10;

        float alpha = 0.5f + random.nextFloat() * 0.5f;
        double speedY = WIND_SPEED + random.nextDouble() * 0.8;
        double phase = random.nextDouble() * Math.PI * 2;
        double swaySpeed = 0.03 + random.nextDouble() * 0.02;
        double swayAmplitude = isLeaf ? 20 + random.nextDouble() * 10 : 10 + random.nextDouble() * 5;

        Color color;
        int width, height;
        float rotationSpeed = 0;
        float initialRotation = 0;

        if (isLeaf) {
            // Leaf particle
            Color[] leafColors = {
                new Color(34, 139, 34),
                new Color(255, 215, 0),
                new Color(205, 133, 63),
                new Color(107, 142, 35)
            };
            color = leafColors[random.nextInt(leafColors.length)];
            width = 6 + random.nextInt(4);
            height = 8 + random.nextInt(6);
            rotationSpeed = (random.nextFloat() - 0.5f) * 0.1f;
            initialRotation = random.nextFloat() * (float)Math.PI * 2;
        } else {
            // Wind puff particle
            color = new Color(200, 200, 255, (int)(alpha * 255));
            width = 4;
            height = 4;
        }

        particles.add(new Particle(x, y, width, height, alpha, speedY, phase,
                swaySpeed, swayAmplitude, color, isLeaf, initialRotation, rotationSpeed));

        if (particles.size() > MAX_PARTICLES) {
            particles.remove(0);
        }
    }

    private static class Particle {
        double x, y;
        int width, height;
        float alpha;
        double speedY;
        double phase;
        double swaySpeed;
        double swayAmplitude;
        Color color;
        int lifespan = 7000;
        boolean isLeaf;
        float rotation;
        float rotationSpeed;

        public Particle(double x, double y, int width, int height, float alpha,
                        double speedY, double phase, double swaySpeed, double swayAmplitude,
                        Color color, boolean isLeaf, float rotation, float rotationSpeed) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.alpha = alpha;
            this.speedY = speedY;
            this.phase = phase;
            this.swaySpeed = swaySpeed;
            this.swayAmplitude = swayAmplitude;
            this.color = color;
            this.isLeaf = isLeaf;
            this.rotation = rotation;
            this.rotationSpeed = rotationSpeed;
        }
    }
}
