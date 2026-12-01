package entity;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import my2dgame.Gamepanel;
import my2dgame.KeyHandler;
import objectclass.objAxe;
import objectclass.objBluePotion;
import objectclass.objDewberry;
import objectclass.objFieldSnack;
import objectclass.objFishingRod;
import objectclass.objHeroGear;
import objectclass.objHoe;
import objectclass.objOrangePotion;
import objectclass.objPickaxe;
import objectclass.objPurplePotion;
import objectclass.objSap;
import objectclass.objLantern;
import objectclass.objShield;
import objectclass.objSunturnip;
import objectclass.objSunturnipSeeds;
import objectclass.objTimber;
import objectclass.objTravelRation;
import objectclass.objTreeSeed;
import objectclass.objWateringCan;
import objectclass.objWeapon;
import objectclass.objWildBerry;
import objectclass.objkey;
import objectclass.objCoinBronze;
import systems.BuffSystem;
import systems.FieldJournal;
import systems.SkillSystem;

public class Player extends Entity{

    KeyHandler keyH;
    public double screenX;
    public double screenY;
    public int haskey = 0;
    public int standcounter = 0;

    public String Pclass;
    public HeroClass heroClass = HeroClass.FIGHTER;
    private BufferedImage sleepingOverrideImage = null;
    
    public boolean attackCancel = false;
    public boolean lightUpdated = false;
    public boolean collisionCooldown = false;
    public int collisionCooldownCounter = 0;
    
    public ArrayList<Quest> activeQuests = new ArrayList<>();
    public ArrayList<Quest> completedQuests = new ArrayList<>();
    public boolean attackBuffActive = false;
    public boolean defenseBuffActive = false;
    public boolean expBuffActive = false;
    public int attackBuffCounter = 0;
    public int defenseBuffCounter = 0;
    public int expBuffCounter = 0;
    public int originalAttack;
    public int originalDefense;
    public int expMultiplier = 1;

    // Phase 1 real-time combat timing (60 Hz ticks)
    public static final int SWING_WINDUP_TICKS = 4;
    public static final int SWING_ACTIVE_END_TICKS = 12;
    public static final int SWING_TOTAL_TICKS = 20;
    public static final int SWING_COOLDOWN_TICKS = 6;
    public static final int DODGE_TOTAL_TICKS = 12;
    public static final int DODGE_IFRAME_TICKS = 10;
    public static final int DODGE_COOLDOWN_TICKS = 28;
    public static final int DODGE_SPEED = 11;
    public static final int HURT_IFRAME_TICKS = 45;

    public int attackCooldown = 0;
    private final HashSet<Entity> swingHitTargets = new HashSet<>();
    public int lastSwingHitCount = 0;
    public int lastHitDamage = 0;
    public boolean lastHitWasCounter = false;

    public boolean dodging = false;
    public int dodgeCounter = 0;
    public int dodgeCooldown = 0;
    public String dodgeDirection = "down";

    // Phase 2 Stardew-inspired Stamina, Quick Hotbar, Skills & Field Journal
    public static final int DEFAULT_MAX_STAMINA = 100;
    public static final int EXHAUSTION_WARNING_THRESHOLD = 15;
    public static final int HOTBAR_SIZE = 9;

    public int maxStamina = DEFAULT_MAX_STAMINA;
    public int stamina = DEFAULT_MAX_STAMINA;
    public boolean exhausted = false;
    public int passOutCount = 0;
    public int hotbarIndex = 0;
    public boolean nextSwingCharged = false;
    private boolean hoeTilledThisSwing = false;
    private boolean lifeToolVfxFiredThisSwing = false;
    private int fullBagMessageCooldown = 0;

    // Non-blocking visual animation timer for instant life-skill tools (Watering Can pour, etc.)
    public int lifeToolAnimTicks = 0;
    public HeroSpriteRenderer.ToolKind lifeToolAnimKind = HeroSpriteRenderer.ToolKind.NONE;
    public int lifeToolAnimTier = 0;
    public HeroSpriteRenderer.ToolPose lifeToolAnimPose = HeroSpriteRenderer.ToolPose.IDLE;
    public int savageRingTicks = 0;
    private int burglarLootCounter = 0;

    // Pillar 4 Fishing Rod Rig (Bait & Tackle slots + Tackle durability)
    public String equippedBaitName = "";
    public int equippedBaitCount = 0;
    public String equippedTackleName = "";
    public int tackleDurability = 0;

    public final SkillSystem skills = new SkillSystem();
    public final FieldJournal fieldJournal = new FieldJournal();
    public final BuffSystem buffs = new BuffSystem();

    public Player(Gamepanel gp, KeyHandler keyH){
        super(gp);
        this.keyH= keyH;
        
        screenX = gp.screenWidth/2 - (gp.PlayerTileSize /2);
        screenY = gp.screenHeight/2 - (gp.PlayerTileSize /2);
        
        solidArea = new Rectangle(8,26,30,20);
        solidAreax = solidArea.x;
        solidAreay = solidArea.y;
        setDefaultValues();      
    }
    
    public void setDefaultValues(){
        worldx = gp.PlayerTileSize * 20;
        worldy = gp.PlayerTileSize * 8;
        speed = 6;
        direction = "down";
  
        //player status
        if(gp.gameState == gp.playState){
            setClass();
            gp.saveLoad.loadFromDatabase(userid);
        }
        level = 1;
        maxLife = 6;
        life = maxLife;
        maxStamina = DEFAULT_MAX_STAMINA;
        stamina = maxStamina;
        exhausted = false;
        passOutCount = 0;
        hotbarIndex = 0;
        equippedBaitName = "";
        equippedBaitCount = 0;
        equippedTackleName = "";
        tackleDurability = 0;
        skills.reset();
        fieldJournal.reset();
        buffs.clearFoodBuff(gp, this, true);
        attackBuffActive = false;
        defenseBuffActive = false;
        expBuffActive = false;
        expMultiplier = 1;
        strength = 1;
        dexterity = 1;
        exp = 0;
        nextlvlexp = 5;
        coin = 50;
        heroClass = HeroClass.fromId(gp.ui != null ? gp.ui.chosen : Pclass);
        Pclass = heroClass.legacyId;
        playerclass = heroClass.legacyId;
        currentWeapon = objHeroGear.starterWeapon(gp, heroClass);
        currentArmor = objHeroGear.starterArmor(gp, heroClass);
        currentHeadgear = objHeroGear.starterHeadgear(gp, heroClass);
        currentShield = new objShield(gp);
        currentRing1 = null;
        currentRing2 = null;
        savageRingTicks = 0;
        lightUpdated = true;
        attack = getAttack();
        defense = getDefense();
        
        setItems();
        refreshHeroSprites();
    }
    public void setDefaultPositions(){
        worldx = gp.PlayerTileSize * 20;
        worldy = gp.PlayerTileSize * 6;
        direction = "down";
    }
    public void restoreLife(){
        life = maxLife;
        stamina = maxStamina;
        exhausted = false;
        invincible = false;
    }
    public void setItems(){
        inventory.clear();
        inventory.add(currentWeapon);
        inventory.add(new objAxe(gp));
        inventory.add(new objHoe(gp));
        inventory.add(new objWateringCan(gp));
        Entity starterSeeds = new objSunturnipSeeds(gp);
        starterSeeds.amount = 4;
        inventory.add(starterSeeds);
        inventory.add(new objFishingRod(gp));
        inventory.add(new objPickaxe(gp, 0));
        inventory.add(currentShield);
        inventory.add(new objkey(gp));
        inventory.add(new objBluePotion(gp));
        inventory.add(new objPurplePotion(gp));
        inventory.add(new objOrangePotion(gp));
        hotbarIndex = 0;
    }
    public int getAttack(){
        int weaponAtk = currentWeapon != null ? currentWeapon.attackValue : 1;
        if (currentWeapon != null && currentWeapon.attackArea != null) {
            attackArea = currentWeapon.attackArea;
        }
        int baseAtk = strength * weaponAtk
                + (attackBuffActive ? 3 : 0)
                + buffs.getAttackBonus()
                + getRingAttackBonus();
        if (gp.professions != null) {
            if (gp.professions.has("fighter")) {
                baseAtk += Math.max(1, (int) Math.round(baseAtk * 0.10));
            }
            if (gp.professions.has("brute")) {
                baseAtk += Math.max(1, (int) Math.round(baseAtk * 0.15));
            }
        }
        return attack = baseAtk;
    }
    public int getDefense(){
        int shieldDef = currentShield != null ? currentShield.defenseValue : 0;
        int armorDef = currentArmor != null ? currentArmor.defenseValue : 0;
        int headDef = currentHeadgear != null ? currentHeadgear.defenseValue : 0;
        int profDef = (gp.professions != null && gp.professions.has("defender")) ? 1 : 0;
        return defense = dexterity * shieldDef
                + armorDef + headDef
                + (defenseBuffActive ? 3 : 0)
                + buffs.getDefenseBonus()
                + getRingDefenseBonus()
                + profDef;
    }

    public double getProfessionCritBonus() {
        return (gp.professions != null && gp.professions.has("scout")) ? 0.15 : 0.0;
    }

    public double getProfessionCritDamageMultiplier() {
        return (gp.professions != null && gp.professions.has("desperado")) ? 2.0 : 1.5;
    }

    public double getProfessionCooldownMultiplier() {
        return (gp.professions != null && gp.professions.has("acrobat")) ? 0.75 : 1.0;
    }

    // ==================== PASSIVE RINGS (2 EQUIPABLE SLOTS) ====================

    public boolean equipRing(Entity ringItem) {
        if (!(ringItem instanceof objectclass.objRing)) return false;
        if (currentRing1 == ringItem) {
            currentRing1 = null;
            if (gp.ui != null) gp.ui.addMessage("Unequipped " + ringItem.name + " (Ring 1).", new Color(210, 220, 232));
        } else if (currentRing2 == ringItem) {
            currentRing2 = null;
            if (gp.ui != null) gp.ui.addMessage("Unequipped " + ringItem.name + " (Ring 2).", new Color(210, 220, 232));
        } else if (currentRing1 == null) {
            currentRing1 = ringItem;
            if (gp.ui != null) gp.ui.addMessage("Equipped " + ringItem.name + " -> Ring Slot 1", new Color(255, 224, 96));
        } else if (currentRing2 == null) {
            currentRing2 = ringItem;
            if (gp.ui != null) gp.ui.addMessage("Equipped " + ringItem.name + " -> Ring Slot 2", new Color(255, 224, 96));
        } else {
            Entity replaced = currentRing2;
            currentRing2 = ringItem;
            if (gp.ui != null) {
                gp.ui.addMessage("Ring Slot 2: " + replaced.name + " -> " + ringItem.name, new Color(255, 224, 96));
            }
        }
        attack = getAttack();
        defense = getDefense();
        lightUpdated = true;
        gp.playSE(Sounclass.Sounds.SFX_RING_CHIME);
        return true;
    }

    public boolean swapRingSlots() {
        if (currentRing1 == null && currentRing2 == null) return false;
        Entity tmp = currentRing1;
        currentRing1 = currentRing2;
        currentRing2 = tmp;
        gp.playSE(Sounclass.Sounds.SFX_RING_CHIME);
        return true;
    }

    // ==================== FISHING ROD BAIT & TACKLE RIG (PILLAR 4) ====================

    public int getBestFishingRodTier() {
        int best = -1;
        for (Entity e : inventory) {
            if (e != null && e.type == type_fishingRod) {
                best = Math.max(best, e.toolTier);
            }
        }
        return best;
    }

    public boolean hasEquippedBait() {
        return equippedBaitName != null && !equippedBaitName.isEmpty() && equippedBaitCount > 0;
    }

    public boolean hasActiveTackle(String tackleName) {
        return tackleName != null && tackleName.equals(equippedTackleName) && tackleDurability > 0;
    }

    public boolean attachBait(Entity baitItem) {
        if (baitItem == null || baitItem.type != type_bait) return false;
        if (getBestFishingRodTier() < 1) {
            if (gp.ui != null) {
                gp.ui.addMessage("Need a Fiberglass or Iridium Rod to attach Bait! Visit the South Pier Shack.",
                        new Color(255, 188, 112));
            }
            return false;
        }
        int addCount = Math.max(1, baitItem.amount);
        if (hasEquippedBait() && equippedBaitName.equals(baitItem.name)) {
            equippedBaitCount += addCount;
            inventory.remove(baitItem);
        } else {
            String prevName = equippedBaitName;
            int prevCount = equippedBaitCount;
            equippedBaitName = baitItem.name;
            equippedBaitCount = addCount;
            inventory.remove(baitItem);
            if (prevName != null && !prevName.isEmpty() && prevCount > 0) {
                Entity ret = gp.eGenerator.getObject(prevName);
                if (ret != null) {
                    ret.amount = prevCount;
                    canObtainItem(ret);
                }
            }
        }
        gp.playSE(Sounclass.Sounds.SFX_SELECT);
        if (gp.ui != null) {
            gp.ui.addMessage("Rigged " + equippedBaitName + " x" + equippedBaitCount + " onto Fishing Rod!",
                    new Color(148, 236, 255));
        }
        return true;
    }

