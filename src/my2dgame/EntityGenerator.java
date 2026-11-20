/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package my2dgame;

import entity.Entity;
import objectclass.objAxe;
import objectclass.objBluePotion;
import objectclass.objCaveKey;
import objectclass.objCliffKey;
import objectclass.objCoinBronze;
import objectclass.objDesertKey;
import objectclass.objForestKey;
import objectclass.objLantern;
import objectclass.objOrangePotion;
import objectclass.objPurplePotion;
import objectclass.objRedPotion;
import objectclass.objShield;
import objectclass.objShieldBlue;
import objectclass.objTent;
import objectclass.objTicketCave;
import objectclass.objTicketCliff;
import objectclass.objTicketDesert;
import objectclass.objTicketForest;
import objectclass.objTicketWinter;
import objectclass.objWeapon;
import objectclass.objWinterKey;
import objectclass.objboots;
import objectclass.objdoor;
import objectclass.objheart;
import objectclass.objkey;

/**
 *
 * @author Alejandro
 */
public class EntityGenerator {
    Gamepanel gp;
    
    public EntityGenerator( Gamepanel gp){
        this.gp = gp;
    }
    public Entity getObject(String itemName){
        Entity obj = null;
        switch(itemName){
            case objAxe.objName: obj = new objAxe(gp);break; 
            case objCoinBronze.objName: obj = new objCoinBronze(gp);break; 
            case objRedPotion.objName: obj = new objRedPotion(gp);break; 
            case objShield.objName: obj = new objShield(gp);break; 
            case objShieldBlue.objName: obj = new objShieldBlue(gp);break; 
            case objWeapon.objName: obj = new objWeapon(gp);break;
            case objboots.objName: obj = new objboots(gp);break;
            case objdoor.objName: obj = new objdoor(gp);break;
            case objkey.objName: obj = new objkey(gp);break;
            case objBluePotion.objName: obj = new objBluePotion(gp);break;
            case objPurplePotion.objName: obj = new objPurplePotion(gp);break;
            case objOrangePotion.objName: obj = new objOrangePotion(gp);break;
            //eManager
            case objLantern.objName: obj = new objLantern(gp);break;
            case objTent.objName: obj = new objTent(gp);break;
            case objForestKey.objName: obj = new objForestKey(gp);break;
            case objWinterKey.objName: obj = new objWinterKey(gp);break;
            case objCaveKey.objName: obj = new objCaveKey(gp);break;
            case objCliffKey.objName: obj = new objCliffKey(gp);break;
            case objDesertKey.objName: obj = new objDesertKey(gp);break;
            case objTicketWinter.objName: obj = new objTicketWinter(gp); break;
            case objTicketForest.objName: obj = new objTicketForest(gp); break;
            case objTicketCave.objName: obj = new objTicketCave(gp); break;
            case objTicketCliff.objName: obj = new objTicketCliff(gp); break;
            case objTicketDesert.objName: obj = new objTicketDesert(gp); break;
        }
        
        return obj;
    }
    
}
