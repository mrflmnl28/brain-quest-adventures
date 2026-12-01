package my2dgame; 
import Data.SaveLoad;
import Sounclass.Sounds;
import entity.Entity;
import entity.Player;
import environment.EnvironmentManager;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import javax.swing.JFrame;
import javax.swing.JPanel;
import tiles.tilemanager;


public class Gamepanel extends JPanel implements Runnable{
    public final int origtileSize = 16; // tiles
    final int scale = 3;
    public final int origPlayerTileSize = 48;
    public int PlayerTileSize = origtileSize * scale; // 48 tiles
    public int maxScreenWidth = 20;
    public int maxScreenHeight = 16;
    public int screenWidth = PlayerTileSize * maxScreenWidth; //  960px
    public int screenHeight = PlayerTileSize * maxScreenHeight; // 768px
    
    //World Constants  
    public final int maxWorldCol = 50;
    public final int maxWorldRow = 50;
    public final int maxMap = 30;
    public int currentMap = 7;
    public String queuedPopup = null;
    public int popupDelay = 0;
    
    public KeyHandler keyH = new KeyHandler(this);
    Thread gameThread;
    
    // Game components
    public tilemanager tileM = new tilemanager(this);
    //public tilemanager tileM = new tilemanager(this);
    public Player player = new Player(this, keyH);
    public assetsetter asetter = new assetsetter(this);
    public CollisionCheck checker = new CollisionCheck(this);
    public Entity obj[][] = new Entity[maxMap][120];
    public EntityGenerator eGenerator = new EntityGenerator(this);
    public world.WorldNodeManager worldNodes = new world.WorldNodeManager(this);
    public world.PlaceableManager placeables = new world.PlaceableManager(this);
    public crafting.CraftingSystem crafting = new crafting.CraftingSystem(this);
    public systems.CalendarWeather calendarWeather = new systems.CalendarWeather();
    public systems.LuckSystem luck = new systems.LuckSystem();
    public systems.ProfessionSystem professions = new systems.ProfessionSystem(this);
    public farming.FarmManager farmManager = new farming.FarmManager(this);
    public ranch.RanchManager ranch = new ranch.RanchManager(this);
    public farming.ShippingSystem shipping = new farming.ShippingSystem();
    public fishing.FishingSystem fishing = new fishing.FishingSystem(this);
    public mining.MineSystem mine = new mining.MineSystem(this);
    public mining.BombSystem bombs = new mining.BombSystem(this);
    public guild.MonsterSlayerGuild guild = new guild.MonsterSlayerGuild(this);
    public mining.BlacksmithSystem blacksmith = new mining.BlacksmithSystem(this);
    public restoration.RestorationSystem restoration = new restoration.RestorationSystem(this);
    public restoration.NoticeboardSystem noticeboard = new restoration.NoticeboardSystem(this);
    public combat.FighterCombatSystem fighterCombat = new combat.FighterCombatSystem(this);
    public combat.RangerCombatSystem rangerCombat = new combat.RangerCombatSystem(this);
    public combat.ScholarCombatSystem scholarCombat = new combat.ScholarCombatSystem(this);
    public combat.WandererCombatSystem wandererCombat = new combat.WandererCombatSystem(this);
    public vfx.LifeSkillVfxManager lifeVfx = new vfx.LifeSkillVfxManager(this);
    public int dayNumber = 1;
    public Entity npc[][] = new Entity[maxMap][10];
    public Entity monster[][] = new Entity[maxMap][500];
    ArrayList<Entity> entitylist = new ArrayList<>();
    public UI ui = new UI(this);
    public EventHandler ehandler = new EventHandler(this);
    public CutSceneManager csManager = new CutSceneManager(this);
    private SnowEffect snowEffect;
    private SandstormEffect sandstormEffect;
    private WindGustEffect windGustEffect;
    public BossDefeatEffect defeatEffect;
    public LeafWindEffect leafeffect;
    public ForestWindEffect forestEffect;
    public EnvironmentManager eManager = new EnvironmentManager(this);
    public boolean fullScreen = false;
    
    config Config  = new config(this);
    
    //for full screen
    int screenWidth2 = screenWidth;
    int screenHeight2 = screenHeight;
    BufferedImage tempScreen; 
    Graphics2D g2;
    private BufferedImage vignette;
    public SaveLoad saveLoad = new SaveLoad(this);
    
    //for intro
    public boolean intro = false;
    
    //sounds
    public Sounds music = new Sounds(false);
    Sounds se = new Sounds(true);
    
    //GAME FPS
    public static boolean DEBUG = Boolean.getBoolean("my2d.debug");
    public static final boolean PROFILE = Boolean.getBoolean("my2d.profile");
    int FPS = 60;
    private long pTiles, pEntities, pEffects, pUi;
    private int pFrames;
    private long lastLoopTime;
    private double accumulatorNanos;
    private volatile boolean running = true;
    private final double[] frameTimes = new double[240];
    private int frameTimeIndex;
    private int frameTimeCount;
    public double lastFrameMs;
    public double avgFrameMs;
    public double p99FrameMs;
    public double maxFrameMs;
    public volatile long frameCount;
    public int lastEntityCount;
    private static final Comparator<Entity> Y_SORT =
            (a, b) -> Double.compare(a.worldy, b.worldy);
    private static final Font DEBUG_FONT = new Font(Font.MONOSPACED, Font.BOLD, 12);
    