    public boolean attachTackle(Entity tackleItem) {
        if (tackleItem == null || tackleItem.type != type_tackle) return false;
        if (getBestFishingRodTier() < 2) {
            if (gp.ui != null) {
                gp.ui.addMessage("Need an Iridium Rod to equip Tackle! Visit the South Pier Shack.",
                        new Color(255, 188, 112));
            }
            return false;
        }
        String prevName = equippedTackleName;
        int prevDur = tackleDurability;
        equippedTackleName = tackleItem.name;
        tackleDurability = objectclass.objBaitTackle.DEFAULT_TACKLE_USES;
        inventory.remove(tackleItem);
        if (prevName != null && !prevName.isEmpty() && prevDur > 0) {
            Entity ret = gp.eGenerator.getObject(prevName);
            if (ret != null) {
                canObtainItem(ret);
            }
        }
        gp.playSE(Sounclass.Sounds.SFX_SELECT);
        if (gp.ui != null) {
            gp.ui.addMessage("Equipped " + equippedTackleName + " (" + tackleDurability + " uses) on Iridium Rod!",
                    new Color(188, 168, 255));
        }
        return true;
    }

    public boolean consumeEquippedBait() {
        if (!hasEquippedBait()) return false;
        equippedBaitCount--;
        if (equippedBaitCount <= 0) {
            String ranOut = equippedBaitName;
            equippedBaitCount = 0;
            equippedBaitName = "";
            if (gp.ui != null) {
                gp.ui.addMessage("Out of " + ranOut + " on your Fishing Rod!", new Color(255, 198, 118));
            }
        }
        return true;
    }

    public boolean consumeTackleDurability() {
        if (equippedTackleName == null || equippedTackleName.isEmpty() || tackleDurability <= 0) return false;
        tackleDurability--;
        if (tackleDurability <= 0) {
            String broke = equippedTackleName;
            tackleDurability = 0;
            equippedTackleName = "";
            if (gp.ui != null) {
                gp.ui.addMessage("Your " + broke + " wore out!", new Color(255, 168, 112));
            }
        }
        return true;
    }

    public String serializeFishingRig() {
        return (equippedBaitName == null ? "" : equippedBaitName.replace('|', ' '))
                + "|" + Math.max(0, equippedBaitCount)
                + "|" + (equippedTackleName == null ? "" : equippedTackleName.replace('|', ' '))
                + "|" + Math.max(0, tackleDurability);
    }

    public void deserializeFishingRig(String data) {
        equippedBaitName = "";
        equippedBaitCount = 0;
        equippedTackleName = "";
        tackleDurability = 0;
        if (data == null || data.isBlank()) return;
        String[] p = data.split("\\|", -1);
        try {
            if (p.length >= 1) equippedBaitName = p[0].trim();
            if (p.length >= 2 && !p[1].isEmpty()) equippedBaitCount = Math.max(0, Integer.parseInt(p[1].trim()));
            if (p.length >= 3) equippedTackleName = p[2].trim();
            if (p.length >= 4 && !p[3].isEmpty()) tackleDurability = Math.max(0, Integer.parseInt(p[3].trim()));
            if (equippedBaitCount <= 0) equippedBaitName = "";
            if (tackleDurability <= 0) equippedTackleName = "";
        } catch (Exception ignored) {
        }
    }

    public void pruneUnequippedRings() {
        boolean changed = false;
        if (currentRing1 != null && !inventory.contains(currentRing1)) {
            currentRing1 = null;
            changed = true;
        }
        if (currentRing2 != null && !inventory.contains(currentRing2)) {
            currentRing2 = null;
            changed = true;
        }
        if (changed) {
            attack = getAttack();
            defense = getDefense();
            lightUpdated = true;
        }
    }

    public int getRingAttackBonus() {
        int sum = 0;
        if (currentRing1 instanceof objectclass.objRing) sum += ((objectclass.objRing) currentRing1).bonusAttack;
        if (currentRing2 instanceof objectclass.objRing) sum += ((objectclass.objRing) currentRing2).bonusAttack;
        return sum;
    }

    public int getRingDefenseBonus() {
        int sum = 0;
        if (currentRing1 instanceof objectclass.objRing) sum += ((objectclass.objRing) currentRing1).bonusDefense;
        if (currentRing2 instanceof objectclass.objRing) sum += ((objectclass.objRing) currentRing2).bonusDefense;
        return sum;
    }

    public int getRingGlowRadius() {
        int r1 = (currentRing1 instanceof objectclass.objRing) ? ((objectclass.objRing) currentRing1).glowRadiusPx : 0;
        int r2 = (currentRing2 instanceof objectclass.objRing) ? ((objectclass.objRing) currentRing2).glowRadiusPx : 0;
        if (r1 <= 0) return r2;
        if (r2 <= 0) return r1;
        return Math.min(340, Math.max(r1, r2) + (int) Math.round(Math.min(r1, r2) * 0.40));
    }

    public int getEffectiveLightRadius() {
        int lantern = (currentLight != null && currentLight.lightRadius > 0) ? currentLight.lightRadius : 0;
        int ring = getRingGlowRadius();
        if (lantern <= 0 && ring <= 0) return -1;
        if (lantern <= 0) return ring;
        if (ring <= 0) return lantern;
        return Math.min(380, Math.max(lantern, ring) + Math.min(lantern, ring) / 3);
    }

    public int getRingMagnetRadiusPx() {
        int m1 = (currentRing1 instanceof objectclass.objRing) ? ((objectclass.objRing) currentRing1).magnetRadiusPx : 0;
        int m2 = (currentRing2 instanceof objectclass.objRing) ? ((objectclass.objRing) currentRing2).magnetRadiusPx : 0;
        if (m1 <= 0) return m2;
        if (m2 <= 0) return m1;
        return Math.min(360, Math.max(m1, m2) + (int) Math.round(Math.min(m1, m2) * 0.55));
    }

    public double getRingMagnetMineBonusChance() {
        int count = 0;
        if (currentRing1 instanceof objectclass.objRing && ((objectclass.objRing) currentRing1).magnetRadiusPx > 0) count++;
        if (currentRing2 instanceof objectclass.objRing && ((objectclass.objRing) currentRing2).magnetRadiusPx > 0) count++;
        return count * 0.15;
    }

    public int getRingVampireHeal() {
        int sum = 0;
        if (currentRing1 instanceof objectclass.objRing) sum += ((objectclass.objRing) currentRing1).vampireHeal;
        if (currentRing2 instanceof objectclass.objRing) sum += ((objectclass.objRing) currentRing2).vampireHeal;
        return sum;
    }

    public int getRingSavageDuration() {
        int c = 0;
        int base = 0;
        if (currentRing1 instanceof objectclass.objRing && ((objectclass.objRing) currentRing1).savageTicks > 0) {
            c++;
            base = Math.max(base, ((objectclass.objRing) currentRing1).savageTicks);
        }
        if (currentRing2 instanceof objectclass.objRing && ((objectclass.objRing) currentRing2).savageTicks > 0) {
            c++;
            base = Math.max(base, ((objectclass.objRing) currentRing2).savageTicks);
        }
        return c >= 2 ? 300 : base;
    }

    public int getRingBurglarRolls() {
        int sum = 0;
        if (currentRing1 instanceof objectclass.objRing) sum += ((objectclass.objRing) currentRing1).burglarRolls;
        if (currentRing2 instanceof objectclass.objRing) sum += ((objectclass.objRing) currentRing2).burglarRolls;
        return sum;
    }

    /** Read-time effective movement speed (never mutates base speed; safe with BuffSystem food buffs). */
    public int getEffectiveMoveSpeed() {
        int eagle = (gp.rangerCombat != null && gp.rangerCombat.isRangerActive() && gp.rangerCombat.isEagleEyeActive()) ? 1 : 0;
        int savage = savageRingTicks > 0 ? 2 : 0;
        return speed + eagle + savage;
    }

    public String getRingBonusesSummary() {
        java.util.List<String> parts = new java.util.ArrayList<>();
        int atk = getRingAttackBonus();
        int def = getRingDefenseBonus();
        int glow = getRingGlowRadius();
        int mag = getRingMagnetRadiusPx();
        int vamp = getRingVampireHeal();
        int sav = getRingSavageDuration();
        int burg = getRingBurglarRolls();
        if (atk > 0) parts.add("ATK +" + atk);
        if (def > 0) parts.add("DEF +" + def);
        if (glow > 0) parts.add("Glow " + glow + "px");
        if (mag > 0) parts.add(String.format("Magnet %.1ft", mag / 48.0));
        if (vamp > 0) parts.add("Heal +" + vamp + "/kill");
        if (sav > 0) parts.add("Savage +2 SPD");
        if (burg > 0) parts.add("Burglar x" + burg);
        return parts.isEmpty() ? "No ring passives active" : String.join("  •  ", parts);
    }

    /** Unified enemy defeat hook across Overworld real-time, Mine real-time, Bombs, and QnA battles. */
    public void onEnemySlain(Entity overworldMonster, mining.MineFloor.MineEnemy mineEnemy, boolean inMine) {
        if (gp.guild != null) {
            if (inMine && mineEnemy != null) {
                gp.guild.recordMineKill(mineEnemy);
            } else if (overworldMonster != null) {
                gp.guild.recordOverworldKill(overworldMonster);
            }
        }

        double fx = inMine && gp.mine != null ? (gp.mine.playerX + 24.0) : (worldx + 24.0);
        double fy = inMine && gp.mine != null ? (gp.mine.playerY + 24.0) : (worldy + 24.0);

        // 1. Vampire Ring: restore +1/+2 HP on kill
        int vampHeal = getRingVampireHeal();
        if (vampHeal > 0) {
            int before = life;
            life = Math.min(maxLife, life + vampHeal);
            if (life > before) {
                if (gp.lifeVfx != null) gp.lifeVfx.spawnVampireSiphon(fx, fy, inMine);
                if (gp.ui != null) gp.ui.addMessage("Vampire Ring: +" + (life - before) + " HP", new Color(255, 118, 148));
            }
        }

        // 2. Savage Ring: temporary +2 speed burst on kill (read-time bonus, zero speed stat drift)
        int savDur = getRingSavageDuration();
        if (savDur > 0) {
            boolean fresh = savageRingTicks <= 0;
            savageRingTicks = Math.max(savageRingTicks, savDur);
            if (fresh && gp.lifeVfx != null) {
                gp.lifeVfx.spawnSavageGust(fx, fy, inMine);
            }
        }

        // 3. Burglar's Ring: guaranteed deterministic bonus loot (works even on Green_Slime!)
        int burgRolls = getRingBurglarRolls();
        if (burgRolls > 0) {
            grantBurglarBonusLoot(overworldMonster, mineEnemy, inMine, burgRolls);
        }
    }

    private void grantBurglarBonusLoot(Entity overworldMonster, mining.MineFloor.MineEnemy mineEnemy,
                                       boolean inMine, int rolls) {
        for (int r = 0; r < rolls; r++) {
            burglarLootCounter++;
            if (inMine && mineEnemy != null) {
                int stratum = (gp.mine != null && gp.mine.currentFloor != null) ? gp.mine.currentFloor.stratum : 0;
                Entity bonus;
                int mod = burglarLootCounter % 4;
                if (mod == 0) {
                    bonus = new objectclass.objCoal(gp);
                    bonus.amount = 1;
                } else if (mod == 1) {
                    bonus = stratum == 0 ? new objectclass.objCopperOre(gp)
                            : (stratum == 1 ? new objectclass.objIronOre(gp) : new objectclass.objGoldOre(gp));
                    bonus.amount = 2;
                } else if (mod == 2) {
                    bonus = new objectclass.objGeode(gp);
                    bonus.amount = 1;
                } else {
                    String gem = stratum == 0 ? objectclass.objMineGem.QUARTZ
                            : (stratum == 1 ? objectclass.objMineGem.FROST_CRYSTAL : objectclass.objMineGem.RUBY);
                    bonus = objectclass.objMineGem.forName(gp, gem);
                }
                if (bonus != null && canObtainItem(bonus)) {
                    if (gp.lifeVfx != null) {
                        gp.lifeVfx.spawnCallout(mineEnemy.x + 24, mineEnemy.y - 6, "BURGLAR: +" + bonus.name,
                                new Color(255, 224, 96), false, true);
                    }
                    if (gp.ui != null) {
                        gp.ui.addMessage("Burglar's Ring: +" + bonus.name
                                + (bonus.stackable && bonus.amount > 1 ? " x" + bonus.amount : ""),
                                new Color(255, 224, 96));
                    }
                }
            } else if (overworldMonster != null) {
                Entity drop;
                if (burglarLootCounter % 3 == 0) {
                    drop = new objectclass.objCoal(gp);
                } else if (burglarLootCounter % 5 == 0) {
                    drop = new objectclass.objGeode(gp);
                } else {
                    drop = new objCoinBronze(gp, 5 + (burglarLootCounter % 4) * 2);
                }
                overworldMonster.dropItem(drop);
                if (gp.lifeVfx != null) {
                    gp.lifeVfx.spawnCallout(overworldMonster.worldx + 24, overworldMonster.worldy - 6,
                            "BURGLAR LOOT!", new Color(255, 224, 96), false, false);
                }
            }
        }
    }

