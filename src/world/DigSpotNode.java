package world;

import entity.Entity;
import entity.Player;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;
import objectclass.objClayShard;
import objectclass.objLooseStone;
import objectclass.objTreeSeed;
import systems.SkillSystem;

/**
 * Wiggly artifact/root dig spot modeled on Stardew's ArtifactSpotDropData.
 * Uncovered by swinging the Starter Hoe (type_hoe).
 */
public class DigSpotNode extends WorldNode {
    private final String rewardItemName;
    private int animTick = 0;

    public DigSpotNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow, String rewardItemName) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.name = "Wiggly Dig Spot";
        this.rewardItemName = rewardItemName;
        this.collision = false;
    }

    @Override
    public void update() {
        super.update();
        animTick = (animTick + 1) % 60;
    }

    @Override
    public boolean onToolHit(Player player, Entity tool) {
        if (!alive || tool == null) return false;
        if (tool.type != type_hoe) {
            gp.ui.addMessage("Use the Starter Hoe to dig wiggly soil spots.", new Color(240, 210, 120));
            return true;
        }
        alive = false;
        if (gp.lifeVfx != null) {
            gp.lifeVfx.spawnSoilTill(tileCol, tileRow, 0);
        }
        Entity reward = gp.eGenerator.getObject(rewardItemName);
        if (reward == null) {
            reward = new objClayShard(gp);
        }
        spawnGroundDrop(reward, 1, 0, 6);
        // Also drop a small bonus stone or seed deterministically by tile coordinate.
        if ((tileCol + tileRow) % 2 == 0) {
            spawnGroundDrop(new objLooseStone(gp), 1, 14, 10);
        } else {
            spawnGroundDrop(new objTreeSeed(gp), 1, -14, 10);
        }
        player.gainSkillXp(SkillSystem.FORAGING, 8);
        player.fieldJournal.recordDigSpotDug();
        gp.ui.addMessage("Dug up " + reward.name + "! (+8 Foraging XP)", new Color(255, 224, 128));
        return true;
    }

    @Override
    public void onNewDay() {
        alive = true;
    }

    @Override
    public String serializeState() {
        return alive ? "1" : "0";
    }

    @Override
    public void applySerializedState(String state) {
        if (state != null && !state.isBlank()) {
            alive = "1".equals(state.trim());
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!alive) return;
        double sx = computeScreenX();
        double sy = computeScreenY();
        int tile = gp.PlayerTileSize;
        if (!isOnScreen(sx, sy, tile * 2)) return;

        int x = (int) Math.round(sx);
        int y = (int) Math.round(sy);
        String key = (animTick < 30) ? "dig_spot_1" : "dig_spot_2";
        g2.drawImage(objectclass.WorldPixelSprites.get(key, tile, tile), x, y, tile, tile, null);
    }
}
