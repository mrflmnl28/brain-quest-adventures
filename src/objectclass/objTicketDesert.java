package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objTicketDesert extends Entity {
    public static final String objName = "Desert Ticket";

    public objTicketDesert(Gamepanel gp) {
        super(gp);
        name = objName;
        type = type_pickupOnly;
        down1 = setup("objects/DESERTTicket", gp.PlayerTileSize, gp.PlayerTileSize);
        description = "[" + name + "]\nEntrance pass for the Desert dungeon.";
        stackable = false;
    }
}