    private boolean canFitGroundItem(Entity item) {
        if (item == null) return false;
        if (objCoinBronze.objName.equals(item.name)) return true;
        if (inventory.size() < maxinventorySize) return true;
        return item.stackable && searchItemInInventory(item.name) != 999;
    }

    /** Smoothly attracts pickupable Overworld ground loot toward the player when wearing a Magnet Ring / Iridium Band. */
    private void updateMagnetPull() {
        int radPx = getRingMagnetRadiusPx();
        if (radPx <= 0 || gp.gameState != gp.playState) return;
        Entity[] objs = gp.obj[gp.currentMap];
        if (objs == null) return;
        double pcx = worldx + solidArea.x + solidArea.width * 0.5;
        double pcy = worldy + solidArea.y + solidArea.height * 0.5;

        for (int i = 0; i < objs.length; i++) {
            Entity o = objs[i];
            if (o == null) continue;
            // Strictly whitelist pickupable drops (NEVER pull chests, doors, boulders, tents, or obstacles!)
            if (o.type == type_obstacle
                    || o instanceof objectclass.Chest
                    || o instanceof objectclass.objdoor
                    || o instanceof objectclass.objBoulder
                    || o instanceof objectclass.objTent) {
                continue;
            }
            if (!canFitGroundItem(o)) continue;

            double ocx = o.worldx + gp.PlayerTileSize * 0.5;
            double ocy = o.worldy + gp.PlayerTileSize * 0.5;
            double dx = pcx - ocx;
            double dy = pcy - ocy;
            double dist = Math.hypot(dx, dy);
            if (dist > radPx) continue;

            if (dist <= 24.0) {
                collectGroundItemQuietly(i, o);
                continue;
            }
            double pullSpd = 2.4 + (1.0 - dist / radPx) * 4.4;
            o.worldx += (dx / dist) * pullSpd;
            o.worldy += (dy / dist) * pullSpd;
            if (gp.lifeVfx != null && ((gp.frameCount + i * 7) % 14 == 0)) {
                gp.lifeVfx.spawnMagnetSpark(o.worldx + gp.PlayerTileSize * 0.5, o.worldy + gp.PlayerTileSize * 0.5, false);
            }
        }
    }

    /** Collects a magnetized ground item cleanly with crisp short SFX (never pauses BGM or spawns Timer threads!). */
    private void collectGroundItemQuietly(int idx, Entity groundItem) {
        if (groundItem == null) return;
        for (Quest quest : activeQuests) {
            if (quest.getState() == Quest.IN_PROGRESS && quest.getItemToCollect() == groundItem.type) {
                quest.addItemCollection(groundItem.type);
                if (quest.getState() == Quest.COMPLETED && gp.ui != null) {
                    gp.ui.addMessage("Quest completed: " + quest.getName(), Color.GREEN);
                }
            }
        }
        if (objCoinBronze.objName.equals(groundItem.name)) {
            groundItem.use(this);
            gp.obj[gp.currentMap][idx] = null;
        } else if (canObtainItem(groundItem)) {
            gp.playSE(Sounclass.Sounds.SFX_ACTION_POP);
            String qtySuffix = (groundItem.stackable && groundItem.amount > 1) ? " x" + groundItem.amount : "";
            if (gp.ui != null) {
                gp.ui.addMessage("Got " + groundItem.name + qtySuffix + "!", Color.WHITE);
            }
            gp.obj[gp.currentMap][idx] = null;
        }
    }
    public int getEffectiveMiningLevel() {
        return skills.getLevel(SkillSystem.MINING) + buffs.getMiningBonus();
    }
    public int getEffectiveFishingLevel() {
        return skills.getLevel(SkillSystem.FISHING) + buffs.getFishingBonus();
    }
    public void setClass(){
        String requested = (gp.ui != null && gp.ui.chosen != null && !gp.ui.chosen.isBlank())
                ? gp.ui.chosen : Pclass;
        applyHeroClass(HeroClass.fromId(requested));
    }

    public void applyHeroClass(HeroClass nextHero) {
        HeroClass resolved = nextHero == null ? HeroClass.FIGHTER : nextHero;
        heroClass = resolved;
        Pclass = resolved.legacyId;
        playerclass = resolved.legacyId;

        // Ensure starter Weapon/Armor/Headgear belong to this hero unless player already wears upgraded gear for it
        boolean weaponNeedsStarter = currentWeapon == null
                || objWeapon.objName.equals(currentWeapon.name)
                || (currentWeapon.heroClassId != null && !currentWeapon.heroClassId.isBlank()
                && !resolved.name().equalsIgnoreCase(currentWeapon.heroClassId));
        if (weaponNeedsStarter) {
            Entity oldWeapon = currentWeapon;
            Entity starterW = objHeroGear.starterWeapon(gp, resolved);
            currentWeapon = starterW;
            int oldIdx = oldWeapon != null ? inventory.indexOf(oldWeapon) : -1;
            if (oldIdx >= 0) {
                inventory.set(oldIdx, starterW);
            } else if (!inventory.isEmpty() && inventory.get(0) != null
                    && (objWeapon.objName.equals(inventory.get(0).name)
                    || (inventory.get(0).heroClassId != null && !inventory.get(0).heroClassId.isBlank()
                    && inventory.get(0).type == type_sword
                    && !resolved.name().equalsIgnoreCase(inventory.get(0).heroClassId)))) {
                inventory.set(0, starterW);
            }
        }
        if (currentArmor == null
                || (currentArmor.heroClassId != null && !currentArmor.heroClassId.isBlank()
                && !resolved.name().equalsIgnoreCase(currentArmor.heroClassId))) {
            currentArmor = objHeroGear.starterArmor(gp, resolved);
        }
        if (currentHeadgear == null
                || (currentHeadgear.heroClassId != null && !currentHeadgear.heroClassId.isBlank()
                && !resolved.name().equalsIgnoreCase(currentHeadgear.heroClassId))) {
            currentHeadgear = objHeroGear.starterHeadgear(gp, resolved);
        }

        attack = getAttack();
        defense = getDefense();
        refreshHeroSprites();
    }

    public String getActiveArmorLayer() {
        return HeroSpriteRenderer.resolveArmorLayer(heroClass, currentArmor);
    }

    public String getActiveHeadLayer() {
        return HeroSpriteRenderer.resolveHeadLayer(heroClass, currentHeadgear);
    }

    public String getActiveWeaponLayer() {
        return HeroSpriteRenderer.resolveWeaponLayer(heroClass, currentWeapon);
    }

    public String getActiveShieldLayer() {
        return HeroSpriteRenderer.resolveShieldLayer(heroClass, currentShield);
    }

    /** Rebuilds cached 48x48 player frames from the live 4-layer hero equipment stack. */
    public void refreshHeroSprites() {
        sleepingOverrideImage = null;
        HeroClass h = heroClass != null ? heroClass : HeroClass.FIGHTER;
        String armorLayer = getActiveArmorLayer();
        String headLayer = getActiveHeadLayer();
        String weaponLayer = getActiveWeaponLayer();
        int scale = Math.max(1, gp.PlayerTileSize / HeroSpriteRenderer.NATIVE_SIZE);

        down1 = HeroSpriteRenderer.renderTileComposite(h, "down", 0, armorLayer, headLayer, weaponLayer, false, scale);
        down2 = HeroSpriteRenderer.renderTileComposite(h, "down", 1, armorLayer, headLayer, weaponLayer, false, scale);
        down3 = HeroSpriteRenderer.renderTileComposite(h, "down", 2, armorLayer, headLayer, weaponLayer, false, scale);
        down4 = HeroSpriteRenderer.renderTileComposite(h, "down", 3, armorLayer, headLayer, weaponLayer, false, scale);

        up1 = HeroSpriteRenderer.renderTileComposite(h, "up", 0, armorLayer, headLayer, weaponLayer, false, scale);
        up2 = HeroSpriteRenderer.renderTileComposite(h, "up", 1, armorLayer, headLayer, weaponLayer, false, scale);
        up3 = HeroSpriteRenderer.renderTileComposite(h, "up", 2, armorLayer, headLayer, weaponLayer, false, scale);
        up4 = HeroSpriteRenderer.renderTileComposite(h, "up", 3, armorLayer, headLayer, weaponLayer, false, scale);

        left1 = HeroSpriteRenderer.renderTileComposite(h, "left", 0, armorLayer, headLayer, weaponLayer, false, scale);
        left2 = HeroSpriteRenderer.renderTileComposite(h, "left", 1, armorLayer, headLayer, weaponLayer, false, scale);
        left3 = HeroSpriteRenderer.renderTileComposite(h, "left", 2, armorLayer, headLayer, weaponLayer, false, scale);
        left4 = HeroSpriteRenderer.renderTileComposite(h, "left", 3, armorLayer, headLayer, weaponLayer, false, scale);

        right1 = HeroSpriteRenderer.renderTileComposite(h, "right", 0, armorLayer, headLayer, weaponLayer, false, scale);
        right2 = HeroSpriteRenderer.renderTileComposite(h, "right", 1, armorLayer, headLayer, weaponLayer, false, scale);
        right3 = HeroSpriteRenderer.renderTileComposite(h, "right", 2, armorLayer, headLayer, weaponLayer, false, scale);
        right4 = HeroSpriteRenderer.renderTileComposite(h, "right", 3, armorLayer, headLayer, weaponLayer, false, scale);

        attackdown1 = down1;
        attackdown2 = HeroSpriteRenderer.renderTileComposite(h, "down", 1, armorLayer, headLayer, weaponLayer, true, scale);
        attackup1 = up1;
        attackup2 = HeroSpriteRenderer.renderTileComposite(h, "up", 1, armorLayer, headLayer, weaponLayer, true, scale);
        attackleft1 = left1;
        attackleft2 = HeroSpriteRenderer.renderTileComposite(h, "left", 1, armorLayer, headLayer, weaponLayer, true, scale);
        attackright1 = right1;
        attackright2 = HeroSpriteRenderer.renderTileComposite(h, "right", 1, armorLayer, headLayer, weaponLayer, true, scale);
    }

