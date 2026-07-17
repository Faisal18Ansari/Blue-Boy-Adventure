package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {
    
    // Ensure these match your actual MySQL setup exactly
    private static final String URL = "jdbc:mysql://localhost:3306/blue_boy_adventure";
    private static final String USER = "blueboyapp"; 
    private static final String PASS = "BlueBoy@2025"; 

    public static Connection getConnection() throws SQLException{
    	return DriverManager.getConnection(URL, USER, PASS);
    }
}