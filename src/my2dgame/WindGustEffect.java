package my2dgame;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Random;

public class WindGustEffect {
    private Gamepanel gp;
    private ArrayList<WindSquare> windSquares;
    private Random random;
    private final int MAX_SQUARES = 250;
    private final int CLIFF_MAP_ID = 9;
    private final int SQUARE_SIZE = 4;
    private final int GUST_SPAWN_CHANCE = 10;
    private final int MIN_GUST_SQUARE_COUNT = 8;
    private final int MAX_GUST_SQUARE_COUNT = 15;
    private final double GUST_SPEED = 2.5;
    private final int SQUARE_LIFESPAN = 6000;
    private long frameCounter = 0; 
    private long gustIdCounter = 0; 

    public WindGustEffect(Gamepanel gp) {
        this.gp = gp;
        this.random = new Random();
        this.windSquares = new ArrayList<>();
    }

    private WindSquare createSquare(double x, double y, double speedY, float alpha, double phase, long gustId, int index, int gustSquareCount) {
        double speedX = 0; 
        Color color = new Color(220, 220, 220, (int)(alpha * 255)); 
        return new WindSquare(x, y, SQUARE_SIZE, alpha, speedX, speedY, phase, gustId, index, gustSquareCount, color);
    }

    private void spawnGust() {
        double startX = random.nextInt(gp.screenWidth); 
        double startY = gp.screenHeight + SQUARE_SIZE; 
        double speedY = -(GUST_SPEED + random.nextDouble() * 1.0); 
        double phase = random.nextDouble() * Math.PI * 2; 
        float baseAlpha = (random.nextInt(30) + 50) / 100f; 
        int gustSquareCount = random.nextInt(MAX_GUST_SQUARE_COUNT - MIN_GUST_SQUARE_COUNT + 1) + MIN_GUST_SQUARE_COUNT; 
        long currentGustId = gustIdCounter++;

        for (int i = 0; i < gustSquareCount; i++) {

            double x = startX; 
            double y = startY - i * SQUARE_SIZE * 1.5; 
            float alpha = baseAlpha * (1.0f - (float)i / gustSquareCount); 
            windSquares.add(createSquare(x, y, speedY, alpha, phase, currentGustId, i, gustSquareCount));

            while (windSquares.size() > MAX_SQUARES) {
                windSquares.remove(0);
            }
        }
    }

    public void update() {
        if (gp.currentMap != CLIFF_MAP_ID) {
            return;
        }

        frameCounter++; 

        for (int i = windSquares.size() - 1; i >= 0; i--) {
            WindSquare square = windSquares.get(i);
            square.y += square.speedY; 

            double timeOffset = Math.sin(square.phase + (frameCounter * 0.03) - (square.index * 0.3)) * 30; 
            square.x = square.baseX + timeOffset;

            if (square.index >= square.gustSquareCount - 3) {
                double swirlAngle = frameCounter * 0.2; 
                double swirlRadius = 10 * (1.0 - (double)square.lifespan / SQUARE_LIFESPAN); 
                square.x += Math.cos(swirlAngle) * swirlRadius; 
                square.y += Math.sin(swirlAngle) * swirlRadius * 0.5; 
            }

            square.alpha -= 1.0f / SQUARE_LIFESPAN;
            if (square.alpha < 0) square.alpha = 0;
            square.color = new Color(220, 220, 220, (int)(square.alpha * 255));

            if (square.y < -SQUARE_SIZE || square.lifespan <= 0) {
                windSquares.remove(i);
            } else {
                square.lifespan--;
            }
        }

        if (random.nextInt(100) < GUST_SPAWN_CHANCE) {
            spawnGust();
        }
    }

    public void draw(Graphics2D g2) {
        if (gp.currentMap != CLIFF_MAP_ID) {
            return;
        }

        Color originalColor = g2.getColor();
        for (WindSquare square : windSquares) {
            g2.setColor(square.color);
            g2.fillRect((int) square.x, (int) square.y, square.size, square.size);
        }
        g2.setColor(originalColor);
    }

    private class WindSquare {
        double x, y;
        int size;
        float alpha;
        double speedX, speedY;
        double phase; 
        double baseX; 
        long gustId; 
        int index; 
        int gustSquareCount; 
        Color color;
        int lifespan;

        public WindSquare(double x, double y, int size, float alpha, double speedX, double speedY, double phase, long gustId, int index, int gustSquareCount, Color color) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.alpha = alpha;
            this.speedX = speedX;
            this.speedY = speedY;
            this.phase = phase;
            this.baseX = x; 
            this.gustId = gustId;
            this.index = index;
            this.gustSquareCount = gustSquareCount;
            this.color = color;
            this.lifespan = SQUARE_LIFESPAN;
        }
    }
}