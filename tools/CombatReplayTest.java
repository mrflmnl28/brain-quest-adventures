import entity.Entity;
import monster.Green_Slime;
import monster.Orc;
import my2dgame.Gamepanel;

/**
 * Phase 1 deterministic 60 Hz real-time combat replay suite.
 *
 * Verifies every Phase 1 invariant:
 *   1. A missed swing deals 0 damage.
 *   2. A landed swing hits each target strictly once across its active frames.
 *   3. Green_Slime telegraphs (WINDUP) -> lunges (LUNGE) -> recovers (RECOVERY).
 *   4. Dodging during active lunge avoids damage; not dodging takes real-time damage
 *      and NEVER opens qnaState.
 *   5. Striking during RECOVERY lands a counter hit (> normal damage) and staggers.
 *   6. Defeating a slime awards EXP and drops loot strictly once, then removes it after dying.
 *   7. Direct contact with hostile monsters stays in playState (no forced quiz battles).
 */
public class CombatReplayTest {
    private static int checks = 0;

    public static void main(String[] args) {
        testMissDealsZeroDamage();
        testSwingHitsTargetOnce();
        testTelegraphLungeDodgeVsHit();
        testCounterDuringRecoveryAndOneTimeDefeat();
        testContactNeverOpensQuiz();

        System.out.println("PASS combat-replay checks=" + checks);
        System.exit(0);
    }

    private static Gamepanel createCleanArena() {
        Gamepanel gp = new Gamepanel();
        gp.ui.chosen = "FIGHTER";
        gp.player.setClass();
        gp.setupgame();
        gp.gameState = gp.playState;
        gp.currentMap = 0;
        gp.currentArea = gp.outside;
        gp.drawToTempScreen();

        for (int i = 0; i < gp.monster[0].length; i++) {
            gp.monster[0][i] = null;
        }
        for (int i = 0; i < gp.obj[0].length; i++) {
            gp.obj[0][i] = null;
        }

        gp.player.worldx = 28 * gp.PlayerTileSize;
        gp.player.worldy = 30 * gp.PlayerTileSize;
        gp.player.direction = "right";
        gp.player.life = gp.player.maxLife;
        gp.player.invincible = false;
        gp.player.invinciblecount = 0;
        return gp;
    }

    private static Green_Slime spawnSlime(Gamepanel gp, double tileX, double tileY) {
        Green_Slime slime = new Green_Slime(gp);
        slime.worldx = tileX * gp.PlayerTileSize;
        slime.worldy = tileY * gp.PlayerTileSize;
        slime.attackCooldownTicks = 600; // hold still unless test enables aggro
        gp.monster[0][0] = slime;
        return slime;
    }

    private static int countGroundObjects(Gamepanel gp) {
        int count = 0;
        for (Entity e : gp.obj[0]) {
            if (e != null) count++;
        }
        return count;
    }

    private static void testMissDealsZeroDamage() {
        Gamepanel gp = createCleanArena();
        Green_Slime slime = spawnSlime(gp, 29, 30); // right of player
        int hpBefore = slime.life;

        // Face left (away from slime) and swing.
        gp.player.direction = "left";
        expect(gp.player.startAttack(), "miss test starts attack");
        for (int t = 0; t < 25; t++) {
            gp.update();
        }
        expect(slime.life == hpBefore, "missed swing deals 0 damage, got hp=" + slime.life);
        expect(gp.player.lastSwingHitCount == 0, "missed swing records 0 hits");
    }

    private static void testSwingHitsTargetOnce() {
        Gamepanel gp = createCleanArena();
        Green_Slime slime = spawnSlime(gp, 28.8, 30); // directly inside right swing arc
        int hpBefore = slime.life;
        int expectedDmg = Math.max(1, gp.player.attack - slime.defense);

        gp.player.direction = "right";
        expect(gp.player.startAttack(), "single-hit test starts attack");
        for (int t = 0; t < 25; t++) {
            gp.update();
        }
        expect(gp.player.lastSwingHitCount == 1,
                "single swing hits slime strictly once, got " + gp.player.lastSwingHitCount);
        expect(slime.life == hpBefore - expectedDmg,
                "slime HP dropped by exact single hit (" + expectedDmg + "): " + hpBefore + " -> " + slime.life);
    }

