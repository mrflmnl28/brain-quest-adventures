package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objTicketForest extends Entity {
    public static final String objName = "Forest Ticket";

    public objTicketForest(Gamepanel gp) {
        super(gp);
        name = objName;
        type = type_pickupOnly;
        down1 = setup("objects/FORESTTicket", gp.PlayerTileSize, gp.PlayerTileSize);
        description = "[" + name + "]\nEntrance pass for the Forest dungeon.";
        stackable = false;
    }
}