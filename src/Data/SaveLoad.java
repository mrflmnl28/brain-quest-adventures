package Data;
import entity.Entity;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import my2dgame.Gamepanel;
import my2dgame.LeaderBoards;
import my2dgame.PlayerLocation;
import objectclass.Chest;
import objectclass.objAxe;
import objectclass.objCoinBronze;
import objectclass.objRedPotion;
import objectclass.objShield;
import objectclass.objShieldBlue;
import objectclass.objWeapon;
import objectclass.objboots;
import objectclass.objdoor;
import objectclass.objkey;

public class SaveLoad {
    Gamepanel gp;
   
    public SaveLoad(Gamepanel gp){
        this.gp = gp;
    }
    public Entity getObject(String itemName){
        Entity obj = null;
        switch(itemName){
            case "Woodcutter's Axe": 
                obj = new objAxe(gp);
                break;
            case "Bronze Coin":
                obj = new objCoinBronze(gp);
                break;
            case "Red Potion":
                obj = new objRedPotion(gp);
                break;
            case "shield":
                obj = new objShield(gp);
                break;
            case "Blue Shield":
                obj = new objShieldBlue(gp);
                break;
            case "sword":
                obj = new objWeapon(gp);
                break;
            case "boots":
                obj = new objboots(gp);
                break;
            case "door":
                obj = new objdoor(gp);
                break;
            case "heart":
                obj = new objdoor(gp);
                break;
            case "key":
                obj = new objkey(gp);
                break;
            case "chest":
                obj = new Chest(gp);
                break;
        }
        return obj;
    }
    public void saveToDatabase(String userid) {
        String query = "UPDATE PLAYER_STATS SET LEVEL = ?, MAXLIFE = ?, LIFE = ?, STRENGTH = ?, " +
                       "DEXTERITY = ?, EXP = ?, NEXTLVLEXP = ?, COIN = ? WHERE PLAYER_ID = ?";

        try (Connection conn = DriverManager.getConnection(
                "jdbc:derby://localhost:1527/Player_account", "root", "root");
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, gp.player.level);
            ps.setInt(2, gp.player.maxLife);
            ps.setInt(3, gp.player.life);
            ps.setInt(4, gp.player.strength);
            ps.setInt(5, gp.player.dexterity);
            ps.setInt(6, gp.player.exp);
            ps.setInt(7, gp.player.nextlvlexp);
            ps.setInt(8, gp.player.coin);
            ps.setString(9, userid);

            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("✅ Player stats saved to database.");
            } else {
                System.out.println("❌ Save failed. No user found with ID: " + userid);
            }

        } catch (SQLException e) {
            System.err.println("SQL Exception during save:");
            e.printStackTrace();
        }
    }

    public void loadFromDatabase(String userid) {
        String statsQuery = "SELECT * FROM PLAYER_STATS WHERE PLAYER_ID = ?";
        String inventoryQuery = "SELECT ITEM_NAME, QUANTITY FROM PLAYER_ITEMS WHERE PLAYER_ID = ?";

        try (Connection conn = DriverManager.getConnection(
                "jdbc:derby://localhost:1527/Player_account", "root", "root")) {

            // --- Load player stats ---
            try (PreparedStatement ps = conn.prepareStatement(statsQuery)) {
                ps.setString(1, userid);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        gp.player.userid = rs.getString("PLAYER_ID");
                        gp.player.level = rs.getInt("LEVEL");
                        gp.player.maxLife = rs.getInt("MAXLIFE");
                        gp.player.life = rs.getInt("LIFE");
                        gp.player.strength = rs.getInt("STRENGTH");
                        gp.player.dexterity = rs.getInt("DEXTERITY");
                        gp.player.exp = rs.getInt("EXP");
                        gp.player.nextlvlexp = rs.getInt("NEXTLVLEXP");
                        gp.player.coin = rs.getInt("COIN");

                        // Recalculate any dependent stats
                        gp.player.attack = gp.player.getAttack();
                        gp.player.defense = gp.player.getDefense();

                        System.out.println("✅ Player stats loaded.");
                    } else {
                        System.out.println("❌ No stats found for user: " + userid);
                    }
                }
            }

            // --- Load inventory ---
            try (PreparedStatement ps2 = conn.prepareStatement(inventoryQuery)) {
                ps2.setString(1, userid);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    gp.player.inventory.clear(); // Clear old items

                    while (rs2.next()) {
                        String itemName = rs2.getString("ITEM_NAME");
                        int amount = rs2.getInt("QUANTITY");

                        // Create new item based on name — you'll need a factory or switch
                        Entity item = gp.eGenerator.getObject(itemName);
                        if (item != null) {
                            item.amount = amount;
                            gp.player.inventory.add(item);
                        }
                    }

                    System.out.println("📦 Inventory loaded.");
                }
            }

        } catch (SQLException e) {
            System.err.println("SQL Exception during load:");
            e.printStackTrace();
        }
    }
    
    public void saveAtSavepoint(String playerId, int currentMapId, int playerX, int playerY, String direction, int dayCounter) {
        String sqlCheck = "SELECT PLAYERID FROM PLAYER_SAVE WHERE PLAYERID = ?";
        String sqlInsert = "INSERT INTO PLAYER_SAVE (PLAYERID, MAPID, POSX, POSY, DIRECTION, DAYCOUNTER) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdate = "UPDATE PLAYER_SAVE SET MAPID = ?, POSX = ?, POSY = ?, DIRECTION = ?, DAYCOUNTER = ?, LASTSAVETIME = CURRENT_TIMESTAMP WHERE PLAYERID = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:derby://localhost:1527/Player_account", "root", "root")) {
            PreparedStatement pstmtCheck = conn.prepareStatement(sqlCheck);
            pstmtCheck.setString(1, playerId);
            ResultSet rs = pstmtCheck.executeQuery();

            if (rs.next()) {
                // Update existing save
                PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdate);
                pstmtUpdate.setInt(1, currentMapId);
                pstmtUpdate.setInt(2, playerX);
                pstmtUpdate.setInt(3, playerY);
                pstmtUpdate.setString(4, direction);
                pstmtUpdate.setInt(5, dayCounter);
                pstmtUpdate.setString(6, playerId);
                pstmtUpdate.executeUpdate();
                pstmtUpdate.close();
                System.out.println("Player save updated.");
            } else {
                // Insert new save
                PreparedStatement pstmtInsert = conn.prepareStatement(sqlInsert);
                pstmtInsert.setString(1, playerId);
                pstmtInsert.setInt(2, currentMapId);
                pstmtInsert.setInt(3, playerX);
                pstmtInsert.setInt(4, playerY);
                pstmtInsert.setString(5, direction);
                pstmtInsert.setInt(6, dayCounter);
                pstmtInsert.executeUpdate();
                pstmtInsert.close();
                System.out.println("Player save created.");
            }

            pstmtCheck.close();
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void combineInventory() {
        Map<String, Entity> combined = new HashMap<>();
        List<Entity> nonStackables = new ArrayList<>();

        for (Entity item : gp.player.inventory) {
            if (item.stackable) {
                if (combined.containsKey(item.name)) {
                    combined.get(item.name).amount += item.amount;
                } else {
                    combined.put(item.name, item);
                }
            } else {
                nonStackables.add(item);
            }
        }

        gp.player.inventory.clear();
        gp.player.inventory.addAll(combined.values());
        gp.player.inventory.addAll(nonStackables);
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

    public void savePlayerItems(String userid) {
        String deleteQuery = "DELETE FROM PLAYER_ITEMS WHERE PLAYER_ID = ?";
        String insertQuery = "INSERT INTO PLAYER_ITEMS (PLAYER_ID, ITEM_NAME, QUANTITY) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(
                "jdbc:derby://localhost:1527/Player_account", "root", "root")) {

            conn.setAutoCommit(false); // Start transaction manually

            // 1. Delete old inventory
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery)) {
                deleteStmt.setString(1, userid);
                deleteStmt.executeUpdate();
            }

            // 2. Insert current inventory
            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                for (Entity item : gp.player.inventory) {
                    insertStmt.setString(1, userid);
                    insertStmt.setString(2, item.name);

                    if (item.stackable) {
                        insertStmt.setInt(3, item.amount); // real amount
                    } else {
                        insertStmt.setInt(3, 1); // non-stackable always 1
                    }

                    insertStmt.addBatch();
                }
                insertStmt.executeBatch();
            }

            conn.commit(); // ✅ Commit changes if all successful
            System.out.println("✅ Inventory saved.");

        } catch (SQLException e) {
            e.printStackTrace();
            try {
                System.out.println("⚠️ Rolling back transaction...");
                // If something goes wrong, rollback
                Connection conn = DriverManager.getConnection(
                    "jdbc:derby://localhost:1527/Player_account", "root", "root");
                conn.rollback();
            } catch (SQLException ex2) {
                ex2.printStackTrace();
            }
        }
    }

    public void loadPlayerItems(String userid) {
        String inventoryQuery = "SELECT ITEM_NAME, QUANTITY FROM PLAYER_ITEMS WHERE PLAYER_ID = ?";

        try (Connection conn = DriverManager.getConnection(
                "jdbc:derby://localhost:1527/Player_account", "root", "root");
             PreparedStatement ps = conn.prepareStatement(inventoryQuery)) {

            ps.setString(1, userid);
            try (ResultSet rs = ps.executeQuery()) {
                gp.player.inventory.clear(); // Clear old items

                while (rs.next()) {
                    String itemName = rs.getString("ITEM_NAME");
                    int amount = rs.getInt("QUANTITY");

                    Entity item = gp.eGenerator.getObject(itemName);
                    if (item != null) {
                        item.amount = amount;
                        gp.player.inventory.add(item);
                    }
                }

                System.out.println("📦 Inventory loaded.");
            }

        } catch (SQLException e) {
            System.err.println("SQL Exception during inventory load:");
            e.printStackTrace();
        }
    }
    
    public void saveOrUpdateDungeonRecord(String playerId, String username, int mapId, String timeTaken, int monstersDefeated, int correctAnswers) {
        try (Connection conn = DriverManager.getConnection(
                "jdbc:derby://localhost:1527/Player_account", "root", "root")) {

            String checkSql = "SELECT * FROM DUNGEON_LEADERBOARD WHERE player_id = ? AND map_id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, playerId);
            checkStmt.setInt(2, mapId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                // Update existing record
                String updateSql = "UPDATE DUNGEON_LEADERBOARD SET username = ?, time_taken = ?, monsters_defeated = ?, correct_answers = ? WHERE player_id = ? AND map_id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setString(1, username);
                updateStmt.setString(2, timeTaken);
                updateStmt.setInt(3, monstersDefeated);
                updateStmt.setInt(4, correctAnswers);
                updateStmt.setString(5, playerId);
                updateStmt.setInt(6, mapId);
                updateStmt.executeUpdate();
            } else {
                // Insert new record
                String insertSql = "INSERT INTO DUNGEON_LEADERBOARD (player_id, username, map_id, time_taken, monsters_defeated, correct_answers) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setString(1, playerId);
                insertStmt.setString(2, username);
                insertStmt.setInt(3, mapId);
                insertStmt.setString(4, timeTaken);
                insertStmt.setInt(5, monstersDefeated);
                insertStmt.setInt(6, correctAnswers);
                insertStmt.executeUpdate();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<LeaderBoards> loadLeaderboard(int mapId) {
        List<LeaderBoards> list = new ArrayList<>();
        try {
            Connection conn = DriverManager.getConnection("jdbc:derby://localhost:1527/Player_account", "root", "root");
            String query = "SELECT username, TIME_TAKEN, MONSTERS_DEFEATED, CORRECT_ANSWERS FROM dungeon_leaderboard WHERE map_id = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, mapId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String username = rs.getString("username");
                String time = rs.getString("TIME_TAKEN");
                int timeInSeconds = parseTimeToSeconds(time);
                int monsterDefeated = rs.getInt("MONSTERS_DEFEATED");
                int correctAnswer = rs.getInt("CORRECT_ANSWERS");

                LeaderBoards entry = new LeaderBoards(username, timeInSeconds, monsterDefeated, correctAnswer);
                list.add(entry);
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    private int parseTimeToSeconds(String timeStr) {
        String[] parts = timeStr.split(":");
        int minutes = Integer.parseInt(parts[0]);
        int seconds = Integer.parseInt(parts[1]);
        return minutes * 60 + seconds;
    }

}
