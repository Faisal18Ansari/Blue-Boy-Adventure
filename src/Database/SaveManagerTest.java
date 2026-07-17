package Database;

import Main.GamePanel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SaveManagerTest {
    
    // Helper: get real profile_id from DB by username
    private static int getProfileId(String username) {
        String query = "SELECT profile_id FROM profiles WHERE username = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("profile_id");
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch profile_id: " + e.getMessage());
        }
        return -1; // not found
    }

    public static void main(String[] args) {

        // Step 0: Get the REAL profile_id — no more hardcoding
        int profileId = getProfileId("testUser");
        if (profileId == -1) {
            System.err.println("❌ testUser not found in DB. Run ProfileManager first.");
            return;
        }
        System.out.println("✅ Found profileId: " + profileId);

        // Step 1: Simulate GamePanel
        GamePanel gp = new GamePanel();

        // Step 2: Set player data
        gp.player.level = 5;
        gp.player.maxLife = 10;
        gp.player.life = 8;
        gp.player.maxMana = 4;
        gp.player.mana = 3;
        gp.player.ammo = 7;
        gp.player.strength = 6;
        gp.player.dexterity = 2;
        gp.player.exp = 50;
        gp.player.nextLevelExp = 80;
        gp.player.coin = 200;
        gp.player.worldX = 100;
        gp.player.worldY = 200;
        gp.player.direction = "down";

        SaveManager sm = new SaveManager(gp);

        // Step 3: SAVE
        System.out.println("=== TESTING SAVE ===");
        sm.saveGame(profileId, 1);

        // Step 4: Reset state
        gp.player.level = 1;
        gp.player.coin = 0;
        gp.player.worldX = 0;

        // Step 5: LOAD
        System.out.println("=== TESTING LOAD ===");
        sm.loadGame(profileId, 1);

        // Step 6: Verify
        System.out.println("Level   (expect 5):   " + gp.player.level);
        System.out.println("Coin    (expect 200): " + gp.player.coin);
        System.out.println("WorldX  (expect 100): " + gp.player.worldX);

        if (gp.player.level == 5 && gp.player.coin == 200 && gp.player.worldX == 100) {
            System.out.println("✅ SAVE/LOAD PIPELINE VERIFIED");
        } else {
            System.err.println("❌ DATA MISMATCH - Check SQL queries");
        }
    }
}