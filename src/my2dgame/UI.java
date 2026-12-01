package my2dgame;
import Questions.QnASystem;
import Questions.Question;
import entity.Entity;
import entity.HeroClass;
import entity.HeroSpriteRenderer;
import entity.Quest;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import objectclass.objCoinBronze;
import objectclass.objheart;
import objectclass.objkey;
import ui.UIChrome;
import ui.UIFont;
import ui.UIMotion;
import ui.UITheme;
import ui.UIThemeMap;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import monster.Boss_Forest;
import objectclass.objBluePotion;
import objectclass.objOrangePotion;
import objectclass.objPurplePotion;

public class UI {
    Gamepanel gp;
    Font arial_40, arial_80;
    ImageIcon animatedgif1, animatedgif2,animatedgif3,animatedgif4,animatedgif5,animatedgif6,animatedgif7, animatedacc, playerCharacter;
    ImageIcon forintro;
    private ImageIcon scaledAnimatedGif2, scaledAnimatedGif3, scaledAnimatedGif4, scaledAnimatedGif5, scaledAnimatedGif6, scaledAnimatedGif7;
    public BufferedImage backgroundImage, keyImage, coin;
    public BufferedImage fighterCroped, girlCroped, richkidCroped,blackCroped,schoolgirlCroped,redheadCroped;
    public BufferedImage upKey, downKey, rightKey, leftKey, wKey,aKey, sKey, dKey, qKey, cKey, escKey,enterKey;
    public BufferedImage avatar;
    public BufferedImage forestDialogueBox;
    Graphics2D g2;
    public UITheme currentTheme = UIThemeMap.forMap(7);
    public Font marumonica, Knight;
    public String chosen;
    ArrayList<String> message = new ArrayList<>();
    ArrayList<Integer> messagecount = new ArrayList<>();
    BufferedImage healthImage, healthImage2, healthImage3, healthImage4, healthImage5, healthImage6, healthImage7;
    
    public String currentdialogue = "";   
    public int commandNum, exitNum, typeNum, passtypeNum, logtypeNum, logpasstypeNum, saveNum ,optionNum, subState  = 0;
    public int titleScreenState = 0;
    //timer
    double playtime;
    DecimalFormat df = new DecimalFormat("#0.00");
    public boolean timingActive = false;
    //
    public int CreationState = 5;
    public int LoadState = 6;
    public int logstate = 0;
    public int slotCol,slotRow = 0;
    public int playerSlotCol = 0;
    public int playerSlotRow = 0;
    public int npcSlotCol = 0;
    public int npcSlotRow = 0;
    public int substate = 0;
    public String savedText = "";
    public String passText = "";
    public String username = "";
    public String password = "";
    public String logText = "";
    public String logpassText = "";
    public String characterDesc[] = new String[20];
    public String warningMessage = "";
    public String confirmMessage = " ";
    public String pendingUserCharacter = " ";
    public boolean save, exit, found, afteruser, gameFinished,leaderBoards,dungeonFinished, messageon,fade,fadeIn = false;
    public boolean movingUP = false;
    public int limit = 3;
    public int warningTimer,fadecounter,confirmCount,notconfirmCount = 0;
    public int start = 144;
    public int finish = 288;
    int start1 = 240, start2 = 480, start3 = 372, start4 = 528;
    int direction, speed = 1;
    public float alpha = 0.0f;        
    public float fadeSpeed = 0.05f; 
    public int targetState = -1;
    public Entity currentQnAMonster;
    public String currentQuestion = "" , userName = "";
    public String[] currentChoices = new String[3];
    public int correctAnswerIndex = 0;
    public int selectedAnswerIndex = 0;
    private QnASystem currentQnASystem;
    private String lastSavedConfig;
    int counter;
    public Entity npc;
   
    public boolean showQuestLog = false;
    public int journalTab = 0; // 0 = Quests, 1 = Skills, 2 = Field Notes
    // Phase 4 Crafting & Cooking menu + Storage Chest state
    public int craftingTab = 0; // 0 = Crafting, 1 = Cooking
    public int craftingCursor = 0;
    public world.StorageChestNode activeChest = null;
    public int chestFocusPanel = 1; // 0 = Chest (24), 1 = Backpack (20)
    public int chestSlotCol = 0;
    public int chestSlotRow = 0;
    // Phase 6 Blacksmith Forge state
    public int blacksmithTab = 0; // 0 = Tool Upgrades, 1 = Crack Geodes, 2 = Hero Gear
    public int blacksmithCursor = 0;

    public void openBlacksmith(int tab) {
        blacksmithTab = (tab >= 0 && tab <= 2) ? tab : 0;
        blacksmithCursor = 0;
        gp.gameState = gp.blacksmithState;
    }

    // Phase 7 Island Restoration Hall & Optional Noticeboard state
    public int restorationWingIdx = 0;
    public int restorationSlotCursor = 0;
    public int noticeboardTab = 0; // 0 = Weekly Special Orders, 1 = Optional Quiz Challenges
    public int noticeboardCursor = 0;
    public int guildTab = 0; // 0 = Monster Slayer Goals, 1 = Guild Shop
    public int guildCursor = 0;
    public int ranchShopTab = 0; // 0 = Seeds & Farm, 1 = Ranch & Pet
    public int ranchShopCursor = 0;
    public int tackleShopCursor = 0;
    public int professionChoiceCursor = 0;
    public int inventorySwapSlot = -1;
    private BufferedImage mineDarknessBuffer = null;

    public void openGuildScreen(int tab) {
        guildTab = (tab == 1) ? 1 : 0;
        guildCursor = 0;
        gp.gameState = gp.guildState;
    }

    public void openRanchShop(int tab) {
        ranchShopTab = (tab == 1) ? 1 : 0;
        ranchShopCursor = 0;
        gp.gameState = gp.ranchShopState;
    }

    public void openTackleShop() {
        tackleShopCursor = 0;
        gp.gameState = gp.tackleShopState;
    }

    public boolean openProfessionPicker() {
        if (gp.professions != null && gp.professions.hasPendingChoice(gp.player)) {
            professionChoiceCursor = 0;
            showQuestLog = false;
            gp.gameState = gp.professionState;
            gp.playSE(Sounclass.Sounds.SFX_SELECT);
            return true;
        }
        addMessage("No pending Skill Profession choices right now.", new Color(216, 220, 232));
        return false;
    }

    public boolean confirmProfessionChoice() {
        systems.ProfessionSystem.PendingChoice pc = gp.professions != null
                ? gp.professions.getNextPendingChoice(gp.player) : null;
        if (pc == null) {
            gp.gameState = gp.playState;
            return false;
        }
        String chosenId = (professionChoiceCursor == 0) ? pc.left.id : pc.right.id;
        boolean ok = gp.professions.chooseProfession(gp.player, pc.skillId, pc.level, chosenId);
        if (!ok) return false;
        if (gp.professions.hasPendingChoice(gp.player)) {
            professionChoiceCursor = 0;
        } else {
            gp.gameState = gp.playState;
        }
        return true;
    }

    public void openRestorationHall() {
        restorationSlotCursor = 0;
        gp.gameState = gp.restorationState;
    }

    public void openNoticeboard(int tab) {
        noticeboardTab = (tab == 1) ? 1 : 0;
        noticeboardCursor = 0;
        gp.noticeboard.activeQuiz = null;
        gp.noticeboard.activeQuestion = null;
        gp.gameState = gp.noticeboardState;
    }

    public void openCraftingMenu(int tab) {
        craftingTab = (tab == 1) ? 1 : 0;
        craftingCursor = 0;
        gp.gameState = gp.craftingState;
    }

    public void openChest(world.StorageChestNode chest) {
        activeChest = chest;
        chestFocusPanel = 1;
        chestSlotCol = 0;
        chestSlotRow = 0;
        gp.gameState = gp.chestState;
    }
    public int questLogX;
    public int questLogY;
    public int questLogWidth;
    public int questLogHeight;
    /** Bottom edge of the Q/C/ESC hint row, so panels can dock under it. */
    public int keyHintsBottom = 226;

    /** Title panorama, built once on first use. */
    private TitleScene titleScene;
    /** Fades the HUD group / quest log out of the player's way. */
    private float hudAlpha = 1f;
    private float questLogAlpha = 1f;
    /** One-shot HUD entrance when a run starts or a save loads. */
    private static final long HUD_INTRO_MS = 650L;
    private long hudIntroStart = 0L;

    // Living-UI clocks. Times are read from UIMotion so gallery tests can scrub them.
    private long titleMenuStart;
    private static final long TITLE_FOCUS_MS = 150L;
    private int titleFocusRow = -1;
    private long titleFocusAt;
    private double titleFocusFromY;
    private double titleFocusY = Double.NaN;
    private long settingsShownAt;
    private long settingsOptionChangedAt;
    private long lastSettingsFrame;
    private int lastUiState = Integer.MIN_VALUE;
    private int lastTitleScreenState = -1;
    private int lastSettingsSubState = -1;
    private int lastSettingsOption = -1;
    private double shownMusic = -1;
    private double shownSe = -1;

    private TitleScene titleScene() {
        if (titleScene == null) {
            titleScene = new TitleScene(gp);
        }
        return titleScene;
    }
    public int questSlotCol = 0;
    public int questSlotRow = 0;
    public boolean questAcceptanceOpen = false;
    public Quest currentOfferedQuest = null;
    public boolean showRewardNotification = false;
    public String rewardMessage = "";
    public int rewardNotificationCounter = 0;

    // Add these variables to your UI class
    public StringBuilder currentAnimatedText = new StringBuilder();
    public String fullDialogueText = "";
    public int charIndex = 0;
    public boolean isDialogueAnimating = false;
    public boolean dialogueFinished = false;
    public int textAnimationCounter = 0;
    public final int TEXT_SPEED = 2; // Adjust for faster/slower text animation
    
    float glowAlpha = 0f;
    boolean glowIncreasing = true;

    private int respawnX, respawnY, respawnMap;
    public boolean isDamagePitQnA = false;
    private int pitCircleRadius = 0;
    private int maxPitCircleRadius = 32;
    private boolean expandingCircle = true;
    public boolean isTransitioning = false;
    private int transitionCircleRadius = 0;
    private final int MAX_TRANSITION_RADIUS = 800;
    private int transitionAlpha = 0;
    private int transitionShakeX = 0;
    private int transitionShakeY = 0;
    private java.util.Random transitionRandom = new java.util.Random();
    public Entity currentQnABoulder = null;
    public boolean isBoulderAnswerProcessing = false;
    // Camera control (new variables)
    public boolean cameraFollowingPlayer = true;
    public Entity cameraFocusTarget = null;
    
    public boolean timeStart = false;
    ArrayList<Color> messageColor = new ArrayList<>();
    
    public String lastUsedPotionName = "";
    public String lastUsedEffect = "";
    public int potionDisplayCounter = 0;
    public boolean potionUsed = false;
    public boolean needToResetGame = false;
    //MODIFIED 5-10-2025(WARREN)
    public boolean inventoryOpen = false;
    //MODIFIED 5-10-2025(WARREN)
    public int previousGameState = -1;
    public int monsterDefeatedCounter = 0;
    public int CorrectAnswer = 0;
    public boolean showLeaderBoards = false;
    public int leaderBoardNum ;
    public boolean showDungeonFinish = false;
    public long dungeonFinishStartTime = 0;
    public int dungeonFinishDuration = 10000; 
   
    public void openBoulderQnA(Entity boulder)  {
            gp.startZoom(gp.PlayerTileSize + 16); 
       
        currentQnABoulder = boulder;
        currentQnASystem = new QnASystem(gp.currentMap); 
        askNextQuestion();
        gp.gameState = gp.boulderState;
    }   
    public void updateGlow(){
        if(glowIncreasing){
            glowAlpha += 0.02f;
            if (glowAlpha >= 1.0f) {
                glowAlpha = 1.0f;
                glowIncreasing = false;
            }
        } else {
            glowAlpha -= 0.02f;
            if (glowAlpha <= 0.2f) {
                glowAlpha = 0.2f;
                glowIncreasing = true;
            }
        }
    }
    public void setupQuestLog() {
        questLogWidth = gp.PlayerTileSize * 6;
        questLogHeight = gp.PlayerTileSize * 7;

        questLogX = gp.PlayerTileSize;
        questLogY = keyHintsBottom + 16;
    }
    public void openQnA(Entity monster) {
        if(gp.PlayerTileSize != 64) {
            gp.startZoom(gp.PlayerTileSize + 16);
        }
        currentQnAMonster = monster;
        gp.player.faceEntity(monster);
        monster.direction = gp.player.getOppositeDirection();

        currentQnASystem = new QnASystem(gp.currentMap);
        askNextQuestion();
    }
    public void showQuestAcceptance(Quest quest) {
        questAcceptanceOpen = true;
        currentOfferedQuest = quest;
        commandNum = 0;
    }
    public void askNextQuestion() {
        Question randomQuestion = currentQnASystem.getRandomQuestion();
        currentQuestion = randomQuestion.questionText;
        currentChoices = randomQuestion.choices;
        correctAnswerIndex = randomQuestion.correctAnswerIndex;
        selectedAnswerIndex = 0;
    }
    public UI(Gamepanel gp){
        this.gp = gp;

        try {
            backgroundImage = ImageIO.read(getClass().getResourceAsStream("/playerpic/background.png"));
            // Full 48x48 front sprites. The old playerpic/*.png files were
            // pre-cropped 48x20 heads, which is why the hero cards and HUD
            // portrait showed a floating face.
            fighterCroped = ImageIO.read(getClass().getResourceAsStream("/playerpic/FRONT/FIGHTER FRONT1.png"));
            girlCroped = ImageIO.read(getClass().getResourceAsStream("/playerpic/FRONT/GIRL FRONT1.png"));
            schoolgirlCroped = ImageIO.read(getClass().getResourceAsStream("/playerpic/FRONT/SCHOOLGIRL FRONT1.png"));
            richkidCroped = ImageIO.read(getClass().getResourceAsStream("/playerpic/FRONT/RICHKID FRONT1.png"));
            redheadCroped = ImageIO.read(getClass().getResourceAsStream("/playerpic/FRONT/REDHEAD FRONT1.png"));
            blackCroped = ImageIO.read(getClass().getResourceAsStream("/playerpic/FRONT/BLACKHAIR FRONT1.png"));
            upKey = ImageIO.read(getClass().getResourceAsStream("/playerpic/upKey.png"));
            downKey = ImageIO.read(getClass().getResourceAsStream("/playerpic/downKey.png"));
            leftKey = ImageIO.read(getClass().getResourceAsStream("/playerpic/leftKey.png"));
            rightKey = ImageIO.read(getClass().getResourceAsStream("/playerpic/rightKey.png"));
            wKey = ImageIO.read(getClass().getResourceAsStream("/playerpic/w.png"));
            aKey = ImageIO.read(getClass().getResourceAsStream("/playerpic/a.png"));
            sKey = ImageIO.read(getClass().getResourceAsStream("/playerpic/s.png"));
            dKey = ImageIO.read(getClass().getResourceAsStream("/playerpic/d.png"));
            enterKey = ImageIO.read(getClass().getResourceAsStream("/playerpic/enter.png"));
            qKey = ImageIO.read(getClass().getResourceAsStream("/playerpic/q.png"));
            cKey = ImageIO.read(getClass().getResourceAsStream("/playerpic/c.png"));
            escKey = ImageIO.read(getClass().getResourceAsStream("/playerpic/esc.png"));
            
            InputStream is = getClass().getResourceAsStream("/Font/x12y16pxMaruMonica.ttf");
            marumonica = Font.createFont(Font.TRUETYPE_FONT, is).deriveFont(90f);
            InputStream iss = getClass().getResourceAsStream("/Font/TrajanPro-Bold.ttf");
            Knight = Font.createFont(Font.TRUETYPE_FONT, iss).deriveFont(90f);
        }catch(FontFormatException ex){
            Logger.getLogger(UI.class.getName()).log(Level.SEVERE, null, ex);
        }catch(IOException ex){
            Logger.getLogger(UI.class.getName()).log(Level.SEVERE, null, ex);
        }

        objkey keys = new objkey(gp);
        keyImage = keys.image;
        
        //gif
        //animatedgif1 = setupanimate("intro");// setup gif
        //Image scaledImage = animatedgif1.getImage().getScaledInstance(gp.PlayerTileSize*2, gp.PlayerTileSize*2, Image.SCALE_DEFAULT); // setupscale 96*96
        //animatedgif1 = new ImageIcon(scaledImage);
         // The title bitmap is no longer used: TitleScene builds the panorama
         // at runtime at exactly 3x, so nothing is stretched.

        // --- PRE-SCALE GIFS ---
        int gifW = gp.PlayerTileSize * 3;
        int gifH = gp.PlayerTileSize * 3;
        animatedgif2 = setupanimate("FIGHTER");
        scaledAnimatedGif2 = new ImageIcon(animatedgif2.getImage().getScaledInstance(gifW, gifH, Image.SCALE_DEFAULT));
        animatedgif3 = setupanimate("GIRL");
        scaledAnimatedGif3 = new ImageIcon(animatedgif3.getImage().getScaledInstance(gifW, gifH, Image.SCALE_DEFAULT));
        animatedgif4 = setupanimate("SCHOOLGIRL");
        scaledAnimatedGif4 = new ImageIcon(animatedgif4.getImage().getScaledInstance(gifW, gifH, Image.SCALE_DEFAULT));
        animatedgif5 = setupanimate("RICHKID");
        scaledAnimatedGif5 = new ImageIcon(animatedgif5.getImage().getScaledInstance(gifW, gifH, Image.SCALE_DEFAULT));
        animatedgif6 = setupanimate("REDHEAD");
        scaledAnimatedGif6 = new ImageIcon(animatedgif6.getImage().getScaledInstance(gifW, gifH, Image.SCALE_DEFAULT));
        animatedgif7 = setupanimate("BLACKHAIR");
        scaledAnimatedGif7 = new ImageIcon(animatedgif7.getImage().getScaledInstance(gifW, gifH, Image.SCALE_DEFAULT));

        forintro = setupanimate("introvid");// setup gif
        Image scaledImage14 = forintro.getImage().getScaledInstance(gp.screenWidth, gp.screenHeight, Image.SCALE_DEFAULT); // setupscale 96*96
        forintro = new ImageIcon(scaledImage14);
       
        setDesc();
         //(modified by warren)
        Entity heart = new objheart(gp);
        healthImage = heart.image;
        healthImage2 = heart.image2;
        healthImage3 = heart.image3;
        healthImage4 = heart.image4;
        healthImage5 = heart.image5;
        healthImage6 = heart.image6;
        healthImage7 = heart.image7;
        Entity bronzeCoin = new objCoinBronze(gp);
        coin = bronzeCoin.down1;
        setupQuestLog();
    }
    public ImageIcon setupanimate(String ImagePath) {
        try { 
            return new ImageIcon(getClass().getResource("/playerpic/" + ImagePath + ".gif"));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public void chooseCharacter(String newChar){
        playerCharacter = setupanimate(newChar);// setup gif
        Image scaledImage8 =  playerCharacter.getImage().getScaledInstance(gp.PlayerTileSize*2, gp.PlayerTileSize*2, Image.SCALE_DEFAULT); // setupscale 96*96
        playerCharacter= new ImageIcon(scaledImage8);
    }
    public void addMessage(String text, Color color){
       if (g2 != null) {
           g2.setFont(g2.getFont().deriveFont(Font.BOLD, 25F));
       }
       while (message.size() >= 5) {
           message.remove(0);
           messagecount.remove(0);
           messageColor.remove(0);
       }
       message.add(text);
       messagecount.add(0);
       messageColor.add(color);
    } 
    public void setAvatar(String characterName){
        HeroClass hero = HeroClass.fromId(characterName);
        avatar = HeroSpriteRenderer.renderPaddedComposite(
                hero, "down", 0,
                hero.starterArmorLayer, hero.starterHeadLayer, hero.starterWeaponLayer,
                false, 3);
    }
    public void drawAvatar() {
        drawAvatar(28, 28, 84, 72);
    }

    public void drawAvatar(int avatarX, int avatarY, int avatarSizeW, int avatarSizeH) {
        g2.setColor(new Color(16, 13, 18, 180));
        g2.fillRect(avatarX, avatarY, avatarSizeW, avatarSizeH);

        HeroClass hero;
        String armorLayer;
        String headLayer;
        String weaponLayer;
        String shieldLayer;
        if (gp.gameState == gp.characterCreationState || gp.player == null) {
            hero = HeroClass.fromId(chosen);
            armorLayer = hero.starterArmorLayer;
            headLayer = hero.starterHeadLayer;
            weaponLayer = hero.starterWeaponLayer;
            shieldLayer = (hero == HeroClass.FIGHTER) ? "wood"
                    : (hero == HeroClass.RANGER ? "quiver_leather"
                    : (hero == HeroClass.SCHOLAR ? "tome_novice"
                    : (hero == HeroClass.WANDERER ? "cloak_drifter" : null)));
        } else {
            hero = gp.player.heroClass != null ? gp.player.heroClass : HeroClass.fromId(chosen);
            armorLayer = gp.player.getActiveArmorLayer();
            headLayer = gp.player.getActiveHeadLayer();
            weaponLayer = gp.player.getActiveWeaponLayer();
            shieldLayer = gp.player.getActiveShieldLayer();
        }
        HeroSpriteRenderer.drawHeroCentered(
                g2, hero, "down", 0, armorLayer, headLayer, weaponLayer, shieldLayer,
                HeroSpriteRenderer.CombatPose.IDLE,
                avatarX, avatarY, avatarSizeW, avatarSizeH, false);
    }

    private int questLogPanelWidth() {
        return questLogWidth + gp.PlayerTileSize * 3;
    }

    private int questLogPanelHeight() {
        int count = gp.player.activeQuests.size();
        int visible = Math.min(3, count);
        int rowsH = count == 0 ? 196 : visible * 82 + 6;
        return 72 + rowsH + 40;
    }

    /** True when the player's on-screen tile rect touches the given HUD rect. */
    private boolean playerOverlaps(int x, int y, int w, int h) {
        if (gp.player == null) {
            return false;
        }
        int px = (int) Math.round(gp.player.screenX);
        int py = (int) Math.round(gp.player.screenY);
        int size = gp.PlayerTileSize;
        return px < x + w && px + size > x && py < y + h && py + size > y;
    }

    /**
     * Walks the player-under-HUD test once per frame and eases the HUD between
     * fully solid and see-through. Read-only: nothing here touches gameplay.
     */
    private void updateHudFade() {
        boolean underHud = playerOverlaps(20, 20, 388, 144)          // status panel
                || playerOverlaps(16, 170, 480, 60)                 // Q / C / ESC pills
                || playerOverlaps(20, 234, 320, 3 * 36 + 8)         // buff pills
                || (timeStart && playerOverlaps(gp.screenWidth - 220, 20, 200, 64));
        hudAlpha = approach(hudAlpha, underHud ? 0.42f : 1f);

        boolean underLog = showQuestLog && playerOverlaps(
                questLogX, Math.max(questLogY, keyHintsBottom + 12),
                questLogPanelWidth(), questLogPanelHeight());
        questLogAlpha = approach(questLogAlpha, underLog ? 0.55f : 1f);
    }

    private float approach(float current, float target) {
        float next = current + (target - current) * 0.2f;
        return Math.abs(next - target) < 0.01f ? target : next;
    }

    public void drawPlayerLife() {
        UITheme t = currentTheme;
        long now = UIMotion.millis();
        double intro = UIMotion.clamp01((now - hudIntroStart) / (double) HUD_INTRO_MS);
        int panelDy = (int) Math.round(-16 * (1 - UIMotion.easeOutBack(intro)));

        AffineTransform oldTx = g2.getTransform();
        g2.translate(0, panelDy);
        try {
            int x = 20;
            int y = 20;
            int w = 388;
            int h = 152;
            int rightX = x + w - 20;

            UIChrome.panel(g2, t, x, y, w, h);

            int portrait = 88;
            int px = x + 16;
            int py = y + 20;
            UIChrome.slot(g2, t, px, py, portrait, false);

            // Portrait pops with a short overshoot inside its slot.
            double portraitP = UIMotion.clamp01((now - hudIntroStart - 40) / 460.0);
            double portraitScale = 0.82 + 0.18 * UIMotion.easeOutBack(portraitP);
            double portraitCx = px + 8 + (portrait - 16) / 2.0;
            double portraitCy = py + 8 + (portrait - 16) / 2.0;
            AffineTransform oldAvatarTx = g2.getTransform();
            g2.translate(portraitCx, portraitCy);
            g2.scale(portraitScale, portraitScale);
            g2.translate(-portraitCx, -portraitCy);
            drawAvatar(px + 8, py + 8, portrait - 16, portrait - 16);
            g2.setTransform(oldAvatarTx);

            int textX = x + 120;

            int nameDy = hudRise(now, 55, 360, 7);
            int hpDy = hudRise(now, 95, 380, 8);
            int coinDy = hudRise(now, 135, 400, 8);

            // Level chip is measured first so the name never runs underneath it.
            String level = "Lv " + gp.player.level;
            g2.setFont(UIFont.bold(19f));
            int levelW = g2.getFontMetrics().stringWidth(level);
            UIFont.draw(g2, level, rightX - levelW, y + 36 + nameDy, t.accent, t.shadow);

            String name = (userName == null || userName.isBlank()) ? "Adventurer" : userName;
            g2.setFont(UIFont.fit(g2, name, rightX - levelW - 12 - textX, 22f, 14f, true));
            UIFont.draw(g2, name, textX, y + 36 + nameDy, t.text, t.shadow);

            // HP row
            UIChrome.iconCentered(g2, "heart", textX, y + 46 + hpDy, 22);
            int barX = textX + 30;
            int barY = y + 48 + hpDy;
            int barH = 18;

            g2.setFont(UIFont.bold(15f));
            String hp = gp.player.life + " / " + gp.player.maxLife;
            int hpW = g2.getFontMetrics().stringWidth(hp);

            int barW = rightX - hpW - 10 - barX;
            boolean hpInside = barW < 110;
            if (hpInside) {
                barW = Math.min(rightX - barX, 176);
            }

            double hpFillP = UIMotion.clamp01((now - hudIntroStart - 80) / 450.0);
            float hpRatio = gp.player.maxLife <= 0 ? 0f
                    : (float) gp.player.life / gp.player.maxLife;
            UIChrome.bar(g2, t, barX, barY, barW, barH,
                    hpRatio * (float) UIMotion.easeOutCubic(hpFillP));

            Color hpInk = hpColor(gp.player.life, gp.player.maxLife, t);
            if (hpInside) {
                UIFont.draw(g2, hp, barX + barW - 8 - hpW, barY + 14, hpInk, t.shadow);
            } else {
                UIFont.draw(g2, hp, barX + barW + 10, barY + 14, hpInk, t.shadow);
            }

            // Phase 2 Stardew-inspired Energy / Stamina row
            int stBarY = y + 74 + hpDy;
            int stBarH = 16;
            g2.setFont(UIFont.bold(13f));
            UIFont.draw(g2, "EN", textX + 2, stBarY + 13, new Color(148, 240, 128), t.shadow);

            String stText = gp.player.stamina + " / " + gp.player.maxStamina;
            g2.setFont(UIFont.bold(14f));
            int stW = g2.getFontMetrics().stringWidth(stText);
            int stBarW = Math.max(96, rightX - stW - 10 - barX);
            float stRatio = gp.player.maxStamina <= 0 ? 0f
                    : Math.max(0f, Math.min(1f, (float) gp.player.stamina / gp.player.maxStamina));
            Color stColor = (gp.player.stamina <= entity.Player.EXHAUSTION_WARNING_THRESHOLD)
                    ? new Color(255, 118, 76)
                    : (stRatio <= 0.45f ? new Color(242, 198, 74) : new Color(98, 214, 112));
            g2.setColor(new Color(22, 24, 30, 215));
            g2.fillRoundRect(barX, stBarY, stBarW, stBarH, 6, 6);
            int stFillW = Math.round((stBarW - 4) * stRatio * (float) UIMotion.easeOutCubic(hpFillP));
            if (stFillW > 0) {
                g2.setColor(stColor);
                g2.fillRoundRect(barX + 2, stBarY + 2, stFillW, stBarH - 4, 4, 4);
            }
            g2.setColor(t.alpha(t.edgeLight, 110));
            g2.drawRoundRect(barX, stBarY, stBarW, stBarH, 6, 6);
            UIFont.draw(g2, stText, barX + stBarW + 8, stBarY + 13,
                    gp.player.exhausted ? new Color(255, 134, 92) : t.text, t.shadow);

            // Coin + Season/Day/Weather row
            UIChrome.iconCentered(g2, "coin", textX, y + 104 + coinDy, 22);
            String locLabel = gp.calendarWeather.getHudLabel();
            g2.setFont(UIFont.at(13f));
            int labelW = g2.getFontMetrics().stringWidth(locLabel);
            int coinMax = rightX - labelW - 12 - (textX + 28);
            double coinP = UIMotion.clamp01((now - hudIntroStart - 120) / 500.0);
            int shownCoin = (int) Math.round(gp.player.coin * UIMotion.easeOutCubic(coinP));
            String coins = String.valueOf(shownCoin);
            g2.setFont(UIFont.fit(g2, coins, Math.max(40, coinMax), 18f, 13f, true));
            UIFont.draw(g2, coins, textX + 28, y + 122 + coinDy, t.text, t.shadow);

            g2.setFont(UIFont.at(13f));
            UIFont.draw(g2, locLabel, rightX - labelW, y + 122 + coinDy,
                    gp.calendarWeather.isRainy() ? new Color(134, 212, 255) : t.textDim, t.shadow);
        } finally {
            g2.setTransform(oldTx);
        }
    }

    /** Small delayed rise for HUD rows during the entrance. */
    private int hudRise(long now, long delay, long duration, int distance) {
        double p = UIMotion.clamp01((now - hudIntroStart - delay) / (double) duration);
        return (int) Math.round(distance * (1 - UIMotion.easeOutCubic(p)));
    }

    /** Test/capture hook: start the HUD entrance at a chosen time. */
    public void replayHudIntro(long now) {
        hudIntroStart = now;
    }

    /** Test/capture hook: jump past the entrance. */
    public void settleHudIntro(long now) {
        hudIntroStart = now - HUD_INTRO_MS;
    }

    private Color hpColor(int life, int maxLife, UITheme t) {
        if (maxLife <= 0) {
            return t.textDim;
        }
        float ratio = life / (float) maxLife;
        if (ratio <= 0.25f) {
            return new Color(0xff6b5a);
        }
        if (ratio <= 0.5f) {
            return new Color(0xffb04a);
        }
        return t.text;
    }
    public void triggerDungeonFinishScreen() {
        showDungeonFinish = true;
        dungeonFinishStartTime = System.currentTimeMillis();
    }
    private void updateMotionState(long now) {
        // HUD wakes up once per run: after New Game or Load, never after a
        // quiz, dialogue or options close.
        if (gp.gameState == gp.playState && lastUiState != gp.playState
                && (lastUiState == gp.titleState
                || lastUiState == gp.loadState
                || lastUiState == gp.characterCreationState
                || lastUiState == Integer.MIN_VALUE)) {
            hudIntroStart = now;
        }
        if (gp.gameState != lastUiState) {
            if (gp.gameState == gp.titleState) {
                titleMenuStart = now;
                titleFocusRow = -1;
                titleFocusY = Double.NaN;
                titleScene().replayIntro(now);
            }
            if (gp.gameState == gp.optionState || gp.gameState == gp.gameOptionState) {
                settingsShownAt = now;
                lastSettingsOption = -1;
                lastSettingsSubState = subState;
                shownMusic = gp.music.volumeScale;
                shownSe = gp.se.volumeScale;
                lastSettingsFrame = now;
            }
            lastUiState = gp.gameState;
        }
        if (gp.gameState == gp.titleState && titleScreenState != lastTitleScreenState) {
            if (titleScreenState == 0) {
                titleMenuStart = now;
                titleFocusRow = -1;
                titleFocusY = Double.NaN;
                titleScene().replayIntro(now);
            }
            lastTitleScreenState = titleScreenState;
        }
        boolean settingsState = gp.gameState == gp.optionState || gp.gameState == gp.gameOptionState;
        if (settingsState && subState != lastSettingsSubState) {
            settingsShownAt = now;
            lastSettingsSubState = subState;
        }
    }

    public void draw(Graphics2D g2) {
        this.g2 = g2;
        currentTheme = UIThemeMap.forMap(gp.currentMap);
        long now = UIMotion.millis();
        updateMotionState(now);

        if (gp.gameState == gp.titleState) {
            titleScene().draw(g2, gp.screenWidth, gp.screenHeight, now);
            drawTitleScreen();
            gp.ui.movingUP = true;
        }
        if (gp.gameState == gp.characterCreationState) {
            titleScene().draw(g2, gp.screenWidth, gp.screenHeight, now);
            characterCreateScreen();
        }
        if (gp.gameState == gp.loadState) {
            titleScene().draw(g2, gp.screenWidth, gp.screenHeight, now);
            drawloadState();
        }
        if(gp.gameState == gp.LeaderBoardState){
            drawLeaderboards();
        }
        if (gp.gameState == gp.playState) {

            drawMessage();
            if (!gp.locationPopup.showing) {
                updateHudFade();
                Composite oldHud = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hudAlpha));
                try {
                    drawPlayerLife();
                    drawPlayerKeys();
                    drawHotbar();
                    drawFighterCombatHud();
                    drawRangerCombatHud();
                    drawScholarCombatHud();
                    drawWandererCombatHud();
                    if (timeStart) {
                        drawTimer();
                    }
                    if (potionUsed || gp.player.buffs.hasActiveFoodBuff()) {
                        drawActiveBuffs(g2);
                    }
                } finally {
                    g2.setComposite(oldHud);
                }
            }
            // Quest log docks under the hint row, so it must draw after it.
            if (showQuestLog) {
                Composite oldLog = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, questLogAlpha));
                try {
                    drawQuestLog();
                } finally {
                    g2.setComposite(oldLog);
                }
            }
        }
        
        if (showDungeonFinish) {
            dungeonFinished();
            if (System.currentTimeMillis() - dungeonFinishStartTime > dungeonFinishDuration) {
                showDungeonFinish = false;
                // Optional: reset counters or go to next game state
                gp.ui.CorrectAnswer = 0;
                gp.ui.monsterDefeatedCounter = 0;
                gp.gameState = gp.playState; // or some other state
            }
        }

       
        if (timingActive) {
            playtime += (double) 1 / 60;
        }
        if (showRewardNotification) {
            drawRewardNotification();
        }
        if (gp.gameState == gp.pauseState) {
            drawPlayerLife();
        }
        if (gp.gameState == gp.optionState) {
            // Title Settings: keep the live title scene behind the panel
            // instead of the old standalone sky image.
            titleScene().draw(g2, gp.screenWidth, gp.screenHeight, now);
            g2.setColor(new Color(0, 0, 0, 90));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
            drawOptionState();
        }
        if (gp.gameState == gp.gameOptionState) {
            g2.setColor(new Color(0, 0, 0, 95));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
            drawgameOptionState();
            if (exit) {
                drawExitDialouge("Exit the game?");
            }
        }
        if (gp.gameState == gp.dialoguestate){
            if(!showLeaderBoards){
                drawPlayerLife();
                drawPlayerKeys(); 
                drawDialogueScreen();
                if (questAcceptanceOpen) {
                    drawQuestAcceptance();
                }
            }
            
        }
        if (gp.gameState == gp.characterState) {
            drawCharacterScreen();
            drawInventory(gp.player, true, gp.PlayerTileSize * 6 + 24);
        }
        if (gp.gameState == gp.qnaState || gp.gameState == gp.pitQnAState || gp.gameState == gp.qnaPauseState) {
            drawQnAScreen();
            drawPlayerLife();
            if (isTransitioning) {
                drawTransitionEffect(g2);
            }
            if (potionUsed) {
                drawActiveBuffs(g2);
            }
            drawMessage();
            if (inventoryOpen) {
                drawInventory(gp.player, true, gp.PlayerTileSize * 4);
            }
            if (timeStart) {
                drawTimer();
            }
        }
        if (gp.gameState == gp.transitionState) {
            drawTransition();
        }
        if (gp.gameState == gp.tradeState) {
            drawTradeScreen();
        }
        if (gp.gameState == gp.gameOverState) {
            drawGameOverScreen();
        }
        if (gp.gameState == gp.boulderState) {
            drawBoulderQnAScreen();
            drawPlayerLife();
            drawMessage();
            if (inventoryOpen) {
                drawInventory(gp.player, true, gp.PlayerTileSize * 3 + 24);
            }
            if (potionUsed) {
                drawActiveBuffs(g2);
            }
        }
        if (gp.gameState == gp.sleepState) {
            drawSleepScreen();
        }
        if (gp.gameState == gp.craftingState) {
            drawCraftingScreen();
            drawMessage();
        }
        if (gp.gameState == gp.chestState) {
            drawChestScreen();
            drawMessage();
        }
        if (gp.gameState == gp.fishingState) {
            drawPlayerLife();
            drawFishingOverlay();
            drawMessage();
        }
        if (gp.gameState == gp.mineState) {
            drawMineScreen();
            drawPlayerLife();
            drawHotbar();
            drawFighterCombatHud();
            drawRangerCombatHud();
            drawScholarCombatHud();
            drawWandererCombatHud();
            drawMessage();
        }
        if (gp.gameState == gp.blacksmithState) {
            drawBlacksmithScreen();
            drawMessage();
        }
        if (gp.gameState == gp.restorationState) {
            drawRestorationHallScreen();
            drawMessage();
        }
        if (gp.gameState == gp.noticeboardState) {
            drawNoticeboardScreen();
            drawMessage();
        }
        if (gp.gameState == gp.guildState) {
            drawGuildScreen();
            drawMessage();
        }
        if (gp.gameState == gp.ranchShopState) {
            drawRanchShopScreen();
            drawMessage();
        }
        if (gp.gameState == gp.tackleShopState) {
            drawTackleShopScreen();
            drawMessage();
        }
        if (gp.gameState == gp.professionState) {
            drawProfessionPickerScreen();
            drawMessage();
        }
        if (fade || fadeIn) {
            alpha = Math.max(0.0f, Math.min(1.0f, alpha));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }
    }
    //------------------------------------------------------------------------------------------------------------------------------------------------
    //------------------------------------------------------------------------------------------------------------------------------------------------
    //------------------------------------------------------------------------------------------------------------------------------------------------
    //-----------------------------------------------------------------------WARREN-------------------------------------------------------------------
    //------------------------------------------------------------------------------------------------------------------------------------------------
    //------------------------------------------------------------------------------------------------------------------------------------------------    
    public String getUserCharacter(String username, String password) {
        String userCharacter = null;
        username = username.trim();
        password = password.trim();
        String query = "SELECT PLAYERID, USERCHARACTER FROM USERS WHERE USERNAME = ? AND PASSWORD = ?";

        try (Connection conn = DriverManager.getConnection(
                "jdbc:derby://localhost:1527/Player_account", "root", "root");
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()){
                    userCharacter = rs.getString("USERCHARACTER");
                    gp.player.userid = rs.getString("PLAYERID"); // 👈 Store player ID globally
                    System.out.println("✅ User found. Character: " + userCharacter + ", ID: " + gp.player.userid);
                }else{
                    System.out.println("❌ No matching user found.");
                }
            }

        } catch (SQLException e) {
            System.err.println("SQL Exception occurred:");
            warningMessage = "Found Same Username, Please Type again.";
            warningTimer = 120;
        }  
        return userCharacter;
    }
    public PlayerLocation loadPlayerLocation(String playerId) {
        PlayerLocation location = null;

        try (Connection conn = DriverManager.getConnection("jdbc:derby://localhost:1527/Player_account", "root", "root")) {
            String sql = "SELECT MAPID, POSX, POSY, DIRECTION, DAYCOUNTER FROM PLAYER_SAVE WHERE PLAYERID = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, playerId);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int mapId = rs.getInt("MAPID");
                int posX = rs.getInt("POSX");
                int posY = rs.getInt("POSY");
                String direction = rs.getString("DIRECTION");
                int dayCounter = rs.getInt("DAYCOUNTER");

                location = new PlayerLocation(mapId, posX, posY, direction, dayCounter);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return location;
    }
    public void loadsaveState(int code) {
        if(LoadState == 6){
            if(logstate == 0){  
                if(code == KeyEvent.VK_ENTER){
                    String trimmedText = gp.keyH.logtypedText.toString().trim();
                    if (!trimmedText.isEmpty()) {
                        logstate = 1;  
                        gp.keyH.typecode = '\0';
                        afteruser = true;   
                        return;
                    }else{
                        warningMessage = "Please type something first";
                        warningTimer = 120;
                    }      
                }
                afteruser = false;
                if (Character.isLetterOrDigit(gp.keyH.typecode) || Character.isWhitespace(gp.keyH.typecode) && code != KeyEvent.VK_ENTER) {
                    if(gp.keyH.logtypedText.length() <= 7){
                        // pagdagdag nung tinatype
                        logtypeNum++;
                        gp.keyH.logtypedText.append(gp.keyH.typecode);
                    }
                }else if (code == KeyEvent.VK_BACK_SPACE && gp.keyH.logtypedText.length() > 0) {
                    gp.keyH.logtypedText.deleteCharAt(gp.keyH.logtypedText.length() - 1);
                }           
            }
            if(logstate == 1){
                if(code == KeyEvent.VK_ENTER){       
                    logText = gp.keyH.logtypedText.toString(); 
                    logpassText = gp.keyH.logpasstypedText.toString(); 
                    userName = logText;
                    String username = logText;
                    String password = logpassText;

                    String userCharacter = getUserCharacter(username, password);  
                    if (userCharacter != null) {
                        confirmCount = 90;
                        save = true;
                        pendingUserCharacter = userCharacter; 
                        gp.player.getPlayerAttackImage(userCharacter);
                        gp.music.fadeOutAndStop(1000);
                        return;
                    } else {
                        notconfirmCount = 60;   
                        gp.keyH.logtypedText.setLength(0);
                        gp.keyH.logpasstypedText.setLength(0);
                        afteruser = false;
                        logstate = 0;
                        return;
                    }
                }
                if (Character.isLetterOrDigit(gp.keyH.typecode) || Character.isWhitespace(gp.keyH.typecode) && code != KeyEvent.VK_ENTER) {
                    if(gp.keyH.logpasstypedText.length() <= 9){
                        // pagdagdag nung tinatype
                        logtypeNum++;
                        System.out.println(logtypeNum);
                        gp.keyH.logpasstypedText.append(gp.keyH.typecode);
                    }
                }else if (code == KeyEvent.VK_BACK_SPACE && gp.keyH.logpasstypedText.length() > 0) {
                    gp.keyH.logpasstypedText.deleteCharAt(gp.keyH.logpasstypedText.length() - 1);
                }          
            }
            if(code == KeyEvent.VK_ESCAPE){
                gp.keyH.logtypedText.setLength(0);
                gp.keyH.logpasstypedText.setLength(0);
                afteruser = false;
                fade = true;       
                fadeIn = false;
                targetState = 1;
                return;
            }
        } 
    }
    public void createState(int code) {
        if(CreationState == 5){
            if ((Character.isLetterOrDigit(gp.keyH.typecode) || Character.isWhitespace(gp.keyH.typecode)) && code != KeyEvent.VK_ENTER) {
                if (gp.keyH.typedText.length() < 8) {
                    gp.keyH.typedText.append(gp.keyH.typecode);
                    typeNum++;
                    System.out.println("Character Count: " + typeNum);
                }
            }
            else if (code == KeyEvent.VK_BACK_SPACE && gp.keyH.typedText.length() > 0) {
               gp.keyH.typedText.deleteCharAt(gp.keyH.typedText.length() - 1);
            }
            if (code == KeyEvent.VK_ENTER) {
                String trimmedText = gp.keyH.typedText.toString().trim();
                if (!trimmedText.isEmpty()) {
                    savedText = trimmedText;
                    System.out.println("Saved Text: " + savedText);
                    gp.keyH.typedText.setLength(0);
                    typeNum = 0;
                    CreationState = 6;
                    return;
                }else{
                    warningMessage = "Please type something first";
                    warningTimer = 120;
                    System.out.println(warningTimer);
                }
            }
            if(code == KeyEvent.VK_ESCAPE){
                fade = true;       
                fadeIn = false;
                targetState = 0;
                return;
            }
        }
        else if(CreationState == 6){
            if(save == true && code == KeyEvent.VK_ENTER){
                String trimmedText = gp.keyH.passtypedText.toString().trim();
                if(saveNum == 0){
                    save = false;
                    passText = trimmedText;
                    gp.keyH.passtypedText.setLength(0);
                    userName = savedText.trim();
                    pendingUserCharacter = chosen.trim();
                    try {
                        Connection con = DriverManager.getConnection("jdbc:derby://localhost:1527/Player_account", "root", "root");
                        Statement st = con.createStatement();
                        String username = savedText.trim();
                        String password = passText.trim();
                        String character = chosen.trim();
                        String playerId = username + "1";

                        String sql = "INSERT INTO USERS VALUES (?, ?, ?, ?)";
                        PreparedStatement ps = con.prepareStatement(sql);

                        // Bind values
                        ps.setString(1, playerId);
                        ps.setString(2, username);
                        ps.setString(3, password);
                        ps.setString(4, character);

                        // Execute insert
                        ps.executeUpdate();

                        // Clean up
                        ps.close();
                        con.close();

                        gp.keyH.typedText.setLength(0);
                        gp.keyH.passtypedText.setLength(0);
                        createUserStats(playerId);
                        gp.saveLoad.loadFromDatabase(playerId);
                        gp.saveLoad.saveAtSavepoint(playerId, 3,30,23 ,"down",0);
                        PlayerLocation location = loadPlayerLocation(gp.player.userid); 
                        gp.player.worldx = location.posX * gp.PlayerTileSize;
                        gp.player.worldy = location.posY * gp.PlayerTileSize;
                        gp.player.direction = location.direction;
                        gp.currentMap = location.mapId;
                        gp.eManager.lighting.dayCounter = location.dayCounter;
                        gp.eManager.lighting.recalculateDayStateFromCounter();
                        gp.music.fadeOutAndStop(100);
                        gp.ehandler.switchMap1();
                        gp.player.setClass();
                        fade = true;       
                        fadeIn = false;
                        targetState = 4;
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }

                }else if(saveNum == 1) {
                    gp.keyH.passtypedText.setLength(0);
                    save = false;
                    CreationState = 6;
                }
                return;
            }
            if(code == KeyEvent.VK_ENTER && !save){
                String trimmedText = gp.keyH.passtypedText.toString().trim();
                if(!trimmedText.isEmpty()){
                    save = true;
                }
                else{
                    warningMessage = "Please type something first";
                    warningTimer = 120;
                    System.out.println(warningTimer);
                }
                return;
            }
            if (save) {
                if((code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) && saveNum > 0) {
                    saveNum--;
                }else if((code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) && saveNum < 1) {
                    saveNum++;
                }
                return;
            }
            if(code == KeyEvent.VK_ESCAPE){
                fade = true;       
                fadeIn = false;
                targetState = 5;      
            }
            if (Character.isLetterOrDigit(gp.keyH.typecode) || Character.isWhitespace(gp.keyH.typecode) && code != KeyEvent.VK_ENTER) {
                if(gp.keyH.passtypedText.length() <= 10){
                    // pagdagdag nung tinatype
                    passtypeNum++;
                    System.out.println(passtypeNum);
                    gp.keyH.passtypedText.append(gp.keyH.typecode);
                }
            }else if (code == KeyEvent.VK_BACK_SPACE && gp.keyH.passtypedText.length() > 0) {
                gp.keyH.passtypedText.deleteCharAt(gp.keyH.passtypedText.length() - 1);
            }
        }
    }
    public void titleState(int code) {
        if(titleScreenState == 0){
            if(code == KeyEvent.VK_W){
                gp.playSE(8);
                commandNum--;
                    if(commandNum < 0){
                        commandNum = 3;
                    }
                }
            if(code == KeyEvent.VK_S){
                gp.playSE(8);
                commandNum++;
                if(commandNum > 3){
                    commandNum = 0;
                }
            }
            if(code == KeyEvent.VK_UP){
                gp.playSE(8);
                commandNum--;
                if(commandNum < 0){
                    commandNum = 3;
                }
            }
            if(code == KeyEvent.VK_DOWN){
                gp.playSE(8);
                commandNum++;
                if(commandNum > 3){
                    commandNum = 0;
                }
            }
            if(code == KeyEvent.VK_ENTER){
                if(!exit){
                    switch(commandNum){
                        case 0:
                            fade = true;       
                            fadeIn = false;
                            targetState = 0;
                            break;
                        case 1:
                            fade = true;       
                            fadeIn = false;
                            targetState = 3;
                            logstate = 0;
                            break;
                        case 2:
                            fade = true;       
                            fadeIn = false;
                            targetState = 6;
                            break;
                        case 3:
                            exit = true;
                            break;
                    }
                }else{
                    switch (exitNum) {
                        case 0:
                            System.exit(0);
                            break;
                        case 1: 
                            gp.gameState = gp.titleState;
                            titleScreenState = 0;
                            exit = false;
                            break;
                    }
                }    
            }else if(exit) {
                if ((code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) && exitNum > 0) {
                    gp.playSE(8);
                    exitNum--;
                }
                if ((code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) && exitNum < 1) {
                    gp.playSE(8);
                    exitNum++;
                }
            }
        }
        else if(titleScreenState == 1){
            int heroCount = HeroClass.values().length;
            if(code == KeyEvent.VK_ESCAPE){
                fade = true;       
                fadeIn = false;
                targetState = 1; //balik sa menu
                return;
            }
            if(code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT){
                gp.playSE(8);
                commandNum = Math.floorMod(commandNum - 1, heroCount);
            }
            if(code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT){
                gp.playSE(8);
                commandNum = Math.floorMod(commandNum + 1, heroCount);
            }
            if(code == KeyEvent.VK_ENTER){
                HeroClass picked = HeroClass.byRosterIndex(commandNum);
                chosen = picked.legacyId;
                chooseCharacter(chosen);
                setAvatar(chosen);
                fade = true;
                fadeIn = false;
                targetState = 2;
            }
        }
    }
    public String createUserStats(String userid) {
        userid = userid.trim();

        int level = 1;
        int maxLife = 6;
        int life = maxLife;
        int strength = 1;
        int dexterity = 1;
        int exp = 0;
        int nextlvlexp = 5;
        int coin = 20000;

        // Default inventory items
        HeroClass hero = HeroClass.fromId(chosen);
        Map<String, Integer> defaultInventory = new HashMap<>();
        defaultInventory.put(hero.starterWeaponItemName(), 1);
        defaultInventory.put("shield", 1);
        defaultInventory.put("Lantern", 1);

        String statsQuery = "INSERT INTO PLAYER_STATS (PLAYER_ID, LEVEL, MAXLIFE, LIFE, STRENGTH, DEXTERITY, EXP, NEXTLVLEXP, COIN) "
                          + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String inventoryQuery = "INSERT INTO PLAYER_ITEMS (PLAYER_ID, ITEM_NAME, QUANTITY) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(
                "jdbc:derby://localhost:1527/Player_account", "root", "root")) {

            // Insert stats
            try (PreparedStatement psStats = conn.prepareStatement(statsQuery)) {
                psStats.setString(1, userid);
                psStats.setInt(2, level);
                psStats.setInt(3, maxLife);
                psStats.setInt(4, life);
                psStats.setInt(5, strength);
                psStats.setInt(6, dexterity);
                psStats.setInt(7, exp);
                psStats.setInt(8, nextlvlexp);
                psStats.setInt(9, coin);

                int rowsInserted = psStats.executeUpdate();
                if (rowsInserted > 0) {
                    System.out.println("✅ Player stats created for user ID: " + userid);
                } else {
                    System.out.println("❌ Failed to create player stats.");
                    return null;
                }
            }

            // Insert default inventory
            try (PreparedStatement psInv = conn.prepareStatement(inventoryQuery)) {
                for (Map.Entry<String, Integer> entry : defaultInventory.entrySet()) {
                    psInv.setString(1, userid);
                    psInv.setString(2, entry.getKey());
                    psInv.setInt(3, entry.getValue());
                    psInv.addBatch();
                }
                psInv.executeBatch();
                System.out.println("📦 Default inventory added.");
            }

        } catch (SQLException e) {
            System.err.println("SQL Exception occurred:");
            e.printStackTrace();
        }

        return userid;
    }
    public void drawBoulderQnAScreen() {
        if (currentQuestion == null || currentChoices == null || currentChoices.length == 0) {
            System.out.println("Boulder QnA state invalid: question=" + currentQuestion + ", choices=" + Arrays.toString(currentChoices));
            return;
        }

        g2.setColor(new Color(0, 0, 0, 110));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        drawQuizPanel("MOVE THE BOULDER", currentQuestion, currentChoices, !inventoryOpen);
    }

    /** Shared framed quiz layout for monsters and boulders. */
    private void drawQuizPanel(String title, String question, String[] choices, boolean showSelection) {
        UITheme t = currentTheme;
        int x = 96;
        int y = 400;
        int w = 768;
        int h = 336;

        UIChrome.panel(g2, t, x, y, w, h);

        UIChrome.slot(g2, t, x + 24, y + 20, 52, false);
        UIChrome.iconCentered(g2, t.motif, x + 34, y + 30, 32);

        g2.setFont(UIFont.bold(18f));
        UIFont.draw(g2, title, x + 92, y + 42, t.accent, t.shadow);
        g2.setFont(UIFont.at(16f));
        UIFont.draw(g2, "CHOOSE ONE ANSWER", x + 92, y + 62, t.textDim, t.shadow);
        UIChrome.divider(g2, t, x + 24, y + 82, w - 48);

        g2.setFont(UIFont.fit(g2, question, w - 64, 24f, 18f, true));
        var qLines = UIFont.wrap(g2, question, w - 64);
        int qy = y + 116;
        for (String line : qLines) {
            if (qy > y + 176) {
                break;
            }
            UIFont.draw(g2, line, x + 32, qy, t.text, t.shadow);
            qy += 28;
        }

        int rowH = 42;
        int gap = 6;
        int cy = y + 190;
        int count = Math.min(3, choices.length);
        for (int i = 0; i < count; i++) {
            boolean selected = showSelection && i == selectedAnswerIndex;
            UIChrome.answer(g2, t, x + 32, cy, w - 64, rowH,
                    (char) ('A' + i), choices[i], selected);
            cy += rowH + gap;
        }
    }
    public void checkBoulderQnAAnswer(){
        System.out.println("Checking boulder answer, currentQnABoulder: " + currentQnABoulder);
        if (currentQnABoulder == null) {
            gp.ui.addMessage("Error: No boulder linked to this QnA.", Color.RED);
            gp.gameState = gp.playState;
            return;
        }
        if (selectedAnswerIndex == correctAnswerIndex) {
            handleCorrectBoulderAnswer();
        } else {
            handleWrongBoulderAnswer();
        }
    } 
    private void handleCorrectBoulderAnswer() {
        if (currentQnABoulder == null) {
            System.out.println("ERROR: No boulder linked to this QnA!");
            addMessage("Error: No boulder linked to this QnA." ,Color.RED);
            gp.gameState = gp.playState;
            return;
        }

        if (currentQnABoulder instanceof objectclass.objBoulder) {
            objectclass.objBoulder boulder = (objectclass.objBoulder) currentQnABoulder;
            boulder.startPushingBasedOnPlayer();
            addMessage("Correct! You pushed the boulder!", Color.WHITE);
            gp.gameState = gp.playState;  
        }
    }
    private void handleWrongBoulderAnswer() {
        gp.playSE(11);
        addMessage("Wrong! Try again." ,Color.RED);
        askNextQuestion();
    }  
    public void drawQuestAcceptance() {
        if (!questAcceptanceOpen || currentOfferedQuest == null) return;

        UITheme t = currentTheme;
        int w = 624;
        int h = 384;
        int x = (gp.screenWidth - w) / 2;
        int y = 168;

        g2.setColor(new Color(0, 0, 0, 120));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        UIChrome.panel(g2, t, x, y, w, h);

        UIChrome.slot(g2, t, x + 28, y + 22, 44, false);
        UIChrome.iconCentered(g2, "scroll", x + 36, y + 30, 28);

        g2.setFont(UIFont.at(13f));
        UIFont.draw(g2, "NEW QUEST", x + 86, y + 42, t.accent, t.shadow);
        g2.setFont(UIFont.fit(g2, currentOfferedQuest.getName(), w - 120, 24f, 16f, true));
        UIFont.draw(g2, currentOfferedQuest.getName(), x + 86, y + 66, t.text, t.shadow);
        UIChrome.divider(g2, t, x + 28, y + 82, w - 56);

        g2.setFont(UIFont.at(17f));
        var lines = UIFont.wrap(g2, currentOfferedQuest.getDescription(), w - 80);
        int ty = y + 116;
        for (String line : lines) {
            if (ty > y + 196) {
                break;
            }
            UIFont.draw(g2, line, x + 40, ty, t.textDim, t.shadow);
            ty += 26;
        }

        int rewardY = y + 208;
        UIChrome.slotRect(g2, t, x + 28, rewardY, w - 56, 56);
        UIChrome.iconCentered(g2, "star", x + 44, rewardY + 16, 24);
        g2.setFont(UIFont.bold(16f));
        UIFont.draw(g2, "+" + currentOfferedQuest.getExpReward() + " EXP", x + 82, rewardY + 34, t.accentLight, t.shadow);
        UIChrome.iconCentered(g2, "coin", x + 220, rewardY + 16, 24);
        UIFont.draw(g2, "+" + currentOfferedQuest.getCoinReward(), x + 256, rewardY + 34, t.accentLight, t.shadow);
        if (currentOfferedQuest.getItemReward() != null) {
            String item = currentOfferedQuest.getItemReward().name;
            g2.setFont(UIFont.at(15f));
            UIFont.draw(g2, item, x + w - 44 - g2.getFontMetrics().stringWidth(item),
                    rewardY + 34, t.text, t.shadow);
        }

        int btnY = y + h - 76;
        UIChrome.button(g2, t, x + 64, btnY, 232, 48, "Accept", commandNum == 0, true);
        UIChrome.button(g2, t, x + w - 296, btnY, 232, 48, "Decline", commandNum == 1, true);
    }
    public void handleQuestAcceptanceInput() {
        if (gp.keyH.enterPressed) {
            if (commandNum == 0) {
                // Accept quest
                currentOfferedQuest.start();
                gp.player.activeQuests.add(currentOfferedQuest);
                currentOfferedQuest.getQuestGiver().availableQuests.remove(currentOfferedQuest);
                addMessage("Accepted quest: " + currentOfferedQuest.getName(), Color.WHITE);
            }else{
                
            }
            // Close acceptance window in either case
            questAcceptanceOpen = false;
            currentOfferedQuest = null;
            commandNum = 0;
            gp.gameState = gp.playState;
            gp.keyH.enterPressed = false;
        }
    }
    public void showQuestRewards(Quest quest){
        StringBuilder message = new StringBuilder();
        message.append("Quest Completed: ").append(quest.getName()).append("\n");
        message.append("Rewards:\n");
        message.append("EXP: ").append(quest.getExpReward()).append("\n");
        message.append("Gold: ").append(quest.getCoinReward());

        if (quest.getItemReward() != null) {
            message.append("\nItem: ").append(quest.getItemReward().name);
        }

        rewardMessage = message.toString();
        showRewardNotification = true;
        rewardNotificationCounter = 0;
    }
    public void drawRewardNotification() {
        if (!showRewardNotification) return;

        rewardNotificationCounter++;
        if (rewardNotificationCounter > 190) {
            showRewardNotification = false;
            return;
        }

        UITheme t = currentTheme;
        int w = 560;

        String[] raw = rewardMessage == null ? new String[0] : rewardMessage.split("\n");
        String questName = raw.length > 0 ? raw[0].replaceFirst("^\\s*Quest Completed:\\s*", "") : "";
        List<String> body = new ArrayList<>();
        for (int i = 1; i < raw.length; i++) {
            String line = raw[i].trim();
            if (line.isEmpty() || line.equalsIgnoreCase("Rewards:")) {
                continue;
            }
            body.add(line);
        }

        g2.setFont(UIFont.at(17f));
        int bodyLines = 0;
        for (String line : body) {
            bodyLines += UIFont.wrap(g2, line, w - 80).size();
        }

        int h = Math.max(170, 122 + bodyLines * 26 + 6);
        int x = (gp.screenWidth - w) / 2;

        // Pop in: fade + ease-out scale from 0.88, then fade out at the tail.
        float in = Math.min(1f, rewardNotificationCounter / 20f);
        float ease = 1f - (float) Math.pow(1f - in, 3);
        float scale = 0.88f + 0.12f * ease;
        int y = 176 + Math.round((1f - ease) * 22);
        float alpha = Math.min(1f, rewardNotificationCounter / 10f);
        if (rewardNotificationCounter > 160) {
            alpha = Math.min(alpha, (190 - rewardNotificationCounter) / 30f);
        }

        Composite oldComposite = g2.getComposite();
        java.awt.geom.AffineTransform oldTransform = g2.getTransform();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
        g2.translate(x + w / 2.0, y + h / 2.0);
        g2.scale(scale, scale);
        g2.translate(-(x + w / 2.0), -(y + h / 2.0));

        try {
            UIChrome.panel(g2, t, x, y, w, h);
            UIChrome.iconCentered(g2, "star", x + 32, y + 22, 36);

            g2.setFont(UIFont.bold(26f));
            UIFont.draw(g2, "QUEST COMPLETE", x + 84, y + 50, t.accentLight, t.shadow);

            if (!questName.isBlank()) {
                g2.setFont(UIFont.fit(g2, questName, w - 116, 16f, 13f, false));
                UIFont.draw(g2, questName, x + 84, y + 76, t.textDim, t.shadow);
            }
            UIChrome.divider(g2, t, x + 32, y + 92, w - 64);

            int textY = y + 122;
            for (int i = 0; i < body.size(); i++) {
                g2.setFont(UIFont.at(i == 0 ? 19f : 17f));
                Color ink = i == 0 ? new Color(0x9fe06a) : t.text;
                for (String line : UIFont.wrap(g2, body.get(i), w - 80)) {
                    if (textY > y + h - 20) {
                        break;
                    }
                    UIFont.draw(g2, line, x + 40, textY, ink, t.shadow);
                    textY += 26;
                }
                textY += 2;
            }
        } finally {
            g2.setTransform(oldTransform);
            g2.setComposite(oldComposite);
        }
    }
    /** Phase 2 Stardew-style 9-slot quick-select hotbar docked at bottom-center. */
    public void drawHotbar() {
        UITheme t = currentTheme;
        int slots = entity.Player.HOTBAR_SIZE;
        int slotPx = 48;
        int gap = 4;
        int pad = 8;
        int panelW = slots * slotPx + (slots - 1) * gap + pad * 2;
        int panelH = slotPx + pad * 2;
        int px = (gp.screenWidth - panelW) / 2;
        int py = gp.screenHeight - panelH - 14;

        UIChrome.panel(g2, t, px, py, panelW, panelH);

        for (int i = 0; i < slots; i++) {
            int sx = px + pad + i * (slotPx + gap);
            int sy = py + pad;
            boolean active = (i == gp.player.hotbarIndex);
            UIChrome.slot(g2, t, sx, sy, slotPx, active);

            if (i < gp.player.inventory.size()) {
                Entity item = gp.player.inventory.get(i);
                BufferedImage hotbarIcon = (item != null) ? item.down1 : null;
                if (item != null && "shield".equals(item.name)) {
                    if (gp.player.heroClass == HeroClass.RANGER) {
                        hotbarIcon = HeroSpriteRenderer.createGearIcon(HeroClass.RANGER, "shield", "quiver_leather", slotPx);
                    } else if (gp.player.heroClass == HeroClass.SCHOLAR) {
                        hotbarIcon = HeroSpriteRenderer.createGearIcon(HeroClass.SCHOLAR, "shield", "tome_novice", slotPx);
                    } else if (gp.player.heroClass == HeroClass.WANDERER) {
                        hotbarIcon = HeroSpriteRenderer.createGearIcon(HeroClass.WANDERER, "shield", "cloak_drifter", slotPx);
                    }
                }
                if (hotbarIcon != null) {
                    Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                    g2.drawImage(hotbarIcon, sx, sy, slotPx, slotPx, null);
                    if (oldInterp != null) {
                        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
                    }
                }
                if (item != null && item.stackable && item.amount > 1) {
                    String qty = String.valueOf(item.amount);
                    g2.setFont(UIFont.bold(14f));
                    int qw = g2.getFontMetrics().stringWidth(qty);
                    UIFont.draw(g2, qty, sx + slotPx - 4 - qw, sy + slotPx - 4, t.text, t.shadow);
                }
                if (item instanceof objectclass.objWateringCan) {
                    objectclass.objWateringCan can = (objectclass.objWateringCan) item;
                    float wr = can.waterCanMax <= 0 ? 0f : can.waterLeft / (float) can.waterCanMax;
                    g2.setColor(new Color(18, 22, 30, 210));
                    g2.fillRect(sx + 5, sy + slotPx - 7, slotPx - 10, 4);
                    g2.setColor(new Color(92, 198, 250));
                    g2.fillRect(sx + 5, sy + slotPx - 7, Math.round((slotPx - 10) * wr), 4);
                }
                if (item != null && item.quality > 0) {
                    g2.setColor(item.quality == 2 ? new Color(255, 215, 64) : new Color(210, 226, 245));
                    g2.fillOval(sx + slotPx - 12, sy + 4, 8, 8);
                }
            }

            g2.setFont(UIFont.bold(11f));
            UIFont.draw(g2, String.valueOf(i + 1), sx + 4, sy + 13,
                    active ? t.accentLight : t.textDim, t.shadow);

            if (active) {
                g2.setColor(t.accentLight);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(sx + 1, sy + 1, slotPx - 2, slotPx - 2, 6, 6);
            }
        }

        // Active item label & optional Field Snack craft hint directly above hotbar
        Entity activeItem = gp.player.getActiveHotbarItem();
        String label = activeItem != null ? activeItem.name : "Empty Slot";
        if ("shield".equals(label)) {
            label = (gp.player.heroClass == HeroClass.RANGER) ? "Leather Quiver"
                    : (gp.player.heroClass == HeroClass.SCHOLAR ? "Novice Tome"
                    : (gp.player.heroClass == HeroClass.WANDERER ? "Drifter Scarf" : "Wooden Shield"));
        }
        if (gp.player.countItem(objectclass.objTreeSeed.objName) >= 1
                && gp.player.countItem(objectclass.objSap.objName) >= 1
                && gp.player.countItem(objectclass.objTimber.objName) >= 1) {
            label += "   •   [F] Craft Field Snack";
        }
        g2.setFont(UIFont.bold(14f));
        UIFont.drawCentered(g2, label, gp.screenWidth / 2, py - 8, t.accentLight, t.shadow);

        // Overnight Shipping Summary card when items were shipped the night before
        if (gp.shipping != null && gp.shipping.summaryDisplayTicks > 0 && gp.shipping.lastSummary != null) {
            farming.ShippingSystem.DaySummary s = gp.shipping.lastSummary;
            int sw = 300;
            int sh = 112;
            int sx = gp.screenWidth - sw - 20;
            int sy = 20;
            UIChrome.panel(g2, t, sx, sy, sw, sh);
            g2.setFont(UIFont.bold(15f));
            UIFont.draw(g2, "DAY " + s.dayCompleted + " SHIPPING SUMMARY", sx + 16, sy + 26, t.accentLight, t.shadow);
            g2.setFont(UIFont.at(13f));
            UIFont.draw(g2, "Farm: " + s.farmingGold + "g  Forage: " + s.foragingGold + "g  Fish: " + s.fishingGold + "g",
                    sx + 16, sy + 52, t.text, t.shadow);
            UIFont.draw(g2, "Artisan: " + s.artisanGold + "g  Other: " + s.otherGold + "g (" + s.itemsShipped + ")",
                    sx + 16, sy + 72, t.textDim, t.shadow);
            g2.setFont(UIFont.bold(16f));
            UIFont.draw(g2, "TOTAL EARNED: +" + s.totalGold + "g",
                    sx + 16, sy + 96, new Color(255, 224, 96), t.shadow);
        }
    }

    /**
     * Compact 2x3 Fighter Combat Deck + Fury Gauge docked cleanly at bottom-right
     * beside the 9-slot Hotbar in both Overworld (playState) and Mines (mineState).
     */
    public void drawFighterCombatHud() {
        if (gp.fighterCombat == null || !gp.fighterCombat.isFighterActive()) {
            return;
        }
        combat.FighterCombatSystem fc = gp.fighterCombat;
        UITheme t = currentTheme;

        // Crisp brief golden edge flash on Perfect Parry
        if (fc.vfx.parryFlashOverlayTicks > 0) {
            float a = Math.min(0.32f, fc.vfx.parryFlashOverlayTicks * 0.065f);
            Composite oldC = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
            g2.setColor(new Color(255, 232, 128));
            g2.setStroke(new BasicStroke(10f));
            g2.drawRect(5, 5, gp.screenWidth - 10, gp.screenHeight - 10);
            g2.setComposite(oldC);
        }

        int panelW = 212;
        int panelH = 152;
        int px = gp.screenWidth - panelW - 14;
        int py = gp.screenHeight - panelH - 14;
        UIChrome.panel(g2, t, px, py, panelW, panelH);

        // Header + Fury / Sovereign Aura status badge
        String header = fc.isSovereignAuraActive()
                ? String.format("AURA %.1fs", fc.sovereignAuraTicks / 60.0)
                : (fc.fury >= combat.FighterCombatSystem.MAX_FURY ? "FURY READY [Y]" : "FURY " + fc.fury + "%");
        Color headCol = fc.isSovereignAuraActive()
                ? new Color(255, 224, 96)
                : (fc.fury >= combat.FighterCombatSystem.MAX_FURY ? new Color(255, 198, 72) : t.accentLight);
        g2.setFont(UIFont.bold(12f));
        UIFont.draw(g2, header, px + 12, py + 20, headCol, t.shadow);

        // Right-aligned live combo / guard state tag
        String stateTag = "";
        Color tagCol = t.textDim;
        if (fc.parryFlashTicks > 0) {
            stateTag = "PARRY!";
            tagCol = new Color(255, 232, 96);
        } else if (fc.isGuarding()) {
            stateTag = fc.isParryWindowActive() ? "PARRY" : "GUARD";
            tagCol = new Color(148, 224, 255);
        } else if (fc.nextSkillOvercharged) {
            stateTag = "OVERCHG";
            tagCol = new Color(255, 192, 86);
        } else if (fc.comboStep > 0) {
            stateTag = "HIT " + fc.comboStep + "/3";
            tagCol = fc.comboStep == 3 ? new Color(255, 168, 86) : t.accentLight;
        }
        if (!stateTag.isEmpty()) {
            int tw = g2.getFontMetrics().stringWidth(stateTag);
            UIFont.draw(g2, stateTag, px + panelW - 12 - tw, py + 20, tagCol, t.shadow);
        }

        // Fury / Sovereign Aura progress bar
        int barX = px + 12;
        int barY = py + 26;
        int barW = panelW - 24;
        int barH = 10;
        g2.setColor(new Color(20, 18, 28, 225));
        g2.fillRoundRect(barX, barY, barW, barH, 4, 4);
        float fillRatio = fc.isSovereignAuraActive()
                ? (fc.sovereignAuraTicks / (float) combat.FighterCombatSystem.SOVEREIGN_AURA_DURATION)
                : (fc.fury / (float) combat.FighterCombatSystem.MAX_FURY);
        int fillW = Math.round((barW - 2) * Math.max(0f, Math.min(1f, fillRatio)));
        if (fillW > 0) {
            Color barCol = fc.isSovereignAuraActive()
                    ? new Color(250, 216, 107)
                    : (fc.fury >= combat.FighterCombatSystem.MAX_FURY ? new Color(255, 168, 52) : new Color(217, 76, 67));
            g2.setColor(barCol);
            g2.fillRoundRect(barX + 1, barY + 1, fillW, barH - 2, 3, 3);
        }
        g2.setColor(t.alpha(t.edgeLight, 125));
        g2.drawRoundRect(barX, barY, barW, barH, 4, 4);

        // 2x3 Skill Slots (strict 2x integer icon scaling: 16x16 -> 32x32 inside 46x46 slots)
        String[] keys = {"U", "I", "O", "P", "H", "Y"};
        String[] icons = {
                "fighter_dash_cleave", "fighter_crescent_wave", "fighter_whirlwind",
                "fighter_earthshatter", "fighter_guard", "fighter_battle_cry"
        };
        int[] cds = {fc.cdDashCleave, fc.cdCrescentWave, fc.cdWhirlwind, fc.cdEarthshatter, fc.guardCooldown, 0};
        int[] maxCds = {
                combat.FighterCombatSystem.CD_DASH_CLEAVE,
                combat.FighterCombatSystem.CD_CRESCENT_WAVE,
                combat.FighterCombatSystem.CD_WHIRLWIND,
                combat.FighterCombatSystem.CD_EARTHSHATTER,
                combat.FighterCombatSystem.GUARD_RELEASE_COOLDOWN,
                1
        };

        int slotPx = 46;
        int gapX = 12;
        int gapY = 8;
        int gridX = px + (panelW - (3 * slotPx + 2 * gapX)) / 2;
        int gridY = py + 44;

        Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        try {
            for (int i = 0; i < 6; i++) {
                int col = i % 3;
                int row = i / 3;
                int sx = gridX + col * (slotPx + gapX);
                int sy = gridY + row * (slotPx + gapY);

                boolean isUltimate = (i == 5);
                boolean isGuardSlot = (i == 4);
                boolean activeGlow = (isGuardSlot && fc.isGuarding())
                        || (isUltimate && (fc.fury >= combat.FighterCombatSystem.MAX_FURY || fc.isSovereignAuraActive()))
                        || (i < 4 && fc.nextSkillOvercharged && cds[i] == 0);

                UIChrome.slot(g2, t, sx, sy, slotPx, activeGlow);
                BufferedImage ic = combat.CombatSpriteBank.loadSkillIcon(icons[i]);
                if (ic != null) {
                    Composite oldC = g2.getComposite();
                    boolean dimmed = cds[i] > 0 || (isUltimate && fc.fury < combat.FighterCombatSystem.MAX_FURY && !fc.isSovereignAuraActive());
                    if (dimmed) {
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.42f));
                    }
                    g2.drawImage(ic, sx + (slotPx - 32) / 2, sy + (slotPx - 32) / 2, 32, 32, null);
                    g2.setComposite(oldC);
                }

                // Cooldown vertical curtain + crisp seconds readout
                if (cds[i] > 0 && maxCds[i] > 0) {
                    float ratio = Math.min(1f, cds[i] / (float) maxCds[i]);
                    int ch = Math.round((slotPx - 4) * ratio);
                    g2.setColor(new Color(12, 14, 22, 165));
                    g2.fillRect(sx + 2, sy + slotPx - 2 - ch, slotPx - 4, ch);
                    if (cds[i] >= 12) {
                        String cdTxt = String.format("%.1f", cds[i] / 60.0);
                        g2.setFont(UIFont.bold(12f));
                        UIFont.drawCentered(g2, cdTxt, sx + slotPx / 2, sy + slotPx / 2 + 5, Color.WHITE, t.shadow);
                    }
                }

                // Crisp keycap badge
                g2.setFont(UIFont.bold(11f));
                UIFont.draw(g2, keys[i], sx + 4, sy + 12, activeGlow ? new Color(255, 228, 96) : t.textDim, t.shadow);

                if (activeGlow) {
                    g2.setColor(isGuardSlot ? new Color(132, 220, 255) : new Color(255, 218, 92));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(sx + 1, sy + 1, slotPx - 2, slotPx - 2, 5, 5);
                }
            }
        } finally {
            if (oldInterp != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
            }
        }
    }

    /**
     * Compact 2x3 Ranger Marksman Deck + Focus Gauge docked cleanly at bottom-right
     * beside the 9-slot Hotbar in both Overworld (playState) and Mines (mineState).
     */
    public void drawRangerCombatHud() {
        if (gp.rangerCombat == null || !gp.rangerCombat.isRangerActive()) {
            return;
        }
        combat.RangerCombatSystem rc = gp.rangerCombat;
        UITheme t = currentTheme;

        // Crisp brief emerald-gold edge flash on Deadeye Perfect Release
        if (gp.fighterCombat != null && gp.fighterCombat.vfx.deadeyeFlashOverlayTicks > 0) {
            float a = Math.min(0.32f, gp.fighterCombat.vfx.deadeyeFlashOverlayTicks * 0.065f);
            Composite oldC = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
            g2.setColor(new Color(148, 255, 192));
            g2.setStroke(new BasicStroke(10f));
            g2.drawRect(5, 5, gp.screenWidth - 10, gp.screenHeight - 10);
            g2.setComposite(oldC);
        }

        int panelW = 212;
        int panelH = 152;
        int px = gp.screenWidth - panelW - 14;
        int py = gp.screenHeight - panelH - 14;
        UIChrome.panel(g2, t, px, py, panelW, panelH);

        // Header + Focus / Eagle Eye status badge
        String header = rc.isEagleEyeActive()
                ? String.format("EAGLE %.1fs", rc.eagleEyeTicks / 60.0)
                : (rc.focus >= combat.RangerCombatSystem.MAX_FOCUS ? "FOCUS READY [Y]" : "FOCUS " + rc.focus + "%");
        Color headCol = rc.isEagleEyeActive()
                ? new Color(144, 255, 190)
                : (rc.focus >= combat.RangerCombatSystem.MAX_FOCUS ? new Color(255, 224, 96) : t.accentLight);
        g2.setFont(UIFont.bold(12f));
        UIFont.draw(g2, header, px + 12, py + 20, headCol, t.shadow);

        // Right-aligned live cadence / deadeye tag
        String stateTag = "";
        Color tagCol = t.textDim;
        if (rc.deadeyeFlashTicks > 0) {
            stateTag = "DEADEYE!";
            tagCol = new Color(255, 232, 96);
        } else if (rc.isAiming()) {
            stateTag = rc.isInPerfectReleaseWindow() ? "PERFECT!" : "SNIPE";
            tagCol = rc.isInPerfectReleaseWindow() ? new Color(255, 232, 96) : new Color(138, 255, 196);
        } else if (rc.nextSkillOvercharged) {
            stateTag = "OVERCHG";
            tagCol = new Color(148, 255, 196);
        } else if (rc.comboStep > 0) {
            stateTag = "SHOT " + rc.comboStep + "/3";
            tagCol = rc.comboStep == 3 ? new Color(255, 214, 96) : t.accentLight;
        }
        if (!stateTag.isEmpty()) {
            int tw = g2.getFontMetrics().stringWidth(stateTag);
            UIFont.draw(g2, stateTag, px + panelW - 12 - tw, py + 20, tagCol, t.shadow);
        }

        // Focus / Eagle Eye progress bar
        int barX = px + 12;
        int barY = py + 26;
        int barW = panelW - 24;
        int barH = 10;
        g2.setColor(new Color(20, 18, 28, 225));
        g2.fillRoundRect(barX, barY, barW, barH, 4, 4);
        float fillRatio = rc.isEagleEyeActive()
                ? (rc.eagleEyeTicks / (float) combat.RangerCombatSystem.EAGLE_EYE_DURATION)
                : (rc.focus / (float) combat.RangerCombatSystem.MAX_FOCUS);
        int fillW = Math.round((barW - 2) * Math.max(0f, Math.min(1f, fillRatio)));
        if (fillW > 0) {
            Color barCol = rc.isEagleEyeActive()
                    ? new Color(250, 222, 108)
                    : (rc.focus >= combat.RangerCombatSystem.MAX_FOCUS ? new Color(118, 248, 176) : new Color(56, 188, 126));
            g2.setColor(barCol);
            g2.fillRoundRect(barX + 1, barY + 1, fillW, barH - 2, 3, 3);
        }
        g2.setColor(t.alpha(t.edgeLight, 125));
        g2.drawRoundRect(barX, barY, barW, barH, 4, 4);

        // 2x3 Skill Slots (strict 2x integer icon scaling: 16x16 -> 32x32 inside 46x46 slots)
        String[] keys = {"U", "I", "O", "P", "H", "Y"};
        String[] icons = {
                "ranger_vault_shot", "ranger_piercing_gale", "ranger_briar_snare",
                "ranger_arrow_rain", "ranger_deadeye_aim", "ranger_eagle_eye"
        };
        int[] cds = {rc.cdVaultShot, rc.cdPiercingGale, rc.cdBriarSnare, rc.cdArrowRain, rc.aimCooldown, 0};
        int[] maxCds = {
                combat.RangerCombatSystem.CD_VAULT_SHOT,
                combat.RangerCombatSystem.CD_PIERCING_GALE,
                combat.RangerCombatSystem.CD_BRIAR_SNARE,
                combat.RangerCombatSystem.CD_ARROW_RAIN,
                combat.RangerCombatSystem.AIM_RELEASE_COOLDOWN,
                1
        };

        int slotPx = 46;
        int gapX = 12;
        int gapY = 8;
        int gridX = px + (panelW - (3 * slotPx + 2 * gapX)) / 2;
        int gridY = py + 44;

        Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        try {
            for (int i = 0; i < 6; i++) {
                int col = i % 3;
                int row = i / 3;
                int sx = gridX + col * (slotPx + gapX);
                int sy = gridY + row * (slotPx + gapY);

                boolean isUltimate = (i == 5);
                boolean isAimSlot = (i == 4);
                boolean activeGlow = (isAimSlot && rc.isAiming())
                        || (isUltimate && (rc.focus >= combat.RangerCombatSystem.MAX_FOCUS || rc.isEagleEyeActive()))
                        || (i < 4 && rc.nextSkillOvercharged && cds[i] == 0);

                UIChrome.slot(g2, t, sx, sy, slotPx, activeGlow);
                BufferedImage ic = combat.CombatSpriteBank.loadSkillIcon(icons[i]);
                if (ic != null) {
                    Composite oldC = g2.getComposite();
                    boolean dimmed = cds[i] > 0 || (isUltimate && rc.focus < combat.RangerCombatSystem.MAX_FOCUS && !rc.isEagleEyeActive());
                    if (dimmed) {
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.42f));
                    }
                    g2.drawImage(ic, sx + (slotPx - 32) / 2, sy + (slotPx - 32) / 2, 32, 32, null);
                    g2.setComposite(oldC);
                }

                if (cds[i] > 0 && maxCds[i] > 0) {
                    float ratio = Math.min(1f, cds[i] / (float) maxCds[i]);
                    int ch = Math.round((slotPx - 4) * ratio);
                    g2.setColor(new Color(12, 14, 22, 165));
                    g2.fillRect(sx + 2, sy + slotPx - 2 - ch, slotPx - 4, ch);
                    if (cds[i] >= 12) {
                        String cdTxt = String.format("%.1f", cds[i] / 60.0);
                        g2.setFont(UIFont.bold(12f));
                        UIFont.drawCentered(g2, cdTxt, sx + slotPx / 2, sy + slotPx / 2 + 5, Color.WHITE, t.shadow);
                    }
                }

                g2.setFont(UIFont.bold(11f));
                UIFont.draw(g2, keys[i], sx + 4, sy + 12, activeGlow ? new Color(255, 228, 96) : t.textDim, t.shadow);

                if (activeGlow) {
                    g2.setColor(isAimSlot
                            ? (rc.isInPerfectReleaseWindow() ? new Color(255, 226, 92) : new Color(132, 255, 192))
                            : new Color(144, 255, 190));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(sx + 1, sy + 1, slotPx - 2, slotPx - 2, 5, 5);
                }
            }
        } finally {
            if (oldInterp != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
            }
        }
    }

    /**
     * Compact 2x3 Scholar Elemental Archmage Deck + Mana Gauge docked cleanly at bottom-right
     * beside the 9-slot Hotbar in both Overworld (playState) and Mines (mineState).
     */
    public void drawScholarCombatHud() {
        if (gp.scholarCombat == null || !gp.scholarCombat.isScholarActive()) {
            return;
        }
        combat.ScholarCombatSystem sc = gp.scholarCombat;
        UITheme t = currentTheme;

        // Crisp brief cyan-violet edge flash on Mana Reflect
        if (gp.fighterCombat != null && gp.fighterCombat.vfx.reflectFlashOverlayTicks > 0) {
            float a = Math.min(0.32f, gp.fighterCombat.vfx.reflectFlashOverlayTicks * 0.065f);
            Composite oldC = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
            g2.setColor(new Color(148, 242, 255));
            g2.setStroke(new BasicStroke(10f));
            g2.drawRect(5, 5, gp.screenWidth - 10, gp.screenHeight - 10);
            g2.setComposite(oldC);
        }

        int panelW = 212;
        int panelH = 152;
        int px = gp.screenWidth - panelW - 14;
        int py = gp.screenHeight - panelH - 14;
        UIChrome.panel(g2, t, px, py, panelW, panelH);

        // Header + Mana / Astral Convergence status badge
        String header = sc.isAstralAuraActive()
                ? String.format("ASTRAL %.1fs", sc.astralAuraTicks / 60.0)
                : (sc.mana >= combat.ScholarCombatSystem.MAX_MANA ? "MANA READY [Y]" : "MANA " + sc.mana + "%");
        Color headCol = sc.isAstralAuraActive()
                ? new Color(224, 168, 255)
                : (sc.mana >= combat.ScholarCombatSystem.MAX_MANA ? new Color(252, 224, 114) : new Color(188, 178, 255));
        g2.setFont(UIFont.bold(12f));
        UIFont.draw(g2, header, px + 12, py + 20, headCol, t.shadow);

        // Right-aligned live cast / reflect / overcharge state tag
        String stateTag = "";
        Color tagCol = t.textDim;
        if (sc.reflectFlashTicks > 0) {
            stateTag = "REFLECT!";
            tagCol = new Color(138, 245, 255);
        } else if (sc.isBarrierActive()) {
            stateTag = sc.isReflectWindowActive() ? "REFLECT" : "WARD";
            tagCol = new Color(138, 245, 255);
        } else if (sc.nextSkillOvercharged) {
            stateTag = "OVERCHG";
            tagCol = new Color(224, 168, 255);
        } else if (sc.comboStep > 0) {
            stateTag = "CAST " + sc.comboStep + "/3";
            tagCol = sc.comboStep == 3 ? new Color(252, 224, 114) : new Color(204, 164, 255);
        }
        if (!stateTag.isEmpty()) {
            int tw = g2.getFontMetrics().stringWidth(stateTag);
            UIFont.draw(g2, stateTag, px + panelW - 12 - tw, py + 20, tagCol, t.shadow);
        }

        // Mana / Astral Convergence progress bar
        int barX = px + 12;
        int barY = py + 26;
        int barW = panelW - 24;
        int barH = 10;
        g2.setColor(new Color(20, 18, 28, 225));
        g2.fillRoundRect(barX, barY, barW, barH, 4, 4);
        float fillRatio = sc.isAstralAuraActive()
                ? (sc.astralAuraTicks / (float) combat.ScholarCombatSystem.ASTRAL_AURA_DURATION)
                : (sc.mana / (float) combat.ScholarCombatSystem.MAX_MANA);
        int fillW = Math.round((barW - 2) * Math.max(0f, Math.min(1f, fillRatio)));
        if (fillW > 0) {
            Color barCol = sc.isAstralAuraActive()
                    ? new Color(252, 224, 114)
                    : (sc.mana >= combat.ScholarCombatSystem.MAX_MANA ? new Color(218, 148, 255) : new Color(128, 86, 232));
            g2.setColor(barCol);
            g2.fillRoundRect(barX + 1, barY + 1, fillW, barH - 2, 3, 3);
        }
        g2.setColor(t.alpha(t.edgeLight, 125));
        g2.drawRoundRect(barX, barY, barW, barH, 4, 4);

        // 2x3 Skill Slots (strict 2x integer icon scaling: 16x16 -> 32x32 inside 46x46 slots)
        String[] keys = {"U", "I", "O", "P", "H", "Y"};
        String[] icons = {
                "scholar_arcane_blink", "scholar_frost_nova", "scholar_ember_meteor",
                "scholar_chain_lightning", "scholar_arcane_barrier", "scholar_astral_convergence"
        };
        int[] cds = {sc.cdArcaneBlink, sc.cdFrostNova, sc.cdEmberMeteor, sc.cdChainLightning, sc.barrierCooldown, 0};
        int[] maxCds = {
                combat.ScholarCombatSystem.CD_ARCANE_BLINK,
                combat.ScholarCombatSystem.CD_FROST_NOVA,
                combat.ScholarCombatSystem.CD_EMBER_METEOR,
                combat.ScholarCombatSystem.CD_CHAIN_LIGHTNING,
                combat.ScholarCombatSystem.BARRIER_RELEASE_COOLDOWN,
                1
        };

        int slotPx = 46;
        int gapX = 12;
        int gapY = 8;
        int gridX = px + (panelW - (3 * slotPx + 2 * gapX)) / 2;
        int gridY = py + 44;

        Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        try {
            for (int i = 0; i < 6; i++) {
                int col = i % 3;
                int row = i / 3;
                int sx = gridX + col * (slotPx + gapX);
                int sy = gridY + row * (slotPx + gapY);

                boolean isUltimate = (i == 5);
                boolean isWardSlot = (i == 4);
                boolean activeGlow = (isWardSlot && sc.isBarrierActive())
                        || (isUltimate && (sc.mana >= combat.ScholarCombatSystem.MAX_MANA || sc.isAstralAuraActive()))
                        || (i < 4 && sc.nextSkillOvercharged && cds[i] == 0);

                UIChrome.slot(g2, t, sx, sy, slotPx, activeGlow);
                BufferedImage ic = combat.CombatSpriteBank.loadSkillIcon(icons[i]);
                if (ic != null) {
                    Composite oldC = g2.getComposite();
                    boolean dimmed = cds[i] > 0 || (isUltimate && sc.mana < combat.ScholarCombatSystem.MAX_MANA && !sc.isAstralAuraActive());
                    if (dimmed) {
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.42f));
                    }
                    g2.drawImage(ic, sx + (slotPx - 32) / 2, sy + (slotPx - 32) / 2, 32, 32, null);
                    g2.setComposite(oldC);
                }

                if (cds[i] > 0 && maxCds[i] > 0) {
                    float ratio = Math.min(1f, cds[i] / (float) maxCds[i]);
                    int ch = Math.round((slotPx - 4) * ratio);
                    g2.setColor(new Color(12, 14, 22, 165));
                    g2.fillRect(sx + 2, sy + slotPx - 2 - ch, slotPx - 4, ch);
                    if (cds[i] >= 12) {
                        String cdTxt = String.format("%.1f", cds[i] / 60.0);
                        g2.setFont(UIFont.bold(12f));
                        UIFont.drawCentered(g2, cdTxt, sx + slotPx / 2, sy + slotPx / 2 + 5, Color.WHITE, t.shadow);
                    }
                }

                g2.setFont(UIFont.bold(11f));
                UIFont.draw(g2, keys[i], sx + 4, sy + 12, activeGlow ? new Color(252, 224, 114) : t.textDim, t.shadow);

                if (activeGlow) {
                    g2.setColor(isWardSlot ? new Color(138, 245, 255) : new Color(216, 152, 255));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(sx + 1, sy + 1, slotPx - 2, slotPx - 2, 5, 5);
                }
            }
        } finally {
            if (oldInterp != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
            }
        }
    }

    /**
     * Compact 2x3 Wanderer Shadow Assassin Deck + Shadow Gauge docked cleanly at bottom-right
     * beside the 9-slot Hotbar in both Overworld (playState) and Mines (mineState).
     */
    public void drawWandererCombatHud() {
        if (gp.wandererCombat == null || !gp.wandererCombat.isWandererActive()) {
            return;
        }
        combat.WandererCombatSystem wc = gp.wandererCombat;
        UITheme t = currentTheme;

        // Crisp brief crimson-violet edge flash on Phantom Riposte
        if (gp.fighterCombat != null && gp.fighterCombat.vfx.riposteFlashOverlayTicks > 0) {
            float a = Math.min(0.32f, gp.fighterCombat.vfx.riposteFlashOverlayTicks * 0.065f);
            Composite oldC = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
            g2.setColor(new Color(255, 112, 158));
            g2.setStroke(new BasicStroke(10f));
            g2.drawRect(5, 5, gp.screenWidth - 10, gp.screenHeight - 10);
            g2.setComposite(oldC);
        }

        int panelW = 212;
        int panelH = 152;
        int px = gp.screenWidth - panelW - 14;
        int py = gp.screenHeight - panelH - 14;
        UIChrome.panel(g2, t, px, py, panelW, panelH);

        // Header + Shadow / Eclipse status badge
        String header = wc.isEclipseActive()
                ? String.format("ECLIPSE %.1fs", wc.eclipseTicks / 60.0)
                : (wc.shadow >= combat.WandererCombatSystem.MAX_SHADOW ? "SHADOW READY [Y]" : "SHADOW " + wc.shadow + "%");
        Color headCol = wc.isEclipseActive()
                ? new Color(252, 214, 114)
                : (wc.shadow >= combat.WandererCombatSystem.MAX_SHADOW ? new Color(255, 132, 168) : new Color(208, 162, 255));
        g2.setFont(UIFont.bold(12f));
        UIFont.draw(g2, header, px + 12, py + 20, headCol, t.shadow);

        // Right-aligned live flurry / riposte / stealth / empower state tag
        String stateTag = "";
        Color tagCol = t.textDim;
        if (wc.riposteFlashTicks > 0) {
            stateTag = "RIPOSTE!";
            tagCol = new Color(255, 118, 152);
        } else if (wc.isStealthed()) {
            stateTag = "STEALTH";
            tagCol = new Color(214, 168, 255);
        } else if (wc.isVeilActive()) {
            stateTag = wc.isRiposteWindowActive() ? "COUNTER" : "VEIL";
            tagCol = new Color(255, 142, 178);
        } else if (wc.nextSkillEmpowered) {
            stateTag = "EMPOWER";
            tagCol = new Color(252, 214, 114);
        } else if (wc.comboStep > 0) {
            stateTag = "HIT " + wc.comboStep + "/4";
            tagCol = wc.comboStep == 4 ? new Color(255, 124, 148) : new Color(224, 178, 255);
        }
        if (!stateTag.isEmpty()) {
            int tw = g2.getFontMetrics().stringWidth(stateTag);
            UIFont.draw(g2, stateTag, px + panelW - 12 - tw, py + 20, tagCol, t.shadow);
        }

        // Shadow / Eclipse progress bar
        int barX = px + 12;
        int barY = py + 26;
        int barW = panelW - 24;
        int barH = 10;
        g2.setColor(new Color(20, 14, 28, 225));
        g2.fillRoundRect(barX, barY, barW, barH, 4, 4);
        float fillRatio = wc.isEclipseActive()
                ? (wc.eclipseTicks / (float) combat.WandererCombatSystem.ECLIPSE_DURATION)
                : (wc.shadow / (float) combat.WandererCombatSystem.MAX_SHADOW);
        int fillW = Math.round((barW - 2) * Math.max(0f, Math.min(1f, fillRatio)));
        if (fillW > 0) {
            Color barCol = wc.isEclipseActive()
                    ? new Color(252, 214, 114)
                    : (wc.shadow >= combat.WandererCombatSystem.MAX_SHADOW ? new Color(245, 72, 118) : new Color(162, 68, 232));
            g2.setColor(barCol);
            g2.fillRoundRect(barX + 1, barY + 1, fillW, barH - 2, 3, 3);
        }
        g2.setColor(t.alpha(t.edgeLight, 125));
        g2.drawRoundRect(barX, barY, barW, barH, 4, 4);

        // 2x3 Skill Slots (strict 2x integer icon scaling: 16x16 -> 32x32 inside 46x46 slots)
        String[] keys = {"U", "I", "O", "P", "H", "Y"};
        String[] icons = {
                "wanderer_shadowstep", "wanderer_fan_of_knives", "wanderer_smoke_bomb",
                "wanderer_phantom_rush", "wanderer_shadow_veil", "wanderer_eclipse_assault"
        };
        int[] cds = {wc.cdShadowstep, wc.cdFanOfKnives, wc.cdSmokeBomb, wc.cdPhantomRush, wc.veilCooldown, 0};
        int[] maxCds = {
                combat.WandererCombatSystem.CD_SHADOWSTEP,
                combat.WandererCombatSystem.CD_FAN_OF_KNIVES,
                combat.WandererCombatSystem.CD_SMOKE_BOMB,
                combat.WandererCombatSystem.CD_PHANTOM_RUSH,
                combat.WandererCombatSystem.VEIL_RELEASE_COOLDOWN,
                1
        };

        int slotPx = 46;
        int gapX = 12;
        int gapY = 8;
        int gridX = px + (panelW - (3 * slotPx + 2 * gapX)) / 2;
        int gridY = py + 44;

        Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        try {
            for (int i = 0; i < 6; i++) {
                int col = i % 3;
                int row = i / 3;
                int sx = gridX + col * (slotPx + gapX);
                int sy = gridY + row * (slotPx + gapY);

                boolean isUltimate = (i == 5);
                boolean isVeilSlot = (i == 4);
                boolean activeGlow = (isVeilSlot && (wc.isVeilActive() || wc.isStealthed()))
                        || (isUltimate && (wc.shadow >= combat.WandererCombatSystem.MAX_SHADOW || wc.isEclipseActive()))
                        || (i < 4 && wc.nextSkillEmpowered && cds[i] == 0);

                UIChrome.slot(g2, t, sx, sy, slotPx, activeGlow);
                BufferedImage ic = combat.CombatSpriteBank.loadSkillIcon(icons[i]);
                if (ic != null) {
                    Composite oldC = g2.getComposite();
                    boolean dimmed = cds[i] > 0 || (isUltimate && wc.shadow < combat.WandererCombatSystem.MAX_SHADOW && !wc.isEclipseActive());
                    if (dimmed) {
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.42f));
                    }
                    g2.drawImage(ic, sx + (slotPx - 32) / 2, sy + (slotPx - 32) / 2, 32, 32, null);
                    g2.setComposite(oldC);
                }

                if (cds[i] > 0 && maxCds[i] > 0) {
                    float ratio = Math.min(1f, cds[i] / (float) maxCds[i]);
                    int ch = Math.round((slotPx - 4) * ratio);
                    g2.setColor(new Color(12, 14, 22, 165));
                    g2.fillRect(sx + 2, sy + slotPx - 2 - ch, slotPx - 4, ch);
                    if (cds[i] >= 12) {
                        String cdTxt = String.format("%.1f", cds[i] / 60.0);
                        g2.setFont(UIFont.bold(12f));
                        UIFont.drawCentered(g2, cdTxt, sx + slotPx / 2, sy + slotPx / 2 + 5, Color.WHITE, t.shadow);
                    }
                }

                g2.setFont(UIFont.bold(11f));
                UIFont.draw(g2, keys[i], sx + 4, sy + 12, activeGlow ? new Color(252, 224, 114) : t.textDim, t.shadow);

                if (activeGlow) {
                    g2.setColor(isVeilSlot ? new Color(214, 148, 255) : new Color(255, 112, 148));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(sx + 1, sy + 1, slotPx - 2, slotPx - 2, 5, 5);
                }
            }
        } finally {
            if (oldInterp != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
            }
        }
    }

    public void drawQuestLog() {
        UITheme t = currentTheme;
        int qx = questLogX;
        int qw = Math.max(questLogPanelWidth(), 484);
        int qh = (journalTab == 1)
                ? Math.max(questLogPanelHeight(), 436)
                : Math.max(questLogPanelHeight(), 368);
        int qy = Math.max(questLogY, keyHintsBottom + 12);
        if (journalTab == 1) {
            qy = Math.min(qy, gp.screenHeight - qh - 92);
        }

        UIChrome.panel(g2, t, qx, qy, qw, qh);

        UIChrome.slot(g2, t, qx + 16, qy + 16, 38, false);
        UIChrome.iconCentered(g2, "scroll", qx + 23, qy + 23, 24);

        g2.setFont(UIFont.bold(19f));
        UIFont.draw(g2, "JOURNAL", qx + 62, qy + 41, t.text, t.shadow);

        // Tabs: Quests | Skills | Notes | Slayer (4 compact tabs cleanly aligned right of title)
        String[] tabNames = {"QUESTS", "SKILLS", "NOTES", "SLAYER"};
        int tw = 62;
        int tabStep = 64;
        int tabX = qx + qw - (tabNames.length * tabStep) - 14;
        for (int ti = 0; ti < tabNames.length; ti++) {
            boolean sel = (ti == journalTab);
            UIChrome.slotRect(g2, t, tabX + ti * tabStep, qy + 18, tw, 28);
            if (sel) {
                g2.setColor(t.accent);
                g2.fillRect(tabX + ti * tabStep + 2, qy + 43, tw - 4, 3);
            }
            g2.setFont(UIFont.bold(11f));
            UIFont.drawCentered(g2, tabNames[ti], tabX + ti * tabStep + tw / 2, qy + 37,
                    sel ? t.accentLight : t.textDim, t.shadow);
        }

        UIChrome.divider(g2, t, qx + 18, qy + 62, qw - 36);

        if (journalTab == 0) {
            int count = gp.player.activeQuests.size();
            if (count > 0 && questSlotRow >= count) {
                questSlotRow = count - 1;
            }
            int visible = Math.min(3, count);
            int start = count <= 3 ? 0 : Math.max(0, Math.min(questSlotRow - 1, count - 3));

            if (count == 0) {
                UIChrome.iconCentered(g2, "scroll", qx + qw / 2 - 24, qy + 92, 48);
                g2.setFont(UIFont.bold(20f));
                UIFont.drawCentered(g2, "No active quests", qx + qw / 2, qy + 184, t.text, t.shadow);
                g2.setFont(UIFont.at(15f));
                UIFont.drawCentered(g2, "Talk to villagers or press [D] for Skills & Notes.",
                        qx + qw / 2, qy + 212, t.textDim, t.shadow);
            } else {
                int rowX = qx + 16;
                int rowW = qw - 32;
                int rowH = 76;
                int gap = 6;
                int ry = qy + 72;

                for (int i = start; i < start + visible; i++) {
                    Quest quest = gp.player.activeQuests.get(i);
                    boolean selected = i == questSlotRow;
                    boolean complete = quest.getState() == Quest.COMPLETED;

                    if (selected) {
                        UIChrome.slotRect(g2, t, rowX, ry, rowW, rowH);
                        g2.setColor(t.accent);
                        g2.fillRect(rowX, ry + 6, 4, rowH - 12);
                    } else {
                        g2.setColor(t.alpha(t.edgeLight, 45));
                        g2.fillRect(rowX, ry + rowH, rowW, 2);
                    }

                    g2.setFont(UIFont.fit(g2, quest.getName(), rowW - 52, 19f, 15f, true));
                    UIFont.draw(g2, quest.getName(), rowX + 14, ry + 26,
                            selected ? t.accentLight : t.text, t.shadow);

                    if (complete) {
                        UIChrome.iconCentered(g2, "check", rowX + rowW - 28, ry + 10, 16);
                    }

                    String progress = quest.getProgressText().replace("\n", "  ");
                    g2.setFont(UIFont.fit(g2, progress, rowW - 28, 15f, 12f, false));
                    UIFont.draw(g2, progress, rowX + 14, ry + 48,
                            complete ? t.accent : t.textDim, t.shadow);

                    if (selected) {
                        String reward = "REWARD  " + quest.getExpReward() + " EXP  •  "
                                + quest.getCoinReward() + " COIN";
                        g2.setFont(UIFont.at(13f));
                        UIFont.draw(g2, reward, rowX + 14, ry + 66, t.accent, t.shadow);
                    }
                    ry += rowH + gap;
                }
            }
        } else if (journalTab == 1) {
            // Top Daily Luck & Stardrop Summary Banner
            int boxY = qy + 68;
            UIChrome.slotRect(g2, t, qx + 16, boxY, qw - 32, 54);
            if (gp.luck != null) {
                BufferedImage lIcon = objectclass.PixelArtIcons.get(gp.luck.getIconKey(), 36);
                g2.drawImage(lIcon, qx + 22, boxY + 9, 36, 36, null);
                String luckHdr = "Luck: " + gp.luck.getTitle() + " (" + gp.luck.getLuckPercentText() + ")";
                g2.setFont(UIFont.fit(g2, luckHdr, qw - 252, 13f, 10f, true));
                UIFont.draw(g2, luckHdr, qx + 64, boxY + 24, gp.luck.getColor(), t.shadow);
                g2.setFont(UIFont.fit(g2, gp.luck.getForecastText(), qw - 254, 11f, 9f, false));
                UIFont.draw(g2, gp.luck.getForecastText(), qx + 64, boxY + 42, t.textDim, t.shadow);
            }
            int starX = qx + qw - 180;
            g2.setColor(t.alpha(t.edgeLight, 140));
            g2.fillRect(starX - 8, boxY + 8, 1, 38);
            BufferedImage starIcon = objectclass.PixelArtIcons.get("stardrop", 32);
            g2.drawImage(starIcon, starX, boxY + 11, 32, 32, null);
            int starCount = gp.professions != null ? gp.professions.stardropsConsumed : 0;
            String starStr = "Stardrops: " + starCount + " of " + systems.ProfessionSystem.MAX_STARDROPS;
            g2.setFont(UIFont.fit(g2, starStr, 128, 12f, 10f, true));
            UIFont.draw(g2, starStr, starX + 36, boxY + 24, new Color(228, 168, 255), t.shadow);
            g2.setFont(UIFont.at(12f));
            UIFont.draw(g2, "Max EN: " + gp.player.maxStamina, starX + 36, boxY + 42,
                    new Color(165, 250, 165), t.shadow);

            int ry = qy + 144;
            for (int s = 0; s < systems.SkillSystem.SKILL_COUNT; s++) {
                String sName = systems.SkillSystem.SKILL_NAMES[s];
                int lv = gp.player.skills.getLevel(s);
                int curXp = gp.player.skills.getXp(s);
                int floorXp = gp.player.skills.getCurrentLevelFloorXp(s);
                int nextXp = gp.player.skills.getNextLevelXp(s);
                float ratio = (lv >= systems.SkillSystem.MAX_LEVEL) ? 1f
                        : Math.max(0f, Math.min(1f, (curXp - floorXp) / (float) Math.max(1, nextXp - floorXp)));

                BufferedImage crest = objectclass.PixelArtIcons.get(
                        systems.ProfessionSystem.crestForSkill(s), 24);
                g2.drawImage(crest, qx + 18, ry - 6, 24, 24, null);

                String sLbl = sName + "  Lv " + lv;
                g2.setFont(UIFont.bold(15f));
                UIFont.draw(g2, sLbl, qx + 48, ry + 4, t.text, t.shadow);
                int lblW = g2.getFontMetrics().stringWidth(sLbl);

                String xpLabel = curXp + " of " + nextXp + " XP";
                g2.setFont(UIFont.at(12f));
                int xw = g2.getFontMetrics().stringWidth(xpLabel);
                UIFont.draw(g2, xpLabel, qx + qw - 20 - xw, ry + 4, t.textDim, t.shadow);

                if (gp.professions != null) {
                    boolean pend5 = lv >= 5 && gp.professions.getLevel5(s).isEmpty();
                    boolean pend10 = lv >= 10 && !gp.professions.getLevel5(s).isEmpty()
                            && gp.professions.getLevel10(s).isEmpty();
                    String badge = (pend5 || pend10)
                            ? "[P] CHOOSE PROFESSION!"
                            : gp.professions.getChosenBadgeText(s);
                    int badgeX = qx + 48 + lblW + 8;
                    int availW = (qx + qw - 20 - xw - 8) - badgeX;
                    if (!badge.isEmpty() && availW > 42) {
                        g2.setFont(UIFont.fit(g2, badge, availW, 11f, 9f, true));
                        UIFont.draw(g2, badge, badgeX, ry + 4,
                                (pend5 || pend10) ? new Color(228, 168, 255) : new Color(255, 224, 92),
                                t.shadow);
                    }
                }

                int bx = qx + 48;
                int by = ry + 11;
                int bw = qw - 68;
                g2.setColor(new Color(22, 24, 30, 215));
                g2.fillRoundRect(bx, by, bw, 10, 5, 5);
                int fw = Math.round((bw - 4) * ratio);
                if (fw > 0) {
                    g2.setColor(t.accent);
                    g2.fillRoundRect(bx + 2, by + 2, fw, 6, 4, 4);
                }
                ry += 50;
            }
        } else if (journalTab == 2) {
            int ry = qy + 76;
            for (systems.FieldJournal.Entry entry : gp.player.fieldJournal.getEntries()) {
                if (ry + 58 > qy + qh - 28) break;
                UIChrome.slotRect(g2, t, qx + 16, ry, qw - 32, 58);
                g2.setFont(UIFont.bold(15f));
                UIFont.draw(g2, entry.title, qx + 26, ry + 20,
                        entry.isCompleted() ? new Color(150, 248, 150) : t.accentLight, t.shadow);
                String status = entry.statusLabel();
                g2.setFont(UIFont.bold(13f));
                int sw = g2.getFontMetrics().stringWidth(status);
                UIFont.draw(g2, status, qx + qw - 26 - sw, ry + 20,
                        entry.isCompleted() ? new Color(150, 248, 150) : t.textDim, t.shadow);
                g2.setFont(UIFont.fit(g2, entry.example, qw - 52, 13f, 11f, false));
                UIFont.draw(g2, entry.example, qx + 26, ry + 44, t.textDim, t.shadow);
                ry += 62;
            }
        } else if (gp.guild != null) {
            int ry = qy + 72;
            for (guild.MonsterSlayerGuild.SlayerGoal g : gp.guild.getGoals()) {
                UIChrome.slotRect(g2, t, qx + 16, ry, qw - 32, 40);
                BufferedImage rIcon = objectclass.PixelArtIcons.get(g.iconKey, 28);
                g2.drawImage(rIcon, qx + 22, ry + 6, 28, 28, null);
                g2.setFont(UIFont.bold(13f));
                Color titleCol = g.claimed ? new Color(148, 246, 152)
                        : (g.isReadyToClaim() ? new Color(255, 224, 86) : t.text);
                UIFont.draw(g2, g.title, qx + 58, ry + 18, titleCol, t.shadow);
                String st = g.claimed ? "CLAIMED"
                        : (g.isReadyToClaim() ? "CLAIM AT GUILD!" : (g.progress + " / " + g.target));
                g2.setFont(UIFont.bold(12f));
                int sw = g2.getFontMetrics().stringWidth(st);
                UIFont.draw(g2, st, qx + qw - 26 - sw, ry + 18,
                        g.claimed ? new Color(148, 246, 152) : (g.isReadyToClaim() ? new Color(255, 224, 86) : t.textDim),
                        t.shadow);
                // Crisp mini progress bar
                int bx = qx + 58, by = ry + 25, bw = qw - 86;
                g2.setColor(new Color(22, 24, 30, 215));
                g2.fillRect(bx, by, bw, 8);
                int fw = Math.round((bw - 2) * Math.min(1f, g.progress / (float) Math.max(1, g.target)));
                if (fw > 0) {
                    g2.setColor(g.claimed ? new Color(118, 228, 128) : (g.isReadyToClaim() ? new Color(255, 214, 72) : t.accent));
                    g2.fillRect(bx + 1, by + 1, fw, 6);
                }
                ry += 44;
            }
        }

        boolean hasPendingProf = (journalTab == 1 && gp.professions != null
                && gp.professions.hasPendingChoice(gp.player));
        g2.setFont(UIFont.at(13f));
        UIFont.draw(g2, hasPendingProf
                        ? "[A-D] TAB   [P] CHOOSE PROFESSION   [Q] CLOSE"
                        : "[A-D] TAB   [F] CRAFT SNACK   [Q] CLOSE",
                qx + 18, qy + qh - 14,
                hasPendingProf ? new Color(255, 224, 92) : t.textDim, t.shadow);
    }
    public void toggleQuestLog() {
        showQuestLog = !showQuestLog;
    }
    private int centerTextX(String text, int startX, int width) {
        int textLength = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        return startX + (width - textLength) / 2;
    }
    public void checkQnAAnswer() {
        if (isDamagePitQnA) {
            handleDamagePitAnswer();
            return;
        }
        if (currentQnAMonster == null) {
            gp.ui.addMessage("Error: No monster linked to this QnA." , Color.RED);
            gp.gameState = gp.playState;
            return;
        }

        gp.player.faceEntity(currentQnAMonster);

        if (selectedAnswerIndex == correctAnswerIndex) {
            handleCorrectAnswer();
        } else {
            handleIncorrectAnswer();
        }
    } 
    private void handleCorrectAnswer(){  
        gp.player.attacking = true;
        gp.player.spriteCounter = 0;
        gp.gameState = gp.qnaPauseState;
        CorrectAnswer += 1;
        System.out.println("Correct Answer: "+ CorrectAnswer);
        new java.util.Timer().schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                int damage = gp.player.attack - currentQnAMonster.defense;
                if (damage < 0) damage = 0;
                currentQnAMonster.life -= damage;
                currentQnAMonster.invincible = true;
                currentQnAMonster.hpBarOn = true;
                currentQnAMonster.damageReaction();
               

                applyShakeEffect(currentQnAMonster, 5, 100);

                new java.util.Timer().schedule(new java.util.TimerTask() {
                    @Override
                    public void run() {
                        currentQnAMonster.invincible = false;
                    }
                }, 800);

                if (currentQnAMonster.life <= 0) {
                    handleMonsterDefeat();
                } else {
                    gp.gameState = gp.qnaState;
                    askNextQuestion();
                }
                
                
                addMessage("Correct! You dealt " + damage + " damage!" , Color.WHITE);
             
            }
        }, 400);
        
    }
    private void handleMonsterDefeat() {
        currentQnAMonster.dying = true;
        addMessage("You killed the " + currentQnAMonster.name + "!", Color.WHITE);
        monsterDefeatedCounter += 1;
        System.out.println("Monster defeat: " + monsterDefeatedCounter);

        if (currentQnAMonster.type == currentQnAMonster.type_winterAssasin && !currentQnAMonster.deathCounted) {
            for (Quest quest : gp.player.activeQuests) {
                quest.addMonsterDefeat(currentQnAMonster.type);
            }
            currentQnAMonster.deathCounted = true;
        }

        if (gp.player.expBuffActive) {
            gp.player.gainExperience(currentQnAMonster.exp);
        } else {
            gp.ui.addMessage("Gained " + currentQnAMonster.exp + " EXP!", Color.WHITE);
            gp.player.exp += currentQnAMonster.exp;
            gp.player.checkLevelUp();
        }

        currentQnAMonster.alive = false;
        gp.player.onEnemySlain(currentQnAMonster, null, false);

        new java.util.Timer().schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                if (currentQnAMonster != null) {
                    currentQnAMonster.dying = false;
                    currentQnAMonster.checkDrop();
                }
                endQnABattle();
            }
        }, 700);

        if (gp.currentMap == 6) {
            gp.playMusic(3);
        } else if (gp.currentMap == 7) {
            gp.playMusic(4);
        } else if (gp.currentMap == 8) {
            gp.playMusic(5);
        } else if (gp.currentMap == 9) {
            gp.playMusic(6);
        } else if (gp.currentMap == 10) {
            gp.playMusic(7);
        }

        if (currentQnAMonster != null && (
            "Boss_Forest".equals(currentQnAMonster.name) ||
            "Boss_Winter".equals(currentQnAMonster.name) ||
            "Boss_Cave".equals(currentQnAMonster.name) ||
            "Boss_Cliff".equals(currentQnAMonster.name) ||
            "Boss_Desert".equals(currentQnAMonster.name))) {
            gp.defeatEffect = new BossDefeatEffect(
                (int) currentQnAMonster.worldx,
                (int) currentQnAMonster.worldy,
                gp.PlayerTileSize * 4,
                gp.PlayerTileSize * 4
            );
            gp.defeatEffect.start();
        }
    }
   //MODIFIED 5-10-2025(WARREN)
    private void handleIncorrectAnswer() {
        gp.playSE(11);
        gp.gameState = gp.qnaPauseState;

        final int originalX = (int)currentQnAMonster.worldx;
        final int originalY = (int)currentQnAMonster.worldy;
        currentQnAMonster.attacking = true;
        currentQnAMonster.spriteCounter = 0;

        if (currentQnAMonster.type == currentQnAMonster.type_Orc || 
            currentQnAMonster.type == currentQnAMonster.type_orcWarrior ||
            currentQnAMonster.type == currentQnAMonster.type_winterWarrior ||
            currentQnAMonster.type == currentQnAMonster.type_winterAssasin ||
            currentQnAMonster.type == currentQnAMonster.type_Skeleton ||
            currentQnAMonster.type == currentQnAMonster.type_SkeletonWarrior ||
            currentQnAMonster.type == currentQnAMonster.type_Zombie ||
            currentQnAMonster.type == currentQnAMonster.type_ZombieWarrior ||
            currentQnAMonster.type == currentQnAMonster.type_Reptile || 
            currentQnAMonster.type == currentQnAMonster.type_ReptileWarrior) {
            animateMonsterAttack(originalX, originalY);
        } else if (currentQnAMonster.type == currentQnAMonster.type_boss) {
            
        }

    }
    //MODIFIED 5-10-2025(WARREN)
    public void applyMonsterDamage(Entity monster) {
        int damage = monster.attack - gp.player.defense;
        if (damage < 0) damage = 0;
        gp.player.life -= damage;
        gp.player.invincible = true;
        gp.player.hpBarOn = true;
        addMessage("Wrong! You took " + damage + " damage!", Color.RED);
        applyShakeEffect(gp.player, 5, 100);

        new java.util.Timer().schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                gp.player.invincible = false;
                gp.player.hpBarOn = false;
            }
        }, 600);
    }
    //MODIFIED 5-10-2025(WARREN)
    private void animateMonsterAttack(final int originalX, final int originalY) {
        final int moveDistance = gp.PlayerTileSize / 2;
        final int dx, dy;
        switch (currentQnAMonster.direction) {
            case "up":    dx = 0;  dy = -1; break;
            case "down":  dx = 0;  dy = 1;  break;
            case "left":  dx = -1; dy = 0;  break;
            case "right": dx = 1;  dy = 0;  break;
            default:      dx = 0;  dy = 0;  break;
        }

        final int totalSteps = 5;
        final int delayPerStep = 50;

        for (int step = 1; step <= totalSteps; step++) {
            final int currentStep = step;
            new java.util.Timer().schedule(new java.util.TimerTask() {
                @Override
                public void run() {
                    int stepDistance = (moveDistance * currentStep) / totalSteps;
                    currentQnAMonster.worldx = originalX + (dx * stepDistance);
                    currentQnAMonster.worldy = originalY + (dy * stepDistance);
                }
            }, delayPerStep * step);
        }

        new java.util.Timer().schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                applyMonsterDamage(currentQnAMonster);
            }
        }, delayPerStep * (totalSteps + 1));

        for (int step = 1; step <= totalSteps; step++) {
            final int currentStep = step;
            new java.util.Timer().schedule(new java.util.TimerTask() {
                @Override
                public void run() {
                    int stepDistance = moveDistance - ((moveDistance * currentStep) / totalSteps);
                    currentQnAMonster.worldx = originalX + (dx * stepDistance);
                    currentQnAMonster.worldy = originalY + (dy * stepDistance);
                }
            }, delayPerStep * (totalSteps + 2 + step));
        }

        new java.util.Timer().schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                currentQnAMonster.worldx = originalX;
                currentQnAMonster.worldy = originalY;
                currentQnAMonster.attacking = false;

                if (gp.player.life <= 0) {
                    endQnABattle();
                } else {
                    gp.gameState = gp.qnaState;
                    askNextQuestion();
                }
            }
        }, delayPerStep * (totalSteps * 2 + 3));
    }
    private void applyShakeEffect(Entity entity, int intensity, int duration) {
        if (entity == null) return;

        final java.util.Timer shakeTimer = new java.util.Timer();
        final int shakeSteps = 6;
        final int stepDelay = duration / shakeSteps;
        final int intensityMultiplier = 3;
        java.util.Random random = new java.util.Random();

        for (int i = 0; i < shakeSteps; i++) {
            final int step = i;
            shakeTimer.schedule(new java.util.TimerTask() {
                @Override
                public void run() {
                    if (entity != null && !entity.dying) {
                        if (step % 2 == 0) {
                            entity.shakeOffsetX = random.nextInt(intensity * intensityMultiplier * 2) - (intensity * intensityMultiplier);
                            entity.shakeOffsetY = random.nextInt(intensity * intensityMultiplier * 2) - (intensity * intensityMultiplier);
                        } else {
                            entity.shakeOffsetX = 0;
                            entity.shakeOffsetY = 0;
                        }
                    } else {
                        shakeTimer.cancel();
                    }
                }
            }, stepDelay * i);
        }

        // Final reset
        shakeTimer.schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                if (entity != null && !entity.dying) {
                    entity.shakeOffsetX = 0;
                    entity.shakeOffsetY = 0;
                }
            }
        }, duration);
    }
    public void endQnABattle() {
        currentQnASystem = null;
        gp.gameState = gp.playState;
        gp.player.collisionCooldown = false;
        new java.util.Timer().schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                currentQnAMonster = null;
            }
        }, 1500); 
    }
    public void openDamagePitQnA(int playerX, int playerY, int currentMap) {
        if(gp.PlayerTileSize != 64) {
            gp.startZoom(gp.PlayerTileSize + 16);
        }
        isDamagePitQnA = true;
        respawnX = playerX;
        respawnY = playerY;
        respawnMap = currentMap;

        switch(currentMap) {
            case 0: // Main map
                respawnX = 7 * gp.PlayerTileSize;
                respawnY = 10 * gp.PlayerTileSize;
                break;
            case 1: // Second map
                respawnX = 12 * gp.PlayerTileSize;
                respawnY = 13 * gp.PlayerTileSize;
                break;
            case 2: // Extension map
                respawnX = 24 * gp.PlayerTileSize;
                respawnY = 47 * gp.PlayerTileSize;
                break;
            case 3: // Winter map
                respawnX = 45 * gp.PlayerTileSize;
                respawnY = 48 * gp.PlayerTileSize;
                break;
            case 4: // Other map
                respawnX = 24 * gp.PlayerTileSize;
                respawnY = 30 * gp.PlayerTileSize;
                break;
        }

        pitCircleRadius = 10;
        expandingCircle = true;

        currentQnASystem = new QnASystem(gp.currentMap);
        askNextQuestion();
        gp.gameState = gp.pitQnAState;
        addMessage("You're falling into a pit!" , Color.RED);
        addMessage("Answer correctly to escape!" , Color.RED);
    }
    private void handleDamagePitAnswer() {
        if (selectedAnswerIndex == correctAnswerIndex) {
            addMessage("Correct! You avoided the pit!" , Color.WHITE);

            gp.startZoom(gp.PlayerTileSize - 16);
            isDamagePitQnA = false;
            gp.gameState = gp.playState;
        } else {
            gp.playSE(12);
            addMessage("Wrong! You fell into the pit!" , Color.RED);
            gp.startZoom(gp.PlayerTileSize - 16);
            isTransitioning = true;
            transitionCircleRadius = 0;
            transitionAlpha = 0;

            gp.player.life -= 1;
            gp.player.invincible = true;
        }
    }
    public void updatePitCircle() {
        if (isDamagePitQnA) {
            if (expandingCircle) {
                pitCircleRadius += 2;
                if (pitCircleRadius >= maxPitCircleRadius) {
                    expandingCircle = false;
                }
            } else {
                pitCircleRadius -= 1;
                if (pitCircleRadius <= 10) {
                    expandingCircle = true;
                }
            }
        }
    }
    public void updateTransition() {
        if (isTransitioning) {
            transitionCircleRadius += 15;

            int shakeIntensity = Math.max(1, Math.min(10, transitionCircleRadius / 20));

            if (shakeIntensity > 0) {
                transitionShakeX = transitionRandom.nextInt(shakeIntensity * 2 + 1) - shakeIntensity;
                transitionShakeY = transitionRandom.nextInt(shakeIntensity * 2 + 1) - shakeIntensity;
            } else {
                transitionShakeX = 0;
                transitionShakeY = 0;
            }

            if (transitionCircleRadius > MAX_TRANSITION_RADIUS / 2) {
                transitionAlpha = Math.min(255, transitionAlpha + 10);
            }

            if (transitionAlpha >= 255) {
                gp.currentMap = respawnMap;
                gp.player.worldx = respawnX;
                gp.player.worldy = respawnY;
                gp.player.direction = "down";

                new java.util.Timer().schedule(new java.util.TimerTask() {
                    @Override
                    public void run() {
                        fadeOutTransition();
                    }
                }, 500);

                transitionAlpha = 255;
            }
        }
    }
    //Modified part 2 trap with effect under the players feet
    //Modified part 2 trap with effect under the players feet
    private void fadeOutTransition() {
        new java.util.Timer().scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                transitionAlpha -= 5;

                if (transitionAlpha <= 0) {
                    transitionAlpha = 0;
                    isTransitioning = false;
                    isDamagePitQnA = false;
                    gp.gameState = gp.playState;

                    gp.player.invincible = false;

                    this.cancel();
                }
            }
        }, 0, 30);// Update every 30ms
    }
    //Modified part 2 trap with effect under the players feet
    //Modified part 2 trap with effect under the players feet
    public void drawTransitionEffect(Graphics2D g2) {
        if (!isTransitioning) return;

        AffineTransform originalTransform = g2.getTransform();

        // Apply screen shake if circle is growing
        if (transitionCircleRadius < MAX_TRANSITION_RADIUS) {
            g2.translate(transitionShakeX, transitionShakeY);
        }

        int playerX = (int)gp.player.screenX + gp.PlayerTileSize / 2;
        int playerY = (int)gp.player.screenY + gp.PlayerTileSize / 2;

        int circleAlpha = Math.min(200, Math.max(0, transitionCircleRadius));
        g2.setColor(new Color(0, 0, 0, circleAlpha));
        g2.fillOval(playerX - transitionCircleRadius, 
                    playerY - transitionCircleRadius, 
                    transitionCircleRadius * 2, 
                    transitionCircleRadius * 2);

        if (transitionCircleRadius < MAX_TRANSITION_RADIUS / 2) {
            g2.setColor(new Color(50, 30, 10));
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(playerX - transitionCircleRadius, 
                        playerY - transitionCircleRadius, 
                        transitionCircleRadius * 2, 
                        transitionCircleRadius * 2);
        }

        int fadeAlpha = Math.min(255, Math.max(0, transitionAlpha));
        if (fadeAlpha > 0) {
            g2.setColor(new Color(0, 0, 0, fadeAlpha));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        }

        g2.setTransform(originalTransform);
    }
    //Modified part 2 trap with effect under the players feet
    //Modified part 2 trap with effect under the players feet
    public void drawDamagePitEffect(Graphics2D g2) {
        if (!isDamagePitQnA) return;

        int playerX = (int)gp.player.screenX + gp.PlayerTileSize / 2;
        int playerY = (int)gp.player.screenY + gp.PlayerTileSize / 2;

        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillOval(playerX - pitCircleRadius, playerY + gp.PlayerTileSize/4, 
                   pitCircleRadius * 2, pitCircleRadius);

        RadialGradientPaint pitGradient = new RadialGradientPaint(
            new Point(playerX, playerY + gp.PlayerTileSize/4),
            pitCircleRadius,
            new float[]{0.2f, 0.7f, 1f},
            new Color[]{
                new Color(0, 0, 0, 200),
                new Color(20, 10, 5, 150),
                new Color(50, 30, 10, 100)
            }
        );
        g2.setPaint(pitGradient);
        g2.fillOval(playerX - pitCircleRadius, playerY + gp.PlayerTileSize/4, 
                   pitCircleRadius * 2, pitCircleRadius);

        g2.setColor(new Color(50, 30, 10));
        g2.drawOval(playerX - pitCircleRadius, playerY + gp.PlayerTileSize/4, 
                   pitCircleRadius * 2, pitCircleRadius);

        drawPitParticles(g2, playerX, playerY);
    }
    //Modified part 2 trap with effect under the players feet
    //Modified part 2 trap with effect under the players feet
    private void drawPitParticles(Graphics2D g2, int centerX, int centerY) {
        long currentTime = System.currentTimeMillis();

        for (int i = 0; i < 10; i++) {
            int particleX = centerX + (int)(Math.sin(currentTime * 0.001 + i) * (pitCircleRadius / 2));
            int particleY = centerY + gp.PlayerTileSize/4 - (int)((currentTime * 0.05 + i * 50) % (pitCircleRadius * 1.5));
            
            if (particleY > centerY - pitCircleRadius) {
                int opacity = 255 - (int)(255 * (centerY - particleY) / (pitCircleRadius * 1.5));
                if (opacity < 0) opacity = 0;
                if (opacity > 255) opacity = 255;

                g2.setColor(new Color(100, 70, 30, opacity));
                g2.fillOval(particleX, particleY, 3, 3);
            }
        }
    }
    //Modified part 2 trap with effect under the players feet 
    public void drawTransition(){
        counter++;
        g2.setColor(new Color(0, 0, 0, counter * 4 ));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        
        if(counter == 50){
            counter = 0;
            gp.gameState = gp.playState;
            gp.currentMap = gp.ehandler.tempMap;
            gp.player.worldx = gp.PlayerTileSize * gp.ehandler.tempCol;
            gp.player.worldy = gp.PlayerTileSize * gp.ehandler.tempRow;
            gp.ehandler.previousEventX = (int)gp.player.worldx;
            gp.ehandler.previousEventY = (int)gp.player.worldy;
            gp.changeArea();
        }
    }
    public void drawQnAScreen() {
        if (currentQuestion == null || currentChoices == null || currentChoices.length == 0) {
            return;
        }

        int playerX = (int) gp.player.screenX + gp.PlayerTileSize / 2;
        int playerY = (int) gp.player.screenY + gp.PlayerTileSize / 2;
        int radius = gp.PlayerTileSize * 3;

        RadialGradientPaint playerSpotlight = new RadialGradientPaint(
                new Point(playerX, playerY),
                radius,
                new float[]{0f, 0.7f, 1f},
                new Color[]{
                        new Color(255, 255, 255, 0),
                        new Color(0, 0, 0, 50),
                        new Color(0, 0, 0, 150)
                }
        );
        g2.setPaint(playerSpotlight);
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        drawQuizPanel("KNOWLEDGE TRIAL", currentQuestion, currentChoices, true);
    }
    public void drawGameOverScreen() {
        if (gp.gameState == gp.gameOverState) {
            updateGlow();
            UITheme t = currentTheme;

            g2.setColor(new Color(0, 0, 0, 190));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

            int w = 480;
            int h = 420;
            int x = (gp.screenWidth - w) / 2;
            int y = 168;

            UIChrome.panel(g2, t, x, y, w, h);
            UIChrome.iconCentered(g2, "skull", x + w / 2 - 32, y + 24, 64);

            g2.setFont(UIFont.bold(48f));
            UIFont.drawCentered(g2, "GAME OVER", x + w / 2, y + 148, t.accent, t.shadow);
            g2.setFont(UIFont.at(20f));
            UIFont.drawCentered(g2, "You were defeated!", x + w / 2, y + 184, t.textDim, t.shadow);
            UIChrome.divider(g2, t, x + 40, y + 202, w - 80);

            UIChrome.button(g2, t, x + 110, y + 224, w - 220, 50, "Retry", commandNum == 0, true);
            UIChrome.button(g2, t, x + 110, y + 288, w - 220, 50, "Quit Game", commandNum == 1, true);

            g2.setFont(UIFont.at(14f));
            UIFont.drawCentered(g2, "ENTER TO SELECT", x + w / 2, y + h - 18, t.textDim, t.shadow);
        }
    }
    public void drawSleepScreen(){
        counter++;
        if(counter < 120){
            gp.eManager.lighting.filterAlpha += 0.01f;
            if(gp.eManager.lighting.filterAlpha > 1f){
                gp.eManager.lighting.filterAlpha = 1f;
            }
        } 
        if(counter >= 120){
            gp.eManager.lighting.filterAlpha -= 0.01f;
            if(gp.eManager.lighting.filterAlpha <= 0){
                gp.eManager.lighting.filterAlpha = 0f;
                counter = 0;
                gp.advanceDay(false);
                gp.gameState = gp.playState;
                gp.player.getPlayerImage(pendingUserCharacter);
            }
        }
    }
    public void drawTradeScreen(){
        switch(subState){
            case 0: trade_select(); break;
            case 1: trade_buy(); break;
            case 2: trade_sell(); break;
        }
        gp.keyH.enterPressed = false;
    }
    public void trade_select() {
        drawDialogueScreen();
        UITheme t = currentTheme;
        int x = 96;
        int y = 280;
        int width = 232;
        int height = 216;

        UIChrome.panel(g2, t, x, y, width, height);
        g2.setFont(UIFont.bold(18f));
        UIFont.draw(g2, "MERCHANT", x + 20, y + 34, t.accent, t.shadow);
        UIChrome.divider(g2, t, x + 20, y + 44, width - 40);

        String[] options = {"Buy", "Sell", "Leave"};
        for (int i = 0; i < options.length; i++) {
            UIChrome.button(g2, t, x + 16, y + 58 + i * 50, width - 32, 42,
                    options[i], commandNum == i, true);
        }

        if (gp.keyH.enterPressed) {
            if (commandNum == 0) {
                subState = 1;
            } else if (commandNum == 1) {
                subState = 2;
            } else {
                commandNum = 0;
                gp.gameState = gp.dialoguestate;
                currentdialogue = "Come again, My dear Friend!";
            }
        }
    }
    public void trade_buy() {
        drawInventory(gp.player, false, gp.PlayerTileSize * 6 + 24);
        drawInventory(npc, true, gp.PlayerTileSize);

        UITheme t = currentTheme;
        drawTradeFooter(t, "Back", gp.player.coin);

        int itemIndex = getItemIndexonSlot(npcSlotCol, npcSlotRow);
        if (itemIndex < npc.inventory.size()) {
            drawPriceTag(t, npc.inventory.get(itemIndex).price);

            if (gp.keyH.enterPressed) {
                if (npc.inventory.get(itemIndex).price > gp.player.coin) {
                    subState = 0;
                    gp.gameState = gp.dialoguestate;
                    currentdialogue = "You need more coin to buy that!";
                    drawDialogueScreen();
                } else if (gp.player.canObtainItem(npc.inventory.get(itemIndex))) {
                    gp.player.coin -= npc.inventory.get(itemIndex).price;
                } else {
                    subState = 0;
                    gp.gameState = gp.dialoguestate;
                    currentdialogue = "You cannot carry anymore items!";
                }
            }
        }
    }

    public void trade_sell() {
        drawInventory(gp.player, true, gp.PlayerTileSize * 6 + 24);

        UITheme t = currentTheme;
        drawTradeFooter(t, "Back", gp.player.coin);

        int itemIndex = getItemIndexonSlot(playerSlotCol, playerSlotRow);
        if (itemIndex < gp.player.inventory.size()) {
            int price = gp.player.inventory.get(itemIndex).price / 2;
            drawPriceTag(t, price);

            if (gp.keyH.enterPressed) {
                Entity sold = gp.player.inventory.get(itemIndex);
                if (sold == gp.player.currentWeapon
                        || sold == gp.player.currentShield
                        || sold == gp.player.currentArmor
                        || sold == gp.player.currentHeadgear
                        || sold == gp.player.currentRing1
                        || sold == gp.player.currentRing2) {
                    commandNum = 0;
                    subState = 0;
                    gp.gameState = gp.dialoguestate;
                    currentdialogue = "You cannot sell an equipped item!";
                    trade_sell();
                } else {
                    if (sold.amount > 1) {
                        sold.amount--;
                    } else {
                        gp.player.inventory.remove(itemIndex);
                        gp.player.pruneUnequippedRings();
                    }
                    gp.player.coin += price;
                }
            }
        }
    }

    private void drawTradeFooter(UITheme t, String backLabel, int coins) {
        int leftX = 96;
        int y = 576;
        int w = 288;
        int h = 96;
        UIChrome.panel(g2, t, leftX, y, w, h);
        UIChrome.keycap(g2, t, leftX + 20, y + 30, "ESC");
        g2.setFont(UIFont.at(20f));
        UIFont.draw(g2, backLabel, leftX + 80, y + 52, t.text, t.shadow);

        int rightX = gp.screenWidth - 96 - w;
        UIChrome.panel(g2, t, rightX, y, w, h);
        UIChrome.iconCentered(g2, "coin", rightX + 20, y + 28, 32);
        g2.setFont(UIFont.at(14f));
        UIFont.draw(g2, "YOUR COIN", rightX + 64, y + 44, t.textDim, t.shadow);
        g2.setFont(UIFont.bold(26f));
        UIFont.draw(g2, String.valueOf(coins), rightX + 64, y + 74, t.text, t.shadow);
    }

    private void drawPriceTag(UITheme t, int price) {
        int w = 140;
        int h = 56;
        int x = gp.screenWidth - 96 - w;
        int y = 264;
        UIChrome.panel(g2, t, x, y, w, h);
        UIChrome.iconCentered(g2, "coin", x + 16, y + 14, 28);
        g2.setFont(UIFont.bold(24f));
        UIFont.draw(g2, String.valueOf(price), x + 54, y + 38, t.accent, t.shadow);
    }
    public void drawInventory(Entity entity, boolean cursor, int y){
        int frameX;
        int frameY;
        int frameWidth;
        int frameHeight;
        int slotCol;
        int slotRow;
        
        if(entity == gp.player){
            frameX = gp.PlayerTileSize * 7;
            frameY = y;
            //frameY = gp.PlayerTileSize * 6  + 24;
            frameWidth = gp.PlayerTileSize * 11;
            frameHeight= gp.PlayerTileSize * 5 + 24;
            slotCol = playerSlotCol;
            slotRow = playerSlotRow;
        } else {
            frameX = gp.PlayerTileSize * 7;
            frameY = y;
            frameWidth = gp.PlayerTileSize * 11;
            frameHeight= gp.PlayerTileSize * 5;
            slotCol = npcSlotCol;
            slotRow = npcSlotRow;
        }
     
        drawSubWindow(frameX, frameY, frameWidth, frameHeight);
        int middleX = frameX + (frameWidth / 2) + 24;

        UITheme t = currentTheme;

        // Divider between the grid and the item detail column.
        g2.setColor(t.alpha(t.edgeLight, 80));
        g2.fillRect(middleX, frameY + 16, 2, frameHeight - 32);

        final int slotXstart = frameX + 20;
        final int slotYstart = frameY + 14;
        final int slotSize = gp.PlayerTileSize + 3;
        final int slotPx = gp.PlayerTileSize;

        // Empty slots first, so the grid always reads as a 5x4 (20-slot) grid.
        for (int i = 0; i < 20; i++) {
            int sx = slotXstart + (i % 5) * slotSize;
            int sy = slotYstart + (i / 5) * slotSize;
            UIChrome.slot(g2, t, sx, sy, slotPx, false);
            if (entity == gp.player && i < gp.player.HOTBAR_SIZE) {
                g2.setFont(UIFont.bold(11f));
                UIFont.draw(g2, String.valueOf(i + 1), sx + 4, sy + 12, t.accentLight, t.shadow);
            }
        }

        for (int i = 0; i < entity.inventory.size() && i < 20; i++) {
            int sx = slotXstart + (i % 5) * slotSize;
            int sy = slotYstart + (i / 5) * slotSize;
            Entity item = entity.inventory.get(i);

            boolean equipped = item == entity.currentWeapon
                    || item == entity.currentShield
                    || item == entity.currentArmor
                    || item == entity.currentHeadgear
                    || item == entity.currentLight
                    || item == entity.currentRing1
                    || item == entity.currentRing2;
            if (equipped) {
                g2.setColor(t.accent);
                g2.setStroke(new BasicStroke(3));
                g2.drawRect(sx + 4, sy + 4, slotPx - 8, slotPx - 8);
            }
            if (entity == gp.player && i == inventorySwapSlot) {
                g2.setColor(new Color(98, 224, 255));
                g2.setStroke(new BasicStroke(3));
                g2.drawRect(sx + 2, sy + 2, slotPx - 4, slotPx - 4);
            }

            BufferedImage invIcon = item.down1;
            if (entity == gp.player && "shield".equals(item.name)) {
                if (gp.player.heroClass == HeroClass.RANGER) {
                    invIcon = HeroSpriteRenderer.createGearIcon(HeroClass.RANGER, "shield", "quiver_leather", slotPx);
                } else if (gp.player.heroClass == HeroClass.SCHOLAR) {
                    invIcon = HeroSpriteRenderer.createGearIcon(HeroClass.SCHOLAR, "shield", "tome_novice", slotPx);
                } else if (gp.player.heroClass == HeroClass.WANDERER) {
                    invIcon = HeroSpriteRenderer.createGearIcon(HeroClass.WANDERER, "shield", "cloak_drifter", slotPx);
                }
            }
            if (invIcon != null) {
                Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                g2.drawImage(invIcon, sx, sy, slotPx, slotPx, null);
                if (oldInterp != null) {
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
                }
            }
            if (entity == gp.player && i < gp.player.HOTBAR_SIZE) {
                g2.setFont(UIFont.bold(11f));
                UIFont.draw(g2, String.valueOf(i + 1), sx + 4, sy + 12, t.accentLight, t.shadow);
            }
            if (item == entity.currentRing1 || item == entity.currentRing2) {
                String rTag = (item == entity.currentRing1) ? "R1" : "R2";
                g2.setFont(UIFont.bold(10f));
                int rw = g2.getFontMetrics().stringWidth(rTag);
                g2.setColor(new Color(28, 22, 38, 210));
                g2.fillRect(sx + slotPx - rw - 6, sy + 2, rw + 4, 12);
                UIFont.draw(g2, rTag, sx + slotPx - rw - 4, sy + 11, new Color(255, 224, 96), t.shadow);
            }

            if (item.amount > 1) {
                String s = String.valueOf(item.amount);
                g2.setFont(UIFont.bold(20f));
                UIFont.draw(g2, s, sx + slotPx - 4 - g2.getFontMetrics().stringWidth(s),
                        sy + slotPx - 4, t.text, t.shadow);
            }
        }

        if (cursor) {
            int cursorX = slotXstart + (slotSize * slotCol);
            int cursorY = slotYstart + (slotSize * slotRow);
            g2.setColor(t.accentLight);
            g2.setStroke(new BasicStroke(3));
            g2.drawRect(cursorX - 2, cursorY - 2, slotPx + 4, slotPx + 4);

            int dframeX = frameX + gp.PlayerTileSize * 6 + 12;
            int textX = dframeX + 8;
            int textY = frameY + 42;

            g2.setFont(UIFont.bold(16f));
            UIFont.draw(g2, "ITEM", textX, textY, t.accent, t.shadow);
            UIChrome.divider(g2, t, textX, textY + 8, frameWidth - 320);
            textY += 40;

            int itemIndex = getItemIndexonSlot(slotCol, slotRow);
            if (itemIndex < entity.inventory.size()) {
                Entity item = entity.inventory.get(itemIndex);
                g2.setFont(UIFont.at(18f));
                var lines = UIFont.wrap(g2, item.description, frameWidth - 328);
                for (String line : lines) {
                    if (textY > frameY + frameHeight - 36) {
                        break;
                    }
                    UIFont.draw(g2, line, textX, textY, t.text, t.shadow);
                    textY += 24;
                }
            }
        }

        if (entity == gp.player && gp.gameState == gp.characterState) {
            g2.setFont(UIFont.at(12f));
            UIFont.drawCentered(g2, "[1-9] Hotbar  [Space] Swap  [Enter] Use/Equip Ring  [R] Swap Rings  [C/Esc] Close",
                    frameX + frameWidth / 2, frameY + frameHeight - 12, t.textDim, t.shadow);
        }
    }  
    public int getItemIndexonSlot(int slotCol, int slotRow){
        int itemIndex = slotCol + (slotRow * 5);
        return itemIndex;
    }
    public void drawMessage() {
        UITheme t = currentTheme;
        int right = gp.screenWidth - 24;
        int baseY = 104;
        int rowH = 38;
        int maxW = 420;

        for (int i = 0; i < message.size(); i++) {
            String text = message.get(i);
            if (text == null) {
                continue;
            }
            Color ink = messageColor.get(i) == null ? t.text : messageColor.get(i);

            g2.setFont(UIFont.fit(g2, text, maxW - 28, 18f, 14f, false));
            int textW = g2.getFontMetrics().stringWidth(text);
            int pillW = Math.min(maxW, textW + 32);
            int px = right - pillW;
            int py = baseY + i * rowH;

            UIChrome.slotRect(g2, t, px, py, pillW, 30);
            g2.setColor(ink);
            g2.fillRect(px + 8, py + 8, 3, 14);
            UIFont.draw(g2, text, px + 18, py + 22, ink, t.shadow);

            int counter = messagecount.get(i) + 1;
            messagecount.set(i, counter);
            if (counter > 140) {
                message.remove(i);
                messagecount.remove(i);
                messageColor.remove(i);
                i--;
            }
        }
    }
    public void drawCharacterScreen() {
        UITheme t = currentTheme;
        final int frameX = gp.PlayerTileSize * 2;
        final int frameY = gp.PlayerTileSize;
        final int frameWidth = gp.PlayerTileSize * 16;
        final int frameHeight = gp.PlayerTileSize * 5;
        drawSubWindow(frameX, frameY, frameWidth, frameHeight);

        HeroClass hero = gp.player.heroClass != null ? gp.player.heroClass : HeroClass.FIGHTER;
        g2.setFont(UIFont.bold(18f));
        UIFont.draw(g2, "STATUS  —  " + hero.displayName.toUpperCase() + " (" + hero.role.toUpperCase() + ")",
                frameX + 24, frameY + 34, t.accent, t.shadow);
        UIChrome.divider(g2, t, frameX + 24, frameY + 44, frameWidth - 48);

        // Live 4-layer hero paper-doll preview on left side of status panel
        int previewX = frameX + 24;
        int previewY = frameY + 56;
        int previewW = 136;
        int previewH = 164;
        UIChrome.slotRect(g2, t, previewX, previewY, previewW, previewH);
        g2.setColor(new Color(44, 54, 34, 120));
        g2.fillRect(previewX + 6, previewY + 6, previewW - 12, previewH - 40);
        int walkFrame = (int) ((UIMotion.millis() / 220) % 4);
        HeroSpriteRenderer.drawHeroCentered(
                g2, hero, "down", walkFrame,
                gp.player.getActiveArmorLayer(), gp.player.getActiveHeadLayer(), gp.player.getActiveWeaponLayer(),
                gp.player.getActiveShieldLayer(), HeroSpriteRenderer.CombatPose.IDLE,
                previewX + 6, previewY + 6, previewW - 12, previewH - 40, true);
        g2.setFont(UIFont.bold(14f));
        UIFont.drawCentered(g2, hero.displayName, previewX + previewW / 2, previewY + previewH - 12, t.accentLight, t.shadow);

        int leftLabel = frameX + 184;
        int leftValue = frameX + 340;
        int rightLabel = frameX + 476;
        int rightValue = frameX + 644;
        int rowY = frameY + 86;
        int rowGap = 38;

        drawStatRow(t, leftLabel, leftValue, rowY, "Level", String.valueOf(gp.player.level));
        drawStatRow(t, leftLabel, leftValue, rowY + rowGap, "Life",
                gp.player.life + " / " + gp.player.maxLife);
        drawStatRow(t, leftLabel, leftValue, rowY + rowGap * 2, "Strength",
                String.valueOf(gp.player.strength));
        drawStatRow(t, leftLabel, leftValue, rowY + rowGap * 3, "Dexterity",
                String.valueOf(gp.player.dexterity));

        drawStatRow(t, rightLabel, rightValue, rowY, "Attack", String.valueOf(gp.player.attack));
        drawStatRow(t, rightLabel, rightValue, rowY + rowGap, "Defense", String.valueOf(gp.player.defense));
        drawStatRow(t, rightLabel, rightValue, rowY + rowGap * 2, "EXP", String.valueOf(gp.player.exp));
        drawStatRow(t, rightLabel, rightValue, rowY + rowGap * 3, "Next Level",
                String.valueOf(gp.player.nextlvlexp));

        g2.setColor(t.alpha(t.edgeLight, 70));
        g2.fillRect(frameX + 452, frameY + 56, 2, frameHeight - 74);

        // Equipment panel (aligned in height with backpack panel: 5 * 48 + 24 = 264px).
        int lowerY = frameY + gp.PlayerTileSize * 5 + 24;
        int lowerW = (frameWidth - gp.PlayerTileSize * 11) - 12;
        int lowerH = gp.PlayerTileSize * 5 + 24;
        drawSubWindow(frameX, lowerY, lowerW, lowerH);

        g2.setFont(UIFont.bold(16f));
        UIFont.draw(g2, "EQUIPMENT", frameX + 16, lowerY + 32, t.accent, t.shadow);
        String coinStr = gp.player.coin + "g";
        g2.setFont(UIFont.bold(15f));
        int coinW = g2.getFontMetrics().stringWidth(coinStr);
        UIFont.draw(g2, coinStr, frameX + lowerW - 16 - coinW, lowerY + 32, new Color(255, 224, 88), t.shadow);
        UIChrome.divider(g2, t, frameX + 16, lowerY + 42, lowerW - 32);

        drawEquipSlotRow(t, frameX + 16, lowerY + 52, lowerW - 32, "WEAPON", gp.player.currentWeapon);
        drawEquipSlotRow(t, frameX + 16, lowerY + 102, lowerW - 32, "ARMOR", gp.player.currentArmor);
        drawEquipSlotRow(t, frameX + 16, lowerY + 152, lowerW - 32, "HEAD", gp.player.currentHeadgear);
        String offhandLabel = (hero == HeroClass.RANGER) ? "QUIVER"
                : (hero == HeroClass.SCHOLAR ? "GRIMOIRE"
                : (hero == HeroClass.WANDERER ? "CLOAK" : "SHIELD"));
        drawEquipSlotRow(t, frameX + 16, lowerY + 202, lowerW - 32, offhandLabel, gp.player.currentShield);

        // Dedicated full-width Passive Rings bar cleanly docked below Equipment & Inventory (y: 588..710, zero overlap!)
        int ringBarY = lowerY + lowerH + 12;
        int ringBarH = 122;
        drawSubWindow(frameX, ringBarY, frameWidth, ringBarH);
        g2.setFont(UIFont.bold(15f));
        UIFont.draw(g2, "PASSIVE RINGS (2 SLOTS)", frameX + 20, ringBarY + 28, t.accent, t.shadow);
        String bonusSum = gp.player.getRingBonusesSummary();
        g2.setFont(UIFont.fit(g2, bonusSum, frameWidth - 260, 13f, 11f, true));
        int bw = g2.getFontMetrics().stringWidth(bonusSum);
        UIFont.draw(g2, bonusSum, frameX + frameWidth - 20 - bw, ringBarY + 28,
                (gp.player.currentRing1 != null || gp.player.currentRing2 != null)
                        ? new Color(255, 224, 96) : t.textDim, t.shadow);
        UIChrome.divider(g2, t, frameX + 20, ringBarY + 36, frameWidth - 40);

        int cardW = (frameWidth - 52) / 2;
        drawRingSlotCard(t, frameX + 20, ringBarY + 44, cardW, 64, "RING 1", gp.player.currentRing1);
        drawRingSlotCard(t, frameX + 32 + cardW, ringBarY + 44, cardW, 64, "RING 2", gp.player.currentRing2);
    }

    private void drawRingSlotCard(UITheme t, int x, int y, int w, int h, String slotLabel, Entity ring) {
        UIChrome.slotRect(g2, t, x, y, w, h);
        int iconBox = 48;
        int ix = x + 8;
        int iy = y + (h - iconBox) / 2;
        UIChrome.slot(g2, t, ix, iy, iconBox, ring != null);
        if (ring != null && ring.down1 != null) {
            Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(ring.down1, ix + 2, iy + 2, iconBox - 4, iconBox - 4, null);
            if (oldInterp != null) g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
        }
        int tx = ix + iconBox + 12;
        int maxTextW = Math.max(80, w - iconBox - 28);
        g2.setFont(UIFont.bold(11f));
        UIFont.draw(g2, slotLabel, tx, y + 18, t.accent, t.shadow);
        String name = (ring != null && ring.name != null) ? ring.name : "Empty Slot";
        g2.setFont(UIFont.fit(g2, name, maxTextW, 15f, 12f, true));
        UIFont.draw(g2, name, tx, y + 37, ring != null ? t.accentLight : t.textDim, t.shadow);
        String effect = (ring instanceof objectclass.objRing)
                ? ((objectclass.objRing) ring).shortEffect
                : "Select a Ring in your bag & press [Enter]";
        g2.setFont(UIFont.fit(g2, effect, maxTextW, 12f, 10f, false));
        UIFont.draw(g2, effect, tx, y + 54, ring != null ? t.text : t.textDim, t.shadow);
    }

    private void drawEquipSlotRow(UITheme t, int x, int y, int w, String label, Entity item) {
        int slotPx = 44;
        UIChrome.slot(g2, t, x, y, slotPx, false);
        BufferedImage slotIcon = (item != null) ? item.down1 : null;
        if ("QUIVER".equals(label) && item != null && "shield".equals(item.name)) {
            slotIcon = HeroSpriteRenderer.createGearIcon(HeroClass.RANGER, "shield", "quiver_leather", slotPx - 4);
        } else if ("GRIMOIRE".equals(label) && item != null && "shield".equals(item.name)) {
            slotIcon = HeroSpriteRenderer.createGearIcon(HeroClass.SCHOLAR, "shield", "tome_novice", slotPx - 4);
        } else if ("CLOAK".equals(label) && item != null && "shield".equals(item.name)) {
            slotIcon = HeroSpriteRenderer.createGearIcon(HeroClass.WANDERER, "shield", "cloak_drifter", slotPx - 4);
        } else if (item != null && item.visualLayerId != null && !item.visualLayerId.isBlank()
                && item.heroClassId != null && !item.heroClassId.isBlank()) {
            HeroClass hc = HeroClass.fromId(item.heroClassId);
            String kind = item.type == item.type_armor ? "armor"
                    : (item.type == item.type_headgear ? "head"
                    : (item.type == item.type_shield ? "shield" : "weapon"));
            slotIcon = HeroSpriteRenderer.createGearIcon(hc, kind, item.visualLayerId, slotPx - 4);
        }
        if (slotIcon != null) {
            Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(slotIcon, x + 2, y + 2, slotPx - 4, slotPx - 4, null);
            if (oldInterp != null) {
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
            }
        }
        int tx = x + slotPx + 10;
        int maxTextW = Math.max(40, w - slotPx - 12);
        g2.setFont(UIFont.bold(11f));
        UIFont.draw(g2, label, tx, y + 16, t.textDim, t.shadow);
        String itemName = (item != null && item.name != null) ? item.name : "None";
        if ("shield".equals(itemName)) {
            itemName = "QUIVER".equals(label) ? "Leather Quiver"
                    : ("GRIMOIRE".equals(label) ? "Novice Tome"
                    : ("CLOAK".equals(label) ? "Drifter Scarf" : "Wooden Shield"));
        }
        g2.setFont(UIFont.fit(g2, itemName, maxTextW, 14f, 11f, true));
        UIFont.draw(g2, itemName, tx, y + 35, t.text, t.shadow);
    }

    private void drawStatRow(UITheme t, int labelX, int valueX, int y, String label, String value) {
        g2.setFont(UIFont.at(20f));
        UIFont.draw(g2, label, labelX, y, t.textDim, t.shadow);
        g2.setFont(UIFont.bold(22f));
        UIFont.draw(g2, value, valueX, y, t.text, t.shadow);
    }
    public void animatingbox(int x, int y, int width, int height){
        Color c = new Color(0,0,0,220);
        g2.setColor(c);  
        
        g2.fillRoundRect(x, start, width, height, 35, 35);
        
        c = new Color(255,255,255);
        g2.setColor(c); 
        g2.setStroke(new BasicStroke(5));
        g2.drawRoundRect(x + 5, start + 5, width -10, height -10, 25, 25);
        start+=direction  * speed;
        
        if (start == finish) {
            direction *= -1; 
        }
    }
    public void drawPlayerKeys() {
        UITheme t = currentTheme;
        long now = UIMotion.millis();
        int keyY = 176;
        String[] keys = {"Q", "B", "C", "ESC"};
        String[] labels = {"Journal", "Craft", "Bag", "Settings"};

        g2.setFont(UIFont.at(18f));
        FontMetrics metrics = g2.getFontMetrics();

        int next = 24;
        for (int i = 0; i < keys.length; i++) {
            int x = i == 0 ? 24 : next + 10;
            double p = UIMotion.clamp01((now - hudIntroStart - 140 - i * 55) / 260.0);
            int dy = (int) Math.round(8 * (1 - UIMotion.easeOutCubic(p)));
            AffineTransform old = g2.getTransform();
            g2.translate(0, dy);
            next = drawKeyHint(keys[i], labels[i], x, keyY, metrics, t);
            g2.setTransform(old);
        }

        keyHintsBottom = keyY + 50;
    }

    /** Themed keycap plus label on a 9-slice pill. */
    private int drawKeyHint(String key, String label, int x, int y,
                            FontMetrics metrics, UITheme t) {
        int cap = 38;
        int textX = x + cap + 14;
        int textWidth = metrics.stringWidth(label);
        int pillWidth = cap + textWidth + 28;
        int pillHeight = 48;

        UIChrome.slotRect(g2, t, x - 4, y - 2, pillWidth, pillHeight);
        UIChrome.raisedRect(g2, t, x + 3, y + 7, cap, cap);
        g2.setFont(UIFont.bold(16f));
        UIFont.drawCentered(g2, key, x + 3 + cap / 2, y + 32, t.shadow, t.accentLight);
        UIFont.draw(g2, label, textX, y + 32, t.text, t.shadow);

        return x + pillWidth;
    }
    public void drawActiveBuffs(Graphics2D g2) {
        UITheme t = currentTheme;
        int x = 24;
        int y = 240;

        if (gp.player.attackBuffActive) {
            int secondsLeft = (objOrangePotion.EFFECT_DURATION - gp.player.attackBuffCounter) / 60;
            y = drawBuffPill(t, x, y, "Attack +" + (gp.player.attack - gp.player.originalAttack)
                    + "  " + secondsLeft + "s");
        }
        if (gp.player.defenseBuffActive) {
            int secondsLeft = (objBluePotion.EFFECT_DURATION - gp.player.defenseBuffCounter) / 60;
            y = drawBuffPill(t, x, y, "Defense +" + (gp.player.defense - gp.player.originalDefense)
                    + "  " + secondsLeft + "s");
        }
        if (gp.player.expBuffActive) {
            int secondsLeft = (objPurplePotion.EFFECT_DURATION - gp.player.expBuffCounter) / 60;
            y = drawBuffPill(t, x, y, "EXP x" + gp.player.expMultiplier + "  " + secondsLeft + "s");
        }
        if (gp.player.buffs.hasActiveFoodBuff()) {
            systems.BuffSystem.FoodBuff fb = gp.player.buffs.getActiveFoodBuff();
            int sec = Math.max(1, (fb.remainingTicks + 59) / 60);
            y = drawBuffPill(t, x, y, fb.displayName + ": " + fb.statsSummary() + "  " + sec + "s");
        }
        if (gp.player.savageRingTicks > 0) {
            int sec = Math.max(1, (gp.player.savageRingTicks + 59) / 60);
            drawBuffPill(t, x, y, "Savage Rush: +2 SPD  " + sec + "s");
        }
    }

    /** Phase 4 Crafting & Cooking Menu ([B]). */
    public void drawCraftingScreen() {
        UITheme t = currentTheme;
        g2.setColor(new Color(0, 0, 0, 145));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 740;
        int h = 560;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;
        UIChrome.panel(g2, t, x, y, w, h);

        g2.setFont(UIFont.bold(26f));
        UIFont.draw(g2, "WORKBENCH & KITCHEN", x + 26, y + 44, t.text, t.shadow);

        // Tabs
        String[] tabs = {"CRAFTING", "COOKING"};
        int tx = x + w - 250;
        for (int i = 0; i < tabs.length; i++) {
            boolean sel = (i == craftingTab);
            int tw = 110;
            UIChrome.slotRect(g2, t, tx + i * (tw + 8), y + 18, tw, 32);
            if (sel) {
                g2.setColor(t.accent);
                g2.drawRoundRect(tx + i * (tw + 8) + 1, y + 19, tw - 2, 30, 6, 6);
            }
            g2.setFont(UIFont.bold(14f));
            UIFont.drawCentered(g2, tabs[i], tx + i * (tw + 8) + tw / 2, y + 39,
                    sel ? t.accentLight : t.textDim, t.shadow);
        }
        UIChrome.divider(g2, t, x + 22, y + 60, w - 44);

        java.util.List<crafting.CraftingRecipe> list = gp.crafting.getRecipesForTab(craftingTab);
        int cursor = list.isEmpty() ? 0 : Math.max(0, Math.min(list.size() - 1, craftingCursor));

        // Left list pane (scrollable 9-row viewport so all Crafting / Bomb / Ring recipes display cleanly!)
        int listX = x + 24;
        int listY = y + 74;
        int listW = 360;
        int rowH = 44;
        int visibleRows = 9;
        int scrollStart = Math.max(0, Math.min(cursor - visibleRows / 2, Math.max(0, list.size() - visibleRows)));
        int endIdx = Math.min(list.size(), scrollStart + visibleRows);
        for (int i = scrollStart; i < endIdx; i++) {
            crafting.CraftingRecipe r = list.get(i);
            int ry = listY + (i - scrollStart) * (rowH + 4);
            boolean sel = (i == cursor);
            boolean unlocked = r.isUnlocked(gp.player);
            boolean canMake = gp.crafting.canCraft(gp.player, r);

            UIChrome.slotRect(g2, t, listX, ry, listW, rowH);
            if (sel) {
                g2.setColor(t.accentLight);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(listX + 1, ry + 1, listW - 2, rowH - 2, 6, 6);
            }
            java.awt.image.BufferedImage icon = objectclass.PixelArtIcons.get(r.iconKey, 32);
            g2.drawImage(icon, listX + 7, ry + 6, 32, 32, null);

            g2.setFont(UIFont.bold(15f));
            Color nameCol = !unlocked ? t.textDim : (canMake ? t.accentLight : t.text);
            UIFont.draw(g2, r.displayName, listX + 48, ry + 20, nameCol, t.shadow);

            g2.setFont(UIFont.at(12f));
            String status = !unlocked ? "LOCKED (" + r.unlockRequirementText() + ")"
                    : (canMake ? "READY TO " + (r.isCooking ? "COOK" : "CRAFT") : "Missing materials");
            Color stCol = !unlocked ? new Color(236, 138, 108)
                    : (canMake ? new Color(138, 240, 146) : t.textDim);
            UIFont.draw(g2, status, listX + 48, ry + 36, stCol, t.shadow);
        }
        if (list.size() > visibleRows) {
            g2.setFont(UIFont.bold(11f));
            String scrollInfo = (scrollStart > 0 ? "▲ " : "")
                    + (cursor + 1) + " / " + list.size()
                    + (endIdx < list.size() ? " ▼" : "");
            int sw = g2.getFontMetrics().stringWidth(scrollInfo);
            UIFont.draw(g2, scrollInfo, listX + listW - sw - 4, y + h - 38, t.accentLight, t.shadow);
        }

        // Right detail pane
        if (!list.isEmpty()) {
            crafting.CraftingRecipe sel = list.get(cursor);
            int dx = listX + listW + 18;
            int dy = listY;
            int dw = w - (dx - x) - 24;
            int dh = 416;
            UIChrome.slotRect(g2, t, dx, dy, dw, dh);

            java.awt.image.BufferedImage bigIcon = objectclass.PixelArtIcons.get(sel.iconKey, 64);
            g2.drawImage(bigIcon, dx + 14, dy + 12, 64, 64, null);

            g2.setFont(UIFont.bold(20f));
            UIFont.draw(g2, sel.displayName, dx + 84, dy + 42, t.accentLight, t.shadow);
            g2.setFont(UIFont.at(13f));
            UIFont.draw(g2, sel.unlockRequirementText(), dx + 84, dy + 62, t.textDim, t.shadow);

            UIChrome.divider(g2, t, dx + 16, dy + 84, dw - 32);

            g2.setFont(UIFont.at(14f));
            int descY = dy + 108;
            for (String line : wrapText(sel.summary, dw - 36)) {
                UIFont.draw(g2, line, dx + 18, descY, t.text, t.shadow);
                descY += 20;
            }

            int ingY = descY + 18;
            g2.setFont(UIFont.bold(15f));
            UIFont.draw(g2, "INGREDIENTS", dx + 18, ingY, t.accentLight, t.shadow);
            ingY += 24;
            g2.setFont(UIFont.at(14f));
            for (crafting.CraftingRecipe.Ingredient ing : sel.ingredients) {
                int have = crafting.CraftingSystem.countMatching(gp.player, ing.itemName);
                boolean ok = have >= ing.qty;
                Color ic = ok ? new Color(142, 242, 148) : new Color(246, 134, 112);
                UIFont.draw(g2, "• " + ing.itemName + ": " + have + " / " + ing.qty, dx + 22, ingY, ic, t.shadow);
                ingY += 24;
            }

            if (sel.xpReward > 0 && sel.xpSkill >= 0 && sel.xpSkill < systems.SkillSystem.SKILL_COUNT) {
                g2.setFont(UIFont.at(13f));
                UIFont.draw(g2, "Reward: +" + sel.xpReward + " " + systems.SkillSystem.SKILL_NAMES[sel.xpSkill] + " XP",
                        dx + 18, dy + dh - 56, new Color(255, 224, 108), t.shadow);
            }

            boolean canMake = gp.crafting.canCraft(gp.player, sel);
            g2.setFont(UIFont.bold(15f));
            UIFont.draw(g2, canMake ? "[Enter] " + (sel.isCooking ? "Cook Meal" : "Craft Item")
                    : "Gather materials or level up",
                    dx + 18, dy + dh - 22, canMake ? new Color(148, 248, 152) : t.textDim, t.shadow);
        }

        g2.setFont(UIFont.at(13f));
        UIFont.drawCentered(g2, "[W/S] Select   [A/D] Switch Tab   [Enter] Craft/Cook   [B/Esc] Close",
                x + w / 2, y + h - 18, t.textDim, t.shadow);
    }

    /** Phase 4 24-Slot Storage Chest & 20-Slot Backpack Transfer Screen. */
    public void drawChestScreen() {
        if (activeChest == null) return;
        UITheme t = currentTheme;
        g2.setColor(new Color(0, 0, 0, 145));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 780;
        int h = 470;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;
        UIChrome.panel(g2, t, x, y, w, h);

        g2.setFont(UIFont.bold(24f));
        UIFont.draw(g2, "STORAGE CHEST (" + activeChest.items.size() + "/24)", x + 28, y + 40,
                chestFocusPanel == 0 ? t.accentLight : t.text, t.shadow);
        UIFont.draw(g2, "BACKPACK (" + gp.player.inventory.size() + "/20)", x + 430, y + 40,
                chestFocusPanel == 1 ? t.accentLight : t.text, t.shadow);
        UIChrome.divider(g2, t, x + 24, y + 54, w - 48);

        int slotPx = 54;
        int gap = 6;

        // Left: Chest 6x4 grid
        int cx0 = x + 28;
        int cy0 = y + 70;
        Entity inspected = null;
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 6; col++) {
                int sx = cx0 + col * (slotPx + gap);
                int sy = cy0 + row * (slotPx + gap);
                boolean active = (chestFocusPanel == 0 && chestSlotCol == col && chestSlotRow == row);
                UIChrome.slot(g2, t, sx, sy, slotPx, active);
                int idx = row * 6 + col;
                if (idx < activeChest.items.size()) {
                    Entity item = activeChest.items.get(idx);
                    drawSlotItem(item, sx, sy, slotPx, t);
                    if (active) inspected = item;
                }
            }
        }

        // Right: Backpack 5x4 grid
        int bx0 = x + 430;
        int by0 = y + 70;
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 5; col++) {
                int sx = bx0 + col * (slotPx + gap);
                int sy = by0 + row * (slotPx + gap);
                boolean active = (chestFocusPanel == 1 && playerSlotCol == col && playerSlotRow == row);
                UIChrome.slot(g2, t, sx, sy, slotPx, active);
                int idx = row * 5 + col;
                if (idx < gp.player.inventory.size()) {
                    Entity item = gp.player.inventory.get(idx);
                    drawSlotItem(item, sx, sy, slotPx, t);
                    if (active) inspected = item;
                }
            }
        }

        // Bottom description bar
        int descY = y + h - 108;
        UIChrome.slotRect(g2, t, x + 28, descY, w - 56, 66);
        if (inspected != null) {
            g2.setFont(UIFont.bold(16f));
            UIFont.draw(g2, inspected.name, x + 42, descY + 24, t.accentLight, t.shadow);
            g2.setFont(UIFont.at(13f));
            String oneLine = inspected.description == null ? "" : inspected.description.replace('\n', ' ');
            if (oneLine.length() > 96) oneLine = oneLine.substring(0, 93) + "...";
            UIFont.draw(g2, oneLine, x + 42, descY + 48, t.text, t.shadow);
        } else {
            g2.setFont(UIFont.at(14f));
            UIFont.draw(g2, "Select an item and press [Enter] to quick-transfer between Chest and Backpack.",
                    x + 42, descY + 38, t.textDim, t.shadow);
        }

        g2.setFont(UIFont.at(13f));
        UIFont.drawCentered(g2, "[WASD] Move   [Tab] Switch Side   [Enter] Store / Withdraw   [Esc] Close",
                x + w / 2, y + h - 16, t.textDim, t.shadow);
    }

    private void drawSlotItem(Entity item, int sx, int sy, int slotPx, UITheme t) {
        if (item == null) return;
        if (item.down1 != null) {
            int pad = (slotPx - 48) / 2;
            g2.drawImage(item.down1, sx + pad, sy + pad, 48, 48, null);
        }
        if (item.stackable && item.amount > 1) {
            String qty = String.valueOf(item.amount);
            g2.setFont(UIFont.bold(13f));
            int qw = g2.getFontMetrics().stringWidth(qty);
            UIFont.draw(g2, qty, sx + slotPx - 4 - qw, sy + slotPx - 5, t.text, t.shadow);
        }
        if (item.quality > 0) {
            g2.setColor(item.quality == 2 ? new Color(255, 215, 64) : new Color(210, 226, 245));
            g2.fillOval(sx + slotPx - 12, sy + 5, 7, 7);
        }
    }

    private java.util.List<String> wrapText(String text, int maxWidth) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        if (text == null || text.isEmpty()) return lines;
        FontMetrics fm = g2.getFontMetrics();
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" ")) {
            if (cur.length() > 0 && fm.stringWidth(cur + " " + word) > maxWidth) {
                lines.add(cur.toString());
                cur.setLength(0);
            }
            if (cur.length() > 0) cur.append(' ');
            cur.append(word);
        }
        if (cur.length() > 0) lines.add(cur.toString());
        return lines;
    }

    /** Phase 5 Fishing Cast Gauge, Bobber/Bite Alert & 60 Hz BobberBar Minigame Overlay. */
    public void drawFishingOverlay() {
        if (gp.fishing == null) return;
        UITheme t = currentTheme;
        fishing.FishingSystem fs = gp.fishing;

        int px = (int) Math.round(gp.player.screenX) + gp.PlayerTileSize / 2;
        int py = (int) Math.round(gp.player.screenY) + gp.PlayerTileSize / 2;

        if (fs.phase == fishing.FishingSystem.Phase.CHARGING) {
            int gw = 160;
            int gh = 34;
            int gx = Math.max(24, Math.min(gp.screenWidth - gw - 24, px - gw / 2));
            int gy = Math.max(24, py - 68);
            UIChrome.panel(g2, t, gx, gy, gw, gh);
            int barX = gx + 10;
            int barY = gy + 10;
            int barW = gw - 20;
            int barH = 14;
            g2.setColor(new Color(22, 26, 36));
            g2.fillRoundRect(barX, barY, barW, barH, 6, 6);
            int fill = Math.max(2, (int) Math.round(barW * fs.castingPower));
            Color c = fs.castingPower > 0.82 ? new Color(255, 224, 72)
                    : (fs.castingPower > 0.45 ? new Color(112, 232, 128) : new Color(96, 198, 250));
            g2.setColor(c);
            g2.fillRoundRect(barX, barY, fill, barH, 6, 6);
            g2.setFont(UIFont.bold(12f));
            UIFont.drawCentered(g2, "CAST " + (int) Math.round(fs.castingPower * 100) + "%  [Release Space/J]",
                    gx + gw / 2, gy - 6, t.accentLight, t.shadow);
            return;
        }

        if (fs.phase == fishing.FishingSystem.Phase.WAITING_BITE
                || fs.phase == fishing.FishingSystem.Phase.NIBBLE_ALERT
                || fs.phase == fishing.FishingSystem.Phase.REELING) {
            int tile = gp.PlayerTileSize;
            int scale = Math.max(1, tile / HeroSpriteRenderer.NATIVE_SIZE);
            int heroTileX = (int) Math.round(gp.player.screenX) + (tile - HeroSpriteRenderer.NATIVE_SIZE * scale) / 2
                    + (gp.fighterCombat != null ? gp.fighterCombat.vfx.screenShakeX : 0);
            int heroTileY = (int) Math.round(gp.player.screenY) + (tile - HeroSpriteRenderer.NATIVE_SIZE * scale) / 2
                    + (gp.fighterCombat != null ? gp.fighterCombat.vfx.screenShakeY : 0);
            HeroSpriteRenderer.ToolPose rodPose = gp.player.getActiveToolPose(false);
            int[] tipOff = HeroSpriteRenderer.getFishingRodTipOffset(gp.player.direction, rodPose, scale);
            int rx = heroTileX + tipOff[0];
            int ry = heroTileY + tipOff[1];

            int targetBx = (int) Math.round(fs.bobberCol * tile - gp.player.worldx + gp.player.screenX) + tile / 2;
            int targetBy = (int) Math.round(fs.bobberRow * tile - gp.player.worldy + gp.player.screenY) + tile / 2;
            boolean inFlight = (fs.phase == fishing.FishingSystem.Phase.WAITING_BITE && fs.castFlightTicks > 0);
            boolean nibble = (fs.phase == fishing.FishingSystem.Phase.NIBBLE_ALERT);
            boolean reeling = (fs.phase == fishing.FishingSystem.Phase.REELING);

            int bx = targetBx;
            int by = targetBy;
            if (inFlight) {
                double progress = 1.0 - (fs.castFlightTicks / (double) fishing.FishingSystem.CAST_FLIGHT_TOTAL);
                bx = (int) Math.round(rx + (targetBx - rx) * progress);
                by = (int) Math.round(ry + (targetBy - ry) * progress - Math.sin(progress * Math.PI) * 58.0);
            }

            // Crisp 16-bit pixel-stepped fishing line from bamboo rod tip -> bobber!
            int sagPx = inFlight ? -8 : (reeling ? (fs.reelHeld ? 1 : 5) : (nibble ? 3 : 16));
            int jitterPx = reeling ? (fs.reelHeld ? 2 : 1) : (nibble ? 2 : 0);
            vfx.LifeSkillVfxManager.drawPixelCatenaryLine(g2, rx, ry, bx, by - 4, sagPx, jitterPx);

            if (inFlight) {
                BufferedImage bob = combat.CombatSpriteBank.loadLifeVfx("bobber_float_1");
                combat.CombatSpriteBank.drawCenteredNearest(g2, bob, bx, by, 2);
            } else if (reeling) {
                // Live whitewater fish thrash directly at the bobber tile behind the BobberBar UI!
                int tf = 1 + (int) ((gp.frameCount / 4) % 4);
                BufferedImage thrash = combat.CombatSpriteBank.loadLifeVfx("reel_thrash_" + tf);
                combat.CombatSpriteBank.drawCenteredNearest(g2, thrash, targetBx, targetBy - 2, 2);
            } else {
                // Hand-sculpted 16-bit expanding pixel water ripples (two staggered rings)
                int rip1 = 1 + (int) ((gp.frameCount / 7) % 5);
                int rip2 = 1 + (int) (((gp.frameCount + 17) / 7) % 5);
                BufferedImage rImg1 = combat.CombatSpriteBank.loadLifeVfx("water_ripple_" + rip1);
                BufferedImage rImg2 = combat.CombatSpriteBank.loadLifeVfx("water_ripple_" + rip2);
                combat.CombatSpriteBank.drawCenteredNearest(g2, rImg1, targetBx, targetBy + 2, 2);
                if (rip1 != rip2) {
                    combat.CombatSpriteBank.drawCenteredNearest(g2, rImg2, targetBx, targetBy + 2, 2);
                }

                if (nibble) {
                    int pf = 1 + (int) ((gp.frameCount / 4) % 3);
                    BufferedImage plunge = combat.CombatSpriteBank.loadLifeVfx("bobber_plunge_" + pf);
                    combat.CombatSpriteBank.drawCenteredNearest(g2, plunge, targetBx, targetBy + 2, 2);
                    int af = 1 + (int) ((gp.frameCount / 4) % 4);
                    BufferedImage alert = combat.CombatSpriteBank.loadLifeVfx("bite_alert_" + af);
                    combat.CombatSpriteBank.drawCenteredNearest(g2, alert, targetBx, targetBy - 44, 2);
                } else {
                    int bf = 1 + (int) ((gp.frameCount / 10) % 4);
                    BufferedImage bob = combat.CombatSpriteBank.loadLifeVfx("bobber_float_" + bf);
                    combat.CombatSpriteBank.drawCenteredNearest(g2, bob, targetBx, targetBy - 2, 2);
                }
            }

            if (!reeling) {
                String castArea = fishing.FishDefinition.areaForCast(gp.currentMap, fs.bobberCol, fs.bobberRow);
                int bannerY = (targetBy > gp.screenHeight - 170) ? 210 : (gp.screenHeight - 64);
                if (nibble) {
                    g2.setFont(UIFont.bold(16f));
                    UIFont.drawCentered(g2, "BITE IN " + castArea.toUpperCase() + "! PRESS [SPACE / J / ENTER]!",
                            gp.screenWidth / 2, bannerY, new Color(255, 228, 86), t.shadow);
                } else {
                    g2.setFont(UIFont.at(14f));
                    UIFont.drawCentered(g2, "Waiting for a bite in " + castArea
                            + " (Depth " + fs.clearWaterDistance + ")...   [Esc] Cancel",
                            gp.screenWidth / 2, bannerY, t.text, t.shadow);
                }
                return;
            }
        }

        if (fs.phase == fishing.FishingSystem.Phase.REELING && fs.activeBar != null) {
            fishing.BobberBar bar = fs.activeBar;
            int panelW = 240;
            int trackH = (int) fishing.BobberBar.TRACK_HEIGHT; // 360
            int panelH = trackH + 124;
            // Dock BobberBar cleanly beside the hero (never covering the straining hero & splashing bobber!)
            int x = (px + 86 + panelW <= gp.screenWidth - 20)
                    ? (px + 86)
                    : Math.max(20, px - panelW - 86);
            int y = Math.max(44, Math.min(gp.screenHeight - panelH - 24, (gp.screenHeight - panelH) / 2));

            UIChrome.panel(g2, t, x, y, panelW, panelH);

            g2.setFont(UIFont.bold(16f));
            UIFont.drawCentered(g2, "REELING IN!", x + panelW / 2, y + 28, t.accentLight, t.shadow);
            g2.setFont(UIFont.at(12f));
            String meta = fishing.FishDefinition.areaForCast(gp.currentMap, fs.bobberCol, fs.bobberRow)
                    + (bar.perfectCatch ? " - PERFECT" : "");
            UIFont.drawCentered(g2, meta, x + panelW / 2, y + 46,
                    bar.perfectCatch ? new Color(255, 224, 88) : t.textDim, t.shadow);
            int rTier = fs.getActiveRodTier();
            if ((rTier >= 2 && gp.player.tackleDurability > 0) || (rTier >= 1 && gp.player.hasEquippedBait())) {
                String rigTxt = (rTier >= 2 && gp.player.tackleDurability > 0
                        ? gp.player.equippedTackleName + " (" + gp.player.tackleDurability + ")" : "")
                        + ((rTier >= 2 && gp.player.tackleDurability > 0 && rTier >= 1 && gp.player.hasEquippedBait()) ? " - " : "")
                        + (rTier >= 1 && gp.player.hasEquippedBait()
                        ? gp.player.equippedBaitName + " x" + gp.player.equippedBaitCount : "");
                g2.setFont(UIFont.fit(g2, rigTxt, panelW - 18, 11f, 9f, false));
                UIFont.drawCentered(g2, rigTxt, x + panelW / 2, y + panelH - 12, new Color(156, 232, 255), t.shadow);
            }

            // Water column track with animated rising pixel bubbles
            int tx = x + 64;
            int ty = y + 58;
            int tw = 56;
            g2.setColor(new Color(22, 62, 108));
            g2.fillRoundRect(tx, ty, tw, trackH, 8, 8);
            g2.setColor(new Color(44, 118, 178));
            g2.fillRoundRect(tx + 4, ty + 4, tw - 8, trackH - 8, 6, 6);
            // Crisp rising pixel air bubbles inside water column
            for (int b = 0; b < 6; b++) {
                int bxBub = tx + 10 + ((b * 17 + 7) % (tw - 22));
                int byBub = ty + trackH - 12 - (int) ((gp.frameCount * (1 + (b % 2)) + b * 61) % (trackH - 20));
                g2.setColor(new Color(188, 240, 255, 160));
                g2.fillRect(bxBub, byBub, 4, 4);
                g2.setColor(new Color(245, 253, 255, 210));
                g2.fillRect(bxBub, byBub, 2, 2);
            }

            // Capture bar
            int barY = ty + (int) Math.round(bar.bobberBarPos);
            int barH = (int) Math.round(bar.bobberBarHeight);
            g2.setColor(bar.bobberInBar ? new Color(96, 232, 112, 230) : new Color(118, 178, 118, 165));
            g2.fillRoundRect(tx + 6, barY, tw - 12, barH, 6, 6);
            g2.setColor(bar.bobberInBar ? new Color(214, 255, 198) : new Color(72, 116, 76));
            g2.drawRoundRect(tx + 6, barY, tw - 12, barH, 6, 6);

            // Optional Treasure Chest on track
            if (bar.treasurePresent && !bar.treasureCaught) {
                int tryY = ty + (int) Math.round(bar.treasurePos);
                g2.drawImage(objectclass.WorldPixelSprites.get("chest_closed", 32, 32), tx + (tw - 32) / 2, tryY - 4, 32, 32, null);
                // Mini chest progress bar
                g2.setColor(new Color(20, 20, 28));
                g2.fillRect(tx + 14, tryY + 26, 28, 4);
                g2.setColor(new Color(255, 218, 72));
                g2.fillRect(tx + 14, tryY + 26, (int) Math.round(28 * bar.treasureCatchLevel), 4);
            }

            // Swimming fish
            int fy = ty + (int) Math.round(bar.fishPos);
            java.awt.image.BufferedImage fishIcon = objectclass.PixelArtIcons.get(bar.fish.iconKey, 32);
            g2.drawImage(fishIcon, tx + (tw - 32) / 2, fy - 2, 32, 32, null);

            // Vertical catch progress meter on right side of track
            int mx = tx + tw + 22;
            int mw = 24;
            g2.setColor(new Color(24, 26, 34));
            g2.fillRoundRect(mx, ty, mw, trackH, 6, 6);
            int fillH = (int) Math.round((trackH - 4) * bar.distanceFromCatching);
            Color meterColor = bar.distanceFromCatching > 0.65 ? new Color(98, 236, 112)
                    : (bar.distanceFromCatching > 0.30 ? new Color(248, 208, 72) : new Color(238, 84, 72));
            g2.setColor(meterColor);
            g2.fillRoundRect(mx + 2, ty + trackH - 2 - fillH, mw - 4, Math.max(0, fillH), 4, 4);

            g2.setFont(UIFont.at(12f));
            UIFont.drawCentered(g2, "Hold [Space-J] to lift - Release to sink",
                    x + panelW / 2, y + panelH - 30, t.textDim, t.shadow);
        }
    }

    /** Phase 6 Multi-Floor Mine Chamber (Floors 1..30) & 5-Floor Elevator Overlay. */
    public void drawMineScreen() {
        if (gp.mine == null) return;
        UITheme t = currentTheme;
        mining.MineFloor floor = gp.mine.currentFloor;

        int stratum = floor != null ? floor.stratum : 0;
        Color bgCol = stratum == 0 ? new Color(34, 28, 26)
                : (stratum == 1 ? new Color(22, 32, 46) : new Color(40, 20, 22));
        Color floorCol = stratum == 0 ? new Color(68, 56, 48)
                : (stratum == 1 ? new Color(54, 72, 92) : new Color(66, 36, 36));
        Color wallCol = stratum == 0 ? new Color(46, 38, 34)
                : (stratum == 1 ? new Color(34, 48, 66) : new Color(48, 24, 26));

        g2.setColor(bgCol);
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int tile = 48;
        int roomW = mining.MineFloor.COLS * tile; // 768
        int roomH = mining.MineFloor.ROWS * tile; // 576
        int ox = (gp.screenWidth - roomW) / 2;
        int oy = 84;

        // Draw floor tiles & walls
        for (int r = 0; r < mining.MineFloor.ROWS; r++) {
            for (int c = 0; c < mining.MineFloor.COLS; c++) {
                boolean border = (c == 0 || c == mining.MineFloor.COLS - 1 || r == 0 || r == mining.MineFloor.ROWS - 1);
                g2.setColor(border ? wallCol : ((c + r) % 2 == 0 ? floorCol : floorCol.darker()));
                g2.fillRect(ox + c * tile, oy + r * tile, tile, tile);
            }
        }

        // Animated flickering 16-bit cavern wall torches along the north rock face
        int[] torchCols = {3, 7, 11, 14};
        for (int i = 0; i < torchCols.length; i++) {
            int tc = torchCols[i];
            int tcx = ox + tc * tile + tile / 2;
            int tcy = oy + tile / 2 + 2;
            int tf = 1 + (int) (((gp.frameCount / 7) + i) % 4);
            int pulse = (tf % 2 == 0) ? 4 : 0;
            g2.setColor(new Color(255, 148, 48, 16));
            g2.fillOval(tcx - 42 - pulse, tcy - 34 - pulse, 84 + pulse * 2, 76 + pulse * 2);
            g2.setColor(new Color(255, 188, 72, 26));
            g2.fillOval(tcx - 24 - pulse / 2, tcy - 20 - pulse / 2, 48 + pulse, 44 + pulse);
            BufferedImage torchImg = combat.CombatSpriteBank.loadLifeVfx("mine_torch_" + tf);
            combat.CombatSpriteBank.drawCenteredNearest(g2, torchImg, tcx, tcy, 2);
        }

        if (floor != null) {
            // Entry ladder up
            drawMineLadder(ox + mining.MineFloor.ENTRY_COL * tile, oy + mining.MineFloor.ENTRY_ROW * tile, true);

            // Spawned ladder down
            if (floor.ladderSpawned) {
                drawMineLadder(ox + floor.ladderCol * tile, oy + floor.ladderRow * tile, false);
            }

            // Milestone chest (Floors 10, 20, 30)
            if (floor.hasMilestoneChest) {
                int cx = ox + floor.chestCol * tile;
                int cy = oy + floor.chestRow * tile;
                String key = floor.milestoneChestOpened ? "chest_open" : "chest_closed";
                g2.drawImage(objectclass.WorldPixelSprites.get(key, tile, tile), cx, cy, tile, tile, null);
            }

            // Rocks, veins & supply crates
            for (mining.MineFloor.MineRock rk : floor.rocks) {
                if (!rk.alive) continue;
                int rx = ox + rk.col * tile + (rk.shakeTicks > 0 ? ((rk.shakeTicks % 4 < 2) ? -2 : 2) : 0);
                int ry = oy + rk.row * tile;
                drawMineRock(rk, rx, ry, tile);
            }

            // Under-entity Mine combat VFX (fissures, warcry rings, traps, rain zones, runes, sigils, craters, ghosts)
            if (gp.fighterCombat != null) {
                gp.fighterCombat.vfx.drawMineLayer(g2, true, ox, oy);
            }
            if (gp.rangerCombat != null) {
                gp.rangerCombat.drawMineLayer(g2, true, ox, oy);
            }
            if (gp.scholarCombat != null) {
                gp.scholarCombat.drawMineLayer(g2, true, ox, oy);
            }
            if (gp.wandererCombat != null) {
                gp.wandererCombat.drawMineLayer(g2, true, ox, oy);
            }
            if (gp.bombs != null) {
                gp.bombs.drawMineLayer(g2, true, ox, oy);
            }
            if (gp.lifeVfx != null) {
                gp.lifeVfx.drawMineLayer(g2, true, ox, oy);
            }

            // Enemies
            for (mining.MineFloor.MineEnemy en : floor.enemies) {
                if (!en.alive) continue;
                int stunJit = (en.stunTicks > 0 && (en.stunTicks % 4 < 2)) ? -1 : 1;
                int ex = ox + (int) Math.round(en.x) + (en.stunTicks > 0 ? stunJit : 0)
                        + (gp.fighterCombat != null ? gp.fighterCombat.vfx.screenShakeX : 0);
                int ey = oy + (int) Math.round(en.y)
                        + (gp.fighterCombat != null ? gp.fighterCombat.vfx.screenShakeY : 0);
                String slimeKey = en.hurtTicks > 0 ? "mine_slime_hurt"
                        : (stratum == 0 ? "mine_slime_green"
                        : (stratum == 1 ? "mine_slime_frost" : "mine_slime_ember"));
                g2.drawImage(objectclass.WorldPixelSprites.get(slimeKey, tile, tile), ex, ey, tile, tile, null);
            }

            // Player inside mine (rendered live with 5-layer hero equipment, combat poses & class Auras)
            int px = ox + (int) Math.round(gp.mine.playerX)
                    + (gp.fighterCombat != null ? gp.fighterCombat.vfx.screenShakeX : 0);
            int py = oy + (int) Math.round(gp.mine.playerY)
                    + (gp.fighterCombat != null ? gp.fighterCombat.vfx.screenShakeY : 0);
            int liftY = gp.fighterCombat != null ? gp.fighterCombat.getVerticalLiftPx(true) : 0;
            if (gp.fighterCombat != null && gp.fighterCombat.isSovereignAuraActive()) {
                int af = 1 + (int) ((gp.frameCount / 5) % 4);
                BufferedImage aura = combat.CombatSpriteBank.loadVfx("sovereign_aura_" + af);
                combat.CombatSpriteBank.drawCenteredNearest(g2, aura, px + tile / 2, py + liftY + tile / 2, 2);
            }
            if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive() && gp.rangerCombat.isEagleEyeActive()) {
                int af = 1 + (int) ((gp.frameCount / 5) % 4);
                BufferedImage aura = combat.CombatSpriteBank.loadRangerVfx("eagle_aura_" + af);
                combat.CombatSpriteBank.drawCenteredNearest(g2, aura, px + tile / 2, py + liftY + tile / 2, 2);
            }
            if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive() && gp.scholarCombat.isAstralAuraActive()) {
                int af = 1 + (int) ((gp.frameCount / 5) % 4);
                BufferedImage aura = combat.CombatSpriteBank.loadScholarVfx("astral_aura_" + af);
                combat.CombatSpriteBank.drawCenteredNearest(g2, aura, px + tile / 2, py + liftY + tile / 2, 2);
            }
            if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive() && gp.wandererCombat.isEclipseActive()) {
                int af = 1 + (int) ((gp.frameCount / 5) % 4);
                BufferedImage aura = combat.CombatSpriteBank.loadWandererVfx("eclipse_aura_" + af);
                combat.CombatSpriteBank.drawCenteredNearest(g2, aura, px + tile / 2, py + liftY + tile / 2 + 8, 2);
            }
            HeroSpriteRenderer.CombatPose minePose;
            if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                minePose = gp.rangerCombat.getActiveCombatPose(true);
            } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                minePose = gp.scholarCombat.getActiveCombatPose(true);
            } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                minePose = gp.wandererCombat.getActiveCombatPose(true);
            } else if (gp.fighterCombat != null) {
                minePose = gp.fighterCombat.getActiveCombatPose(true);
            } else {
                minePose = HeroSpriteRenderer.CombatPose.IDLE;
            }
            int mineFrame = (minePose != HeroSpriteRenderer.CombatPose.IDLE || gp.mine.swingTicks > 0) ? 1
                    : ((gp.keyH.upPressed || gp.keyH.downPressed || gp.keyH.leftPressed || gp.keyH.rightPressed)
                    ? (int) ((gp.frameCount / 7) % 4) : 0);
            Composite oldMineC = g2.getComposite();
            if (gp.wandererCombat != null && gp.wandererCombat.isStealthed()) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
            }
            gp.player.drawLayeredHeroAt(g2, px, py + liftY, gp.mine.playerDir, mineFrame, minePose, true);
            g2.setComposite(oldMineC);
            if (gp.fighterCombat != null && gp.fighterCombat.isGuarding()) {
                int wf = 1 + (int) ((gp.frameCount / 8) % 2);
                BufferedImage ward = combat.CombatSpriteBank.loadVfx("guard_ward_" + wf);
                combat.CombatSpriteBank.drawCenteredNearest(g2, ward, px + tile / 2, py + liftY + tile / 2, 2);
            }
            if (gp.rangerCombat != null && gp.rangerCombat.isAiming()) {
                BufferedImage ring = combat.CombatSpriteBank.loadRangerVfx("aim_ring_" + gp.rangerCombat.getAimRingFrame());
                combat.CombatSpriteBank.drawCenteredNearest(g2, ring, px + tile / 2, py + liftY + tile / 2, 2);
            }
            if (gp.scholarCombat != null && gp.scholarCombat.isBarrierActive()) {
                int wf = 1 + (int) ((gp.frameCount / 8) % 2);
                BufferedImage ward = combat.CombatSpriteBank.loadScholarVfx("barrier_ward_" + wf);
                combat.CombatSpriteBank.drawCenteredNearest(g2, ward, px + tile / 2, py + liftY + tile / 2, 2);
            }
            if (gp.wandererCombat != null && gp.wandererCombat.isVeilActive()) {
                int wf = 1 + (int) ((gp.frameCount / 7) % 2);
                BufferedImage veil = combat.CombatSpriteBank.loadWandererVfx("shadow_veil_" + wf);
                combat.CombatSpriteBank.drawCenteredNearest(g2, veil, px + tile / 2, py + liftY + tile / 2, 2);
            } else if (gp.wandererCombat != null && gp.wandererCombat.isStealthed()) {
                int sf = 1 + (int) ((gp.frameCount / 8) % 2);
                BufferedImage sh = combat.CombatSpriteBank.loadWandererVfx("stealth_shimmer_" + sf);
                combat.CombatSpriteBank.drawCenteredNearest(g2, sh, px + tile / 2, py + liftY + tile / 2, 2);
            }

            // Over-entity Mine combat VFX
            if (gp.rangerCombat != null) {
                gp.rangerCombat.drawMineLayer(g2, false, ox, oy);
            }
            if (gp.scholarCombat != null) {
                gp.scholarCombat.drawMineLayer(g2, false, ox, oy);
            }
            if (gp.wandererCombat != null) {
                gp.wandererCombat.drawMineLayer(g2, false, ox, oy);
            }
            if (gp.fighterCombat != null) {
                gp.fighterCombat.vfx.drawMineLayer(g2, false, ox, oy);
            }
            if (gp.bombs != null) {
                gp.bombs.drawMineLayer(g2, false, ox, oy);
            }
            if (gp.lifeVfx != null) {
                gp.lifeVfx.drawMineLayer(g2, false, ox, oy);
            }

            // Atmospheric Mine Cavern lighting punched open by wall torches, lit bombs & Glow Ring / Iridium Band!
            drawMineCavernLighting(ox, oy, roomW, roomH, stratum, px + tile / 2, py + tile / 2, torchCols);

            // Top-right mine floor badge
            int bw = 376;
            int bx = gp.screenWidth - bw - 20;
            UIChrome.panel(g2, t, bx, 20, bw, 58);
            g2.setFont(UIFont.bold(16f));
            UIFont.draw(g2, "FLOOR " + floor.floorNumber + "  •  " + floor.getStratumName().toUpperCase(),
                    bx + 14, 45, t.accentLight, t.shadow);
            g2.setFont(UIFont.at(12f));
            String mineHint;
            if (gp.fighterCombat != null && gp.fighterCombat.isFighterActive()) {
                mineHint = "[J/Space] Combo   [H] Guard   [U-P / Y] Skills   [Tab] Lift";
            } else if (gp.rangerCombat != null && gp.rangerCombat.isRangerActive()) {
                mineHint = "[J/Space] Volley   [H] Snipe   [U-P / Y] Skills   [Tab] Lift";
            } else if (gp.scholarCombat != null && gp.scholarCombat.isScholarActive()) {
                mineHint = "[J/Space] Cast   [H] Ward   [U-P / Y] Spells   [Tab] Lift";
            } else if (gp.wandererCombat != null && gp.wandererCombat.isWandererActive()) {
                mineHint = "[J/Space] Flurry   [H] Veil   [U-P / Y] Skills   [Tab] Lift";
            } else {
                mineHint = "[Space] Mine/Hit  [E] Ladder/Chest  [Tab] Elevator  [Esc] Exit";
            }
            UIFont.draw(g2, mineHint, bx + 14, 65, t.textDim, t.shadow);
        }

        // 5-Floor Mine Elevator Modal
        if (gp.mine.elevatorMenuOpen) {
            g2.setColor(new Color(0, 0, 0, 160));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
            int ew = 360;
            int eh = 380;
            int ex = (gp.screenWidth - ew) / 2;
            int ey = (gp.screenHeight - eh) / 2;
            UIChrome.panel(g2, t, ex, ey, ew, eh);
            g2.setFont(UIFont.bold(22f));
            UIFont.drawCentered(g2, "MINE ELEVATOR", ex + ew / 2, ey + 40, t.accentLight, t.shadow);
            g2.setFont(UIFont.at(13f));
            UIFont.drawCentered(g2, "Deepest Floor Reached: " + gp.mine.highestFloorReached + " / 30",
                    ex + ew / 2, ey + 62, t.textDim, t.shadow);
            UIChrome.divider(g2, t, ex + 20, ey + 74, ew - 40);

            java.util.List<Integer> stops = gp.mine.getUnlockedElevatorFloors();
            int cursor = Math.max(0, Math.min(stops.size() - 1, gp.mine.elevatorCursor));
            for (int i = 0; i < stops.size(); i++) {
                int fl = stops.get(i);
                int ry = ey + 88 + i * 36;
                boolean sel = (i == cursor);
                UIChrome.slotRect(g2, t, ex + 28, ry, ew - 56, 30);
                if (sel) {
                    g2.setColor(t.accentLight);
                    g2.drawRoundRect(ex + 29, ry + 1, ew - 58, 28, 6, 6);
                }
                String area = fl <= 10 ? "Copper Galleries" : (fl <= 20 ? "Frost Caverns" : "Ember Depths");
                g2.setFont(UIFont.bold(14f));
                UIFont.draw(g2, "Floor " + fl + "  —  " + area, ex + 42, ry + 20,
                        sel ? t.accentLight : t.text, t.shadow);
            }
            g2.setFont(UIFont.at(12f));
            UIFont.drawCentered(g2, "[W/S] Choose Stop   [Enter] Descend   [Esc] Close",
                    ex + ew / 2, ey + eh - 18, t.textDim, t.shadow);
        }
    }

    private void drawMineLadder(int x, int y, boolean up) {
        String key = up ? "mine_ladder_up" : "mine_ladder_down";
        g2.drawImage(objectclass.WorldPixelSprites.get(key, gp.PlayerTileSize, gp.PlayerTileSize),
                x, y, gp.PlayerTileSize, gp.PlayerTileSize, null);
    }

    private void drawMineRock(mining.MineFloor.MineRock rk, int x, int y, int tile) {
        String key;
        switch (rk.kind) {
            case SUPPLY_CRATE: key = "mine_crate"; break;
            case COPPER_VEIN: key = "mine_copper_vein"; break;
            case IRON_VEIN: key = "mine_iron_vein"; break;
            case GOLD_VEIN: key = "mine_gold_vein"; break;
            case GEM_NODE: key = "mine_gem_node"; break;
            case DENSE_BOULDER: key = "mine_dense_boulder"; break;
            case VOLCANIC_BOULDER: key = "mine_volcanic_boulder"; break;
            default: key = "mine_rock"; break;
        }
        g2.drawImage(objectclass.WorldPixelSprites.get(key, tile, tile), x, y, tile, tile, null);
        // Periodic subtle sparkle glint on rich ore veins & crystal gem nodes
        if (rk.kind == mining.MineFloor.RockKind.COPPER_VEIN
                || rk.kind == mining.MineFloor.RockKind.IRON_VEIN
                || rk.kind == mining.MineFloor.RockKind.GOLD_VEIN
                || rk.kind == mining.MineFloor.RockKind.GEM_NODE) {
            int phase = (int) Math.floorMod(gp.frameCount + rk.col * 23L + rk.row * 41L, 110);
            if (phase < 24) {
                int gf = 1 + (phase / 6);
                BufferedImage glint = combat.CombatSpriteBank.loadLifeVfx("ore_glint_" + gf);
                combat.CombatSpriteBank.drawCenteredNearest(g2, glint, x + tile / 2 + 6, y + tile / 2 - 4, 2);
            }
        }
        // Progressive hand-pixelled rock fracture cracks + mini HP bar when damaged
        if (rk.hp < rk.maxHp) {
            if (rk.kind != mining.MineFloor.RockKind.SUPPLY_CRATE) {
                double ratio = rk.hp / (double) Math.max(1, rk.maxHp);
                String crackKey = (ratio <= 0.45) ? "rock_crack_2" : "rock_crack_1";
                BufferedImage crack = combat.CombatSpriteBank.loadLifeVfx(crackKey);
                combat.CombatSpriteBank.drawCenteredNearest(g2, crack, x + tile / 2, y + tile / 2 + 2, 2);
            }
            g2.setColor(new Color(20, 20, 24, 210));
            g2.fillRect(x + 8, y + 2, tile - 16, 4);
            g2.setColor(new Color(246, 202, 76));
            g2.fillRect(x + 8, y + 2, Math.max(1, (int) Math.round((tile - 16) * (rk.hp / (double) rk.maxHp))), 4);
        }
    }

    /** Phase 6 Blacksmith Tool Upgrade, Geode Cracking & 4-Layer Hero Gear Forge Modal. */
    public void drawBlacksmithScreen() {
        UITheme t = currentTheme;
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 748;
        int h = 480;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;
        UIChrome.panel(g2, t, x, y, w, h);

        g2.setFont(UIFont.bold(24f));
        UIFont.draw(g2, "BLACKSMITH FORGE", x + 26, y + 42, t.text, t.shadow);
        g2.setFont(UIFont.bold(15f));
        UIFont.draw(g2, "Coins: " + gp.player.coin + "g", x + 26, y + 62, new Color(255, 224, 88), t.shadow);

        String[] tabs = {"TOOLS", "GEODES", "HERO GEAR"};
        int tabW = 112;
        int tabGap = 8;
        int tx = x + w - 24 - (tabs.length * tabW + (tabs.length - 1) * tabGap);
        for (int i = 0; i < tabs.length; i++) {
            boolean sel = (i == blacksmithTab);
            int bx = tx + i * (tabW + tabGap);
            UIChrome.slotRect(g2, t, bx, y + 18, tabW, 32);
            if (sel) {
                g2.setColor(t.accentLight);
                g2.drawRoundRect(bx + 1, y + 19, tabW - 2, 30, 6, 6);
            }
            g2.setFont(UIFont.bold(13f));
            UIFont.drawCentered(g2, tabs[i], bx + tabW / 2, y + 39,
                    sel ? t.accentLight : t.textDim, t.shadow);
        }
        UIChrome.divider(g2, t, x + 22, y + 74, w - 44);

        if (blacksmithTab == 0) {
            java.util.List<mining.BlacksmithSystem.UpgradeOffer> offers = gp.blacksmith.getAvailableUpgrades(gp.player);
            if (offers.isEmpty()) {
                g2.setFont(UIFont.bold(16f));
                UIFont.drawCentered(g2, "All carried tools are already upgraded to Gold (Tier 3)!",
                        x + w / 2, y + 220, new Color(148, 246, 152), t.shadow);
            } else {
                int cursor = Math.max(0, Math.min(offers.size() - 1, blacksmithCursor));
                for (int i = 0; i < offers.size(); i++) {
                    mining.BlacksmithSystem.UpgradeOffer o = offers.get(i);
                    int ry = y + 92 + i * 76;
                    boolean sel = (i == cursor);
                    boolean can = gp.blacksmith.canAffordUpgrade(gp.player, o);
                    UIChrome.slotRect(g2, t, x + 26, ry, w - 52, 68);
                    if (sel) {
                        g2.setColor(t.accentLight);
                        g2.drawRoundRect(x + 27, ry + 1, w - 54, 66, 6, 6);
                    }
                    g2.drawImage(objectclass.PixelArtIcons.get(o.iconKey, 48), x + 36, ry + 10, 48, 48, null);
                    g2.setFont(UIFont.bold(17f));
                    UIFont.draw(g2, o.fromName + "  ->  " + o.toName, x + 98, ry + 26,
                            can ? t.accentLight : t.text, t.shadow);
                    g2.setFont(UIFont.at(13f));
                    UIFont.draw(g2, o.benefit, x + 98, ry + 45, t.textDim, t.shadow);
                    int haveBars = gp.player.countItem(o.barName);
                    String costTxt = o.barQty + " " + o.barName + " (" + haveBars + ")  +  " + o.goldCost + "g";
                    UIFont.draw(g2, costTxt, x + 98, ry + 61,
                            can ? new Color(146, 244, 152) : new Color(246, 138, 112), t.shadow);
                }
            }
        } else if (blacksmithTab == 1) {
            int geodes = gp.player.countItem(objectclass.objGeode.objName);
            g2.drawImage(objectclass.PixelArtIcons.get("geode", 64), x + w / 2 - 32, y + 120, 64, 64, null);
            g2.setFont(UIFont.bold(20f));
            UIFont.drawCentered(g2, "CRACK RIVER GEODES (" + geodes + " in bag)",
                    x + w / 2, y + 216, t.accentLight, t.shadow);
            g2.setFont(UIFont.at(14f));
            UIFont.drawCentered(g2, "Cost: " + mining.BlacksmithSystem.GEODE_CRACK_COST
                    + "g per geode. Yields Ore, Coal, Gems, or Ancient Relics!",
                    x + w / 2, y + 248, t.text, t.shadow);
            boolean canCrack = geodes >= 1 && gp.player.coin >= mining.BlacksmithSystem.GEODE_CRACK_COST;
            g2.setFont(UIFont.bold(16f));
            UIFont.drawCentered(g2, canCrack ? "[Enter] Crack 1 Geode" : "Bring River Geodes & 25g",
                    x + w / 2, y + 296, canCrack ? new Color(146, 244, 152) : t.textDim, t.shadow);
        } else {
            HeroClass hero = gp.player.heroClass != null ? gp.player.heroClass : HeroClass.FIGHTER;
            java.util.List<mining.BlacksmithSystem.HeroGearOffer> offers = gp.blacksmith.getAvailableHeroGearOffers(gp.player);

            int listX = x + 24;
            int listW = 472;
            int prevX = listX + listW + 16;
            int prevW = w - (prevX - x) - 24;
            int prevY = y + 92;
            int prevH = 326;

            String previewArmor = gp.player.getActiveArmorLayer();
            String previewHead = gp.player.getActiveHeadLayer();
            String previewWeapon = gp.player.getActiveWeaponLayer();
            String previewShield = gp.player.getActiveShieldLayer();
            if (previewWeapon == null) previewWeapon = hero.starterWeaponLayer;

            if (offers.isEmpty()) {
                g2.setFont(UIFont.bold(16f));
                UIFont.drawCentered(g2, "All " + hero.displayName + " gear is forged to Endgame Tier!",
                        listX + listW / 2, y + 230, new Color(148, 246, 152), t.shadow);
            } else {
                int cursor = Math.max(0, Math.min(offers.size() - 1, blacksmithCursor));
                mining.BlacksmithSystem.HeroGearOffer focused = offers.get(cursor);
                if (focused.slot == objectclass.objHeroGear.Slot.WEAPON) previewWeapon = focused.layerId;
                else if (focused.slot == objectclass.objHeroGear.Slot.ARMOR) previewArmor = focused.layerId;
                else if (focused.slot == objectclass.objHeroGear.Slot.SHIELD) previewShield = focused.layerId;
                else previewHead = focused.layerId;

                int rowStep = offers.size() >= 4 ? 82 : 96;
                int cardH = offers.size() >= 4 ? 76 : 86;
                int iconYOff = (cardH - 48) / 2;

                for (int i = 0; i < offers.size(); i++) {
                    mining.BlacksmithSystem.HeroGearOffer o = offers.get(i);
                    int ry = y + 92 + i * rowStep;
                    boolean sel = (i == cursor);
                    boolean can = gp.blacksmith.canAffordHeroGear(gp.player, o);
                    UIChrome.slotRect(g2, t, listX, ry, listW, cardH);
                    if (sel) {
                        g2.setColor(t.accentLight);
                        g2.drawRoundRect(listX + 1, ry + 1, listW - 2, cardH - 2, 6, 6);
                    }
                    String kind = o.slot == objectclass.objHeroGear.Slot.ARMOR ? "armor"
                            : (o.slot == objectclass.objHeroGear.Slot.HEADGEAR ? "head"
                            : (o.slot == objectclass.objHeroGear.Slot.SHIELD ? "shield" : "weapon"));
                    BufferedImage icon = HeroSpriteRenderer.createGearIcon(o.hero, kind, o.layerId, 48);
                    Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                    g2.drawImage(icon, listX + 10, ry + iconYOff, 48, 48, null);
                    if (oldInterp != null) {
                        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
                    }

                    g2.setFont(UIFont.bold(15f));
                    String heading = o.slotLabel.toUpperCase() + " T" + o.toTier + "/" + o.maxTier + ":  " + o.toName;
                    UIFont.draw(g2, heading, listX + 68, ry + 24, can ? t.accentLight : t.text, t.shadow);
                    g2.setFont(UIFont.fit(g2, o.statSummary, listW - 80, 12f, 10f, false));
                    UIFont.draw(g2, o.statSummary, listX + 68, ry + 44, t.textDim, t.shadow);

                    int haveBars = gp.player.countItem(o.barName);
                    String costTxt = o.barQty + " " + o.barName + " (" + haveBars + ")  +  " + o.goldCost + "g";
                    g2.setFont(UIFont.bold(13f));
                    UIFont.draw(g2, costTxt, listX + 68, ry + cardH - 12,
                            can ? new Color(146, 244, 152) : new Color(246, 138, 112), t.shadow);
                }
            }

            // Right Live Paper-Doll Preview Box
            UIChrome.slotRect(g2, t, prevX, prevY, prevW, prevH);
            g2.setFont(UIFont.bold(13f));
            UIFont.drawCentered(g2, "LIVE PREVIEW", prevX + prevW / 2, prevY + 24, t.accent, t.shadow);
            g2.setColor(new Color(44, 54, 34, 135));
            g2.fillRect(prevX + 12, prevY + 36, prevW - 24, 196);
            int walkF = (int) ((UIMotion.millis() / 220) % 4);
            HeroSpriteRenderer.drawHeroCentered(
                    g2, hero, "down", walkF, previewArmor, previewHead, previewWeapon,
                    previewShield, HeroSpriteRenderer.CombatPose.IDLE,
                    prevX + 12, prevY + 36, prevW - 24, 196, true);
            g2.setFont(UIFont.bold(15f));
            UIFont.drawCentered(g2, hero.displayName + " • " + hero.role, prevX + prevW / 2, prevY + 258, t.text, t.shadow);
            g2.setFont(UIFont.at(12f));
            UIFont.drawCentered(g2, "ATK " + gp.player.attack + "   DEF " + gp.player.defense,
                    prevX + prevW / 2, prevY + 282, t.accentLight, t.shadow);
            g2.setFont(UIFont.at(11f));
            UIFont.drawCentered(g2, "Forging auto-equips", prevX + prevW / 2, prevY + 306, t.textDim, t.shadow);
        }

        g2.setFont(UIFont.at(13f));
        UIFont.drawCentered(g2, "[W/S] Select   [A/D] Tools / Geodes / Hero Gear   [Enter] Forge/Crack   [Esc] Close",
                x + w / 2, y + h - 18, t.textDim, t.shadow);
    }

    /** Phase 7 Island Restoration Hall (5 Wings, Bundle Donations & Minecart Fast-Travel). */
    public void drawRestorationHallScreen() {
        UITheme t = currentTheme;
        g2.setColor(new Color(0, 0, 0, 155));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 780;
        int h = 550;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;
        UIChrome.panel(g2, t, x, y, w, h);

        int done = gp.restoration.getCompletedWingCount();
        g2.setFont(UIFont.bold(24f));
        UIFont.draw(g2, "ISLAND RESTORATION HALL (" + done + "/5 WINGS)", x + 26, y + 42, t.accentLight, t.shadow);

        // 5 Wing tabs
        java.util.List<restoration.RestorationWing> wings = gp.restoration.getWings();
        int idx = Math.max(0, Math.min(wings.size() - 1, restorationWingIdx));
        int tabW = 140;
        for (int i = 0; i < wings.size(); i++) {
            restoration.RestorationWing wg = wings.get(i);
            int tx = x + 24 + i * (tabW + 8);
            int ty = y + 58;
            boolean sel = (i == idx);
            UIChrome.slotRect(g2, t, tx, ty, tabW, 38);
            if (sel) {
                g2.setColor(t.accentLight);
                g2.drawRoundRect(tx + 1, ty + 1, tabW - 2, 36, 6, 6);
            }
            g2.setFont(UIFont.bold(12f));
            String shortTitle = wg.displayName.replace(" Wing", "");
            Color c = wg.completed ? new Color(255, 224, 86) : (sel ? t.accentLight : t.text);
            UIFont.drawCentered(g2, shortTitle, tx + tabW / 2, ty + 16, c, t.shadow);
            g2.setFont(UIFont.at(11f));
            UIFont.drawCentered(g2, wg.completed ? "RESTORED" : (wg.donatedCount() + "/" + wg.slots.size()),
                    tx + tabW / 2, ty + 31, wg.completed ? new Color(142, 246, 152) : t.textDim, t.shadow);
        }

        restoration.RestorationWing active = wings.get(idx);
        UIChrome.divider(g2, t, x + 24, y + 106, w - 48);

        g2.setFont(UIFont.bold(19f));
        UIFont.draw(g2, active.displayName + "  —  Reward: " + active.upgradeTitle,
                x + 28, y + 132, active.completed ? new Color(255, 224, 86) : t.text, t.shadow);
        g2.setFont(UIFont.at(13f));
        UIFont.draw(g2, active.upgradeDescription, x + 28, y + 154, t.textDim, t.shadow);

        // Educational Field Note tip box
        UIChrome.slotRect(g2, t, x + 28, y + 166, w - 56, 36);
        g2.setFont(UIFont.at(13f));
        UIFont.draw(g2, "Field Note: " + active.educationalTip, x + 40, y + 189, new Color(168, 228, 255), t.shadow);

        // Bundle slots
        int slotCursor = Math.max(0, Math.min(active.slots.size() - 1, restorationSlotCursor));
        for (int i = 0; i < active.slots.size(); i++) {
            restoration.RestorationWing.BundleSlot slot = active.slots.get(i);
            int sy = y + 216 + i * 54;
            boolean sel = (i == slotCursor);
            boolean canDonate = gp.restoration.canDonateSlot(gp.player, active, i);
            UIChrome.slotRect(g2, t, x + 28, sy, w - 56, 46);
            if (sel) {
                g2.setColor(t.accentLight);
                g2.drawRoundRect(x + 29, sy + 1, w - 58, 44, 6, 6);
            }
            g2.setFont(UIFont.bold(15f));
            UIFont.draw(g2, (slot.donated ? "[DONE] " : "[ ] ") + slot.displayRequirement(),
                    x + 44, sy + 29,
                    slot.donated ? new Color(148, 246, 152) : (canDonate ? t.accentLight : t.text), t.shadow);
            g2.setFont(UIFont.at(13f));
            String rightLabel = slot.donated ? "Donated" : (canDonate ? "[Enter] Donate" : "Not ready");
            UIFont.draw(g2, rightLabel, x + w - 160, sy + 29,
                    slot.donated ? new Color(148, 246, 152) : (canDonate ? new Color(255, 224, 86) : t.textDim), t.shadow);
        }

        // Unlocked Minecart Fast Travel & Panning quick bar
        int barY = y + h - 76;
        UIChrome.slotRect(g2, t, x + 28, barY, w - 56, 36);
        g2.setFont(UIFont.at(12f));
        String extra = gp.restoration.isMinecartsRepaired()
                ? "Minecart Fast Travel: [1] Town  [2] Hub  [3] Mine  [4] Forest"
                : "Restore Foundry Wing to unlock Island Minecart Fast Travel";
        if (gp.restoration.isBoulderCleared()) {
            extra += "   |   [P] Pan Shimmering Cove";
        }
        UIFont.draw(g2, extra, x + 40, barY + 23, new Color(255, 224, 112), t.shadow);

        g2.setFont(UIFont.at(13f));
        UIFont.drawCentered(g2, "[A/D] Switch Wing   [W/S] Select Slot   [Enter] Donate   [Esc] Close",
                x + w / 2, y + h - 16, t.textDim, t.shadow);
    }

    /** Phase 7 Strictly Optional Town Noticeboard (Weekly Special Orders & QnA Challenges). */
    public void drawNoticeboardScreen() {
        UITheme t = currentTheme;
        g2.setColor(new Color(0, 0, 0, 155));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 720;
        int h = 490;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;
        UIChrome.panel(g2, t, x, y, w, h);

        g2.setFont(UIFont.bold(24f));
        UIFont.draw(g2, "TOWN NOTICEBOARD (OPTIONAL)", x + 26, y + 42, t.accentLight, t.shadow);

        if (gp.noticeboard.activeQuiz != null && gp.noticeboard.activeQuestion != null) {
            UIChrome.divider(g2, t, x + 24, y + 58, w - 48);
            g2.setFont(UIFont.bold(17f));
            UIFont.draw(g2, gp.noticeboard.activeQuiz.title, x + 28, y + 86, new Color(255, 224, 96), t.shadow);

            g2.setFont(UIFont.at(16f));
            int qy = y + 122;
            for (String line : wrapText(gp.noticeboard.activeQuestion.questionText, w - 64)) {
                UIFont.draw(g2, line, x + 28, qy, t.text, t.shadow);
                qy += 24;
            }
            int cy = qy + 20;
            String[] choices = gp.noticeboard.activeQuestion.choices;
            for (int i = 0; i < choices.length; i++) {
                boolean sel = (i == gp.noticeboard.quizChoiceCursor);
                UIChrome.slotRect(g2, t, x + 28, cy + i * 54, w - 56, 46);
                if (sel) {
                    g2.setColor(t.accentLight);
                    g2.drawRoundRect(x + 29, cy + i * 54 + 1, w - 58, 44, 6, 6);
                }
                g2.setFont(UIFont.bold(15f));
                UIFont.draw(g2, (char) ('A' + i) + ")  " + choices[i], x + 44, cy + i * 54 + 29,
                        sel ? t.accentLight : t.text, t.shadow);
            }
            g2.setFont(UIFont.at(13f));
            UIFont.drawCentered(g2, "[W/S] Choose Answer   [Enter] Submit   [Esc] Back (Zero Penalty)",
                    x + w / 2, y + h - 18, t.textDim, t.shadow);
            return;
        }

        // Tabs: Special Orders vs Optional Quiz Challenges
        String[] tabs = {"SPECIAL ORDERS", "QUIZ BONUSES"};
        int tx = x + w - 296;
        for (int i = 0; i < tabs.length; i++) {
            boolean sel = (i == noticeboardTab);
            UIChrome.slotRect(g2, t, tx + i * 140, y + 16, 132, 32);
            if (sel) {
                g2.setColor(t.accentLight);
                g2.drawRoundRect(tx + i * 140 + 1, y + 17, 130, 30, 6, 6);
            }
            g2.setFont(UIFont.bold(12f));
            UIFont.drawCentered(g2, tabs[i], tx + i * 140 + 66, y + 36,
                    sel ? t.accentLight : t.textDim, t.shadow);
        }
        UIChrome.divider(g2, t, x + 24, y + 60, w - 48);

        if (noticeboardTab == 0) {
            java.util.List<restoration.NoticeboardSystem.SpecialOrder> orders = gp.noticeboard.getOrders();
            int cursor = Math.max(0, Math.min(orders.size() - 1, noticeboardCursor));
            for (int i = 0; i < orders.size(); i++) {
                restoration.NoticeboardSystem.SpecialOrder o = orders.get(i);
                int ry = y + 76 + i * 86;
                boolean sel = (i == cursor);
                boolean done = gp.noticeboard.isOrderCompleted(o.id);
                boolean ready = gp.noticeboard.canCompleteOrder(gp.player, o);
                UIChrome.slotRect(g2, t, x + 26, ry, w - 52, 76);
                if (sel) {
                    g2.setColor(t.accentLight);
                    g2.drawRoundRect(x + 27, ry + 1, w - 54, 74, 6, 6);
                }
                g2.setFont(UIFont.bold(16f));
                UIFont.draw(g2, (done ? "[CLAIMED] " : "") + o.title, x + 40, ry + 26,
                        done ? new Color(148, 246, 152) : (ready ? t.accentLight : t.text), t.shadow);
                g2.setFont(UIFont.at(13f));
                UIFont.draw(g2, o.description, x + 40, ry + 46, t.textDim, t.shadow);
                UIFont.draw(g2, "Reward: +" + o.rewardCoins + "g & " + o.rewardItemName + " x" + o.rewardItemQty,
                        x + 40, ry + 64, new Color(255, 224, 96), t.shadow);
            }
        } else {
            java.util.List<restoration.NoticeboardSystem.QuizChallenge> quizzes = gp.noticeboard.getQuizzes();
            int cursor = Math.max(0, Math.min(quizzes.size() - 1, noticeboardCursor));
            for (int i = 0; i < quizzes.size(); i++) {
                restoration.NoticeboardSystem.QuizChallenge q = quizzes.get(i);
                int ry = y + 76 + i * 86;
                boolean sel = (i == cursor);
                boolean done = gp.noticeboard.isQuizCompleted(q.id);
                UIChrome.slotRect(g2, t, x + 26, ry, w - 52, 76);
                if (sel) {
                    g2.setColor(t.accentLight);
                    g2.drawRoundRect(x + 27, ry + 1, w - 54, 74, 6, 6);
                }
                g2.setFont(UIFont.bold(16f));
                UIFont.draw(g2, (done ? "[CLAIMED] " : "") + q.title, x + 40, ry + 28,
                        done ? new Color(148, 246, 152) : t.accentLight, t.shadow);
                g2.setFont(UIFont.at(13f));
                UIFont.draw(g2, "Optional bonus quiz — never required, zero penalty on retry.", x + 40, ry + 48, t.textDim, t.shadow);
                UIFont.draw(g2, "Reward: +" + q.rewardCoins + "g & " + q.rewardItemName + " x" + q.rewardItemQty,
                        x + 40, ry + 66, new Color(255, 224, 96), t.shadow);
            }
        }

        g2.setFont(UIFont.at(13f));
        UIFont.drawCentered(g2, "[W/S] Select   [A/D] Orders/Quiz   [Enter] Claim/Start   [Esc] Close",
                x + w / 2, y + h - 18, t.textDim, t.shadow);
    }

    /** Atmospheric Mine cavern gloom punched open by north wall torches, lit bombs & Glow Ring / Iridium Band halo. */
    private void drawMineCavernLighting(int ox, int oy, int roomW, int roomH, int stratum,
                                        int playerCx, int playerCy, int[] torchCols) {
        if (mineDarknessBuffer == null || mineDarknessBuffer.getWidth() != roomW || mineDarknessBuffer.getHeight() != roomH) {
            mineDarknessBuffer = new BufferedImage(roomW, roomH, BufferedImage.TYPE_INT_ARGB_PRE);
        }
        float darknessAlpha = stratum == 0 ? 0.24f : (stratum == 1 ? 0.34f : 0.42f);
        Graphics2D dg = mineDarknessBuffer.createGraphics();
        dg.setComposite(AlphaComposite.Src);
        dg.setColor(new Color(8, 10, 22, 235));
        dg.fillRect(0, 0, roomW, roomH);

        dg.setComposite(AlphaComposite.DstOut);
        float[] cutFracs = {0.0f, 0.45f, 0.78f, 1.0f};
        Color[] cutCols = {
                new Color(0, 0, 0, 255),
                new Color(0, 0, 0, 210),
                new Color(0, 0, 0, 95),
                new Color(0, 0, 0, 0)
        };

        // 1. Player natural sight + dramatic Glow Ring / Iridium Band / Lantern halo!
        int lightRad = gp.player != null ? gp.player.getEffectiveLightRadius() : -1;
        float playerRad = (lightRad > 0) ? Math.max(185f, lightRad * 1.05f) : 96f;
        int lpX = playerCx - ox;
        int lpY = playerCy - oy;
        dg.setPaint(new java.awt.RadialGradientPaint(lpX, lpY, playerRad, cutFracs, cutCols));
        dg.fillOval((int) (lpX - playerRad), (int) (lpY - playerRad), (int) (playerRad * 2), (int) (playerRad * 2));

        // 2. North wall cavern torches
        for (int tc : torchCols) {
            int tx = tc * 48 + 24;
            int ty = 26;
            float tr = 128f;
            dg.setPaint(new java.awt.RadialGradientPaint(tx, ty, tr, cutFracs, cutCols));
            dg.fillOval((int) (tx - tr), (int) (ty - tr), (int) (tr * 2), (int) (tr * 2));
        }

        // 3. Lit bombs & explosion flashes
        java.util.List<int[]> bombLights = new java.util.ArrayList<>();
        if (gp.bombs != null) {
            gp.bombs.collectMineScreenLights(ox, oy, bombLights);
        }
        for (int[] bl : bombLights) {
            int lx = bl[0] - ox;
            int ly = bl[1] - oy;
            float lr = bl[2];
            dg.setPaint(new java.awt.RadialGradientPaint(lx, ly, lr, cutFracs, cutCols));
            dg.fillOval((int) (lx - lr), (int) (ly - lr), (int) (lr * 2), (int) (lr * 2));
        }
        dg.dispose();

        Composite oldComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, darknessAlpha));
        g2.drawImage(mineDarknessBuffer, ox, oy, null);

        // Warm golden ambient glow halo around the player when wearing Glow Ring / Iridium Band
        if (lightRad > 0) {
            g2.setComposite(AlphaComposite.SrcOver);
            float bloomR = Math.min(240f, lightRad * 0.78f);
            boolean iridium = (gp.player.currentRing1 != null && objectclass.objRing.IRIDIUM_BAND.equals(gp.player.currentRing1.name))
                    || (gp.player.currentRing2 != null && objectclass.objRing.IRIDIUM_BAND.equals(gp.player.currentRing2.name));
            Color[] bloomCols = iridium
                    ? new Color[]{new Color(230, 198, 255, 42), new Color(255, 224, 132, 22), new Color(180, 132, 255, 0)}
                    : new Color[]{new Color(255, 232, 148, 46), new Color(255, 192, 86, 22), new Color(245, 160, 56, 0)};
            g2.setPaint(new java.awt.RadialGradientPaint(playerCx, playerCy, bloomR,
                    new float[]{0.0f, 0.55f, 1.0f}, bloomCols));
            g2.fillOval((int) (playerCx - bloomR), (int) (playerCy - bloomR), (int) (bloomR * 2), (int) (bloomR * 2));
        }
        g2.setComposite(oldComp);
    }

    /** Adventurer's Guild Modal (guildState): Monster Slayer Goals & Bomb/Ring Supply Shop. */
    public void drawGuildScreen() {
        if (gp.guild == null) return;
        UITheme t = currentTheme;
        g2.setColor(new Color(0, 0, 0, 155));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 780;
        int h = 560;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;
        UIChrome.panel(g2, t, x, y, w, h);

        g2.setFont(UIFont.bold(24f));
        UIFont.draw(g2, "ADVENTURER'S GUILD", x + 26, y + 42, t.accentLight, t.shadow);

        // Tabs: SLAYER GOALS | GUILD SHOP
        String[] tabs = {"SLAYER GOALS", "GUILD SHOP"};
        int tx = x + w - 414;
        for (int i = 0; i < tabs.length; i++) {
            boolean sel = (i == guildTab);
            int tw = 136;
            UIChrome.slotRect(g2, t, tx + i * (tw + 8), y + 16, tw, 32);
            if (sel) {
                g2.setColor(t.accentLight);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(tx + i * (tw + 8) + 1, y + 17, tw - 2, 30, 6, 6);
            }
            g2.setFont(UIFont.bold(12f));
            UIFont.drawCentered(g2, tabs[i], tx + i * (tw + 8) + tw / 2, y + 36,
                    sel ? t.accentLight : t.textDim, t.shadow);
        }

        // Player Gold badge at top-right
        String coinStr = gp.player.coin + "g";
        g2.setFont(UIFont.bold(17f));
        int cw = g2.getFontMetrics().stringWidth(coinStr);
        UIFont.draw(g2, coinStr, x + w - 26 - cw, y + 39, new Color(255, 224, 88), t.shadow);
        UIChrome.divider(g2, t, x + 24, y + 58, w - 48);

        if (guildTab == 0) {
            java.util.List<guild.MonsterSlayerGuild.SlayerGoal> goals = gp.guild.getGoals();
            int cursor = goals.isEmpty() ? 0 : Math.max(0, Math.min(goals.size() - 1, guildCursor));
            int rowY0 = y + 70;
            int rowH = 66;
            int gap = 6;
            for (int i = 0; i < goals.size(); i++) {
                guild.MonsterSlayerGuild.SlayerGoal g = goals.get(i);
                int ry = rowY0 + i * (rowH + gap);
                boolean sel = (i == cursor);
                UIChrome.slotRect(g2, t, x + 24, ry, w - 48, rowH);
                if (sel) {
                    g2.setColor(t.accentLight);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(x + 25, ry + 1, w - 50, rowH - 2, 6, 6);
                }

                // Reward Ring icon box
                UIChrome.slot(g2, t, x + 34, ry + 9, 48, g.isReadyToClaim());
                BufferedImage rIcon = objectclass.PixelArtIcons.get(g.iconKey, 48);
                g2.drawImage(rIcon, x + 36, ry + 11, 44, 44, null);

                int textX = x + 94;
                g2.setFont(UIFont.bold(15f));
                Color titleCol = g.claimed ? new Color(148, 246, 152)
                        : (g.isReadyToClaim() ? new Color(255, 226, 92) : t.text);
                UIFont.draw(g2, g.title, textX, ry + 23, titleCol, t.shadow);

                g2.setFont(UIFont.at(12f));
                UIFont.draw(g2, g.targetLabel, textX, ry + 40, t.textDim, t.shadow);
                UIFont.draw(g2, "Reward: " + g.rewardSummary(), textX, ry + 57, new Color(255, 224, 96), t.shadow);

                // Right-aligned status badge + progress bar
                int barW = 190;
                int barX = x + w - 40 - barW;
                String statusText = g.claimed ? "CLAIMED"
                        : (g.isReadyToClaim() ? "[ENTER] CLAIM REWARD!" : (g.progress + " / " + g.target + " SLAIN"));
                g2.setFont(UIFont.bold(13f));
                int stW = g2.getFontMetrics().stringWidth(statusText);
                Color stCol = g.claimed ? new Color(148, 246, 152)
                        : (g.isReadyToClaim() ? new Color(255, 226, 92) : t.accentLight);
                UIFont.draw(g2, statusText, barX + barW - stW, ry + 25, stCol, t.shadow);

                g2.setColor(new Color(22, 24, 30, 220));
                g2.fillRoundRect(barX, ry + 34, barW, 14, 5, 5);
                float ratio = Math.min(1f, g.progress / (float) Math.max(1, g.target));
                int fillW = Math.round((barW - 4) * ratio);
                if (fillW > 0) {
                    g2.setColor(g.claimed ? new Color(118, 228, 128)
                            : (g.isReadyToClaim() ? new Color(255, 214, 72) : t.accent));
                    g2.fillRoundRect(barX + 2, ry + 36, fillW, 10, 4, 4);
                }
            }
        } else {
            java.util.List<guild.MonsterSlayerGuild.ShopOffer> offers = gp.guild.getShopOffers();
            int cursor = offers.isEmpty() ? 0 : Math.max(0, Math.min(offers.size() - 1, guildCursor));

            int listX = x + 24;
            int listY = y + 72;
            int listW = 392;
            int rowH = 48;
            int visibleRows = 8;
            int scrollStart = Math.max(0, Math.min(cursor - visibleRows / 2, Math.max(0, offers.size() - visibleRows)));
            int endIdx = Math.min(offers.size(), scrollStart + visibleRows);
            for (int i = scrollStart; i < endIdx; i++) {
                guild.MonsterSlayerGuild.ShopOffer o = offers.get(i);
                int ry = listY + (i - scrollStart) * (rowH + 4);
                boolean sel = (i == cursor);
                boolean canAfford = gp.player.coin >= o.price;

                UIChrome.slotRect(g2, t, listX, ry, listW, rowH);
                if (sel) {
                    g2.setColor(t.accentLight);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(listX + 1, ry + 1, listW - 2, rowH - 2, 6, 6);
                }
                BufferedImage ic = objectclass.PixelArtIcons.get(o.iconKey, 36);
                g2.drawImage(ic, listX + 8, ry + 6, 36, 36, null);

                g2.setFont(UIFont.bold(15f));
                UIFont.draw(g2, o.itemName, listX + 52, ry + 21, sel ? t.accentLight : t.text, t.shadow);
                g2.setFont(UIFont.at(11f));
                UIFont.draw(g2, o.category, listX + 52, ry + 38, t.textDim, t.shadow);

                String pStr = o.price + "g";
                g2.setFont(UIFont.bold(15f));
                int pw = g2.getFontMetrics().stringWidth(pStr);
                UIFont.draw(g2, pStr, listX + listW - 14 - pw, ry + 29,
                        canAfford ? new Color(255, 224, 92) : new Color(242, 124, 110), t.shadow);
            }
            if (offers.size() > visibleRows) {
                g2.setFont(UIFont.bold(11f));
                String sc = (scrollStart > 0 ? "▲ " : "") + (cursor + 1) + " / " + offers.size()
                        + (endIdx < offers.size() ? " ▼" : "");
                int sw = g2.getFontMetrics().stringWidth(sc);
                UIFont.draw(g2, sc, listX + listW - sw - 4, y + h - 38, t.accentLight, t.shadow);
            }

            // Right item inspection pane
            if (!offers.isEmpty()) {
                guild.MonsterSlayerGuild.ShopOffer sel = offers.get(cursor);
                int dx = listX + listW + 18;
                int dy = listY;
                int dw = w - (dx - x) - 24;
                int dh = 416;
                UIChrome.slotRect(g2, t, dx, dy, dw, dh);

                BufferedImage big = objectclass.PixelArtIcons.get(sel.iconKey, 64);
                g2.drawImage(big, dx + 14, dy + 14, 64, 64, null);
                g2.setFont(UIFont.fit(g2, sel.itemName, dw - 96, 19f, 15f, true));
                UIFont.draw(g2, sel.itemName, dx + 86, dy + 40, t.accentLight, t.shadow);
                g2.setFont(UIFont.bold(13f));
                UIFont.draw(g2, sel.category + "  •  " + sel.price + "g", dx + 86, dy + 60,
                        new Color(255, 224, 92), t.shadow);

                UIChrome.divider(g2, t, dx + 16, dy + 88, dw - 32);

                Entity preview = gp.eGenerator.getObject(sel.itemName);
                String desc = (preview != null && preview.description != null && !preview.description.isBlank())
                        ? preview.description : sel.summary;
                g2.setFont(UIFont.at(14f));
                int ty = dy + 114;
                for (String para : desc.split("\n")) {
                    for (String line : wrapText(para, dw - 36)) {
                        if (ty > dy + dh - 80) break;
                        UIFont.draw(g2, line, dx + 18, ty, t.text, t.shadow);
                        ty += 22;
                    }
                }

                int owned = gp.player.countItem(sel.itemName);
                g2.setFont(UIFont.at(13f));
                UIFont.draw(g2, "Owned in Backpack: " + owned, dx + 18, dy + dh - 52, t.textDim, t.shadow);

                boolean afford = gp.player.coin >= sel.price;
                g2.setFont(UIFont.bold(15f));
                UIFont.draw(g2, afford ? "[Enter] Purchase Item" : "Not enough gold",
                        dx + 18, dy + dh - 22, afford ? new Color(148, 248, 152) : new Color(242, 128, 114), t.shadow);
            }
        }

        g2.setFont(UIFont.at(13f));
        UIFont.drawCentered(g2, "[W/S] Select   [A/D] Slayer Goals / Shop   [Enter] Claim / Buy   [Esc] Close",
                x + w / 2, y + h - 18, t.textDim, t.shadow);
    }

    /** Hometown Seed & Ranch Supply Shop offer descriptor (Pillar 2 & 3). */
    public static final class RanchOffer {
        public final String id;
        public final String name;
        public final String badge;
        public final String summary;
        public final String iconKey;
        public final int price;
        public final boolean inSeason;
        public final boolean unlocked;

        public RanchOffer(String id, String name, String badge, String summary,
                          String iconKey, int price, boolean inSeason, boolean unlocked) {
            this.id = id;
            this.name = name;
            this.badge = badge;
            this.summary = summary;
            this.iconKey = iconKey;
            this.price = price;
            this.inSeason = inSeason;
            this.unlocked = unlocked;
        }
    }

    public java.util.List<RanchOffer> buildRanchShopOffers(int tab) {
        java.util.List<RanchOffer> list = new java.util.ArrayList<>();
        int curSeason = gp.calendarWeather != null ? gp.calendarWeather.season : 0;
        if (tab == 0) {
            for (farming.CropDefinition def : farming.CropDefinition.all()) {
                boolean growsNow = def.isInSeason(curSeason)
                        || (gp.restoration != null && gp.restoration.isGreenhouseRestored());
                String tags = def.seasonsLabel() + " - " + def.totalGrowDays() + "d";
                if (def.regrowDays > 0) tags += " - Regrow " + def.regrowDays + "d";
                if (def.canBecomeGiant) tags += " - Giant 3x3";
                String desc = "Grows in: " + def.seasonsLabel()
                        + "\nGrowth Time: " + def.totalGrowDays() + " watered day(s)"
                        + (def.regrowDays > 0 ? " (regrows every " + def.regrowDays + "d!)" : "")
                        + "\nCrop Sell Value: " + def.baseSellPrice + "g"
                        + (def.canBecomeGiant ? "\n3x3 irrigated square can merge into a GIANT crop!" : "")
                        + (growsNow ? "\nStatus: Ready to plant this season!" : "\nStatus: Off-season (needs Greenhouse or matching season).");
                list.add(new RanchOffer("seed:" + def.seedItemName, def.seedItemName, tags,
                        desc, def.seedIconKey, def.seedPrice, growsNow, true));
            }
            list.add(new RanchOffer("item:" + objectclass.objQualitySoil.objName,
                    objectclass.objQualitySoil.objName, "Fertilizer - Silver & Gold+",
                    "Mix into tilled soil to boost Silver & Gold star harvest odds.",
                    "fert_quality", 25, true, true));
            list.add(new RanchOffer("item:" + objectclass.objSwiftMulch.objName,
                    objectclass.objSwiftMulch.objName, "Fertilizer - Faster Growth",
                    "Mix into tilled soil to accelerate crop growth by 1 day.",
                    "fert_swift", 35, true, true));
            list.add(new RanchOffer("item:" + objectclass.objMoistureGel.objName,
                    objectclass.objMoistureGel.objName, "Fertilizer - Retains Water",
                    "Keeps tilled soil watered through the next morning automatically.",
                    "fert_moisture", 30, true, true));
        } else if (gp.ranch != null) {
            int chCount = gp.ranch.countChickens();
            int cwCount = gp.ranch.countCows();
            boolean hasPail = gp.player.countItem(objectclass.objMilkPail.objName) > 0;
            list.add(new RanchOffer("ranch:coop", "Build Chicken Coop",
                    gp.ranch.coopBuilt ? "Built (" + chCount + " of 4 Hens)" : "West Meadow Building",
                    "Construct a warm timber Chicken Coop on Map 0's West Meadow.\nHouses up to 4 Chickens that lay daily Eggs!\nStatus: "
                            + (gp.ranch.coopBuilt ? "Already built!" : "Ready to build for 800g."),
                    "coop_icon", ranch.RanchManager.COOP_COST, true, !gp.ranch.coopBuilt));
            list.add(new RanchOffer("ranch:barn", "Build Dairy Barn",
                    gp.ranch.barnBuilt ? "Built (" + cwCount + " of 4 Cows)" : "West Meadow Building",
                    "Construct a classic red Dairy Barn on Map 0's West Meadow.\nHouses up to 4 Dairy Cows for fresh daily Milk!\nStatus: "
                            + (gp.ranch.barnBuilt ? "Already built!" : "Ready to build for 1500g."),
                    "barn_icon", ranch.RanchManager.BARN_COST, true, !gp.ranch.barnBuilt));
            list.add(new RanchOffer("ranch:chicken_white", "White Chicken",
                    gp.ranch.coopBuilt ? ("Coop " + chCount + " of 4 - Lays Eggs") : "Needs Chicken Coop",
                    "A cheerful white laying hen for your West Meadow Coop.\nPet daily for Hearts - 3+ Hearts lays Large Eggs!",
                    "chicken_icon", ranch.RanchManager.CHICKEN_COST, gp.ranch.coopBuilt,
                    gp.ranch.coopBuilt && chCount < ranch.RanchManager.MAX_CHICKENS));
            list.add(new RanchOffer("ranch:chicken_brown", "Brown Chicken",
                    gp.ranch.coopBuilt ? ("Coop " + chCount + " of 4 - Lays Eggs") : "Needs Chicken Coop",
                    "A warm chestnut hen for your West Meadow Coop.\nPet daily for Hearts - 3+ Hearts lays Large Eggs!",
                    "chicken_brown_icon", ranch.RanchManager.CHICKEN_COST, gp.ranch.coopBuilt,
                    gp.ranch.coopBuilt && chCount < ranch.RanchManager.MAX_CHICKENS));
            list.add(new RanchOffer("ranch:cow_white", "White Dairy Cow",
                    gp.ranch.barnBuilt ? ("Barn " + cwCount + " of 4 - Milk") : "Needs Dairy Barn",
                    "A spotted white dairy cow for your West Meadow Barn.\nMilk daily with a Milk Pail - 3+ Hearts gives Large Milk!",
                    "cow_icon", ranch.RanchManager.COW_COST, gp.ranch.barnBuilt,
                    gp.ranch.barnBuilt && cwCount < ranch.RanchManager.MAX_COWS));
            list.add(new RanchOffer("ranch:cow_brown", "Brown Dairy Cow",
                    gp.ranch.barnBuilt ? ("Barn " + cwCount + " of 4 - Milk") : "Needs Dairy Barn",
                    "A gentle chestnut dairy cow for your West Meadow Barn.\nMilk daily with a Milk Pail - 3+ Hearts gives Large Milk!",
                    "cow_brown_icon", ranch.RanchManager.COW_COST, gp.ranch.barnBuilt,
                    gp.ranch.barnBuilt && cwCount < ranch.RanchManager.MAX_COWS));
            list.add(new RanchOffer("ranch:milk_pail", "Milk Pail",
                    hasPail ? "Owned" : "Ranch Tool - Milks Cows",
                    "Galvanized tin Milk Pail. Equip on hotbar & press [Space] facing a Dairy Cow to collect fresh Milk.",
                    "milk_pail", ranch.RanchManager.MILK_PAIL_COST, true, !hasPail));
            list.add(new RanchOffer("ranch:hay_pack", "Hay Bundle x5",
                    "Silo Stock: " + gp.ranch.hayStock + " Hay",
                    "Stock 5 dried meadow Hay bundles in your Ranch Feed Silo.\nFeeds animals on rainy or Winter days automatically!",
                    "hay_bundle", ranch.RanchManager.HAY_PACK_COST, true, true));
            boolean dogAdopted = gp.ranch.pet.adopted && ranch.PetCompanion.DOG.equals(gp.ranch.pet.species);
            boolean catAdopted = gp.ranch.pet.adopted && ranch.PetCompanion.CAT.equals(gp.ranch.pet.species);
            list.add(new RanchOffer("ranch:adopt_dog", "Adopt Golden Farm Dog",
                    dogAdopted ? ("Adopted: " + gp.ranch.pet.name + " (" + gp.ranch.pet.getHearts() + " Hearts)") : "Loyal Outdoor Pet",
                    "Adopt Biscuit the Golden Farm Dog for free!\nFollows you outdoors, loves pets & daily water bowl refills.\nReach 5 Hearts for a loyal gift!",
                    "pet_dog_icon", 0, true, !dogAdopted));
            list.add(new RanchOffer("ranch:adopt_cat", "Adopt Orange Tabby Cat",
                    catAdopted ? ("Adopted: " + gp.ranch.pet.name + " (" + gp.ranch.pet.getHearts() + " Hearts)") : "Loyal Outdoor Pet",
                    "Adopt Mochi the Orange Tabby Cat for free!\nFollows you outdoors, loves pets & daily water bowl refills.\nReach 5 Hearts for a loyal gift!",
                    "pet_cat_icon", 0, true, !catAdopted));
        }
        return list;
    }

    public int getRanchShopOfferCount(int tab) {
        return buildRanchShopOffers(tab).size();
    }

    public boolean purchaseRanchShopOffer(int tab, int index) {
        java.util.List<RanchOffer> offers = buildRanchShopOffers(tab);
        if (offers.isEmpty() || index < 0 || index >= offers.size()) return false;
        RanchOffer o = offers.get(index);
        if (!o.unlocked) {
            addMessage(o.name + " is not available right now.", new Color(255, 178, 112));
            return false;
        }
        if (o.id.startsWith("ranch:") && gp.ranch != null) {
            switch (o.id) {
                case "ranch:coop":          return gp.ranch.buildCoop(gp.player);
                case "ranch:barn":          return gp.ranch.buildBarn(gp.player);
                case "ranch:chicken_white": return gp.ranch.buyChicken(gp.player, false);
                case "ranch:chicken_brown": return gp.ranch.buyChicken(gp.player, true);
                case "ranch:cow_white":     return gp.ranch.buyCow(gp.player, false);
                case "ranch:cow_brown":     return gp.ranch.buyCow(gp.player, true);
                case "ranch:milk_pail":     return gp.ranch.buyMilkPail(gp.player);
                case "ranch:hay_pack":      return gp.ranch.buyHayPack(gp.player);
                case "ranch:adopt_dog":     return gp.ranch.adoptPet(gp.player, ranch.PetCompanion.DOG);
                case "ranch:adopt_cat":     return gp.ranch.adoptPet(gp.player, ranch.PetCompanion.CAT);
                default: return false;
            }
        }
        if (gp.player.coin < o.price) {
            addMessage("Need " + o.price + "g for " + o.name + ".", new Color(255, 152, 128));
            return false;
        }
        if (o.id.startsWith("seed:") || o.id.startsWith("item:")) {
            String itemName = o.id.substring(5);
            Entity item = gp.eGenerator.getObject(itemName);
            if (item == null) return false;
            if (!gp.player.canObtainItem(item)) {
                addMessage("Backpack full! Free a slot first.", new Color(255, 160, 110));
                return false;
            }
            gp.player.coin -= o.price;
            gp.playSE(Sounclass.Sounds.SFX_COIN);
            addMessage("Bought " + o.name + " (-" + o.price + "g).", new Color(165, 250, 165));
            return true;
        }
        return false;
    }

    /** Hometown Seed & Ranch Supply Shop Modal (ranchShopState): Tab 0 Seeds & Farm, Tab 1 Ranch & Pet. */
    public void drawRanchShopScreen() {
        UITheme t = currentTheme;
        g2.setColor(new Color(0, 0, 0, 155));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 800;
        int h = 576;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;
        UIChrome.panel(g2, t, x, y, w, h);

        String seasonTitle = gp.calendarWeather != null ? gp.calendarWeather.getSeasonName() : "Spring";
        g2.setFont(UIFont.bold(22f));
        UIFont.draw(g2, "SEED & RANCH SUPPLY", x + 24, y + 40, t.accentLight, t.shadow);
        g2.setFont(UIFont.at(12f));
        UIFont.draw(g2, "Season: " + seasonTitle, x + 24, y + 54, new Color(166, 244, 168), t.shadow);

        String[] tabs = {"SEEDS & FARM", "RANCH & PET"};
        int tx = x + w - 420;
        for (int i = 0; i < tabs.length; i++) {
            boolean sel = (i == ranchShopTab);
            int tw = 140;
            UIChrome.slotRect(g2, t, tx + i * (tw + 8), y + 16, tw, 32);
            if (sel) {
                g2.setColor(t.accentLight);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(tx + i * (tw + 8) + 1, y + 17, tw - 2, 30, 6, 6);
            }
            g2.setFont(UIFont.bold(12f));
            UIFont.drawCentered(g2, tabs[i], tx + i * (tw + 8) + tw / 2, y + 36,
                    sel ? t.accentLight : t.textDim, t.shadow);
        }

        String coinStr = gp.player.coin + "g";
        g2.setFont(UIFont.bold(17f));
        int cw = g2.getFontMetrics().stringWidth(coinStr);
        UIFont.draw(g2, coinStr, x + w - 24 - cw, y + 39, new Color(255, 224, 88), t.shadow);
        UIChrome.divider(g2, t, x + 24, y + 62, w - 48);

        java.util.List<RanchOffer> offers = buildRanchShopOffers(ranchShopTab);
        int listX = x + 24;
        int listY = y + 74;
        int listW = 408;
        int rowH = 50;
        int visibleRows = 8;

        if (offers.isEmpty()) {
            g2.setFont(UIFont.at(16f));
            UIFont.drawCentered(g2, "Ranch & Pet Supply stock arriving soon!",
                    x + w / 2, y + h / 2, t.textDim, t.shadow);
        } else {
            int cursor = Math.max(0, Math.min(offers.size() - 1, ranchShopCursor));
            ranchShopCursor = cursor;
            int scrollStart = Math.max(0, Math.min(cursor - visibleRows / 2, Math.max(0, offers.size() - visibleRows)));
            int endIdx = Math.min(offers.size(), scrollStart + visibleRows);

            for (int i = scrollStart; i < endIdx; i++) {
                RanchOffer o = offers.get(i);
                int ry = listY + (i - scrollStart) * (rowH + 4);
                boolean sel = (i == cursor);
                boolean afford = gp.player.coin >= o.price;

                UIChrome.slotRect(g2, t, listX, ry, listW, rowH);
                if (sel) {
                    g2.setColor(t.accentLight);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(listX + 1, ry + 1, listW - 2, rowH - 2, 6, 6);
                }
                BufferedImage ic = objectclass.PixelArtIcons.get(o.iconKey, 48);
                g2.drawImage(ic, listX + 6, ry + 1, 48, 48, null);

                g2.setFont(UIFont.bold(14f));
                Color nameCol = sel ? t.accentLight : (o.inSeason ? t.text : t.textDim);
                UIFont.draw(g2, o.name, listX + 58, ry + 21, nameCol, t.shadow);
                g2.setFont(UIFont.at(11f));
                UIFont.draw(g2, o.badge, listX + 58, ry + 39,
                        o.inSeason ? new Color(156, 238, 162) : new Color(216, 178, 134), t.shadow);

                String pStr = o.price <= 0 ? "FREE" : (o.price + "g");
                g2.setFont(UIFont.bold(14f));
                int pw = g2.getFontMetrics().stringWidth(pStr);
                UIFont.draw(g2, pStr, listX + listW - 12 - pw, ry + 30,
                        (!o.unlocked) ? t.textDim : (afford ? new Color(255, 224, 92) : new Color(242, 124, 110)), t.shadow);
            }

            if (offers.size() > visibleRows) {
                g2.setFont(UIFont.bold(11f));
                String sc = (scrollStart > 0 ? "^ " : "") + (cursor + 1) + " of " + offers.size()
                        + (endIdx < offers.size() ? " v" : "");
                int sw = g2.getFontMetrics().stringWidth(sc);
                UIFont.draw(g2, sc, listX + listW - sw - 4, y + h - 38, t.accentLight, t.shadow);
            }

            // Right detail pane
            RanchOffer sel = offers.get(cursor);
            int dx = listX + listW + 16;
            int dy = listY;
            int dw = w - (dx - x) - 24;
            int dh = 432;
            UIChrome.slotRect(g2, t, dx, dy, dw, dh);

            BufferedImage big = objectclass.PixelArtIcons.get(sel.iconKey, 48);
            g2.drawImage(big, dx + 14, dy + 14, 72, 72, null);
            g2.setFont(UIFont.fit(g2, sel.name, dw - 102, 18f, 14f, true));
            UIFont.draw(g2, sel.name, dx + 92, dy + 42, t.accentLight, t.shadow);
            g2.setFont(UIFont.bold(13f));
            UIFont.draw(g2, sel.price <= 0 ? "FREE" : (sel.price + "g"),
                    dx + 92, dy + 64, new Color(255, 224, 92), t.shadow);

            UIChrome.divider(g2, t, dx + 16, dy + 94, dw - 32);
            g2.setFont(UIFont.at(14f));
            int ty = dy + 120;
            for (String para : sel.summary.split("\n")) {
                for (String line : wrapText(para, dw - 34)) {
                    if (ty > dy + dh - 78) break;
                    UIFont.draw(g2, line, dx + 16, ty, t.text, t.shadow);
                    ty += 22;
                }
            }

            int owned = (sel.id.startsWith("seed:") || sel.id.startsWith("item:"))
                    ? gp.player.countItem(sel.id.substring(5)) : 0;
            if (sel.id.startsWith("seed:") || sel.id.startsWith("item:")) {
                g2.setFont(UIFont.at(13f));
                UIFont.draw(g2, "Owned in Backpack: " + owned, dx + 16, dy + dh - 52, t.textDim, t.shadow);
            }

            boolean afford = gp.player.coin >= sel.price;
            g2.setFont(UIFont.bold(15f));
            UIFont.draw(g2, !sel.unlocked ? "Locked / Already Owned"
                            : (afford ? "[Enter] Confirm Purchase" : "Not enough gold"),
                    dx + 16, dy + dh - 22,
                    (!sel.unlocked || !afford) ? new Color(242, 128, 114) : new Color(148, 248, 152), t.shadow);
        }

        g2.setFont(UIFont.at(13f));
        UIFont.drawCentered(g2, "[W-S] Select   [A-D] Seeds - Ranch   [Enter] Buy   [Esc] Close",
                x + w / 2, y + h - 18, t.textDim, t.shadow);
    }

    public java.util.List<RanchOffer> buildTackleShopOffers() {
        java.util.List<RanchOffer> list = new java.util.ArrayList<>();
        boolean hasFib = gp.player.countItem(objectclass.objFishingRod.FIBERGLASS_ROD) > 0;
        boolean hasIrid = gp.player.countItem(objectclass.objFishingRod.IRIDIUM_ROD) > 0;
        list.add(new RanchOffer("rod:fiberglass", objectclass.objFishingRod.FIBERGLASS_ROD,
                hasFib ? "Owned - Bait Slot" : "Tier 1 Rod - Bait Slot - Range 6",
                "Upgraded fiberglass fishing rod with a dedicated Bait slot.\nCuts bite wait time in half with Bait & casts 6 tiles out!",
                "fishing_rod_fiberglass", 1200, true, !hasFib));
        list.add(new RanchOffer("rod:iridium", objectclass.objFishingRod.IRIDIUM_ROD,
                hasIrid ? "Owned - Bait + Tackle" : "Tier 2 Rod - Bait + Tackle - Range 7",
                "Master angler Iridium Rod supporting BOTH Bait and Tackle!\nReaches deep water (Range 7) for Silver & Gold catches.",
                "fishing_rod_iridium", 4000, true, !hasIrid));
        list.add(new RanchOffer("pack:Bait:5", "Bait x5",
                "Bait - -50% Bite Wait",
                "5 fresh fishing worms.\nAttach to Fiberglass or Iridium Rod from Bag [C], or load into Crab Pots!",
                "bait_basic", 25, true, true));
        list.add(new RanchOffer("pack:Wild Bait:5", "Wild Bait x5",
                "Wild Bait - -60% Wait + 20% Double Fish",
                "5 aromatic Wild Bait bundles.\n-60% bite wait and 20% chance to pull DOUBLE fish in one catch!",
                "bait_wild", 125, true, true));
        list.add(new RanchOffer("item:Trap Bobber", objectclass.objBaitTackle.TRAP_BOBBER,
                "Tackle (20 uses) - -33% Fish Escape",
                "Iridium Rod Tackle (20 uses).\nSlows catch meter drain by 33% while darting fish leave your bar.",
                "tackle_trap_bobber", 500, true, true));
        list.add(new RanchOffer("item:Cork Bobber", objectclass.objBaitTackle.CORK_BOBBER,
                "Tackle (20 uses) - +24px Catch Bar",
                "Iridium Rod Tackle (20 uses).\nEnlarges your green fishing capture bar by +24px!",
                "tackle_cork_bobber", 750, true, true));
        list.add(new RanchOffer("item:Spinner", objectclass.objBaitTackle.SPINNER,
                "Tackle (20 uses) - -25% Bite Wait",
                "Iridium Rod Tackle (20 uses).\nFlashing blade attracts fish 25% faster (stacks with Bait!).",
                "tackle_spinner", 500, true, true));
        list.add(new RanchOffer("item:Treasure Hunter", objectclass.objBaitTackle.TREASURE_HUNTER,
                "Tackle (20 uses) - +25% Treasure + Pause",
                "Iridium Rod Tackle (20 uses).\n+25% treasure chest odds & pauses escape drain while looting chests!",
                "tackle_treasure", 750, true, true));
        list.add(new RanchOffer("item:Crab Pot", objectclass.objPlaceableItem.CRAB_POT,
                "Water Trap - Overnight Shellfish",
                "Place on ocean or pond water & bait with [Enter].\nCatches Lobster, Crab, Shrimp, Oyster, Clam, Crayfish & more at dawn!",
                "crab_pot", 300, true, true));
        return list;
    }

    public int getTackleShopOfferCount() {
        return buildTackleShopOffers().size();
    }

    public boolean purchaseTackleShopOffer(int index) {
        java.util.List<RanchOffer> offers = buildTackleShopOffers();
        if (offers.isEmpty() || index < 0 || index >= offers.size()) return false;
        RanchOffer o = offers.get(index);
        if (!o.unlocked) {
            addMessage("You already own " + o.name + "!", new Color(246, 224, 134));
            return false;
        }
        if (gp.player.coin < o.price) {
            addMessage("Need " + o.price + "g for " + o.name + ".", new Color(255, 152, 128));
            return false;
        }
        Entity item = null;
        if ("rod:fiberglass".equals(o.id)) {
            item = new objectclass.objFishingRod(gp, 1);
        } else if ("rod:iridium".equals(o.id)) {
            item = new objectclass.objFishingRod(gp, 2);
        } else if (o.id.startsWith("pack:")) {
            String[] p = o.id.split(":");
            item = gp.eGenerator.getObject(p[1]);
            if (item != null && p.length >= 3) {
                item.amount = Integer.parseInt(p[2]);
            }
        } else if (o.id.startsWith("item:")) {
            item = gp.eGenerator.getObject(o.id.substring(5));
        }
        if (item == null) return false;
        if (!gp.player.canObtainItem(item)) {
            addMessage("Backpack full! Free a slot first.", new Color(255, 160, 110));
            return false;
        }
        gp.player.coin -= o.price;
        gp.playSE(Sounclass.Sounds.SFX_COIN);
        addMessage("Bought " + o.name + " (-" + o.price + "g)!", new Color(148, 236, 255));
        return true;
    }

    /** Harbor Bait & Tackle Shop Modal at South Pier m0_pier_shack (tackleShopState). */
    public void drawTackleShopScreen() {
        UITheme t = currentTheme;
        g2.setColor(new Color(0, 0, 0, 155));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 800;
        int h = 576;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;
        UIChrome.panel(g2, t, x, y, w, h);

        g2.setFont(UIFont.bold(22f));
        UIFont.draw(g2, "HARBOR BAIT & TACKLE", x + 24, y + 38, t.accentLight, t.shadow);
        String rigSummary = "Rod Rig: "
                + (gp.player.hasEquippedBait() ? (gp.player.equippedBaitName + " x" + gp.player.equippedBaitCount) : "No Bait")
                + "  -  "
                + (gp.player.tackleDurability > 0 ? (gp.player.equippedTackleName + " (" + gp.player.tackleDurability + " uses)") : "No Tackle");
        g2.setFont(UIFont.at(12f));
        UIFont.draw(g2, rigSummary, x + 24, y + 54, new Color(152, 232, 255), t.shadow);

        String coinStr = gp.player.coin + "g";
        g2.setFont(UIFont.bold(17f));
        int cw = g2.getFontMetrics().stringWidth(coinStr);
        UIFont.draw(g2, coinStr, x + w - 24 - cw, y + 39, new Color(255, 224, 88), t.shadow);
        UIChrome.divider(g2, t, x + 24, y + 62, w - 48);

        java.util.List<RanchOffer> offers = buildTackleShopOffers();
        int listX = x + 24;
        int listY = y + 74;
        int listW = 408;
        int rowH = 50;
        int visibleRows = 8;

        int cursor = Math.max(0, Math.min(offers.size() - 1, tackleShopCursor));
        tackleShopCursor = cursor;
        int scrollStart = Math.max(0, Math.min(cursor - visibleRows / 2, Math.max(0, offers.size() - visibleRows)));
        int endIdx = Math.min(offers.size(), scrollStart + visibleRows);

        for (int i = scrollStart; i < endIdx; i++) {
            RanchOffer o = offers.get(i);
            int ry = listY + (i - scrollStart) * (rowH + 4);
            boolean sel = (i == cursor);
            boolean afford = gp.player.coin >= o.price;

            UIChrome.slotRect(g2, t, listX, ry, listW, rowH);
            if (sel) {
                g2.setColor(t.accentLight);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(listX + 1, ry + 1, listW - 2, rowH - 2, 6, 6);
            }
            BufferedImage ic = objectclass.PixelArtIcons.get(o.iconKey, 48);
            g2.drawImage(ic, listX + 6, ry + 1, 48, 48, null);

            g2.setFont(UIFont.bold(14f));
            UIFont.draw(g2, o.name, listX + 58, ry + 21, sel ? t.accentLight : t.text, t.shadow);
            g2.setFont(UIFont.at(11f));
            UIFont.draw(g2, o.badge, listX + 58, ry + 39, new Color(152, 232, 255), t.shadow);

            String pStr = o.price + "g";
            g2.setFont(UIFont.bold(14f));
            int pw = g2.getFontMetrics().stringWidth(pStr);
            UIFont.draw(g2, pStr, listX + listW - 12 - pw, ry + 30,
                    (!o.unlocked) ? t.textDim : (afford ? new Color(255, 224, 92) : new Color(242, 124, 110)), t.shadow);
        }

        if (offers.size() > visibleRows) {
            g2.setFont(UIFont.bold(11f));
            String sc = (scrollStart > 0 ? "^ " : "") + (cursor + 1) + " of " + offers.size()
                    + (endIdx < offers.size() ? " v" : "");
            int sw = g2.getFontMetrics().stringWidth(sc);
            UIFont.draw(g2, sc, listX + listW - sw - 4, y + h - 38, t.accentLight, t.shadow);
        }

        RanchOffer sel = offers.get(cursor);
        int dx = listX + listW + 16;
        int dy = listY;
        int dw = w - (dx - x) - 24;
        int dh = 432;
        UIChrome.slotRect(g2, t, dx, dy, dw, dh);

        BufferedImage big = objectclass.PixelArtIcons.get(sel.iconKey, 48);
        g2.drawImage(big, dx + 14, dy + 14, 72, 72, null);
        g2.setFont(UIFont.fit(g2, sel.name, dw - 102, 18f, 14f, true));
        UIFont.draw(g2, sel.name, dx + 92, dy + 42, t.accentLight, t.shadow);
        g2.setFont(UIFont.bold(13f));
        UIFont.draw(g2, sel.price + "g", dx + 92, dy + 64, new Color(255, 224, 92), t.shadow);

        UIChrome.divider(g2, t, dx + 16, dy + 94, dw - 32);
        g2.setFont(UIFont.at(14f));
        int ty = dy + 120;
        for (String para : sel.summary.split("\n")) {
            for (String line : wrapText(para, dw - 34)) {
                if (ty > dy + dh - 78) break;
                UIFont.draw(g2, line, dx + 16, ty, t.text, t.shadow);
                ty += 22;
            }
        }

        boolean afford = gp.player.coin >= sel.price;
        g2.setFont(UIFont.bold(15f));
        UIFont.draw(g2, !sel.unlocked ? "Already Owned"
                        : (afford ? "[Enter] Confirm Purchase" : "Not enough gold"),
                dx + 16, dy + dh - 22,
                (!sel.unlocked || !afford) ? new Color(242, 128, 114) : new Color(148, 248, 152), t.shadow);

        g2.setFont(UIFont.at(13f));
        UIFont.drawCentered(g2, "[W-S] Select   [Enter] Buy   [C] Equip Bait & Tackle in Bag   [Esc] Close",
                x + w / 2, y + h - 18, t.textDim, t.shadow);
    }

    /** Pillar 5 Dual-Card Level 5 / Level 10 Skill Profession Picker Modal (professionState). */
    public void drawProfessionPickerScreen() {
        systems.ProfessionSystem.PendingChoice pc = gp.professions != null
                ? gp.professions.getNextPendingChoice(gp.player) : null;
        if (pc == null) {
            return;
        }
        UITheme t = currentTheme;
        g2.setColor(new Color(0, 0, 0, 165));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 740;
        int h = 420;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;
        UIChrome.panel(g2, t, x, y, w, h);

        String skillTitle = systems.SkillSystem.SKILL_NAMES[pc.skillId].toUpperCase();
        BufferedImage hdrCrest = objectclass.PixelArtIcons.get(
                systems.ProfessionSystem.crestForSkill(pc.skillId), 48);
        g2.drawImage(hdrCrest, x + 26, y + 18, 48, 48, null);
        String hdrStr = "LEVEL " + pc.level + " " + skillTitle + " PROFESSION";
        g2.setFont(UIFont.fit(g2, hdrStr, w - 110, 21f, 15f, true));
        UIFont.draw(g2, hdrStr, x + 84, y + 42, t.accentLight, t.shadow);
        g2.setFont(UIFont.at(12f));
        UIFont.draw(g2, "Choose a permanent specialization for your adventure", x + 84, y + 60, t.textDim, t.shadow);
        UIChrome.divider(g2, t, x + 26, y + 76, w - 52);

        systems.ProfessionSystem.ProfessionDef[] defs = {pc.left, pc.right};
        int cardW = 328;
        int cardH = 278;
        int gap = 28;
        int cy = y + 90;

        for (int i = 0; i < 2; i++) {
            systems.ProfessionSystem.ProfessionDef def = defs[i];
            int cx = x + 28 + i * (cardW + gap);
            boolean sel = (professionChoiceCursor == i);

            UIChrome.slotRect(g2, t, cx, cy, cardW, cardH);
            if (sel) {
                g2.setColor(t.accentLight);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(cx + 2, cy + 2, cardW - 4, cardH - 4, 8, 8);
                g2.setFont(UIFont.bold(11f));
                String selTag = "SELECTED";
                int sw = g2.getFontMetrics().stringWidth(selTag);
                UIFont.draw(g2, selTag, cx + cardW - 14 - sw, cy + 22, new Color(255, 224, 92), t.shadow);
            }

            BufferedImage cIcon = objectclass.PixelArtIcons.get(def.iconKey, 48);
            g2.drawImage(cIcon, cx + 16, cy + 16, 48, 48, null);

            g2.setFont(UIFont.fit(g2, def.name, cardW - 92, 20f, 15f, true));
            UIFont.draw(g2, def.name, cx + 74, cy + 48, sel ? t.accentLight : t.text, t.shadow);

            g2.setFont(UIFont.fit(g2, def.summary, cardW - 32, 13f, 10f, true));
            UIFont.draw(g2, def.summary, cx + 16, cy + 84, new Color(255, 224, 92), t.shadow);
            UIChrome.divider(g2, t, cx + 16, cy + 96, cardW - 32);

            g2.setFont(UIFont.at(14f));
            int ty = cy + 122;
            for (String line : wrapText(def.detail, cardW - 32)) {
                if (ty > cy + cardH - 46) break;
                UIFont.draw(g2, line, cx + 16, ty, t.text, t.shadow);
                ty += 22;
            }

            g2.setFont(UIFont.bold(14f));
            UIFont.drawCentered(g2, sel ? ("[Enter] Choose " + def.name) : "[A-D] Select",
                    cx + cardW / 2, cy + cardH - 18,
                    sel ? new Color(148, 248, 152) : t.textDim, t.shadow);
        }

        g2.setFont(UIFont.at(13f));
        UIFont.drawCentered(g2, "[A-D] Switch Card   [Enter] Confirm Profession   [Esc] Decide Later",
                x + w / 2, y + h - 20, t.textDim, t.shadow);
    }

    private int drawBuffPill(UITheme t, int x, int y, String text) {
        g2.setFont(UIFont.at(15f));
        int pillW = g2.getFontMetrics().stringWidth(text) + 34;
        UIChrome.slotRect(g2, t, x, y, pillW, 30);
        g2.setColor(t.accent);
        g2.fillRect(x + 8, y + 8, 3, 14);
        UIFont.draw(g2, text, x + 18, y + 21, t.accentLight, t.shadow);
        return y + 36;
    }
    public void drawLeaderboards() {
        UITheme t = currentTheme;
        int x = 240;
        int y = 48;
        int width = 480;
        int height = 624;

        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        UIChrome.panel(g2, t, x, y, width, height);

        g2.setFont(UIFont.bold(30f));
        UIFont.drawCentered(g2, "LEADERBOARDS", x + width / 2, y + 46, t.text, t.shadow);
        UIChrome.divider(g2, t, x + 24, y + 58, width - 48);

        // Category tabs.
        String[] tabs = {"FASTEST", "CORRECT", "MONSTERS"};
        int tabW = (width - 56) / 3;
        int tabH = 38;
        int tabY = y + 72;
        for (int i = 0; i < tabs.length; i++) {
            UIChrome.button(g2, t, x + 20 + i * (tabW + 6), tabY, tabW, tabH,
                    tabs[i], commandNum == i, true);
        }

        List<LeaderBoards> allEntries = gp.saveLoad.loadLeaderboard(leaderBoardNum);
        List<LeaderBoards> displayList = new ArrayList<>(allEntries);

        String title = "";
        if (commandNum == 0) {
            displayList.sort(Comparator.comparingInt(LeaderBoards::getTime));
            title = "FASTEST COMPLETION";
        } else if (commandNum == 1) {
            displayList.sort(Comparator.comparingInt(LeaderBoards::getCorrectAnswer).reversed());
            title = "MOST CORRECT ANSWERS";
        } else if (commandNum == 2) {
            displayList.sort(Comparator.comparingInt(LeaderBoards::getMonsterDefeated).reversed());
            title = "MOST MONSTERS DEFEATED";
        }

        g2.setFont(UIFont.at(15f));
        UIFont.drawCentered(g2, title, x + width / 2, tabY + tabH + 30, t.accent, t.shadow);

        int rowX = x + 24;
        int rowW = width - 48;
        int rowH = 38;
        int gap = 4;
        int rowY = tabY + tabH + 46;

        if (displayList.isEmpty()) {
            UIChrome.iconCentered(g2, "star", x + width / 2 - 32, rowY + 120, 64);
            g2.setFont(UIFont.bold(20f));
            UIFont.drawCentered(g2, "No records yet", x + width / 2, rowY + 220, t.textDim, t.shadow);
        } else {
            for (int i = 0; i < Math.min(10, displayList.size()); i++) {
                LeaderBoards e = displayList.get(i);
                int ey = rowY + i * (rowH + gap);

                UIChrome.slotRect(g2, t, rowX, ey, rowW, rowH);

                Color rankColor = i == 0 ? new Color(0xffd257)
                        : i == 1 ? new Color(0xd8e0ec)
                        : i == 2 ? new Color(0xd89a5c) : t.textDim;
                g2.setFont(UIFont.bold(18f));
                UIFont.draw(g2, String.format("%2d", i + 1), rowX + 14, ey + 26, rankColor, t.shadow);

                g2.setFont(UIFont.fit(g2, e.getUsername(), rowW - 190, 18f, 14f, false));
                UIFont.draw(g2, e.getUsername(), rowX + 52, ey + 26, t.text, t.shadow);

                String stat;
                if (commandNum == 0) {
                    stat = e.getTime() + "s";
                } else if (commandNum == 1) {
                    stat = e.getCorrectAnswer() + " correct";
                } else {
                    stat = e.getMonsterDefeated() + " slain";
                }
                g2.setFont(UIFont.at(16f));
                UIFont.draw(g2, stat, rowX + rowW - 14 - g2.getFontMetrics().stringWidth(stat),
                        ey + 25, t.accent, t.shadow);
            }
        }

        g2.setFont(UIFont.at(16f));
        UIFont.draw(g2, "< PREV", x + 24, y + height - 20, t.textDim, t.shadow);
        String next = "NEXT >";
        UIFont.draw(g2, next, x + width - 24 - g2.getFontMetrics().stringWidth(next),
                y + height - 20, t.textDim, t.shadow);
    }
    public void dungeonFinished() {
        UITheme t = currentTheme;
        int x = 144;
        int y = 96;
        int width = 672;
        int height = 480;

        int minutes = (int) playtime / 60;
        int seconds = (int) playtime % 60;

        g2.setColor(new Color(0, 0, 0, 175));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        UIChrome.panel(g2, t, x, y, width, height);

        UIChrome.iconCentered(g2, "star", x + width / 2 - 24, y + 24, 48);
        g2.setFont(UIFont.bold(36f));
        UIFont.drawCentered(g2, "DUNGEON CLEARED", x + width / 2, y + 112, t.accentLight, t.shadow);
        g2.setFont(UIFont.at(16f));
        UIFont.drawCentered(g2, "The trial is complete. Your legend is recorded.",
                x + width / 2, y + 140, t.textDim, t.shadow);
        UIChrome.divider(g2, t, x + 32, y + 158, width - 64);

        String timeString = String.format("%02d:%02d", minutes, seconds);
        int cardW = 296;
        int cardH = 86;
        int col1 = x + 32;
        int col2 = x + 344;
        int row1 = y + 182;
        int row2 = y + 282;

        drawStatCard(t, col1, row1, cardW, cardH, "clock", "TIME", timeString);
        drawStatCard(t, col2, row1, cardW, cardH, "skull", "MONSTERS DEFEATED",
                String.valueOf(monsterDefeatedCounter));
        drawStatCard(t, col1, row2, cardW, cardH, "check", "CORRECT ANSWERS",
                String.valueOf(CorrectAnswer));
        drawStatCard(t, col2, row2, cardW, cardH, "scroll", "ADVENTURER",
                userName == null ? "Adventurer" : userName);

        g2.setFont(UIFont.at(16f));
        UIFont.drawCentered(g2, "PRESS ENTER TO CONTINUE", x + width / 2, y + height - 26,
                t.textDim, t.shadow);

        gp.saveLoad.saveOrUpdateDungeonRecord(gp.player.userid, userName, gp.currentMap, timeString,
                monsterDefeatedCounter, CorrectAnswer);
    }

    private void drawStatCard(UITheme t, int x, int y, int w, int h,
                              String icon, String label, String value) {
        UIChrome.slotRect(g2, t, x, y, w, h);
        UIChrome.iconCentered(g2, icon, x + 16, y + 16, 28);
        g2.setFont(UIFont.at(13f));
        UIFont.draw(g2, label, x + 56, y + 30, t.textDim, t.shadow);
        g2.setFont(UIFont.fit(g2, value, w - 72, 24f, 16f, true));
        UIFont.draw(g2, value, x + 56, y + 62, t.text, t.shadow);
    }
    public Color setFontColor() {
        return UIThemeMap.forMap(gp.currentMap).text;
    }
    public void drawTitleScreen(){         
        if(titleScreenState == 0){
            long now = UIMotion.millis();
            titleScene().drawLogo(g2, gp.screenWidth, now);
            titleScene().drawCaption(g2, gp.screenWidth, gp.screenHeight, now);

            UITheme titleTheme = UIThemeMap.TOWN;
            int menuW = 340;
            int menuH = 48;
            int menuX = (gp.screenWidth - menuW) / 2;
            int menuY = 508;
            int gap = 8;
            String[] menu = {"New Game", "Load Game", "Settings", "Quit Game"};
            double menuAge = (now - titleMenuStart) / 1000.0;
            int[] rowY = new int[menu.length];

            // Lay rows out first so the focus frame can chase the real target.
            for (int i = 0; i < menu.length; i++) {
                double enter = UIMotion.easeOutCubic(
                        UIMotion.clamp01((menuAge - i * 0.055) / 0.30));
                int yOff = (int) Math.round((1 - enter) * 14);
                boolean selected = commandNum == i;
                int bob = selected ? (int) Math.round(Math.sin(now / 1000.0 * 2.4) * 1.5) : 0;
                int press = selected && gp.keyH.enterPressed ? 2 : 0;
                rowY[i] = menuY + i * (menuH + gap) + yOff + bob + press;
            }

            int targetFocusY = rowY[commandNum];
            if (titleFocusRow != commandNum) {
                titleFocusFromY = Double.isNaN(titleFocusY) ? targetFocusY : titleFocusY;
                titleFocusRow = commandNum;
                titleFocusAt = now;
            }
            double focusP = UIMotion.clamp01((now - titleFocusAt) / (double) TITLE_FOCUS_MS);
            titleFocusY = (focusP >= 1.0) ? targetFocusY
                    : titleFocusFromY + (targetFocusY - titleFocusFromY)
                    * UIMotion.easeOutCubic(focusP);

            for (int i = 0; i < menu.length; i++) {
                double enter = UIMotion.easeOutCubic(
                        UIMotion.clamp01((menuAge - i * 0.055) / 0.30));
                boolean selected = commandNum == i;
                int grow = selected ? 3 : 0;
                int rowX = menuX - grow;
                int rowW = menuW + grow * 2;

                Composite oldRow = g2.getComposite();
                g2.setComposite(AlphaComposite.SrcOver.derive((float) (0.15 + 0.85 * enter)));
                if (selected) {
                    // Body only: the selected label is drawn live and the gold
                    // outline glides between rows below.
                    UIChrome.buttonBody(g2, titleTheme, rowX, rowY[i], rowW, menuH, true, false);
                } else {
                    UIChrome.button(g2, titleTheme, rowX, rowY[i], rowW, menuH,
                            menu[i], false, true, 0);
                }
                g2.setComposite(oldRow);
                if (selected) {
                    UIChrome.shimmer(g2, rowX, rowY[i], rowW, menuH, now, i);
                    Font labelFont = UIChrome.buttonFont(g2, menu[i], rowW);
                    g2.setFont(labelFont);
                    int baseline = UIChrome.buttonBaseline(g2, menuH);
                    UIFont.drawCenteredWave(g2, menu[i], rowX + rowW / 2 + 10,
                            rowY[i] + baseline, titleTheme.accentLight, titleTheme.shadow,
                            now / 1000.0, 0.7, 0.28, 0.4f);
                }
            }

            // Sliding focus frame + arrow, riding 150 ms behind the selection.
            int frameY = (int) Math.round(titleFocusY) - 3;
            int frameX = menuX - 3;
            int frameW = menuW + 6;
            int frameH = menuH + 6;
            g2.setColor(titleTheme.alpha(titleTheme.shadow, 120));
            g2.setStroke(new BasicStroke(6));
            g2.drawRect(frameX - 2, frameY - 2, frameW + 4, frameH + 4);
            g2.setColor(titleTheme.accentLight);
            g2.setStroke(new BasicStroke(3));
            g2.drawRect(frameX, frameY, frameW, frameH);
            g2.setColor(titleTheme.alpha(titleTheme.accent, 90));
            g2.setStroke(new BasicStroke(1));
            g2.drawRect(frameX + 4, frameY + 4, frameW - 8, frameH - 8);

            int arrow = (int) Math.round(Math.sin(now / 1000.0 * 3.1) * 2.0)
                    - (gp.keyH.enterPressed ? 2 : 0);
            UIChrome.drawIcon(g2, "arrow_right", menuX + 10 + arrow,
                    frameY + (frameH - 24) / 2, 24);

            g2.setFont(UIFont.at(14f));
            String hint = "W / S  SELECT      ENTER  CONFIRM";
            int hintW = g2.getFontMetrics().stringWidth(hint) + 32;
            int hintBob = (int) Math.round(Math.sin(now / 1000.0 * 1.4) * 1.0);
            int hintY = 730 + hintBob;
            UIChrome.slotRect(g2, titleTheme, (gp.screenWidth - hintW) / 2, hintY, hintW, 30);
            int hintAlpha = (int) (150 + 50 * UIMotion.breathe(now / 1000.0, 3.4));
            UIFont.drawCentered(g2, hint, gp.screenWidth / 2, hintY + 21,
                    titleTheme.alpha(titleTheme.textDim, hintAlpha), titleTheme.shadow);

            if(exit){
                drawExitDialouge("Are you sure you want to exit the game?");
            }        
        }
        if (titleScreenState == 1) {
            // Pre-game menus stay on the brown town palette regardless of the
            // biome the player was last in. Gameplay keeps its biome theme.
            UITheme t = UIThemeMap.TOWN;
            int px = 40;
            int py = 120;
            int pw = 880;
            int ph = 492;

            g2.setColor(new Color(0, 0, 0, 90));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
            UIChrome.panel(g2, t, px, py, pw, ph);

            g2.setFont(UIFont.bold(36f));
            UIFont.drawCentered(g2, "CHOOSE YOUR HERO", gp.screenWidth / 2, py + 52, t.text, t.shadow);
            g2.setFont(UIFont.at(14f));
            UIFont.drawCentered(g2, "Four adventurers. One path through Brain Quest.",
                    gp.screenWidth / 2, py + 76, t.textDim, t.shadow);
            UIChrome.divider(g2, t, px + 32, py + 90, pw - 64);

            HeroClass[] roster = HeroClass.values();
            int selIdx = Math.floorMod(commandNum, roster.length);
            int walkFrame = (int) ((UIMotion.millis() / 180) % 4);

            int cardW = 192;
            int cardH = 266;
            int gap = 16;
            int total = roster.length * cardW + (roster.length - 1) * gap;
            int x0 = px + (pw - total) / 2;
            int y0 = py + 104;

            for (int i = 0; i < roster.length; i++) {
                HeroClass hero = roster[i];
                int cx = x0 + i * (cardW + gap);
                boolean selected = selIdx == i;

                UIChrome.slotRect(g2, t, cx, y0, cardW, cardH);
                if (selected) {
                    g2.setColor(t.accent);
                    g2.setStroke(new BasicStroke(3));
                    g2.drawRect(cx + 3, y0 + 3, cardW - 6, cardH - 6);
                }

                // Live 4-layer native 24x24 sprite rendered at exact integer 4x scale
                int stageX = cx + 14;
                int stageY = y0 + 14;
                int stageW = cardW - 28;
                int stageH = 126;
                g2.setColor(selected ? new Color(56, 70, 42, 165) : new Color(36, 42, 32, 145));
                g2.fillRect(stageX, stageY, stageW, stageH);
                HeroSpriteRenderer.drawHeroCentered(
                        g2, hero, "down", selected ? walkFrame : 0,
                        hero.starterArmorLayer, hero.starterHeadLayer, hero.starterWeaponLayer,
                        false, stageX, stageY, stageW, stageH, true);

                g2.setFont(UIFont.bold(21f));
                UIFont.drawCentered(g2, hero.displayName, cx + cardW / 2, y0 + 168,
                        selected ? t.accentLight : t.text, t.shadow);
                g2.setFont(UIFont.bold(12f));
                UIFont.drawCentered(g2, hero.role.toUpperCase(), cx + cardW / 2, y0 + 190,
                        selected ? t.accent : t.textDim, t.shadow);
                g2.setFont(UIFont.at(12f));
                UIFont.drawCentered(g2, hero.starterWeaponItemName(), cx + cardW / 2, y0 + 212,
                        t.textDim, t.shadow);

                if (selected) {
                    UIChrome.iconCentered(g2, "arrow_down", cx + cardW / 2 - 12, y0 + 226, 24);
                }
            }

            HeroClass selectedHero = roster[selIdx];
            g2.setFont(UIFont.at(14f));
            UIFont.drawCentered(g2, selectedHero.shortSummary, gp.screenWidth / 2, py + 398, t.textDim, t.shadow);

            UIChrome.button(g2, t, px + 32, py + ph - 68, 188, 44, "ESC  Back", false, true);
            UIChrome.button(g2, t, px + pw - 252, py + ph - 68, 220, 44, "ENTER  Choose", false, true);

            if (exit) {
                drawExitDialouge("Are you sure you want to exit the game?");
            }

            g2.setFont(marumonica);
        }
    }
    public void setDesc(){
        HeroClass[] roster = HeroClass.values();
        for (int i = 0; i < roster.length; i++) {
            characterDesc[i] = roster[i].fullDescription;
        }
    }
    public void characterCreateScreen() {
        UITheme t = UIThemeMap.TOWN;
        if (CreationState == 5) {
            int x = 120;
            int y = 80;
            int w = 720;
            int h = 608;

            g2.setColor(new Color(0, 0, 0, 80));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
            UIChrome.panel(g2, t, x, y, w, h);

            UIChrome.slot(g2, t, x + 32, y + 24, 64, false);
            drawAvatar(x + 40, y + 32, 48, 48);

            g2.setFont(UIFont.bold(32f));
            UIFont.draw(g2, "NAME YOUR HERO", x + 116, y + 54, t.text, t.shadow);
            g2.setFont(UIFont.at(14f));
            UIFont.draw(g2, "This name appears on your save and the leaderboards.",
                    x + 116, y + 76, t.textDim, t.shadow);
            UIChrome.divider(g2, t, x + 32, y + 100, w - 64);

            UIChrome.slotRect(g2, t, x + 32, y + 116, w - 64, 196);
            g2.setFont(UIFont.bold(14f));
            UIFont.draw(g2, characterTitle(), x + 52, y + 142, t.accent, t.shadow);

            String desc = characterDescription();
            g2.setFont(UIFont.at(16f));
            var lines = UIFont.wrap(g2, desc, w - 112);
            int ty = y + 172;
            for (int i = 0; i < lines.size() && i < 5; i++) {
                UIFont.draw(g2, lines.get(i), x + 52, ty, t.text, t.shadow);
                ty += 24;
            }

            String typed = gp.keyH.getTypedText();
            g2.setFont(UIFont.bold(16f));
            UIFont.draw(g2, "USERNAME", x + 32, y + 344, t.accent, t.shadow);
            g2.setFont(UIFont.at(12f));
            String hint = "8 CHARACTERS MAX";
            UIFont.draw(g2, hint, x + w - 32 - g2.getFontMetrics().stringWidth(hint),
                    y + 344, t.textDim, t.shadow);

            int slotW = 44;
            int slotH = 50;
            int gap = 8;
            int sx0 = x + 32;
            int sy = y + 358;
            for (int i = 0; i < 8; i++) {
                int sx = sx0 + i * (slotW + gap);
                UIChrome.slotRect(g2, t, sx, sy, slotW, slotH);
                if (i < typed.length()) {
                    g2.setFont(UIFont.bold(24f));
                    UIFont.drawCentered(g2, String.valueOf(typed.charAt(i)), sx + slotW / 2,
                            sy + 34, t.text, t.shadow);
                }
            }
            drawCaret(t, sx0 + Math.min(typed.length(), 7) * (slotW + gap), sy, slotW, slotH);

            UIChrome.button(g2, t, x + 32, y + h - 76, 188, 44, "ESC  Back", false, true);
            UIChrome.button(g2, t, x + w - 252, y + h - 76, 220, 44, "ENTER  Proceed", false, true);

            if (warningTimer > 0) {
                drawWarningMessage();
            }
        }
        if (CreationState == 6) {
            int x = 120;
            int y = 80;
            int w = 720;
            int h = 608;

            g2.setColor(new Color(0, 0, 0, 80));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
            UIChrome.panel(g2, t, x, y, w, h);

            UIChrome.slot(g2, t, x + 32, y + 24, 64, false);
            drawAvatar(x + 40, y + 32, 48, 48);

            g2.setFont(UIFont.bold(32f));
            UIFont.draw(g2, "SECURE YOUR SAVE", x + 116, y + 54, t.text, t.shadow);
            g2.setFont(UIFont.at(14f));
            UIFont.draw(g2, "Set a password so only you can load this account.",
                    x + 116, y + 76, t.textDim, t.shadow);
            UIChrome.divider(g2, t, x + 32, y + 100, w - 64);

            UIChrome.slotRect(g2, t, x + 32, y + 116, w - 64, 100);
            g2.setFont(UIFont.at(14f));
            UIFont.draw(g2, "ADVENTURER", x + 52, y + 142, t.accent, t.shadow);
            g2.setFont(UIFont.bold(26f));
            UIFont.draw(g2, savedText == null ? typedNameFallback() : savedText,
                    x + 52, y + 178, t.text, t.shadow);
            g2.setFont(UIFont.at(14f));
            String title = characterTitle();
            UIFont.draw(g2, title, x + w - 52 - g2.getFontMetrics().stringWidth(title),
                    y + 178, t.textDim, t.shadow);

            String pass = gp.keyH.getpassTypedText();
            g2.setFont(UIFont.bold(16f));
            UIFont.draw(g2, "SET PASSWORD", x + 32, y + 258, t.accent, t.shadow);
            g2.setFont(UIFont.at(12f));
            String hint = "10 CHARACTERS MAX";
            UIFont.draw(g2, hint, x + w - 32 - g2.getFontMetrics().stringWidth(hint),
                    y + 258, t.textDim, t.shadow);

            int slotW = 44;
            int slotH = 50;
            int gap = 8;
            int sx0 = x + 32;
            int sy = y + 272;
            for (int i = 0; i < 10; i++) {
                int sx = sx0 + i * (slotW + gap);
                UIChrome.slotRect(g2, t, sx, sy, slotW, slotH);
                if (i < pass.length()) {
                    g2.setFont(UIFont.bold(24f));
                    UIFont.drawCentered(g2, "•", sx + slotW / 2, sy + 32, t.text, t.shadow);
                }
            }
            drawCaret(t, sx0 + Math.min(pass.length(), 9) * (slotW + gap), sy, slotW, slotH);

            g2.setFont(UIFont.at(14f));
            UIFont.draw(g2, "Keep it somewhere safe. It is stored with your save file.",
                    x + 32, y + 366, t.textDim, t.shadow);

            UIChrome.button(g2, t, x + 32, y + h - 76, 188, 44, "ESC  Back", false, true);
            UIChrome.button(g2, t, x + w - 252, y + h - 76, 220, 44, "ENTER  Proceed", false, true);

            if (save) {
                drawconfirmPrompt();
            }
            if (warningTimer > 0) {
                drawWarningMessage();
            }
        }
    }

    private String typedNameFallback() {
        return gp.keyH.getTypedText().isBlank() ? "Adventurer" : gp.keyH.getTypedText();
    }

    private String characterTitle() {
        return HeroClass.fromId(chosen).title;
    }

    private String characterDescription() {
        return HeroClass.fromId(chosen).fullDescription;
    }
    public void drawconfirmPrompt() {
        UITheme t = currentTheme;
        g2.setColor(new Color(0, 0, 0, 190));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 520;
        int h = 340;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;

        UIChrome.panel(g2, t, x, y, w, h);
        UIChrome.iconCentered(g2, "check", x + w / 2 - 20, y + 24, 40);
        g2.setFont(UIFont.bold(30f));
        UIFont.drawCentered(g2, "CONFIRM ACCOUNT", x + w / 2, y + 110, t.accentLight, t.shadow);
        UIChrome.divider(g2, t, x + 32, y + 126, w - 64);

        g2.setFont(UIFont.at(20f));
        UIFont.drawCentered(g2, "Save this username and password?", x + w / 2, y + 168,
                t.text, t.shadow);

        UIChrome.button(g2, t, x + 74, y + h - 76, 160, 48, "Yes", saveNum == 0, true);
        UIChrome.button(g2, t, x + w - 234, y + h - 76, 160, 48, "No", saveNum == 1, true);
    }
    public void drawWarningMessage() {
        UITheme t = currentTheme;
        g2.setColor(new Color(0, 0, 0, 190));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 560;
        int h = 200;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;

        UIChrome.panel(g2, t, x, y, w, h);
        UIChrome.iconCentered(g2, "cross", x + 28, y + 24, 32);
        g2.setFont(UIFont.bold(24f));
        UIFont.draw(g2, "WARNING", x + 72, y + 48, t.accent, t.shadow);
        UIChrome.divider(g2, t, x + 28, y + 62, w - 56);

        g2.setFont(UIFont.at(18f));
        var lines = UIFont.wrap(g2, warningMessage == null ? "" : warningMessage, w - 64);
        int ty = y + 100;
        for (String line : lines) {
            if (ty > y + h - 24) {
                break;
            }
            UIFont.draw(g2, line, x + 32, ty, t.text, t.shadow);
            ty += 26;
        }
        warningTimer--;
    }
    public void drawOptionState() {
        drawSettingsScreen(false);
    }

    public void drawgameOptionState() {
        drawSettingsScreen(true);
    }

    private static final int SETTINGS_PANEL_W = 720;

    /**
     * One layout for the title and in-game settings screens. Both are system
     * menus, so they always use the earthy TOWN theme instead of inheriting the
     * last map's biome palette.
     */
    private void drawSettingsScreen(boolean inGame) {
        currentTheme = UIThemeMap.TOWN;
        UITheme t = currentTheme;
        long now = UIMotion.millis();

        if (subState == 1) {
            drawFullScreenNotice(now);
            gp.keyH.enterPressed = false;
            return;
        }
        if (subState == 2) {
            drawControlsScreen(now);
            gp.keyH.enterPressed = false;
            return;
        }

        double age = (now - settingsShownAt) / 1000.0;
        double enter = UIMotion.easeOutCubic(UIMotion.clamp01(age / 0.34));
        int lift = (int) Math.round((1 - enter) * 14);

        if (optionNum != lastSettingsOption) {
            lastSettingsOption = optionNum;
            settingsOptionChangedAt = now;
        }
        double selectEase = UIMotion.easeOutCubic(
                UIMotion.clamp01((now - settingsOptionChangedAt) / 160.0));

        long dt = lastSettingsFrame == 0 ? 16 : Math.max(0, now - lastSettingsFrame);
        lastSettingsFrame = now;
        if (shownMusic < 0) {
            shownMusic = gp.music.volumeScale;
            shownSe = gp.se.volumeScale;
        }
        shownMusic = UIMotion.approach(shownMusic, gp.music.volumeScale, dt / 1000.0, 0.06);
        shownSe = UIMotion.approach(shownSe, gp.se.volumeScale, dt / 1000.0, 0.06);

        int sections = inGame ? 4 : 3;
        int rows = inGame ? 5 : 4;
        int contentH = sections * 22 + rows * 48 + (rows - sections) * 6
                + (sections - 1) * 18;
        int frameW = SETTINGS_PANEL_W;
        int frameH = 112 + contentH + 70;
        int frameX = (gp.screenWidth - frameW) / 2;
        int frameY = (gp.screenHeight - frameH) / 2 + lift;

        Composite oldComposite = g2.getComposite();
        g2.setComposite(AlphaComposite.SrcOver.derive((float) (0.30 + 0.70 * enter)));
        UIChrome.panel(g2, t, frameX, frameY, frameW, frameH);
        settingsHeader(t, frameX, frameY,
                inGame ? "Display, audio, controls and system" : "Display, audio and controls", now);

        int contentX = frameX + 28;
        int contentW = frameW - 56;
        int right = contentX + contentW - 16;
        int y = frameY + 112;

        y = settingsSection(t, contentX, y, "DISPLAY", now);
        settingsRow(t, contentX, y, contentW, "monitor", "Full Screen", optionNum == 0,
                optionNum == 0 ? selectEase : 0, rowEase(age, 0));
        settingsToggle(t, right, y, gp.fullScreen, optionNum == 0);
        if (optionNum == 0 && gp.keyH.enterPressed) {
            gp.fullScreen = !gp.fullScreen;
            // Title settings keep the old "restart required" notice; in-game
            // the toggle applies immediately.
            subState = inGame ? 0 : 1;
        }
        y += 48 + 18;

        y = settingsSection(t, contentX, y, "AUDIO", now);
        for (int i = 1; i <= 2; i++) {
            String label = i == 1 ? "Music" : "Sound Effects";
            String icon = i == 1 ? "note" : "volume";
            double level = i == 1 ? shownMusic : shownSe;
            settingsRow(t, contentX, y, contentW, icon, label, optionNum == i,
                    optionNum == i ? selectEase : 0, rowEase(age, i));
            settingsVolume(t, right, y, level, optionNum == i);
            y += 48;
            if (i == 1) {
                y += 6;
            }
        }
        y += 18;

        y = settingsSection(t, contentX, y, "CONTROLS", now);
        settingsRow(t, contentX, y, contentW, "keyboard", "Control", optionNum == 3,
                optionNum == 3 ? selectEase : 0, rowEase(age, 3));
        UIChrome.keycap(g2, t, right - 112, y + 8, "ENTER");
        UIChrome.iconCentered(g2, "arrow_right", right - 24 - (int) ((1 - selectEase) * 8),
                y + 12, 24);
        if (optionNum == 3 && gp.keyH.enterPressed) {
            subState = 2;
            commandNum = 0;
        }
        y += 48;

        if (inGame) {
            y += 18;
            y = settingsSection(t, contentX, y, "SYSTEM", now);
            settingsRow(t, contentX, y, contentW, "cross", "Exit Game", optionNum == 4,
                    optionNum == 4 ? selectEase : 0, rowEase(age, 4));
            g2.setFont(UIFont.at(14f));
            String hint = "LEAVE SESSION";
            int hintW = g2.getFontMetrics().stringWidth(hint);
            UIFont.draw(g2, hint, right - 28 - hintW, y + 30,
                    optionNum == 4 ? t.accentLight : t.textDim, t.shadow);
        }

        int footY = frameY + frameH - 56;
        UIChrome.divider(g2, t, contentX, footY, contentW);
        settingsHints(t, contentX, footY + 12, contentW, now);
        g2.setComposite(oldComposite);

        saveConfigIfChanged();
        gp.keyH.enterPressed = false;
    }

    private double rowEase(double ageSeconds, int index) {
        return UIMotion.easeOutCubic(
                UIMotion.clamp01((ageSeconds - index * 0.045) / 0.30));
    }

    private void settingsHeader(UITheme t, int x, int y, String subtitle, long now) {
        int gearBob = (int) Math.round(Math.sin(now / 1000.0 * 1.7) * 1.0);
        UIChrome.slot(g2, t, x + 28, y + 22 + gearBob, 56, false);
        UIChrome.iconCentered(g2, "gear", x + 36, y + 30 + gearBob, 40);
        int glow = (int) (90 + 70 * UIMotion.breathe(now / 1000.0, 3.6));
        g2.setColor(t.alpha(t.accent, glow));
        g2.fillRect(x + 28, y + 78 + gearBob, 56, 2);

        g2.setFont(UIFont.bold(30f));
        int titleW = g2.getFontMetrics().stringWidth("SETTINGS");
        UIFont.drawCenteredWave(g2, "SETTINGS", x + 100 + titleW / 2, y + 52,
                t.text, t.shadow, now / 1000.0, 0.8, 0.55);
        g2.setFont(UIFont.at(13f));
        UIFont.draw(g2, subtitle, x + 100, y + 74, t.textDim, t.shadow);
        UIChrome.divider(g2, t, x + 28, y + 94, SETTINGS_PANEL_W - 56);
    }

    private int settingsSection(UITheme t, int x, int y, String label, long now) {
        int a = (int) (120 + 100 * UIMotion.breathe(now / 1000.0, 2.8));
        g2.setColor(t.alpha(t.accent, a));
        g2.fillRect(x + 4, y + 8, 4, 4);
        g2.setFont(UIFont.bold(13f));
        UIFont.draw(g2, label, x + 14, y + 14, t.accent, t.shadow);
        return y + 22;
    }

    private void settingsRow(UITheme t, int x, int y, int w, String icon,
                             String label, boolean selected, double selectEase,
                             double enterEase) {
        int slide = (int) Math.round((1 - enterEase) * 12);
        x -= slide;
        UIChrome.slotRect(g2, t, x, y, w, 48);
        if (selected) {
            g2.setColor(t.alpha(t.accent, (int) Math.round(80 + 175 * selectEase)));
            g2.setStroke(new BasicStroke(3));
            g2.drawRect(x + 2, y + 2, w - 4, 44);
            // A short underline that draws itself on selection.
            g2.setColor(t.alpha(t.accentLight, (int) Math.round(170 * selectEase)));
            g2.fillRect(x + 50, y + 41, (int) Math.round((w - 74) * selectEase), 2);
        }
        int iconShift = selected ? (int) Math.round((1 - selectEase) * -6) : 0;
        UIChrome.iconCentered(g2, icon, x + 14 + iconShift, y + 12, 24);
        g2.setFont(UIFont.at(22f));
        UIFont.draw(g2, label, x + 50, y + 31,
                selected ? t.accentLight : t.text, t.shadow);
    }

    /** ON/OFF switch: knob on the right when enabled, left when disabled. */
    private void settingsToggle(UITheme t, int right, int y, boolean on, boolean selected) {
        int trackW = 84;
        int trackH = 30;
        int tx = right - trackW;
        int ty = y + 9;
        UIChrome.slotRect(g2, t, tx, ty, trackW, trackH);
        g2.setColor(t.alpha(t.edgeLight, selected ? 170 : 90));
        g2.setStroke(new BasicStroke(2));
        g2.drawRect(tx + 1, ty + 1, trackW - 2, trackH - 2);

        int knob = 24;
        int kx = on ? tx + trackW - knob - 3 : tx + 3;
        UIChrome.raisedRect(g2, t, kx, ty + 3, knob, knob);
        if (on) {
            g2.setColor(t.accent);
            g2.fillRect(kx + 4, ty + 7, knob - 8, knob - 8);
            g2.setColor(t.accentLight);
            g2.fillRect(kx + 4, ty + 7, knob - 8, 3);
        }

        g2.setFont(UIFont.bold(13f));
        String state = on ? "ON" : "OFF";
        int stateW = g2.getFontMetrics().stringWidth(state);
        int stateX = on ? tx + 10 : tx + trackW - 10 - stateW;
        UIFont.draw(g2, state, stateX, ty + 20,
                on ? t.accentLight : t.textDim, t.shadow);
    }

    private void settingsVolume(UITheme t, int right, int y, double level, boolean selected) {
        String pct = Math.round(level * 20) + "%";
        g2.setFont(UIFont.bold(15f));
        int pctW = g2.getFontMetrics().stringWidth(pct);
        UIFont.draw(g2, pct, right - pctW, y + 30,
                selected ? t.accentLight : t.text, t.shadow);

        int segW = 16;
        int segH = 22;
        int gap = 4;
        int sx0 = right - pctW - 14 - (5 * segW + 4 * gap);
        for (int i = 0; i < 5; i++) {
            int sx = sx0 + i * (segW + gap);
            UIChrome.slotRect(g2, t, sx, y + 13, segW, segH);
            double fill = UIMotion.clamp01(level - i);
            if (fill > 0) {
                int fw = Math.max(1, (int) Math.round((segW - 4) * fill));
                g2.setColor(t.accent);
                g2.fillRect(sx + 2, y + 15, fw, segH - 4);
                g2.setColor(t.accentLight);
                g2.fillRect(sx + 2, y + 15, fw, 3);
            }
        }
    }

    /** Centred keycap legend shared by both settings screens. */
    private void settingsHints(UITheme t, int x, int y, int w, long now) {
        String[][] hints = {
                {"W/S", "NAVIGATE"},
                {"A/D", "ADJUST"},
                {"ENTER", "SELECT"},
                {"ESC", "BACK"}
        };
        g2.setFont(UIFont.at(12f));
        FontMetrics fm = g2.getFontMetrics();

        int gap = 22;
        int total = gap * (hints.length - 1);
        for (String[] h : hints) {
            total += Math.max(34, 8 + h[0].length() * 10) + 6 + fm.stringWidth(h[1]);
        }

        int cx = x + (w - total) / 2;
        for (int i = 0; i < hints.length; i++) {
            String[] h = hints[i];
            int kw = Math.max(34, 8 + h[0].length() * 10);
            int bob = (int) Math.round(Math.sin(now / 1000.0 * 1.5 + i * 0.8) * 1.0);
            UIChrome.keycap(g2, t, cx, y + bob, h[0]);
            UIFont.draw(g2, h[1], cx + kw + 6, y + 21,
                    t.textDim, t.shadow);
            cx += kw + 6 + fm.stringWidth(h[1]) + gap;
        }
    }

    private void saveConfigIfChanged() {
        String snapshot = gp.fullScreen + ":" + gp.music.volumeScale + ":" + gp.se.volumeScale;
        if (!snapshot.equals(lastSavedConfig)) {
            gp.Config.saveConfig();
            lastSavedConfig = snapshot;
        }
    }
    public void drawTimer() {
        UITheme t = currentTheme;
        int width = 200;
        int height = 64;
        int x = gp.screenWidth - width - 20;
        int y = 20;
        int minutes = (int) playtime / 60;
        int seconds = (int) playtime % 60;
        String timeString = String.format("%02d:%02d", minutes, seconds);

        UIChrome.panel(g2, t, x, y, width, height);
        UIChrome.iconCentered(g2, "clock", x + 14, y + 16, 32);
        g2.setFont(UIFont.bold(30f));
        UIFont.draw(g2, timeString, x + 62, y + 43, t.text, t.shadow);
    }
    public void drawPotion(String potion){
        int potionX = 192;
        int potionY = 24;
        
        if(potion == "Blue Potion"){
            g2.drawString("Defense Increase: ", potionX, potionY);
        }
        //g2.drawImage(keyImage, at, gp);
    }
    private void drawControlsScreen(long now) {
        UITheme t = currentTheme;
        int rowH = 48;
        int gap = 8;
        int rows = 5;
        int frameW = SETTINGS_PANEL_W;
        int frameH = 112 + 22 + rows * rowH + (rows - 1) * gap + 84;
        int frameX = (gp.screenWidth - frameW) / 2;
        double age = (now - settingsShownAt) / 1000.0;
        double enter = UIMotion.easeOutCubic(UIMotion.clamp01(age / 0.34));
        int frameY = (gp.screenHeight - frameH) / 2 + (int) Math.round((1 - enter) * 14);

        Composite oldComposite = g2.getComposite();
        g2.setComposite(AlphaComposite.SrcOver.derive((float) (0.30 + 0.70 * enter)));
        UIChrome.panel(g2, t, frameX, frameY, frameW, frameH);
        UIChrome.slot(g2, t, frameX + 28, frameY + 22, 56, false);
        UIChrome.iconCentered(g2, "keyboard", frameX + 36, frameY + 30, 40);
        g2.setFont(UIFont.bold(30f));
        int titleW = g2.getFontMetrics().stringWidth("CONTROLS");
        UIFont.drawCenteredWave(g2, "CONTROLS", frameX + 100 + titleW / 2, frameY + 52,
                t.text, t.shadow, now / 1000.0, 0.8, 0.55);
        g2.setFont(UIFont.at(13f));
        UIFont.draw(g2, "Keyboard layout", frameX + 100, frameY + 74, t.textDim, t.shadow);
        UIChrome.divider(g2, t, frameX + 28, frameY + 94, frameW - 56);

        String[] labels = {"Move", "Confirm / Speak", "Quest Log", "Inventory", "Options"};
        String[][] keys = {{"W", "A", "S", "D"}, {"ENTER"}, {"Q"}, {"C"}, {"ESC"}};
        int rowX = frameX + 28;
        int rowW = frameW - 56;
        int rowY = frameY + 134;

        for (int i = 0; i < labels.length; i++) {
            double rowEase = UIMotion.easeOutCubic(
                    UIMotion.clamp01((age - i * 0.035) / 0.28));
            int y = rowY + i * (rowH + gap);
            int slide = (int) Math.round((1 - rowEase) * 12);
            int x = rowX - slide;
            UIChrome.slotRect(g2, t, x, y, rowW, rowH);
            UIChrome.iconCentered(g2, "arrow_right", x + 14, y + 12, 24);
            g2.setFont(UIFont.at(22f));
            UIFont.draw(g2, labels[i], x + 50, y + 31, t.text, t.shadow);

            int total = 0;
            for (String k : keys[i]) {
                total += Math.max(34, 8 + k.length() * 10) + 4;
            }
            int kx = x + rowW - total + 4;
            for (String k : keys[i]) {
                int kw = Math.max(34, 8 + k.length() * 10);
                UIChrome.keycap(g2, t, kx, y + 8, k);
                kx += kw + 4;
            }
        }

        int footY = frameY + frameH - 70;
        UIChrome.divider(g2, t, rowX, footY, rowW);
        UIChrome.button(g2, t, frameX + frameW / 2 - 80, footY + 10, 160, 44,
                "Back", true, true);
        g2.setComposite(oldComposite);
        if (gp.keyH.enterPressed) {
            subState = 0;
        }
    }
    private void drawFullScreenNotice(long now) {
        UITheme t = currentTheme;
        int w = 520;
        int h = 300;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;

        UIChrome.panel(g2, t, x, y, w, h);
        UIChrome.slot(g2, t, x + 28, y + 24, 48, false);
        UIChrome.iconCentered(g2, "monitor", x + 36, y + 32, 32);
        g2.setFont(UIFont.bold(26f));
        UIFont.draw(g2, "DISPLAY", x + 90, y + 50, t.text, t.shadow);
        g2.setFont(UIFont.at(13f));
        UIFont.draw(g2, "Full Screen updated", x + 90, y + 70, t.textDim, t.shadow);
        UIChrome.divider(g2, t, x + 28, y + 92, w - 56);

        g2.setFont(UIFont.at(19f));
        String[] lines = {"The change takes effect", "after restarting the game."};
        int textY = y + 132;
        for (String line : lines) {
            UIFont.drawCentered(g2, line, x + w / 2, textY, t.text, t.shadow);
            textY += 30;
        }

        UIChrome.button(g2, t, x + w / 2 - 80, y + h - 72, 160, 48,
                "Back", true, true);
        if (gp.keyH.enterPressed) {
            subState = 0;
        }
    }
    public void drawloadState() {
        if (LoadState == 6) {
            // Login is pre-game, so it stays on the brown town palette.
            UITheme t = UIThemeMap.TOWN;
            int x = 120;
            int y = 72;
            int w = 720;
            int h = 624;

            g2.setColor(new Color(0, 0, 0, 70));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
            UIChrome.panel(g2, t, x, y, w, h);

            UIChrome.slot(g2, t, x + 32, y + 24, 48, false);
            UIChrome.iconCentered(g2, "scroll", x + 40, y + 32, 32);
            g2.setFont(UIFont.bold(32f));
            UIFont.draw(g2, "LOG IN", x + 96, y + 54, t.text, t.shadow);
            g2.setFont(UIFont.at(14f));
            UIFont.draw(g2, "Return to your adventure", x + 96, y + 76, t.textDim, t.shadow);
            UIChrome.divider(g2, t, x + 32, y + 94, w - 64);

            String user = gp.keyH.getlogTypedText();
            String pass = gp.keyH.getlogpassTypedText();

            g2.setFont(UIFont.bold(16f));
            UIFont.draw(g2, "USERNAME", x + 48, y + 138, t.accent, t.shadow);
            g2.setFont(UIFont.at(12f));
            String hint = "8 CHARACTERS MAX";
            UIFont.draw(g2, hint, x + w - 48 - g2.getFontMetrics().stringWidth(hint),
                    y + 138, t.textDim, t.shadow);

            int slotW = 40;
            int slotH = 48;
            int gap = 6;
            int slotX = x + 48;
            int userY = y + 152;
            for (int i = 0; i < 8; i++) {
                int sx = slotX + i * (slotW + gap);
                UIChrome.slotRect(g2, t, sx, userY, slotW, slotH);
                if (i < user.length()) {
                    g2.setFont(UIFont.bold(22f));
                    UIFont.drawCentered(g2, String.valueOf(user.charAt(i)), sx + slotW / 2,
                            userY + 33, t.text, t.shadow);
                }
            }
            if (!afteruser) {
                drawCaret(t, slotX + Math.min(user.length(), 7) * (slotW + gap), userY, slotW, slotH);
            }

            g2.setFont(UIFont.bold(16f));
            UIFont.draw(g2, "PASSWORD", x + 48, y + 246, t.accent, t.shadow);
            g2.setFont(UIFont.at(12f));
            hint = "10 CHARACTERS MAX";
            UIFont.draw(g2, hint, x + w - 48 - g2.getFontMetrics().stringWidth(hint),
                    y + 246, t.textDim, t.shadow);

            int passY = y + 260;
            for (int i = 0; i < 10; i++) {
                int sx = slotX + i * (slotW + gap);
                UIChrome.slotRect(g2, t, sx, passY, slotW, slotH);
                if (i < pass.length()) {
                    g2.setFont(UIFont.bold(22f));
                    UIFont.drawCentered(g2, "•", sx + slotW / 2, passY + 30, t.text, t.shadow);
                }
            }
            if (afteruser) {
                drawCaret(t, slotX + Math.min(pass.length(), 9) * (slotW + gap), passY, slotW, slotH);
            }

            UIChrome.button(g2, t, x + 48, y + h - 104, 188, 48, "ESC  Back", false, true);
            UIChrome.button(g2, t, x + w - 268, y + h - 104, 220, 48, "ENTER  Log In", false, true);

            g2.setFont(UIFont.at(12f));
            UIFont.drawCentered(g2, "Accounts are stored locally on this machine.",
                    x + w / 2, y + h - 28, t.textDim, t.shadow);

            if (warningTimer > 0) {
                drawWarningMessage();
            }
            if (confirmCount > 0) {
                accountFound();
            } else if (save) {
                save = false;
                gp.keyH.logtypedText.setLength(0);
                gp.keyH.logpasstypedText.setLength(0);
                gp.saveLoad.loadFromDatabase(gp.player.userid);
                PlayerLocation location = loadPlayerLocation(gp.player.userid); 

                if (location != null) {
                    gp.player.worldx = location.posX * gp.PlayerTileSize;
                    gp.player.worldy = location.posY * gp.PlayerTileSize;
                    gp.player.direction = location.direction;
                    gp.currentMap = location.mapId;
                    gp.eManager.lighting.dayCounter = location.dayCounter;
                    gp.eManager.lighting.recalculateDayStateFromCounter();
                    System.out.println(location.dayCounter);
                    gp.player.getPlayerImage(pendingUserCharacter);
                    setAvatar(pendingUserCharacter);

                    if(location.mapId == 2){
                        gp.locationPopup.show("Crossroads of Insight");
                        gp.playMusic(2);
                    }
                    if(location.mapId == 0){
                        gp.locationPopup.show("Veridale");
                        gp.playMusic(1);
                    }
                    if(location.mapId == 3){
                        gp.locationPopup.show("Veridale");
                        gp.playMusic(1);
                    }
                }
                
                fade = true;       
                fadeIn = false;
                gp.ui.targetState = 4;
            }
            if(notconfirmCount > 0){
                accountnotFound();
            }
        }
    }  
    private void drawCaret(UITheme t, int x, int y, int w, int h) {
        if ((System.currentTimeMillis() / 450) % 2 == 0) {
            g2.setColor(t.accentLight);
            g2.fillRect(x + 7, y + h - 7, w - 14, 3);
        }
    }

    public void accountFound() {
        UITheme t = UIThemeMap.TOWN;
        g2.setColor(new Color(0, 0, 0, 185));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 520;
        int h = 220;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;
        UIChrome.panel(g2, t, x, y, w, h);
        UIChrome.iconCentered(g2, "check", x + 28, y + 24, 32);
        g2.setFont(UIFont.bold(28f));
        UIFont.draw(g2, "ACCOUNT FOUND", x + 72, y + 50, t.accentLight, t.shadow);
        UIChrome.divider(g2, t, x + 28, y + 64, w - 56);
        g2.setFont(UIFont.at(20f));
        UIFont.draw(g2, "Loading your adventure...", x + 32, y + 112, t.text, t.shadow);
        UIChrome.bar(g2, t, x + 32, y + 140, w - 64, 20, 1f);

        confirmCount--;
    }

    public void accountnotFound() {
        UITheme t = UIThemeMap.TOWN;
        g2.setColor(new Color(0, 0, 0, 185));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 520;
        int h = 220;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;
        UIChrome.panel(g2, t, x, y, w, h);
        UIChrome.iconCentered(g2, "cross", x + 28, y + 24, 32);
        g2.setFont(UIFont.bold(28f));
        UIFont.draw(g2, "ACCOUNT NOT FOUND", x + 72, y + 50, t.accent, t.shadow);
        UIChrome.divider(g2, t, x + 28, y + 64, w - 56);
        g2.setFont(UIFont.at(18f));
        var lines = UIFont.wrap(g2, "Please check your username and password, then try again.", w - 64);
        int ty = y + 104;
        for (String line : lines) {
            UIFont.draw(g2, line, x + 32, ty, t.text, t.shadow);
            ty += 24;
        }

        notconfirmCount--;
    }
    public void drawWithSpacing(Graphics2D g2, String text, int x, int y, int spacing) {
        g2.setColor(Color.WHITE);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 55));

        for (int i = 0; i < text.length(); i++) {
            String character = String.valueOf(text.charAt(i));
            g2.drawString(character, x, y);
            x += g2.getFontMetrics().charWidth(text.charAt(i)) + spacing;
        }
    }
    public void drawBox(int x, int y, int width, int height) {
        currentTheme = UIThemeMap.forMap(gp.currentMap);
        UIChrome.darkPanel(g2, currentTheme, x, y, width, height);
    }
    public void drawDialogueScreen() {
        Font originalFont = g2.getFont();
        UITheme t = currentTheme;
        int x = 72;
        int y = 432;
        int width = 816;
        int height = 240;

        UIChrome.panel(g2, t, x, y, width, height);

        UIChrome.slot(g2, t, x + 20, y + 28, 80, false);
        UIChrome.iconCentered(g2, t.motif, x + 32, y + 40, 56);

        g2.setFont(UIFont.bold(18f));
        UIFont.draw(g2, "DIALOGUE", x + 120, y + 40, t.accent, t.shadow);
        UIChrome.divider(g2, t, x + 120, y + 48, width - 160);

        if (!currentdialogue.equals(fullDialogueText)) {
            fullDialogueText = currentdialogue;
            currentAnimatedText.setLength(0);
            charIndex = 0;
            isDialogueAnimating = true;
            dialogueFinished = false;
        }

        if (isDialogueAnimating) {
            textAnimationCounter++;
            if (textAnimationCounter >= TEXT_SPEED) {
                textAnimationCounter = 0;

                if (charIndex < fullDialogueText.length()) {
                    currentAnimatedText.append(fullDialogueText.charAt(charIndex));
                    charIndex++;

                    if (charIndex % 3 == 0) {
                        gp.playSE(10);
                    }
                } else {
                    isDialogueAnimating = false;
                    dialogueFinished = true;
                }
            }
        }

        g2.setFont(UIFont.at(24f));
        int textX = x + 120;
        int textY = y + 84;
        var lines = UIFont.wrap(g2, currentAnimatedText.toString(), width - 160);
        for (String line : lines) {
            if (textY > y + height - 46) {
                break;
            }
            UIFont.draw(g2, line, textX, textY, t.text, t.shadow);
            textY += 30;
        }

        if (dialogueFinished) {
            g2.setFont(UIFont.at(16f));
            UIFont.draw(g2, "ENTER", x + width - 106, y + height - 28, t.textDim, t.shadow);
            if ((System.currentTimeMillis() / 450) % 2 == 0) {
                UIChrome.iconCentered(g2, "arrow_down", x + width - 52, y + height - 48, 24);
            }
        }
        g2.setFont(originalFont);
    }
    //MODIFIED 5-12-2025(WARREN)
    public void handleDialogueEnter(){
        if (gp.gameState == gp.tradeState || gp.gameState == gp.cutsceneState) {
            return;
        }
        if (isDialogueAnimating) {
            currentAnimatedText = new StringBuilder(fullDialogueText);
            isDialogueAnimating = false;
            dialogueFinished = true;
            gp.keyH.enterPressed = false;
        } else if (dialogueFinished) {
            Entity npc = null;
            for (int i = 0; i < gp.npc[gp.currentMap].length; i++) {
                if (gp.npc[gp.currentMap][i] != null &&
                    gp.player.getLeftX() <= gp.npc[gp.currentMap][i].getRightX() + gp.PlayerTileSize &&
                    gp.player.getRightX() >= gp.npc[gp.currentMap][i].getLeftX() - gp.PlayerTileSize &&
                    gp.player.getTopY() <= gp.npc[gp.currentMap][i].getBottomY() + gp.PlayerTileSize &&
                    gp.player.getBottomY() >= gp.npc[gp.currentMap][i].getTopY() - gp.PlayerTileSize) {
                    npc = gp.npc[gp.currentMap][i];
                    break;
                }
            }

            if (npc != null) {
                Quest currentQuestInDialogue = null;

                // 1. Active quests
                for (Quest quest : gp.player.activeQuests) {
                    if (quest.getQuestGiver() == npc) {
                        String[] dialogues = quest.getCurrentDialogues();
                        int index = quest.getDialogueIndex();
                        if (index < dialogues.length && dialogues[index] != null) {
                            currentdialogue = dialogues[index];
                            quest.incrementDialogueIndex();
                            currentQuestInDialogue = quest;
                            fullDialogueText = "";
                            gp.keyH.enterPressed = false;
                            break;
                        } else if (quest.getState() == Quest.COMPLETED) {
                            showQuestRewards(quest);
                            quest.giveRewards(gp.player);
                            gp.player.activeQuests.remove(quest);
                            gp.player.completedQuests.add(quest);
                            quest.resetDialogueIndex();
                            gp.gameState = gp.playState;
                            gp.keyH.enterPressed = false;
                            return;
                        } else {
                            gp.gameState = gp.playState;
                            gp.keyH.enterPressed = false;
                            return;
                        }
                    }
                }

                // 2. Available quests and regular dialogues
                if (currentQuestInDialogue == null) {
                    boolean hasActiveQuestFromNPC = false;
                    for (Quest quest : gp.player.activeQuests) {
                        if (quest.getQuestGiver() == npc &&
                            quest.getState() != Quest.COMPLETED &&
                            quest.getState() != Quest.REWARDED) {
                            hasActiveQuestFromNPC = true;
                            break;
                        }
                    }

                    if (!hasActiveQuestFromNPC && !npc.availableQuests.isEmpty()) {
                        Quest quest = npc.availableQuests.get(0);
                        String[] dialogues = quest.getCurrentDialogues();
                        int index = quest.getDialogueIndex();
                        if (index < dialogues.length && dialogues[index] != null) {
                            currentdialogue = dialogues[index];
                            quest.incrementDialogueIndex();
                            fullDialogueText = "";
                            gp.keyH.enterPressed = false;
                        } else if (quest.getState() == Quest.NOT_STARTED) {
                            showQuestAcceptance(quest);
                            gp.keyH.enterPressed = false;
                            return;
                        }
                    } else {
                        if (npc.dialogue_index < npc.dialogues.length && npc.dialogues[npc.dialogue_index] != null) {
                            currentdialogue = npc.dialogues[npc.dialogue_index];
                            npc.dialogue_index++;
                            fullDialogueText = "";
                            gp.keyH.enterPressed = false;
                        } else {
                            gp.gameState = gp.playState;
                            gp.keyH.enterPressed = false;
                        }
                    }
                }
            } else {
                if (previousGameState == gp.qnaState || previousGameState == gp.pitQnAState ||
                    previousGameState == gp.boulderState || previousGameState == gp.qnaPauseState) {
                    gp.gameState = previousGameState;
                } else {
                    gp.gameState = gp.playState;
                }
                previousGameState = -1;
                gp.keyH.enterPressed = false;
            }
        }
    }
    public void drawSubWindow(int x, int y, int width, int height) {
        currentTheme = UIThemeMap.forMap(gp.currentMap);
        UIChrome.panel(g2, currentTheme, x, y, width, height);
    }
    public void drawExitDialouge(String exittext) {
        UITheme t = currentTheme;
        g2.setColor(new Color(0, 0, 0, 190));
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        int w = 520;
        int h = 320;
        int x = (gp.screenWidth - w) / 2;
        int y = (gp.screenHeight - h) / 2;

        UIChrome.panel(g2, t, x, y, w, h);
        UIChrome.iconCentered(g2, "arrow_right", x + w / 2 - 20, y + 24, 40);
        g2.setFont(UIFont.bold(34f));
        UIFont.drawCentered(g2, "EXIT GAME", x + w / 2, y + 112, t.text, t.shadow);
        UIChrome.divider(g2, t, x + 32, y + 128, w - 64);

        g2.setFont(UIFont.at(18f));
        var lines = UIFont.wrap(g2, exittext == null ? "" : exittext, w - 88);
        int ty = y + 164;
        for (String line : lines) {
            if (ty > y + 224) {
                break;
            }
            UIFont.drawCentered(g2, line, x + w / 2, ty, t.textDim, t.shadow);
            ty += 26;
        }

        UIChrome.button(g2, t, x + 74, y + h - 76, 160, 48, "Yes", exitNum == 0, true);
        UIChrome.button(g2, t, x + w - 234, y + h - 76, 160, 48, "No", exitNum == 1, true);
    }
    private void naMoses(Graphics2D g2, String text, int x, int y, int maxWidth) {
        FontMetrics fm = g2.getFontMetrics();
        int lineHeight = fm.getHeight();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            int lineWidth = fm.stringWidth(line + word + " ");
            if (lineWidth > maxWidth) {
                g2.drawString(line.toString(), x, y);
                line = new StringBuilder(word + " ");
                y += lineHeight;
            } else {
                line.append(word).append(" ");
            }
        }
        if (line.length() > 0) {
            g2.drawString(line.toString(), x, y);
        }
    }
    public int centertext(String text){
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int  x = gp.screenWidth/2 - length/2;
        return x;
    }
    public int centertexttoright(String text, int tailX){
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int  x = tailX - length;
        return x;
    }
    public int centertexttoleft(String text, int tailX){
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int  x = gp.screenWidth/2 - length/2;
        return x;
    }    
}
