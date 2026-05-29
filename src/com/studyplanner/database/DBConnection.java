// ============================================================
// File: src/com/studyplanner/database/DBConnection.java
// ============================================================
package com.studyplanner.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String DB_URL      = "jdbc:mysql://localhost:3306/smart_study_planner";
    private static final String DB_USER     = "root";
    private static final String DB_PASSWORD = "root123"; // ← Change this!

    private static Connection connection = null;

    private DBConnection() {} // Prevent instantiation

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("✅ Database connected successfully!");
            }
        } catch (ClassNotFoundException e) {
            System.out.println("❌ MySQL Driver not found! Add mysql-connector-java JAR.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("❌ DB connection failed! Check credentials and that MySQL is running.");
            e.printStackTrace();
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔒 Database connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}


// ============================================================
// File: src/com/studyplanner/database/UserDAO.java
// ============================================================
// (Paste this into its own file: UserDAO.java)

/*
package com.studyplanner.database;

import com.studyplanner.model.User;
import java.sql.*;

public class UserDAO {

    private Connection conn = DBConnection.getConnection();

    // Register a new user — returns true if saved successfully
    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (full_name, username, email, password) VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getUsername());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getPassword());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("❌ Registration failed: " + e.getMessage());
            return false;
        }
    }

    // Login — returns User object if found, null if not
    public User loginUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getInt("user_id"),
                    rs.getString("full_name"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("password"),
                    rs.getTimestamp("created_at").toLocalDateTime()
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Check if username already exists
    public boolean isUsernameTaken(String username) {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT user_id FROM users WHERE username = ?");
            stmt.setString(1, username);
            return stmt.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    // Check if email already exists
    public boolean isEmailTaken(String email) {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT user_id FROM users WHERE email = ?");
            stmt.setString(1, email);
            return stmt.executeQuery().next();
        } catch (SQLException e) { return false; }
    }
}
*/