    public void getPlayerImage(String names){
        applyHeroClass(HeroClass.fromId(names));
    }
    public void getPlayerAttackImage(String names){
        refreshHeroSprites();
    }
     //eManager
    public void getSleepingImage(BufferedImage image){
        sleepingOverrideImage = image;
        up1 = image;
        up2 = image;
        down1 = image;
        down2 = image;
        left1 = image;
        left2 = image;
        right1 = image;
        right2 = image;
    }
    public void update(){
        handleCollisionCooldown();
        if (attackCooldown > 0) {
            attackCooldown--;
        }
        if (dodgeCooldown > 0) {
            dodgeCooldown--;
        }
        if (fullBagMessageCooldown > 0) {
            fullBagMessageCooldown--;
        }
        if (savageRingTicks > 0) {
            savageRingTicks--;
        }
        updateMagnetPull();
        if (lifeToolAnimTicks > 0) {
            lifeToolAnimTicks--;
            if (lifeToolAnimTicks == 0) {
                lifeToolAnimKind = HeroSpriteRenderer.ToolKind.NONE;
                lifeToolAnimPose = HeroSpriteRenderer.ToolPose.IDLE;
            }
        }

        if (gp.gameState == gp.dialoguestate) {
            if (gp.ui.questAcceptanceOpen) {
                gp.ui.handleQuestAcceptanceInput();
            }
        }

        if (gp.gameState == gp.playState) {
            if (knockbackTicks > 0) {
                stepKnockback();
            }

            if (keyH.dodgePressed) {
                keyH.dodgePressed = false;
                if (keyH.upPressed) direction = "up";
                else if (keyH.downPressed) direction = "down";
                else if (keyH.leftPressed) direction = "left";
                else if (keyH.rightPressed) direction = "right";
                startDodge();
            }
            if (keyH.attackPressed) {
                keyH.attackPressed = false;
                startAttack();
            }
        }

        if (dodging) {
            updatingDodge();
        } else if ((gp.fighterCombat != null && gp.fighterCombat.isBusyInSkill())
                || (gp.rangerCombat != null && gp.rangerCombat.isBusyInSkill())
                || (gp.scholarCombat != null && gp.scholarCombat.isBusyInSkill())
                || (gp.wandererCombat != null && gp.wandererCombat.isBusyInSkill())) {
            motionState = MotionState.ATTACK;
        } else if ((gp.fighterCombat != null && gp.fighterCombat.isGuarding())
                || (gp.scholarCombat != null && gp.scholarCombat.isBarrierActive())
                || (gp.wandererCombat != null && gp.wandererCombat.isVeilActive())) {
            // Allow pivoting direction cleanly while holding Shield Guard, Arcane Barrier, or Shadow Veil
            if (keyH.upPressed) direction = "up";
            else if (keyH.downPressed) direction = "down";
            else if (keyH.leftPressed) direction = "left";
            else if (keyH.rightPressed) direction = "right";
            motionState = MotionState.IDLE;
        } else if (gp.rangerCombat != null && gp.rangerCombat.isAiming()) {
            // Allow pivoting aim direction cleanly while holding Deadeye Draw
            if (keyH.upPressed) direction = "up";
            else if (keyH.downPressed) direction = "down";
            else if (keyH.leftPressed) direction = "left";
            else if (keyH.rightPressed) direction = "right";
            motionState = MotionState.IDLE;
        } else if (attacking) {
            attacking();
        } else if(keyH.upPressed == true || keyH.downPressed == true || keyH.leftPressed == true
                || keyH.rightPressed == true || keyH.enterPressed == true){
            if(keyH.upPressed == true){
                direction = "up";   
            }else if(keyH.downPressed == true){
               direction = "down";
            }else if(keyH.leftPressed == true){
               direction = "left";
            }else if(keyH.rightPressed == true){
               direction = "right";
            }

            collision = false;
            gp.checker.checkTile(this);
            
            //check npc collision
            int npcIndex = gp.checker.checkEntity(this, gp.npc);
            interactNPC(npcIndex);
            if (keyH.enterPressed && npcIndex == 999 && gp.gameState == gp.playState) {
                boolean handled = gp.farmManager != null && gp.farmManager.harvestAtPlayer(this);
                if (!handled && gp.ranch != null) {
                    handled = gp.ranch.handleInteract(this, getInteractHitbox());
                }
                if (!handled && gp.placeables != null) {
                    handled = gp.placeables.handleInteract(this, getInteractHitbox());
                }
                if (!handled && gp.worldNodes != null) {
                    gp.worldNodes.handleInteract(this, getInteractHitbox());
                }
            }
            
            //check object collision
            int objectindex = gp.checker.checKoBJECT(this, true);
            
            //check monster collision
            int monsterindex = gp.checker.checkEntity(this, gp.monster);
            contactMonster(monsterindex);
           
            gp.ehandler.checkEvent();
           
            pickobject(objectindex);

            double previousX = worldx;
            double previousY = worldy;
            if(collision == false && keyH.enterPressed == false){
                int moveSpd = getEffectiveMoveSpeed();
                switch(direction){
                    case "up":
                         worldy -= moveSpd;  
                        break;
                    case "down":
                        worldy += moveSpd;
                        break;    
                    case "left":
                        worldx -= moveSpd;
                        break;
                    case "right":
                        worldx += moveSpd;
                        break;
                }
            }
            
            attackCancel = false;
            
            gp.keyH.enterPressed = false;

            boolean moved = worldx != previousX || worldy != previousY;
            walkAnimation.update(STEP_SECONDS);
            spriteNum = walkAnimation.frame();
            motionState = moved ? MotionState.WALK : MotionState.IDLE;
        }  
        else{
            standcounter++;
            if(standcounter == 20){
                spriteNum = 1;
                standcounter = 0;
            }
            if (!attacking && !dodging) {
                motionState = MotionState.IDLE;
            }
        }
        
        if(invincible == true){
            invinciblecount++;
            if(invinciblecount > HURT_IFRAME_TICKS){
                invincible = false;
                invinciblecount = 0;
            }
        }
        
        if(life <= 0){
            gp.music.fadeOutAndStop(100);
            gp.gameState = gp.gameOverState;
        }
         //(modified by warren)
        adjustCameraForMapBoundaries();
        updateBuffEffects();
    }   
    public void updateBuffEffects() {
        // Phase 4 timed food buff
        buffs.update(gp, this);

        //attack buff
        if (attackBuffActive) {
            attackBuffCounter++;
            if (attackBuffCounter > objOrangePotion.EFFECT_DURATION) {
                attackBuffActive = false;
                attack = getAttack();
                gp.ui.addMessage("Attack buff wore off!" , Color.WHITE);
            }
        }

        //defense buff
        if (defenseBuffActive) {
            defenseBuffCounter++;
            if (defenseBuffCounter > objBluePotion.EFFECT_DURATION) {
                defenseBuffActive = false;
                defense = getDefense();
                gp.ui.addMessage("Defense buff wore off!" , Color.WHITE);
            }
        }

        //experience buff
        if (expBuffActive) {
            expBuffCounter++;
            if (expBuffCounter > objPurplePotion.EFFECT_DURATION) {
                expBuffActive = false;
                expMultiplier = 1;
                gp.ui.addMessage("Experience buff wore off!", Color.WHITE);
            }
        }
    }
    
    //(modified by warren)
    public void adjustCameraForMapBoundaries() {
        double standardScreenX = gp.screenWidth/2 - (gp.PlayerTileSize/2);
        double standardScreenY = gp.screenHeight/2 - (gp.PlayerTileSize/2);

        screenX = standardScreenX;
        screenY = standardScreenY;

        int mapWidth = gp.maxWorldCol * gp.PlayerTileSize;
        int mapHeight = gp.maxWorldRow * gp.PlayerTileSize;

        if (worldx < standardScreenX) {
            screenX = worldx;
        }

        if (worldx > mapWidth - (gp.screenWidth - standardScreenX)) {
            screenX = gp.screenWidth - (mapWidth - worldx);
        }

        if (worldy < standardScreenY) {
            screenY = worldy;
        }

        if (worldy > mapHeight - (gp.screenHeight - standardScreenY)) {
            screenY = gp.screenHeight - (mapHeight - worldy);
        }
    }
    private void handleCollisionCooldown() {
        if (collisionCooldown) {
            collisionCooldownCounter++;
            if (collisionCooldownCounter > 800) {
                collisionCooldown = false;
                collisionCooldownCounter = 0;
            }
        }
    }
    public boolean isDodgeInvincible() {
        boolean vaultIframes = gp.rangerCombat != null && gp.rangerCombat.isVaultInvincible();
        boolean blinkIframes = gp.scholarCombat != null && gp.scholarCombat.isBlinkInvincible();
        boolean assassinIframes = gp.wandererCombat != null && gp.wandererCombat.isSkillInvincible();
        return vaultIframes || blinkIframes || assassinIframes || (dodging && dodgeCounter >= 1 && dodgeCounter <= DODGE_IFRAME_TICKS);
    }

    public Entity getActiveHotbarItem() {
        if (hotbarIndex >= 0 && hotbarIndex < inventory.size()) {
            return inventory.get(hotbarIndex);
        }
        return null;
    }

    public void selectHotbarSlot(int slot) {
        if (slot < 0 || slot >= HOTBAR_SIZE) return;
        hotbarIndex = slot;
        Entity item = getActiveHotbarItem();
        if (item == null) return;
        if (item.isEquippableToolOrWeapon()) {
            currentWeapon = item;
            attack = getAttack();
            refreshHeroSprites();
        } else if (item.type == type_shield) {
            if (item.heroClassId == null || item.heroClassId.isBlank()
                    || heroClass.name().equalsIgnoreCase(item.heroClassId)) {
                currentShield = item;
                defense = getDefense();
                refreshHeroSprites();
            }
        } else if (item.type == type_armor) {
            equipArmor(item);
        } else if (item.type == type_headgear) {
            equipHeadgear(item);
        } else if (item.type == type_light) {
            currentLight = (currentLight == item) ? null : item;
            lightUpdated = true;
        } else if (item.type == type_ring) {
            equipRing(item);
        }
    }

    public boolean equipArmor(Entity armorItem) {
        if (armorItem == null || armorItem.type != type_armor) return false;
        if (armorItem.heroClassId != null && !armorItem.heroClassId.isBlank()
                && !heroClass.name().equalsIgnoreCase(armorItem.heroClassId)) {
            if (gp.ui != null) {
                gp.ui.addMessage("Only " + HeroClass.fromId(armorItem.heroClassId).displayName
                        + " can wear " + armorItem.name + ".", new Color(255, 178, 108));
            }
            return false;
        }
        if (currentArmor == armorItem) {
            currentArmor = objHeroGear.starterArmor(gp, heroClass);
        } else {
            currentArmor = armorItem;
        }
        defense = getDefense();
        refreshHeroSprites();
        return true;
    }

    public boolean equipHeadgear(Entity headItem) {
        if (headItem == null || headItem.type != type_headgear) return false;
        if (headItem.heroClassId != null && !headItem.heroClassId.isBlank()
                && !heroClass.name().equalsIgnoreCase(headItem.heroClassId)) {
            if (gp.ui != null) {
                gp.ui.addMessage("Only " + HeroClass.fromId(headItem.heroClassId).displayName
                        + " can wear " + headItem.name + ".", new Color(255, 178, 108));
            }
            return false;
        }
        if (currentHeadgear == headItem) {
            currentHeadgear = objHeroGear.starterHeadgear(gp, heroClass);
        } else {
            currentHeadgear = headItem;
        }
        defense = getDefense();
        refreshHeroSprites();
        return true;
    }

    public void cycleHotbar(int delta) {
        int next = Math.floorMod(hotbarIndex + delta, HOTBAR_SIZE);
        selectHotbarSlot(next);
    }

    /** Swaps two slots in the 20-slot backpack and keeps active hotbar equipment synced. */
    public boolean swapInventorySlots(int idxA, int idxB) {
        if (idxA < 0 || idxB < 0 || idxA >= inventory.size() || idxB >= inventory.size()) {
            return false;
        }
        if (idxA == idxB) return false;
        java.util.Collections.swap(inventory, idxA, idxB);
        if (hotbarIndex == idxA || hotbarIndex == idxB) {
            selectHotbarSlot(hotbarIndex);
        }
        return true;
    }

    /** Moves/swaps any backpack item into Quick Slot 0..8 (keys 1..9). */
    public boolean assignInventoryItemToHotbar(int fromIdx, int hotbarSlot) {
        if (fromIdx < 0 || fromIdx >= inventory.size() || hotbarSlot < 0 || hotbarSlot >= HOTBAR_SIZE) {
            return false;
        }
        int targetIdx = Math.min(hotbarSlot, inventory.size() - 1);
        if (fromIdx != targetIdx) {
            java.util.Collections.swap(inventory, fromIdx, targetIdx);
        }
        selectHotbarSlot(targetIdx);
        Entity item = inventory.get(targetIdx);
        if (item != null && gp.ui != null) {
            gp.ui.addMessage(item.name + " -> Quick Slot " + (targetIdx + 1), new Color(255, 224, 112));
        }
        return true;
    }

    public int spendStamina(int baseCost, int skillId) {
        int cost = skills.adjustedToolCost(baseCost, skillId);
        if (cost <= 0) return 0;
        int prev = stamina;
        stamina = Math.max(0, stamina - cost);
        if (stamina > 0 && stamina <= EXHAUSTION_WARNING_THRESHOLD && prev > EXHAUSTION_WARNING_THRESHOLD) {
            exhausted = true;
            gp.ui.addMessage("Low Energy (" + stamina + "/" + maxStamina + ")! Eat berries or a Field Snack.", new Color(255, 196, 86));
        }
        if (stamina <= 0) {
            gp.advanceDay(true);
        }
        return cost;
    }

    public void restoreStamina(int amount) {
        if (amount <= 0) return;
        stamina = Math.min(maxStamina, stamina + amount);
        if (stamina > EXHAUSTION_WARNING_THRESHOLD) {
            exhausted = false;
        }
    }

    public void gainSkillXp(int skillId, int amount) {
        int gained = skills.gainXp(skillId, amount);
        if (gained > 0) {
            int lv = skills.getLevel(skillId);
            if (skillId == SkillSystem.COMBAT && lv == 1) {
                maxLife += 1;
                life = Math.min(maxLife, life + 1);
            }
            gp.ui.addMessage(SkillSystem.SKILL_NAMES[skillId] + " reached Lv " + lv + "!", new Color(255, 224, 96));
            if (gp.professions != null) {
                if (lv == 5 || lv == 10) {
                    gp.ui.addMessage("Profession unlocked! Open [Q] -> SKILLS -> [P] to choose!",
                            new Color(228, 168, 255));
                }
                gp.professions.checkAndGrantMilestones(this);
            }
        }
    }

    public int countItem(String itemName) {
        int total = 0;
        for (Entity e : inventory) {
            if (e != null && itemName.equals(e.name)) {
                total += e.stackable ? Math.max(1, e.amount) : 1;
            }
        }
        return total;
    }

    public boolean consumeItem(String itemName, int qty) {
        if (qty <= 0) return true;
        if (countItem(itemName) < qty) return false;
        int remaining = qty;
        for (int i = 0; i < inventory.size() && remaining > 0; i++) {
            Entity e = inventory.get(i);
            if (e != null && itemName.equals(e.name)) {
                if (e.stackable) {
                    int take = Math.min(e.amount, remaining);
                    e.amount -= take;
                    remaining -= take;
                    if (e.amount <= 0) {
                        inventory.remove(i);
                        i--;
                    }
                } else {
                    inventory.remove(i);
                    remaining--;
                    i--;
                }
            }
        }
        return true;
    }