    private static void testTelegraphLungeDodgeVsHit() {
        // Scenario A: Player stands still and takes the telegraphed lunge -> takes real-time damage, no QnA.
        Gamepanel gpHit = createCleanArena();
        gpHit.player.worldx = 28 * gpHit.PlayerTileSize;
        gpHit.player.worldy = 30 * gpHit.PlayerTileSize;
        Green_Slime slimeA = spawnSlime(gpHit, 28, 28); // 2 tiles north (within AGGRO_RANGE_PX)
        slimeA.attackCooldownTicks = 0;

        int lifeBeforeA = gpHit.player.life;
        boolean sawWindup = false;
        boolean sawLunge = false;
        for (int t = 0; t < 80; t++) {
            gpHit.update();
            if (slimeA.combatState == Green_Slime.CombatState.WINDUP) sawWindup = true;
            if (slimeA.combatState == Green_Slime.CombatState.LUNGE) sawLunge = true;
            expect(gpHit.gameState == gpHit.playState, "lunge never switches to qnaState");
        }
        expect(sawWindup, "slime enters WINDUP telegraph before lunging");
        expect(sawLunge, "slime transitions from WINDUP to LUNGE");
        expect(gpHit.player.life < lifeBeforeA,
                "un-dodged lunge deals real-time damage: before=" + lifeBeforeA + " after=" + gpHit.player.life);

        // Scenario B: Identical setup, but player dodges perpendicular right as LUNGE starts -> 0 damage!
        Gamepanel gpDodge = createCleanArena();
        gpDodge.player.worldx = 28 * gpDodge.PlayerTileSize;
        gpDodge.player.worldy = 30 * gpDodge.PlayerTileSize;
        gpDodge.player.direction = "down";
        Green_Slime slimeB = spawnSlime(gpDodge, 28, 28);
        slimeB.attackCooldownTicks = 0;

        int lifeBeforeB = gpDodge.player.life;
        boolean dodged = false;
        boolean sawRecovery = false;
        for (int t = 0; t < 80; t++) {
            if (!dodged && slimeB.combatState == Green_Slime.CombatState.LUNGE) {
                expect(gpDodge.player.startDodge(), "player starts dodge as lunge begins");
                dodged = true;
            }
            gpDodge.update();
            if (slimeB.combatState == Green_Slime.CombatState.RECOVERY) sawRecovery = true;
            expect(gpDodge.gameState == gpDodge.playState, "dodged lunge stays in playState");
        }
        expect(dodged, "dodge executed during lunge");
        expect(gpDodge.player.life == lifeBeforeB,
                "well-timed dodge avoids all lunge damage: before=" + lifeBeforeB + " after=" + gpDodge.player.life);
        expect(sawRecovery, "slime enters RECOVERY after lunge");
    }

    private static void testCounterDuringRecoveryAndOneTimeDefeat() {
        Gamepanel gp = createCleanArena();
        Green_Slime slime = spawnSlime(gp, 28.8, 30);
        slime.combatState = Green_Slime.CombatState.RECOVERY;
        slime.stateTicks = 2;

        int normalDmg = Math.max(1, gp.player.attack - slime.defense);
        int hpBefore = slime.life;
        int expBefore = gp.player.exp;
        int killsBefore = gp.ui.monsterDefeatedCounter;

        // First swing during RECOVERY -> must be a counter hit (> normal damage) and stagger slime.
        gp.player.direction = "right";
        expect(slime.isVulnerableToCounter(), "slime in RECOVERY is vulnerable to counter");
        expect(gp.player.startAttack(), "counter swing starts");
        for (int t = 0; t < 26; t++) {
            gp.update();
        }
        expect(gp.player.lastHitWasCounter, "swing during RECOVERY registers as counter hit");
        expect(gp.player.lastHitDamage > normalDmg,
                "counter hit deals bonus damage (" + gp.player.lastHitDamage + " > " + normalDmg + ")");
        expect(slime.life == hpBefore - gp.player.lastHitDamage, "slime HP reflects exact counter damage");
        expect(slime.combatState == Green_Slime.CombatState.STAGGER
                        || slime.combatState == Green_Slime.CombatState.PATROL,
                "counter hit transitions slime out of RECOVERY into STAGGER/PATROL");

        // Move adjacent again and defeat the slime cleanly.
        slime.worldx = gp.player.worldx + 36;
        slime.worldy = gp.player.worldy;
        slime.combatState = Green_Slime.CombatState.RECOVERY;
        slime.stateTicks = 1;
        expect(gp.player.startAttack(), "finishing counter swing starts");
        for (int t = 0; t < 26; t++) {
            gp.update();
        }

        expect(slime.dying, "defeated slime enters dying state");
        expect(slime.deathCounted, "defeated slime marks deathCounted");
        expect(slime.dropCount == 1, "defeated slime triggers drop strictly once, got " + slime.dropCount);
        expect(countGroundObjects(gp) == 1, "exactly 1 loot object spawned on ground");
        expect(gp.player.exp == expBefore + slime.exp,
                "player gained slime EXP strictly once: before=" + expBefore + " after=" + gp.player.exp);
        expect(gp.ui.monsterDefeatedCounter == killsBefore + 1, "defeat counter incremented once");

        // Swinging again while slime is dying must NOT grant extra EXP or duplicate drops.
        gp.player.startAttack();
        for (int t = 0; t < 45; t++) {
            gp.update();
        }
        expect(slime.dropCount == 1, "swinging at dying slime does not re-trigger drop");
        expect(gp.player.exp == expBefore + slime.exp, "swinging at dying slime does not re-award EXP");
        expect(gp.monster[0][0] == null, "dying slime is removed from map after 40-tick death countdown");
    }

    private static void testContactNeverOpensQuiz() {
        Gamepanel gp = createCleanArena();
        Orc orc = new Orc(gp);
        orc.worldx = 28 * gp.PlayerTileSize + 10;
        orc.worldy = 30 * gp.PlayerTileSize;
        gp.monster[0][0] = orc;

        int lifeBefore = gp.player.life;
        gp.keyH.rightPressed = true;
        for (int t = 0; t < 10; t++) {
            gp.update();
            expect(gp.gameState == gp.playState, "walking into Orc stays in playState (no qnaState)");
        }
        gp.keyH.rightPressed = false;
        expect(gp.player.life < lifeBefore, "contacting Orc deals real-time damage");
    }

    private static void expect(boolean ok, String what) {
        checks++;
        if (!ok) {
            throw new AssertionError("FAIL: " + what);
        }
    }
}
