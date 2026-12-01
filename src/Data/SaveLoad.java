package Data;
import entity.Entity;
import entity.HeroClass;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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
import objectclass.objHeroGear;
import objectclass.objRedPotion;
import objectclass.objShield;
import objectclass.objShieldBlue;
import objectclass.objWeapon;
import objectclass.objboots;
import objectclass.objdoor;
import objectclass.objheart;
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
                obj = new objheart(gp);
                break;
            case "key":
                obj = new objkey(gp);
                break;
            case "chest":
                obj = new Chest(gp);
                break;
            default:
                obj = gp.eGenerator.getObject(itemName);
                break;
        }
        return obj;
    }

    private void ensurePhase2Tables(Connection conn) {
        try {
            DatabaseMetaData meta = conn.getMetaData();
            try (ResultSet rs = meta.getTables(null, null, "PLAYER_SKILLS", null)) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate(
                                "CREATE TABLE PLAYER_SKILLS ("
                                + "PLAYER_ID VARCHAR(60) NOT NULL PRIMARY KEY, "
                                + "STAMINA INT, "
                                + "MAXSTAMINA INT, "
                                + "DAY_NUM INT, "
                                + "SKILLS_DATA VARCHAR(512), "
                                + "JOURNAL_DATA VARCHAR(2048))");
                    }
                }
            }
            try (ResultSet rs = meta.getTables(null, null, "PLAYER_WORLD_STATE", null)) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate(
                                "CREATE TABLE PLAYER_WORLD_STATE ("
                                + "PLAYER_ID VARCHAR(60) NOT NULL PRIMARY KEY, "
                                + "NODES_DATA CLOB)");
                    }
                }
            }
            try (ResultSet rs = meta.getTables(null, null, "PLAYER_FARM_STATE", null)) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate(
                                "CREATE TABLE PLAYER_FARM_STATE ("
                                + "PLAYER_ID VARCHAR(60) NOT NULL PRIMARY KEY, "
                                + "CALENDAR_DATA VARCHAR(256), "
                                + "FARM_PLOTS CLOB, "
                                + "SHIPPING_DATA VARCHAR(2048))");
                    }
                }
            }
            try (ResultSet rs = meta.getTables(null, null, "PLAYER_PLACEABLES", null)) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate(
                                "CREATE TABLE PLAYER_PLACEABLES ("
                                + "PLAYER_ID VARCHAR(60) NOT NULL PRIMARY KEY, "
                                + "PLACEABLES_DATA CLOB)");
                    }
                }
            }
            try (ResultSet rs = meta.getTables(null, null, "PLAYER_MINE_STATE", null)) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate(
                                "CREATE TABLE PLAYER_MINE_STATE ("
                                + "PLAYER_ID VARCHAR(60) NOT NULL PRIMARY KEY, "
                                + "HIGHEST_FLOOR INT, "
                                + "CLAIMED_CHESTS VARCHAR(128), "
                                + "MINE_STATS VARCHAR(256))");
                    }
                }
            }
            try (ResultSet rs = meta.getTables(null, null, "PLAYER_RESTORATION", null)) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate(
                                "CREATE TABLE PLAYER_RESTORATION ("
                                + "PLAYER_ID VARCHAR(60) NOT NULL PRIMARY KEY, "
                                + "BUNDLES_DATA VARCHAR(2048), "
                                + "NOTICEBOARD_DATA VARCHAR(1024))");
                    }
                }
            }
            try (ResultSet rs = meta.getTables(null, null, "PLAYER_EQUIPMENT", null)) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate(
                                "CREATE TABLE PLAYER_EQUIPMENT ("
                                + "PLAYER_ID VARCHAR(60) NOT NULL PRIMARY KEY, "
                                + "HERO_CLASS VARCHAR(32), "
                                + "WEAPON_NAME VARCHAR(80), "
                                + "ARMOR_NAME VARCHAR(80), "
                                + "HEAD_NAME VARCHAR(80), "
                                + "SHIELD_NAME VARCHAR(80))");
                    }
                }
            }
            try (ResultSet rs = meta.getTables(null, null, "PLAYER_GUILD_STATE", null)) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate(
                                "CREATE TABLE PLAYER_GUILD_STATE ("
                                + "PLAYER_ID VARCHAR(60) NOT NULL PRIMARY KEY, "
                                + "RING1_NAME VARCHAR(80), "
                                + "RING2_NAME VARCHAR(80), "
                                + "SLAYER_DATA VARCHAR(2048))");
                    }
                }
            }
            try (ResultSet rs = meta.getTables(null, null, "PLAYER_RANCH_STATE", null)) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate(
                                "CREATE TABLE PLAYER_RANCH_STATE ("
                                + "PLAYER_ID VARCHAR(60) NOT NULL PRIMARY KEY, "
                                + "RANCH_DATA CLOB)");
                    }
                }
            }
            try (ResultSet rs = meta.getTables(null, null, "PLAYER_MASTERY_STATE", null)) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate(
                                "CREATE TABLE PLAYER_MASTERY_STATE ("
                                + "PLAYER_ID VARCHAR(60) NOT NULL PRIMARY KEY, "
                                + "FISHING_RIG VARCHAR(256), "
                                + "PROFESSIONS_DATA VARCHAR(512), "
                                + "STARDROPS_DATA VARCHAR(256))");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Could not ensure Phase 2 Derby tables: " + e.getMessage());
        }
    }

    private void savePhase2State(Connection conn, String userid) throws SQLException {
        ensurePhase2Tables(conn);
        String skillsSerialized = gp.player.skills.serialize();
        String journalSerialized = gp.player.fieldJournal.serialize();
        String nodesSerialized = gp.worldNodes != null ? gp.worldNodes.serializeAll() : "";

        boolean hasSkillRow;
        try (PreparedStatement chk = conn.prepareStatement("SELECT PLAYER_ID FROM PLAYER_SKILLS WHERE PLAYER_ID = ?")) {
            chk.setString(1, userid);
            try (ResultSet rs = chk.executeQuery()) {
                hasSkillRow = rs.next();
            }
        }
        if (hasSkillRow) {
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE PLAYER_SKILLS SET STAMINA = ?, MAXSTAMINA = ?, DAY_NUM = ?, SKILLS_DATA = ?, JOURNAL_DATA = ? WHERE PLAYER_ID = ?")) {
                upd.setInt(1, gp.player.stamina);
                upd.setInt(2, gp.player.maxStamina);
                upd.setInt(3, gp.dayNumber);
                upd.setString(4, skillsSerialized);
                upd.setString(5, journalSerialized);
                upd.setString(6, userid);
                upd.executeUpdate();
            }
        } else {
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO PLAYER_SKILLS (PLAYER_ID, STAMINA, MAXSTAMINA, DAY_NUM, SKILLS_DATA, JOURNAL_DATA) VALUES (?, ?, ?, ?, ?, ?)")) {
                ins.setString(1, userid);
                ins.setInt(2, gp.player.stamina);
                ins.setInt(3, gp.player.maxStamina);
                ins.setInt(4, gp.dayNumber);
                ins.setString(5, skillsSerialized);
                ins.setString(6, journalSerialized);
                ins.executeUpdate();
            }
        }

        boolean hasWorldRow;
        try (PreparedStatement chk = conn.prepareStatement("SELECT PLAYER_ID FROM PLAYER_WORLD_STATE WHERE PLAYER_ID = ?")) {
            chk.setString(1, userid);
            try (ResultSet rs = chk.executeQuery()) {
                hasWorldRow = rs.next();
            }
        }
        if (hasWorldRow) {
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE PLAYER_WORLD_STATE SET NODES_DATA = ? WHERE PLAYER_ID = ?")) {
                upd.setString(1, nodesSerialized);
                upd.setString(2, userid);
                upd.executeUpdate();
            }
        } else {
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO PLAYER_WORLD_STATE (PLAYER_ID, NODES_DATA) VALUES (?, ?)")) {
                ins.setString(1, userid);
                ins.setString(2, nodesSerialized);
                ins.executeUpdate();
            }
        }

        // Phase 3 calendar, farm plots, and overnight shipping queue
        String calSerialized = gp.calendarWeather != null ? gp.calendarWeather.serialize() : "";
        String farmSerialized = gp.farmManager != null ? gp.farmManager.serializeAll() : "";
        String shipSerialized = gp.shipping != null ? gp.shipping.serializeQueue() : "";
        boolean hasFarmRow;
        try (PreparedStatement chk = conn.prepareStatement("SELECT PLAYER_ID FROM PLAYER_FARM_STATE WHERE PLAYER_ID = ?")) {
            chk.setString(1, userid);
            try (ResultSet rs = chk.executeQuery()) {
                hasFarmRow = rs.next();
            }
        }
        if (hasFarmRow) {
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE PLAYER_FARM_STATE SET CALENDAR_DATA = ?, FARM_PLOTS = ?, SHIPPING_DATA = ? WHERE PLAYER_ID = ?")) {
                upd.setString(1, calSerialized);
                upd.setString(2, farmSerialized);
                upd.setString(3, shipSerialized);
                upd.setString(4, userid);
                upd.executeUpdate();
            }
        } else {
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO PLAYER_FARM_STATE (PLAYER_ID, CALENDAR_DATA, FARM_PLOTS, SHIPPING_DATA) VALUES (?, ?, ?, ?)")) {
                ins.setString(1, userid);
                ins.setString(2, calSerialized);
                ins.setString(3, farmSerialized);
                ins.setString(4, shipSerialized);
                ins.executeUpdate();
            }
        }

        // Phase 4 player-placed chests, machines, sprinklers, campfires, scarecrows
        String placeablesSerialized = gp.placeables != null ? gp.placeables.serializeAll() : "";
        boolean hasPlaceablesRow;
        try (PreparedStatement chk = conn.prepareStatement("SELECT PLAYER_ID FROM PLAYER_PLACEABLES WHERE PLAYER_ID = ?")) {
            chk.setString(1, userid);
            try (ResultSet rs = chk.executeQuery()) {
                hasPlaceablesRow = rs.next();
            }
        }
        if (hasPlaceablesRow) {
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE PLAYER_PLACEABLES SET PLACEABLES_DATA = ? WHERE PLAYER_ID = ?")) {
                upd.setString(1, placeablesSerialized);
                upd.setString(2, userid);
                upd.executeUpdate();
            }
        } else {
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO PLAYER_PLACEABLES (PLAYER_ID, PLACEABLES_DATA) VALUES (?, ?)")) {
                ins.setString(1, userid);
                ins.setString(2, placeablesSerialized);
                ins.executeUpdate();
            }
        }

        // Phase 6 multi-floor mine elevator unlocks, milestone chests & stats
        int highestFloor = gp.mine != null ? gp.mine.highestFloorReached : 0;
        String claimedChests = gp.mine != null ? gp.mine.serializeClaimedChests() : "";
        String mineStats = gp.mine != null ? gp.mine.serializeStats() : "";
        boolean hasMineRow;
        try (PreparedStatement chk = conn.prepareStatement("SELECT PLAYER_ID FROM PLAYER_MINE_STATE WHERE PLAYER_ID = ?")) {
            chk.setString(1, userid);
            try (ResultSet rs = chk.executeQuery()) {
                hasMineRow = rs.next();
            }
        }
        if (hasMineRow) {
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE PLAYER_MINE_STATE SET HIGHEST_FLOOR = ?, CLAIMED_CHESTS = ?, MINE_STATS = ? WHERE PLAYER_ID = ?")) {
                upd.setInt(1, highestFloor);
                upd.setString(2, claimedChests);
                upd.setString(3, mineStats);
                upd.setString(4, userid);
                upd.executeUpdate();
            }
        } else {
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO PLAYER_MINE_STATE (PLAYER_ID, HIGHEST_FLOOR, CLAIMED_CHESTS, MINE_STATS) VALUES (?, ?, ?, ?)")) {
                ins.setString(1, userid);
                ins.setInt(2, highestFloor);
                ins.setString(3, claimedChests);
                ins.setString(4, mineStats);
                ins.executeUpdate();
            }
        }

        // Phase 7 Island Restoration Hall bundles & Optional Noticeboard state
        String bundlesSerialized = gp.restoration != null ? gp.restoration.serialize() : "";
        String noticeSerialized = gp.noticeboard != null ? gp.noticeboard.serialize() : "";
        boolean hasRestRow;
        try (PreparedStatement chk = conn.prepareStatement("SELECT PLAYER_ID FROM PLAYER_RESTORATION WHERE PLAYER_ID = ?")) {
            chk.setString(1, userid);
            try (ResultSet rs = chk.executeQuery()) {
                hasRestRow = rs.next();
            }
        }
        if (hasRestRow) {
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE PLAYER_RESTORATION SET BUNDLES_DATA = ?, NOTICEBOARD_DATA = ? WHERE PLAYER_ID = ?")) {
                upd.setString(1, bundlesSerialized);
                upd.setString(2, noticeSerialized);
                upd.setString(3, userid);
                upd.executeUpdate();
            }
        } else {
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO PLAYER_RESTORATION (PLAYER_ID, BUNDLES_DATA, NOTICEBOARD_DATA) VALUES (?, ?, ?)")) {
                ins.setString(1, userid);
                ins.setString(2, bundlesSerialized);
                ins.setString(3, noticeSerialized);
                ins.executeUpdate();
            }
        }

        // 4-Layer Hero Equipment state
        String heroName = gp.player.heroClass != null ? gp.player.heroClass.legacyId : HeroClass.FIGHTER.legacyId;
        String wpnName = gp.player.currentWeapon != null ? gp.player.currentWeapon.name : "";
        String armorName = gp.player.currentArmor != null ? gp.player.currentArmor.name : "";
        String headName = gp.player.currentHeadgear != null ? gp.player.currentHeadgear.name : "";
        String shieldName = gp.player.currentShield != null ? gp.player.currentShield.name : "";
        boolean hasEquipRow;
        try (PreparedStatement chk = conn.prepareStatement("SELECT PLAYER_ID FROM PLAYER_EQUIPMENT WHERE PLAYER_ID = ?")) {
            chk.setString(1, userid);
            try (ResultSet rs = chk.executeQuery()) {
                hasEquipRow = rs.next();
            }
        }
        if (hasEquipRow) {
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE PLAYER_EQUIPMENT SET HERO_CLASS = ?, WEAPON_NAME = ?, ARMOR_NAME = ?, HEAD_NAME = ?, SHIELD_NAME = ? WHERE PLAYER_ID = ?")) {
                upd.setString(1, heroName);
                upd.setString(2, wpnName);
                upd.setString(3, armorName);
                upd.setString(4, headName);
                upd.setString(5, shieldName);
                upd.setString(6, userid);
                upd.executeUpdate();
            }
        } else {
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO PLAYER_EQUIPMENT (PLAYER_ID, HERO_CLASS, WEAPON_NAME, ARMOR_NAME, HEAD_NAME, SHIELD_NAME) VALUES (?, ?, ?, ?, ?, ?)")) {
                ins.setString(1, userid);
                ins.setString(2, heroName);
                ins.setString(3, wpnName);
                ins.setString(4, armorName);
                ins.setString(5, headName);
                ins.setString(6, shieldName);
                ins.executeUpdate();
            }
        }

        // Passive Rings (2 slots) & Adventurer's Guild Monster Slayer progression
        String ring1Name = gp.player.currentRing1 != null ? gp.player.currentRing1.name : "";
        String ring2Name = gp.player.currentRing2 != null ? gp.player.currentRing2.name : "";
        String slayerData = gp.guild != null ? gp.guild.serialize() : "";
        boolean hasGuildRow;
        try (PreparedStatement chk = conn.prepareStatement("SELECT PLAYER_ID FROM PLAYER_GUILD_STATE WHERE PLAYER_ID = ?")) {
            chk.setString(1, userid);
            try (ResultSet rs = chk.executeQuery()) {
                hasGuildRow = rs.next();
            }
        }
        if (hasGuildRow) {
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE PLAYER_GUILD_STATE SET RING1_NAME = ?, RING2_NAME = ?, SLAYER_DATA = ? WHERE PLAYER_ID = ?")) {
                upd.setString(1, ring1Name);
                upd.setString(2, ring2Name);
                upd.setString(3, slayerData);
                upd.setString(4, userid);
                upd.executeUpdate();
            }
        } else {
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO PLAYER_GUILD_STATE (PLAYER_ID, RING1_NAME, RING2_NAME, SLAYER_DATA) VALUES (?, ?, ?, ?)")) {
                ins.setString(1, userid);
                ins.setString(2, ring1Name);
                ins.setString(3, ring2Name);
                ins.setString(4, slayerData);
                ins.executeUpdate();
            }
        }

        // Pillar 3 Ranch Coop/Barn, Farm Animals, Hay Silo & Loyal Pet Companion
        String ranchSerialized = gp.ranch != null ? gp.ranch.serialize() : "";
        boolean hasRanchRow;
        try (PreparedStatement chk = conn.prepareStatement("SELECT PLAYER_ID FROM PLAYER_RANCH_STATE WHERE PLAYER_ID = ?")) {
            chk.setString(1, userid);
            try (ResultSet rs = chk.executeQuery()) {
                hasRanchRow = rs.next();
            }
        }
        if (hasRanchRow) {
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE PLAYER_RANCH_STATE SET RANCH_DATA = ? WHERE PLAYER_ID = ?")) {
                upd.setString(1, ranchSerialized);
                upd.setString(2, userid);
                upd.executeUpdate();
            }
        } else {
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO PLAYER_RANCH_STATE (PLAYER_ID, RANCH_DATA) VALUES (?, ?)")) {
                ins.setString(1, userid);
                ins.setString(2, ranchSerialized);
                ins.executeUpdate();
            }
        }

        // Pillars 4 & 5 Fishing Rig (Bait/Tackle), Professions & Stardrops
        String rigSerialized = gp.player != null ? gp.player.serializeFishingRig() : "";
        String profSerialized = gp.professions != null ? gp.professions.serializeProfessions() : "";
        String starSerialized = gp.professions != null ? gp.professions.serializeStardrops() : "";
        boolean hasMasteryRow;
        try (PreparedStatement chk = conn.prepareStatement("SELECT PLAYER_ID FROM PLAYER_MASTERY_STATE WHERE PLAYER_ID = ?")) {
            chk.setString(1, userid);
            try (ResultSet rs = chk.executeQuery()) {
                hasMasteryRow = rs.next();
            }
        }
        if (hasMasteryRow) {
            try (PreparedStatement upd = conn.prepareStatement(
                    "UPDATE PLAYER_MASTERY_STATE SET FISHING_RIG = ?, PROFESSIONS_DATA = ?, STARDROPS_DATA = ? WHERE PLAYER_ID = ?")) {
                upd.setString(1, rigSerialized);
                upd.setString(2, profSerialized);
                upd.setString(3, starSerialized);
                upd.setString(4, userid);
                upd.executeUpdate();
            }
        } else {
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO PLAYER_MASTERY_STATE (PLAYER_ID, FISHING_RIG, PROFESSIONS_DATA, STARDROPS_DATA) VALUES (?, ?, ?, ?)")) {
                ins.setString(1, userid);
                ins.setString(2, rigSerialized);
                ins.setString(3, profSerialized);
                ins.setString(4, starSerialized);
                ins.executeUpdate();
            }
        }
    }

    private void loadPhase2State(Connection conn, String userid) throws SQLException {
        ensurePhase2Tables(conn);
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT STAMINA, MAXSTAMINA, DAY_NUM, SKILLS_DATA, JOURNAL_DATA FROM PLAYER_SKILLS WHERE PLAYER_ID = ?")) {
            ps.setString(1, userid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    gp.player.maxStamina = Math.max(20, rs.getInt("MAXSTAMINA"));
                    gp.player.stamina = Math.max(0, Math.min(gp.player.maxStamina, rs.getInt("STAMINA")));
                    gp.dayNumber = Math.max(1, rs.getInt("DAY_NUM"));
                    gp.player.skills.deserialize(rs.getString("SKILLS_DATA"));
                    gp.player.fieldJournal.deserialize(rs.getString("JOURNAL_DATA"));
                }
            }
        }
        if (gp.worldNodes != null) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT NODES_DATA FROM PLAYER_WORLD_STATE WHERE PLAYER_ID = ?")) {
                ps.setString(1, userid);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        gp.worldNodes.deserializeAll(rs.getString("NODES_DATA"));
                    }
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT CALENDAR_DATA, FARM_PLOTS, SHIPPING_DATA FROM PLAYER_FARM_STATE WHERE PLAYER_ID = ?")) {
            ps.setString(1, userid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if (gp.calendarWeather != null) {
                        gp.calendarWeather.deserialize(rs.getString("CALENDAR_DATA"));
                    }
                    if (gp.farmManager != null) {
                        gp.farmManager.deserializeAll(rs.getString("FARM_PLOTS"));
                    }
                    if (gp.shipping != null) {
                        gp.shipping.deserializeQueue(rs.getString("SHIPPING_DATA"));
                    }
                }
            }
        }
        if (gp.placeables != null) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT PLACEABLES_DATA FROM PLAYER_PLACEABLES WHERE PLAYER_ID = ?")) {
                ps.setString(1, userid);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        gp.placeables.deserializeAll(rs.getString("PLACEABLES_DATA"));
                    }
                }
            }
        }
        if (gp.mine != null) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT HIGHEST_FLOOR, CLAIMED_CHESTS, MINE_STATS FROM PLAYER_MINE_STATE WHERE PLAYER_ID = ?")) {
                ps.setString(1, userid);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        gp.mine.highestFloorReached = Math.max(0, rs.getInt("HIGHEST_FLOOR"));
                        gp.mine.deserializeClaimedChests(rs.getString("CLAIMED_CHESTS"));
                        gp.mine.deserializeStats(rs.getString("MINE_STATS"));
                    }
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT BUNDLES_DATA, NOTICEBOARD_DATA FROM PLAYER_RESTORATION WHERE PLAYER_ID = ?")) {
            ps.setString(1, userid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if (gp.restoration != null) {
                        gp.restoration.deserialize(rs.getString("BUNDLES_DATA"));
                    }
                    if (gp.noticeboard != null) {
                        gp.noticeboard.deserialize(rs.getString("NOTICEBOARD_DATA"));
                    }
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT HERO_CLASS, WEAPON_NAME, ARMOR_NAME, HEAD_NAME, SHIELD_NAME FROM PLAYER_EQUIPMENT WHERE PLAYER_ID = ?")) {
            ps.setString(1, userid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hc = rs.getString("HERO_CLASS");
                    HeroClass hero = HeroClass.fromId(hc);
                    gp.player.heroClass = hero;
                    gp.player.Pclass = hero.legacyId;
                    gp.player.playerclass = hero.legacyId;
                    if (gp.ui != null) {
                        gp.ui.chosen = hero.legacyId;
                    }
                    Entity w = resolveEquippedItem(rs.getString("WEAPON_NAME"), objHeroGear.starterWeapon(gp, hero));
                    Entity a = resolveEquippedItem(rs.getString("ARMOR_NAME"), objHeroGear.starterArmor(gp, hero));
                    Entity h = resolveEquippedItem(rs.getString("HEAD_NAME"), objHeroGear.starterHeadgear(gp, hero));
                    Entity s = resolveEquippedItem(rs.getString("SHIELD_NAME"), new objShield(gp));
                    gp.player.currentWeapon = w;
                    gp.player.currentArmor = a;
                    gp.player.currentHeadgear = h;
                    gp.player.currentShield = s;
                    gp.player.attack = gp.player.getAttack();
                    gp.player.defense = gp.player.getDefense();
                    gp.player.refreshHeroSprites();
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT RING1_NAME, RING2_NAME, SLAYER_DATA FROM PLAYER_GUILD_STATE WHERE PLAYER_ID = ?")) {
            ps.setString(1, userid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if (gp.guild != null) {
                        gp.guild.deserialize(rs.getString("SLAYER_DATA"));
                    }
                    Entity r1 = resolveEquippedRing(rs.getString("RING1_NAME"), null);
                    Entity r2 = resolveEquippedRing(rs.getString("RING2_NAME"), r1);
                    gp.player.currentRing1 = r1;
                    gp.player.currentRing2 = r2;
                    gp.player.attack = gp.player.getAttack();
                    gp.player.defense = gp.player.getDefense();
                    gp.player.lightUpdated = true;
                }
            }
        }
        if (gp.ranch != null) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT RANCH_DATA FROM PLAYER_RANCH_STATE WHERE PLAYER_ID = ?")) {
                ps.setString(1, userid);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        gp.ranch.deserialize(rs.getString("RANCH_DATA"));
                    }
                }
            }
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT FISHING_RIG, PROFESSIONS_DATA, STARDROPS_DATA FROM PLAYER_MASTERY_STATE WHERE PLAYER_ID = ?")) {
            ps.setString(1, userid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    if (gp.player != null) {
                        gp.player.deserializeFishingRig(rs.getString("FISHING_RIG"));
                    }
                    if (gp.professions != null) {
                        gp.professions.deserializeProfessions(rs.getString("PROFESSIONS_DATA"));
                        gp.professions.deserializeStardrops(rs.getString("STARDROPS_DATA"));
                        if (gp.player != null) {
                            gp.player.attack = gp.player.getAttack();
                            gp.player.defense = gp.player.getDefense();
                        }
                    }
                }
            }
        }
    }

    private Entity resolveEquippedRing(String ringName, Entity skipInstance) {
        if (ringName == null || ringName.isBlank()) {
            return null;
        }
        for (Entity e : gp.player.inventory) {
            if (e != null && e != skipInstance && ringName.equals(e.name)) {
                return e;
            }
        }
        Entity created = gp.eGenerator.getObject(ringName);
        if (created != null && gp.player.inventory.size() < gp.player.maxinventorySize) {
            gp.player.inventory.add(created);
        }
        return created;
    }

    private Entity resolveEquippedItem(String itemName, Entity fallback) {
        if (itemName == null || itemName.isBlank()) {
            return fallback;
        }
        int idx = gp.player.searchItemInInventory(itemName);
        if (idx != 999) {
            return gp.player.inventory.get(idx);
        }
        Entity created = gp.eGenerator.getObject(itemName);
        return created != null ? created : fallback;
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
                savePhase2State(conn, userid);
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

            loadPhase2State(conn, userid);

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

        Connection conn = null;
        try {
            conn = DriverManager.getConnection(
                    "jdbc:derby://localhost:1527/Player_account", "root", "root");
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
                        insertStmt.setInt(3, Math.max(1, item.amount));
                    } else {
                        insertStmt.setInt(3, 1);
                    }

                    insertStmt.addBatch();
                }
                insertStmt.executeBatch();
            }

            conn.commit();
            System.out.println("✅ Inventory saved.");

        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    System.out.println("⚠️ Rolling back transaction...");
                    conn.rollback();
                } catch (SQLException ex2) {
                    ex2.printStackTrace();
                }
            }
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException ex3) {
                    ex3.printStackTrace();
                }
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