    /** Phase 2 starter recipe: 1 Tree Seed + 1 Sap + 1 Timber -> 1 Field Snack (+5 Foraging XP). */
    public boolean craftFieldSnack() {
        if (countItem(objTreeSeed.objName) < 1
                || countItem(objSap.objName) < 1
                || countItem(objTimber.objName) < 1) {
            gp.ui.addMessage("Need 1 Tree Seed, 1 Sap & 1 Timber to craft Field Snack.", new Color(255, 196, 96));
            return false;
        }
        Entity snack = new objFieldSnack(gp);
        // Check backpack space (stackable onto existing Field Snack or if consuming frees a slot)
        boolean hasExistingSnack = searchItemInInventory(objFieldSnack.objName) != 999;
        boolean freesSlot = countItem(objTreeSeed.objName) == 1
                || countItem(objSap.objName) == 1
                || countItem(objTimber.objName) == 1;
        if (!hasExistingSnack && !freesSlot && inventory.size() >= maxinventorySize) {
            gp.ui.addMessage("Backpack is full! Free a slot to craft Field Snack.", new Color(255, 160, 90));
            return false;
        }
        consumeItem(objTreeSeed.objName, 1);
        consumeItem(objSap.objName, 1);
        consumeItem(objTimber.objName, 1);
        canObtainItem(snack);
        gainSkillXp(SkillSystem.FORAGING, 5);
        fieldJournal.recordSnackCraftedOrEaten();
        gp.ui.addMessage("Crafted Field Snack! (+5 Foraging XP)", new Color(255, 226, 120));
        return true;
    }

    public Rectangle getInteractHitbox() {
        Rectangle swing = getAttackHitbox();
        Rectangle body = new Rectangle((int) worldx + solidArea.x - 4, (int) worldy + solidArea.y - 4,
                solidArea.width + 8, solidArea.height + 8);
        return swing.union(body);
    }

    /** Phase 3 farm travel food: 1 Sunturnip (or Dewberry) + 1 Wild Berry -> 1 Travel Ration (+6 Farming XP). */
    public boolean craftTravelRation() {
        String cropUsed = null;
        for (Entity e : inventory) {
            if (e != null && e.name != null && (e.name.startsWith(objSunturnip.objName) || e.name.startsWith(objDewberry.objName))) {
                cropUsed = e.name;
                break;
            }
        }
        if (cropUsed == null || countItem(objWildBerry.objName) < 1) {
            gp.ui.addMessage("Need 1 Sunturnip/Dewberry & 1 Wild Berry to pack a Travel Ration.", new Color(255, 196, 96));
            return false;
        }
        boolean hasExisting = searchItemInInventory(objTravelRation.objName) != 999;
        boolean freesSlot = countItem(cropUsed) == 1 || countItem(objWildBerry.objName) == 1;
        if (!hasExisting && !freesSlot && inventory.size() >= maxinventorySize) {
            gp.ui.addMessage("Backpack is full! Free a slot to pack a Travel Ration.", new Color(255, 160, 90));
            return false;
        }
        consumeItem(cropUsed, 1);
        consumeItem(objWildBerry.objName, 1);
        canObtainItem(new objTravelRation(gp));
        gainSkillXp(SkillSystem.FARMING, 6);
        fieldJournal.recordSnackCraftedOrEaten();
        gp.ui.addMessage("Packed Travel Ration! (+6 Farming XP)", new Color(165, 250, 165));
        return true;
    }

    public boolean startAttack() {
        return startAttack(false);
    }

    public boolean startAttack(boolean charged) {
        if (attacking || dodging || attackCooldown > 0 || gp.gameState != gp.playState) {
            return false;
        }
        if ((gp.fighterCombat != null && gp.fighterCombat.isBusyInSkill())
                || (gp.rangerCombat != null && gp.rangerCombat.isBusyInSkill())
                || (gp.scholarCombat != null && gp.scholarCombat.isBusyInSkill())
                || (gp.wandererCombat != null && gp.wandererCombat.isBusyInSkill())) {
            return false;
        }
        Entity hotbarItem = getActiveHotbarItem();

        // Direct hotbar Mining Bomb placement (Cherry Bomb, Bomb, Mega Bomb)
        if (hotbarItem instanceof objectclass.objBomb && gp.bombs != null) {
            if (gp.bombs.placeBombInOverworld(this, (objectclass.objBomb) hotbarItem) != null) {
                if (hotbarItem.amount > 1) hotbarItem.amount--;
                else inventory.remove(hotbarIndex);
                attackCooldown = 14;
                return true;
            }
            return false;
        }
        // Direct hotbar Milk Pail use on Dairy Cows (2 Farming stamina on success)
        if (hotbarItem != null && hotbarItem.type == type_milkPail) {
            if (gp.ranch != null && gp.ranch.handleMilkPailUse(this)) {
                spendStamina(2, SkillSystem.FARMING);
                attackCooldown = 12;
                return true;
            }
            attackCooldown = 10;
            return false;
        }
        // Direct hotbar Fishing Rod cast charge
        if (hotbarItem != null && hotbarItem.type == type_fishingRod) {
            if (gp.fishing != null) {
                return gp.fishing.beginCharge();
            }
            return false;
        }
        // Direct hotbar Bait/Tackle attachment convenience
        if (hotbarItem != null && hotbarItem.type == type_bait) {
            if (attachBait(hotbarItem)) {
                attackCooldown = 10;
                return true;
            }
            return false;
        }
        if (hotbarItem != null && hotbarItem.type == type_tackle) {
            if (attachTackle(hotbarItem)) {
                attackCooldown = 10;
                return true;
            }
            return false;
        }
        // Direct hotbar placement of Chests, Furnaces, Preserve Jars, Sprinklers, Campfires, Scarecrows
        if (hotbarItem != null && hotbarItem.type == type_placeable) {
            if (gp.placeables != null && gp.placeables.placeFromPlayer(this, hotbarItem) != null) {
                if (hotbarItem.amount > 1) hotbarItem.amount--;
                else inventory.remove(hotbarIndex);
                attackCooldown = 10;
                return true;
            }
            return false;
        }
        // Direct hotbar seed planting
        if (hotbarItem != null && hotbarItem.type == type_seed) {
            if (gp.farmManager.plantSeed(this, hotbarItem)) {
                if (hotbarItem.amount > 1) hotbarItem.amount--;
                else inventory.remove(hotbarIndex);
                attackCooldown = 10;
                return true;
            }
            return false;
        }
        // Direct hotbar fertilizer application
        if (hotbarItem != null && hotbarItem.type == type_fertilizer) {
            if (gp.farmManager.applyFertilizer(this, hotbarItem)) {
                if (hotbarItem.amount > 1) hotbarItem.amount--;
                else inventory.remove(hotbarIndex);
                attackCooldown = 10;
                return true;
            }
            return false;
        }
        // Direct hotbar watering can use (refill = 0 stamina, watering = 2 stamina)
        if (hotbarItem instanceof objWateringCan) {
            objWateringCan can = (objWateringCan) hotbarItem;
            int res = gp.farmManager.useWateringCan(this, can, charged);
            if (res > 0) {
                triggerWaterPourAnim(can.toolTier);
                spendStamina(2, SkillSystem.FARMING);
                attackCooldown = 12;
                return true;
            }
            if (res == -1) {
                triggerWaterPourAnim(can.toolTier);
                attackCooldown = 12;
                return true;
            }
            return false;
        }
        // If a consumable food/potion is active on the hotbar, use it directly.
        if (hotbarItem != null && hotbarItem.type == type_consumable) {
            if (hotbarItem.use(this)) {
                if (hotbarItem.amount > 1) {
                    hotbarItem.amount--;
                } else {
                    inventory.remove(hotbarIndex);
                }
                attackCooldown = 10;
                return true;
            }
            return false;
        }
        if (hotbarItem != null && hotbarItem.isEquippableToolOrWeapon() && currentWeapon != hotbarItem) {
            currentWeapon = hotbarItem;
            attack = getAttack();
        }

        // Stardew rule: Melee weapons (sword) spend 0 stamina; gathering tools spend stamina.
        if (currentWeapon != null && currentWeapon.type != type_sword) {
            int skillForTool = SkillSystem.FORAGING;
            if (currentWeapon.type == type_hoe || currentWeapon.type == type_wateringCan) {
                skillForTool = SkillSystem.FARMING;
            } else if (currentWeapon.type == type_pickaxe) {
                skillForTool = SkillSystem.MINING;
            } else if (currentWeapon.type == type_fishingRod) {
                skillForTool = SkillSystem.FISHING;
            }
            spendStamina(2, skillForTool);
            if (gp.gameState != gp.playState) {
                return false;
            }
        }

        attacking = true;
        nextSwingCharged = charged;
        hoeTilledThisSwing = false;
        lifeToolVfxFiredThisSwing = false;
        spriteCounter = 0;
        swingHitTargets.clear();
        lastSwingHitCount = 0;
        lastHitDamage = 0;
        lastHitWasCounter = false;
        motionState = MotionState.ATTACK;
        if (gp.fighterCombat != null && heroClass == HeroClass.FIGHTER
                && (currentWeapon == null || currentWeapon.type == type_sword)) {
            gp.fighterCombat.guarding = false;
            gp.fighterCombat.guardTicks = 0;
            gp.fighterCombat.beginHeavyComboStep(false);
        } else if (gp.rangerCombat != null && heroClass == HeroClass.RANGER
                && (currentWeapon == null || currentWeapon.type == type_sword)) {
            gp.rangerCombat.beginBowShot(false);
        } else if (gp.scholarCombat != null && heroClass == HeroClass.SCHOLAR
                && (currentWeapon == null || currentWeapon.type == type_sword)) {
            gp.scholarCombat.beginWandCast(false);
        } else if (gp.wandererCombat != null && heroClass == HeroClass.WANDERER
                && (currentWeapon == null || currentWeapon.type == type_sword)) {
            gp.wandererCombat.beginFlurryStep(false);
        }
        gp.playSE(Sounclass.Sounds.SFX_HIT_SWING);
        return true;
    }

    public boolean startDodge() {
        if (dodging || dodgeCooldown > 0 || gp.gameState != gp.playState) {
            return false;
        }
        // Dodge can cleanly cancel an active swing's recovery/windup, guard, aim, or barrier.
        attacking = false;
        attackOffsetX = 0;
        attackOffsetY = 0;
        spriteCounter = 0;
        if (gp.fighterCombat != null) {
            gp.fighterCombat.guarding = false;
            gp.fighterCombat.guardTicks = 0;
            if (heroClass == HeroClass.FIGHTER) {
                gp.fighterCombat.vfx.spawnEffect("dash_dust", 3, 3, worldx + 24, worldy + 42, 2, true, false);
            } else if (heroClass == HeroClass.RANGER) {
                gp.fighterCombat.vfx.spawnHeroEffect("ranger", "vault_gust", 3, 3, worldx + 24, worldy + 40, 2, true, false);
            } else if (heroClass == HeroClass.SCHOLAR) {
                gp.fighterCombat.vfx.spawnHeroEffect("scholar",
                        "cast_flash_" + combat.CombatSpriteBank.scholarTierId(gp.scholarCombat.getWeaponTierIndex()),
                        3, 2, worldx + 24, worldy + 34, 2, true, false);
            } else if (heroClass == HeroClass.WANDERER) {
                gp.fighterCombat.vfx.spawnHeroEffect("wanderer", "shadow_poof", 4, 2, worldx + 24, worldy + 34, 2, true, false);
            }
        }
        if (gp.rangerCombat != null) {
            gp.rangerCombat.aiming = false;
            gp.rangerCombat.aimTicks = 0;
        }
        if (gp.scholarCombat != null) {
            gp.scholarCombat.barrierActive = false;
            gp.scholarCombat.barrierTicks = 0;
        }
        if (gp.wandererCombat != null) {
            gp.wandererCombat.veilActive = false;
            gp.wandererCombat.veilTicks = 0;
        }

        dodging = true;
        dodgeCounter = 0;
        dodgeDirection = direction;
        motionState = MotionState.WALK;
        return true;
    }

    private void updatingDodge() {
        dodgeCounter++;
        if (gp.fighterCombat != null
                && (heroClass == HeroClass.FIGHTER || heroClass == HeroClass.RANGER
                || heroClass == HeroClass.SCHOLAR || heroClass == HeroClass.WANDERER)
                && (dodgeCounter == 2 || dodgeCounter == 6)) {
            gp.fighterCombat.vfx.spawnGhost(worldx, worldy, dodgeDirection,
                    Math.floorMod(spriteNum - 1, 4), HeroSpriteRenderer.CombatPose.IDLE, false);
        }
        String savedDir = direction;
        int savedSpeed = speed;
        direction = dodgeDirection;
        speed = DODGE_SPEED;

        collision = false;
        gp.checker.checkTile(this);
        gp.checker.checKoBJECT(this, false);
        if (!collision) {
            switch (direction) {
                case "up": worldy -= speed; break;
                case "down": worldy += speed; break;
                case "left": worldx -= speed; break;
                case "right": worldx += speed; break;
                default: break;
            }
        }
        direction = savedDir;
        speed = savedSpeed;

        walkAnimation.update(STEP_SECONDS);
        spriteNum = walkAnimation.frame();

        if (dodgeCounter >= DODGE_TOTAL_TICKS) {
            dodging = false;
            dodgeCounter = 0;
            dodgeCooldown = DODGE_COOLDOWN_TICKS;
            motionState = MotionState.IDLE;
        }
    }

