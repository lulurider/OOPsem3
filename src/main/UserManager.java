package main;

import java.sql.*;

/**
 * Handles user registration, login, and user-related database operations.
 */
public class UserManager {

    /**
     * Registers a new player account in the database.
     *
     * @param username the userName of the new player
     * @param password the password for the account
     * @return null if registration succeeds; otherwise an error message
     */
    public static String registerPlayer(String username, String password) {
        String checkSql = "SELECT userID FROM Users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                return "Username already taken. Please choose a different username.";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return databaseErrorMessage(e);
        }

        String sql = "INSERT INTO Users (username, password, role) VALUES (?, ?, 'player')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            return databaseErrorMessage(e);
        }
    }

    /**
     * Returns a status message for the given username, or null if the field is empty.
     */
    public static String checkUsernameAvailability(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }

        String sql = "SELECT userID FROM Users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username.trim());
            ResultSet rs = pstmt.executeQuery();
            return rs.next()
                    ? "Username already taken. Try another one."
                    : "Username is available.";

        } catch (SQLException e) {
            return databaseErrorMessage(e);
        }
    }

    /**
     * Returns true if the username is not already registered.
     */
    public static boolean isUsernameAvailable(String username) {
        String status = checkUsernameAvailability(username);
        return status != null && status.equals("Username is available.");
    }

    /**
     * Authenticates a user and retrieves their role.
     *
     * @param username the userName of the user
     * @param password the password for the account
     * @return the role of the user if login succeeds; null if login fails or an error occurs
     */
    public static String login(String username, String password) {
        String sql = "SELECT role, userID FROM Users WHERE username = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("role");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves the user ID for a given userName
     *
     * @param username the userName to search for
     * @return the userID if found; -1 if not found or an error occurs
     */
    public static int getUserID(String username) {
        String sql = "SELECT userID FROM Users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("userID");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return -1;
    }

    private static String databaseErrorMessage(SQLException e) {
        if (e.getMessage() != null && e.getMessage().contains("No suitable driver")) {
            return "Database driver missing. Restart the app from the project launch config.";
        }
        if (e.getMessage() != null && (e.getMessage().contains("Communications link failure")
                || e.getMessage().contains("Connection refused")
                || e.getMessage().contains("Unknown database"))) {
            return "Cannot connect to MySQL. Make sure MySQL is running and CompetitionDB exists.";
        }
        return "Registration failed: " + e.getMessage();
    }
}
