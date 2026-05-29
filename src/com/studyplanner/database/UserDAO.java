package com.studyplanner.database;

import com.studyplanner.model.User;
import java.sql.*;

public class UserDAO {

    private Connection conn = DBConnection.getConnection();

    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (full_name, username, email, password) VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getUsername());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getPassword());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {//this line means that if there is an error while trying to register the user, it will catch the exception and print an error message to the console. The message will include the details of the exception, which can help in debugging the issue. After printing the error message, it returns false to indicate that the registration process failed.
            System.out.println("❌ Registration failed: " + e.getMessage());
            return false;
        }
    }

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

    public boolean isUsernameTaken(String username) {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT user_id FROM users WHERE username = ?");
            stmt.setString(1, username);
            return stmt.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    public boolean isEmailTaken(String email) {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT user_id FROM users WHERE email = ?");
            stmt.setString(1, email);
            return stmt.executeQuery().next();
        } catch (SQLException e) { return false; }
    }
}