package objectclass;

import entity.Entity;
import my2dgame.Gamepanel;

public class objTicketWinter extends Entity {
    public static final String objName = "Winter Ticket";

    public objTicketWinter(Gamepanel gp) {
        super(gp);
        name = objName;
        type = type_pickupOnly;
        down1 = PixelArtIcons.get("ticket_winter", gp.PlayerTileSize);
        description = "[" + name + "]\nEntrance pass for the Winter dungeon.";
        stackable = false;
    }
}