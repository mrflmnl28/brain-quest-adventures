package world;

import Sounclass.Sounds;
import entity.Player;
import java.awt.Color;
import java.awt.Graphics2D;
import my2dgame.Gamepanel;

/**
 * Interactive Adventurer's Guild Bounty Hall & Supply Outpost placed near the Mine Entrance
 * on Hometown (Map 0: 32,22) and Extension Hub (Map 2: 28,40).
 * Pressing [E/Enter] opens Monster Slayer Goals & the Guild Bomb/Ring Shop (guildState).
 */
public class AdventurerGuildNode extends WorldNode {
    public AdventurerGuildNode(Gamepanel gp, String nodeId, int mapId, int tileCol, int tileRow) {
        super(gp, nodeId, mapId, tileCol, tileRow);
        this.name = "Adventurer's Guild Outpost";
        this.collision = true;
    }

    @Override
    public boolean onInteract(Player player) {
        gp.ui.openGuildScreen(0);
        gp.playSE(Sounds.SFX_SELECT);
        return true;
    }

    @Override
    public String serializeState() {
        return "1";
    }

    @Override
    public void applySerializedState(String state) {
        alive = true;
        collision = true;
    }

    @Override
    public void draw(Graphics2D g2) {
        double sx = computeScreenX();
        double sy = computeScreenY();
        int tile = gp.PlayerTileSize;
        if (!isOnScreen(sx, sy, tile * 2)) return;

        int x = (int) Math.round(sx);
        int y = (int) Math.round(sy);
        g2.drawImage(objectclass.WorldPixelSprites.get("guild_outpost_world", tile, tile), x, y, tile, tile, null);

        // Pulsing golden [!] badge whenever a completed Monster Slayer reward is ready to claim!
        if (gp.guild != null && gp.guild.getClaimableCount() > 0) {
            int bob = (int) Math.round(Math.sin(gp.frameCount * 0.14) * 2.0);
            int bx = x + tile / 2 - 7;
            int by = y - 14 + bob;
            g2.setColor(new Color(28, 22, 38));
            g2.fillRect(bx, by, 14, 14);
            g2.setColor(new Color(255, 214, 72));
            g2.fillRect(bx + 2, by + 2, 10, 10);
            g2.setColor(new Color(28, 22, 38));
            g2.fillRect(bx + 6, by + 3, 2, 5);
            g2.fillRect(bx + 6, by + 9, 2, 2);
        }
    }
}
