 
package my2dgame;

import entity.Entity;
import entity.MonkAssistant;
import entity.MonkNPC;
import entity.npcCaveLeaderboard;
import entity.npcCliffLeaderboard;
import entity.npcDesertLeaderboard;
import entity.npcFemaleChild;
import entity.npcForestLeaderboard;
import entity.npcFormalMan;
import entity.npcGentleMan;
import entity.npcMerchant;
import entity.npcOldMan;
import entity.npcQuestGiverForWinter;
import entity.npcWinterLeaderboard;
import entity.npcWoman;
import java.util.ArrayList;
import monster.Boss_Cave;
import monster.Boss_Cliff;
import monster.Boss_Desert;
import monster.Boss_Forest;
import monster.Boss_Winter;
import monster.Green_Slime;
import monster.Orc;
import monster.OrcWarrior;
import monster.Reptile;
import monster.ReptileWarrior;
import monster.Skeleton;
import monster.SkeletonWarrior;
import monster.WinterAssasin;
import monster.WinterWarrior;
import monster.Zombie;
import monster.ZombieWarrior;
import objectclass.Chest;
import objectclass.objAxe;
import objectclass.objBluePotion;
import objectclass.objBoulder;
import objectclass.objCaveChest;
import objectclass.objCliffChest;
import objectclass.objLantern;
import objectclass.objCoinBronze;
import objectclass.objDesertChest;
import objectclass.objForestChest;
import objectclass.objShieldBlue;
import objectclass.objTent;
import objectclass.objTicketForest;
import objectclass.objWinterChest;
import objectclass.objboots;
import objectclass.objdoor;
import objectclass.objkey;

public class assetsetter {
    Gamepanel gp;
    public assetsetter(Gamepanel gp){
        this.gp = gp;
    }
    
    public void setObject(){
        int mapNum = 0;
        int i = 0;
        
        gp.obj[mapNum][i] = new objCoinBronze(gp);
        gp.obj[mapNum][i].worldx = 18 * gp.PlayerTileSize;
        gp.obj[mapNum][i].worldy = 18 * gp.PlayerTileSize;
        i++;
       
        Chest chest = new Chest(gp);
        chest.addLoot(new objTicketForest(gp));
        chest.worldx = 21 * gp.PlayerTileSize;
        chest.worldy = 4 * gp.PlayerTileSize;
        gp.obj[mapNum][i] = chest;
        i++;
        
        mapNum = 2;
        gp.obj[mapNum][i] = new objBoulder(gp);
        gp.obj[mapNum][i].worldx = 25 * gp.PlayerTileSize;
        gp.obj[mapNum][i].worldy = 30 * gp.PlayerTileSize;
        i++;
        
        gp.obj[mapNum][i] = new objBoulder(gp);
        gp.obj[mapNum][i].worldx = 26 * gp.PlayerTileSize;
        gp.obj[mapNum][i].worldy = 30 * gp.PlayerTileSize;
        i++;
       
        gp.obj[mapNum][i] = new objTent(gp);
        gp.obj[mapNum][i].worldx = 23 * gp.PlayerTileSize;
        gp.obj[mapNum][i].worldy = 30 * gp.PlayerTileSize;
        i++;
        
        mapNum = 11;
        
        objForestChest forestChest = new objForestChest(gp);
        forestChest.addLoot(new objAxe(gp));
        forestChest.addLoot(new objBluePotion(gp));
        forestChest.addLoot(new objCoinBronze(gp, 100000));
        forestChest.worldx = 25 * gp.PlayerTileSize;
        forestChest.worldy = 25 * gp.PlayerTileSize;
        gp.obj[mapNum][i] = forestChest;
        i++;
        
        mapNum = 16;
        
        objCaveChest caveChest = new objCaveChest(gp);
        caveChest.addLoot(new objAxe(gp));
        caveChest.addLoot(new objBluePotion(gp));
        caveChest.addLoot(new objCoinBronze(gp, 50000));
        caveChest.worldx = 17 * gp.PlayerTileSize;
        caveChest.worldy = 13 * gp.PlayerTileSize;
        gp.obj[mapNum][i] = caveChest;
        i++;
        
        mapNum = 15;
        
        objCliffChest cliffChest = new objCliffChest(gp);
        cliffChest.addLoot(new objAxe(gp));
        cliffChest.addLoot(new objBluePotion(gp));
        cliffChest.addLoot(new objCoinBronze(gp, 100000));
        cliffChest.worldx = 3 * gp.PlayerTileSize;
        cliffChest.worldy = 5 * gp.PlayerTileSize;
        gp.obj[mapNum][i] = cliffChest;
        i++;
        
        mapNum = 16;
        objDesertChest desertChest = new objDesertChest(gp);
         desertChest.addLoot(new objAxe(gp));
         desertChest.addLoot(new objBluePotion(gp));
         desertChest.addLoot(new objCoinBronze(gp, 100000));
         desertChest.worldx = 36 * gp.PlayerTileSize;
         desertChest.worldy = 11 * gp.PlayerTileSize;
        gp.obj[mapNum][i] =  desertChest;
        i++;
        
        mapNum = 12;
        objWinterChest winterChest = new objWinterChest(gp);
        winterChest.addLoot(new objAxe(gp));
        winterChest.addLoot(new objBluePotion(gp));
        winterChest.addLoot(new objCoinBronze(gp, 100000));
        winterChest.worldx = 36 * gp.PlayerTileSize;
        winterChest.worldy = 11 * gp.PlayerTileSize;
        gp.obj[mapNum][i] = winterChest;
        i++;
    }
    