    //gamestate
    public int gameState;
    public final int titleState = 0;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int dialoguestate = 3;
    public final int characterState = 4;
    public final int characterCreationState = 5;
    public final int loadState = 6;
    public final int optionState = 7;
    public final int qnaState = 8;
    public final int qnaPauseState = 9;
    public final int transitionState = 10;
    public final int tradeState = 11;
    public final int gameOverState = 12;
    public final int gameOptionState = 13;
    public final int pitQnAState = 14;
    public int boulderState = 15;
    public final int sleepState = 16;
    public final int LeaderBoardState = 17;
    //MODIFIED 5-12-2025(WARREN)
    public final int cutsceneState = 18;
    public final int craftingState = 19;
    public final int chestState = 20;
    public final int fishingState = 21;
    public final int mineState = 22;
    public final int blacksmithState = 23;
    public final int restorationState = 24;
    public final int noticeboardState = 25;
    public final int guildState = 26;
    public final int ranchShopState = 27;
    public final int tackleShopState = 28;
    public final int professionState = 29;
    //MODIFIED 5-12-2025(WARREN)
    public boolean bossBattleOn = false;
     // Transition effects
    public boolean isTransitioning = false;
    private float transitionAlpha = 0f;
    private boolean fadeIn = false;
    private boolean fadeOut = false;
    private int nextState;
    
    // Zoom effects
    public int targetTileSize = PlayerTileSize; 
    public boolean zooming = false;
    private double zoomLerpFactor = 0.0000000000003; 
    private double playerTileX, playerTileY;
       // Smooth camera transition variables
    public boolean movingCameraBackToPlayer = false;
    public double[][][] objTilePos;
    private double[][][] npcTilePos;
    private double[][][] monsterTilePos;
    private double[][][] objSolidAreaPos;
    private double[][][] npcSolidAreaPos;
    private double[][][] monsterSolidAreaPos;
    private double[] playerSolidAreaPos;
    private double originalScale;
     // Camera control (new variables)
    public boolean cameraFollowingPlayer = true;
    public Entity cameraFocusTarget = null;
    
      //AREA
    public int currentArea;
    public int nextArea;
    public final int outside = 50;
    public final int indoor = 51;
    public final int dungeon = 52;
    public final int lobby = 53;
    public int pendingMusic = -1;
    public int musicFadeTimer = 0;
    
    public LocationPopUp locationPopup = new LocationPopUp(this);
    
