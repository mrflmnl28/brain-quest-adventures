
package entity;

import java.awt.Rectangle;
import my2dgame.Gamepanel;
import objectclass.objAxe;
import objectclass.objBluePotion;
import objectclass.objCaveKey;
import objectclass.objCliffKey;
import objectclass.objForestKey;
import objectclass.objOrangePotion;
import objectclass.objPurplePotion;
import objectclass.objRedPotion;
import objectclass.objShield;
import objectclass.objShieldBlue;
import objectclass.objTicketCave;
import objectclass.objTicketCliff;
import objectclass.objTicketDesert;
import objectclass.objTicketForest;
import objectclass.objTicketWinter;
import objectclass.objWeapon;
import objectclass.objkey;

public class npcMerchant extends Entity{
    
    public npcMerchant(Gamepanel gp) {
        super(gp);
        
        direction = "down";
        speed = 1; 
        solidArea = new Rectangle(8,18,30,30);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        getImage(); // pangkuha ng image
        setdialogue(); // pangkuha ng dialogue
        setItems();
    }   
    
    public void getImage(){
        up1 = setup("npc/merchant", gp.PlayerTileSize, gp.PlayerTileSize);
        up2 = setup("npc/merchant", gp.PlayerTileSize, gp.PlayerTileSize);
        down1 = setup("npc/merchant", gp.PlayerTileSize, gp.PlayerTileSize);
        down2 = setup("npc/merchant", gp.PlayerTileSize, gp.PlayerTileSize);
        down3 = setup("npc/merchant", gp.PlayerTileSize, gp.PlayerTileSize);
        down4 = setup("npc/merchant", gp.PlayerTileSize, gp.PlayerTileSize);
        left1 = setup("npc/merchant", gp.PlayerTileSize, gp.PlayerTileSize);
        left2 = setup("npc/merchant", gp.PlayerTileSize, gp.PlayerTileSize);
        right1 = setup("npc/merchant", gp.PlayerTileSize, gp.PlayerTileSize);
        right2 = setup("npc/merchant", gp.PlayerTileSize, gp.PlayerTileSize);
    } 
    
    public void setdialogue(){
        dialogues[0] = "So you found me.\nI have some good stuff.\nDo you want to trade?";
    }
    public void setItems(){
        inventory.add(new objkey(gp));
        inventory.add(new objForestKey(gp));
        inventory.add(new objCaveKey(gp));
        inventory.add(new objCliffKey(gp));
        inventory.add(new objTicketWinter(gp));
        inventory.add(new objTicketForest(gp));
        inventory.add(new objTicketCave(gp));
        inventory.add(new objTicketCliff(gp));
        inventory.add(new objTicketDesert(gp));
        inventory.add(new objAxe(gp));
        inventory.add(new objShieldBlue(gp));
        inventory.add(new objWeapon(gp));
        inventory.add(new objShield(gp));
        inventory.add(new objRedPotion(gp));
        inventory.add(new objPurplePotion(gp));
        inventory.add(new objBluePotion(gp));
        inventory.add(new objOrangePotion(gp));
        
    }
    public void speak(){
        super.speak();
        gp.gameState = gp.tradeState;
        gp.ui.npc = this;
    }
}