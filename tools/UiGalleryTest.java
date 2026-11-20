import entity.Quest;
import my2dgame.Gamepanel;
import ui.UIMotion;

import javax.imageio.ImageIO;
import java.io.File;

/** Renders every key UI screen for each biome theme to PNGs. */
public class UiGalleryTest {
    private static Gamepanel gp;
    private static String outDir;
    private static long clock = 1_700_100_000_000L;

    public static void main(String[] args) throws Exception {
        outDir = args.length > 0 ? args[0] : "tools/ui-gallery";
        new File(outDir).mkdirs();

        gp = new Gamepanel();
        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.ui.setAvatar("FIGHTER");
        gp.ui.userName = "Adventurer";
        gp.setupgame();

        // HUD entrance: capture one mid-pop frame, then settle for the gallery.
        gp.currentMap = 6;
        gp.gameState = gp.playState;
        gp.player.worldx = 28 * gp.PlayerTileSize;
        gp.player.worldy = 30 * gp.PlayerTileSize;
        gp.player.adjustCameraForMapBoundaries();
        // Freeze the clock so the second captureFrame draw cannot skip the pop.
        UIMotion.setTimeOverride(clock);
        gp.ui.replayHudIntro(clock - 160);
        gp.drawToTempScreen();
        save("hud-intro.png");
        UIMotion.clearTimeOverride();
        gp.ui.settleHudIntro(System.currentTimeMillis());

        int[] maps = {0, 6, 7, 8, 9, 10, 14, 1};
        String[] names = {"town", "forest", "winter", "cave", "cliff", "desert", "void", "timber"};

        for (int i = 0; i < maps.length; i++) {
            gp.currentMap = maps[i];
            gp.gameState = gp.playState;
            gp.player.worldx = 28 * gp.PlayerTileSize;
            gp.player.worldy = 30 * gp.PlayerTileSize;
            gp.player.adjustCameraForMapBoundaries();
            gp.ui.settleHudIntro(System.currentTimeMillis());
            gp.drawToTempScreen();
            gp.drawToTempScreen();
            save("hud-" + names[i] + ".png");
        }

        gp.ui.currentdialogue = "The forest remembers every step you take. Choose your answers carefully, traveller, and the old roots will open the way.";
        gp.ui.fullDialogueText = gp.ui.currentdialogue;
        gp.ui.currentAnimatedText = new StringBuilder(gp.ui.currentdialogue);
        gp.ui.isDialogueAnimating = false;
        gp.ui.dialogueFinished = true;
        for (int map : new int[]{6, 7, 10, 14}) {
            gp.currentMap = map;
            gp.gameState = gp.dialoguestate;
            gp.drawToTempScreen();
            save("dialogue-" + themeName(map) + ".png");
        }

        for (int map : new int[]{6, 7, 10, 14}) {
            gp.currentMap = map;
            gp.gameState = gp.qnaState;
            gp.ui.currentQuestion = "Which layer of the forest floor slowly turns dead leaves into rich soil?";
            gp.ui.currentChoices = new String[]{
                    "The canopy layer", "The decomposer layer", "The river bank"};
            gp.ui.selectedAnswerIndex = 1;
            gp.ui.correctAnswerIndex = 1;
            gp.drawToTempScreen();
            save("quiz-" + themeName(map) + ".png");
        }

        // Title menu and hero select. Freeze the clock and run the entrance
        // long enough for the menu to settle before capturing.
        gp.currentMap = 6;
        UIMotion.setTimeOverride(clock);
        // Bounce through another state so the title intro replays.
        gp.gameState = gp.optionState;
        gp.drawToTempScreen();
        gp.gameState = gp.titleState;
        gp.ui.titleScreenState = 0;
        gp.ui.commandNum = 0;
        settle(6);
        shot("screen-title-intro.png");
        settle(120);
        shot("screen-title.png");

        gp.ui.commandNum = 3;
        settle(4);
        shot("screen-title-slide.png");
        settle(10);
        shot("screen-title-selected.png");
        gp.ui.commandNum = 0;
        settle(12);

        // Press sink: the selected row dips while Enter is held.
        gp.keyH.enterPressed = true;
        shot("screen-title-pressed.png");
        gp.keyH.enterPressed = false;

        gp.ui.titleScreenState = 1;
        gp.ui.commandNum = 2;
        settle(8);
        shot("screen-charselect.png");

        // Pre-game menus must stay brown even when the last map is winter.
        gp.currentMap = 7;
        shot("screen-charselect-winter.png");
        gp.currentMap = 6;

        // Character creation steps.
        gp.ui.chosen = "SCHOOLGIRL";
        gp.ui.setAvatar("SCHOOLGIRL");
        gp.keyH.typedText.setLength(0);
        gp.keyH.typedText.append("KAEL");
        gp.gameState = gp.characterCreationState;
        gp.ui.CreationState = 5;
        gp.drawToTempScreen();
        save("screen-name.png");

        gp.ui.savedText = "KAEL";
        gp.keyH.passtypedText.setLength(0);
        gp.keyH.passtypedText.append("quest");
        gp.ui.CreationState = 6;
        gp.drawToTempScreen();
        save("screen-password.png");

        // Settings screens.
        gp.gameState = gp.optionState;
        gp.ui.subState = 0;
        gp.ui.optionNum = 1;
        settle(34);
        shot("screen-options.png");

        // Settings must stay on the TOWN palette even when the last map was winter.
        gp.currentMap = 7;
        shot("screen-options-winter.png");

        gp.currentMap = 6;
        gp.fullScreen = true;
        shot("screen-options-on.png");
        gp.fullScreen = false;

        // Freshly moved selection: outline and underline are mid-draw.
        gp.ui.optionNum = 2;
        settle(4);
        shot("screen-options-select.png");
        gp.ui.optionNum = 1;

        gp.ui.subState = 2;
        settle(30);
        shot("screen-controls.png");

        gp.ui.subState = 1;
        gp.ui.optionNum = 0;
        settle(20);
        shot("screen-display.png");

        gp.gameState = gp.gameOptionState;
        gp.ui.subState = 0;
        gp.ui.optionNum = 1;
        settle(34);
        shot("screen-gameoptions.png");

        gp.currentMap = 7;
        shot("screen-gameoptions-winter.png");
        gp.currentMap = 6;

        // Mid-entrance frame: faded, lifted panel and row cascade.
        gp.gameState = gp.optionState;
        gp.ui.subState = 0;
        gp.ui.optionNum = 1;
        settle(5);
        shot("screen-options-enter.png");

        // Login screen: pre-game, so it must stay brown even with a winter map last.
        gp.currentMap = 7;
        gp.gameState = gp.loadState;
        gp.ui.LoadState = 6;
        gp.keyH.logtypedText.setLength(0);
        gp.keyH.logtypedText.append("KAEL");
        gp.keyH.logpasstypedText.setLength(0);
        gp.keyH.logpasstypedText.append("quest");
        gp.ui.afteruser = true;
        gp.drawToTempScreen();
        save("screen-login.png");

        // Leaderboard may need a database connection; never abort the gallery.
        try {
            gp.gameState = gp.LeaderBoardState;
            gp.ui.commandNum = 0;
            gp.drawToTempScreen();
            save("screen-leaderboard.png");
        } catch (Throwable ex) {
            System.out.println("leaderboard skipped: " + ex);
        }

        // Trade screens.
        gp.currentMap = 1;
        gp.gameState = gp.tradeState;
        gp.ui.npc = gp.player;
        gp.ui.commandNum = 0;
        gp.ui.subState = 0;
        gp.ui.currentdialogue = "Fine wares for a sharp mind. Take a look.";
        gp.ui.fullDialogueText = gp.ui.currentdialogue;
        gp.ui.currentAnimatedText = new StringBuilder(gp.ui.currentdialogue);
        gp.ui.isDialogueAnimating = false;
        gp.ui.dialogueFinished = true;
        gp.drawToTempScreen();
        save("screen-trade.png");

        gp.ui.subState = 1;
        gp.drawToTempScreen();
        save("screen-shop.png");

        // Quest log with real rows.
        gp.currentMap = 6;
        gp.gameState = gp.playState;
        gp.ui.showQuestLog = true;
        gp.ui.questSlotRow = 0;
        Quest q1 = new Quest(900, "Roots of the Old Wood", "The forest floor is failing.");
        q1.setMonsterDefeatObjective(9, 3);
        q1.setRewards(25, 15, null);
        q1.start();
        Quest q2 = new Quest(901, "A Scholar's Request", "Find the lost pages.");
        q2.setItemCollectionObjective(3, 2);
        q2.setRewards(40, 20, null);
        q2.start();
        gp.player.activeQuests.clear();
        gp.player.activeQuests.add(q1);
        gp.player.activeQuests.add(q2);
        gp.drawToTempScreen();
        save("screen-questlog.png");
        gp.ui.showQuestLog = false;

        // Quest acceptance overlay.
        gp.currentMap = 6;
        gp.gameState = gp.dialoguestate;
        gp.ui.currentdialogue = "The forest floor is failing. Will you help?";
        gp.ui.fullDialogueText = gp.ui.currentdialogue;
        gp.ui.currentAnimatedText = new StringBuilder(gp.ui.currentdialogue);
        gp.ui.isDialogueAnimating = false;
        gp.ui.dialogueFinished = true;
        gp.ui.currentOfferedQuest = q1;
        gp.ui.questAcceptanceOpen = true;
        gp.ui.commandNum = 0;
        gp.drawToTempScreen();
        save("screen-questoffer.png");
        gp.ui.questAcceptanceOpen = false;
        gp.ui.currentOfferedQuest = null;

        // Buff pills under the key hints.
        gp.gameState = gp.playState;
        gp.ui.potionUsed = true;
        gp.player.originalAttack = Math.max(0, gp.player.attack - 5);
        gp.player.attackBuffActive = true;
        gp.player.attackBuffCounter = 0;
        gp.player.originalDefense = Math.max(0, gp.player.defense - 4);
        gp.player.defenseBuffActive = true;
        gp.player.defenseBuffCounter = 0;
        gp.player.expBuffActive = true;
        gp.player.expBuffCounter = 0;
        gp.drawToTempScreen();
        save("screen-buffs.png");
        gp.player.attackBuffActive = false;
        gp.player.defenseBuffActive = false;
        gp.player.expBuffActive = false;

        // Character + inventory screen.
        gp.gameState = gp.characterState;
        gp.ui.playerSlotCol = 0;
        gp.ui.playerSlotRow = 0;
        gp.drawToTempScreen();
        save("screen-character.png");

        // Toasts.
        gp.gameState = gp.playState;
        gp.ui.addMessage("+25 EXP", java.awt.Color.GREEN);
        gp.ui.addMessage("Quest accepted: Roots of the Old Wood", java.awt.Color.WHITE);
        gp.drawToTempScreen();
        save("screen-toast.png");

        // Reward notification.
        gp.ui.showRewardNotification = true;
        gp.ui.rewardNotificationCounter = 10;
        gp.ui.rewardMessage = "Roots of the Old Wood\n+25 EXP\n+15 Coins";
        gp.drawToTempScreen();
        save("screen-reward.png");
        gp.ui.showRewardNotification = false;

        // Game over.
        gp.gameState = gp.gameOverState;
        gp.ui.commandNum = 0;
        gp.drawToTempScreen();
        save("screen-gameover.png");

        // Dungeon finish overlay (DB write may fail without Derby; ignore it).
        try {
            gp.gameState = gp.playState;
            gp.ui.showDungeonFinish = true;
            gp.ui.dungeonFinishStartTime = System.currentTimeMillis();
            gp.drawToTempScreen();
            save("screen-dungeonclear.png");
            gp.ui.showDungeonFinish = false;
        } catch (Throwable ex) {
            System.out.println("dungeon clear skipped: " + ex);
        }

        // Confirm, warning and exit modals.
        gp.gameState = gp.characterCreationState;
        gp.ui.CreationState = 6;
        gp.ui.save = true;
        gp.ui.saveNum = 0;
        gp.drawToTempScreen();
        save("screen-confirm.png");
        gp.ui.save = false;

        gp.ui.warningMessage = "Passwords must be at least 4 characters long.";
        gp.ui.warningTimer = 60;
        gp.drawToTempScreen();
        save("screen-warning.png");
        gp.ui.warningTimer = 0;

        gp.gameState = gp.titleState;
        gp.ui.titleScreenState = 0;
        gp.ui.exit = true;
        gp.ui.exitNum = 0;
        gp.drawToTempScreen();
        save("screen-exit.png");
        gp.ui.exit = false;

        // Location banner on every biome, settled frame.
        gp.gameState = gp.playState;
        gp.player.worldx = 28 * gp.PlayerTileSize;
        gp.player.worldy = 30 * gp.PlayerTileSize;
        gp.player.adjustCameraForMapBoundaries();
        for (int map : new int[]{0, 1, 6, 7, 8, 9, 10, 14}) {
            gp.currentMap = map;
            gp.locationPopup.show("Crossroads of Insight");
            for (int f = 0; f < 20; f++) {
                gp.locationPopup.update();
            }
            gp.drawToTempScreen();
            save("banner-" + themeName(map) + ".png");
            gp.locationPopup.showing = false;
        }

        // Mid-slide frame, to check the entry curve.
        gp.currentMap = 0;
        gp.locationPopup.show("Crossroads of Insight");
        for (int f = 0; f < 6; f++) {
            gp.locationPopup.update();
        }
        gp.drawToTempScreen();
        save("banner-slide.png");
        gp.locationPopup.showing = false;

        // HUD stress: big life, big coin, long name, high level.
        int oldLife = gp.player.life;
        int oldMax = gp.player.maxLife;
        int oldCoin = gp.player.coin;
        int oldLevel = gp.player.level;
        String oldName = gp.ui.userName;
        gp.player.life = 202;
        gp.player.maxLife = 202;
        gp.player.coin = 99999;
        gp.player.level = 99;
        gp.ui.userName = "WanderingScholar";
        gp.drawToTempScreen();
        save("hud-stress.png");
        gp.player.life = 7;
        gp.player.maxLife = 120;
        gp.drawToTempScreen();
        save("hud-stress-mid.png");
        gp.player.life = oldLife;
        gp.player.maxLife = oldMax;
        gp.player.coin = oldCoin;
        gp.player.level = oldLevel;
        gp.ui.userName = oldName;

        // HUD transparency: player parked in the top-left corner, under the
        // status panel, then clear of it again.
        gp.currentMap = 6;
        gp.player.worldx = 0;
        gp.player.worldy = 0;
        gp.player.adjustCameraForMapBoundaries();
        for (int f = 0; f < 26; f++) {
            gp.drawToTempScreen();
        }
        save("hud-fade.png");

        gp.player.worldx = 28 * gp.PlayerTileSize;
        gp.player.worldy = 30 * gp.PlayerTileSize;
        gp.player.adjustCameraForMapBoundaries();
        for (int f = 0; f < 26; f++) {
            gp.drawToTempScreen();
        }
        save("hud-solid.png");

        // Quest log transparency: player standing behind the open panel.
        gp.ui.showQuestLog = true;
        gp.player.screenX = 90;
        gp.player.screenY = 300;
        for (int f = 0; f < 26; f++) {
            gp.drawToTempScreen();
        }
        save("questlog-fade.png");
        gp.ui.showQuestLog = false;
        gp.player.adjustCameraForMapBoundaries();

        // Reward popup: entry frame, settled short, settled tall.
        gp.currentMap = 6;
        gp.ui.showRewardNotification = true;
        gp.ui.rewardMessage = "Quest Completed: Roots of the Old Wood\nRewards:\nEXP: 25\nGold: 15";
        gp.ui.rewardNotificationCounter = 8;
        gp.drawToTempScreen();
        save("reward-entry.png");
        gp.ui.rewardNotificationCounter = 40;
        gp.drawToTempScreen();
        save("reward-short.png");
        gp.ui.rewardMessage = "Quest Completed: Roots of the Old Wood\nRewards:\nEXP: 25\nGold: 15\nItem: Ancient Blade of the Forgotten Grovekeeper";
        gp.ui.rewardNotificationCounter = 40;
        gp.drawToTempScreen();
        save("reward-tall.png");
        gp.ui.showRewardNotification = false;

        // Quest log: empty, three, six (windowed).
        gp.gameState = gp.playState;
        gp.ui.showQuestLog = true;
        gp.player.activeQuests.clear();
        gp.drawToTempScreen();
        save("questlog-empty.png");

        Quest[] many = new Quest[6];
        for (int i = 0; i < many.length; i++) {
            many[i] = new Quest(910 + i, "Quest " + (i + 1) + ": The Long Road Through Briarwood",
                    "A test objective.");
            many[i].setMonsterDefeatObjective(9, i + 1);
            many[i].setRewards(10 * (i + 1), 5 * (i + 1), null);
            many[i].start();
            gp.player.activeQuests.add(many[i]);
        }
        gp.ui.questSlotRow = 0;
        gp.drawToTempScreen();
        save("questlog-three.png");
        gp.ui.questSlotRow = 5;
        gp.drawToTempScreen();
        save("questlog-six.png");
        gp.ui.showQuestLog = false;
        gp.player.activeQuests.clear();

        UIMotion.clearTimeOverride();
        System.out.println("gallery written to " + outDir);
        System.exit(0);
    }

    /** Draw a handful of frames at a frozen, advancing clock so entrances settle. */
    private static void settle(int frames) throws Exception {
        for (int i = 0; i < frames; i++) {
            UIMotion.setTimeOverride(clock);
            gp.drawToTempScreen();
            clock += 16;
        }
    }

    /** One deterministic frame at the current clock. */
    private static void shot(String name) throws Exception {
        UIMotion.setTimeOverride(clock);
        gp.drawToTempScreen();
        save(name);
    }

    private static void save(String name) throws Exception {
        ImageIO.write(gp.captureFrame(), "png", new File(outDir, name));
    }

    private static String themeName(int map) {
        return switch (map) {
            case 0 -> "town";
            case 1 -> "timber";
            case 6 -> "forest";
            case 7 -> "winter";
            case 8 -> "cave";
            case 9 -> "cliff";
            case 10 -> "desert";
            case 14 -> "void";
            default -> "map" + map;
        };
    }
}
