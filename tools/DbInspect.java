import java.sql.*;

public class DbInspect {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:derby://localhost:1527/Player_account";
        try (Connection c = DriverManager.getConnection(url, "root", "root")) {
            DatabaseMetaData md = c.getMetaData();
            for (String table : new String[]{"USERS", "PLAYER_STATS", "PLAYER_ITEMS", "PLAYER_SAVE"}) {
                System.out.println("== " + table);
                try (ResultSet rs = md.getColumns(null, null, table, null)) {
                    while (rs.next()) {
                        System.out.printf("  %-16s %-12s size=%-6s nullable=%s%n",
                                rs.getString("COLUMN_NAME"),
                                rs.getString("TYPE_NAME"),
                                rs.getString("COLUMN_SIZE"),
                                rs.getString("IS_NULLABLE"));
                    }
                }
                try (Statement st = c.createStatement();
                     ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
                    rs.next();
                    System.out.println("  rows=" + rs.getInt(1));
                } catch (SQLException e) {
                    System.out.println("  count failed: " + e.getMessage());
                }
            }
            System.out.println("== existing users");
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT PLAYERID, USERNAME, USERCHARACTER FROM USERS")) {
                while (rs.next()) {
                    System.out.printf("  %s | %s | %s%n",
                            rs.getString(1), rs.getString(2), rs.getString(3));
                }
            }
        }
    }
}