    public Gamepanel(){
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);
    } 
    public void setupgame(){     
        asetter.setObject();
        asetter.setNpc();
        asetter.setMonster();
        worldNodes.populateDefaults();
        ranch.syncBuildingsToWorld();
        eManager.setup();
        playMusic(0);
        snowEffect = new SnowEffect(this);
        sandstormEffect = new SandstormEffect(this);
        windGustEffect = new WindGustEffect(this);
        leafeffect = new LeafWindEffect(this);
        forestEffect = new ForestWindEffect(this);
        gameState = titleState;
        currentArea = lobby;
        tempScreen = new BufferedImage(screenWidth, screenHeight, BufferedImage.TYPE_INT_ARGB);
        g2 = (Graphics2D)tempScreen.getGraphics();
        
        if(fullScreen == true){
            setFullScreen();
        }
    }
    public void setupZoomArrays() {
        objTilePos = new double[maxMap][obj[1].length][2];
        npcTilePos = new double[maxMap][npc[1].length][2];
        monsterTilePos = new double[maxMap][monster[1].length][2];

        objSolidAreaPos = new double[maxMap][obj[1].length][4];  // x, y, width, height
        npcSolidAreaPos = new double[maxMap][npc[1].length][4];
        monsterSolidAreaPos = new double[maxMap][monster[1].length][4];
        playerSolidAreaPos = new double[4];
        originalScale = scale;

        updateTileAndSolidAreaPositions();
    }
    private void updateTileAndSolidAreaPositions() {
        playerTileX = player.worldx / PlayerTileSize;
        playerTileY = player.worldy / PlayerTileSize;
        
        playerSolidAreaPos[0] = player.solidArea.x / (double)PlayerTileSize;
        playerSolidAreaPos[1] = player.solidArea.y / (double)PlayerTileSize;
        playerSolidAreaPos[2] = player.solidArea.width / (double)PlayerTileSize;
        playerSolidAreaPos[3] = player.solidArea.height / (double)PlayerTileSize;

        for (int map = 0; map < maxMap; map++) {
            for (int i = 0; i < obj[1].length; i++) {
                if (obj[map][i] != null) {
                    objTilePos[map][i][0] = obj[map][i].worldx / PlayerTileSize;
                    objTilePos[map][i][1] = obj[map][i].worldy / PlayerTileSize;
                    
                    objSolidAreaPos[map][i][0] = obj[map][i].solidArea.x / (double)PlayerTileSize;
                    objSolidAreaPos[map][i][1] = obj[map][i].solidArea.y / (double)PlayerTileSize;
                    objSolidAreaPos[map][i][2] = obj[map][i].solidArea.width / (double)PlayerTileSize;
                    objSolidAreaPos[map][i][3] = obj[map][i].solidArea.height / (double)PlayerTileSize;
                }
            }

            for (int i = 0; i < npc[1].length; i++) {
                if (npc[map][i] != null) {
                    npcTilePos[map][i][0] = npc[map][i].worldx / PlayerTileSize;
                    npcTilePos[map][i][1] = npc[map][i].worldy / PlayerTileSize;
                    
                    npcSolidAreaPos[map][i][0] = npc[map][i].solidArea.x / (double)PlayerTileSize;
                    npcSolidAreaPos[map][i][1] = npc[map][i].solidArea.y / (double)PlayerTileSize;
                    npcSolidAreaPos[map][i][2] = npc[map][i].solidArea.width / (double)PlayerTileSize;
                    npcSolidAreaPos[map][i][3] = npc[map][i].solidArea.height / (double)PlayerTileSize;
                }
            }

            for (int i = 0; i < monster[1].length; i++) {
                if (monster[map][i] != null) {
                    monsterTilePos[map][i][0] = monster[map][i].worldx / PlayerTileSize;
                    monsterTilePos[map][i][1] = monster[map][i].worldy / PlayerTileSize;
                    monsterSolidAreaPos[map][i][0] = monster[map][i].solidArea.x / (double)PlayerTileSize;
                    monsterSolidAreaPos[map][i][1] = monster[map][i].solidArea.y / (double)PlayerTileSize;
                    monsterSolidAreaPos[map][i][2] = monster[map][i].solidArea.width / (double)PlayerTileSize;
                    monsterSolidAreaPos[map][i][3] = monster[map][i].solidArea.height / (double)PlayerTileSize;
                }
            }
        }
    }

    public void startZoom(int targetSize) {
        if (targetSize <= 0) return; 

        if (objTilePos == null) {
            setupZoomArrays();
        } else {
            updateTileAndSolidAreaPositions();
        }

        playerTileX = player.worldx / (double)PlayerTileSize;
        playerTileY = player.worldy / (double)PlayerTileSize;

        targetTileSize = targetSize;
        zooming = true;
    }

    public void updateZoom() {
        if (zooming) {
            int sizeDifference = targetTileSize - PlayerTileSize;

            if (Math.abs(sizeDifference) <= 1) {
                PlayerTileSize = targetTileSize;
                applyTileAndSolidAreaPositions();
                zooming = false;
                return;
            }

            int increment = (int)(sizeDifference * zoomLerpFactor);

            if (increment == 0) {
                increment = sizeDifference > 0 ? 1 : -1;
            }

            PlayerTileSize += increment;
            applyTileAndSolidAreaPositions();
            player.adjustCameraForMapBoundaries();
        }
    }

    private void applyTileAndSolidAreaPositions() {
        player.worldx = playerTileX * PlayerTileSize;
        player.worldy = playerTileY * PlayerTileSize;

        player.solidArea.x = (int)(playerSolidAreaPos[0] * PlayerTileSize);
        player.solidArea.y = (int)(playerSolidAreaPos[1] * PlayerTileSize);
        player.solidArea.width = (int)(playerSolidAreaPos[2] * PlayerTileSize);
        player.solidArea.height = (int)(playerSolidAreaPos[3] * PlayerTileSize);
        
        player.solidAreaDefaultX = player.solidArea.x;
        player.solidAreaDefaultY = player.solidArea.y;

        for (int map = 0; map < maxMap; map++) {
            for (int i = 0; i < obj[1].length; i++) {
                if (obj[map][i] != null) {
                    obj[map][i].worldx = objTilePos[map][i][0] * PlayerTileSize;
                    obj[map][i].worldy = objTilePos[map][i][1] * PlayerTileSize;
                    
                    obj[map][i].solidArea.x = (int)(objSolidAreaPos[map][i][0] * PlayerTileSize);
                    obj[map][i].solidArea.y = (int)(objSolidAreaPos[map][i][1] * PlayerTileSize);
                    obj[map][i].solidArea.width = (int)(objSolidAreaPos[map][i][2] * PlayerTileSize);
                    obj[map][i].solidArea.height = (int)(objSolidAreaPos[map][i][3] * PlayerTileSize);
                    
                    obj[map][i].solidAreaDefaultX = obj[map][i].solidArea.x;
                    obj[map][i].solidAreaDefaultY = obj[map][i].solidArea.y;
                }
            }

            for (int i = 0; i < npc[1].length; i++) {
                if (npc[map][i] != null) {

                    npc[map][i].worldx = npcTilePos[map][i][0] * PlayerTileSize;
                    npc[map][i].worldy = npcTilePos[map][i][1] * PlayerTileSize;
                    
                    npc[map][i].solidArea.x = (int)(npcSolidAreaPos[map][i][0] * PlayerTileSize);
                    npc[map][i].solidArea.y = (int)(npcSolidAreaPos[map][i][1] * PlayerTileSize);
                    npc[map][i].solidArea.width = (int)(npcSolidAreaPos[map][i][2] * PlayerTileSize);
                    npc[map][i].solidArea.height = (int)(npcSolidAreaPos[map][i][3] * PlayerTileSize);
                    
                    npc[map][i].solidAreaDefaultX = npc[map][i].solidArea.x;
                    npc[map][i].solidAreaDefaultY = npc[map][i].solidArea.y;
                }
            }

            for (int i = 0; i < monster[1].length; i++) {
                if (monster[map][i] != null) {
                    monster[map][i].worldx = monsterTilePos[map][i][0] * PlayerTileSize;
                    monster[map][i].worldy = monsterTilePos[map][i][1] * PlayerTileSize;
                    
                    monster[map][i].solidArea.x = (int)(monsterSolidAreaPos[map][i][0] * PlayerTileSize);
                    monster[map][i].solidArea.y = (int)(monsterSolidAreaPos[map][i][1] * PlayerTileSize);
                    monster[map][i].solidArea.width = (int)(monsterSolidAreaPos[map][i][2] * PlayerTileSize);
                    monster[map][i].solidArea.height = (int)(monsterSolidAreaPos[map][i][3] * PlayerTileSize);
                    
                    monster[map][i].solidAreaDefaultX = monster[map][i].solidArea.x;
                    monster[map][i].solidAreaDefaultY = monster[map][i].solidArea.y;
                }
            }
        }
        
        player.adjustCameraForMapBoundaries();
    }
    
    public void startGameThread(){
        gameThread = new Thread(this);
        gameThread.setPriority(Thread.MAX_PRIORITY);
        gameThread.start();
    }
    
    @Override
    public void run() {
        final double nsPerUpdate = 1_000_000_000.0 / FPS;
        lastLoopTime = System.nanoTime();
        accumulatorNanos = 0;

        while (running && gameThread != null) {
            try {
                long frameStart = System.nanoTime();
                long elapsed = frameStart - lastLoopTime;
                lastLoopTime = frameStart;

                // After a long pause (map load, debugger, window drag) do not try to
                // simulate the entire gap at once.
                if (elapsed > 250_000_000L) {
                    elapsed = 250_000_000L;
                }
                accumulatorNanos += elapsed;

                int updates = 0;
                while (accumulatorNanos >= nsPerUpdate && updates < 5) {
                    update();
                    accumulatorNanos -= nsPerUpdate;
                    updates++;
                }

                drawToTempScreen();
                drawToScreen();
                recordFrame(System.nanoTime() - frameStart);

                // Target one frame per tick. Windows sleep granularity is coarse
                // (a 4 ms sleep can take 8 ms), so sleep most of the gap and spin
                // for the last millisecond to actually hold 60 Hz.
                long deadline = frameStart + (long) nsPerUpdate;
                long remaining = deadline - System.nanoTime();
                if (remaining > 2_000_000L) {
                    try {
                        Thread.sleep((remaining - 1_000_000L) / 1_000_000L);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                while (System.nanoTime() < deadline) {
                    Thread.onSpinWait();
                }
            } catch (Throwable error) {
                running = false;
                gameThread = null;
                CrashLog.report("Game loop", error);
                javax.swing.SwingUtilities.invokeLater(() -> javax.swing.JOptionPane.showMessageDialog(
                        this,
                        "The game hit an unexpected error.\n"
                                + "A report was saved to logs/last-crash.log.\n\n"
                                + error.getClass().getSimpleName() + ": " + error.getMessage(),
                        "Brain Quest Adventures",
                        javax.swing.JOptionPane.ERROR_MESSAGE));
                break;
            }
        }
    }

    private void recordFrame(long drawNanos) {
        frameCount++;
        lastFrameMs = drawNanos / 1_000_000.0;
        frameTimes[frameTimeIndex] = lastFrameMs;
        frameTimeIndex = (frameTimeIndex + 1) % frameTimes.length;
        if (frameTimeCount < frameTimes.length) {
            frameTimeCount++;
        }

        // Recompute the statistics a couple of times per second, never per frame.
        if ((frameTimeIndex & 31) == 0) {
            double sum = 0;
            maxFrameMs = 0;
            for (int i = 0; i < frameTimeCount; i++) {
                double v = frameTimes[i];
                sum += v;
                if (v > maxFrameMs) {
                    maxFrameMs = v;
                }
            }
            avgFrameMs = sum / Math.max(1, frameTimeCount);
            double[] copy = java.util.Arrays.copyOf(frameTimes, frameTimeCount);
            java.util.Arrays.sort(copy);
            int p99Index = (int) Math.ceil(copy.length * 0.99) - 1;
            if (p99Index < 0) {
                p99Index = 0;
            }
            if (p99Index >= copy.length) {
                p99Index = copy.length - 1;
            }
            p99FrameMs = copy.length == 0 ? 0 : copy[p99Index];
        }
    }

    public void resetTiming() {
        lastLoopTime = System.nanoTime();
        accumulatorNanos = 0;
    }

    /** Drops the rolling frame-time window (used after loading/warm-up). */
    public void resetStats() {
        frameTimeIndex = 0;
        frameTimeCount = 0;
        avgFrameMs = 0;
        p99FrameMs = 0;
        maxFrameMs = 0;
        lastFrameMs = 0;
    }

    public void stopGame() {
        running = false;
        gameThread = null;
    }
    public void resetGame(boolean restart){
        PlayerLocation location = ui.loadPlayerLocation(player.userid); 
        if (location != null) {
            saveLoad.loadFromDatabase(player.userid);
            player.worldx = location.posX * PlayerTileSize;
            player.worldy = location.posY * PlayerTileSize;
            player.direction = location.direction;
            currentMap = location.mapId;
            eManager.lighting.dayCounter = location.dayCounter;
            eManager.lighting.recalculateDayStateFromCounter();
            playMusic(1);
        } 
        asetter.setNpc();
        player.restoreLife();
        asetter.setMonster();
        ui.CorrectAnswer = 0;
        ui.monsterDefeatedCounter = 0;
        ui.timeStart = false; 
        ui.timingActive = false;
        if(restart == true){
            dayNumber = 1;
            calendarWeather.reset();
            luck.reset();
            professions.reset();
            farmManager.clear();
            ranch.reset();
            placeables.clear();
            shipping.reset();
            fishing.cancel();
            mine.reset();
            bombs.clearAll();
            guild.reset();
            restoration.reset();
            noticeboard.reset();
            fighterCombat.reset();
            rangerCombat.reset();
            scholarCombat.reset();
            wandererCombat.reset();
            lifeVfx.clearAll();
            player.setDefaultValues();
            asetter.setObject();
            worldNodes.populateDefaults();
        }    
    }

    /**
     * Advances to the next morning (triggered by sleeping in a tent or passing out from exhaustion).
     * Settles Shipping Bin overnight payout, advances Season/Weather, grows watered crops & trees,
     * respawns daily forage/dig spots, restores HP & Stamina, and announces skill level-ups.
     */
    public void advanceDay(boolean passedOut) {
        int completedDay = dayNumber;
        farming.ShippingSystem.DaySummary summary = shipping.settleOvernight(completedDay);
        if (summary.totalGold > 0) {
            player.coin += summary.totalGold;
            player.fieldJournal.recordGoldShipped(summary.totalGold);
            ui.addMessage("Shipping Payout: +" + summary.totalGold + "g (" + summary.itemsShipped + " items)",
                    new Color(255, 224, 96));
        }

        dayNumber++;
        calendarWeather.advanceOneDay();
        luck.rollForDay(calendarWeather.year, calendarWeather.season, calendarWeather.dayOfSeason, dayNumber);
        if (eManager != null && eManager.lighting != null) {
            eManager.lighting.dayCounter = 0;
            eManager.lighting.recalculateDayStateFromCounter();
        }
        if (passedOut) {
            player.stamina = Math.max(1, player.maxStamina / 2);
            player.life = Math.max(player.life, Math.max(1, player.maxLife / 2));
            player.exhausted = true;
            player.passOutCount++;
            ui.addMessage(calendarWeather.getHudLabel() + " — Passed out! Woke at half energy.", new Color(255, 168, 92));
        } else {
            player.stamina = player.maxStamina;
            player.life = player.maxLife;
            player.exhausted = false;
            ui.addMessage(calendarWeather.getHudLabel() + (calendarWeather.isRainy() ? " — Rain auto-watered crops!" : " — Rested!"),
                    calendarWeather.isRainy() ? new Color(128, 212, 255) : new Color(165, 250, 165));
        }
        farmManager.onNewDay(calendarWeather.season, calendarWeather.isRainy(), dayNumber);
        ranch.onNewDay(calendarWeather.season, calendarWeather.isRainy());
        placeables.onNewDay();
        worldNodes.onNewDay();
        for (String lvMsg : player.skills.consumePendingLevelUps()) {
            ui.addMessage("SKILL UP! " + lvMsg, new Color(255, 224, 96));
        }
        professions.checkAndGrantMilestones(player);
        if (professions.hasPendingChoice(player)) {
            ui.addMessage("New Profession unlocked! Open Journal [Q] -> SKILLS -> [P] to choose!",
                    new Color(228, 168, 255));
        }
    } 
    public void startTransition(int targetState) {
        isTransitioning = true;
        fadeOut = true;
        nextState = targetState;
        transitionAlpha = 0f;
    }
    public void drawToScreen(){
        Graphics g = getGraphics();
        if (g == null) {
            return;
        }
        try {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2d.drawImage(tempScreen, 0, 0, screenWidth2, screenHeight2, null);
        } finally {
            g.dispose();
        }
    }

    /** Renders the current state and returns a copy (headless tools, screenshots). */
    public BufferedImage captureFrame() {
        drawToTempScreen();
        BufferedImage copy = new BufferedImage(
                tempScreen.getWidth(), tempScreen.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = copy.createGraphics();
        g.drawImage(tempScreen, 0, 0, null);
        g.dispose();
        return copy;
    }
    public void update(){  
         //updateZoom();
          //(modified by warren)
        if (snowEffect != null) {
            snowEffect.update();
        }
        if (sandstormEffect != null) {
            sandstormEffect.update();
        }
        if (windGustEffect != null) {
            windGustEffect.update();
        }
        if (leafeffect != null) {
            leafeffect.update();
        }
        if (forestEffect != null) {
            forestEffect.update();
        }
        if(popupDelay > 0){
            popupDelay--;

            if(popupDelay == 0 && queuedPopup != null){
                locationPopup.show(queuedPopup);
                queuedPopup = null; // clear it so it doesn’t show again
            }
        }
        if(gameState == playState){
           
           //player 
            player.update();
            fighterCombat.update(false);
            rangerCombat.update(false);
            scholarCombat.update(false);
            wandererCombat.update(false);
            bombs.update(false);
            lifeVfx.update(false);
             // Update NPCs
            for (int i = 0; i < npc[1].length; i++) {
                if (npc[currentMap][i] != null) {
                    npc[currentMap][i].update();
                }
            } 
            
            // Update monsters
            for (int i = 0; i < monster[1].length; i++) {
                if (monster[currentMap][i] != null) {
                    if (monster[currentMap][i].alive == true && monster[currentMap][i].dying == false) {
                        if (monster[currentMap][i].markTicks > 0) monster[currentMap][i].markTicks--;
                        if (monster[currentMap][i].slowTicks > 0) monster[currentMap][i].slowTicks--;
                        if (monster[currentMap][i].freezeTicks > 0) monster[currentMap][i].freezeTicks--;
                        if (monster[currentMap][i].resonanceTicks > 0) monster[currentMap][i].resonanceTicks--;
                        monster[currentMap][i].update();
                    } else if (monster[currentMap][i].alive == true && monster[currentMap][i].dying == true) {
                        monster[currentMap][i].updateDying();
                    }
                    if (monster[currentMap][i].alive == false) {
                        monster[currentMap][i] = null;
                    }
                }
            } 
            
             for (int i = 0; i < obj[currentMap].length; i++) {
                if (obj[currentMap][i] != null && obj[currentMap][i] instanceof objectclass.objBoulder) {
                    objectclass.objBoulder boulder = (objectclass.objBoulder) obj[currentMap][i];
                    boulder.update();

                    if (!boulder.isBeingPushed && ui.currentQnABoulder == boulder) {
                        if (gameState == playState) {
                            ui.currentQuestion = null;
                            ui.currentChoices = null;
                            ui.currentQnABoulder = null;
                        }
                    }
                }
            }
            // Update interactive Stardew-style world nodes (trees, clumps, dig spots), farms & placed machines
            worldNodes.updateCurrentMap();
            farmManager.update();
            ranch.update();
            placeables.updateAll();
            if (shipping.summaryDisplayTicks > 0) {
                shipping.summaryDisplayTicks--;
            }
            if (fishing.catchBannerTicks > 0) {
                fishing.catchBannerTicks--;
            }

            //eManager
            eManager.update();
        }
        else if (gameState == fishingState) {
            fishing.update();
            lifeVfx.update(false);
            placeables.updateAll();
            player.updateBuffEffects();
        }
        else if (gameState == mineState) {
            mine.update();
            fighterCombat.update(true);
            rangerCombat.update(true);
            scholarCombat.update(true);
            wandererCombat.update(true);
            bombs.update(true);
            lifeVfx.update(true);
            placeables.updateAll();
            player.updateBuffEffects();
        }
       
        else if (gameState == qnaPauseState || gameState == qnaState) {
            
            player.update();
            //MODIFIED 5-10-2025(WARREN)
            if (ui.currentQnAMonster != null && ui.currentQnAMonster.attacking) {
                ui.currentQnAMonster.update();
            }
        }
        if(musicFadeTimer > 0){
            musicFadeTimer--;
            if(musicFadeTimer == 0 && pendingMusic >= 0){
                playMusic(pendingMusic);
                pendingMusic = -1;
                musicFadeTimer = 0;
            }
        }
        //Modified part 2 trap with effect under the players feet
        if(gameState == pitQnAState){
            ui.updatePitCircle();
        } 
        if (ui.isTransitioning) {
            ui.updateTransition();
        }
        if (defeatEffect != null && defeatEffect.isActive()) {
            defeatEffect.update();
        }
        locationPopup.update();
        if (ui.fade) {
            if (ui.alpha < 1.0f) {
                ui.alpha += ui.fadeSpeed;
                if (ui.alpha >= 1.0f) {
                    ui.alpha = 1.0f;
                    switch (ui.targetState) {
                        case 0:
                            gameState = titleState;
                            ui.titleScreenState = 1; // choose character
                            break;
                        case 1:
                            gameState = titleState;
                            ui.titleScreenState = 0; //titlemenu
                            break;
                        case 2:
                            gameState = characterCreationState; //titlemenu
                            break;
                        case 3:
                            gameState = loadState; //titlemenu
                            break;
                        case 4:
                             if (ui.needToResetGame) {
                                resetGame(false);
                                ui.needToResetGame = false;
                            }
                            gameState = playState; //titlemenu
                            break;
                        case 5:
                            gameState = characterCreationState;
                            ui.CreationState = 5;
                            break;
                        case 6:
                            gameState = optionState;
                            break;
                     
                    }
                    ui.targetState = -1;
                    ui.fade = false;
                    ui.fadeIn = true;
                }
            }
        } else if (ui.fadeIn) {
            if (ui.alpha > 0.0f) {
                ui.alpha -= ui.fadeSpeed;
                if (ui.alpha <= 0.0f) {
                    ui.alpha = 0.0f;
                    ui.fadeIn = false;
                    resetTiming();
                }
            }
        }
       
      
    } 
    public void setFullScreen(){
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice gd = ge.getDefaultScreenDevice();
        gd.setFullScreenWindow(My2dGame.window);
        
        screenWidth2 = My2dGame.window.getWidth();
        screenHeight2 = My2dGame.window.getHeight();
        
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        double width = screenSize.getWidth();
        double height = screenSize.getHeight();
        My2dGame.window.setExtendedState(JFrame.MAXIMIZED_BOTH);
        screenWidth2 = (int) width;
        screenHeight2 = (int) height;
        //offset factor to be used by mouse listener or mouse motion listener if you are using cursor in your game. Multiply your e.getX()e.getY() by this.
        //fullScreenOffsetFactor = (float) screenWidth / (float) screenWidth2;
    }
    
    /**
     * Soft corner falloff. Cached once per resolution; it is a single blit and
     * gives the flat tile field some depth without touching the art.
     */
    private void drawVignette(Graphics2D g2) {
        if (vignette == null || vignette.getWidth() != screenWidth
                || vignette.getHeight() != screenHeight) {
            vignette = new BufferedImage(screenWidth, screenHeight, BufferedImage.TYPE_INT_ARGB_PRE);
            Graphics2D vg = vignette.createGraphics();
            float radius = Math.max(screenWidth, screenHeight) * 0.72f;
            RadialGradientPaint paint = new RadialGradientPaint(
                    screenWidth / 2.0f, screenHeight / 2.0f, radius,
                    new float[]{0.55f, 1.0f},
                    new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 70)});
            vg.setPaint(paint);
            vg.fillRect(0, 0, screenWidth, screenHeight);
            vg.dispose();
        }
        g2.drawImage(vignette, 0, 0, null);
    }

    private void drawRainWeather(Graphics2D g2) {
        g2.setColor(new Color(148, 206, 255, 110));
        int offset = (int) ((frameCount * 11) % 64);
        for (int i = 0; i < 65; i++) {
            int rx = (i * 97 + offset * 3) % screenWidth;
            int ry = (i * 53 + offset * 7) % screenHeight;
            g2.drawLine(rx, ry, rx - 4, ry + 14);
        }
    }

    public void drawToTempScreen(){ 
        long profileStart = PROFILE ? System.nanoTime() : 0;
        // Nearest-neighbour keeps 48px pixel art crisp when the backbuffer is
        // scaled to a window or full-screen display.
        g2.setComposite(AlphaComposite.SrcOver);
        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // Clear the screen first to prevent artifacting
        g2.setColor(Color.BLACK); // or any other background color
        g2.fillRect(0, 0, tempScreen.getWidth(), tempScreen.getHeight());
            
            // tile screen
        if(gameState == titleState){
            ui.draw(g2);
        }else{  
            //tiles
            tileM.draw(g2);
            worldNodes.drawPierSeaOverlay(g2);
            farmManager.drawCurrentMap(g2);
            long afterTiles = PROFILE ? System.nanoTime() : 0;
            if (ui.isDamagePitQnA) {
                ui.drawDamagePitEffect(g2);
            }
            if (player != null) {
                entitylist.add(player);
            }
            
            for (int i = 0; i < npc[1].length; i++) {
                if (npc[currentMap][i] != null) {
                    entitylist.add(npc[currentMap][i]);
                }
            }
            
            for (int i = 0; i < obj[1].length; i++) {
                if (obj[currentMap][i] != null) {
                    entitylist.add(obj[currentMap][i]);
                }
            }
            
            for (int i = 0; i < monster[1].length; i++) {
                if (monster[currentMap][i] != null) {
                    entitylist.add(monster[currentMap][i]);
                }
            }

            worldNodes.collectDrawableEntities(currentMap, entitylist);
            placeables.collectDrawableEntities(currentMap, entitylist);
            ranch.collectDrawableEntities(currentMap, entitylist);
            
            //sorting
            entitylist.sort(Y_SORT);
            lastEntityCount = entitylist.size();

            // Under-entity combat & life-skill VFX
            fighterCombat.vfx.drawOverworldLayer(g2, true);
            rangerCombat.drawOverworldLayer(g2, true);
            scholarCombat.drawOverworldLayer(g2, true);
            wandererCombat.drawOverworldLayer(g2, true);
            bombs.drawOverworldLayer(g2, true);
            lifeVfx.drawOverworldLayer(g2, true);

            // draw entities
            for(int i = 0; i < entitylist.size(); i++){
                entitylist.get(i).draw(g2);
            }
            // Over-entity combat & life-skill VFX
            rangerCombat.drawOverworldLayer(g2, false);
            scholarCombat.drawOverworldLayer(g2, false);
            wandererCombat.drawOverworldLayer(g2, false);
            fighterCombat.vfx.drawOverworldLayer(g2, false);
            bombs.drawOverworldLayer(g2, false);
            lifeVfx.drawOverworldLayer(g2, false);
            long afterEntities = PROFILE ? System.nanoTime() : 0;
            
            entitylist.clear(); 
           
            locationPopup.draw(g2);
             //modified by warren
            if (snowEffect != null) {
                snowEffect.draw(g2);
            }
            if (sandstormEffect != null) {
                sandstormEffect.draw(g2);
            }
            if (windGustEffect != null) {
                windGustEffect.draw(g2);
            }
            if (leafeffect != null) {
                leafeffect.draw(g2);
            }
            if (forestEffect != null) {
                forestEffect.draw(g2);
            }
            if (defeatEffect != null) {
                defeatEffect.draw(g2, screenWidth, screenHeight);
            }
            if (calendarWeather.isRainy() && (currentArea == outside || currentArea == lobby)) {
                drawRainWeather(g2);
            }
           
            if (DEBUG) {
                ehandler.drawEventRects(g2);
            }
            eManager.draw(g2);
            csManager.draw(g2);
            drawVignette(g2);
            long afterEffects = PROFILE ? System.nanoTime() : 0;

            //ui keys
            ui.draw(g2);

            if (PROFILE) {
                long afterUi = System.nanoTime();
                pTiles += afterTiles - profileStart;
                pEntities += afterEntities - afterTiles;
                pEffects += afterEffects - afterEntities;
                pUi += afterUi - afterEffects;
                if (++pFrames >= 120) {
                    double toMs = 1e-6 / pFrames;
                    double tilesMs = pTiles * toMs;
                    double entitiesMs = pEntities * toMs;
                    double effectsMs = pEffects * toMs;
                    double uiMs = pUi * toMs;
                    System.out.printf(
                            "[profile] %.2f ms/frame  tiles %.2f | entities %.2f | effects %.2f | ui %.2f%n",
                            tilesMs + entitiesMs + effectsMs + uiMs,
                            tilesMs, entitiesMs, effectsMs, uiMs);
                    pTiles = pEntities = pEffects = pUi = 0;
                    pFrames = 0;
                }
            }
        }

        if (DEBUG) {
            drawDebugOverlay();
        }
    }

    private void drawDebugOverlay() {
        Runtime rt = Runtime.getRuntime();
        long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        double fps = avgFrameMs > 0.001 ? 1000.0 / avgFrameMs : 0;

        int x = 12;
        int y = screenHeight - 82;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.68f));
        g2.setColor(Color.BLACK);
        g2.fillRoundRect(x - 6, y - 15, 400, 72, 10, 10);
        g2.setComposite(AlphaComposite.SrcOver);

        g2.setFont(DEBUG_FONT);
        g2.setColor(new Color(120, 255, 120));
        g2.drawString(String.format(
                "work FPS %5.1f | avg %5.2f ms | p99 %5.2f | max %5.2f",
                fps, avgFrameMs, p99FrameMs, maxFrameMs), x, y);
        g2.drawString(String.format(
                "tiles %d drawn / %d ids | atlas %d page(s) | sprites %d in %d page(s)",
                tileM.lastDrawnTiles, tileM.registeredTileCount, tileM.atlasPageCount,
                SpriteAtlas.getSpriteCount(), SpriteAtlas.getPageCount()), x, y + 18);
        g2.drawString(String.format(
                "entities %d | heap %d MB | map %d",
                lastEntityCount, usedMb, currentMap), x, y + 36);
        g2.setColor(Color.WHITE);
    }   
    //playing music
    public void playMusic(int i){
        music.stop();
        music.setFile(i);
        music.loop();
    }
    
    //stopping the music
    public void stopMusic(){
        music.fadeOutAndStop(2000);
    }
    
    //sound effect (guard against accidentally playing full-length BGM tracks on the SE channel)
    public void playSE(int i){
        int slot = Sounds.isMusicSlot(i) ? Sounds.SFX_HIT_SWING : i;
        se.setFile(slot);
        se.play();
    }
    //MODIFIED 5-10-2025(WARREN)
    public void changeArea(){
        if(nextArea != currentArea){
            if(nextArea == outside){
                //playMusic(0);
            }
            if(nextArea == indoor){
                //playMusic(0);
            }
            if(nextArea == dungeon){
                //playMusic(0);
            }
        }

        if (currentArea == dungeon || currentArea == outside && nextArea == lobby) {
            asetter.setMonster();
        }
        
        currentArea = nextArea;
    }
    //MODIFIED 5-12-2025(WARREN)
    public void removeTempEntity(){
        for(int mapNum = 0;mapNum < maxMap; mapNum++){
            for(int i = 0; i < obj[1].length; i++){
                if(obj[mapNum][i] != null && obj[mapNum][i].temp == true){
                    obj[mapNum][i] = null;
                }
            }
        }     
    }
}
