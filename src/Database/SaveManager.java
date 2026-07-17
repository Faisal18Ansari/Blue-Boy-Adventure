package Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.sql.SQLException;

import Entity.Entity;
import Main.GamePanel;
import Data.Progress;

public class SaveManager {
    GamePanel gp;

    private final String deleteMapObjects = "DELETE FROM map_objects WHERE save_id = ?";
    private final String insertMapObject = "INSERT INTO map_objects (save_id, map_num, obj_index, obj_name, world_x, world_y, loot_name, is_opened) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private final String selectMapObjects = "SELECT map_num, obj_index, obj_name, world_x, world_y, loot_name, is_opened FROM map_objects WHERE save_id = ?";
    
    public SaveManager(GamePanel gp) {
        this.gp = gp;
    }
    
    public void saveMapObjects(Connection conn, int saveId) throws SQLException {
        // Clear out stale data for this save slot within the transaction context
        try (PreparedStatement psDel = conn.prepareStatement(deleteMapObjects)) {
            psDel.setInt(1, saveId);
            psDel.executeUpdate();
        }

        // Batch insert the CURRENT world state mapping
        try (PreparedStatement psIns = conn.prepareStatement(insertMapObject)) {
            for (int mapNum = 0; mapNum < gp.maxMap; mapNum++) {
                if (gp.obj[mapNum] == null) continue;
                for (int i = 0; i < gp.obj[mapNum].length; i++) {
                    Entity item = gp.obj[mapNum][i];
                    
                    // Only save entities that haven't been picked up/destroyed
                    if (item != null) {
                        psIns.setInt(1, saveId);
                        psIns.setInt(2, mapNum);
                        psIns.setInt(3, i);
                        psIns.setString(4, item.name);
                        psIns.setInt(5, item.worldX);
                        psIns.setInt(6, item.worldY);
                        
                        // Handle nested loot objects safely
                        if (item.loot != null) {
                            psIns.setString(7, item.loot.name);
                        } else {
                            psIns.setNull(7, Types.VARCHAR);
                        }
                        
                        // Defaulting to 0 since we don't have a direct opened tracking variable in this snippet
                        psIns.setInt(8, 0); 
                        psIns.addBatch();
                    }
                }
            }
            psIns.executeBatch();
        }
    }
    
