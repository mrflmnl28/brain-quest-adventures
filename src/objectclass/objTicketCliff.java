package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objTicketCliff extends Entity {
    public static final String objName = "Cliff Ticket";

    public objTicketCliff(Gamepanel gp) {
        super(gp);
        name = objName;
        type = type_pickupOnly;
        down1 = setup("objects/BRIGETicket", gp.PlayerTileSize, gp.PlayerTileSize);
        description = "[" + name + "]\nEntrance pass for the Cliff dungeon.";
        stackable = false;
    }
}