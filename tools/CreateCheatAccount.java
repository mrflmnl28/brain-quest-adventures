import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Creates (or resets) the local cheat account in the Derby database.
 *
 *   username: CHEAT
 *   password: cheat
 *   player id: CHEAT1
 *
 * The account starts in the town (map 0, 28/30, on the open road) with every dungeon ticket,
 * every key, strong gear, 99 levels and coins.
 *
 * Run with:
 *   java -cp "tools\classes;lib\*" CreateCheatAccount
 */
public class CreateCheatAccount {
    private static final String URL = "jdbc:derby://localhost:1527/Player_account";
    private static final String USER = "root";
    private static final String PASS = "root";

    private static final String LOGIN_NAME = "CHEAT";
    private static final String LOGIN_PASS = "cheat";
    private static final String PLAYER_ID = LOGIN_NAME + "1";
    private static final String CHARACTER = "FIGHTER";

    private static final Object[][] ITEMS = {
            // every map gate
            {"Winter Ticket", 1},
            {"Forest Ticket", 1},
            {"Cave Ticket", 1},
            {"Cliff Ticket", 1},
            {"Desert Ticket", 1},
            // every door key
            {"key", 1},
            {"forestKey", 1},
            {"caveKey", 1},
            {"cliffKey", 1},
            {"winterKey", 1},
            {"desertKey", 1},
            // gear
            {"sword", 1},
            {"Blue Shield", 1},
            {"boots", 1},
            {"Woodcutter's Axe", 1},
            {"Lantern", 1},
            // consumables
            {"Red Potion", 10},
            {"Blue Potion", 10},
            {"Orange Potion", 10},
            {"Purple Potion", 10},
    };

    public static void main(String[] args) throws Exception {
        if (ITEMS.length > 20) {
            throw new IllegalStateException("inventory holds 20 items, got " + ITEMS.length);
        }

        try (Connection c = DriverManager.getConnection(URL, USER, PASS)) {
            c.setAutoCommit(false);
            try {
                delete(c, "PLAYER_ITEMS", "PLAYER_ID", PLAYER_ID);
                delete(c, "PLAYER_SAVE", "PLAYERID", PLAYER_ID);
                delete(c, "PLAYER_STATS", "PLAYER_ID", PLAYER_ID);
                delete(c, "USERS", "PLAYERID", PLAYER_ID);

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO USERS (PLAYERID, USERNAME, PASSWORD, USERCHARACTER) VALUES (?, ?, ?, ?)")) {
                    ps.setString(1, PLAYER_ID);
                    ps.setString(2, LOGIN_NAME);
                    ps.setString(3, LOGIN_PASS);
                    ps.setString(4, CHARACTER);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO PLAYER_STATS (PLAYER_ID, LEVEL, MAXLIFE, LIFE, STRENGTH, DEXTERITY, " +
                                "EXP, NEXTLVLEXP, COIN) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, PLAYER_ID);
                    ps.setInt(2, 99);            // level
                    ps.setInt(3, 202);           // maxLife = 6 + 2 * 98
                    ps.setInt(4, 202);           // life
                    ps.setInt(5, 99);            // strength -> attack
                    ps.setInt(6, 99);            // dexterity -> defense
                    ps.setInt(7, 0);             // exp
                    ps.setInt(8, 2_000_000_000); // no accidental level-up overflow
                    ps.setInt(9, 99_999);        // coin
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO PLAYER_ITEMS (PLAYER_ID, ITEM_NAME, QUANTITY) VALUES (?, ?, ?)")) {
                    for (Object[] item : ITEMS) {
                        ps.setString(1, PLAYER_ID);
                        ps.setString(2, (String) item[0]);
                        ps.setInt(3, (Integer) item[1]);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO PLAYER_SAVE (PLAYERID, MAPID, POSX, POSY, DIRECTION, DAYCOUNTER, LASTSAVETIME) " +
                                "VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)")) {
                    ps.setString(1, PLAYER_ID);
                    ps.setInt(2, 0);       // town map
                    ps.setInt(3, 28);      // open road, connected to the north exit
                    ps.setInt(4, 30);
                    ps.setString(5, "down");
                    ps.setInt(6, 0);
                    ps.executeUpdate();
                }

                c.commit();
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }

        verify();
    }

    private static void delete(Connection c, String table, String idColumn, String id) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "DELETE FROM " + table + " WHERE " + idColumn + " = ?")) {
            ps.setString(1, id);
            int n = ps.executeUpdate();
            if (n > 0) {
                System.out.println("removed " + n + " old row(s) from " + table);
            }
        }
    }

    private static void verify() throws Exception {
        try (Connection c = DriverManager.getConnection(URL, USER, PASS);
             Statement st = c.createStatement()) {

            System.out.println("== account");
            try (ResultSet rs = st.executeQuery(
                    "SELECT PLAYERID, USERNAME, USERCHARACTER FROM USERS WHERE PLAYERID = '" + PLAYER_ID + "'")) {
                while (rs.next()) {
                    System.out.printf("  %s / %s / %s%n",
                            rs.getString(1), rs.getString(2), rs.getString(3));
                }
            }

            System.out.println("== stats");
            try (ResultSet rs = st.executeQuery(
                    "SELECT LEVEL, MAXLIFE, LIFE, STRENGTH, DEXTERITY, COIN FROM PLAYER_STATS " +
                            "WHERE PLAYER_ID = '" + PLAYER_ID + "'")) {
                while (rs.next()) {
                    System.out.printf("  level=%d life=%d/%d str=%d dex=%d coin=%d%n",
                            rs.getInt(1), rs.getInt(3), rs.getInt(2),
                            rs.getInt(4), rs.getInt(5), rs.getInt(6));
                }
            }

            System.out.println("== items");
            try (ResultSet rs = st.executeQuery(
                    "SELECT ITEM_NAME, QUANTITY FROM PLAYER_ITEMS WHERE PLAYER_ID = '" + PLAYER_ID + "' " +
                            "ORDER BY ITEM_NAME")) {
                int n = 0;
                while (rs.next()) {
                    System.out.printf("  %-20s x%d%n", rs.getString(1), rs.getInt(2));
                    n++;
                }
                System.out.println("  " + n + " item rows");
            }

            System.out.println("== save");
            try (ResultSet rs = st.executeQuery(
                    "SELECT MAPID, POSX, POSY, DIRECTION FROM PLAYER_SAVE WHERE PLAYERID = '" + PLAYER_ID + "'")) {
                while (rs.next()) {
                    System.out.printf("  map=%d x=%d y=%d dir=%s%n",
                            rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getString(4));
                }
            }
        }
        System.out.println("\nLogin with  CHEAT / cheat");
    }
}
