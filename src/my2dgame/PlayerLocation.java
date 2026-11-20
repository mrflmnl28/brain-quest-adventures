
package my2dgame;

public class PlayerLocation {
    public int mapId, posX, posY, dayCounter;
    public String direction;

    public PlayerLocation(int mapId, int posX, int posY, String direction, int dayCounter) {
        this.mapId = mapId;
        this.posX = posX;
        this.posY = posY;
        this.direction = direction;
        this.dayCounter = dayCounter;
    }
}