    public Rectangle getAttackHitbox() {
        int aw = Math.max(40, attackArea != null ? attackArea.width : 40);
        int ah = Math.max(40, attackArea != null ? attackArea.height : 40);
        int bodyLeft = (int) worldx + solidArea.x;
        int bodyTop = (int) worldy + solidArea.y;
        int bodyRight = bodyLeft + solidArea.width;
        int bodyBottom = bodyTop + solidArea.height;
        int cx = bodyLeft + solidArea.width / 2;
        int cy = bodyTop + solidArea.height / 2;

        switch (direction) {
            case "up":
                return new Rectangle(cx - aw / 2, bodyTop - ah, aw, ah);
            case "down":
                return new Rectangle(cx - aw / 2, bodyBottom, aw, ah);
            case "left":
                return new Rectangle(bodyLeft - aw, cy - ah / 2, aw, ah);
            case "right":
                return new Rectangle(bodyRight, cy - ah / 2, aw, ah);
            default:
                return new Rectangle(cx - aw / 2, bodyBottom, aw, ah);
        }
    }

    public void attacking(){
        spriteCounter++;
        motionState = MotionState.ATTACK;

        boolean fighterBlade = gp.fighterCombat != null && heroClass == HeroClass.FIGHTER
                && (currentWeapon == null || currentWeapon.type == type_sword);
        boolean rangerBow = gp.rangerCombat != null && heroClass == HeroClass.RANGER
                && (currentWeapon == null || currentWeapon.type == type_sword);
        boolean scholarWand = gp.scholarCombat != null && heroClass == HeroClass.SCHOLAR
                && (currentWeapon == null || currentWeapon.type == type_sword);
        boolean wandererBlades = gp.wandererCombat != null && heroClass == HeroClass.WANDERER
                && (currentWeapon == null || currentWeapon.type == type_sword);
        int windupEnd = fighterBlade ? gp.fighterCombat.currentSwingWindup()
                : (rangerBow ? gp.rangerCombat.currentShotWindup()
                : (scholarWand ? gp.scholarCombat.currentCastWindup()
                : (wandererBlades ? gp.wandererCombat.currentFlurryWindup() : SWING_WINDUP_TICKS)));
        int activeEnd = fighterBlade ? gp.fighterCombat.currentSwingActiveEnd()
                : ((rangerBow || scholarWand) ? (windupEnd + 4)
                : (wandererBlades ? (windupEnd + 5) : SWING_ACTIVE_END_TICKS));
        int totalTicks = fighterBlade ? gp.fighterCombat.currentSwingTotal()
                : (rangerBow ? gp.rangerCombat.currentShotTotal()
                : (scholarWand ? gp.scholarCombat.currentCastTotal()
                : (wandererBlades ? gp.wandererCombat.currentFlurryTotal() : SWING_TOTAL_TICKS)));
        int endCooldown = fighterBlade ? gp.fighterCombat.currentSwingCooldown()
                : (rangerBow ? gp.rangerCombat.currentShotCooldown()
                : (scholarWand ? gp.scholarCombat.currentCastCooldown()
                : (wandererBlades ? gp.wandererCombat.currentFlurryCooldown() : SWING_COOLDOWN_TICKS)));
        int comboStep = fighterBlade ? gp.fighterCombat.comboStep
                : (rangerBow ? gp.rangerCombat.comboStep
                : (scholarWand ? gp.scholarCombat.comboStep
                : (wandererBlades ? gp.wandererCombat.comboStep : 1)));

        // Multi-beat cadence: draw/channel/wind-up -> active cleave, arrow, orb, or twin-blade flurry -> follow-through.
        if (spriteCounter <= windupEnd) {
            spriteNum = 1;
            setAttackOffset((rangerBow || scholarWand) ? -2 : (wandererBlades ? -2 : (comboStep == 3 ? -4 : -3)));
        } else if (spriteCounter <= activeEnd) {
            spriteNum = 2;
            setAttackOffset(rangerBow ? -3 : (scholarWand ? 3 : (wandererBlades ? 7 : (comboStep == 3 ? 12 : 9))));
            if (fighterBlade) {
                gp.fighterCombat.triggerComboSlashVfx(direction, false);
            } else if (rangerBow) {
                gp.rangerCombat.triggerBowVolleyShot(direction, false);
            } else if (scholarWand) {
                gp.scholarCombat.triggerWandCastProjectile(direction, false);
            } else if (wandererBlades) {
                gp.wandererCombat.executeFlurryStrike(direction, false, false);
                if (comboStep == 3 && spriteCounter >= windupEnd + 3) {
                    gp.wandererCombat.executeFlurryStrike(direction, false, true);
                }
            } else if (!lifeToolVfxFiredThisSwing && currentWeapon != null && gp.lifeVfx != null) {
                lifeToolVfxFiredThisSwing = true;
                if (currentWeapon.type == type_hoe) {
                    gp.lifeVfx.spawnHoeSwing(direction, worldx, worldy);
                } else if (currentWeapon.type == type_pickaxe) {
                    gp.lifeVfx.spawnPickCleave(direction, worldx, worldy, false);
                } else if (currentWeapon.type == type_axe) {
                    gp.lifeVfx.spawnAxeCleave(direction, worldx, worldy);
                }
            }

            Rectangle attackBox = getAttackHitbox();
            if (fighterBlade && comboStep == 3) {
                attackBox.grow(10, 10); // Overhead Crusher has wider heavy cleave arc
            }
            if (!rangerBow && !scholarWand && !wandererBlades) {
                Entity[] mapMonsters = gp.monster[gp.currentMap];
                for (int i = 0; i < mapMonsters.length; i++) {
                    Entity m = mapMonsters[i];
                    if (m == null || !m.alive || m.dying || swingHitTargets.contains(m)) {
                        continue;
                    }
                    Rectangle mBox = new Rectangle(
                            (int) m.worldx + m.solidArea.x,
                            (int) m.worldy + m.solidArea.y,
                            m.solidArea.width,
                            m.solidArea.height
                    );
                    if (attackBox.intersects(mBox)) {
                        swingHitTargets.add(m);
                        lastSwingHitCount++;
                        damageMonster(i, m);
                    }
                }
            }
            if (gp.worldNodes != null) {
                lastSwingHitCount += gp.worldNodes.handleToolSwing(this, currentWeapon, attackBox, swingHitTargets);
            }
            if (gp.placeables != null) {
                lastSwingHitCount += gp.placeables.handleToolSwing(this, currentWeapon, attackBox, swingHitTargets);
            }
            if (gp.farmManager != null && currentWeapon != null && currentWeapon.type == type_axe
                    && lastSwingHitCount == 0) {
                if (gp.farmManager.handleGiantCropAxeSwing(this, currentWeapon, attackBox)) {
                    lastSwingHitCount++;
                }
            }
            if (!hoeTilledThisSwing && currentWeapon != null && currentWeapon.type == type_hoe
                    && lastSwingHitCount == 0 && gp.farmManager != null) {
                hoeTilledThisSwing = true;
                gp.farmManager.tillWithHoe(this, currentWeapon, nextSwingCharged);
            }
        } else if (spriteCounter <= totalTicks) {
            spriteNum = 2;
            setAttackOffset((rangerBow || scholarWand) ? 0 : (wandererBlades ? 3 : (comboStep == 3 ? 6 : 4)));
        }

        if (spriteCounter >= totalTicks) {
            spriteNum = 1;
            spriteCounter = 0;
            attacking = false;
            attackCooldown = endCooldown;
            attackOffsetX = 0;
            attackOffsetY = 0;
            motionState = MotionState.IDLE;
            if (fighterBlade) {
                gp.fighterCombat.onComboSwingFinished();
            } else if (rangerBow) {
                gp.rangerCombat.onBowShotFinished();
            } else if (scholarWand) {
                gp.scholarCombat.onWandCastFinished();
            } else if (wandererBlades) {
                gp.wandererCombat.onFlurryStepFinished();
            }
        }
    }

    public void damageMonster(int index, Entity monster) {
        if (monster == null || !monster.alive || monster.dying) {
            return;
        }
        boolean fighterBlade = gp.fighterCombat != null && heroClass == HeroClass.FIGHTER
                && (currentWeapon == null || currentWeapon.type == type_sword);
        double comboMult = fighterBlade ? gp.fighterCombat.currentComboDamageMultiplier() : 1.0;
        int rawBase = Math.max(1, attack - monster.defense);
        int baseDamage = (comboMult == 1.0) ? rawBase : Math.max(rawBase + 1, (int) Math.round(rawBase * comboMult));
        boolean counter = monster.isVulnerableToCounter();
        int damage = counter
                ? Math.max(baseDamage + 2, (int) Math.ceil(baseDamage * 1.5))
                : baseDamage;

        lastHitDamage = damage;
        lastHitWasCounter = counter;

        monster.life = Math.max(0, monster.life - damage);
        monster.hpBarOn = true;
        monster.invincible = true;
        monster.invinciblecount = 0;
        monster.onCombatHit(damage, counter, direction);

        if (fighterBlade) {
            int step = gp.fighterCombat.comboStep;
            int furyGain = (step == 3) ? 16 : (step == 2 ? 10 : 8);
            gp.fighterCombat.addFury(furyGain);
            String tierId = combat.CombatSpriteBank.tierId(gp.fighterCombat.getWeaponTierIndex());
            gp.fighterCombat.vfx.spawnEffect("hit_spark_" + tierId, 3, 2,
                    monster.worldx + 24, monster.worldy + 24, 2, false, false);
            gp.fighterCombat.vfx.triggerShake(step == 3 ? 5 : 3, step == 3 ? 4 : 2);
            if (step == 3 && monster.type != monster.type_boss) {
                monster.stunTicks = Math.max(monster.stunTicks, 28);
            }
            String pop = counter ? ("COUNTER! -" + damage)
                    : (step == 3 ? ("CRUSH! -" + damage) : ("-" + damage));
            Color popCol = counter ? new Color(255, 224, 86)
                    : (step == 3 ? new Color(255, 192, 92) : Color.WHITE);
            gp.fighterCombat.vfx.spawnText(monster.worldx + 24, monster.worldy + 2, pop, popCol, counter || step == 3, false);
        }

        if (counter) {
            gp.ui.addMessage("COUNTER! -" + damage, new Color(255, 215, 64));
        } else {
            gp.ui.addMessage(monster.name + " -" + damage, Color.WHITE);
        }

        if (monster.life <= 0) {
            handleMonsterDefeat(monster);
        }
    }

    /** Applies a Fighter combat skill / Crescent Wave hit cleanly to an Overworld monster. */
    public int damageMonsterSkill(int index, Entity monster, int rawAttackPower, String hitDir,
                                  boolean allowCounter, int stunTicks) {
        if (monster == null || !monster.alive || monster.dying) {
            return 0;
        }
        int baseDamage = Math.max(1, rawAttackPower - monster.defense);
        boolean counter = allowCounter && monster.isVulnerableToCounter();
        int damage = counter
                ? Math.max(baseDamage + 2, (int) Math.ceil(baseDamage * 1.5))
                : baseDamage;

        lastHitDamage = damage;
        lastHitWasCounter = counter;

        monster.life = Math.max(0, monster.life - damage);
        monster.hpBarOn = true;
        monster.invincible = true;
        monster.invinciblecount = 0;
        monster.onCombatHit(damage, counter || stunTicks > 0, hitDir != null ? hitDir : direction);
        if (stunTicks > 0 && monster.type != monster.type_boss) {
            monster.stunTicks = Math.max(monster.stunTicks, stunTicks);
        }
        gp.ui.addMessage(monster.name + " -" + damage, counter ? new Color(255, 215, 64) : Color.WHITE);
        if (monster.life <= 0) {
            handleMonsterDefeat(monster);
        }
        return damage;
    }

    private void handleMonsterDefeat(Entity monster) {
        if (monster.dying) {
            return;
        }
        monster.life = 0;
        monster.dying = true;
        monster.dyingCounter = 0;
        monster.motionState = MotionState.DEATH;

        if (!monster.deathCounted) {
            monster.deathCounted = true;
            gp.ui.monsterDefeatedCounter++;
            gp.ui.addMessage("Defeated " + monster.name + "!", new Color(180, 255, 180));

            for (Quest quest : activeQuests) {
                int prevState = quest.getState();
                quest.addMonsterDefeat(monster.type);
                if (prevState != Quest.COMPLETED && quest.getState() == Quest.COMPLETED) {
                    gp.ui.addMessage("Quest completed: " + quest.getName(), Color.GREEN);
                }
            }

            if (monster.exp > 0) {
                gainExperience(monster.exp);
                gainSkillXp(SkillSystem.COMBAT, Math.max(5, monster.exp * 3));
            }
            monster.checkDrop();
            onEnemySlain(monster, null, false);
        }
    }

