package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objTicketCave extends Entity {
    public static final String objName = "Cave Ticket";

    public objTicketCave(Gamepanel gp) {
        super(gp);
        name = objName;
        type = type_pickupOnly;
        down1 = setup("objects/CAVETicket", gp.PlayerTileSize, gp.PlayerTileSize);
        description = "[" + name + "]\nEntrance pass for the Cave dungeon.";
        stackable = false;
    }
}