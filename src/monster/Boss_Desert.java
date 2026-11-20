package monster;

import entity.Entity;
import java.awt.Rectangle;
import my2dgame.Gamepanel;
import objectclass.objCaveKey;
import objectclass.objCliffKey;
import objectclass.objDesertKey;
import objectclass.objForestKey;
import objectclass.objIronDoor;
import objectclass.objTicketCave;
import objectclass.objTicketCliff;
import objectclass.objTicketDesert;
import objectclass.objTicketWinter;
import objectclass.objWinterKey;

public class Boss_Desert extends Entity {
    Gamepanel gp;
    public static final String monName = "Boss_Desert";
    public Boss_Desert(Gamepanel gp) {
        super(gp);
        this.gp = gp;
        type = type_boss;
        name = monName;
        speed = 0;
        maxLife = 1000;
        life = maxLife;
        attack = 10;
        defense = 5;
        exp = 50;

        solidArea = new Rectangle(70, 140, 100, 100);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        getImage();
        setdialogue();
    }

    public void getImage() {
        int i = 4;
        
        up1 = setup("monsterpics/ogre1", gp.PlayerTileSize * i, gp.PlayerTileSize * i);
        up2 = setup("monsterpics/ogre1", gp.PlayerTileSize * i, gp.PlayerTileSize * i);
        down1 = setup("monsterpics/ogre1", gp.PlayerTileSize * i, gp.PlayerTileSize * i);
        down2 = setup("monsterpics/ogre1", gp.PlayerTileSize * i, gp.PlayerTileSize * i);
        left1 = setup("monsterpics/ogre1", gp.PlayerTileSize * i, gp.PlayerTileSize * i);
        left2 = setup("monsterpics/ogre1", gp.PlayerTileSize * i, gp.PlayerTileSize * i);
        right1 = setup("monsterpics/ogre1", gp.PlayerTileSize * i, gp.PlayerTileSize * i);
        right2 = setup("monsterpics/ogre1", gp.PlayerTileSize * i, gp.PlayerTileSize * i);

        attackup1 = setup("monsterpics/ogre2", gp.PlayerTileSize * i, gp.PlayerTileSize * i );
        attackup2 = setup("monsterpics/ogre2", gp.PlayerTileSize * i, gp.PlayerTileSize * i );
        attackdown1 = setup("monsterpics/ogre2", gp.PlayerTileSize * i, gp.PlayerTileSize * i );
        attackdown2 = setup("monsterpics/ogre2", gp.PlayerTileSize * i, gp.PlayerTileSize * i );
        attackleft1 = setup("monsterpics/ogre2", gp.PlayerTileSize * i, gp.PlayerTileSize * i);
        attackleft2 = setup("monsterpics/ogre2", gp.PlayerTileSize * i , gp.PlayerTileSize * i);
        attackright1 = setup("monsterpics/ogre2", gp.PlayerTileSize * i , gp.PlayerTileSize * i);
        attackright2 = setup("monsterpics/ogre2", gp.PlayerTileSize * i , gp.PlayerTileSize * i);
    }
    
    public void setdialogue(){
        dialogues[0] = "No one can steal my treasure!";
        dialogues[1] = "You will die here!";
        dialogues[2] = "WELCOME TO YOUR DOOM!";
        dialogues[3] = "Come closer if you dare to challenge me!";
    }

    public void setAction(){
          
    }

    public void update() {
        if (attacking) {
            attacking();
        } else {
            setAction();
        }
    }

    public void attacking() {
        spriteCounter++;
        if (spriteCounter <= 5) {
            spriteNum = 1;
        }
        if (spriteCounter > 5 && spriteCounter <= 25) {
            spriteNum = 2;

            double currentWorldX = worldx;
            double currentWorldY = worldy;
            int solidAreaWidth = solidArea.width;
            int solidAreaHeight = solidArea.height;

            switch (direction) {
                case "up":
                    worldy -= attackArea.height;
                    break;
                case "down":
                    worldy += attackArea.height;
                    break;
                case "left":
                    worldx -= attackArea.width;
                    break;
                case "right":
                    worldx += attackArea.width;
                    break;
            }

            solidArea.width = attackArea.width;
            solidArea.height = attackArea.height;

            if (spriteCounter == 6) { 
                gp.ui.applyMonsterDamage(this);
            }

            worldx = currentWorldX;
            worldy = currentWorldY;
            solidArea.width = solidAreaWidth;
            solidArea.height = solidAreaHeight;
        }
        if (spriteCounter > 25) {
            spriteNum = 1;
            spriteCounter = 0;
            attacking = false;

            if (gp.player.life <= 0) {
                gp.ui.endQnABattle();
            } else {
                gp.gameState = gp.qnaState;
                gp.ui.askNextQuestion();
            }
        }
    }

    public void checkDrop() {
        gp.bossBattleOn = false;
        gp.ui.triggerDungeonFinishScreen();
        //gp.stopMusic();
        //gp.playMusic(exp);
        
        for(int i = 0; i < gp.obj[1].length; i++){
            if(gp.obj[gp.currentMap][i] != null && gp.obj[gp.currentMap][i].name.equals(objIronDoor.objName)){
                //gp.playSE(i); sound para sa nagsara na door
                gp.obj[gp.currentMap][i] = null;
            }
        }
        dropItem(new objDesertKey(gp));
    }
}