    public boolean receiveCombatDamage(Entity attacker, int rawDamage, String knockDir) {
        if (invincible || isDodgeInvincible() || life <= 0 || gp.gameState != gp.playState) {
            return false;
        }
        if (gp.fighterCombat != null) {
            combat.FighterCombatSystem.GuardOutcome outcome =
                    gp.fighterCombat.evaluateIncomingHit(attacker, rawDamage, knockDir, false);
            if (outcome == combat.FighterCombatSystem.GuardOutcome.PARRIED) {
                return false;
            }
            if (outcome == combat.FighterCombatSystem.GuardOutcome.BLOCKED) {
                return true;
            }
        }
        if (gp.scholarCombat != null) {
            combat.ScholarCombatSystem.BarrierOutcome sOutcome =
                    gp.scholarCombat.evaluateIncomingHit(attacker, rawDamage, knockDir, false);
            if (sOutcome == combat.ScholarCombatSystem.BarrierOutcome.REFLECTED) {
                return false;
            }
            if (sOutcome == combat.ScholarCombatSystem.BarrierOutcome.WARDED) {
                return true;
            }
        }
        if (gp.wandererCombat != null) {
            combat.WandererCombatSystem.VeilEvaluation ve =
                    gp.wandererCombat.evaluateIncomingHit(attacker, rawDamage, false);
            if (ve.riposted) {
                return false;
            }
            if (ve.evaded) {
                life = Math.max(0, life - ve.finalDamage);
                invincible = true;
                invinciblecount = 16;
                return true;
            }
        }
        int damage = Math.max(1, rawDamage - (defense / 2));
        life = Math.max(0, life - damage);
        invincible = true;
        invinciblecount = 0;
        motionState = MotionState.HURT;
        boolean hasPoise = gp.fighterCombat != null && gp.fighterCombat.isSovereignAuraActive();
        if (knockDir != null && !hasPoise) {
            applyKnockback(knockDir, 4, 6);
        }
        gp.playSE(Sounclass.Sounds.SFX_DAMAGE);
        gp.ui.addMessage("-" + damage + " HP", new Color(255, 96, 96));
        return true;
    }

    private void setAttackOffset(int value) {
        attackOffsetX = 0;
        attackOffsetY = 0;
        switch (direction) {
            case "up": attackOffsetY = -value; break;
            case "down": attackOffsetY = value; break;
            case "left": attackOffsetX = -value; break;
            case "right": attackOffsetX = value; break;
            default: break;
        }
    }

    public void checkLevelUp(){
        if(exp >= nextlvlexp){
            level++;
            nextlvlexp = nextlvlexp * 2;
            int oldMaxLife = maxLife;
            maxLife += 2;
            life = maxLife;
            strength++;
            dexterity++;
            attack = getAttack();
            defense = getDefense();
            gp.playSE(14);
            gp.gameState = gp.dialoguestate;
            gp.ui.currentdialogue = "You are level " + level + " now!\n" + "You became stronger!";
            
        }
    }
    public void gainExperience(int baseExp) {
        int gainedExp = baseExp * expMultiplier;
        exp += gainedExp;
        gp.ui.addMessage("Gained " + gainedExp + " EXP!" + (expMultiplier > 1 ? " (×" + expMultiplier + " bonus)" : "") , Color.WHITE);
        checkLevelUp();
    }
    public void contactMonster(int i) {
        if (i != 999) {
            Entity m = gp.monster[gp.currentMap][i];
            if (m != null && m.alive && !m.dying) {
                receiveCombatDamage(m, Math.max(1, m.attack), getOppositeDirection());
            }
        }
    }
    
    public void interactNPC(int i){
        if(gp.keyH.enterPressed == true){
            if(i != 999){
                attackCancel = true;
                gp.gameState = gp.dialoguestate;
                gp.npc[gp.currentMap][i].speak();
            }
        }
    }
    
    public void faceEntity(Entity target) {
        double dx = target.worldx - this.worldx;
        double dy = target.worldy - this.worldy;

        if (Math.abs(dx) > Math.abs(dy)) {
            direction = dx > 0 ? "right" : "left";
            target.direction = dx > 0 ? "left" : "right";
        } else {
            direction = dy > 0 ? "down" : "up";
            target.direction = dy > 0 ? "up" : "down";
        }
    }
    
    public String getOppositeDirection() {
        switch(direction) {
            case "up": return "down";
            case "down": return "up";
            case "left": return "right";
            case "right": return "left";
        }
        return "down";
    }
    
    public void pickobject(int i) {
        if (i != 999) {
            // Update quest progress for item collection
            for (Quest quest : activeQuests) {
                // Check if this is the item we need for a quest
                if (quest.getState() == Quest.IN_PROGRESS && quest.getItemToCollect() == gp.obj[gp.currentMap][i].type) {
                    quest.addItemCollection(gp.obj[gp.currentMap][i].type);

                    // If the quest is now completed, notify the player
                    if (quest.getState() == Quest.COMPLETED) {
                        gp.ui.addMessage("Quest completed: " + quest.getName() , Color.GREEN);
                    }
                }
            }

            // Handle coin pickups directly
            if (gp.obj[gp.currentMap][i].name.equals(objCoinBronze.objName)) {
                gp.obj[gp.currentMap][i].use(this);
                gp.obj[gp.currentMap][i] = null;
            }
            // Handle obstacle interactions
            else if (gp.obj[gp.currentMap][i].type == type_obstacle) {
                if (keyH.enterPressed == true) {
                    gp.obj[gp.currentMap][i].interact();
                }
            }
            // Handle other items (add to inventory; preserve item on ground if backpack is full)
            else {
                Entity groundItem = gp.obj[gp.currentMap][i];
                if (canObtainItem(groundItem)) {
                    gp.music.pause();
                    gp.playSE(14);
                    new java.util.Timer().schedule(new java.util.TimerTask() {
                        @Override
                        public void run() {
                            gp.music.resume();
                        }
                    }, 3000);
                    String qtySuffix = (groundItem.stackable && groundItem.amount > 1)
                            ? " x" + groundItem.amount : "";
                    gp.ui.addMessage("Got " + groundItem.name + qtySuffix + "!", Color.WHITE);
                    gp.obj[gp.currentMap][i] = null;
                } else if (fullBagMessageCooldown == 0) {
                    gp.ui.addMessage("Backpack is full! " + groundItem.name + " stays on the ground.", new Color(255, 175, 92));
                    fullBagMessageCooldown = 45;
                }
            }
        }
    }
    //MODIFIED 5-10-2025(WARREN)
    public void selectItem() {
    int itemIndex = gp.ui.getItemIndexonSlot(gp.ui.playerSlotCol, gp.ui.playerSlotRow);
    if (itemIndex < inventory.size()) {
        Entity selectedItem = inventory.get(itemIndex);
        if (selectedItem.isEquippableToolOrWeapon()) {
            currentWeapon = selectedItem;
            attack = getAttack();
            if (itemIndex < HOTBAR_SIZE) {
                hotbarIndex = itemIndex;
            }
            refreshHeroSprites();
        }
        if (selectedItem.type == type_shield) {
            if (selectedItem.heroClassId != null && !selectedItem.heroClassId.isBlank()
                    && !heroClass.name().equalsIgnoreCase(selectedItem.heroClassId)) {
                if (gp.ui != null) {
                    gp.ui.addMessage("Only " + HeroClass.fromId(selectedItem.heroClassId).displayName
                            + " can equip " + selectedItem.name + ".", new Color(255, 178, 108));
                }
            } else {
                currentShield = selectedItem;
                defense = getDefense();
                refreshHeroSprites();
            }
        }
        if (selectedItem.type == type_armor) {
            equipArmor(selectedItem);
        }
        if (selectedItem.type == type_headgear) {
            equipHeadgear(selectedItem);
        }
        if (selectedItem.type == type_ring) {
            equipRing(selectedItem);
        }
        if (selectedItem.type == type_bait) {
            attachBait(selectedItem);
            return;
        }
        if (selectedItem.type == type_tackle) {
            attachTackle(selectedItem);
            return;
        }
        if (selectedItem.type == type_light) {
            if (currentLight == selectedItem) {
                currentLight = null;
                System.out.println("Lantern unequipped.");
            } else {
                currentLight = selectedItem;
                System.out.println("Lantern equipped: " + selectedItem.name);
            }
            lightUpdated = true;
            System.out.println("Light updated flag set.");
        }
        if (selectedItem.type == type_consumable) {
            gp.ui.previousGameState = gp.gameState;
            if (selectedItem.use(this)) {
                if (selectedItem.amount > 1) {
                    selectedItem.amount--;
                } else {
                    inventory.remove(itemIndex);
                }
            }
        }
    }
}

    public int searchItemInInventory(String itemName){
        int itemIndex = 999;
        for(int i = 0; i < inventory.size(); i++){
            if(inventory.get(i).name.equals(itemName)){
                itemIndex = i;
                break;
            }
        }
        return itemIndex;
    }
    //hehehehehe
    public boolean canObtainItem(Entity item) {
        boolean canObtain = false;
        Entity newItem;

        if (item.name.equals(objCoinBronze.objName)) {
            newItem = new objCoinBronze(gp, item.value);
        } else {
            newItem = gp.eGenerator.getObject(item.name);
        }

        if (newItem == null) {
            return false;
        }
        int incomingAmount = item.stackable ? Math.max(1, item.amount) : 1;
        newItem.amount = incomingAmount;

        if (newItem.stackable) {
            int index = searchItemInInventory(newItem.name);
            if (index != 999) {

                if (newItem instanceof objCoinBronze && inventory.get(index) instanceof objCoinBronze) {
                    if (((objCoinBronze) newItem).value == ((objCoinBronze) inventory.get(index)).value) {
                        inventory.get(index).amount += incomingAmount;
                        canObtain = true;
                    } else {

                        if (inventory.size() < maxinventorySize) {
                            inventory.add(newItem);
                            canObtain = true;
                        }
                    }
                } else {

                    inventory.get(index).amount += incomingAmount;
                    canObtain = true;
                }
            } else {

                if (inventory.size() < maxinventorySize) {
                    inventory.add(newItem);
                    canObtain = true;
                }
            }
        } else {

            if (inventory.size() < maxinventorySize) {
                inventory.add(newItem);
                canObtain = true;
            }
        }
        return canObtain;
    }
    
