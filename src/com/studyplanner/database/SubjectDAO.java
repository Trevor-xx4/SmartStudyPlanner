// ============================================================
// File: src/com/studyplanner/database/SubjectDAO.java
// PURPOSE: All database operations for subjects.
// ============================================================

package com.studyplanner.database;

import com.studyplanner.model.Subject;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {

    private Connection conn = DBConnection.getConnection();

    // ── Add a new subject ─────────────────────────────────────────────────────
    public boolean addSubject(Subject subject) {
        String sql = "INSERT INTO subjects (user_id, subject_name, description) VALUES (?, ?, ?)";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, subject.getUserId());
            stmt.setString(2, subject.getSubjectName());
            stmt.setString(3, subject.getDescription());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("❌ Add subject failed: " + e.getMessage());
            return false;
        }
    }

    // ── Get all subjects for a user (used to populate ComboBox) ──────────────
    public List<Subject> getAllSubjectsByUser(int userId) {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT * FROM subjects WHERE user_id = ? ORDER BY subject_name ASC";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("created_at");
                list.add(new Subject(
                    rs.getInt("subject_id"),
                    rs.getInt("user_id"),
                    rs.getString("subject_name"),
                    rs.getString("description"),
                    ts != null ? ts.toLocalDateTime() : null
                ));
            }
        } catch (SQLException e) {
            System.out.println("❌ Get subjects failed: " + e.getMessage());
        }
        return list;
    }

    // ── Delete a subject ──────────────────────────────────────────────────────
    public boolean deleteSubject(int subjectId, int userId) {
        String sql = "DELETE FROM subjects WHERE subject_id = ? AND user_id = ?";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, subjectId);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("❌ Delete subject failed: " + e.getMessage());
            return false;
        }
    }
}


// ============================================================
// File: src/com/studyplanner/database/ProgressDAO.java
// PURPOSE: All database operations for progress tracking.
// ============================================================

// PASTE THIS INTO A SEPARATE FILE: ProgressDAO.java

/*
package com.studyplanner.database;

import com.studyplanner.model.Progress;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProgressDAO {

    private Connection conn = DBConnection.getConnection();

    // Get progress for all subjects of a user (with subject name via JOIN)
    public List<Progress> getProgressByUser(int userId) {
        List<Progress> list = new ArrayList<>();
        String sql = "SELECT p.*, s.subject_name FROM progress p "
                   + "JOIN subjects s ON p.subject_id = s.subject_id "
                   + "WHERE p.user_id = ? ORDER BY s.subject_name ASC";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Progress(
                    rs.getInt("progress_id"),
                    rs.getInt("user_id"),
                    rs.getInt("subject_id"),
                    rs.getString("subject_name"),
                    rs.getInt("total_topics"),
                    rs.getInt("completed_topics")
                ));
            }
        } catch (SQLException e) {
            System.out.println("❌ Get progress failed: " + e.getMessage());
        }
        return list;
    }

    // Add a new progress record when a subject is created
    public boolean addProgress(int userId, int subjectId, int totalTopics) {
        String sql = "INSERT INTO progress (user_id, subject_id, total_topics, completed_topics) "
                   + "VALUES (?, ?, ?, 0)";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setInt(2, subjectId);
            stmt.setInt(3, totalTopics);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("❌ Add progress failed: " + e.getMessage());
            return false;
        }
    }

    // Update completed_topics count
    public boolean updateProgress(int progressId, int totalTopics, int completedTopics) {
        String sql = "UPDATE progress SET total_topics=?, completed_topics=? WHERE progress_id=?";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, totalTopics);
            stmt.setInt(2, completedTopics);
            stmt.setInt(3, progressId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("❌ Update progress failed: " + e.getMessage());
            return false;
        }
    }

    // Get overall completion % across all subjects (for dashboard)
    public double getOverallCompletionPercentage(int userId) {
        String sql = "SELECT SUM(total_topics) as total, SUM(completed_topics) as completed "
                   + "FROM progress WHERE user_id = ?";
        try {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int total     = rs.getInt("total");
                int completed = rs.getInt("completed");
                if (total == 0) return 0.0;
                return (double) completed / total;
            }
        } catch (SQLException e) {
            System.out.println("❌ Overall progress failed: " + e.getMessage());
        }
        return 0.0;
    }
}
*/
