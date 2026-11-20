package entity;

public class Quest {
    // Quest states
    public static final int NOT_STARTED = 0;
    public static final int IN_PROGRESS = 1;
    public static final int COMPLETED = 2;
    public static final int REWARDED = 3;
    
    // Entity types
    public final int type_player = 0;
    public final int type_npc = 1;
    public final int type_monster = 2;
    public final int type_sword = 3;
    public final int type_axe = 4;
    public final int type_shield = 5;
    public final int type_consumable = 6;
    public final int type_pickupOnly = 7;
    public final int type_obstacle = 8;
    public final int type_Orc = 9;
    public final int type_orcWarrior = 10;
    public final int type_winterAssasin = 11;
    public final int type_winterWarrior = 12;
    public final int type_Skeleton = 13;
    public final int type_SkeletonWarrior = 14;
    public final int type_Zombie = 15;
    public final int type_ZombieWarrior = 16;
    public final int type_boss = 17;
    public final int type_light = 18;
    
    private int id;
    private String name;
    private String description;
    private int state;
    private Entity questGiver;
    
    // Replace string arrays with single arrays
    private String[] startDialogues = new String[10];
    private String[] inProgressDialogues = new String[10];
    private String[] completionDialogues = new String[10];
    
    // Quest requirements
    private int monsterToDefeat; // Monster type ID to defeat
    private int monstersDefeated; // Current progress
    private int monstersRequired; // Total required
    
    private int itemToCollect; // Item type ID to collect
    private int itemsCollected; // Current progress
    private int itemsRequired; // Total required
    
    // Quest rewards
    private int expReward;
    private int coinReward;
    private Entity itemReward;
    private int dialogueIndex = 0;
    
    public Quest(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.state = NOT_STARTED;
    }
    
    // Getters and setters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getState() { return state; }
    public void setState(int state) { this.state = state; }
    public Entity getQuestGiver() { return questGiver; }
    public void setQuestGiver(Entity questGiver) { this.questGiver = questGiver; }
    public int getDialogueIndex() { return dialogueIndex; }
    public int getItemToCollect() { return itemToCollect; }
    public int getMonsterToDefeat() { return monsterToDefeat; }
    
    // Dialogue control methods
    public void incrementDialogueIndex() { dialogueIndex++; }
    public void resetDialogueIndex() { dialogueIndex = 0; }
    
    // Quest dialogue methods - revised to use array indexing
    public void setStartDialogue(int index, String dialogue) {
        this.startDialogues[index] = dialogue;
    }
    
    public void setInProgressDialogue(int index, String dialogue) {
        this.inProgressDialogues[index] = dialogue;
    }
    
    public void setCompletionDialogue(int index, String dialogue) {
        this.completionDialogues[index] = dialogue;
    }
    
    public String[] getCurrentDialogues() {
        switch(state) {
            case NOT_STARTED:
                return startDialogues;
            case IN_PROGRESS:
                return inProgressDialogues;
            case COMPLETED:
            case REWARDED:
                return completionDialogues;
            default:
                return startDialogues;
        }
    }
    
    // Monster defeat quest methods
    public void setMonsterDefeatObjective(int monsterType, int count) {
        this.monsterToDefeat = monsterType;
        this.monstersRequired = count;
        this.monstersDefeated = 0;
    }
    
    public void addMonsterDefeat(int monsterType) {
        if (state != IN_PROGRESS) {
            return;
        }
        
        if (monsterType != monsterToDefeat && monsterToDefeat != type_monster) {
            return;
        }
        
        if (monstersDefeated >= monstersRequired) {
            return;
        }
        
        monstersDefeated++;
        checkCompletion();
    }
    
    public boolean isTargetMonster(Entity monster) {
        return monster.type == this.monsterToDefeat || this.monsterToDefeat == type_monster;
    }
    
    // Item collection quest methods
    public void setItemCollectionObjective(int itemType, int count) {
        this.itemToCollect = itemType;
        this.itemsRequired = count;
        this.itemsCollected = 0;
    }
    
    public void addItemCollection(int itemType) {
        if (state == IN_PROGRESS && itemType == itemToCollect && itemsCollected < itemsRequired) {
            itemsCollected++;
            checkCompletion();
        }
    }
    
    // Set rewards
    public void setRewards(int exp, int coins, Entity item) {
        this.expReward = exp;
        this.coinReward = coins;
        this.itemReward = item;
    }
    
    // Get rewards
    public int getExpReward() { return expReward; }
    public int getCoinReward() { return coinReward; }
    public Entity getItemReward() { return itemReward; }
    
    private void checkCompletion() {
        boolean completed = false;
        
        if (monsterToDefeat > 0 && monstersRequired > 0) {
            completed = monstersDefeated >= monstersRequired;
        } else if (itemToCollect > 0 && itemsRequired > 0) {
            completed = itemsCollected >= itemsRequired;
        } else {
            // If there are no objectives, consider it completed
            completed = true;
        }
        
        if (completed) {
            state = COMPLETED;
        }
    }
    
    // Get progress information for display
    public String getProgressText() {
        StringBuilder progress = new StringBuilder();
        
        if (monsterToDefeat > 0) {
            progress.append("Defeat monsters: ").append(monstersDefeated).append("/").append(monstersRequired).append("\n");
        }
        
        if (itemToCollect > 0) {
            progress.append("Collect items: ").append(itemsCollected).append("/").append(itemsRequired);
        }
        
        return progress.toString();
    }
    
    // Start the quest
    public void start() {
        if (state == NOT_STARTED) {
            state = IN_PROGRESS;
        }
    }
    
    // Complete the quest and give rewards
    public void giveRewards(Player player) {
        if (state == COMPLETED) {
            player.exp += expReward;
            player.coin += coinReward;
            
            if (itemReward != null && player.inventory.size() < player.maxinventorySize) {
                player.inventory.add(itemReward);
            }
            
            player.checkLevelUp();
            state = REWARDED;
        }
    }
}