    public void setNpc(){
        int mapNum = 0;
        int i = 0;
        
        gp.npc[mapNum][i] = new npcFormalMan(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 12;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 9;
        i++;
        
        gp.npc[mapNum][i] = new npcWoman(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 15;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 29;
        i++;
        
        gp.npc[mapNum][i] = new npcFemaleChild(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 16 + 12;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 29 + 12;
        i++;
        
        mapNum = 1;
        
        i = 0;
        gp.npc[mapNum][i] = new npcMerchant(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 12;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 7;
        i++;
       
        mapNum = 2;
        
        i = 0;
        gp.npc[mapNum][i] = new MonkAssistant(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 10;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 40;
        i++;
        
        gp.npc[mapNum][i] = new MonkNPC(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 9;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 36;
        i++;
        
        gp.npc[mapNum][i] = new npcQuestGiverForWinter(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 5;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 4;
        i++;
        
        gp.npc[mapNum][i] = new npcForestLeaderboard(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 1;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 23;
        i++;
        
        gp.npc[mapNum][i] = new npcWinterLeaderboard(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 2;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 5;
        i++;
        
        gp.npc[mapNum][i] = new npcCaveLeaderboard(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 22;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 4;
        i++;
        
        gp.npc[mapNum][i] = new npcCliffLeaderboard(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 47;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 2;
        i++;
        
        gp.npc[mapNum][i] = new npcDesertLeaderboard(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 47;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 27;
        i++;
        
        gp.npc[mapNum][i] = new npcGentleMan(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 24;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 29;
        i++;
        
        mapNum = 4;
        i = 0;
        gp.npc[mapNum][i] = new npcMerchant(gp);
        gp.npc[mapNum][i].worldx = gp.PlayerTileSize * 29;
        gp.npc[mapNum][i].worldy = gp.PlayerTileSize * 22;
        i++;
    }

    public void setMonster(){
        int mapNum = 2;
        int i = 0;

        // Phase 1 real-time combat sparring slimes on the extension hub (map 2).
        gp.monster[mapNum][i] = new Green_Slime(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 21;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;

        gp.monster[mapNum][i] = new Green_Slime(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 23;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 18;
        i++;

        mapNum = 6;
        i = 0;
  
        //orc
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 45;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 37;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 38;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 41;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 43;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 37;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 44;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 27;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 44;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 23;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 41;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 22;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 45;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 19;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 44;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 16;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 41;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 10;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 47;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 9;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 7;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 39;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 36;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 34;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 27;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 24;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 16;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 43;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 17;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 17;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 13;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 19;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 9;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 18;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 10;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 21;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 9;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 26;
        i++;

        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 16;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 4;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 12;
        i++;
        
         gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 23;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 17;
        i++;
        
         gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 26;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 16;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 29;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 18;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 18;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 33;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 20;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 35;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 22;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 36;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 15;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 39;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 21;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 44;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 18;
        i++;
        
        gp.monster[mapNum][i] = new Orc(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 45;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 19;
        i++;
        
        gp.monster[mapNum][i] = new OrcWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 5;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9;
        i++;
        
        mapNum = 18;
        gp.monster[mapNum][i] = new Boss_Forest(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 23;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 36;
        i++;
       
        //cave  
        mapNum = 8;
        gp.monster[mapNum][i] = new Boss_Cave(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 11;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 3;
        i++;
        
        mapNum = 13;
        gp.monster[mapNum][i] = new Boss_Winter(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 35;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 12;
        i++;
        
        mapNum = 14;
        gp.monster[mapNum][i] = new Boss_Cliff(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 4;
        i++;
        
        mapNum = 17;
        gp.monster[mapNum][i] = new Boss_Desert(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 35;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 10;
        i++;
        
        //winter 
        mapNum = 7;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 44;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 39;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 39;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 35;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 39;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 39;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 30;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 28;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 26;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 24;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 22;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 20;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 18;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 16;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 14;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 12;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 10;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 40;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 38;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 36;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 34;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 32;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 30;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 28;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 26;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 24;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 22;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 20;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 18;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 14;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 12;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 10;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 8;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 6;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 24;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 16;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 24;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 14;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 18;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 24;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 16;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 24;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 14;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 18;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 24;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 16;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 24;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 14;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 18;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 26;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 36;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 28;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 37;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 30;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 36;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 37;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 24;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 36;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 22;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 37;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 20;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 36;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 18;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 37;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 16;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 36;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 14;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 37;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 12;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 36;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 10;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 37;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 36;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 37;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 37;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 35;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 33;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 31;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 42;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 35;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 42;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 33;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 31;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 29;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 27;
        i++;
        
        gp.monster[mapNum][i] = new WinterAssasin(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 25;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 38;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 25;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 23;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 38;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 23;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 36;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 23;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 34;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 23;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 23;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 30;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 23;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 34;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 21;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 34;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 19;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 34;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 17;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 34;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 15;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 34;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 13;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 34;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 34;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 21;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 19;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 17;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 15;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 13;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 30;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 28;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 26;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 24;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 22;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 20;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 18;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 16;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 14;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 12;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 10;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 18;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 10;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 16;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 10;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 14;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 10;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 12;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 10;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 10;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 10;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 10;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 18;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 16;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 14;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 12;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 10;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9;
        i++;
        
        gp.monster[mapNum][i] = new WinterWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9;
        i++;
        
        System.out.println(i);
        mapNum = 8;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 11;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 43;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 9;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 34;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 5;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 40;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 7;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 40;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 2;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 32;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 3;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 32;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 7;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 35;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 5;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 32;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 13;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 32;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 18;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 32;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 19;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 27;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 28;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 35;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 39;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 35;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 39;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 34;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 44;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 25;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 45;
        i++;

        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 39;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 19;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 37;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize *  19;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 38;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 19;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 27;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize *  17;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 26;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 13;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 23;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize *  17;
        i++;
  
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 19;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize *  19;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 10;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 21;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 5;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 21;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 19;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 7;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 17;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 35;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 15;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 35;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 35;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 37;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 7;
        i++;

        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 39;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 5;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 36;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 21;
        i++;
        
        gp.monster[mapNum][i] = new Reptile(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 44;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 23;
        i++;
        
        gp.monster[mapNum][i] = new ReptileWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 39;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 27;
        i++;
        
        mapNum = 9;
        gp.monster[mapNum][i] = new Zombie(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 4;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 44;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 45;
        i++;
        
         gp.monster[mapNum][i] = new Zombie(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 4;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 43;
        i++;
        
         gp.monster[mapNum][i] = new Zombie(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 7;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 38;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 10;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 40;
        i++;
        
          gp.monster[mapNum][i] = new Zombie(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 12;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 43;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 18;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 44;
        i++;
        
           gp.monster[mapNum][i] = new Zombie(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 23;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 44;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 26;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 45;
        i++;
        
          gp.monster[mapNum][i] = new Zombie(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 23;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 44;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 29;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 43;
        i++;
        
          gp.monster[mapNum][i] = new Zombie(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 35;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 41;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 46;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 45;
        i++;
        
         gp.monster[mapNum][i] = new Zombie(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 39;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 45;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 42;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 41;
        i++;
        
         gp.monster[mapNum][i] = new Zombie(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 46;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 42;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 47;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 38;
        i++;
        
         gp.monster[mapNum][i] = new Zombie(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 47;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 31;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 43;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 25;
        i++;
        
        gp.monster[mapNum][i] = new Zombie(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 47;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 23;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 43;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 21;
        i++;
        
        gp.monster[mapNum][i] = new Zombie(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 45;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 16;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 45;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 10;
        i++;
        
        gp.monster[mapNum][i] = new Zombie(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 47;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 5;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 42;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 4;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 37;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 3;
        i++;
        
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 31;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 2;
        i++;
        
       
        gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 19;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 1;
        i++;
        
         gp.monster[mapNum][i] = new ZombieWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 2;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9;
        i++;
        
        mapNum = 10;
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 5;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 30;
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 4;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 35;
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 7;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 40;
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 9;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 38;
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 10;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 40;
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 11;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 36;
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 12;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 40;
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 9;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 33; 
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 8;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 28; 
        i++;
        
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 12;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 26;
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 10;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 28;
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 12;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 29; 
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 11;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 31; 
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 7;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 24;
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 6;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 20;
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 10;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 20; 
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 13;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 19; 
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 13;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 15;
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 9;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 13;
        i++;
        
         gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 12;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9; 
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 16;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 11; 
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 19;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 10;
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 21;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 12;
        i++;
        
         gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 12;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9; 
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 23;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9; 
        i++;
        
         gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 27;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 10;
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 29;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 10;
        i++;
        
         gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 30;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 8; 
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 35;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 9; 
        i++;
        
         gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 7;
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 15;
        i++;
        
         gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 30;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 18; 
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 32;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 20; 
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 40;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 7;
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 30;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 23;
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 29;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 26; 
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 31;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 31; 
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 28;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 33;
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 25;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 34;
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 22;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 33; 
        i++;
        
        gp.monster[mapNum][i] = new Skeleton(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 19;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 36; 
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 19;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 39;
        i++;
        
        gp.monster[mapNum][i] = new SkeletonWarrior(gp);
        gp.monster[mapNum][i].worldx = gp.PlayerTileSize * 15;
        gp.monster[mapNum][i].worldy = gp.PlayerTileSize * 40;
        i++;
    }
}
