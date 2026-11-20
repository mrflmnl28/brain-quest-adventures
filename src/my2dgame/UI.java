package my2dgame;
import Questions.QnASystem;
import Questions.Question;
import entity.Entity;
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
       g2.setFont(g2.getFont().deriveFont(Font.BOLD, 25F));
       
       message.add(text);
       messagecount.add(0);
       messageColor.add(color);
    } 
    public void setAvatar(String characterName){
        try {
            String key = characterName == null ? "" : characterName.trim().toUpperCase();
            // Full-body front sprite; fall back to the legacy head crop only if
            // a character has no FRONT frame.
            java.io.InputStream in = getClass().getResourceAsStream(
                    "/playerpic/FRONT/" + key + " FRONT1.png");
            if (in == null) {
                in = getClass().getResourceAsStream(
                        "/playerpic/" + key.toLowerCase() + ".png");
            }
            avatar = in == null ? null : ImageIO.read(in);
        } catch (IOException ex) {
            Logger.getLogger(UI.class.getName()).log(Level.SEVERE, null, ex);
            avatar = null;
        }
    }
    public void drawAvatar() {
        drawAvatar(28, 28, 84, 72);
    }

    public void drawAvatar(int avatarX, int avatarY, int avatarSizeW, int avatarSizeH) {
        if (avatar == null) {
            return;
        }
        g2.setColor(new Color(16, 13, 18, 180));
        g2.fillRect(avatarX, avatarY, avatarSizeW, avatarSizeH);

        double scale = Math.min(avatarSizeW / (double) avatar.getWidth(),
                avatarSizeH / (double) avatar.getHeight());
        int drawW = Math.max(1, (int) Math.round(avatar.getWidth() * scale));
        int drawH = Math.max(1, (int) Math.round(avatar.getHeight() * scale));
        int drawX = avatarX + (avatarSizeW - drawW) / 2;
        int drawY = avatarY + (avatarSizeH - drawH) / 2;
        g2.drawImage(avatar, drawX, drawY, drawW, drawH, null);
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
            int h = 144;
            int rightX = x + w - 20;

            UIChrome.panel(g2, t, x, y, w, h);

            int portrait = 88;
            int px = x + 16;
            int py = y + 16;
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
            g2.setFont(UIFont.bold(20f));
            int levelW = g2.getFontMetrics().stringWidth(level);
            UIFont.draw(g2, level, rightX - levelW, y + 46 + nameDy, t.accent, t.shadow);

            String name = (userName == null || userName.isBlank()) ? "Adventurer" : userName;
            g2.setFont(UIFont.fit(g2, name, rightX - levelW - 12 - textX, 24f, 15f, true));
            UIFont.draw(g2, name, textX, y + 46 + nameDy, t.text, t.shadow);

            // HP row: the bar gives up width to the number instead of letting it
            // spill past the panel on three-digit life totals.
            UIChrome.iconCentered(g2, "heart", textX, y + 58 + hpDy, 24);
            int barX = textX + 32;
            int barY = y + 62 + hpDy;
            int barH = 22;

            g2.setFont(UIFont.bold(16f));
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
                UIFont.draw(g2, hp, barX + barW - 8 - hpW, barY + 17, hpInk, t.shadow);
            } else {
                UIFont.draw(g2, hp, barX + barW + 10, barY + 17, hpInk, t.shadow);
            }

            // Coin row: coin count shrinks before it can touch the location label.
            UIChrome.iconCentered(g2, "coin", textX, y + 94 + coinDy, 24);
            g2.setFont(UIFont.at(16f));
            int labelW = g2.getFontMetrics().stringWidth(t.label);
            int coinMax = rightX - labelW - 24 - (textX + 32);
            double coinP = UIMotion.clamp01((now - hudIntroStart - 120) / 500.0);
            int shownCoin = (int) Math.round(gp.player.coin * UIMotion.easeOutCubic(coinP));
            String coins = String.valueOf(shownCoin);
            g2.setFont(UIFont.fit(g2, coins, Math.max(40, coinMax), 20f, 13f, true));
            UIFont.draw(g2, coins, textX + 32, y + 114 + coinDy, t.text, t.shadow);

            g2.setFont(UIFont.at(16f));
            UIFont.draw(g2, t.label, rightX - labelW, y + 114 + coinDy, t.textDim, t.shadow);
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
                    if (timeStart) {
                        drawTimer();
                    }
                    if (potionUsed) {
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
            if(code == KeyEvent.VK_ESCAPE){
                fade = true;       
                fadeIn = false;
                targetState = 1; //balik sa menu
                return;
            }
            if(code == KeyEvent.VK_A){
                gp.playSE(8);
                commandNum--;
                if(commandNum < 0){
                    commandNum = 5;
                }
            }
            if(code == KeyEvent.VK_D){
                gp.playSE(8);
                commandNum++;
                if(commandNum > 5){
                    commandNum = 0;
                }
            }
            if(code == KeyEvent.VK_LEFT){
                gp.playSE(8);
                commandNum--;
                if(commandNum < 0){
                    commandNum = 5;
                }
            }
            if(code == KeyEvent.VK_RIGHT){
                gp.playSE(8);
                commandNum++;
                if(commandNum > 5){
                    commandNum = 0;
                }
            }
            if(code == KeyEvent.VK_ENTER){
                switch(commandNum){
                    case 0:
                        chosen = "FIGHTER";
                        chooseCharacter("FIGHTER");
                        fade = true;       
                        fadeIn = false;
                        targetState = 2;
                        break;
                    case 1:
                       chosen = "GIRL";
                       chooseCharacter("GIRL");
                       fade = true;       
                       fadeIn = false;
                       targetState = 2;
                       break;
                    case 2:
                        chosen = "SCHOOLGIRL";
                        chooseCharacter("SCHOOLGIRL");
                        fade = true;       
                        fadeIn = false;
                        targetState = 2;
                        break;
                    case 3: 
                        chosen = "BLACKHAIR";
                        chooseCharacter("BLACKHAIR");
                        fade = true;       
                        fadeIn = false;
                        targetState = 2;
                        break;
                    case 4:
                        chosen = "REDHEAD";
                        chooseCharacter("REDHEAD");
                        fade = true;       
                        fadeIn = false;
                        targetState = 2;
                        break;
                    case 5:
                        chosen = "RICHKID";
                        chooseCharacter("RICHKID");
                        fade = true;       
                        fadeIn = false;
                        targetState = 2;
                        break;
                }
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
        Map<String, Integer> defaultInventory = new HashMap<>();
        defaultInventory.put("sword", 1);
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
    public void drawQuestLog() {
        UITheme t = currentTheme;
        int qx = questLogX;
        int qy = Math.max(questLogY, keyHintsBottom + 12);
        int qw = questLogPanelWidth();

        int count = gp.player.activeQuests.size();
        if (count > 0 && questSlotRow >= count) {
            questSlotRow = count - 1;
        }
        int visible = Math.min(3, count);
        int qh = questLogPanelHeight();

        UIChrome.panel(g2, t, qx, qy, qw, qh);

        UIChrome.slot(g2, t, qx + 18, qy + 16, 40, false);
        UIChrome.iconCentered(g2, "scroll", qx + 26, qy + 24, 24);

        g2.setFont(UIFont.bold(24f));
        UIFont.draw(g2, "QUEST LOG", qx + 70, qy + 42, t.text, t.shadow);

        int start = count <= 3 ? 0 : Math.max(0, Math.min(questSlotRow - 1, count - 3));
        String countLabel = count == 0 ? ""
                : count <= 3 ? count + " ACTIVE"
                : (start + 1) + "-" + (start + visible) + " OF " + count;
        if (!countLabel.isEmpty()) {
            g2.setFont(UIFont.at(14f));
            UIFont.draw(g2, countLabel, qx + qw - 20 - g2.getFontMetrics().stringWidth(countLabel),
                    qy + 40, t.textDim, t.shadow);
        }

        UIChrome.divider(g2, t, qx + 18, qy + 62, qw - 36);

        if (count == 0) {
            UIChrome.iconCentered(g2, "scroll", qx + qw / 2 - 24, qy + 92, 48);
            g2.setFont(UIFont.bold(20f));
            UIFont.drawCentered(g2, "No active quests", qx + qw / 2, qy + 184, t.text, t.shadow);
            g2.setFont(UIFont.at(15f));
            UIFont.drawCentered(g2, "Talk to villagers to pick one up.", qx + qw / 2,
                    qy + 212, t.textDim, t.shadow);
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

                g2.setFont(UIFont.at(15f));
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

        if (count > 3) {
            int chevY = qy + qh - 32;
            if (start > 0) {
                UIChrome.iconFlippedY(g2, "arrow_down", qx + qw - 62, chevY, 16);
            }
            if (start + visible < count) {
                UIChrome.iconCentered(g2, "arrow_down", qx + qw - 34, chevY, 16);
            }
        }

        g2.setFont(UIFont.at(14f));
        UIFont.draw(g2, count > 3 ? "[W/S] BROWSE   [Q] CLOSE" : "[Q] CLOSE",
                qx + 18, qy + qh - 16, t.textDim, t.shadow);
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
                gp.eManager.lighting.dayState = gp.eManager.lighting.day;
                gp.eManager.lighting.dayCounter = 0;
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
                if (gp.player.inventory.get(itemIndex) == gp.player.currentWeapon
                        || gp.player.inventory.get(itemIndex) == gp.player.currentShield) {
                    commandNum = 0;
                    subState = 0;
                    gp.gameState = gp.dialoguestate;
                    currentdialogue = "You cannot sell an equipped item!";
                    trade_sell();
                } else {
                    if (gp.player.inventory.get(itemIndex).amount > 1) {
                        gp.player.inventory.get(itemIndex).amount--;
                    } else {
                        gp.player.inventory.remove(itemIndex);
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
            frameHeight= gp.PlayerTileSize * 5;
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
        final int slotYstart = frameY + 20;
        final int slotSize = gp.PlayerTileSize + 3;
        final int slotPx = gp.PlayerTileSize;

        // Empty slots first, so the grid always reads as a grid.
        for (int i = 0; i < 15; i++) {
            int sx = slotXstart + (i % 5) * slotSize;
            int sy = slotYstart + (i / 5) * slotSize;
            UIChrome.slot(g2, t, sx, sy, slotPx, false);
        }

        for (int i = 0; i < entity.inventory.size(); i++) {
            int sx = slotXstart + (i % 5) * slotSize;
            int sy = slotYstart + (i / 5) * slotSize;
            Entity item = entity.inventory.get(i);

            boolean equipped = item == entity.currentWeapon
                    || item == entity.currentShield
                    || item == entity.currentLight;
            if (equipped) {
                g2.setColor(t.accent);
                g2.setStroke(new BasicStroke(3));
                g2.drawRect(sx + 4, sy + 4, slotPx - 8, slotPx - 8);
            }

            if (item.down1 != null) {
                g2.drawImage(item.down1, sx, sy, slotPx, slotPx, null);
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
                    if (textY > frameY + frameHeight - 20) {
                        break;
                    }
                    UIFont.draw(g2, line, textX, textY, t.text, t.shadow);
                    textY += 24;
                }
            }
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

        g2.setFont(UIFont.bold(18f));
        UIFont.draw(g2, "STATUS", frameX + 24, frameY + 36, t.accent, t.shadow);
        UIChrome.divider(g2, t, frameX + 24, frameY + 44, frameWidth - 48);

        int leftLabel = frameX + 24;
        int leftValue = frameX + 210;
        int rightLabel = frameX + 400;
        int rightValue = frameX + 600;
        int rowY = frameY + 88;
        int rowGap = 40;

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
        g2.fillRect(frameX + frameWidth / 2 - 30, frameY + 56, 2, frameHeight - 76);

        // Equipment panel.
        int lowerY = frameY + gp.PlayerTileSize * 5 + 24;
        int lowerW = (frameWidth - gp.PlayerTileSize * 11) - 12;
        drawSubWindow(frameX, lowerY, lowerW, frameHeight);

        g2.setFont(UIFont.bold(18f));
        UIFont.draw(g2, "EQUIPMENT", frameX + 20, lowerY + 36, t.accent, t.shadow);
        UIChrome.divider(g2, t, frameX + 20, lowerY + 44, lowerW - 40);

        UIChrome.iconCentered(g2, "coin", frameX + 20, lowerY + 64, 24);
        g2.setFont(UIFont.bold(22f));
        UIFont.draw(g2, String.valueOf(gp.player.coin), frameX + 52, lowerY + 84, t.text, t.shadow);

        UIChrome.slot(g2, t, frameX + 20, lowerY + 104, 48, false);
        if (gp.player.currentWeapon != null) {
            g2.drawImage(gp.player.currentWeapon.down1, frameX + 20, lowerY + 104, 48, 48, null);
        }
        g2.setFont(UIFont.at(20f));
        UIFont.draw(g2, "Weapon", frameX + 80, lowerY + 134, t.textDim, t.shadow);

        UIChrome.slot(g2, t, frameX + 20, lowerY + 168, 48, false);
        if (gp.player.currentShield != null) {
            g2.drawImage(gp.player.currentShield.down1, frameX + 20, lowerY + 168, 48, 48, null);
        }
        UIFont.draw(g2, "Shield", frameX + 80, lowerY + 198, t.textDim, t.shadow);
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
        String[] keys = {"Q", "C", "ESC"};
        String[] labels = {"Quest Log", "Inventory", "Settings"};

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
            drawBuffPill(t, x, y, "EXP x" + gp.player.expMultiplier + "  " + secondsLeft + "s");
        }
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
            int ph = 480;

            g2.setColor(new Color(0, 0, 0, 90));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
            UIChrome.panel(g2, t, px, py, pw, ph);

            g2.setFont(UIFont.bold(36f));
            UIFont.drawCentered(g2, "CHOOSE YOUR HERO", gp.screenWidth / 2, py + 52, t.text, t.shadow);
            g2.setFont(UIFont.at(14f));
            UIFont.drawCentered(g2, "Six adventurers. One path through Brain Quest.",
                    gp.screenWidth / 2, py + 76, t.textDim, t.shadow);
            UIChrome.divider(g2, t, px + 32, py + 90, pw - 64);

            String[] names = {"Fighter", "Ranger", "Scholar", "Wanderer", "Redhead", "Heir"};
            String[] roles = {"Blade", "Scout", "Sage", "Rogue", "Duelist", "Merchant"};
            BufferedImage[] portraits = {fighterCroped, girlCroped, schoolgirlCroped,
                    blackCroped, redheadCroped, richkidCroped};

            int cardW = 130;
            int cardH = 260;
            int gap = 10;
            int total = names.length * cardW + (names.length - 1) * gap;
            int x0 = px + (pw - total) / 2;
            int y0 = py + 104;

            for (int i = 0; i < names.length; i++) {
                int cx = x0 + i * (cardW + gap);
                boolean selected = commandNum == i;

                UIChrome.slotRect(g2, t, cx, y0, cardW, cardH);
                if (selected) {
                    g2.setColor(t.accent);
                    g2.setStroke(new BasicStroke(3));
                    g2.drawRect(cx + 3, y0 + 3, cardW - 6, cardH - 6);
                }

                BufferedImage img = portraits[i];
                if (img != null) {
                    // Exact 2x nearest-neighbour: full body, no crop, no blur.
                    Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                    g2.drawImage(img, cx + (cardW - 96) / 2, y0 + 16, 96, 96, null);
                    if (oldInterp != null) {
                        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
                    }
                }

                g2.setFont(UIFont.bold(18f));
                UIFont.drawCentered(g2, names[i], cx + cardW / 2, y0 + 170,
                        selected ? t.accentLight : t.text, t.shadow);
                g2.setFont(UIFont.at(12f));
                UIFont.drawCentered(g2, roles[i].toUpperCase(), cx + cardW / 2, y0 + 194,
                        t.textDim, t.shadow);

                if (selected) {
                    UIChrome.iconCentered(g2, "arrow_down", cx + cardW / 2 - 12, y0 + 208, 24);
                }
            }

            String desc = "Use the arrow keys to browse, then press Enter to begin.";
            int[] descIndex = {0, 1, 2, 5, 3, 4};
            int chosenDesc = descIndex[Math.max(0, Math.min(5, commandNum))];
            if (characterDesc != null && characterDesc[chosenDesc] != null) {
                String[] parts = characterDesc[chosenDesc].split("\n");
                if (parts.length > 0 && !parts[0].isBlank()) {
                    desc = parts[0];
                }
            }
            g2.setFont(UIFont.at(14f));
            UIFont.drawCentered(g2, desc, gp.screenWidth / 2, py + 392, t.textDim, t.shadow);

            UIChrome.button(g2, t, px + 32, py + ph - 70, 188, 44, "ESC  Back", false, true);
            UIChrome.button(g2, t, px + pw - 252, py + ph - 70, 220, 44, "ENTER  Choose", false, true);

            if (exit) {
                drawExitDialouge("Are you sure you want to exit the game?");
            }

            g2.setFont(marumonica);
        }
    }
    public void setDesc(){
        characterDesc[0] = "A mysterious cloaked figure with piercing eyes hidden behind a dark hood.\n"
                + "The Shadow Sage is a wandering sorcerer, known for cryptic riddles and \n"
                + "forbidden magic. Though feared by many, their true intentions remain a \n"
                + "mystery. Do they guide heroes toward their destiny, or lead them into\n"
                + "darkness?";
        characterDesc[1] = "A mysterious wanderer draped in a dark hood, she travels in search of\n"
                 + "forgotten knowledge and cryptic riddles. Her intellect and intuition rival\n"
                 + "her combat prowess, making her a formidable force against those who\n"
                 + "stand in her way.";
        characterDesc[2] = "An inquisitive and energetic scholar, she embarks on a journey to uncover\n"
                + "the hidden truths and solve ancient mysteries. With a sharp mind and\n"
                + "unwavering determination, she turns every challenge into a lesson and\n"
                + "every puzzle into an opportunity to grow.";
        characterDesc[3] = "A wandering rogue with a sharp tongue and sharper instincts. Whether \n"
                + "navigating treacherous ruins or outwitting foes in a battle of wits, they \n"
                + "always stay one step ahead. Their past is shrouded in mystery, but their \n"
                + "future is theirs to forge.";
        characterDesc[4] = "Born into wealth but craving adventure, this silver-tongued rogue has \n"
                + "spent more time outsmarting tutors than studying. With a sharp mind \n"
                + "and even sharper instincts, they navigate the world using wit, charm, \n"
                + "and a well-funded arsenal of tricks. While others rely on brute strength, \n"
                + "they prefer clever strategies and well-placed words to get ahead.";
         characterDesc[5] = "A curious and clever student from the peaceful town of Brightvale.\n"
                 + "Always eager to learn, he explores the world with a backpack full of\n"
                 + "books and a head full of questions. Whether it's solving puzzles, helping\n"
                 + "friends, or uncovering hidden facts, Kael faces every challenge with a \n"
                 + "smile and a thirst for knowledge.";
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
        if (chosen == null) {
            return "ADVENTURER";
        }
        return switch (chosen) {
            case "FIGHTER" -> "THE FIGHTER";
            case "GIRL" -> "THE RANGER";
            case "SCHOOLGIRL" -> "THE SCHOLAR";
            case "REDHEAD" -> "THE DUELIST";
            case "RICHKID" -> "THE HEIR";
            case "BLACKHAIR" -> "THE WANDERER";
            default -> "ADVENTURER";
        };
    }

    private String characterDescription() {
        if (characterDesc == null || chosen == null) {
            return "";
        }
        int idx = switch (chosen) {
            case "FIGHTER" -> 0;
            case "GIRL" -> 1;
            case "SCHOOLGIRL" -> 2;
            case "REDHEAD" -> 3;
            case "RICHKID" -> 4;
            case "BLACKHAIR" -> 5;
            default -> -1;
        };
        return idx >= 0 && characterDesc[idx] != null ? characterDesc[idx].replace("\n", " ") : "";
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
