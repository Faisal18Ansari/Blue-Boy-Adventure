package Database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;

public class ProfileManager {
	
	public boolean usernameExists(String username) {
        String query = "SELECT profile_id FROM profiles WHERE username = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if a row was found
            }
        } catch (SQLException e) {
            System.err.println(" Failed to check username availability for: " + username);
            e.printStackTrace();
            // FAIL-SAFE: if the check itself fails (DB down, etc.), treat the
            // username as "taken" to block registration rather than risk a
            // duplicate insert. Better to annoy the player with a retry than
            // corrupt the profiles table.
            return true;
        }
    }
    
    // Registration: Hashing password before storage
	public String register(String username, String password) {
        // Basic input validation — empty/whitespace usernames or passwords
        // should never reach the DB layer at all.
        if (username == null || username.trim().isEmpty()) {
            return "Username cannot be empty!";
        }
        if (password == null || password.isEmpty()) {
            return "Password cannot be empty!";
        }
        if (username.trim().length() > 20) {
            return "Username too long (max 20 characters)!";
        }
 
        // NEW: explicit duplicate check before attempting insert
        if (usernameExists(username.trim())) {
            return "Username already taken!";
        }
 
        String query = "INSERT INTO profiles (username, password_hash) VALUES (?, ?)";
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(12));
 
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username.trim());
            ps.setString(2, hashedPassword);
            int rowsAffected = ps.executeUpdate();
            return (rowsAffected > 0) ? "OK" : "Registration failed. Try again.";
        } catch (SQLException e) {
            System.err.println("❌ Registration failed for username: " + username);
            e.printStackTrace();
            // Covers the race condition where two clients both pass the
            // usernameExists() check simultaneously and both attempt insert —
            // the DB-level UNIQUE constraint (you should have one) will reject
            // the second insert, and THIS catch block turns that into a clean
            // message instead of an uncaught crash.
            return "Username already taken!";
        }
    }
	
    // Login: Comparing hash
	public boolean login(String username, String password) {
        String query = "SELECT password_hash FROM profiles WHERE username = ?";
 
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
 
            ps.setString(1, username);
 
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    return BCrypt.checkpw(password, storedHash);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
	
	public boolean deleteProfile(int profileId) {
		String selectSlotIds = "SELECT save_id FROM save_slots WHERE profile_id = ?";
		String deleteGameProgress = "DELETE FROM game_progress WHERE save_id = ?";
		String deleteInventory = "DELETE FROM inventory WHERE save_id = ?";
		String deleteMapObjects = "DELETE FROM map_objects WHERE save_id = ?";
		String deletePlayerState = "DELETE FROM player_state WHERE save_id = ?";
		String deleteSaveSlots = "DELETE FROM save_slots WHERE profile_id = ?";
		String deleteProfile = "DELETE FROM profiles WHERE profile_id = ?";
 
		try (Connection conn = DatabaseManager.getConnection()) {
			conn.setAutoCommit(false);
 
			// Step 1: collect every save_id owned by this profile (could be
			// 0, 1, 2, or 3 — player may not have saved to all slots)
			java.util.List<Integer> saveIds = new java.util.ArrayList<>();
			try (PreparedStatement ps = conn.prepareStatement(selectSlotIds)) {
				ps.setInt(1, profileId);
				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) {
						saveIds.add(rs.getInt("save_id"));
					}
				}
			}
 
			// Step 2: for each save_id, cascade-delete its dependent rows
			for (int saveId : saveIds) {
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
			}
 
			// Step 3: delete all save_slots rows for this profile in one shot
			try (PreparedStatement ps = conn.prepareStatement(deleteSaveSlots)) {
				ps.setInt(1, profileId);
				ps.executeUpdate();
			}
 
			// Step 4: finally, delete the profile itself
			try (PreparedStatement ps = conn.prepareStatement(deleteProfile)) {
				ps.setInt(1, profileId);
				int rowsAffected = ps.executeUpdate();
				if (rowsAffected == 0) {
					// Profile didn't exist — roll back, nothing to commit
					conn.rollback();
					return false;
				}
			}
 
			conn.commit();
			System.out.println(" Profile " + profileId + " and all associated data deleted.");
			return true;
 
		} catch (SQLException e) {
			System.err.println(" Failed to delete profile " + profileId + " — transaction rolled back.");
			e.printStackTrace();
			return false;
		}
	}
	
	public String getUsernameById(int profileId) {
		String query = "SELECT username FROM profiles WHERE profile_id = ?";
		try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
			ps.setInt(1, profileId);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getString("username");
				}
			}
		} catch (SQLException e) {
			System.err.println(" Failed to fetch username for profile_id: " + profileId);
			e.printStackTrace();
		}
		return null; // caller must handle null defensively
	}
}