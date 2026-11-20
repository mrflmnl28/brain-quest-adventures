package entity;

import java.awt.Rectangle;
import java.util.Random;
import my2dgame.Gamepanel;
import objectclass.objWeapon;

public class npcOldMan extends Entity {
    
    public npcOldMan(Gamepanel gp) {
        super(gp);
        
        direction = "down";
        speed = 1; 
        solidArea = new Rectangle(8, 18, 30, 30);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        
        getImage(); // get the image
        setdialogue(); // get the dialogue
        setupQuests(); // setup quests
    }   
    
    public void getImage() {
        up1 = setup("npc/oldman_up_1", gp.PlayerTileSize, gp.PlayerTileSize);
        up2 = setup("npc/oldman_up_2", gp.PlayerTileSize, gp.PlayerTileSize);
        down1 = setup("npc/oldman_down_1", gp.PlayerTileSize, gp.PlayerTileSize);
        down2 = setup("npc/oldman_down_2", gp.PlayerTileSize, gp.PlayerTileSize);
        left1 = setup("npc/oldman_left_1", gp.PlayerTileSize, gp.PlayerTileSize);
        left2 = setup("npc/oldman_left_2", gp.PlayerTileSize, gp.PlayerTileSize);
        right1 = setup("npc/oldman_right_1", gp.PlayerTileSize, gp.PlayerTileSize);
        right2 = setup("npc/oldman_right_2", gp.PlayerTileSize, gp.PlayerTileSize);
    } 
    
    public void setdialogue() {
        dialogues[0] = "Hello, lad";
        dialogues[1] = "I haven't seen someone in decades";
        dialogues[2] = "So you've come to this\nisland to find the treasure.";
        dialogues[3] = "I'll give you a hint, good luck on you";
    }
    
    public void setupQuests() {
        // Create a simple monster defeat quest
        Quest monsterQuest = new Quest(1, "Monster Hunter", "Defeat 3 monsters to prove your worth.");
        monsterQuest.setMonsterDefeatObjective(type_monster, 3);
        monsterQuest.setRewards(10, 50, null);
        
        // Set quest dialogues using the new approach
        monsterQuest.setStartDialogue(0, "I need your help, young adventurer.");
        monsterQuest.setStartDialogue(1, "There are monsters causing trouble nearby.");
        monsterQuest.setStartDialogue(2, "Can you defeat 3 of them to prove your worth?");
        monsterQuest.setStartDialogue(3, "Come back to me when you're done.");
        
        monsterQuest.setInProgressDialogue(0, "How is your monster hunt going?");
        monsterQuest.setInProgressDialogue(1, "Remember, I need you to defeat 3 monsters.");
        monsterQuest.setInProgressDialogue(2, "Return to me when you're done.");
        
        monsterQuest.setCompletionDialogue(0, "Well done! You've defeated all the monsters.");
        monsterQuest.setCompletionDialogue(1, "As promised, here's your reward.");
        monsterQuest.setCompletionDialogue(2, "50 coins and some experience!");
        
        addQuest(monsterQuest);
        
        Quest treasureQuest = new Quest(2, "Treasure Hunt", "Find the hidden key.");
        treasureQuest.setItemCollectionObjective(type_consumable, 1); // Assuming key is consumable type
        
        // Create a reward item
        Entity swordReward = new objWeapon(gp);
        treasureQuest.setRewards(20, 100, swordReward);
        
        treasureQuest.setStartDialogue(0, "You've proven yourself capable.");
        treasureQuest.setStartDialogue(1, "Now, I have another task for you.");
        treasureQuest.setStartDialogue(2, "There's a magical key hidden on this island.");
        treasureQuest.setStartDialogue(3, "Find it and bring it to me.");
        
        treasureQuest.setInProgressDialogue(0, "Still looking for that key?");
        treasureQuest.setInProgressDialogue(1, "Keep searching, it must be somewhere on the island.");
        
        treasureQuest.setCompletionDialogue(0, "Ah, you found the key! Excellent work!");
        treasureQuest.setCompletionDialogue(1, "Here's your reward - a magical sword and 100 coins!");
        treasureQuest.setCompletionDialogue(2, "Use it wisely, adventurer.");
        
        addQuest(treasureQuest);
    }
    
    public void setAction() {      
        actionlockcount++;
        
        if (actionlockcount == 120) {
            Random random = new Random();
            int i = random.nextInt(100) + 1; // random number 1-100

            if (i <= 25) {
                direction = "up";
            }
            if (i > 25 && i <= 50) {
                direction = "down";
            }
            if (i > 50 && i <= 75) {
                direction = "left";
            }
            if (i > 75 && i <= 100) {
                direction = "right";
            }
            
            actionlockcount = 0;
        }   
    }
    
    @Override
    public void speak() {
        super.speak();
    }
}