  //MODIFIED 5-12-2025(WARREN)
    @Override
    public void draw(Graphics2D g2) {
        BufferedImage image = null;
        double tempscreenX, tempscreenY;

        // Determine screen coordinates based on camera state
        if (gp.cameraFollowingPlayer || gp.cameraFocusTarget == null) {
            tempscreenX = screenX + shakeOffsetX;
            tempscreenY = screenY + shakeOffsetY;
        } else if (gp.cameraFocusTarget == this) {
            tempscreenX = gp.screenWidth / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetX;
            tempscreenY = gp.screenHeight / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetY;
        } else {
            tempscreenX = worldx - gp.cameraFocusTarget.worldx + gp.screenWidth / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetX;
            tempscreenY = worldy - gp.cameraFocusTarget.worldy + gp.screenHeight / 2.0 - gp.PlayerTileSize / 2.0 + shakeOffsetY;
        }

        tempscreenX += attackOffsetX;
        tempscreenY += attackOffsetY;

        if (!drawing) {
            return;
        }

        int drawX = (int) Math.round(tempscreenX) + (gp.fighterCombat != null ? gp.fighterCombat.vfx.screenShakeX : 0);
        int drawY = (int) Math.round(tempscreenY) + (gp.fighterCombat != null ? gp.fighterCombat.vfx.screenShakeY : 0);

        if (sleepingOverrideImage != null) {
            drawShadow(g2, drawX, drawY, sleepingOverrideImage.getWidth(), sleepingOverrideImage.getHeight());
            g2.drawImage(sleepingOverrideImage, drawX, drawY, null);
            return;
        }

        int tilePx = gp.PlayerTileSize;
        drawShadow(g2, drawX, drawY, tilePx, tilePx);
        int liftY = gp.fighterCombat != null ? gp.fighterCombat.getVerticalLiftPx(false) : 0;
        int spriteY = drawY + liftY;

        if (gp.fighterCombat != null && gp.fighterCombat.isSovereignAuraActive()) {
            int af = 1 + (int) ((gp.frameCount / 5) % 4);
            BufferedImage aura = combat.CombatSpriteBank.loadVfx("sovereign_aura_" + af);
            combat.CombatSpriteBank.drawCenteredNearest(g2, aura, drawX + tilePx / 2, spriteY + tilePx / 2, 2);
        }
        if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive() && gp.rangerCombat.isEagleEyeActive()) {
            int af = 1 + (int) ((gp.frameCount / 5) % 4);
            BufferedImage aura = combat.CombatSpriteBank.loadRangerVfx("eagle_aura_" + af);
            combat.CombatSpriteBank.drawCenteredNearest(g2, aura, drawX + tilePx / 2, spriteY + tilePx / 2, 2);
        }
        if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive() && gp.scholarCombat.isAstralAuraActive()) {
            int af = 1 + (int) ((gp.frameCount / 5) % 4);
            BufferedImage aura = combat.CombatSpriteBank.loadScholarVfx("astral_aura_" + af);
            combat.CombatSpriteBank.drawCenteredNearest(g2, aura, drawX + tilePx / 2, spriteY + tilePx / 2, 2);
        }
        if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive() && gp.wandererCombat.isEclipseActive()) {
            int af = 1 + (int) ((gp.frameCount / 5) % 4);
            BufferedImage aura = combat.CombatSpriteBank.loadWandererVfx("eclipse_aura_" + af);
            combat.CombatSpriteBank.drawCenteredNearest(g2, aura, drawX + tilePx / 2, spriteY + tilePx / 2 + 8, 2);
        }

        if (invincible) {
            changeAlpha(g2, 0.45f);
        } else if (isDodgeInvincible()) {
            changeAlpha(g2, 0.55f);
        } else if (gp.wandererCombat != null && gp.wandererCombat.isStealthed()) {
            changeAlpha(g2, 0.55f);
        }

        boolean fighterCombatActive = gp.fighterCombat != null && heroClass == HeroClass.FIGHTER;
        boolean rangerCombatActive = gp.rangerCombat != null && heroClass == HeroClass.RANGER;
        boolean scholarCombatActive = gp.scholarCombat != null && heroClass == HeroClass.SCHOLAR;
        boolean wandererCombatActive = gp.wandererCombat != null && heroClass == HeroClass.WANDERER;
        HeroSpriteRenderer.CombatPose pose;
        if (fighterCombatActive) {
            pose = gp.fighterCombat.getActiveCombatPose(false);
        } else if (rangerCombatActive) {
            pose = gp.rangerCombat.getActiveCombatPose(false);
        } else if (scholarCombatActive) {
            pose = gp.scholarCombat.getActiveCombatPose(false);
        } else if (wandererCombatActive) {
            pose = gp.wandererCombat.getActiveCombatPose(false);
        } else {
            boolean showAttackPose = attacking && spriteCounter >= SWING_WINDUP_TICKS
                    && spriteCounter <= SWING_ACTIVE_END_TICKS + 4;
            pose = showAttackPose ? HeroSpriteRenderer.CombatPose.STRIKE : HeroSpriteRenderer.CombatPose.IDLE;
        }
        int frameIdx = (pose != HeroSpriteRenderer.CombatPose.IDLE) ? 1 : Math.floorMod(spriteNum - 1, 4);
        drawLayeredHeroAt(g2, drawX, spriteY, direction, frameIdx, pose);

        if (fighterCombatActive && gp.fighterCombat.isGuarding()) {
            int wf = 1 + (int) ((gp.frameCount / 8) % 2);
            BufferedImage ward = combat.CombatSpriteBank.loadVfx("guard_ward_" + wf);
            combat.CombatSpriteBank.drawCenteredNearest(g2, ward, drawX + tilePx / 2, spriteY + tilePx / 2, 2);
        }
        if (rangerCombatActive && gp.rangerCombat.isAiming()) {
            BufferedImage ring = combat.CombatSpriteBank.loadRangerVfx("aim_ring_" + gp.rangerCombat.getAimRingFrame());
            combat.CombatSpriteBank.drawCenteredNearest(g2, ring, drawX + tilePx / 2, spriteY + tilePx / 2, 2);
        }
        if (scholarCombatActive && gp.scholarCombat.isBarrierActive()) {
            int wf = 1 + (int) ((gp.frameCount / 8) % 2);
            BufferedImage ward = combat.CombatSpriteBank.loadScholarVfx("barrier_ward_" + wf);
            combat.CombatSpriteBank.drawCenteredNearest(g2, ward, drawX + tilePx / 2, spriteY + tilePx / 2, 2);
        }
        if (wandererCombatActive && gp.wandererCombat.isVeilActive()) {
            int wf = 1 + (int) ((gp.frameCount / 7) % 2);
            BufferedImage veil = combat.CombatSpriteBank.loadWandererVfx("shadow_veil_" + wf);
            combat.CombatSpriteBank.drawCenteredNearest(g2, veil, drawX + tilePx / 2, spriteY + tilePx / 2, 2);
        } else if (wandererCombatActive && gp.wandererCombat.isStealthed()) {
            int sf = 1 + (int) ((gp.frameCount / 8) % 2);
            BufferedImage sh = combat.CombatSpriteBank.loadWandererVfx("stealth_shimmer_" + sf);
            combat.CombatSpriteBank.drawCenteredNearest(g2, sh, drawX + tilePx / 2, spriteY + tilePx / 2, 2);
        }

        boolean usingFighterBlade = fighterCombatActive && (currentWeapon == null || currentWeapon.type == type_sword);
        boolean usingRangerBow = rangerCombatActive && (currentWeapon == null || currentWeapon.type == type_sword);
        boolean usingScholarWand = scholarCombatActive && (currentWeapon == null || currentWeapon.type == type_sword);
        boolean usingWandererBlades = wandererCombatActive && (currentWeapon == null || currentWeapon.type == type_sword);
        boolean usingLifeTool = getActiveToolKind(false) != HeroSpriteRenderer.ToolKind.NONE;
        if (!usingFighterBlade && !usingRangerBow && !usingScholarWand && !usingWandererBlades && !usingLifeTool
                && attacking && spriteCounter >= SWING_WINDUP_TICKS && spriteCounter <= SWING_ACTIVE_END_TICKS) {
            drawAttackEffect(g2, drawX, spriteY, tilePx, tilePx);
        }
        changeAlpha(g2, 1f);
    }

    public void triggerWaterPourAnim(int tier) {
        lifeToolAnimKind = HeroSpriteRenderer.ToolKind.WATERING_CAN;
        lifeToolAnimTier = Math.max(0, Math.min(3, tier));
        lifeToolAnimPose = HeroSpriteRenderer.ToolPose.POUR;
        lifeToolAnimTicks = 16;
    }

    /** Resolves which in-hand life-skill tool (if any) is currently equipped or animating. */
    public HeroSpriteRenderer.ToolKind getActiveToolKind(boolean inMine) {
        if (!inMine && gp.gameState == gp.fishingState && gp.fishing != null && gp.fishing.isActive()) {
            return HeroSpriteRenderer.ToolKind.FISHING_ROD;
        }
        if (!inMine && lifeToolAnimTicks > 0 && lifeToolAnimKind != HeroSpriteRenderer.ToolKind.NONE) {
            return lifeToolAnimKind;
        }
        Entity held = getActiveHotbarItem();
        Entity tool = (held != null && held.isEquippableToolOrWeapon()) ? held : currentWeapon;
        if (tool == null || tool.type == type_sword) {
            return HeroSpriteRenderer.ToolKind.NONE;
        }
        if (tool.type == type_hoe) return HeroSpriteRenderer.ToolKind.HOE;
        if (tool.type == type_wateringCan) return HeroSpriteRenderer.ToolKind.WATERING_CAN;
        if (tool.type == type_pickaxe) return HeroSpriteRenderer.ToolKind.PICKAXE;
        if (tool.type == type_axe) return HeroSpriteRenderer.ToolKind.AXE;
        if (tool.type == type_fishingRod) return HeroSpriteRenderer.ToolKind.FISHING_ROD;
        return HeroSpriteRenderer.ToolKind.NONE;
    }

    public int getActiveToolTier(boolean inMine) {
        if (!inMine && lifeToolAnimTicks > 0 && lifeToolAnimKind != HeroSpriteRenderer.ToolKind.NONE) {
            return lifeToolAnimTier;
        }
        Entity held = getActiveHotbarItem();
        Entity tool = (held != null && held.isEquippableToolOrWeapon()) ? held : currentWeapon;
        return tool != null ? Math.max(0, Math.min(3, tool.toolTier)) : 0;
    }

    /** Resolves the live animation pose for the currently held life-skill tool. */
    public HeroSpriteRenderer.ToolPose getActiveToolPose(boolean inMine) {
        HeroSpriteRenderer.ToolKind kind = getActiveToolKind(inMine);
        if (kind == HeroSpriteRenderer.ToolKind.NONE) {
            return HeroSpriteRenderer.ToolPose.IDLE;
        }
        if (!inMine && kind == HeroSpriteRenderer.ToolKind.FISHING_ROD
                && gp.gameState == gp.fishingState && gp.fishing != null) {
            switch (gp.fishing.phase) {
                case CHARGING:
                    return HeroSpriteRenderer.ToolPose.CHARGE;
                case WAITING_BITE:
                    if (gp.fishing.castFlightTicks > fishing.FishingSystem.CAST_FLIGHT_TOTAL - 4) {
                        return HeroSpriteRenderer.ToolPose.TUG; // Forward cast whip follow-through!
                    }
                    return HeroSpriteRenderer.ToolPose.WAIT;
                case NIBBLE_ALERT:
                    return HeroSpriteRenderer.ToolPose.TUG;
                case REELING:
                    if (gp.fishing.reelHeld) {
                        return ((gp.fishing.reelAnimTicks / 6) % 2 == 0)
                                ? HeroSpriteRenderer.ToolPose.REEL_HI
                                : HeroSpriteRenderer.ToolPose.REEL_LO;
                    }
                    return HeroSpriteRenderer.ToolPose.REEL_LO;
                default:
                    return HeroSpriteRenderer.ToolPose.IDLE;
            }
        }
        if (!inMine && lifeToolAnimTicks > 0 && lifeToolAnimKind == kind) {
            return lifeToolAnimPose;
        }
        if (inMine && gp.mine != null && gp.mine.swingTicks > 0) {
            int elapsed = Math.max(0, gp.mine.swingTotalTicks - gp.mine.swingTicks);
            if (elapsed < 4) return HeroSpriteRenderer.ToolPose.WINDUP;
            if (elapsed < 10) return HeroSpriteRenderer.ToolPose.STRIKE;
            return HeroSpriteRenderer.ToolPose.FOLLOW;
        }
        if (!inMine && attacking) {
            if (spriteCounter <= SWING_WINDUP_TICKS) return HeroSpriteRenderer.ToolPose.WINDUP;
            if (spriteCounter <= SWING_ACTIVE_END_TICKS) return HeroSpriteRenderer.ToolPose.STRIKE;
            return HeroSpriteRenderer.ToolPose.FOLLOW;
        }
        return HeroSpriteRenderer.ToolPose.IDLE;
    }

    /** Draws this player's live 5-layer hero sprite aligned inside a PlayerTileSize tile box. */
    public void drawLayeredHeroAt(Graphics2D g2, int drawX, int drawY, String dir, int frameIdx, boolean isAttackPose) {
        drawLayeredHeroAt(g2, drawX, drawY, dir, frameIdx,
                isAttackPose ? HeroSpriteRenderer.CombatPose.STRIKE : HeroSpriteRenderer.CombatPose.IDLE, false);
    }

    public void drawLayeredHeroAt(Graphics2D g2, int drawX, int drawY, String dir, int frameIdx,
                                  HeroSpriteRenderer.CombatPose pose) {
        drawLayeredHeroAt(g2, drawX, drawY, dir, frameIdx, pose, false);
    }

    public void drawLayeredHeroAt(Graphics2D g2, int drawX, int drawY, String dir, int frameIdx,
                                  HeroSpriteRenderer.CombatPose pose, boolean inMine) {
        int scale = Math.max(1, gp.PlayerTileSize / HeroSpriteRenderer.NATIVE_SIZE);
        int centeredX = drawX + (gp.PlayerTileSize - HeroSpriteRenderer.NATIVE_SIZE * scale) / 2;
        int centeredY = drawY + (gp.PlayerTileSize - HeroSpriteRenderer.NATIVE_SIZE * scale) / 2;
        HeroSpriteRenderer.ToolKind toolKind = getActiveToolKind(inMine);
        int toolTier = getActiveToolTier(inMine);
        HeroSpriteRenderer.ToolPose toolPose = getActiveToolPose(inMine);
        String weaponLayer = (toolKind != HeroSpriteRenderer.ToolKind.NONE) ? null : getActiveWeaponLayer();
        HeroSpriteRenderer.drawHero(
                g2,
                heroClass != null ? heroClass : HeroClass.FIGHTER,
                dir,
                frameIdx,
                getActiveArmorLayer(),
                getActiveHeadLayer(),
                weaponLayer,
                getActiveShieldLayer(),
                pose,
                toolKind,
                toolTier,
                toolPose,
                centeredX,
                centeredY,
                scale
        );
    }
}