/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package my2dgame;

import entity.Entity;
import objectclass.objArtisanPreserve;
import objectclass.objAxe;
import objectclass.objBluePotion;
import objectclass.objBomb;
import objectclass.objCaveKey;
import objectclass.objClayShard;
import objectclass.objCliffKey;
import objectclass.objCoal;
import objectclass.objCoinBronze;
import objectclass.objCookedMeal;
import objectclass.objCopperAxe;
import objectclass.objCopperBar;
import objectclass.objCopperHoe;
import objectclass.objCopperOre;
import objectclass.objCopperWateringCan;
import objectclass.objDesertKey;
import objectclass.objDewberry;
import objectclass.objDewberrySeeds;
import objectclass.objFieldSnack;
import objectclass.objFish;
import objectclass.objFishingRod;
import objectclass.objForestKey;
import objectclass.objForestMushroom;
import objectclass.objGeode;
import objectclass.objGoldBar;
import objectclass.objGoldOre;
import objectclass.objGoldenMelon;
import objectclass.objGoldenMelonSeeds;
import objectclass.objHardwood;
import objectclass.objHoe;
import objectclass.objIronBar;
import objectclass.objIronOre;
import objectclass.objIslandHerb;
import objectclass.objLantern;
import objectclass.objLooseStone;
import objectclass.objMineGear;
import objectclass.objHeroGear;
import objectclass.objMineGem;
import objectclass.objMoistureGel;
import objectclass.objOrangePotion;
import objectclass.objPickaxe;
import objectclass.objPlaceableItem;
import objectclass.objUpgradedTool;
import objectclass.objPurplePotion;
import objectclass.objQualitySoil;
import objectclass.objRedPotion;
import objectclass.objRing;
import objectclass.objSap;
import objectclass.objShield;
import objectclass.objShieldBlue;
import objectclass.objSunturnip;
import objectclass.objSunturnipSeeds;
import objectclass.objSwiftMulch;
import objectclass.objTent;
import objectclass.objTicketCave;
import objectclass.objTicketCliff;
import objectclass.objTicketDesert;
import objectclass.objTicketForest;
import objectclass.objTicketWinter;
import objectclass.objTimber;
import objectclass.objTravelRation;
import objectclass.objTreeSeed;
import objectclass.objWateringCan;
import objectclass.objWeapon;
import objectclass.objWildBerry;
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
        if (itemName == null) return null;
        int parsedQuality = 0;
        String baseName = itemName;
        if (itemName.endsWith(" [Gold]")) {
            parsedQuality = 2;
            baseName = itemName.substring(0, itemName.length() - " [Gold]".length());
        } else if (itemName.endsWith(" [Silver]")) {
            parsedQuality = 1;
            baseName = itemName.substring(0, itemName.length() - " [Silver]".length());
        }

        Entity obj = null;
        switch(baseName){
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
            case objHoe.objName: obj = new objHoe(gp); break;
            case objCopperAxe.objName: obj = new objCopperAxe(gp); break;
            case objTimber.objName: obj = new objTimber(gp); break;
            case objHardwood.objName: obj = new objHardwood(gp); break;
            case objSap.objName: obj = new objSap(gp); break;
            case objLooseStone.objName: obj = new objLooseStone(gp); break;
            case objTreeSeed.objName: obj = new objTreeSeed(gp); break;
            case objWildBerry.objName: obj = new objWildBerry(gp); break;
            case objForestMushroom.objName: obj = new objForestMushroom(gp); break;
            case objIslandHerb.objName: obj = new objIslandHerb(gp); break;
            case objFieldSnack.objName: obj = new objFieldSnack(gp); break;
            case objClayShard.objName: obj = new objClayShard(gp); break;
            case objWateringCan.objName: obj = new objWateringCan(gp); break;
            case objCopperHoe.objName: obj = new objCopperHoe(gp); break;
            case objCopperWateringCan.objName: obj = new objCopperWateringCan(gp); break;
            case objSunturnipSeeds.objName: obj = new objSunturnipSeeds(gp); break;
            case objDewberrySeeds.objName: obj = new objDewberrySeeds(gp); break;
            case objGoldenMelonSeeds.objName: obj = new objGoldenMelonSeeds(gp); break;
            case objSunturnip.objName: obj = new objSunturnip(gp, parsedQuality); break;
            case objDewberry.objName: obj = new objDewberry(gp, parsedQuality); break;
            case objGoldenMelon.objName: obj = new objGoldenMelon(gp, parsedQuality); break;
            case objQualitySoil.objName: obj = new objQualitySoil(gp); break;
            case objSwiftMulch.objName: obj = new objSwiftMulch(gp); break;
            case objMoistureGel.objName: obj = new objMoistureGel(gp); break;
            case objTravelRation.objName: obj = new objTravelRation(gp); break;
            case objCopperOre.objName: obj = new objCopperOre(gp); break;
            case objIronOre.objName: obj = new objIronOre(gp); break;
            case objCoal.objName: obj = new objCoal(gp); break;
            case objCopperBar.objName: obj = new objCopperBar(gp); break;
            case objIronBar.objName: obj = new objIronBar(gp); break;
            case objGoldOre.objName: obj = new objGoldOre(gp); break;
            case objGoldBar.objName: obj = new objGoldBar(gp); break;
            case objFishingRod.objName: obj = new objFishingRod(gp); break;
            case objGeode.objName: obj = new objGeode(gp); break;
            case "heart": obj = new objheart(gp); break;
        }
        if (parsedQuality > 0 && obj != null
                && (objWildBerry.objName.equals(baseName)
                || objForestMushroom.objName.equals(baseName)
                || objIslandHerb.objName.equals(baseName))) {
            obj.quality = parsedQuality;
            obj.name = baseName + Entity.qualitySuffixFor(parsedQuality);
        }
        if (obj == null) {
            obj = objPlaceableItem.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objArtisanPreserve.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objCookedMeal.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objFish.forName(gp, baseName, parsedQuality);
        }
        if (obj == null) {
            obj = objPickaxe.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objUpgradedTool.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objMineGem.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objMineGear.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objHeroGear.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objBomb.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objRing.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objectclass.objCropItem.forName(gp, itemName);
        }
        if (obj == null) {
            obj = objectclass.objCropSeed.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objectclass.objArtisanDrink.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objectclass.objTreeResin.forName(gp, baseName);
        }
        if (obj == null && objectclass.objMilkPail.objName.equals(baseName)) {
            obj = new objectclass.objMilkPail(gp);
        }
        if (obj == null) {
            obj = objectclass.objAnimalProduct.forName(gp, itemName);
        }
        if (obj == null) {
            obj = objFishingRod.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objectclass.objBaitTackle.forName(gp, baseName);
        }
        if (obj == null) {
            obj = objectclass.objShellfish.forName(gp, baseName);
        }
        if (obj == null && objectclass.objStardrop.objName.equals(baseName)) {
            obj = new objectclass.objStardrop(gp);
        }
        
        return obj;
    }
    
}