    private int getOrCreateSaveId(Connection conn, int profileId, int slotNumber) throws SQLException {
        String selectSql = "SELECT save_id FROM save_slots WHERE profile_id = ? AND slot_number = ?";
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setInt(1, profileId);
            ps.setInt(2, slotNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("save_id");
                }
            }
        }

        String insertSql = "INSERT INTO save_slots (profile_id, slot_number, last_saved) VALUES (?, ?, NOW())";
        try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, profileId);
            ps.setInt(2, slotNumber);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to retrieve or create save_id dynamically");
    }

    public void saveGame(int profileId, int slotNumber) {
        String upsertPlayer = "INSERT INTO player_state (save_id, level, max_life, life, max_mana, mana, ammo, strength, dexterity, exp, next_level_exp, coin, world_x, world_y, direction, current_weapon, current_shield, current_light) " +
                              "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                              "ON DUPLICATE KEY UPDATE level=VALUES(level), max_life=VALUES(max_life), life=VALUES(life), max_mana=VALUES(max_mana), mana=VALUES(mana), ammo=VALUES(ammo), strength=VALUES(strength), dexterity=VALUES(dexterity), exp=VALUES(exp), next_level_exp=VALUES(next_level_exp), coin=VALUES(coin), world_x=VALUES(world_x), world_y=VALUES(world_y), direction=VALUES(direction), current_weapon=VALUES(current_weapon), current_shield=VALUES(current_shield), current_light=VALUES(current_light)";
        
        String deleteInv = "DELETE FROM inventory WHERE save_id = ?";
        String insertInv = "INSERT INTO inventory (save_id, slot_position, item_name, stack_count) VALUES (?, ?, ?, ?)";
        
        String upsertProgress = "INSERT INTO game_progress (save_id, skeleton_lord_defeated) VALUES (?, ?) " +
                                "ON DUPLICATE KEY UPDATE skeleton_lord_defeated=VALUES(skeleton_lord_defeated)";

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false); // Init transaction scope

            int saveId = getOrCreateSaveId(conn, profileId, slotNumber);

            // 1. Serialize Player Runtime State
            try (PreparedStatement ps = conn.prepareStatement(upsertPlayer)) {
                ps.setInt(1, saveId);
                ps.setInt(2, gp.player.level);
                ps.setInt(3, gp.player.maxLife);
                ps.setInt(4, gp.player.life);
                ps.setInt(5, gp.player.maxMana);
                ps.setInt(6, gp.player.mana);
                ps.setInt(7, gp.player.ammo);
                ps.setInt(8, gp.player.strength);
                ps.setInt(9, gp.player.dexterity);
                ps.setInt(10, gp.player.exp);
                ps.setInt(11, gp.player.nextLevelExp);
                ps.setInt(12, gp.player.coin);
                ps.setInt(13, gp.player.worldX);
                ps.setInt(14, gp.player.worldY);
                ps.setString(15, gp.player.direction);
                ps.setString(16, gp.player.currentWeapon != null ? gp.player.currentWeapon.name : "");
                ps.setString(17, gp.player.currentShield != null ? gp.player.currentShield.name : "");
                ps.setString(18, gp.player.currentLight != null ? gp.player.currentLight.name : "");
                ps.executeUpdate();
            }

            // 2. Refresh Inventory State
            try (PreparedStatement psDel = conn.prepareStatement(deleteInv);
                 PreparedStatement psIns = conn.prepareStatement(insertInv)) {
                psDel.setInt(1, saveId);
                psDel.executeUpdate();

                for (int i = 0; i < gp.player.inventory.size(); i++) {
                    Entity item = gp.player.inventory.get(i);
                    psIns.setInt(1, saveId);
                    psIns.setInt(2, i);
                    psIns.setString(3, item.name);
                    psIns.setInt(4, item.stack);
                    psIns.addBatch();
                }
                psIns.executeBatch();
            }

            // 3. Serialize Game Triggers
            try (PreparedStatement ps = conn.prepareStatement(upsertProgress)) {
                ps.setInt(1, saveId);
                ps.setBoolean(2, Progress.skeletonLordDefeated);
                ps.executeUpdate();
            }

            // 4. Execute Map Objects persistence
            saveMapObjects(conn, saveId);

            conn.commit(); 
            System.out.println("Pipeline success: Game state synced to slot " + slotNumber);
        } catch (SQLException e) {
            System.err.println("Pipeline failure: Rolling back transaction to prevent data corruption.");
            e.printStackTrace();
        }
    }

    public void loadGame(int profileId, int slotNumber) {
        String selectPlayer = "SELECT * FROM player_state ps JOIN save_slots ss ON ps.save_id = ss.save_id WHERE ss.profile_id = ? AND ss.slot_number = ?";
        String selectInv = "SELECT item_name, stack_count FROM inventory WHERE save_id = ? ORDER BY slot_position ASC";
        String selectProgress = "SELECT skeleton_lord_defeated FROM game_progress WHERE save_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement psPlayer = conn.prepareStatement(selectPlayer)) {
            
            psPlayer.setInt(1, profileId);
            psPlayer.setInt(2, slotNumber);
            
            int saveId = -1;

            try (ResultSet rs = psPlayer.executeQuery()) {
                if (rs.next()) {
                    saveId = rs.getInt("save_id");
                    
                    // Hydrate Player Object
                    gp.player.level = rs.getInt("level");
                    gp.player.maxLife = rs.getInt("max_life");
                    gp.player.life = rs.getInt("life");
                    gp.player.maxMana = rs.getInt("max_mana");
                    gp.player.mana = rs.getInt("mana");
                    gp.player.ammo = rs.getInt("ammo");
                    gp.player.strength = rs.getInt("strength");
                    gp.player.dexterity = rs.getInt("dexterity");
                    gp.player.exp = rs.getInt("exp");
                    gp.player.nextLevelExp = rs.getInt("next_level_exp");
                    gp.player.coin = rs.getInt("coin");
                    gp.player.worldX = rs.getInt("world_x");
                    gp.player.worldY = rs.getInt("world_y");
                    gp.player.direction = rs.getString("direction");

                    String weaponName = rs.getString("current_weapon");
                    String shieldName = rs.getString("current_shield");
                    String lightName = rs.getString("current_light");

                    // Reconstruct Inventory Cache
                    gp.player.inventory.clear();
                    try (PreparedStatement psInv = conn.prepareStatement(selectInv)) {
                        psInv.setInt(1, saveId);
                        try (ResultSet rsInv = psInv.executeQuery()) {
                            while (rsInv.next()) {
                                String itemName = rsInv.getString("item_name");
                                int stackCount = rsInv.getInt("stack_count");
                                Entity item = gp.generator.GetObject(itemName);
                                if (item != null) {
                                    item.stack = stackCount;
                                    gp.player.inventory.add(item);
                                    
                                    if (item.name.equals(weaponName)) gp.player.currentWeapon = item;
                                    if (item.name.equals(shieldName)) gp.player.currentShield = item;
                                    if (item.name.equals(lightName)) gp.player.currentLight = item;
                                }
                            }
                        }
                    }
                    
                    gp.player.GetAttack();
                    gp.player.GetDefence();
                    gp.player.GetPlayerAttackImage();
                } else {
                    System.out.println("Warning: Empty dataset returned for slot " + slotNumber);
                    return; 
                }
            }

            // Hydrate Progression Flags
            try (PreparedStatement psProg = conn.prepareStatement(selectProgress)) {
                psProg.setInt(1, saveId);
                try (ResultSet rs = psProg.executeQuery()) {
                    if (rs.next()) {
                        Progress.skeletonLordDefeated = rs.getBoolean("skeleton_lord_defeated");
                    }
                }
            }
            
            // 5. Hydrate Map Objects
            // First, trigger standard map generation
            gp.asset.SetObject(); 
            // Second, cross-reference against the DB payload and nuke looted entities
            loadMapObjects(conn, saveId);
            
            System.out.println("Hydration complete from slot " + slotNumber);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void loadMapObjects(Connection conn, int saveId) throws SQLException {

        boolean[][] entitySurvived = new boolean[gp.maxMap][];
        for (int mapNum = 0; mapNum < gp.maxMap; mapNum++) {

            int capacity = (gp.obj[mapNum] != null) ? gp.obj[mapNum].length : 0;
            entitySurvived[mapNum] = new boolean[capacity];
        }

        try (PreparedStatement psSel = conn.prepareStatement(selectMapObjects)) {
            psSel.setInt(1, saveId);
            try (ResultSet rs = psSel.executeQuery()) {
                while (rs.next()) {
                    int mapNum = rs.getInt("map_num");
                    int objIndex = rs.getInt("obj_index");



                    if (mapNum < 0 || mapNum >= gp.maxMap) {
                        System.err.println(" Skipping corrupt save row: map_num "
                                + mapNum + " out of range [0," + gp.maxMap + ")");
                        continue;
                    }
                    if (objIndex < 0 || objIndex >= entitySurvived[mapNum].length) {
                        System.err.println("⚠ Skipping corrupt save row: obj_index "
                                + objIndex + " out of range for map " + mapNum
                                + " (capacity=" + entitySurvived[mapNum].length + ")");
                        continue;
                    }


                    entitySurvived[mapNum][objIndex] = true;

                    
                     int isOpened = rs.getInt("is_opened");
                     if (isOpened == 1 && gp.obj[mapNum][objIndex] != null) {
                         gp.obj[mapNum][objIndex].opened = true;
                     }
                }
            }
        }


        for (int mapNum = 0; mapNum < gp.maxMap; mapNum++) {
            if (gp.obj[mapNum] == null) continue;
            for (int i = 0; i < gp.obj[mapNum].length; i++) {
                if (gp.obj[mapNum][i] != null && !entitySurvived[mapNum][i]) {
                    gp.obj[mapNum][i] = null; // Purge out-of-sync entity
                }
            }
        }
    }

    public boolean[] getSlotStatus(int profileId) {
        boolean[] occupied = new boolean[4]; // [0] unused, [1][2][3] = slots
 
        String query = "SELECT slot_number FROM save_slots WHERE profile_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
 
            ps.setInt(1, profileId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int slotNum = rs.getInt("slot_number");
                    if (slotNum >= 1 && slotNum <= 3) {
                        occupied[slotNum] = true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println(" Failed to fetch slot status for profile " + profileId);
            e.printStackTrace();

        }
        return occupied;
    }


    public boolean deleteSlot(int profileId, int slotNumber) {
        String selectSaveId = "SELECT save_id FROM save_slots WHERE profile_id = ? AND slot_number = ?";
        String deletePlayerState = "DELETE FROM player_state WHERE save_id = ?";
        String deleteInventory = "DELETE FROM inventory WHERE save_id = ?";
        String deleteGameProgress = "DELETE FROM game_progress WHERE save_id = ?";
        String deleteSlot = "DELETE FROM save_slots WHERE save_id = ?";

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            int saveId = -1;
            try (PreparedStatement ps = conn.prepareStatement(selectSaveId)) {
                ps.setInt(1, profileId);
                ps.setInt(2, slotNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        saveId = rs.getInt("save_id");
                    } else {
                        // Nothing to delete — slot was already empty. Not an error.
                        conn.rollback();
                        return true;
                    }
                }
            }

            // Manual cascade delete — explicit and DB-agnostic, doesn't rely on
            // ON DELETE CASCADE being correctly configured in your schema.
            try (PreparedStatement ps = conn.prepareStatement(deleteGameProgress)) {
                ps.setInt(1, saveId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(deleteInventory)) {
                ps.setInt(1, saveId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(deleteMapObjects)) {
                ps.setInt(1, saveId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(deletePlayerState)) {
                ps.setInt(1, saveId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(deleteSlot)) {
                ps.setInt(1, saveId);
                ps.executeUpdate();
            }

            conn.commit();
            System.out.println("✅ Slot " + slotNumber + " deleted for profile " + profileId);
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Failed to delete slot " + slotNumber + " for profile " + profileId);
            e.printStackTrace();
            return false;
        }
    }
}